package pdl.backend.controllers;

import pdl.backend.models.User;
import pdl.backend.repositories.UserRepository;
import pdl.backend.services.AuthService;
import pdl.backend.dto.AuthRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

/**
 * Contrôleur de gestion de l'authentification des utilisateurs.
 * 
 * Ce contrôleur expose des endpoints pour l'enregistrement, la connexion et la déconnexion des utilisateurs.
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final AuthService authService;

    /**
     * Enregistre un nouvel utilisateur.
     * 
     * @param request Objet contenant le nom d'utilisateur et le mot de passe.
     * @return Une réponse HTTP indiquant si l'inscription a réussi ou échoué.
     */
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody AuthRequest request) {
        System.out.println("➡️ Tentative d'enregistrement : " + request.getUsername());

        Optional<User> existingUser = userRepository.findByUsername(request.getUsername());
        if (existingUser.isPresent()) {
            return ResponseEntity.badRequest().body("Username already exists");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole("ROLE_USER");

        userRepository.save(user);

        return ResponseEntity.status(HttpStatus.CREATED).body("User registered successfully");
    }

    /**
     * Authentifie un utilisateur et renvoie un message de succès ou d'échec.
     * 
     * @param request Objet contenant le nom d'utilisateur et le mot de passe.
     * @return Une réponse HTTP avec un message de succès ou une erreur d'authentification.
     */
    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@RequestBody AuthRequest request) {
        try {
            System.out.println("➡️ Tentative de connexion : " + request.getUsername());
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
            System.out.println("✅ Connexion réussie !");
            return ResponseEntity.ok("Login successful");
        } catch (Exception ex) {
            System.out.println("❌ Échec de connexion pour : " + request.getUsername());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid username or password");
        }
    }

    /**
     * Déconnecte un utilisateur.
     * 
     * ⚠️ Comme l'application est **stateless**, la déconnexion consiste uniquement à demander
     * au client de supprimer son token d'authentification côté frontend.
     * 
     * @return Une réponse HTTP indiquant que la déconnexion est réussie.
     */
    
    @PostMapping("/logout")
    public ResponseEntity<?> logoutUser() {
        System.out.println("➡️ Déconnexion demandée");
        return ResponseEntity.ok("Logout successful. Please delete your token on the client side.");
    }
}
