package pdl.backend.models;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;


@Entity
@Table(name = "users", 
       uniqueConstraints = { 
         @UniqueConstraint(columnNames = "username"),
         @UniqueConstraint(columnNames = "email") 
       })
public class User {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @NotBlank(message = "Le nom d'utilisateur ne peut pas être vide")
  @Size(max = 20, message = "Le nom d'utilisateur doit contenir au maximum 20 caractères")
  private String username;

  @NotBlank(message = "L'email ne peut pas être vide")
  @Size(max = 50, message = "L'email doit contenir au maximum 50 caractères")
  @Email(message = "Le format de l'email est invalide (ex: user@example.com)")
  private String email;

  @NotBlank(message = "Le mot de passe ne peut pas être vide")
  @Size(min = 8, max = 120, message = "Le mot de passe doit faire entre 8 et 120 caractères")
  @Pattern(
    regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?]).+$",
    message = "Le mot de passe doit contenir au moins une majuscule, une minuscule, un chiffre et un caractère spécial"
  )
  private String password;

  private String profilePicturePath;

  private LocalDateTime dateInscription;

  @ManyToMany(fetch = FetchType.LAZY)
  @JoinTable(name = "user_roles", 
             joinColumns = @JoinColumn(name = "user_id"), 
             inverseJoinColumns = @JoinColumn(name = "role_id"))
  private Set<Role> roles = new HashSet<>();

  public User() {
  }

  public User(String username, String email, String password) {
    this.username = username;
    this.email = email;
    this.password = password;
    this.dateInscription = LocalDateTime.now();
  }

  // Getters & Setters

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getUsername() {
    return username;
  }

  public void setUsername(String username) {
    this.username = username;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public String getPassword() {
    return password;
  }

  public void setPassword(String password) {
    this.password = password;
  }

  public Set<Role> getRoles() {
    return roles;
  }

  public void setRoles(Set<Role> roles) {
    this.roles = roles;
  }

  public String getProfilePicturePath() {
    return profilePicturePath;
  }

  public void setProfilePicturePath(String profilePicturePath) {
    this.profilePicturePath = profilePicturePath;
  }

  public LocalDateTime getDateInscription() {
    return dateInscription;
  }

  public void setDateInscription(LocalDateTime dateInscription) {
    this.dateInscription = dateInscription;
  }
}
