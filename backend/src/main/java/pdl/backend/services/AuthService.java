package pdl.backend.services;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import java.util.List;
import pdl.backend.repositories.UserRepository;
import pdl.backend.models.User;
import org.springframework.stereotype.Service;

/**
 * **Service d'authentification des utilisateurs.**
 *
 * Cette classe implémente {@link UserDetailsService} pour charger un utilisateur
 * depuis la base de données en fonction de son nom d'utilisateur.
 */
@Service
public class AuthService implements UserDetailsService {

    private final UserRepository userRepository;

    /**
     * **Constructeur du service d'authentification.**
     *
     * @param userRepository Le repository pour accéder aux données des utilisateurs.
     */
    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * **Charge un utilisateur par son nom d'utilisateur.**
     *
     * Cette méthode est utilisée par Spring Security pour récupérer les informations
     * d'un utilisateur lors de l'authentification.
     *
     * @param username Le nom d'utilisateur à rechercher.
     * @return Un objet {@link UserDetails} contenant les informations de l'utilisateur.
     * @throws UsernameNotFoundException Si l'utilisateur n'est pas trouvé en base de données.
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));

        // Retourne un UserDetails avec le rôle approprié (par défaut : "ROLE_USER" si aucun rôle n'est défini)
        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                user.getRole() != null 
                        ? List.of(new SimpleGrantedAuthority(user.getRole())) 
                        : List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );
    }
}
