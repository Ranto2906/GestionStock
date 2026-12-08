package itu.org.gestionstock.config;

import itu.org.gestionstock.model.auth.CustomUserDetails;
import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.repository.auth.UtilisateurRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;

@Component
@Slf4j
@RequiredArgsConstructor
public class CustomAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    private final UtilisateurRepository utilisateurRepository;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
            Authentication authentication) throws IOException, ServletException {

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

        // Mettre à jour la date de dernière connexion
        Utilisateur utilisateur = userDetails.getUtilisateur();
        utilisateur.setLastLogin(LocalDateTime.now());
        utilisateurRepository.save(utilisateur);

        log.info("Connexion réussie pour l'utilisateur: {} avec les rôles: {}",
                userDetails.getUsername(), userDetails.getRoleCodes());

        // Stocker des informations en session
        request.getSession().setAttribute("currentUser", userDetails);
        request.getSession().setAttribute("userRoles", userDetails.getRoleCodes());

        // Rediriger vers la page d'accueil
        response.sendRedirect(request.getContextPath() + "/home");
    }
}
