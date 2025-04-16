package pdl.backend.security;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import java.util.Date;
import org.springframework.stereotype.Component;
import java.security.Key;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;

import pdl.backend.services.UserDetailsImpl;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtils {

  private static final Logger logger = LoggerFactory.getLogger(JwtUtils.class);

  @Value("${pdl.app.jwtSecret}")
  private String jwtSecret;

  @Value("${pdl.app.jwtExpirationMs}")
  private int jwtExpirationMs;

  public String generateJwtToken(Authentication authentication) {
    UserDetailsImpl userPrincipal = (UserDetailsImpl) authentication.getPrincipal();

    Date now = new Date();
    Date expiryDate = new Date(now.getTime() + jwtExpirationMs);

    String token = Jwts.builder()
        .setSubject(userPrincipal.getUsername())
        .setIssuedAt(now)
        .setExpiration(expiryDate)
        .signWith(key(), SignatureAlgorithm.HS256)
        .compact();

    // Logs
    logger.info("✅ JWT généré pour l'utilisateur: {}", userPrincipal.getUsername());
    logger.info("🔐 Token: {}", token);
    logger.info("⏳ Expiration prévue: {}", expiryDate);

    // (Facultatif) Test immédiat de validité pour log
    if (validateJwtToken(token)) {
      logger.info("✅ Le token vient d'être validé avec succès.");
    } else {
      logger.warn("❌ Le token généré semble invalide !");
    }

    return token;
  }

  private Key key() {
    return Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
  }

  public String getUserNameFromJwtToken(String token) {
    return Jwts.parserBuilder().setSigningKey(key()).build()
               .parseClaimsJws(token).getBody().getSubject();
  }

  public boolean validateJwtToken(String authToken) {
    try {
      Jwts.parserBuilder().setSigningKey(key()).build().parse(authToken);
      logger.debug("Token JWT validé avec succès."); // log interne au cas où
      return true;
    } catch (MalformedJwtException e) {
      logger.error("❌ JWT invalide (mal formé): {}", e.getMessage());
    } catch (ExpiredJwtException e) {
      logger.error("⌛ JWT expiré: {}", e.getMessage());
    } catch (UnsupportedJwtException e) {
      logger.error("🚫 JWT non supporté: {}", e.getMessage());
    } catch (IllegalArgumentException e) {
      logger.error("❗ JWT vide ou mal construit: {}", e.getMessage());
    }

    return false;
  }

  public String generateRefreshToken(Authentication authentication) {
      UserDetailsImpl userPrincipal = (UserDetailsImpl) authentication.getPrincipal();
  
      Date now = new Date();
      Date expiryDate = new Date(now.getTime() + (7 * 24 * 60 * 60 * 1000));  // Refresh token expire dans 7 jours
  
      String refreshToken = Jwts.builder()
          .setSubject(userPrincipal.getUsername())
          .setIssuedAt(now)
          .setExpiration(expiryDate)
          .signWith(key(), SignatureAlgorithm.HS256)
          .compact();
  
      return refreshToken;
  }
  public String getUserNameFromRefreshToken(String token) {
      return Jwts.parserBuilder().setSigningKey(key()).build()
                 .parseClaimsJws(token).getBody().getSubject();
  }


  public boolean validateRefreshToken(String authToken) {
      try {
          Jwts.parserBuilder().setSigningKey(key()).build().parse(authToken);
          logger.debug("Refresh Token validé avec succès."); // log interne au cas où
          return true;
      } catch (MalformedJwtException e) {
          logger.error("❌ Refresh Token invalide (mal formé): {}", e.getMessage());
      } catch (ExpiredJwtException e) {
          logger.error("⌛ Refresh Token expiré: {}", e.getMessage());
      } catch (UnsupportedJwtException e) {
          logger.error("🚫 Refresh Token non supporté: {}", e.getMessage());
      } catch (IllegalArgumentException e) {
          logger.error("❗ Refresh Token vide ou mal construit: {}", e.getMessage());
      }

      return false;
  }
}
