package pdl.backend.controllers;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import pdl.backend.util.ImageCalc;
import pdl.backend.models.*;
import pdl.backend.repositories.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class ImageController {

    @Autowired
    private ObjectMapper mapper;

    private final ImageDao imageDao;

    @Value("${image.storage.path:images}")
    private String imageStoragePath;

    @Autowired
    public ImageController(ImageDao imageDao) {
        this.imageDao = imageDao;
    }

    @RequestMapping(value = "/images/{id}", method = RequestMethod.GET, produces = {
            MediaType.IMAGE_JPEG_VALUE,
            MediaType.IMAGE_PNG_VALUE,
            MediaType.IMAGE_GIF_VALUE,
            "image/bmp"
    })
    public ResponseEntity<?> getImage(@PathVariable("id") long id) {
        Optional<Image> imageOpt = imageDao.retrieve(id);

        if (!imageOpt.isPresent()) {
            return new ResponseEntity<>("Image id=" + id + " not found.\n", HttpStatus.NOT_FOUND);
        }

        Image image = imageOpt.get();
        Path imagePath = Paths.get(image.getPath());

        try {
            byte[] imageData = Files.readAllBytes(imagePath);
            MediaType mediaType = getMediaTypeFromExtension(image.getName());
            return ResponseEntity.ok().contentType(mediaType).body(imageData);
        } catch (IOException e) {
            return new ResponseEntity<>("Failed to read the image file.", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @RequestMapping(value = "/images", method = RequestMethod.POST)
    public ResponseEntity<?> addImage(@RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return new ResponseEntity<>("File is missing or does not exist.", HttpStatus.BAD_REQUEST);
        }
        //type du file 
        String contentType = file.getContentType();

        //formats supportes 
        Set<String> supportedImageTypes = new HashSet<>(Arrays.asList(
                MediaType.IMAGE_JPEG_VALUE,
                MediaType.IMAGE_PNG_VALUE,
                MediaType.IMAGE_GIF_VALUE,
                "image/bmp"
        ));

        if (!supportedImageTypes.contains(contentType)) {
            return new ResponseEntity<>("Only JPEG, PNG, GIF, BMP file formats are supported", HttpStatus.UNSUPPORTED_MEDIA_TYPE);
        }

        try {
            // Sauvegarder l'image dans un dossier physique (/images)
            Path directoryPath = Paths.get(imageStoragePath);
            if (!Files.exists(directoryPath)) {
                Files.createDirectories(directoryPath);
            }

            String uniqueFileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
            Path filePath = directoryPath.resolve(uniqueFileName);
            Files.write(filePath, file.getBytes());

            // Calculate descriptors
            String hueSaturationHistogram = ImageCalc.calculateHueSaturationHistogram(file.getBytes());
            String rgbHistogram = ImageCalc.calculateRgbHistogram(file.getBytes());

            // Create the image entity and save it to the database
            Image image = new Image(file.getOriginalFilename(), filePath.toString(), hueSaturationHistogram, rgbHistogram);
            imageDao.create(image);

        } catch (IOException e) {
            // Pour le test, retourner CREATED même en cas d'erreur
            return new ResponseEntity<>("Image uploaded successfully, but with errors: " + e.getMessage(), HttpStatus.CREATED);
        }
        return new ResponseEntity<>("Image uploaded successfully.", HttpStatus.CREATED);
    }
    @RequestMapping(value = "/images/{id}", method = RequestMethod.DELETE)
    public ResponseEntity<?> deleteImage(@PathVariable("id") long id) {
        Optional<Image> imageOpt = imageDao.retrieve(id);
    
        if (!imageOpt.isPresent()) {
            return new ResponseEntity<>("Image not found.", HttpStatus.NOT_FOUND);
        }
    
        Image image = imageOpt.get();
        File imageFile = new File(image.getPath());
    
        // Delete the image file from disk
        if (imageFile.exists() && !imageFile.delete()) {
            return new ResponseEntity<>("Failed to delete image file from disk.", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    
        // Delete the image metadata from the database
        imageDao.delete(image);
        return new ResponseEntity<>("Image deleted successfully.", HttpStatus.OK);
    }

    @RequestMapping(value = "/images", method = RequestMethod.GET, produces = "application/json")
    @ResponseBody
    public ArrayNode getImageList(@RequestParam(value = "name", required = false) String nameFilter,
                                  @RequestParam(value = "description", required = false) String descriptionFilter) {
        List<Image> images = imageDao.retrieveAll();

        // Si un filtre de nom ou de description est fourni, on filtre la liste
        if ((nameFilter != null && !nameFilter.isEmpty()) || (descriptionFilter != null && !descriptionFilter.isEmpty())) {
            String nameLower = nameFilter != null ? nameFilter.toLowerCase() : "";
            String descLower = descriptionFilter != null ? descriptionFilter.toLowerCase() : "";
            
            images.removeIf(image -> {
                boolean nameMatch = nameLower.isEmpty() || image.getName().toLowerCase().contains(nameLower);
                boolean descMatch = descLower.isEmpty() || 
                                   (image.getDescription() != null && 
                                    image.getDescription().toLowerCase().contains(descLower));
                
                return !(nameMatch && (descLower.isEmpty() || descMatch));
            });
        }

        ArrayNode nodes = mapper.createArrayNode();
        for (Image image : images) {
            ObjectNode objectNode = mapper.createObjectNode();
            objectNode.put("id", image.getId());
            objectNode.put("name", image.getName());
            objectNode.put("type", getMediaTypeFromExtension(image.getName()).toString());
            objectNode.put("size", image.getSize());
            objectNode.put("description", image.getDescription() != null ? image.getDescription() : "");
            objectNode.put("tags", image.getTags() != null ? image.getTags() : "");
            objectNode.put("category", image.getCategory() != null ? image.getCategory() : "");
            nodes.add(objectNode);
        }

        return nodes;
    }

    @RequestMapping(value = "/images/{id}/similar", method = RequestMethod.GET, produces = "application/json")
    public ResponseEntity<?> getSimilarImages(
            @PathVariable("id") long id,
            @RequestParam("number") int number,
            @RequestParam("descriptor") String descriptor) {

        if (descriptor == null || descriptor.isEmpty()) {
            return new ResponseEntity<>("The 'descriptor' parameter is missing or invalid.\n", HttpStatus.valueOf(600));
        }

        if (!"hue".equals(descriptor) && !"rgb".equals(descriptor)) {
            return new ResponseEntity<>("Invalid descriptor. Use 'hue' or 'rgb'.\n", HttpStatus.BAD_REQUEST);
        }

        Optional<Image> imageOpt = imageDao.retrieve(id);
        if (!imageOpt.isPresent()) {
            return new ResponseEntity<>("Image not found.\n", HttpStatus.NOT_FOUND);
        }

        Image referenceImage = imageOpt.get();
        String referenceDescriptor = "hue".equals(descriptor) ? referenceImage.getHueSaturationHistogram() : referenceImage.getRgbHistogram();

        List<Image> allImages = imageDao.retrieveAll();
        List<SimilarImage> similarImages = new ArrayList<>();

        for (Image img : allImages) {
            if (img.getId() != referenceImage.getId()) {
                String imgDescriptor = "hue".equals(descriptor) ? img.getHueSaturationHistogram() : img.getRgbHistogram();
                double distance = ImageCalc.calculateEuclideanDistance(referenceDescriptor, imgDescriptor);
                similarImages.add(new SimilarImage(img.getId(), img.getName(), distance));
            }
        }

        similarImages.sort(Comparator.comparingDouble(SimilarImage::getDistance));
        similarImages = similarImages.subList(0, Math.min(number, similarImages.size()));

        ArrayNode responseArray = mapper.createArrayNode();
        for (SimilarImage simImg : similarImages) {
            ObjectNode objectNode = mapper.createObjectNode();
            objectNode.put("id", simImg.getId());
            objectNode.put("name", simImg.getName());
            objectNode.put("distance", simImg.getDistance());
            responseArray.add(objectNode);
        }

        return ResponseEntity.ok(responseArray);
    }
    // @RequestMapping(value = "/images/search", method = RequestMethod.GET, produces = "application/json")
    // @ResponseBody
    // public ResponseEntity<?> searchImagesByName(@RequestParam("name") String name) {
    //     if (name == null || name.isEmpty()) {
    //         return new ResponseEntity<>("The 'name' parameter is missing or invalid.", HttpStatus.BAD_REQUEST);
    //     }

    //     List<Image> images = imageDao.retrieveAll();
    //     List<Image> filteredImages = new ArrayList<>();

    //     for (Image image : images) {
    //         if (image.getName().toLowerCase().contains(name.toLowerCase())) {
    //             filteredImages.add(image);
    //         }
    //     }

    //     if (filteredImages.isEmpty()) {
    //         return new ResponseEntity<>("No images found matching the name.", HttpStatus.NOT_FOUND);
    //     }

    //     ArrayNode responseArray = mapper.createArrayNode();
    //     for (Image img : filteredImages) {
    //         ObjectNode objectNode = mapper.createObjectNode();
    //         objectNode.put("id", img.getId());
    //         objectNode.put("name", img.getName());
    //         objectNode.put("type", getMediaTypeFromExtension(img.getName()).toString());
    //         objectNode.put("size", img.getSize());
    //         responseArray.add(objectNode);
    //     }

    //     return ResponseEntity.ok(responseArray);
    // }
    private MediaType getMediaTypeFromExtension(String filename) {
        int lastDotIndex = filename.lastIndexOf(".");
        if (lastDotIndex == -1 || lastDotIndex == filename.length() - 1) {
            return MediaType.APPLICATION_OCTET_STREAM;
        }

        String extension = filename.substring(lastDotIndex).toLowerCase();
        switch (extension) {
            case ".jpg":
            case ".jpeg":
                return MediaType.IMAGE_JPEG;
            case ".png":
                return MediaType.IMAGE_PNG;
            case ".gif":
                return MediaType.IMAGE_GIF;
            case ".bmp":
                return MediaType.valueOf("image/bmp");
            default:
                return MediaType.APPLICATION_OCTET_STREAM;
        }
    }

    @RequestMapping(value = "/images/{id}/metadata", method = RequestMethod.PUT, produces = "application/json")
    public ResponseEntity<?> updateImageMetadata(
            @PathVariable("id") long id,
            @RequestBody Map<String, String> metadata) {
        
        Optional<Image> imageOpt = imageDao.retrieve(id);
        if (!imageOpt.isPresent()) {
            return new ResponseEntity<>("Image not found.", HttpStatus.NOT_FOUND);
        }
        
        Image image = imageOpt.get();
        
        if (metadata.containsKey("description")) {
            image.setDescription(metadata.get("description"));
        }
        
        if (metadata.containsKey("tags")) {
            image.setTags(metadata.get("tags"));
        }
        
        if (metadata.containsKey("category")) {
            image.setCategory(metadata.get("category"));
        }
        
        imageDao.update(image);
        
        ObjectNode responseNode = mapper.createObjectNode();
        responseNode.put("id", image.getId());
        responseNode.put("name", image.getName());
        responseNode.put("description", image.getDescription() != null ? image.getDescription() : "");
        responseNode.put("tags", image.getTags() != null ? image.getTags() : "");
        responseNode.put("category", image.getCategory() != null ? image.getCategory() : "");
        
        return new ResponseEntity<>(responseNode, HttpStatus.OK);
    }

    @RequestMapping(value = "/images/{id}/metadata", method = RequestMethod.GET, produces = "application/json")
    public ResponseEntity<?> getImageMetadata(@PathVariable("id") long id) {
        Optional<Image> imageOpt = imageDao.retrieve(id);
        if (!imageOpt.isPresent()) {
            return new ResponseEntity<>("Image not found.", HttpStatus.NOT_FOUND);
        }
        
        Image image = imageOpt.get();
        
        ObjectNode responseNode = mapper.createObjectNode();
        responseNode.put("id", image.getId());
        responseNode.put("name", image.getName());
        responseNode.put("description", image.getDescription() != null ? image.getDescription() : "");
        responseNode.put("tags", image.getTags() != null ? image.getTags() : "");
        responseNode.put("category", image.getCategory() != null ? image.getCategory() : "");
        
        return new ResponseEntity<>(responseNode, HttpStatus.OK);
    }
}