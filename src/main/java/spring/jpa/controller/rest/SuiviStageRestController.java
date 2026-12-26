package spring.jpa.controller.rest;

import java.util.List;
import java.util.stream.Collectors;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import spring.jpa.dto.DtoMapper;
import spring.jpa.dto.EtapeStageDTO;
import spring.jpa.dto.LivrableDTO;
import spring.jpa.dto.ObservationDTO;
import spring.jpa.dto.ReunionSuiviDTO;
import spring.jpa.model.Enseignant;
import spring.jpa.service.EnseignantService;
import spring.jpa.service.SuiviStageService;

@RestController
@RequestMapping({"/api", "/espace"})
public class SuiviStageRestController {

    private final SuiviStageService suiviStageService;
    private final EnseignantService enseignantService;

    public SuiviStageRestController(SuiviStageService suiviStageService, EnseignantService enseignantService) {
        this.suiviStageService = suiviStageService;
        this.enseignantService = enseignantService;
    }

    // ===================== ÉTAPES DE PROGRESSION =====================

    @PreAuthorize("hasAnyRole('ADMIN', 'ENSEIGNANT', 'ETUDIANT') and (hasRole('ADMIN') or @stageAccess.stage(#stageId, authentication))")
    @GetMapping(value = "/stages/{stageId}/etapes", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<EtapeStageDTO> listerEtapes(@PathVariable Long stageId) {
        return suiviStageService.listerEtapes(stageId).stream()
                .map(DtoMapper::toDTO)
                .collect(Collectors.toList());
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'ENSEIGNANT') and (hasRole('ADMIN') or @stageAccess.stage(#stageId, authentication))")
    @PostMapping(value = "/stages/{stageId}/etapes", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<EtapeStageDTO> ajouterEtape(@PathVariable Long stageId, @Valid @RequestBody EtapeStageDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(DtoMapper.toDTO(suiviStageService.ajouterEtape(stageId, DtoMapper.toEntity(dto))));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'ENSEIGNANT') and (hasRole('ADMIN') or @stageAccess.etape(#etapeId, null, authentication))")
    @PatchMapping(value = "/etapes/{etapeId}/valider", produces = MediaType.APPLICATION_JSON_VALUE)
    public EtapeStageDTO validerEtape(@PathVariable Long etapeId, @RequestParam(defaultValue = "true") boolean validee) {
        return DtoMapper.toDTO(suiviStageService.validerEtape(etapeId, validee));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'ENSEIGNANT') and (hasRole('ADMIN') or @stageAccess.etape(#etapeId, null, authentication))")
    @DeleteMapping("/etapes/{etapeId}")
    public ResponseEntity<Void> supprimerEtape(@PathVariable Long etapeId) {
        suiviStageService.supprimerEtape(etapeId);
        return ResponseEntity.noContent().build();
    }

    // ===================== RÉUNIONS DE SUIVI =====================

    @PreAuthorize("hasAnyRole('ADMIN', 'ENSEIGNANT', 'ETUDIANT') and (hasRole('ADMIN') or @stageAccess.stage(#stageId, authentication))")
    @GetMapping(value = "/stages/{stageId}/reunions", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<ReunionSuiviDTO> listerReunions(@PathVariable Long stageId) {
        return suiviStageService.listerReunionsParStage(stageId).stream()
                .map(DtoMapper::toDTO)
                .collect(Collectors.toList());
    }

    @PreAuthorize("hasRole('ENSEIGNANT')")
    @GetMapping(value = "/reunions/mes-reunions", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<ReunionSuiviDTO> mesReunions(Authentication authentication) {
        Enseignant ens = enseignantService.trouverParUsername(authentication.getName());
        return suiviStageService.listerReunionsParEnseignant(ens.getId()).stream()
                .map(DtoMapper::toDTO)
                .collect(Collectors.toList());
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'ENSEIGNANT') and (hasRole('ADMIN') or @stageAccess.stage(#stageId, authentication))")
    @PostMapping(value = "/stages/{stageId}/reunions", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ReunionSuiviDTO> planifierReunion(@PathVariable Long stageId, @Valid @RequestBody ReunionSuiviDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(DtoMapper.toDTO(suiviStageService.planifierReunion(stageId, DtoMapper.toEntity(dto))));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'ENSEIGNANT') and (hasRole('ADMIN') or @stageAccess.reunion(#reunionId, null, authentication))")
    @PutMapping(value = "/reunions/{reunionId}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ReunionSuiviDTO modifierReunion(@PathVariable Long reunionId, @Valid @RequestBody ReunionSuiviDTO dto) {
        return DtoMapper.toDTO(suiviStageService.modifierReunion(reunionId, DtoMapper.toEntity(dto)));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'ENSEIGNANT') and (hasRole('ADMIN') or @stageAccess.reunion(#reunionId, null, authentication))")
    @DeleteMapping("/reunions/{reunionId}")
    public ResponseEntity<Void> supprimerReunion(@PathVariable Long reunionId) {
        suiviStageService.supprimerReunion(reunionId);
        return ResponseEntity.noContent().build();
    }

    // ===================== OBSERVATIONS & RECOMMANDATIONS =====================

    @PreAuthorize("hasAnyRole('ADMIN', 'ENSEIGNANT', 'ETUDIANT') and (hasRole('ADMIN') or @stageAccess.stage(#stageId, authentication))")
    @GetMapping(value = "/stages/{stageId}/observations", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<ObservationDTO> listerObservations(@PathVariable Long stageId) {
        return suiviStageService.listerObservations(stageId).stream()
                .map(DtoMapper::toDTO)
                .collect(Collectors.toList());
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'ENSEIGNANT') and (hasRole('ADMIN') or @stageAccess.stage(#stageId, authentication))")
    @PostMapping(value = "/stages/{stageId}/observations", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ObservationDTO> ajouterObservation(@PathVariable Long stageId,
                                                             @Valid @RequestBody ObservationDTO dto,
                                                             Authentication authentication) {
        Long auteurId = dto.getAuteurId();
        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ENSEIGNANT"))) {
            Enseignant ens = enseignantService.trouverParUsername(authentication.getName());
            auteurId = ens.getId();
        }
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(DtoMapper.toDTO(suiviStageService.ajouterObservation(stageId, auteurId, DtoMapper.toEntity(dto))));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'ENSEIGNANT') and (hasRole('ADMIN') or @stageAccess.observation(#observationId, null, authentication))")
    @DeleteMapping("/observations/{observationId}")
    public ResponseEntity<Void> supprimerObservation(@PathVariable Long observationId) {
        suiviStageService.supprimerObservation(observationId);
        return ResponseEntity.noContent().build();
    }

    // ===================== LIVRABLES =====================

    @PreAuthorize("hasAnyRole('ADMIN', 'ENSEIGNANT', 'ETUDIANT') and (hasRole('ADMIN') or @stageAccess.stage(#stageId, authentication))")
    @GetMapping(value = "/stages/{stageId}/livrables", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<LivrableDTO> listerLivrables(@PathVariable Long stageId) {
        return suiviStageService.listerLivrables(stageId).stream()
                .map(DtoMapper::toDTO)
                .collect(Collectors.toList());
    }

    @PreAuthorize("hasAnyRole('ETUDIANT', 'ADMIN') and (hasRole('ADMIN') or @stageAccess.stage(#stageId, authentication))")
    @PostMapping(value = "/stages/{stageId}/livrables", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<LivrableDTO> deposerLivrable(@PathVariable Long stageId, @Valid @RequestBody LivrableDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(DtoMapper.toDTO(suiviStageService.deposerLivrable(stageId, DtoMapper.toEntity(dto))));
    }

    @PreAuthorize("hasAnyRole('ETUDIANT', 'ADMIN') and (hasRole('ADMIN') or @stageAccess.livrable(#livrableId, null, authentication))")
    @DeleteMapping("/livrables/{livrableId}")
    public ResponseEntity<Void> supprimerLivrable(@PathVariable Long livrableId) {
        suiviStageService.supprimerLivrable(livrableId);
        return ResponseEntity.noContent().build();
    }
}
