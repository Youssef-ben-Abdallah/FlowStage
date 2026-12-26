package spring.jpa.controller.rest;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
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
import spring.jpa.dto.AvancementRequestDTO;
import spring.jpa.dto.DtoMapper;
import spring.jpa.dto.StageDTO;
import spring.jpa.dto.StageRequestDTO;
import spring.jpa.model.Enseignant;
import spring.jpa.model.Etudiant;
import spring.jpa.model.Stage;
import spring.jpa.model.StatutStage;
import spring.jpa.service.EnseignantService;
import spring.jpa.service.EtudiantService;
import spring.jpa.service.StageService;

@RestController
@RequestMapping({"/api/stages", "/espace/stages"})
public class StageRestController {

    private final StageService stageService;
    private final EtudiantService etudiantService;
    private final EnseignantService enseignantService;

    public StageRestController(StageService stageService,
                               EtudiantService etudiantService,
                               EnseignantService enseignantService) {
        this.stageService = stageService;
        this.etudiantService = etudiantService;
        this.enseignantService = enseignantService;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping(produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public List<StageDTO> listerTous() {
        return stageService.listerTous().stream()
                .map(DtoMapper::toDTO)
                .collect(Collectors.toList());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping(value = "/page", produces = MediaType.APPLICATION_JSON_VALUE)
    public Page<StageDTO> filtrer(
            @RequestParam(defaultValue = "") String motCle,
            @RequestParam(required = false) StatutStage statut,
            @RequestParam(required = false) Long entrepriseId,
            @RequestParam(required = false) Long enseignantId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return stageService.filtrer(motCle, statut, entrepriseId, enseignantId,
                PageRequest.of(Math.max(0, page), Math.min(100, Math.max(1, size)), Sort.by("id").descending()))
                .map(DtoMapper::toDTO);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping(value = "/statistiques", produces = MediaType.APPLICATION_JSON_VALUE)
    public Map<String, Object> statistiques() {
        return stageService.calculerStatistiques();
    }

    @PreAuthorize("hasRole('ENSEIGNANT')")
    @GetMapping(value = "/mes-encadrements", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<StageDTO> mesEncadrements(Authentication authentication) {
        Enseignant ens = enseignantService.trouverParUsername(authentication.getName());
        return stageService.listerParEnseignant(ens.getId()).stream()
                .map(DtoMapper::toDTO)
                .collect(Collectors.toList());
    }

    @PreAuthorize("hasRole('ETUDIANT')")
    @GetMapping(value = "/mes-stages", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<StageDTO> mesStages(Authentication authentication) {
        Etudiant etu = etudiantService.trouverParUsername(authentication.getName());
        return stageService.listerParEtudiant(etu.getId()).stream()
                .map(DtoMapper::toDTO)
                .collect(Collectors.toList());
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'ENSEIGNANT', 'ETUDIANT') and (hasRole('ADMIN') or @stageAccess.stage(#id, authentication))")
    @GetMapping(value = "/{id}", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public StageDTO trouverParId(@PathVariable Long id) {
        return DtoMapper.toDTO(stageService.trouverParId(id));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<StageDTO> creer(@Valid @RequestBody StageRequestDTO dto) {
        Stage stage = DtoMapper.toEntity(dto);
        Stage saved = stageService.creer(stage, dto.getEtudiantId(), dto.getEntrepriseId(), dto.getEnseignantId());
        return ResponseEntity.status(HttpStatus.CREATED).body(DtoMapper.toDTO(saved));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public StageDTO modifier(@PathVariable Long id, @Valid @RequestBody StageRequestDTO dto) {
        Stage stage = DtoMapper.toEntity(dto);
        return DtoMapper.toDTO(stageService.modifier(id, stage, dto.getEntrepriseId(), dto.getEnseignantId()));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping(value = "/{stageId}/affecter-enseignant/{enseignantId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public StageDTO affecterEnseignant(@PathVariable Long stageId, @PathVariable Long enseignantId) {
        return DtoMapper.toDTO(stageService.affecterEnseignant(stageId, enseignantId));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'ENSEIGNANT') and (hasRole('ADMIN') or @stageAccess.stage(#stageId, authentication))")
    @PatchMapping(value = "/{stageId}/statut", produces = MediaType.APPLICATION_JSON_VALUE)
    public StageDTO changerStatut(@PathVariable Long stageId, @RequestParam StatutStage statut) {
        return DtoMapper.toDTO(stageService.changerStatut(stageId, statut));
    }

    @PreAuthorize("hasAnyRole('ETUDIANT', 'ADMIN') and (hasRole('ADMIN') or @stageAccess.stage(#stageId, authentication))")
    @PatchMapping(value = "/{stageId}/avancement", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public StageDTO declarerAvancement(@PathVariable Long stageId, @Valid @RequestBody AvancementRequestDTO dto) {
        return DtoMapper.toDTO(stageService.declarerAvancement(stageId, dto.getPourcentage(), dto.getCommentaire()));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        stageService.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
