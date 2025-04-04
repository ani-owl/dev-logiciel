package pdl.backend.dto;

import org.springframework.web.multipart.MultipartFile;

public class AuthRequest {
    private String username;
    private String password;
    private String confirmPassword; 
      private MultipartFile profilePicture;
    // Getters et setters
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }

    public MultipartFile getProfilePicture() {
        return profilePicture;
    }
    
    public void setProfilePicture(MultipartFile profilePicture) {
        this.profilePicture = profilePicture;
    }
    
}

