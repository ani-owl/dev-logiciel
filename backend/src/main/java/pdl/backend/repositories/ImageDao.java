package pdl.backend.repositories;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import pdl.backend.models.Image;
import pdl.backend.util.ImageCalc;
import pdl.backend.repositories.*;


@Repository
public class ImageDao implements Dao<Image> {

    private final ImageRepository imageRepository;

    @Autowired
    public ImageDao(ImageRepository imageRepository) {
        this.imageRepository = imageRepository;

        // Load the initial image from the classpath if it exists
        final ClassPathResource imgFile = new ClassPathResource("test.jpg");
        try {
            if (imgFile.exists()) { // Check if the file exists
                Path filePath = imgFile.getFile().toPath();
                String absolutePath = filePath.toAbsolutePath().toString();

                // Calculate histograms
                byte[] fileContent = Files.readAllBytes(filePath);
                String hueSaturationHistogram = ImageCalc.calculateHueSaturationHistogram(fileContent);
                String rgbHistogram = ImageCalc.calculateRgbHistogram(fileContent);

                // Create the Image object with the file path
                Image img = new Image("test.jpg", absolutePath, hueSaturationHistogram, rgbHistogram);
                imageRepository.save(img);
            } else {
                System.err.println("Warning: test.jpg not found in classpath.");
            }
        } catch (final IOException e) {
            System.err.println("Error loading test.jpg: " + e.getMessage());
        }
    }

    @Override
    public Optional<Image> retrieve(final long id) {
        return imageRepository.findById(id);
    }

    @Override
    public List<Image> retrieveAll() {
        return imageRepository.findAll();
    }

    @Override
    public void create(final Image img) {
        imageRepository.save(img);
    }

    @Override
    public void update(final Image img, final String[] params) {
        if (params.length > 0 && params[0] != null) { // Check for valid parameters
            img.setName(params[0]);
            imageRepository.save(img);
        } else {
            System.err.println("Update failed: no valid parameters provided.");
        }
    }
    
    // Surcharge de la méthode update pour accepter uniquement un objet Image
    // Cette méthode est utilisée pour mettre à jour les métadonnées d'image
    public void update(final Image img) {
        imageRepository.save(img);
    }

    @Override
    public void delete(final Image img) {
        // Delete the image file from disk
        File imageFile = new File(img.getPath());
        if (imageFile.exists() && imageFile.delete()) {
            System.out.println("Image file deleted from disk: " + img.getPath());
        } else {
            System.err.println("Failed to delete image file from disk: " + img.getPath());
        }

        // Delete the image metadata from the database
        imageRepository.delete(img);
    }

    // Retrieve an image by its name
    public Optional<Image> retrieveByName(String name) {
        return imageRepository.findByName(name);
    }
}