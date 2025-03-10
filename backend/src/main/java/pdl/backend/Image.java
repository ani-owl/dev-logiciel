package pdl.backend; 

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

@Entity
@Table(name = "images")
public class Image {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String name;

  @Column(nullable = false)
  private String size;  // Taille en pixels "largeur x hauteur"

  @Column(nullable = false)
  private String format;

  // @Lob
  // @Column(nullable = false)
   private byte[] data;

  @Lob
  @Column(name = "hue_saturation", nullable = false)
  private String hueSaturationHistogram;

  @Lob
  @Column(name = "rgb_hist", nullable = false)
  private String rgbHistogram;

  @Transient
  private double distance;

  // Ajoutez un champ statique count pour suivre le nombre d'images
  private static Long count = 0L;

  public Image() {
    count++;
  }

  public Image(final String name, final byte[] data, final String hueSaturationHistogram, final String rgbHistogram) {
    this.name = name;
    this.data = data;
    this.size = calculateImageSize(data); // Calcule taille en pixels
    this.format = name.substring(name.lastIndexOf(".") + 1);
    this.hueSaturationHistogram = hueSaturationHistogram;
    this.rgbHistogram = rgbHistogram;
    count++;
  }

  private String calculateImageSize(byte[] imageData) {
    try {
      BufferedImage bufferedImage = ImageIO.read(new ByteArrayInputStream(imageData));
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

  // public byte[] getData() {
  //   return data;
  // }

  // public void setData(byte[] data) {
  //   this.data = data;
  // }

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

  public void setDistance(double distance) {
    this.distance = distance;
  }

  public double getDistance() {
    return distance;
  }

  // Méthodes pour accéder et réinitialiser le compteur
  public static Long getCount() {
    return count;
  }

  public static void resetCount() {
    count = 0L;
  }
}