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
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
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


    /**
     * Endpoint pour la connexion d'un utilisateur.
     * 
     * Cette méthode vérifie les informations d'identification de l'utilisateur (nom d'utilisateur et mot de passe),
     * génère un jeton JWT pour l'utilisateur authentifié et retourne ce jeton ainsi que les informations
     * de l'utilisateur (ID, nom, email, rôles, etc.)
     * 
     * @param authRequest Contient le nom d'utilisateur et le mot de passe de l'utilisateur pour l'authentification
     * @return Un objet JwtResponse contenant le jeton d'accès et les informations de l'utilisateur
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
     /**
     * Endpoint pour l'enregistrement d'un nouvel utilisateur.
     * 
     * Cette méthode permet d'enregistrer un nouvel utilisateur, de vérifier si le nom d'utilisateur et l'email
     * existent déjà dans la base de données, de créer un nouvel utilisateur avec les rôles appropriés, et de
     * sauvegarder une photo de profil si elle est fournie.
     * 
     * @param username Le nom d'utilisateur de l'utilisateur à enregistrer
     * @param email L'email de l'utilisateur
     * @param password Le mot de passe de l'utilisateur (qui sera encodé)
     * @param strRoles Les rôles de l'utilisateur sous forme de chaîne (par exemple "user", "admin")
     * @param file La photo de profil de l'utilisateur (optionnelle)
     * @return Une réponse contenant le succès ou l'échec de l'enregistrement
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

        return ResponseEntity.ok("User registered successfully!\n " +
                "Username: " + username + "\n" +
                "Email: " + email + "\n" +
                "Roles: " + strRoles + "\n" +
                "Profile Picture Path: " + user.getProfilePicturePath() + "\n");
    } catch (IOException e) {
        return ResponseEntity.status(500).body("Error saving profile picture: " + e.getMessage());
    } catch (Exception e) {
        return ResponseEntity.status(500).body("Error occurred: " + e.getMessage());
    }
}

  /**
     * Endpoint pour récupérer le profil de l'utilisateur connecté.
     * 
     * Cette méthode permet de récupérer les informations du profil de l'utilisateur actuellement authentifié,
     * y compris le nom d'utilisateur, l'email, la photo de profil et les rôles.
     * 
     * @return Les informations du profil de l'utilisateur connecté
     */


@GetMapping("/profile")
public ResponseEntity<?> getUserProfile() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

    if (authentication == null || 
        !authentication.isAuthenticated() || 
        authentication instanceof AnonymousAuthenticationToken) {
        return ResponseEntity.status(401).body("Non authentifié\n");
    }

    Object principal = authentication.getPrincipal();
    if (!(principal instanceof UserDetailsImpl userDetails)) {
        return ResponseEntity.status(401).body("Authentification invalide\n");
    }

    AuthRequest userProfile = new AuthRequest();
    userProfile.setUsername(userDetails.getUsername());
    userProfile.setEmail(userDetails.getEmail());
    userProfile.setProfilePicturePath(userDetails.getProfilePicturePath());
    userProfile.setDateInscription(userDetails.getDateInscription());
    userProfile.setRole(
        userDetails.getAuthorities().stream()
            .map(GrantedAuthority::getAuthority)
            .collect(Collectors.toSet())
    );

    return ResponseEntity.ok(userProfile);
}



 /**
     * Endpoint pour mettre à jour les informations du profil de l'utilisateur connecté.
     * 
     * Cette méthode permet de modifier les informations du profil de l'utilisateur connecté (nom d'utilisateur, email,
     * photo de profil). Si un des nouveaux champs est déjà pris par un autre utilisateur, une erreur est retournée.
     * 
     * @param updateRequest Contient les nouvelles informations du profil à mettre à jour
     * @return Une réponse indiquant si la mise à jour a réussi ou échoué
     */

 @PutMapping("/profile/update")
