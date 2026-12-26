package spring.jpa.service;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import spring.jpa.model.Etudiant;

public interface EtudiantService {

    Etudiant creer(Etudiant etudiant);

    Etudiant creerAvecCompte(Etudiant etudiant, String username, String rawPassword);

    Etudiant modifier(Long id, Etudiant etudiant);

    void supprimer(Long id);

    Etudiant trouverParId(Long id);

    Etudiant trouverParUsername(String username);

    List<Etudiant> listerTous();

    Page<Etudiant> rechercher(String motCle, Pageable pageable);

    List<Etudiant> listerParEnseignant(Long enseignantId);
}
