package itu.org.gestionstock.repository.auth;

import itu.org.gestionstock.model.auth.Role;
import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.model.auth.UtilisateurRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface UtilisateurRoleRepository extends JpaRepository<UtilisateurRole, Long> {
    List<UtilisateurRole> findByUtilisateur(Utilisateur utilisateur);

    List<UtilisateurRole> findByUtilisateurIdUtilisateur(Long utilisateurId);

    List<UtilisateurRole> findByRole(Role role);

    List<UtilisateurRole> findByRoleIdRole(Long roleId);

    @Query("SELECT ur FROM UtilisateurRole ur JOIN FETCH ur.role WHERE ur.utilisateur = :utilisateur " +
            "AND ur.dateDebut <= :date AND (ur.dateFin IS NULL OR ur.dateFin >= :date)")
    List<UtilisateurRole> findRolesActifs(@Param("utilisateur") Utilisateur utilisateur, @Param("date") LocalDate date);
}
