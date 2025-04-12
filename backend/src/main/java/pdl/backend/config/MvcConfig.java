package pdl.backend.config;


import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class MvcConfig implements WebMvcConfigurer {

    /**
     * Mapping pour les images de profil stock es dans le dossier `upload/profile-photos/`.
     * L'URL pour acc der   une image de profil est de la forme `/upload/profile-photos/[nom_fichier]`.
     * Par exemple, si un utilisateur a une image de profil nomm e `user1.jpg`,
     * l'URL pour acc der   cette image est `/upload/profile-photos/user1.jpg`.
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/upload/profile-photos/**")
        .addResourceLocations("file:upload/profile-photos/");  // Chemin relatif
    }
}
