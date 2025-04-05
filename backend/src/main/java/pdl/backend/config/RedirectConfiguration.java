package pdl.backend.config;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.web.filter.OncePerRequestFilter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.regex.Pattern;

/**
 * Configuration pour rediriger les requêtes non gérées par le backend vers le frontend (Single Page Application - SPA).
 * 
 * Ce filtre permet d'intercepter les requêtes et de rediriger celles qui ne correspondent pas à des fichiers statiques
 * ou des API connues vers la page principale de l'application frontend.
 */
@Configuration
public class RedirectConfiguration {

    /**
     * Enregistre un filtre pour rediriger les requêtes inconnues vers la SPA.
     * 
     * @return Un {@link FilterRegistrationBean} contenant le filtre de redirection.
     */
    @Bean
    public FilterRegistrationBean<OncePerRequestFilter> spaRedirectFiler() {
        FilterRegistrationBean<OncePerRequestFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(createRedirectFilter());
        registration.addUrlPatterns("/*");  // Applique le filtre à toutes les routes
        registration.setName("frontendRedirectFilter");
        registration.setOrder(Ordered.LOWEST_PRECEDENCE); // Exécute ce filtre en dernier
        return registration;
    }

    /**
     * Crée un filtre qui redirige les requêtes non reconnues vers l'index du frontend.
     * 
     * @return Un {@link OncePerRequestFilter} qui redirige les requêtes non reconnues.
     */
    private OncePerRequestFilter createRedirectFilter() {
        return new OncePerRequestFilter() {
            
            /**
             * Expression régulière utilisée pour identifier les requêtes devant être redirigées.
             * 
             * - Ignore les API connues (`/actuator`, `/auth`)
             * - Ignore les fichiers statiques (`/images`, `/_nuxt`, `/static`)
             * - Ignore les fichiers spécifiques (`/index.html`, `/200.html`, `/favicon.ico`, `/sw.js`)
             */

// Modifiez la regex pour ignorer toutes les routes API
private final String REGEX = "(?!/api/|/auth/|/uploads/|/actuator|/images|/_nuxt|/static|/index\\.html|/200\\.html|/favicon\\.ico|/sw\\.js).*$";             private Pattern pattern = Pattern.compile(REGEX);
            
            /**
             * Filtre les requêtes HTTP pour déterminer si elles doivent être redirigées vers le frontend.
             * 
             * @param req   La requête HTTP entrante.
             * @param res   La réponse HTTP.
             * @param chain La chaîne de filtres.
             * @throws ServletException Si une erreur survient lors du traitement.
             * @throws IOException      Si une erreur d'entrée/sortie survient.
             */
            @Override
            protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain) 
                    throws ServletException, IOException {
                
                // Vérifie si l'URL correspond à un élément devant être redirigé et si la requête est de type GET
                if (pattern.matcher(req.getRequestURI()).matches() 
                        && !req.getRequestURI().equals("/") 
                        && "GET".equalsIgnoreCase(req.getMethod())) {
                    
                    // Redirige la requête vers la page principale "/"
                    RequestDispatcher rd = req.getRequestDispatcher("/");
                    rd.forward(req, res);
                } else {
                    // Continue le traitement normal si la requête ne doit pas être redirigée
                    chain.doFilter(req, res);
                }
            }
        };
    }
}
