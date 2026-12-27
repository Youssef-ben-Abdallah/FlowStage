package spring.jpa.controller.mvc;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Contrôleur d'accueil et de redirection par rôle (SSR Stateful - Atelier 6 Partie 01).
 */
@Controller
public class HomeMvcController {

    @GetMapping("/login")
    public String login() { return "login"; }

    @GetMapping("/")
    public String root() {
        return "redirect:/accueil";
    }

    @GetMapping("/accueil")
    public String accueil(Authentication authentication) {
        if (authentication == null) {
            return "redirect:/login";
        }
        for (GrantedAuthority ga : authentication.getAuthorities()) {
            String role = ga.getAuthority();
            if ("ROLE_ADMIN".equals(role)) {
                return "redirect:/admin/dashboard";
            }
            if ("ROLE_ENSEIGNANT".equals(role)) {
                return "redirect:/enseignant/stages";
            }
            if ("ROLE_ETUDIANT".equals(role)) {
                return "redirect:/etudiant/stages";
            }
        }
        return "accueil";
    }
}
