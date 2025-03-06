package pdl.backend;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import java.util.Optional;

@Repository
public class ImageDao implements Dao<Image> {

    private final ImageRepository imageRepository;

    @Autowired
    public ImageDao(ImageRepository imageRepository) {
        this.imageRepository = imageRepository;
        
        // Load initial image
        final ClassPathResource imgFile = new ClassPathResource("test.jpg");
        try {
            byte[] fileContent = Files.readAllBytes(imgFile.getFile().toPath());
            Image img = new Image("test.jpg", fileContent);
            imageRepository.save(img);
        } catch (final IOException e) {
            e.printStackTrace();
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
        img.setName(params[0]);
        imageRepository.save(img);
    }

    @Override
    public void delete(final Image img) {
        imageRepository.delete(img);
    }
}
