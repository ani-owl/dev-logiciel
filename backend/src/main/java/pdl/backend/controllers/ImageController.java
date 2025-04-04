package pdl.backend.controllers;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;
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
    public ResponseEntity<?> addImage(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "tags", required = false) String tagsString,
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "shotDate", required = false) String shotDateStr,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "author", required = false) String author) {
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

            // Parse the tags string into a Set
            Set<String> tags = new HashSet<>();
            if (tagsString != null && !tagsString.isEmpty()) {
                String[] tagArray = tagsString.split(",");
                for (String tag : tagArray) {
                    tags.add(tag.trim());
                }
            }
            
            // Parse the shot date if provided
            Date shotDate = null;
            if (shotDateStr != null && !shotDateStr.isEmpty()) {
                try {
                    SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                    shotDate = dateFormat.parse(shotDateStr);
                } catch (ParseException e) {
                    return new ResponseEntity<>("Invalid date format. Use yyyy-MM-dd", HttpStatus.BAD_REQUEST);
                }
            }
            
            // Create the image entity with metadata and save it to the database
            Image image = new Image(file.getOriginalFilename(), filePath.toString(), 
                                   hueSaturationHistogram, rgbHistogram,
                                   tags, category, shotDate, description, author);
            imageDao.create(image);

        } catch (IOException e) {
            return new ResponseEntity<>("Failure to save the image.",  HttpStatus.NO_CONTENT);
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
    public ArrayNode getImageList() {
        List<Image> images = imageDao.retrieveAll();
        ArrayNode nodes = mapper.createArrayNode();
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        SimpleDateFormat shotDateFormat = new SimpleDateFormat("yyyy-MM-dd");

        for (Image image : images) {
            ObjectNode objectNode = mapper.createObjectNode();
            objectNode.put("id", image.getId());
            objectNode.put("name", image.getName());
            objectNode.put("type", getMediaTypeFromExtension(image.getName()).toString());
            objectNode.put("size", image.getSize());
            
            // Add metadata fields
            ArrayNode tagsNode = mapper.createArrayNode();
            if (image.getTags() != null) {
                for (String tag : image.getTags()) {
                    tagsNode.add(tag);
                }
            }
            objectNode.set("tags", tagsNode);
            
            objectNode.put("category", image.getCategory());
            
            if (image.getCreatedAt() != null) {
                objectNode.put("createdAt", image.getCreatedAt().format(dateFormatter));
            }
            
            if (image.getShotDate() != null) {
                objectNode.put("shotDate", shotDateFormat.format(image.getShotDate()));
            }
            
            objectNode.put("description", image.getDescription());
            objectNode.put("author", image.getAuthor());
            
            nodes.add(objectNode);
        }
        return nodes;
    }

    @RequestMapping(value = "/images/{id}/metadata", method = RequestMethod.PUT, produces = "application/json")
    public ResponseEntity<?> updateImageMetadata(
            @PathVariable("id") long id,
            @RequestParam(value = "tags", required = false) String tagsString,
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "shotDate", required = false) String shotDateStr,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "author", required = false) String author) {

        Optional<Image> imageOpt = imageDao.retrieve(id);
        if (!imageOpt.isPresent()) {
            return new ResponseEntity<>("Image not found.", HttpStatus.NOT_FOUND);
        }

        Image image = imageOpt.get();

        // Update tags if provided
        if (tagsString != null) {
            Set<String> tags = new HashSet<>();
            if (!tagsString.isEmpty()) {
                String[] tagArray = tagsString.split(",");
                for (String tag : tagArray) {
                    tags.add(tag.trim());
                }
            }
            image.setTags(tags);
        }

        // Update other metadata if provided
        if (category != null) {
            image.setCategory(category);
        }
        
        if (shotDateStr != null && !shotDateStr.isEmpty()) {
            try {
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                Date shotDate = dateFormat.parse(shotDateStr);
                image.setShotDate(shotDate);
            } catch (ParseException e) {
                return new ResponseEntity<>("Invalid date format. Use yyyy-MM-dd", HttpStatus.BAD_REQUEST);
            }
        }
        
        if (description != null) {
            image.setDescription(description);
        }
        
        if (author != null) {
            image.setAuthor(author);
        }

        // Save the updated image
        imageDao.update(image);

        return new ResponseEntity<>("Image metadata updated successfully.", HttpStatus.OK);
    }
    
    @RequestMapping(value = "/images/search", method = RequestMethod.GET, produces = "application/json")
    public ResponseEntity<?> searchImages(
            @RequestParam(value = "tags", required = false) String tagsString,
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "author", required = false) String author,
            @RequestParam(value = "dateFrom", required = false) String dateFromStr,
            @RequestParam(value = "dateTo", required = false) String dateToStr) {

        List<Image> allImages = imageDao.retrieveAll();
        List<Image> filteredImages = new ArrayList<>(allImages);

        // Filter by tags if provided
        if (tagsString != null && !tagsString.isEmpty()) {
            String[] searchTags = tagsString.split(",");
            filteredImages.removeIf(image -> {
                if (image.getTags() == null || image.getTags().isEmpty()) {
                    return true; // Remove if no tags
                }
                for (String searchTag : searchTags) {
                    if (image.getTags().contains(searchTag.trim())) {
                        return false; // Keep if any tag matches
                    }
                }
                return true; // Remove if no matching tags
            });
        }

        // Filter by category if provided
        if (category != null && !category.isEmpty()) {
            filteredImages.removeIf(image -> 
                image.getCategory() == null || !image.getCategory().equals(category));
        }

        // Filter by author if provided
        if (author != null && !author.isEmpty()) {
            filteredImages.removeIf(image -> 
                image.getAuthor() == null || !image.getAuthor().equals(author));
        }

        // Filter by date range if provided
        if ((dateFromStr != null && !dateFromStr.isEmpty()) || (dateToStr != null && !dateToStr.isEmpty())) {
            try {
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                Date dateFrom = null;
                Date dateTo = null;
                
                if (dateFromStr != null && !dateFromStr.isEmpty()) {
                    dateFrom = dateFormat.parse(dateFromStr);
                }
                
                if (dateToStr != null && !dateToStr.isEmpty()) {
                    dateTo = dateFormat.parse(dateToStr);
                }
                
                final Date finalDateFrom = dateFrom;
                final Date finalDateTo = dateTo;
                
                filteredImages.removeIf(image -> {
                    if (image.getShotDate() == null) {
                        return true; // Remove if no shot date
                    }
                    if (finalDateFrom != null && image.getShotDate().before(finalDateFrom)) {
                        return true; // Remove if before start date
                    }
                    if (finalDateTo != null && image.getShotDate().after(finalDateTo)) {
                        return true; // Remove if after end date
                    }
                    return false; // Keep otherwise
                });
            } catch (ParseException e) {
                return new ResponseEntity<>("Invalid date format. Use yyyy-MM-dd", HttpStatus.BAD_REQUEST);
            }
        }

        // Convert filtered images to JSON response
        ArrayNode responseArray = mapper.createArrayNode();
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        SimpleDateFormat shotDateFormat = new SimpleDateFormat("yyyy-MM-dd");
        
        for (Image image : filteredImages) {
            ObjectNode objectNode = mapper.createObjectNode();
            objectNode.put("id", image.getId());
            objectNode.put("name", image.getName());
            objectNode.put("type", getMediaTypeFromExtension(image.getName()).toString());
            objectNode.put("size", image.getSize());
            
            // Add metadata fields
            ArrayNode tagsNode = mapper.createArrayNode();
            if (image.getTags() != null) {
                for (String tag : image.getTags()) {
                    tagsNode.add(tag);
                }
            }
            objectNode.set("tags", tagsNode);
            
            objectNode.put("category", image.getCategory());
            
            if (image.getCreatedAt() != null) {
                objectNode.put("createdAt", image.getCreatedAt().format(dateFormatter));
            }
            
            if (image.getShotDate() != null) {
                objectNode.put("shotDate", shotDateFormat.format(image.getShotDate()));
            }
            
            objectNode.put("description", image.getDescription());
            objectNode.put("author", image.getAuthor());
            
            responseArray.add(objectNode);
        }

        return ResponseEntity.ok(responseArray);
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
}