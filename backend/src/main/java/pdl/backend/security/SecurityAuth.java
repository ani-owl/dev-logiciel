package pdl.backend.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.http.SessionCreationPolicy;

/**
 * **Configuration de la sécurité Spring Security pour l'application.**
 *
 * Cette classe définit les paramètres de sécurité, comme la gestion des sessions,
 * l'encodage des mots de passe et l'authentification.
 */
@Configuration
public class SecurityAuth {

    /**
     * **Configure la sécurité HTTP pour l'application.**
     * 
     * - Désactive la protection CSRF (utile pour une API REST stateless).
     * - Autorise toutes les requêtes HTTP sans authentification.
     * - Désactive l'authentification par formulaire et HTTP Basic.
     * - Définit la gestion de session en mode **stateless** (pas de stockage de session utilisateur).
     *
     * @param http Objet {@link HttpSecurity} pour configurer la sécurité.
     * @return Un objet {@link SecurityFilterChain} avec les règles de sécurité appliquées.
     * @throws Exception En cas d'erreur dans la configuration.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(csrf -> csrf.disable()) // Désactive CSRF pour une API REST
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll()) // Autorise toutes les requêtes
                .formLogin(form -> form.disable()) // Désactive l'authentification via formulaire
                .httpBasic(basic -> basic.disable()) // Désactive HTTP Basic
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) // Mode stateless
                .build();
    }

    /**
     * **Définit l'encodeur de mots de passe utilisé pour stocker les mots de passe des utilisateurs.**
     *
     * Utilise {@link BCryptPasswordEncoder}, un algorithme sécurisé pour le hachage des mots de passe.
     *
     * @return Un encodeur de mots de passe {@link PasswordEncoder}.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * **Configure l'AuthenticationManager, responsable de la gestion de l'authentification.**
     *
     * Cet objet est utilisé pour authentifier les utilisateurs en validant leurs identifiants.
     *
     * @param authConfig Objet {@link AuthenticationConfiguration} permettant d'obtenir l'AuthenticationManager.
     * @return Un {@link AuthenticationManager} configuré.
     * @throws Exception En cas d'erreur dans la récupération de l'AuthenticationManager.
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }
}
