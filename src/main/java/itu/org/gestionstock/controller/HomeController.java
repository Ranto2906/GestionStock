package itu.org.gestionstock.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import itu.org.gestionstock.model.auth.CustomUserDetails;

@Controller
public class HomeController {

    @GetMapping("/")
    public String index(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getPrincipal())) {
            return "redirect:/home";
        }
        return "redirect:/login";
    }

    @GetMapping("/home")
    public String homePage(Model model, Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails) {
            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
            model.addAttribute("currentUser", userDetails);
            model.addAttribute("userRoles", userDetails.getRoleCodes());
        }

        model.addAttribute("pageTitle", "Dashboard");
        model.addAttribute("pageSubtitle", "Tableau de bord");

        return "home";
    }
}
