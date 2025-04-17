package pdl.backend;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import java.util.List;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import pdl.backend.services.UserDetailsImpl;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;


import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;


import pdl.backend.models.Role;
import pdl.backend.controllers.AuthController;
import pdl.backend.models.TypeRole;
import pdl.backend.models.User;
import pdl.backend.repositories.RoleRepository;
import pdl.backend.repositories.UserRepository;
import pdl.backend.security.JwtUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private RoleRepository roleRepository;

    @MockBean
    private PasswordEncoder encoder;

    @MockBean
    private JwtUtils jwtUtils;

    @MockBean
    private org.springframework.security.authentication.AuthenticationManager authenticationManager;

    @Test
public void testRegisterUser_successWithoutPhoto() throws Exception {
    // Données
    String username = "newUser";
    String email = "new@example.com";
    String password = "password";
    String role = "admin";

    // Mocks
    when(userRepository.existsByUsername(username)).thenReturn(false);
    when(userRepository.existsByEmail(email)).thenReturn(false);
    when(roleRepository.findByName(TypeRole.ROLE_ADMIN))
            .thenReturn(Optional.of(new Role(TypeRole.ROLE_ADMIN)));
    when(encoder.encode(password)).thenReturn("encodedPassword");
    when(userRepository.save(any(User.class))).thenReturn(null);

    // Simulation requête multipart
    mockMvc.perform(multipart("/register")
                    .file(new MockMultipartFile("photo", new byte[0])) // empty photo
                    .param("username", username)
                    .param("email", email)
                    .param("password", password)
                    .param("roles", role)
                    .contentType(MediaType.MULTIPART_FORM_DATA))
            .andExpect(status().isOk())
            .andExpect(content().string("User registered successfully!\n " +
                    "Username: newUser\n" +
                    "Email: new@example.com\n" +
                    "Roles: [admin]\n" +
                    "Profile Picture Path: null\n"));
}

    @Test
    public void testRegisterUser_failUsernameTaken() throws Exception {
        when(userRepository.existsByUsername("adminUser")).thenReturn(true);

        mockMvc.perform(multipart("/register")
                        .file(new MockMultipartFile("photo", new byte[0]))
                        .param("username", "adminUser")
                        .param("email", "admin@example.com")
                        .param("password", "securepassword")
                        .param("roles", "admin")
                        .contentType(MediaType.MULTIPART_FORM_DATA))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Error: Username is already taken!"));
    }

    @Test
    public void testRegisterUser_failEmailTaken() throws Exception {
        when(userRepository.existsByUsername("anotherUser")).thenReturn(false);
        when(userRepository.existsByEmail("admin@example.com")).thenReturn(true);

        mockMvc.perform(multipart("/register")
                        .file(new MockMultipartFile("photo", new byte[0]))
                        .param("username", "anotherUser")
                        .param("email", "admin@example.com")
                        .param("password", "securepassword")
                        .param("roles", "admin")
                        .contentType(MediaType.MULTIPART_FORM_DATA))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Error: Email is already in use!"));
    }

     @Test
