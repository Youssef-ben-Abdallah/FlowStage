package spring.jpa.controller.mvc;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import spring.jpa.exception.BusinessException;
import spring.jpa.exception.ResourceNotFoundException;
import spring.jpa.model.Personne;
import spring.jpa.repository.PersonneRepository;

/**
 * Fournit les infos d'utilisateur au layout Thymeleaf et gère les exceptions SSR
 * (scoppé strictement à spring.jpa.controller.mvc pour ne pas affecter l'API REST).
 */
@ControllerAdvice(basePackages = "spring.jpa.controller.mvc")
public class GlobalMvcAdvice {

    private final PersonneRepository personneRepository;

    public GlobalMvcAdvice(PersonneRepository personneRepository) {
        this.personneRepository = personneRepository;
    }

    @ModelAttribute("currentUsername")
    public String currentUsername(Authentication auth) {
        return auth != null && auth.isAuthenticated() ? auth.getName() : null;
    }

    @ModelAttribute("currentFullName")
    public String currentFullName(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) return null;
        return personneRepository.findByUserUsername(auth.getName())
                .map(p -> p.getPrenom() + " " + p.getNom())
                .orElse(auth.getName());
    }

    @ModelAttribute("currentRole")
    public String currentRole(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) return null;
        for (GrantedAuthority ga : auth.getAuthorities()) {
            String r = ga.getAuthority();
            if ("ROLE_ADMIN".equals(r)) return "ADMIN";
            if ("ROLE_ENSEIGNANT".equals(r)) return "ENSEIGNANT";
            if ("ROLE_ETUDIANT".equals(r)) return "ETUDIANT";
        }
        return "USER";
    }

    @ExceptionHandler(org.springframework.dao.DataIntegrityViolationException.class)
    @org.springframework.web.bind.annotation.ResponseStatus(org.springframework.http.HttpStatus.CONFLICT)
    public String conflit(Model model) {
        model.addAttribute("errorTitle", "Opération impossible");
        model.addAttribute("errorMessage", "Vérifiez les doublons et les dossiers liés avant de réessayer.");
        return "error";
    }

    @ExceptionHandler({ResourceNotFoundException.class, BusinessException.class})
    public String handleDomainError(RuntimeException ex, Model model) {
        model.addAttribute("errorTitle", ex instanceof ResourceNotFoundException ? "Ressource introuvable" : "Action impossible");
        model.addAttribute("errorMessage", ex.getMessage());
        return "error";
    }

    @org.springframework.beans.factory.annotation.Value("${app.demo.enabled:false}")
    private boolean demo;

    @ModelAttribute("demo")
    public boolean demo() { return demo; }

    @ExceptionHandler(org.springframework.dao.OptimisticLockingFailureException.class)
    @org.springframework.web.bind.annotation.ResponseStatus(org.springframework.http.HttpStatus.CONFLICT)
    public String stale(Model model) {
        model.addAttribute("errorTitle", "Dossier modifié entre-temps");
        model.addAttribute("errorMessage", "Rechargez la fiche avant de réessayer.");
        return "error";
    }
}
