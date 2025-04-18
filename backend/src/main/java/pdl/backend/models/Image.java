package pdl.backend.models;

import jakarta.persistence.*;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

@Entity
@Table(name = "images")
public class Image {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String size; // Taille en pixels "largeur x hauteur"

    @Column(nullable = false)
    private String format;

    @Column(nullable = false)
    private String path; // Path to the image file on disk

    @Column(nullable = true, length = 1000)
    private String description;
    
    @Column(nullable = true)
    private String tags;
    
    @Column(nullable = true)
    private String category;

    @Lob
    @Column(name = "hue_saturation", nullable = false)
    private String hueSaturationHistogram;

    @Lob
    @Column(name = "rgb_hist", nullable = false)
    private String rgbHistogram;

    private static Long count = 0L;

    public Image() {
        count++;
    }

    public Image(final String name, final String path, final String hueSaturationHistogram, final String rgbHistogram) {
        this.name = name;
        this.path = path;
        this.size = calculateImageSize(path); // Calculate size in pixels
        this.format = name.substring(name.lastIndexOf(".") + 1);
        this.hueSaturationHistogram = hueSaturationHistogram;
        this.rgbHistogram = rgbHistogram;
        this.description = "";
        this.tags = "";
        this.category = "";
        count++;
    }

    private String calculateImageSize(String filePath) {
        try {
            BufferedImage bufferedImage = ImageIO.read(new File(filePath));
            if (bufferedImage != null) {
                return bufferedImage.getWidth() + "x" + bufferedImage.getHeight();
            }
        } catch (IOException e) {
            return "Unknown";
        }
        return "Unknown";
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(final String name) {
        this.name = name;
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    public String getFormat() {
        return format;
    }

    public void setFormat(String format) {
        this.format = format;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }
    
    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getHueSaturationHistogram() {
        return hueSaturationHistogram;
    }

    public void setHueSaturationHistogram(String hueSaturationHistogram) {
        this.hueSaturationHistogram = hueSaturationHistogram;
    }

    public String getRgbHistogram() {
        return rgbHistogram;
    }

    public void setRgbHistogram(String rgbHistogram) {
        this.rgbHistogram = rgbHistogram;
    }

    public static Long getCount() {
        return count;
    }

    public static void resetCount() {
        count = 0L;
    }
}