package pdl.backend.config;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import pdl.backend.models.Role;
import pdl.backend.models.TypeRole;
import pdl.backend.repositories.RoleRepository;

/**
 * Classe d'initialisation des rôles de l'application.
 * Cette classe est responsable de la création des rôles par défaut dans la base de données
 * lors du démarrage de l'application.
 */
// @Component est une annotation Spring qui indique que cette classe est un composant
// Spring et qu'elle doit être gérée par le conteneur Spring.
// @PostConstruct est une annotation qui indique que la méthode initRoles() doit être    
// appelée aprés la construction de l'objet.
@Component
public class RoleInitializer {

    @Autowired
    private RoleRepository roleRepository;

    @PostConstruct
    public void initRoles() {
        if (!roleRepository.existsByName(TypeRole.ROLE_USER)) {
            roleRepository.save(new Role(TypeRole.ROLE_USER));
        }
        if (!roleRepository.existsByName(TypeRole.ROLE_ADMIN)) {
            roleRepository.save(new Role(TypeRole.ROLE_ADMIN));
        }
        if (!roleRepository.existsByName(TypeRole.ROLE_MODERATOR)) {
            roleRepository.save(new Role(TypeRole.ROLE_MODERATOR));
        }
    }
}
