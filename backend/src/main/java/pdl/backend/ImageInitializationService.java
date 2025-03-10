package pdl.backend;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import javax.imageio.ImageIO;


@Service
public class ImageInitializationService {

    private final ImageDao imageDao;

    // Supported image file extensions
    private static final Set<String> SUPPORTED_IMAGE_EXTENSIONS = new HashSet<>(
        Arrays.asList(".jpg", ".jpeg", ".png", ".gif", ".bmp")
    );

  


    @Autowired
    public ImageInitializationService(ImageDao imageDao) {
        this.imageDao = imageDao;
    }


    @EventListener(ApplicationReadyEvent.class)
    public void initializeImagesFromDirectory() throws ImageInitializationException {
        // Define the images directory path
        Path imagesDirectoryPath = Paths.get("images");

        // Check if images directory exists
        if (!Files.exists(imagesDirectoryPath)) {
            throw new ImageInitializationException("Images directory does not exist. Please create a 'images' directory.");
        }

        // Check if images directory is actually a directory
        
        
        if (!Files.exists(imagesDirectoryPath)) {
            try {
                Files.createDirectories(imagesDirectoryPath);
            } catch (IOException e) {
                throw new ImageInitializationException("Failed to create 'images' directory: " + e.getMessage());
            }
        }
       
        try {
            // List and process image files
            Files.list(imagesDirectoryPath)
                .filter(this::isImageFile)
                .forEach(this::processImageFile);
        } catch (IOException e) {
            throw new ImageInitializationException("Error reading images directory: " + e.getMessage());
        }
    }

    /**
     * Check if the file is an image based on file extension
     */
    private boolean isImageFile(Path filePath) {
         String fileName = filePath.getFileName().toString();
         String extension = fileName.substring(fileName.lastIndexOf(".")).toLowerCase();
        return SUPPORTED_IMAGE_EXTENSIONS.contains(extension);

    }

    /**
     * Process and load an individual image file
     */
    private void processImageFile(Path imagePath) {
        try {
            byte[] imageData = Files.readAllBytes(imagePath);
            String imageName = imagePath.getFileName().toString();
    
            // Vérification si l'image peut être lue
            BufferedImage testImage = ImageIO.read(new ByteArrayInputStream(imageData));
            if (testImage == null) {
                System.err.println("Skipping invalid image file: " + imageName);
                return; // Ne pas insérer d'image invalide dans la BD
            }
    
            // Calculate descriptors
            String hueSaturationHistogram = ImageCalc.calculateHueSaturationHistogram(imageData);
            String rgbHistogram = ImageCalc.calculateRgbHistogram(imageData);
    
            Image image = new Image(imageName, imageData, hueSaturationHistogram, rgbHistogram);
            imageDao.create(image);
        } catch (IOException e) {
            System.err.println("Could not read image file: " + imagePath + " - " + e.getMessage());
        }
    }
    
    /**
     * Custom exception for image initialization errors
     */
    public static class ImageInitializationException extends Exception {
        public ImageInitializationException(String message) {
            super(message);
        }
    }
}