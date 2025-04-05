package pdl.backend.controllers;

import pdl.backend.models.User;
import pdl.backend.repositories.UserRepository;
import pdl.backend.security.JwtUtils;
import pdl.backend.services.AuthService;
import pdl.backend.dto.AuthRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;


import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Contrôleur de gestion de l'authentification des utilisateurs.
 * 
 * Ce contrôleur expose des endpoints pour l'enregistrement, la connexion et la déconnexion des utilisateurs.
 * Les principales fonctionnalités offertes sont les suivantes :
 * - Enregistrement d'un nouvel utilisateur avec validation des mots de passe.
 * - Connexion d'un utilisateur avec vérification des identifiants.
 * - Déconnexion d'un utilisateur (suppression du token côté frontend).
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

/**
     * Enregistre un nouvel utilisateur avec validation des mots de passe.
     * 
     * Cette méthode permet d'enregistrer un utilisateur avec un nom d'utilisateur et un mot de passe.
     * Elle vérifie que le mot de passe et la confirmation du mot de passe sont identiques avant de procéder
     * à l'enregistrement. Elle vérifie également si le nom d'utilisateur existe déjà dans la base de données.
     * 
     * @param request Objet contenant le nom d'utilisateur, le mot de passe et la confirmation du mot de passe.
     * @return Une réponse HTTP indiquant si l'inscription a réussi ou échoué :
     *         - Si les mots de passe ne correspondent pas : retour d'une erreur avec message "Passwords do not match".
     *         - Si le nom d'utilisateur existe déjà : retour d'une erreur avec message "Username already exists".
     *         - Si l'enregistrement est réussi : retour avec message "User registered successfully" (code HTTP 201).
     */
   
    
     @PostMapping(value = "/register", consumes = "multipart/form-data")
     public ResponseEntity<?> registerUser(@ModelAttribute AuthRequest request) {
         if (!request.getPassword().equals(request.getConfirmPassword())) {
             return ResponseEntity.badRequest().body("Passwords do not match");
         }
 
         if (userRepository.findByUsername(request.getUsername()).isPresent()) {
             return ResponseEntity.badRequest().body("Username already exists");
         }
 
         User user = new User();
         user.setUsername(request.getUsername());
         user.setPassword(passwordEncoder.encode(request.getPassword()));
         user.setRole("ROLE_USER");
 
         // Stockage de la photo de profil
         if (request.getProfilePicture() != null && !request.getProfilePicture().isEmpty()) {
             try {
                String uploadDir = "uploads/profile-photos"; // Dossier spécifique
                Path uploadPath = Paths.get(uploadDir);
 
                 if (!Files.exists(uploadPath)) {
                     Files.createDirectories(uploadPath); // création du dossier s'il n'existe pas
                 }
 
                 String fileName = request.getProfilePicture().getOriginalFilename();
                 Path filePath = uploadPath.resolve(fileName);
                 Files.write(filePath, request.getProfilePicture().getBytes());
 
                 user.setProfilePicturePath(filePath.toString()); // Enregistrement du chemin dans la base
             } catch (IOException e) {
                 return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error processing profile picture");
             }
         }
 
         userRepository.save(user);
         return ResponseEntity.status(HttpStatus.CREATED).body("User registered successfully");
     }
    
    /**
     * Authentifie un utilisateur en utilisant ses identifiants.
     * 
     * Cette méthode permet à un utilisateur de se connecter en fournissant son nom d'utilisateur et son mot de passe.
     * Elle authentifie l'utilisateur en utilisant le gestionnaire d'authentification et renvoie un message de succès ou d'échec.
     * 
     * @param request Objet contenant le nom d'utilisateur et le mot de passe.
     * @return Une réponse HTTP indiquant si la connexion a réussi ou échoué :
     *         - Si la connexion est réussie : retour d'un message "Login successful" (code HTTP 200).
     *         - Si la connexion échoue (identifiants invalides) : retour d'un message "Invalid username or password" (code HTTP 401).
     */
  
     @PostMapping("/login")
     public ResponseEntity<?> loginUser(@RequestBody AuthRequest request) {
         Optional<User> userOpt = userRepository.findByUsername(request.getUsername());


         System.out.println("➡️ Tentative de connexion avec l'utilisateur : " + request.getUsername());

         if (userOpt.isEmpty()) {
             return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid username ");
         }
     
         System.out.println("➡️ Utilisateur trouvé : " + userOpt.get().getUsername());

         User user = userOpt.get();
     
         // Vérifier si le mot de passe en clair correspond au mot de passe crypté
         if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
             return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid  password");
         }
         System.out.println("➡️ Mot de passe valide pour l'utilisateur : " + user.getUsername());

         // Si l'authentification réussit, générer le token JWT
         String token = jwtUtils.generateToken(user.getUsername());
         System.out.println("Generated token: " + token);
              
         Map<String, String> response = new HashMap<>();
         response.put("message", "Login successful");
         response.put("token", token);
     
         return ResponseEntity.ok().body(response); 
        }
     
    /**
     * Déconnecte un utilisateur.
     * 
     * Comme l'application est **stateless**, la déconnexion ne supprime pas de session côté serveur.
     * Elle consiste simplement à demander au client de supprimer son token d'authentification.
     * 
     * @return Une réponse HTTP indiquant que la déconnexion a réussi :
     *         Retour avec message "Logout successful. Please delete your token on the client side."
     */
    @PostMapping("/logout")
    public ResponseEntity<?> logoutUser() {
        System.out.println("➡️ Déconnexion demandée");
        return ResponseEntity.ok("Logout successful. Please delete your token on the client side.");
    }

    /*
     * 
     * 
     */
    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(@AuthenticationPrincipal UserDetails userDetails) {
        Optional<User> optionalUser = userRepository.findByUsername(userDetails.getUsername());

        if (optionalUser.isEmpty()) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "User not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }

        User user = optionalUser.get();
        Map<String, String> response = new HashMap<>();
        response.put("username", user.getUsername());
        response.put("profilePicturePath", user.getProfilePicturePath() != null ? user.getProfilePicturePath() : "");

        return ResponseEntity.ok(response);
    }

}