public ResponseEntity<?> updateUserProfile(@RequestBody AuthRequest updateRequest) {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    if (authentication == null || !authentication.isAuthenticated()) {
        return ResponseEntity.status(401).body("Non authentifié\n");
    }

    UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
    User user = userRepository.findById(userDetails.getId())
        .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé.\n"));

    // Mettre à jour les champs si présents dans la requête
    if (updateRequest.getUsername() != null && !updateRequest.getUsername().isBlank()) {
        if (!updateRequest.getUsername().equals(user.getUsername()) &&
            userRepository.existsByUsername(updateRequest.getUsername())) {
            return ResponseEntity.badRequest().body("Erreur : le nom d'utilisateur est déjà pris.\n");
        }
        user.setUsername(updateRequest.getUsername());
    }

    if (updateRequest.getEmail() != null && !updateRequest.getEmail().isBlank()) {
        if (!updateRequest.getEmail().equals(user.getEmail()) &&
            userRepository.existsByEmail(updateRequest.getEmail())) {
            return ResponseEntity.badRequest().body("Erreur : l'email est déjà utilisé.\n");
        }
        user.setEmail(updateRequest.getEmail());
    }

    if (updateRequest.getProfilePicturePath() != null) {
        user.setProfilePicturePath(updateRequest.getProfilePicturePath());
    }

    userRepository.save(user);
    return ResponseEntity.ok("Profil mis à jour avec succès.\n");
}


/**
     * Endpoint pour déconnecter un utilisateur.
     * 
     * Cette méthode permet de supprimer le contexte d'authentification de l'utilisateur actuellement connecté
     * et de marquer la déconnexion comme réussie.
     * 
     * @return Un message indiquant que la déconnexion a été effectuée avec succès
     */

     @PostMapping("/logout")
     public ResponseEntity<?> logoutUser() {
         System.out.println("Tentative de déconnexion...");
         SecurityContextHolder.clearContext(); 
         return ResponseEntity.ok("Déconnexion réussie.");
     }
     


@PreAuthorize("hasAuthority('ROLE_ADMIN')")
@GetMapping("/admin/users")
public ResponseEntity<?> getAllUsersForAdmin() {
    List<User> users = userRepository.findAll();

    List<AuthRequest> userList = users.stream().map(user -> {
        AuthRequest dto = new AuthRequest();
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setRole(
            user.getRoles().stream()
                .map(role -> role.getName().name())
                .collect(Collectors.toSet())
        );
        return dto;
    }).collect(Collectors.toList());

    return ResponseEntity.ok(userList);
}
   
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
@DeleteMapping("/admin/users/{id}")
public ResponseEntity<?> deleteUserById(@PathVariable Long id) {
    if (!userRepository.existsById(id)) {
        return ResponseEntity.status(404).body("Utilisateur non trouvé.\n");
    }

    userRepository.deleteById(id);
    return ResponseEntity.ok("Utilisateur supprimé avec succès.\n");
}


@PreAuthorize("hasAuthority('ROLE_ADMIN')")
@PutMapping("/admin/users/{id}/roles")
public ResponseEntity<?> updateUserRoles(
        @PathVariable Long id,
        @RequestBody Set<String> newRoles) {

    User user = userRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé.\n"));

    Set<Role> roles = new HashSet<>();
    for (String role : newRoles) {
        Role r = switch (role) {
            case "admin" -> roleRepository.findByName(TypeRole.ROLE_ADMIN)
                    .orElseThrow(() -> new RuntimeException("Rôle introuvable.\n"));
            case "mod" -> roleRepository.findByName(TypeRole.ROLE_MODERATOR)
                    .orElseThrow(() -> new RuntimeException("Rôle introuvable.\n"));
            default -> roleRepository.findByName(TypeRole.ROLE_USER)
                    .orElseThrow(() -> new RuntimeException("Rôle introuvable.\n"));
        };
        roles.add(r);
    }

    user.setRoles(roles);
    userRepository.save(user);

    return ResponseEntity.ok("Rôles mis à jour avec succès.\n");
}




}

