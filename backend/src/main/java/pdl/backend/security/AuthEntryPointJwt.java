package pdl.backend.security;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.time.format.DateTimeFormatter;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component
public class AuthEntryPointJwt implements AuthenticationEntryPoint {

  private static final Logger logger = LoggerFactory.getLogger(AuthEntryPointJwt.class);



  private final ObjectMapper objectMapper;
  
    public AuthEntryPointJwt(ObjectMapper objectMapper) {
      this.objectMapper = objectMapper;
      // Active la prise en charge de Java 8 Date/Time
      this.objectMapper.registerModule(new JavaTimeModule());
    }
  @Override
  public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException)
      throws IOException, ServletException {

    logger.warn("⚠️ Tentative d'accès non autorisée : {}", authException.getMessage());

    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

    Map<String, Object> responseBody = new LinkedHashMap<>();
    responseBody.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));    responseBody.put("status", HttpServletResponse.SC_UNAUTHORIZED);
    responseBody.put("error", "Non autorisé");
    responseBody.put("message", "Accès refusé. Veuillez vous authentifier pour accéder à cette ressource.");
    responseBody.put("path", request.getRequestURI());
    responseBody.put("details", authException.getMessage());

    new ObjectMapper().writeValue(response.getOutputStream(), responseBody);
  }
}
