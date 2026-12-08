package itu.org.gestionstock.service.auth;

import itu.org.gestionstock.model.auth.Role;
import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.model.auth.UtilisateurRole;
import itu.org.gestionstock.repository.auth.UtilisateurRoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class UtilisateurRoleService {

    private final UtilisateurRoleRepository utilisateurRoleRepository;

    public List<UtilisateurRole> findAll() {
        return utilisateurRoleRepository.findAll();
    }

    public Optional<UtilisateurRole> findById(Long id) {
        return utilisateurRoleRepository.findById(id);
    }

    public List<UtilisateurRole> findByUtilisateur(Utilisateur utilisateur) {
        return utilisateurRoleRepository.findByUtilisateur(utilisateur);
    }

    public List<UtilisateurRole> findByUtilisateurId(Long utilisateurId) {
        return utilisateurRoleRepository.findByUtilisateurIdUtilisateur(utilisateurId);
    }

    public List<UtilisateurRole> findByRole(Role role) {
        return utilisateurRoleRepository.findByRole(role);
    }

    public List<UtilisateurRole> findByRoleId(Long roleId) {
        return utilisateurRoleRepository.findByRoleIdRole(roleId);
    }

    public List<UtilisateurRole> findRolesActifs(Utilisateur utilisateur, LocalDate date) {
        return utilisateurRoleRepository.findRolesActifs(utilisateur, date);
    }

    public UtilisateurRole save(UtilisateurRole utilisateurRole) {
        return utilisateurRoleRepository.save(utilisateurRole);
    }

    public void deleteById(Long id) {
        utilisateurRoleRepository.deleteById(id);
    }
}
