package pdl.backend;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.ArrayList;
import java.util.Optional;
import java.util.Comparator;
import java.util.List;

@Repository
public class ImageDao implements Dao<Image> {

    private final ImageRepository imageRepository;

    
    @Autowired
    public ImageDao(ImageRepository imageRepository) {
        this.imageRepository = imageRepository;
    
        // Charger l'image initiale seulement si elle existe
        final ClassPathResource imgFile = new ClassPathResource("test.jpg");
        try {
            if (imgFile.exists()) {  // Vérification ajoutée ici
                byte[] fileContent = Files.readAllBytes(imgFile.getFile().toPath());

                String hueSaturationHistogram = ImageCalc.calculateHueSaturationHistogram(fileContent);
                String rgbHistogram = ImageCalc.calculateRgbHistogram(fileContent);

                Image img = new Image("test.jpg", fileContent, hueSaturationHistogram, rgbHistogram);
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
        if (params.length > 0 && params[0] != null) { // Vérification de params
            img.setName(params[0]);
            imageRepository.save(img);
        } else {
            System.err.println("Update failed: no valid parameters provided.");
        }
    }
    

    @Override
    public void delete(final Image img) {
        imageRepository.delete(img);
    }
  
    // pour effectuer des recherches par le nom 
    public Optional<Image> retrieveByName(String name) {
        return imageRepository.findByName(name);
    }
    //finds the N most similar images to target image in order of similarity based on descriptor
    public List<Image> similarity(Image target, int N, String descriptor) {
            List<Image> allImages = imageRepository.findAll();
            List<Image> similarImages = new ArrayList<>();

            for (Image image : allImages) {
                if (!image.getId().equals(target.getId())) {
                    double distance;
                    if (descriptor.equals("hueSaturation")) {
                        distance = ImageCalc.euclidHistDistance(target.getHueSaturationHistogram(), image.getHueSaturationHistogram());
                    } else if ("rgb".equals(descriptor)) {
                        distance = ImageCalc.euclidHistDistance(target.getRgbHistogram(), image.getRgbHistogram());
                    } else {
                        throw new IllegalArgumentException("Invalid descriptor: " + descriptor);
                    }
                    image.setDistance(distance);
                    similarImages.add(image);
                }
            }

            similarImages.sort(Comparator.comparingDouble(Image::getDistance));

            // Return the top N similar images
            if (similarImages.size() > N) {
                return similarImages.subList(0, N);
            } else {
                return similarImages;
        }
        }
 }
