package pdl.backend.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import pdl.backend.services.AuthService;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;

import pdl.backend.security.JwtUtils;
import pdl.backend.services.AuthService;

/**
 * Filtre de sécurité personnalisé qui intercepte chaque requête HTTP pour valider le token JWT.
 * 
 * Ce filtre extrait le token JWT à partir de l'en-tête "Authorization" et le valide.
 * Si le token est valide, il extrait les informations de l'utilisateur et les place dans le contexte de sécurité de Spring.
 * Si le token est invalide ou expiré, une réponse HTTP 401 Unauthorized est envoyée.
 * 
 * Ce filtre est utilisé pour protéger les ressources de l'application en s'assurant que seules les requêtes authentifiées
 * peuvent y accéder.
 * 
 * Ce filtre ne s'applique pas aux routes d'authentification, comme /login, /register, etc.
 * 
 * @see JwtUtils
 * @see AuthService
 */

@Component
public class JwtFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtils jwtUtils;
    
    @Autowired
    private AuthService authservice;
    
    private static final Logger logger = LoggerFactory.getLogger(JwtFilter.class);

        /**
     * Méthode principale du filtre.
     * 
     * Elle intercepte chaque requête HTTP, extrait le token JWT (s'il existe),
     * le valide, et définit l'utilisateur authentifié dans le contexte de sécurité.
     * 
     * Si le token est invalide ou absent, la requête est rejetée avec une erreur 401.
     *
     * @param request Requête HTTP entrante
     * @param response Réponse HTTP sortante
     * @param filterChain Chaîne des filtres à exécuter
     * @throws ServletException En cas d'erreur liée au servlet
     * @throws IOException En cas d'erreur d'entrée/sortie
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
        throws ServletException, IOException {

        String jwt = parseJwt(request);
        if (jwt != null) {
            logger.debug("JWT token extracted: {}", jwt);
        } else {
            logger.debug("No JWT token found in request");
        }

        try {
            if (jwt != null && jwtUtils.validateJwtToken(jwt)) {
                String username = jwtUtils.getUserNameFromJwtToken(jwt);
                logger.info("Valid JWT token found for user: {}", username);
             
                UserDetails userDetails = authservice.loadUserByUsername(username);
                UsernamePasswordAuthenticationToken authentication = 
                    new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                SecurityContextHolder.getContext().setAuthentication(authentication);
                logger.debug("Authentication set in security context for user: {}", username);
            } else {
                if (jwt == null) {
                    logger.warn("No JWT token provided, rejecting request");
                } else {
                    logger.warn("JWT token is either invalid or expired, rejecting request");
                }
            }
        } catch (Exception e) {
            if (e instanceof io.jsonwebtoken.ExpiredJwtException) {
                logger.warn("JWT token has expired, rejecting request");
            } else {
                logger.error("Authentication error: {}", e.getMessage());
            }
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized");
            return; // Bloque la requête ici
        }

        filterChain.doFilter(request, response); // Continue seulement si tout est OK
    }

    /**
     * Extrait le token JWT de l'en-tête "Authorization" de la requête HTTP.
     *
     * @param request Requête HTTP contenant l'en-tête Authorization
     * @return Le token JWT sans le préfixe "Bearer ", ou null si non trouvé
     */
    private String parseJwt(HttpServletRequest request) {
        String headerAuth = request.getHeader("Authorization");
        System.out.println("🔐 Authorization Header reçu : " + headerAuth);

        logger.debug("🔎 Received Authorization header: {}", headerAuth);

        if (StringUtils.hasText(headerAuth) && headerAuth.startsWith("Bearer ")) {
            logger.debug("Authorization header found, extracting JWT token.");
            return headerAuth.substring(7, headerAuth.length());
        }
    
        logger.debug("Authorization header not found or does not start with 'Bearer '");
        return null;
      }


      /**
     * Détermine si le filtre ne doit pas être appliqué à certaines routes spécifiques.
     * 
     * Utilisé pour exclure les routes publiques (login, register, fichiers statiques, etc.)
     * du processus de filtrage JWT.
     *
     * @param request La requête HTTP entrante
     * @return true si le filtre ne doit pas être appliqué, false sinon
     */

      @Override
      protected boolean shouldNotFilter(HttpServletRequest request) {
          String path = request.getServletPath();
          return path.startsWith("/static/") 
                 || path.equals("/") 
                 || path.equals("/login") 
                 || path.equals("/profile") 
                 || path.equals("/register") 
                 || path.equals("/images")
                 || path.equals("/gallery")
                 || path.equals("/index.html")
                 || path.startsWith("/images/") 
                 || path.startsWith("/assets/");
                // || path.equals("/api/test");
      }
}
