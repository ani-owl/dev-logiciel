package pdl.backend;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.Set;      
import java.util.HashSet;   
import java.util.Arrays;    
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.Files;
import java.io.IOException;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import javax.imageio.ImageIO;
import java.util.ArrayList;
import java.util.Comparator;




import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@RestController
public class ImageController {

  @Autowired
  private ObjectMapper mapper;

  private final ImageDao imageDao;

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
    Optional<Image> image = imageDao.retrieve(id);

    if (image.isPresent()) {
        String fileExtension = image.get().getName().substring(image.get().getName().lastIndexOf("."));
        MediaType mediaType = getMediaTypeFromExtension(fileExtension);
        
        return ResponseEntity.ok().contentType(mediaType).body(image.get().getData());
    } else {
        return new ResponseEntity<>("Image id=" + id + " not found.\n", HttpStatus.NOT_FOUND);
    }
}


private MediaType getMediaTypeFromExtension(String filename) {
    int lastDotIndex = filename.lastIndexOf(".");
    if (lastDotIndex == -1 || lastDotIndex == filename.length() - 1) {
        return MediaType.APPLICATION_OCTET_STREAM; // Format inconnu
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
 
  @RequestMapping(value = "/images/{id}", method = RequestMethod.DELETE)
public ResponseEntity<?> deleteImage(@PathVariable("id") long id) {
    Optional<Image> image = imageDao.retrieve(id);

    if (image.isPresent()) {
        // Supprimer l'image de la base de données
        imageDao.delete(image.get());

        // Supprimer le fichier correspondant dans le dossier images
        Path imagePath = Paths.get("images", image.get().getName());
        try {
            Files.delete(imagePath);  // Supprime le fichier physique
        } catch (IOException e) {
            return new ResponseEntity<>("Failed to delete the image file from the server.\n", HttpStatus.INTERNAL_SERVER_ERROR);
        }

        return new ResponseEntity<>("Image id=" + id + " deleted.\n", HttpStatus.OK);
    } else {
        return new ResponseEntity<>("Image id=" + id + " not found.\n", HttpStatus.NOT_FOUND);
    }
}


  
@RequestMapping(value = "/images", method = RequestMethod.POST)
public ResponseEntity<?> addImage(@RequestParam("file") MultipartFile file, RedirectAttributes redirectAttributes) {
    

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
        Path directoryPath = Paths.get("images");
        if (!Files.exists(directoryPath)) {
            Files.createDirectories(directoryPath);  // Crée le répertoire
        }

        // Vérifier si le fichier existe déjà sur le serveur
        Path path = Paths.get(directoryPath.toString(), file.getOriginalFilename());
        

        Files.write(path, file.getBytes()); // Enregistrer le fichier sur le serveur

         // Calculate descriptors
         String hueSaturationHistogram = ImageCalc.calculateHueSaturationHistogram(file.getBytes());
         String rgbHistogram = ImageCalc.calculateRgbHistogram(file.getBytes());
 
        // Créer l'image et la sauvegarder dans la base de données
        Image image = new Image(file.getOriginalFilename(), file.getBytes(), hueSaturationHistogram, rgbHistogram);
        imageDao.create(image);
    } catch (IOException e) {
        return new ResponseEntity<>("Failure to read file", HttpStatus.NO_CONTENT);
    }
    return new ResponseEntity<>("Image uploaded", HttpStatus.CREATED);
}


  @RequestMapping(value = "/images", method = RequestMethod.GET, produces = "application/json")
  @ResponseBody
  public ArrayNode getImageList() {
      List<Image> images = imageDao.retrieveAll();
      ArrayNode nodes = mapper.createArrayNode();
      
      for (Image image : images) {
          ObjectNode objectNode = mapper.createObjectNode();
          objectNode.put("id", image.getId());
          objectNode.put("name", image.getName());
          objectNode.put("type", getMediaTypeFromExtension(image.getName()).toString());
          
          // Lire les dimensions de l’image
          try {
              BufferedImage bufferedImage = ImageIO.read(new ByteArrayInputStream(image.getData()));
              if (bufferedImage != null) {
                  int width = bufferedImage.getWidth();
                  int height = bufferedImage.getHeight();
                  objectNode.put("size", width + "x" + height);
              } else {
                  objectNode.put("size", "Unknown");
              }
          } catch (IOException e) {
              objectNode.put("size", "Error reading size");
          }
  
          nodes.add(objectNode);
      }
      return nodes;
  }
  

  @RequestMapping(value = "/images/{id}/similar", method = RequestMethod.GET, produces = "application/json")
  public ResponseEntity<?> getSimilarImages(
      @PathVariable("id") long id,
      @RequestParam("number") int number,
      @RequestParam("descriptor") String descriptor) {
  
      // si un parametre n est pas valide on renvoiel'err  600
      if (descriptor == null || descriptor.isEmpty()) {
          return new ResponseEntity<>("Le paramètre 'descriptor' est manquant ou invalide.\n", HttpStatus.valueOf(600)); // Utilisation du code d'erreur 600
      }
  
      // on verifie si le descripteur est  valide
      if (!"hue".equals(descriptor) && !"rgb".equals(descriptor)) {
          return new ResponseEntity<>("Descripteur invalide. Utilisez 'hue' ou 'rgb'.\n", HttpStatus.BAD_REQUEST);
      }
  
      // on recupere l'imaged e ref 
      Optional<Image> imageOpt = imageDao.retrieve(id);
      if (!imageOpt.isPresent()) {
          return new ResponseEntity<>("Image non trouvée.\n", HttpStatus.NOT_FOUND);
      }
  
      Image referenceImage = imageOpt.get();
      String referenceDescriptor = "hue".equals(descriptor) ? referenceImage.getHueSaturationHistogram() : referenceImage.getRgbHistogram();
  
      // Récupérer toutes les images
      List<Image> allImages = imageDao.retrieveAll();
      List<SimilarImage> similarImages = new ArrayList<>();
  
      // Comparer l'image  avec les autres images
      for (Image img : allImages) {
          if (img.getId() != referenceImage.getId()) {
              String imgDescriptor = "hue".equals(descriptor) ? img.getHueSaturationHistogram() : img.getRgbHistogram();
              double distance = ImageCalc.calculateEuclideanDistance(referenceDescriptor, imgDescriptor);
              similarImages.add(new SimilarImage(img.getId(), img.getName(), distance));
          }
      }
  
      // Trier les images par distance croissante
      similarImages.sort(Comparator.comparingDouble(SimilarImage::getDistance));
  
      // Limiter le nombre d'images retournees
      similarImages = similarImages.subList(0, Math.min(number, similarImages.size()));
  
      // la réponse JSON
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
  
}