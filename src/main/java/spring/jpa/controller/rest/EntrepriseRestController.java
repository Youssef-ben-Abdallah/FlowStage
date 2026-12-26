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
import spring.jpa.dto.EntrepriseDTO;
import spring.jpa.service.EntrepriseService;

@RestController
@RequestMapping("/api/entreprises")
public class EntrepriseRestController {

    private final EntrepriseService entrepriseService;

    public EntrepriseRestController(EntrepriseService entrepriseService) {
        this.entrepriseService = entrepriseService;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping(produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public List<EntrepriseDTO> listerToutes() {
        return entrepriseService.listerToutes().stream()
                .map(DtoMapper::toDTO)
                .collect(Collectors.toList());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping(value = "/page", produces = MediaType.APPLICATION_JSON_VALUE)
    public Page<EntrepriseDTO> rechercher(
            @RequestParam(defaultValue = "") String motCle,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return entrepriseService.rechercher(motCle, PageRequest.of(Math.max(0, page), Math.min(100, Math.max(1, size)), Sort.by("nom").ascending()))
                .map(DtoMapper::toDTO);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping(value = "/{id}", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public EntrepriseDTO trouverParId(@PathVariable Long id) {
        return DtoMapper.toDTO(entrepriseService.trouverParId(id));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<EntrepriseDTO> creer(@Valid @RequestBody EntrepriseDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(DtoMapper.toDTO(entrepriseService.creer(DtoMapper.toEntity(dto))));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public EntrepriseDTO modifier(@PathVariable Long id, @Valid @RequestBody EntrepriseDTO dto) {
        return DtoMapper.toDTO(entrepriseService.modifier(id, DtoMapper.toEntity(dto)));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        entrepriseService.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
