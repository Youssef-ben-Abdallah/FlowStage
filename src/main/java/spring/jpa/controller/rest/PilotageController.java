package spring.jpa.controller.rest;

import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import spring.jpa.dto.Pilotage;
import spring.jpa.service.PilotageService;

@RestController
public class PilotageController {
    private final PilotageService service;

    public PilotageController(PilotageService service) {
        this.service = service;
    }

    // Session for MVC, bearer authentication for the API.
    @PreAuthorize("hasAnyRole('ADMIN','ENSEIGNANT','ETUDIANT')")
    @GetMapping(value = {"/espace/pilotage", "/api/pilotage"}, produces = "application/json")
    public List<Pilotage> consulter(Authentication authentication) {
        return service.consulter(authentication);
    }
}