public void testLoginUser_success() throws Exception {
    String username = "testuser";
    String password = "password";
    String email = "test@example.com";
    String jwtToken = "mocked-jwt-token";

    Collection<SimpleGrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_USER"));

    UserDetailsImpl userDetails = new UserDetailsImpl(
            1L,
            username,
            email,
            password,
            "profile.jpg",
            null,
            authorities
    );

    Authentication authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

    when(authenticationManager.authenticate(any(Authentication.class))).thenReturn(authentication);
    when(jwtUtils.generateJwtToken(authentication)).thenReturn(jwtToken);

    String loginJson = """
        {
          "username": "testuser",
          "password": "password"
        }
        """;

    mockMvc.perform(MockMvcRequestBuilders.post("/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(loginJson))
            .andDo(print()) // utile pour debug
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.accessToken").value(jwtToken)) // ✅ corrigé ici
            .andExpect(jsonPath("$.tokenType").value("Bearer"))   // ✅ optionnel
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.username").value(username))
            .andExpect(jsonPath("$.email").value(email))
            .andExpect(jsonPath("$.roles[0]").value("ROLE_USER"))
            .andExpect(jsonPath("$.profilePicturePath").value("profile.jpg"));
}

@Test
public void testGetUserProfile_success() throws Exception {
    // Infos de l'utilisateur mocké
    String username = "karima0";
    String email = "karima0@gmail.com";
    String profilePath = "profile.jpg";
    String role = "ROLE_USER";

    // Création du UserDetails mocké
    UserDetailsImpl userDetails = new UserDetailsImpl(
            1L,
            username,
            email,
            "encodedPassword",
            profilePath,
            java.time.LocalDateTime.of(2025, 4, 16, 21, 40, 22),
            List.of(new SimpleGrantedAuthority(role))
    );

    // Créer un token d'authentification
    Authentication auth = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

    // Injecter ce token dans le contexte de sécurité
    SecurityContextHolder.getContext().setAuthentication(auth);

    // Appeler l’endpoint
    mockMvc.perform(get("/profile")
                    .header("Authorization", "Bearer mocked-token")) // simulé
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.username").value(username))
            .andExpect(jsonPath("$.email").value(email))
            .andExpect(jsonPath("$.role[0]").value(role))
            .andExpect(jsonPath("$.dateInscription").value("2025-04-16T21:40:22"))
            .andExpect(jsonPath("$.profilePicturePath").value(profilePath)); // optionnel
}



@Test
public void testGetUserProfile_invalidPrincipal() throws Exception {
    Authentication fakeAuth = new UsernamePasswordAuthenticationToken("string-principal", null, List.of());
    SecurityContextHolder.getContext().setAuthentication(fakeAuth);

    mockMvc.perform(get("/profile"))
            .andExpect(status().isUnauthorized())
            .andExpect(content().string("Authentification invalide\n"));  
}
   @Test
public void testGetAllUsersForAdmin_success() throws Exception {
    User user1 = new User();
    user1.setUsername("adminUser1");
    user1.setEmail("admin1@example.com");
    user1.setRoles(Set.of(new Role(TypeRole.ROLE_ADMIN)));

    User user2 = new User();
    user2.setUsername("modUser");
    user2.setEmail("mod@example.com");
    user2.setRoles(Set.of(new Role(TypeRole.ROLE_MODERATOR)));

    when(userRepository.findAll()).thenReturn(List.of(user1, user2));

    // Simuler un utilisateur avec le rôle ADMIN
    Collection<SimpleGrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_ADMIN"));
    UserDetailsImpl userDetails = new UserDetailsImpl(1L, "admin", "admin@example.com", "password", "profile.jpg", null, authorities);
    Authentication auth = new UsernamePasswordAuthenticationToken(userDetails, null, authorities);
    SecurityContextHolder.getContext().setAuthentication(auth);

    mockMvc.perform(get("/admin/users")
                    .header("Authorization", "Bearer fake-token")) 
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].username").value("adminUser1"))
            .andExpect(jsonPath("$[0].email").value("admin1@example.com"))
            .andExpect(jsonPath("$[0].role[0]").value("ROLE_ADMIN"))
            .andExpect(jsonPath("$[1].username").value("modUser"))
            .andExpect(jsonPath("$[1].email").value("mod@example.com"))
            .andExpect(jsonPath("$[1].role[0]").value("ROLE_MODERATOR"));
}

@Test
public void testDeleteUserById_success() throws Exception {
    // Setup
    Long userId = 1L;
    User user = new User();
    user.setId(userId);
    user.setUsername("adminUser");
    user.setEmail("admin@example.com");
    user.setRoles(Set.of(new Role(TypeRole.ROLE_ADMIN)));

    // Mocks
    when(userRepository.existsById(userId)).thenReturn(true);
    when(userRepository.findById(userId)).thenReturn(Optional.of(user));

    // Simuler un utilisateur avec le rôle ADMIN
    Collection<SimpleGrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_ADMIN"));
    UserDetailsImpl userDetails = new UserDetailsImpl(1L, "admin", "admin@example.com", "password", "profile.jpg", null, authorities);
    Authentication auth = new UsernamePasswordAuthenticationToken(userDetails, null, authorities);
    SecurityContextHolder.getContext().setAuthentication(auth);

    mockMvc.perform(delete("/admin/users/{id}", userId)
                    .header("Authorization", "Bearer fake-token"))
            .andExpect(status().isOk())
            .andExpect(content().string("Utilisateur supprimé avec succès.\n"));
}

@Test
public void testDeleteUserById_userNotFound() throws Exception {
    // Setup
    Long userId = 1L;

    // Mocks
    when(userRepository.existsById(userId)).thenReturn(false);

    // Simuler un utilisateur avec le rôle ADMIN
    Collection<SimpleGrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_ADMIN"));
    UserDetailsImpl userDetails = new UserDetailsImpl(1L, "admin", "admin@example.com", "password", "profile.jpg", null, authorities);
    Authentication auth = new UsernamePasswordAuthenticationToken(userDetails, null, authorities);
    SecurityContextHolder.getContext().setAuthentication(auth);

    mockMvc.perform(delete("/admin/users/{id}", userId)
                    .header("Authorization", "Bearer fake-token"))
            .andExpect(status().isNotFound())
            .andExpect(content().string("Utilisateur non trouvé.\n"));
}

@Test
public void testDeleteUserById_forbiddenForNonAdmin() throws Exception {
    // Setup
    Long userId = 1L;

    // Mocks
    when(userRepository.existsById(userId)).thenReturn(true);
    when(userRepository.findById(userId)).thenReturn(Optional.of(new User()));

    // Simuler un utilisateur sans rôle ADMIN
    Collection<SimpleGrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_USER"));
    UserDetailsImpl userDetails = new UserDetailsImpl(1L, "user", "user@example.com", "password", "profile.jpg", null, authorities);
    Authentication auth = new UsernamePasswordAuthenticationToken(userDetails, null, authorities);
    SecurityContextHolder.getContext().setAuthentication(auth);

    mockMvc.perform(delete("/admin/users/{id}", userId)
                    .header("Authorization", "Bearer fake-token"))
            .andExpect(status().isForbidden());
}


@Test
public void testUpdateUserRoles_success() throws Exception {
    // Setup
    Long userId = 1L;
    User user = new User();
    user.setId(userId);
    user.setUsername("userToUpdate");
    user.setEmail("user@example.com");
    user.setRoles(Set.of(new Role(TypeRole.ROLE_USER)));

    Set<String> newRoles = Set.of("admin", "mod");

    // Mocks
    when(userRepository.findById(userId)).thenReturn(Optional.of(user));
    when(roleRepository.findByName(TypeRole.ROLE_ADMIN))
            .thenReturn(Optional.of(new Role(TypeRole.ROLE_ADMIN)));
    when(roleRepository.findByName(TypeRole.ROLE_MODERATOR))
            .thenReturn(Optional.of(new Role(TypeRole.ROLE_MODERATOR)));

    // Simuler un utilisateur avec le rôle ADMIN
    Collection<SimpleGrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_ADMIN"));
    UserDetailsImpl userDetails = new UserDetailsImpl(1L, "admin", "admin@example.com", "password", "profile.jpg", null, authorities);
    Authentication auth = new UsernamePasswordAuthenticationToken(userDetails, null, authorities);
    SecurityContextHolder.getContext().setAuthentication(auth);

    mockMvc.perform(put("/admin/users/{id}/roles", userId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(new ObjectMapper().writeValueAsString(newRoles))
                    .header("Authorization", "Bearer fake-token"))
            .andExpect(status().isOk())
            .andExpect(content().string("Rôles mis à jour avec succès.\n"));
}




@Test
public void testUpdateUserRoles_forbiddenForNonAdmin() throws Exception {
    // Setup
    Long userId = 1L;
    Set<String> newRoles = Set.of("admin", "mod");

    // Mocks
    when(userRepository.findById(userId)).thenReturn(Optional.of(new User()));
    when(roleRepository.findByName(TypeRole.ROLE_ADMIN))
            .thenReturn(Optional.of(new Role(TypeRole.ROLE_ADMIN)));
    when(roleRepository.findByName(TypeRole.ROLE_MODERATOR))
            .thenReturn(Optional.of(new Role(TypeRole.ROLE_MODERATOR)));

    // Simuler un utilisateur sans rôle ADMIN
    Collection<SimpleGrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_USER"));
    UserDetailsImpl userDetails = new UserDetailsImpl(1L, "user", "user@example.com", "password", "profile.jpg", null, authorities);
    Authentication auth = new UsernamePasswordAuthenticationToken(userDetails, null, authorities);
    SecurityContextHolder.getContext().setAuthentication(auth);

    mockMvc.perform(put("/admin/users/{id}/roles", userId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(new ObjectMapper().writeValueAsString(newRoles))
                    .header("Authorization", "Bearer fake-token"))
            .andExpect(status().isForbidden());
}




}
