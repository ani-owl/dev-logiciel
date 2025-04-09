package pdl.backend.controllers;

import pdl.backend.models.User;
import pdl.backend.repositories.UserRepository;
import pdl.backend.security.JwtUtils;
import pdl.backend.models.Role;
import pdl.backend.models.TypeRole;
import pdl.backend.repositories.RoleRepository;
import pdl.backend.security.JwtResponse;
import pdl.backend.services.UserDetailsImpl;
import pdl.backend.dto.AuthRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequiredArgsConstructor
public class AuthController {

    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    UserRepository userRepository;

    @Autowired
    RoleRepository roleRepository;

    @Autowired
    PasswordEncoder encoder;

    @Autowired
    JwtUtils jwtUtils;

    /**
     * Méthode pour la connexion de l'utilisateur
     */
    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@RequestBody AuthRequest authRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(authRequest.getUsername(), authRequest.getPassword())
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication);

        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        List<String> roles = userDetails.getAuthorities().stream()
                .map(item -> item.getAuthority())
                .collect(Collectors.toList());

        JwtResponse jwtResponse = new JwtResponse(
                jwt,
                userDetails.getId(),
                userDetails.getUsername(),
                userDetails.getEmail(),
                roles,
                userDetails.getDateInscription(),
                userDetails.getProfilePicturePath()
        );

        return ResponseEntity.ok(jwtResponse);
    }

    /**
     * Méthode pour l'enregistrement d'un nouvel utilisateur
     */
    
        
@PostMapping(value = "/register", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
public ResponseEntity<?> registerUser(
    @RequestParam("username") String username,
    @RequestParam("email") String email,
    @RequestParam("password") String password,
    @RequestParam(value = "roles", required = false) Set<String> strRoles,
    @RequestParam(value = "photo", required = false) MultipartFile file
) {
    try {
        // Vérification de l'existence du nom d'utilisateur
        if (userRepository.existsByUsername(username)) {
            return ResponseEntity.badRequest().body("Error: Username is already taken!");
        }

        // Vérification de l'existence de l'email
        if (userRepository.existsByEmail(email)) {
            return ResponseEntity.badRequest().body("Error: Email is already in use!");
        }

        // Création de l'utilisateur
        User user = new User(username, email, encoder.encode(password));

        // Gestion de l'image de profil si présente
        if (file != null && !file.isEmpty()) {
            String uploadDir = "upload/photo_profile"; // Dossier de stockage des images
            Files.createDirectories(Paths.get(uploadDir)); // Création du dossier s'il n'existe pas

            // Génération d'un nom de fichier unique pour éviter les collisions
            String uniqueFileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
            Path filePath = Paths.get(uploadDir, uniqueFileName);

            // Sauvegarde du fichier dans le dossier
            Files.write(filePath, file.getBytes());

            // On sauvegarde le chemin du fichier (nom du fichier) dans l'utilisateur
            user.setProfilePicturePath(uniqueFileName);
        }

        // Gestion des rôles
        Set<Role> roles = new HashSet<>();
        if (strRoles == null || strRoles.isEmpty()) {
            Role userRole = roleRepository.findByName(TypeRole.ROLE_USER)
                    .orElseThrow(() -> new RuntimeException("Error: Role not found."));
            roles.add(userRole);
        } else {
            for (String role : strRoles) {
                Role r = switch (role) {
                    case "admin" -> roleRepository.findByName(TypeRole.ROLE_ADMIN)
                            .orElseThrow(() -> new RuntimeException("Error: Role not found."));
                    case "mod" -> roleRepository.findByName(TypeRole.ROLE_MODERATOR)
                            .orElseThrow(() -> new RuntimeException("Error: Role not found."));
                    default -> roleRepository.findByName(TypeRole.ROLE_USER)
                            .orElseThrow(() -> new RuntimeException("Error: Role not found."));
                };
                roles.add(r);
            }
        }

        user.setRoles(roles);
        userRepository.save(user);

        return ResponseEntity.ok("User registered successfully!");
    } catch (IOException e) {
        return ResponseEntity.status(500).body("Error saving profile picture: " + e.getMessage());
    } catch (Exception e) {
        return ResponseEntity.status(500).body("Error occurred: " + e.getMessage());
    }
}


@GetMapping("/profile")
public ResponseEntity<?> getUserProfile() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    if (authentication == null || !authentication.isAuthenticated()) {
        return ResponseEntity.status(401).body("Non authentifié");
    }

    // Vérification cruciale du type
    if (!(authentication.getPrincipal() instanceof UserDetailsImpl)) {
        return ResponseEntity.status(403).body("Type d'authentification invalide");
    }

    UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();

    // Le chemin complet de la photo de profil
    String profilePictureUrl = "upload/photo_profile/" + userDetails.getProfilePicturePath();

    AuthRequest userProfile = new AuthRequest();
    userProfile.setUsername(userDetails.getUsername());
    userProfile.setEmail(userDetails.getEmail());
    userProfile.setProfilePicturePath(profilePictureUrl); 
    userProfile.setDateInscription(userDetails.getDateInscription());
    userProfile.setRole(
        userDetails.getAuthorities().stream()
            .map(auth -> auth.getAuthority())
            .collect(Collectors.toSet())
    );

    return ResponseEntity.ok(userProfile);
}


 @PutMapping("/profile/update")
public ResponseEntity<?> updateUserProfile(@RequestBody AuthRequest updateRequest) {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    if (authentication == null || !authentication.isAuthenticated()) {
        return ResponseEntity.status(401).body("Non authentifié");
    }

    UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
    User user = userRepository.findById(userDetails.getId())
        .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé."));

    // Mettre à jour les champs si présents dans la requête
    if (updateRequest.getUsername() != null && !updateRequest.getUsername().isBlank()) {
        if (!updateRequest.getUsername().equals(user.getUsername()) &&
            userRepository.existsByUsername(updateRequest.getUsername())) {
            return ResponseEntity.badRequest().body("Erreur : le nom d'utilisateur est déjà pris.");
        }
        user.setUsername(updateRequest.getUsername());
    }

    if (updateRequest.getEmail() != null && !updateRequest.getEmail().isBlank()) {
        if (!updateRequest.getEmail().equals(user.getEmail()) &&
            userRepository.existsByEmail(updateRequest.getEmail())) {
            return ResponseEntity.badRequest().body("Erreur : l'email est déjà utilisé.");
        }
        user.setEmail(updateRequest.getEmail());
    }

    if (updateRequest.getProfilePicturePath() != null) {
        user.setProfilePicturePath(updateRequest.getProfilePicturePath());
    }

    userRepository.save(user);
    return ResponseEntity.ok("Profil mis à jour avec succès.");
}


@PostMapping("/logout")
public ResponseEntity<?> logoutUser() {
    SecurityContextHolder.clearContext(); // Supprime le contexte d'authentification
    return ResponseEntity.ok("Déconnexion réussie.");
}



}

