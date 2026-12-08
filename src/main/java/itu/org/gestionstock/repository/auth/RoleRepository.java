package itu.org.gestionstock.repository.auth;

import itu.org.gestionstock.model.auth.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByCodeRole(String codeRole);

    List<Role> findByNiveauHierarchiqueLessThanEqual(Integer niveau);

    boolean existsByCodeRole(String codeRole);
}
