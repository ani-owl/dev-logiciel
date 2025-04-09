package pdl.backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import pdl.backend.models.User;


/**
 * **UserRepository** est une interface qui gère l'accès aux données des utilisateurs.
 * 
 * Elle étend {@link JpaRepository}, ce qui permet d'effectuer des opérations CRUD (Create, Read, Update, Delete)
 * sur l'entité {@link User} sans avoir besoin d'écrire de code SQL explicite.
 */

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    /**
     * Recherche un utilisateur en fonction de son nom d'utilisateur.
     * 
     * Cette méthode utilise une requête JPQL personnalisée pour récupérer un utilisateur
     * à partir de son **username**.
     * 
     * @param username Le nom d'utilisateur de l'utilisateur recherché.
     * @return Un {@link Optional} contenant l'utilisateur correspondant si trouvé, sinon un `Optional.empty()`.
     */
    @Query("SELECT u FROM User u WHERE u.username = :username")
    Optional<User> findByUsername(@Param("username") String username);


    Boolean existsByUsername(String username);

    Boolean existsByEmail(String email);
}
