package pdl.backend.config;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import pdl.backend.models.Role;
import pdl.backend.models.TypeRole;
import pdl.backend.repositories.RoleRepository;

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
