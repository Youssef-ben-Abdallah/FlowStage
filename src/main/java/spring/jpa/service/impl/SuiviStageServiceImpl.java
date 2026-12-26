package spring.jpa.service.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import spring.jpa.exception.ResourceNotFoundException;
import spring.jpa.model.Enseignant;
import spring.jpa.model.EtapeStage;
import spring.jpa.model.Livrable;
import spring.jpa.model.Observation;
import spring.jpa.model.ReunionSuivi;
import spring.jpa.model.Stage;
import spring.jpa.model.StatutStage;
import spring.jpa.repository.EnseignantRepository;
import spring.jpa.repository.EtapeStageRepository;
import spring.jpa.repository.LivrableRepository;
import spring.jpa.repository.ObservationRepository;
import spring.jpa.repository.ReunionSuiviRepository;
import spring.jpa.repository.StageRepository;
import spring.jpa.service.SuiviStageService;

@Service
@Transactional
public class SuiviStageServiceImpl implements SuiviStageService {

    private final StageRepository stageRepository;
    private final EnseignantRepository enseignantRepository;
    private final EtapeStageRepository etapeStageRepository;
    private final ReunionSuiviRepository reunionSuiviRepository;
    private final ObservationRepository observationRepository;
    private final LivrableRepository livrableRepository;

    public SuiviStageServiceImpl(StageRepository stageRepository,
                                 EnseignantRepository enseignantRepository,
                                 EtapeStageRepository etapeStageRepository,
                                 ReunionSuiviRepository reunionSuiviRepository,
                                 ObservationRepository observationRepository,
                                 LivrableRepository livrableRepository) {
        this.stageRepository = stageRepository;
        this.enseignantRepository = enseignantRepository;
        this.etapeStageRepository = etapeStageRepository;
        this.reunionSuiviRepository = reunionSuiviRepository;
        this.observationRepository = observationRepository;
        this.livrableRepository = livrableRepository;
    }

    // ===================== ÉTAPES DE PROGRESSION =====================

    @Override
    public EtapeStage ajouterEtape(Long stageId, EtapeStage etape) {
        Stage stage = trouverStage(stageId);
        etape.setStage(stage);
        if (org.hibernate.Hibernate.isInitialized(stage.getEtapes())) {
            stage.getEtapes().add(etape);
        }
        EtapeStage saved = etapeStageRepository.save(etape);
        recalculerAvancementStage(stage);
        return saved;
    }

    @Override
    public EtapeStage validerEtape(Long etapeId, boolean validee) {
        EtapeStage etape = etapeStageRepository.findById(etapeId)
                .orElseThrow(() -> new ResourceNotFoundException("Étape introuvable avec l'id : " + etapeId));
        etape.setValidee(validee);
        etape.setDateValidation(validee ? LocalDate.now() : null);
        EtapeStage saved = etapeStageRepository.save(etape);
        recalculerAvancementStage(saved.getStage());
        return saved;
    }

