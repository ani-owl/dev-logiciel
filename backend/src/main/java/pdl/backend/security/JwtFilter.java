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


@Component
public class JwtFilter extends OncePerRequestFilter {

    @Autowired
      private JwtUtils jwtUtils;
    
      @Autowired
      private AuthService authservice;
    
      private static final Logger logger = LoggerFactory.getLogger(JwtFilter.class);
    
      @Override
      protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
          throws ServletException, IOException {
            logger.debug("Intercepting request to: " + request.getRequestURI());

            try {
              String jwt = parseJwt(request);
              if (jwt != null && jwtUtils.validateJwtToken(jwt)) {
                  String username = jwtUtils.getUserNameFromJwtToken(jwt);
                  UserDetails userDetails = authservice.loadUserByUsername(username);
                  UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                  authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                  SecurityContextHolder.getContext().setAuthentication(authentication);
              } else {
                  logger.warn("JWT Token is invalid or expired");
                  response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized");
                  return;  // retour immédiat si l'authentification échoue
              }
          } catch (Exception e) {
              logger.error("Cannot set user authentication: {}", e.getMessage());
              response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized");
              return;  // retour immédiat en cas d'erreur
          }
          
        filterChain.doFilter(request, response);
      }
    
      private String parseJwt(HttpServletRequest request) {
        String headerAuth = request.getHeader("Authorization");
    
        if (StringUtils.hasText(headerAuth) && headerAuth.startsWith("Bearer ")) {
          return headerAuth.substring(7, headerAuth.length());
        }
    
        return null;
      }

      @Override
      protected boolean shouldNotFilter(HttpServletRequest request) {
          String path = request.getServletPath();
          return path.startsWith("/auth/") 
                 || path.startsWith("/static/") 
                 || path.equals("/") 
                 || path.equals("/login") 
                 || path.equals("/register") 
                 || path.equals("/profile")
                 || path.equals("/index.html")
                 || path.startsWith("/images/")
                 || path.equals("/images")
                 || path.startsWith("/assets/");
                // || path.equals("/api/test");
      }
}
