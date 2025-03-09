package pdl.backend;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Column;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import jakarta.persistence.*;


@Entity
@Table(name = "images")
public class Image {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String name;

  @Column(nullable = false)
  private Long size;

  @Column(nullable = false)
  private String format;

  @Lob
  @Column(nullable = false)
  private byte[] data;

  // Ajoutez un champ statique count pour suivre le nombre d'images
  private static Long count = 0L;

  // Default constructor required by JPA
  public Image() {
    // Incrémentez le compteur chaque fois qu'une image est créée
    count++;
  }

  public Image(final String name, final byte[] data) {
    this.name = name;
    this.data = data;
    this.size = (long) data.length;  // Taille de l'image
    this.format = name.substring(name.lastIndexOf(".") + 1);
    count++;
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

  public byte[] getData() {
    return data;
  }

  public void setData(byte[] data) {
    this.data = data;
  }

  public Long getSize() {
    return size;
  }

  public void setSize(Long size) {
    this.size = size;
  }

  public String getFormat() {
    return format;
  }

  public void setFormat(String format) {
    this.format = format;
  }

  // Méthodes pour accéder et réinitialiser le compteur
  public static Long getCount() {
    return count;
  }

  public static void resetCount() {
    count = 0L;
  }
}
