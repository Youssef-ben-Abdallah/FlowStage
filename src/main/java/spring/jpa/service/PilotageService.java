package spring.jpa.service;

import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import spring.jpa.dto.Pilotage;
import spring.jpa.repository.StageRepository;

@Service
public class PilotageService {
    private final StageRepository stages;

    public PilotageService(StageRepository stages) {
        this.stages = stages;
    }

    @Transactional(readOnly = true)
    public List<Pilotage> consulter(Authentication auth) {
        var roles = auth.getAuthorities().stream().map(a -> a.getAuthority()).toList();
        return stages.pilotage(roles.contains("ROLE_ADMIN"),
                roles.contains("ROLE_ETUDIANT") ? auth.getName() : null,
                roles.contains("ROLE_ENSEIGNANT") ? auth.getName() : null);
    }
}
