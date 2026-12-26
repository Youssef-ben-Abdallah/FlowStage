package spring.jpa.service;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import spring.jpa.model.Entreprise;

public interface EntrepriseService {

    Entreprise creer(Entreprise entreprise);

    Entreprise modifier(Long id, Entreprise entreprise);

    void supprimer(Long id);

    Entreprise trouverParId(Long id);

    List<Entreprise> listerToutes();

    Page<Entreprise> rechercher(String motCle, Pageable pageable);
}