    @Override
    public void supprimerEtape(Long etapeId) {
        EtapeStage etape = etapeStageRepository.findById(etapeId)
                .orElseThrow(() -> new ResourceNotFoundException("Étape introuvable avec l'id : " + etapeId));
        Stage stage = etape.getStage();
        if (org.hibernate.Hibernate.isInitialized(stage.getEtapes())) {
            stage.getEtapes().remove(etape);
        }
        etapeStageRepository.delete(etape);
        etapeStageRepository.flush();
        recalculerAvancementStage(stage);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EtapeStage> listerEtapes(Long stageId) {
        return etapeStageRepository.findByStageIdOrderByOrdreAsc(stageId);
    }

    // ===================== RÉUNIONS DE SUIVI =====================

    @Override
    public ReunionSuivi planifierReunion(Long stageId, ReunionSuivi reunion) {
        Stage stage = trouverStage(stageId);
        reunion.setStage(stage);
        if (org.hibernate.Hibernate.isInitialized(stage.getReunions())) {
            stage.getReunions().add(reunion);
        }
        return reunionSuiviRepository.save(reunion);
    }

    @Override
    public ReunionSuivi modifierReunion(Long reunionId, ReunionSuivi details) {
        ReunionSuivi existante = reunionSuiviRepository.findById(reunionId)
                .orElseThrow(() -> new ResourceNotFoundException("Réunion introuvable avec l'id : " + reunionId));
        existante.setDateReunion(details.getDateReunion());
        existante.setLieuOuLien(details.getLieuOuLien());
        existante.setOrdreDuJour(details.getOrdreDuJour());
        existante.setCompteRendu(details.getCompteRendu());
        if (details.getStatut() != null) {
            existante.setStatut(details.getStatut());
        }
        return reunionSuiviRepository.save(existante);
    }

    @Override
    public void supprimerReunion(Long reunionId) {
        var item = reunionSuiviRepository.findById(reunionId)
                .orElseThrow(() -> new ResourceNotFoundException("Réunion introuvable avec l'id : " + reunionId));
        Stage stage = item.getStage();
        if (org.hibernate.Hibernate.isInitialized(stage.getReunions())) {
            stage.getReunions().remove(item);
        }
        reunionSuiviRepository.delete(item);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReunionSuivi> listerReunionsParStage(Long stageId) {
        return reunionSuiviRepository.findByStageIdOrderByDateReunionDesc(stageId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReunionSuivi> listerReunionsParEnseignant(Long enseignantId) {
        return reunionSuiviRepository.findByStageEnseignantIdOrderByDateReunionDesc(enseignantId);
    }

    // ===================== OBSERVATIONS =====================

    @Override
    public Observation ajouterObservation(Long stageId, Long enseignantId, Observation observation) {
        Stage stage = trouverStage(stageId);
        observation.setStage(stage);
        if (org.hibernate.Hibernate.isInitialized(stage.getObservations())) {
            stage.getObservations().add(observation);
        }
        if (enseignantId != null) {
            Enseignant auteur = enseignantRepository.findById(enseignantId)
                    .orElseThrow(() -> new ResourceNotFoundException("Enseignant introuvable avec l'id : " + enseignantId));
            observation.setAuteur(auteur);
        }
        if (observation.getDateCreation() == null) {
            observation.setDateCreation(LocalDateTime.now());
        }
        return observationRepository.save(observation);
    }

    @Override
    public void supprimerObservation(Long observationId) {
        var item = observationRepository.findById(observationId)
                .orElseThrow(() -> new ResourceNotFoundException("Observation introuvable avec l'id : " + observationId));
        Stage stage = item.getStage();
        if (org.hibernate.Hibernate.isInitialized(stage.getObservations())) {
            stage.getObservations().remove(item);
        }
        observationRepository.delete(item);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Observation> listerObservations(Long stageId) {
        return observationRepository.findByStageIdOrderByDateCreationDesc(stageId);
    }

    // ===================== LIVRABLES =====================

    @Override
    public Livrable deposerLivrable(Long stageId, Livrable livrable) {
        Stage stage = trouverStage(stageId);
        if (!livrable.isLienValide()) {
            throw new spring.jpa.exception.BusinessException("Indiquez un lien HTTP ou HTTPS valide.");
        }
        livrable.setStage(stage);
        if (org.hibernate.Hibernate.isInitialized(stage.getLivrables())) {
            stage.getLivrables().add(livrable);
        }
        if (livrable.getDateDepot() == null) {
            livrable.setDateDepot(LocalDateTime.now());
        }
        return livrableRepository.save(livrable);
    }

    @Override
    public void supprimerLivrable(Long livrableId) {
        var item = livrableRepository.findById(livrableId)
                .orElseThrow(() -> new ResourceNotFoundException("Livrable introuvable avec l'id : " + livrableId));
        Stage stage = item.getStage();
        if (org.hibernate.Hibernate.isInitialized(stage.getLivrables())) {
            stage.getLivrables().remove(item);
        }
        livrableRepository.delete(item);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Livrable> listerLivrables(Long stageId) {
        return livrableRepository.findByStageIdOrderByDateDepotDesc(stageId);
    }

    // ===================== UTILITAIRES =====================

    private Stage trouverStage(Long stageId) {
        return stageRepository.findById(stageId)
                .orElseThrow(() -> new ResourceNotFoundException("Stage introuvable avec l'id : " + stageId));
    }

    private void recalculerAvancementStage(Stage stage) {
        long total = etapeStageRepository.countByStageId(stage.getId());
        long validees = etapeStageRepository.countByStageIdAndValideeTrue(stage.getId());
        boolean complete = total > 0 && validees == total;
        int pct = total == 0 ? 0 : (int) Math.round(validees * 100.0 / total);
        stage.setProgressionValidee(complete ? 100 : Math.min(99, pct));
        if (stage.getStatut() != StatutStage.ANNULE) {
            if (stage.getEnseignant() == null) stage.setStatut(StatutStage.EN_ATTENTE);
            else if (complete) stage.setStatut(StatutStage.VALIDE);
            else if (stage.getStatut() == StatutStage.VALIDE) stage.setStatut(StatutStage.EN_COURS);
        }
        stageRepository.save(stage);
    }
}
