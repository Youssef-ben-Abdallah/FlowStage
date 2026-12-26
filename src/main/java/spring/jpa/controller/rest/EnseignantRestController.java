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
import spring.jpa.dto.EnseignantDTO;
import spring.jpa.exception.BusinessException;
import spring.jpa.model.Enseignant;
import spring.jpa.service.EnseignantService;

@RestController
@RequestMapping("/api/enseignants")
public class EnseignantRestController {

    private final EnseignantService enseignantService;

    public EnseignantRestController(EnseignantService enseignantService) {
        this.enseignantService = enseignantService;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping(produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public List<EnseignantDTO> listerTous() {
        return enseignantService.listerTous().stream()
                .map(DtoMapper::toDTO)
                .collect(Collectors.toList());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping(value = "/page", produces = MediaType.APPLICATION_JSON_VALUE)
    public Page<EnseignantDTO> rechercher(
            @RequestParam(defaultValue = "") String motCle,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return enseignantService.rechercher(motCle, PageRequest.of(Math.max(0, page), Math.min(100, Math.max(1, size)), Sort.by("nom").ascending()))
                .map(DtoMapper::toDTO);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping(value = "/{id}", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public EnseignantDTO trouverParId(@PathVariable Long id) {
        return DtoMapper.toDTO(enseignantService.trouverParId(id));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<EnseignantDTO> creer(@Valid @RequestBody EnseignantDTO dto) {
        Enseignant entity = DtoMapper.toEntity(dto);
        Enseignant saved;
        if (dto.getUsername() != null && !dto.getUsername().isBlank()) {
            if (dto.getPassword() == null || dto.getPassword().isBlank()) {
                throw new BusinessException("Le mot de passe est obligatoire lors de la création d'un compte.");
            }
            saved = enseignantService.creerAvecCompte(entity, dto.getUsername().trim(), dto.getPassword());
        } else {
            saved = enseignantService.creer(entity);
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(DtoMapper.toDTO(saved));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public EnseignantDTO modifier(@PathVariable Long id, @Valid @RequestBody EnseignantDTO dto) {
        return DtoMapper.toDTO(enseignantService.modifier(id, DtoMapper.toEntity(dto)));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        enseignantService.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
