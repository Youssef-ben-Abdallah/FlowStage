package spring.jpa.security;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import spring.jpa.model.*;
import spring.jpa.repository.*;

@Component("stageAccess")
@Transactional(readOnly = true)
public class StageAccess {
    private final StageRepository stages;
    private final EtapeStageRepository etapes;
    private final ReunionSuiviRepository reunions;
    private final ObservationRepository observations;
    private final LivrableRepository livrables;

    public StageAccess(StageRepository stages, EtapeStageRepository etapes,
                       ReunionSuiviRepository reunions, ObservationRepository observations,
                       LivrableRepository livrables) {
        this.stages = stages;
        this.etapes = etapes;
        this.reunions = reunions;
        this.observations = observations;
        this.livrables = livrables;
    }

    private boolean matches(Personne person, Authentication auth, String role) {
        return person != null && person.getUser() != null
                && auth.getAuthorities().stream().anyMatch(a -> role.equals(a.getAuthority()))
                && auth.getName().equals(person.getUser().getUsername());
    }

    private boolean assigned(Stage stage, Authentication auth) {
        return matches(stage.getEtudiant(), auth, "ROLE_ETUDIANT")
                || matches(stage.getEnseignant(), auth, "ROLE_ENSEIGNANT");
    }

    public boolean stage(Long id, Authentication auth) {
        return stages.findById(id).filter(s -> assigned(s, auth)).isPresent();
    }

    public boolean etape(Long id, Long parentId, Authentication auth) {
        return etapes.findById(id).map(EtapeStage::getStage)
                .filter(s -> parentId == null || parentId.equals(s.getId()))
                .filter(s -> assigned(s, auth)).isPresent();
    }

    public boolean reunion(Long id, Long parentId, Authentication auth) {
        return reunions.findById(id).map(ReunionSuivi::getStage)
                .filter(s -> parentId == null || parentId.equals(s.getId()))
                .filter(s -> assigned(s, auth)).isPresent();
    }

    public boolean observation(Long id, Long parentId, Authentication auth) {
        return observations.findById(id).map(Observation::getStage)
                .filter(s -> parentId == null || parentId.equals(s.getId()))
                .filter(s -> assigned(s, auth)).isPresent();
    }

    public boolean livrable(Long id, Long parentId, Authentication auth) {
        return livrables.findById(id).map(Livrable::getStage)
                .filter(s -> parentId == null || parentId.equals(s.getId()))
                .filter(s -> assigned(s, auth)).isPresent();
    }

}
