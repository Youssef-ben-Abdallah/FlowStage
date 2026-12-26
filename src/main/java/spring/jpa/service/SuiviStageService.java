package spring.jpa.service;

import java.util.List;
import spring.jpa.model.EtapeStage;
import spring.jpa.model.Livrable;
import spring.jpa.model.Observation;
import spring.jpa.model.ReunionSuivi;

public interface SuiviStageService {

    // Étapes de progression
    EtapeStage ajouterEtape(Long stageId, EtapeStage etape);

    EtapeStage validerEtape(Long etapeId, boolean validee);

    void supprimerEtape(Long etapeId);

    List<EtapeStage> listerEtapes(Long stageId);

    // Réunions de suivi
    ReunionSuivi planifierReunion(Long stageId, ReunionSuivi reunion);

    ReunionSuivi modifierReunion(Long reunionId, ReunionSuivi reunion);

    void supprimerReunion(Long reunionId);

    List<ReunionSuivi> listerReunionsParStage(Long stageId);

    List<ReunionSuivi> listerReunionsParEnseignant(Long enseignantId);

    // Observations et recommandations
    Observation ajouterObservation(Long stageId, Long enseignantId, Observation observation);

    void supprimerObservation(Long observationId);

    List<Observation> listerObservations(Long stageId);

    // Livrables
    Livrable deposerLivrable(Long stageId, Livrable livrable);

    void supprimerLivrable(Long livrableId);

    List<Livrable> listerLivrables(Long stageId);
}
