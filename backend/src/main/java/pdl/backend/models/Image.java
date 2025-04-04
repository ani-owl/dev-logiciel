package pdl.backend.models;

import jakarta.persistence.*;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;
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

    @Lob
    @Column(name = "hue_saturation", nullable = false)
    private String hueSaturationHistogram;

    @Lob
    @Column(name = "rgb_hist", nullable = false)
    private String rgbHistogram;
    
    @ElementCollection
    @CollectionTable(name = "image_tags", joinColumns = @JoinColumn(name = "image_id"))
    @Column(name = "tag")
    private Set<String> tags = new HashSet<>();
    
    @Column(name = "category")
    private String category;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "shot_date")
    private Date shotDate;
    
    @Column(name = "description", length = 1000)
    private String description;
    
    @Column(name = "author")
    private String author;

    private static Long count = 0L;

    public Image() {
        this.createdAt = LocalDateTime.now();
        count++;
    }

    public Image(final String name, final String path, final String hueSaturationHistogram, final String rgbHistogram) {
        this.name = name;
        this.path = path;
        this.size = calculateImageSize(path); // Calculate size in pixels
        this.format = name.substring(name.lastIndexOf(".") + 1);
        this.hueSaturationHistogram = hueSaturationHistogram;
        this.rgbHistogram = rgbHistogram;
        this.createdAt = LocalDateTime.now();
        count++;
    }
    
    public Image(final String name, final String path, final String hueSaturationHistogram, final String rgbHistogram,
                 Set<String> tags, String category, Date shotDate, String description, String author) {
        this.name = name;
        this.path = path;
        this.size = calculateImageSize(path);
        this.format = name.substring(name.lastIndexOf(".") + 1);
        this.hueSaturationHistogram = hueSaturationHistogram;
        this.rgbHistogram = rgbHistogram;
        this.tags = tags != null ? tags : new HashSet<>();
        this.category = category;
        this.createdAt = LocalDateTime.now();
        this.shotDate = shotDate;
        this.description = description;
        this.author = author;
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
    
    public Set<String> getTags() {
        return tags;
    }
    
    public void setTags(Set<String> tags) {
        this.tags = tags;
    }
    
    public void addTag(String tag) {
        if (this.tags == null) {
            this.tags = new HashSet<>();
        }
        this.tags.add(tag);
    }
    
    public void removeTag(String tag) {
        if (this.tags != null) {
            this.tags.remove(tag);
        }
    }
    
    public String getCategory() {
        return category;
    }
    
    public void setCategory(String category) {
        this.category = category;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public Date getShotDate() {
        return shotDate;
    }
    
    public void setShotDate(Date shotDate) {
        this.shotDate = shotDate;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getAuthor() {
        return author;
    }
    
    public void setAuthor(String author) {
        this.author = author;
    }
}