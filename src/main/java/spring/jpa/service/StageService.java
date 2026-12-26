package spring.jpa.service;

import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import spring.jpa.model.Stage;
import spring.jpa.model.StatutStage;

public interface StageService {

    Stage creer(Stage stage, Long etudiantId, Long entrepriseId, Long enseignantId);

    Stage modifier(Long id, Stage stage, Long entrepriseId, Long enseignantId);

    void supprimer(Long id);

    Stage trouverParId(Long id);

    List<Stage> listerTous();

    Page<Stage> filtrer(String motCle, StatutStage statut, Long entrepriseId, Long enseignantId, Pageable pageable);

    List<Stage> listerParEtudiant(Long etudiantId);

    List<Stage> listerParEnseignant(Long enseignantId);

    Stage affecterEnseignant(Long stageId, Long enseignantId);

    Stage changerStatut(Long stageId, StatutStage nouveauStatut);

    Stage declarerAvancement(Long stageId, int pourcentage, String commentaire);

    Map<String, Object> calculerStatistiques();
}
