package itu.org.gestionstock.controller.auth;

import itu.org.gestionstock.model.auth.CustomUserDetails;
import itu.org.gestionstock.model.auth.Role;
import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.repository.auth.RoleRepository;
import itu.org.gestionstock.repository.auth.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final UtilisateurRepository utilisateurRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @GetMapping("/login")
    public String loginPage(@RequestParam(value = "error", required = false) String error,
            @RequestParam(value = "logout", required = false) String logout,
            @RequestParam(value = "expired", required = false) String expired,
            Model model) {

        // Si déjà connecté, rediriger vers home
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            return "redirect:/home";
        }

        if (error != null) {
            model.addAttribute("errorMessage", "Identifiants incorrects. Veuillez réessayer.");
        }
        if (logout != null) {
            model.addAttribute("logoutMessage", "Vous avez été déconnecté avec succès.");
        }
        if (expired != null) {
            model.addAttribute("expiredMessage", "Votre session a expiré. Veuillez vous reconnecter.");
        }

        return "auth/login";
    }

    @GetMapping("/profil")
    public String profilPage(Model model, Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails) {
            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
            Utilisateur utilisateur = utilisateurRepository.findById(userDetails.getUserId())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

            // Récupérer les objets Role complets à partir des codes de rôle
            List<Role> roles = userDetails.getRoleCodes().stream()
                    .map(code -> roleRepository.findByCodeRole(code).orElse(null))
                    .filter(role -> role != null)
                    .collect(Collectors.toList());

            model.addAttribute("utilisateur", utilisateur);
            model.addAttribute("roles", roles);
            model.addAttribute("pageTitle", "Mon Profil");
        }
        return "auth/profil";
    }

    @PostMapping("/profil/password")
    public String changePassword(@RequestParam("currentPassword") String currentPassword,
            @RequestParam("newPassword") String newPassword,
            @RequestParam("confirmPassword") String confirmPassword,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

        // Vérifier le mot de passe actuel
        if (!passwordEncoder.matches(currentPassword, userDetails.getPassword())) {
            redirectAttributes.addFlashAttribute("errorMessage", "Mot de passe actuel incorrect");
            return "redirect:/profil";
        }

        // Vérifier la confirmation
        if (!newPassword.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Les mots de passe ne correspondent pas");
            return "redirect:/profil";
        }

        // Vérifier la complexité du mot de passe
        if (newPassword.length() < 8) {
            redirectAttributes.addFlashAttribute("errorMessage", "Le mot de passe doit contenir au moins 8 caractères");
            return "redirect:/profil";
        }

        // Mettre à jour le mot de passe
        Utilisateur utilisateur = utilisateurRepository.findById(userDetails.getUserId())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        utilisateur.setPassword(passwordEncoder.encode(newPassword));
        utilisateurRepository.save(utilisateur);

        log.info("Mot de passe modifié pour l'utilisateur: {}", userDetails.getUsername());
        redirectAttributes.addFlashAttribute("successMessage", "Mot de passe modifié avec succès");

        return "redirect:/profil";
    }

    @GetMapping("/error/403")
    public String accessDenied(Model model, Authentication authentication) {
        if (authentication != null) {
            model.addAttribute("username", authentication.getName());
        }
        model.addAttribute("pageTitle", "Accès refusé");
        return "error/403";
    }
}
