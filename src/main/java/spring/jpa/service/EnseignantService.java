package spring.jpa.service;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import spring.jpa.model.Enseignant;

public interface EnseignantService {

    Enseignant creer(Enseignant enseignant);

    Enseignant creerAvecCompte(Enseignant enseignant, String username, String rawPassword);

    Enseignant modifier(Long id, Enseignant enseignant);

    void supprimer(Long id);

    Enseignant trouverParId(Long id);

    Enseignant trouverParUsername(String username);

    List<Enseignant> listerTous();

    Page<Enseignant> rechercher(String motCle, Pageable pageable);
}
