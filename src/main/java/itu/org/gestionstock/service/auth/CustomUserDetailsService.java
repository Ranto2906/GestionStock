package itu.org.gestionstock.service.auth;

import itu.org.gestionstock.model.auth.CustomUserDetails;
import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.model.auth.UtilisateurRole;
import itu.org.gestionstock.repository.auth.UtilisateurRepository;
import itu.org.gestionstock.repository.auth.UtilisateurRoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomUserDetailsService implements UserDetailsService {

    private final UtilisateurRepository utilisateurRepository;
    private final UtilisateurRoleRepository utilisateurRoleRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.debug("Tentative d'authentification pour l'utilisateur: {}", username);

        Utilisateur utilisateur = utilisateurRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.warn("Utilisateur non trouvé: {}", username);
                    return new UsernameNotFoundException("Utilisateur non trouvé: " + username);
                });

        if (!utilisateur.getActif()) {
            log.warn("Compte utilisateur désactivé: {}", username);
            throw new UsernameNotFoundException("Compte utilisateur désactivé: " + username);
        }

        // Récupérer les rôles actifs de l'utilisateur
        List<UtilisateurRole> rolesActifs = utilisateurRoleRepository
                .findRolesActifs(utilisateur, LocalDate.now());

        if (rolesActifs.isEmpty()) {
            log.warn("Aucun rôle actif pour l'utilisateur: {}", username);
        }

        log.info("Utilisateur {} authentifié avec {} rôle(s)", username, rolesActifs.size());

        return new CustomUserDetails(utilisateur, rolesActifs);
    }
}
