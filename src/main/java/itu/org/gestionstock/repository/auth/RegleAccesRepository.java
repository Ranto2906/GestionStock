package itu.org.gestionstock.repository.auth;

import itu.org.gestionstock.model.auth.RegleAcces;
import itu.org.gestionstock.model.auth.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RegleAccesRepository extends JpaRepository<RegleAcces, Long> {
    List<RegleAcces> findByRole(Role role);

    List<RegleAcces> findByRoleIdRole(Long roleId);

    List<RegleAcces> findByModuleAndActifTrue(String module);

    List<RegleAcces> findByActifTrue();
}
