package pdl.backend.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import pdl.backend.models.TypeRole;
import pdl.backend.models.Role;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
  Optional<Role> findByName(TypeRole name);
  boolean existsByName(TypeRole name);
} 
