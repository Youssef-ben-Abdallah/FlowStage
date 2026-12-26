package spring.jpa.controller.rest;

import java.util.List;
import java.util.stream.Collectors;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import spring.jpa.dto.AuthResponseDTO;
import spring.jpa.dto.LoginRequestDTO;
import spring.jpa.model.Personne;
import spring.jpa.repository.PersonneRepository;
import spring.jpa.security.JwtService;

/**
 * Authentification JWT Stateless (Atelier 6 - Partie 02).
 */
@RestController
@RequestMapping("/api")
public class AuthRestController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final PersonneRepository personneRepository;

    public AuthRestController(AuthenticationManager authenticationManager,
                              JwtService jwtService,
                              PersonneRepository personneRepository) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.personneRepository = personneRepository;
    }

    @PostMapping(value = "/auth/login",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String token = jwtService.genererToken(userDetails);

        AuthResponseDTO.UserInfoDTO userInfo = buildUserInfo(userDetails);
        return ResponseEntity.ok(new AuthResponseDTO(token, jwtService.getExpirationMs(), userInfo));
    }

    /**
     * Équivalent de getInfosUser (Atelier 6) : retourne le profil courant à partir du JWT.
     */
    @GetMapping(value = "/users/me", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AuthResponseDTO.UserInfoDTO> getInfosUser(Authentication authentication) {
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        return ResponseEntity.ok(buildUserInfo(userDetails));
    }

    private AuthResponseDTO.UserInfoDTO buildUserInfo(UserDetails userDetails) {
        List<String> roles = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        Personne p = personneRepository.findByUserUsername(userDetails.getUsername()).orElse(null);
        return new AuthResponseDTO.UserInfoDTO(
                userDetails.getUsername(),
                roles,
                p != null ? p.getId() : null,
                p != null ? p.getNom() : userDetails.getUsername(),
                p != null ? p.getPrenom() : "",
                p != null ? p.getEmail() : null
        );
    }
}
