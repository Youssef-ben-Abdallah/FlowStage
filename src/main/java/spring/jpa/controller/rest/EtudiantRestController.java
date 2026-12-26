package spring.jpa.controller.rest;

import java.util.List;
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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import spring.jpa.dto.DtoMapper;
import spring.jpa.dto.EtudiantDTO;
import spring.jpa.exception.BusinessException;
import spring.jpa.model.Enseignant;
import spring.jpa.model.Etudiant;
import spring.jpa.service.EnseignantService;
import spring.jpa.service.EtudiantService;

@RestController
@RequestMapping("/api/etudiants")
public class EtudiantRestController {

    private final EtudiantService etudiantService;
    private final EnseignantService enseignantService;

    public EtudiantRestController(EtudiantService etudiantService, EnseignantService enseignantService) {
        this.etudiantService = etudiantService;
        this.enseignantService = enseignantService;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping(produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public List<EtudiantDTO> listerTous() {
        return etudiantService.listerTous().stream()
                .map(DtoMapper::toDTO)
                .collect(Collectors.toList());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping(value = "/page", produces = MediaType.APPLICATION_JSON_VALUE)
    public Page<EtudiantDTO> rechercher(
            @RequestParam(defaultValue = "") String motCle,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return etudiantService.rechercher(motCle, PageRequest.of(Math.max(0, page), Math.min(100, Math.max(1, size)), Sort.by("nom").ascending()))
                .map(DtoMapper::toDTO);
    }

    @PreAuthorize("hasRole('ENSEIGNANT')")
    @GetMapping(value = "/mes-etudiants", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<EtudiantDTO> mesEtudiants(Authentication authentication) {
        Enseignant ens = enseignantService.trouverParUsername(authentication.getName());
        return etudiantService.listerParEnseignant(ens.getId()).stream()
                .map(DtoMapper::toDTO)
                .collect(Collectors.toList());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping(value = "/{id}", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public EtudiantDTO trouverParId(@PathVariable Long id) {
        return DtoMapper.toDTO(etudiantService.trouverParId(id));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<EtudiantDTO> creer(@Valid @RequestBody EtudiantDTO dto) {
        Etudiant entity = DtoMapper.toEntity(dto);
        Etudiant saved;
        if (dto.getUsername() != null && !dto.getUsername().isBlank()) {
            if (dto.getPassword() == null || dto.getPassword().isBlank()) {
                throw new BusinessException("Le mot de passe est obligatoire lors de la création d'un compte.");
            }
            saved = etudiantService.creerAvecCompte(entity, dto.getUsername().trim(), dto.getPassword());
        } else {
            saved = etudiantService.creer(entity);
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(DtoMapper.toDTO(saved));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public EtudiantDTO modifier(@PathVariable Long id, @Valid @RequestBody EtudiantDTO dto) {
        return DtoMapper.toDTO(etudiantService.modifier(id, DtoMapper.toEntity(dto)));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        etudiantService.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
