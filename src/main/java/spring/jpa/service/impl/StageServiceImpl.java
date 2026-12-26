package spring.jpa.service.impl;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import spring.jpa.exception.BusinessException;
import spring.jpa.exception.ResourceNotFoundException;
import spring.jpa.model.Enseignant;
import spring.jpa.model.Entreprise;
import spring.jpa.model.Etudiant;
import spring.jpa.model.Stage;
import spring.jpa.model.StatutReunion;
import spring.jpa.model.StatutStage;
import spring.jpa.repository.EnseignantRepository;
import spring.jpa.repository.EntrepriseRepository;
import spring.jpa.repository.EtudiantRepository;
import spring.jpa.repository.LivrableRepository;
import spring.jpa.repository.ReunionSuiviRepository;
import spring.jpa.repository.StageRepository;
import spring.jpa.service.StageService;

@Service
@Transactional
public class StageServiceImpl implements StageService {

    private final StageRepository stageRepository;
    private final EtudiantRepository etudiantRepository;
    private final EnseignantRepository enseignantRepository;
    private final EntrepriseRepository entrepriseRepository;
    private final ReunionSuiviRepository reunionSuiviRepository;
    private final LivrableRepository livrableRepository;

    public StageServiceImpl(StageRepository stageRepository,
                            EtudiantRepository etudiantRepository,
                            EnseignantRepository enseignantRepository,
                            EntrepriseRepository entrepriseRepository,
                            ReunionSuiviRepository reunionSuiviRepository,
                            LivrableRepository livrableRepository) {
        this.stageRepository = stageRepository;
        this.etudiantRepository = etudiantRepository;
        this.enseignantRepository = enseignantRepository;
        this.entrepriseRepository = entrepriseRepository;
        this.reunionSuiviRepository = reunionSuiviRepository;
        this.livrableRepository = livrableRepository;
    }

    @Override
    public Stage creer(Stage stage, Long etudiantId, Long entrepriseId, Long enseignantId) {
        validerDates(stage);

        Etudiant etudiant = etudiantRepository.findById(etudiantId)
                .orElseThrow(() -> new ResourceNotFoundException("Étudiant introuvable avec l'id : " + etudiantId));
        Entreprise entreprise = entrepriseRepository.findById(entrepriseId)
                .orElseThrow(() -> new ResourceNotFoundException("Entreprise introuvable avec l'id : " + entrepriseId));

        stage.setEtudiant(etudiant);
        stage.setEntreprise(entreprise);
        if (stage.getStatut() == null) {
            stage.setStatut(StatutStage.EN_ATTENTE);
        }

        if (enseignantId != null) {
            Enseignant enseignant = enseignantRepository.findById(enseignantId)
                    .orElseThrow(() -> new ResourceNotFoundException("Enseignant introuvable avec l'id : " + enseignantId));
            stage.setEnseignant(enseignant);
            if (stage.getStatut() == StatutStage.EN_ATTENTE) {
                stage.setStatut(StatutStage.EN_COURS);
            }
        }

        verifierStatut(stage);
        return stageRepository.save(stage);
    }

    @Override
    public Stage modifier(Long id, Stage details, Long entrepriseId, Long enseignantId) {
        validerDates(details);
        Stage existant = trouverParId(id);

        if (details.getVersion() != existant.getVersion())
            throw new org.springframework.dao.OptimisticLockingFailureException("Version obsolète");
        existant.setTitre(details.getTitre());
        existant.setDescription(details.getDescription());
        existant.setDateDebut(details.getDateDebut());
        existant.setDateFin(details.getDateFin());
        if (details.getStatut() != null) {
            existant.setStatut(details.getStatut());
        }

        if (entrepriseId != null) {
            Entreprise entreprise = entrepriseRepository.findById(entrepriseId)
                    .orElseThrow(() -> new ResourceNotFoundException("Entreprise introuvable avec l'id : " + entrepriseId));
            existant.setEntreprise(entreprise);
        }

        if (enseignantId != null) {
            Enseignant enseignant = enseignantRepository.findById(enseignantId)
                    .orElseThrow(() -> new ResourceNotFoundException("Enseignant introuvable avec l'id : " + enseignantId));
            existant.setEnseignant(enseignant);
        } else {
            existant.setEnseignant(null);
        }

        verifierStatut(existant);
        return stageRepository.save(existant);
    }

    @Override
    public void supprimer(Long id) {
        Stage existant = trouverParId(id);
        stageRepository.delete(existant);
    }

    @Override
    @Transactional(readOnly = true)
    public Stage trouverParId(Long id) {
        return stageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Stage introuvable avec l'id : " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Stage> listerTous() {
        return stageRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Stage> filtrer(String motCle, StatutStage statut, Long entrepriseId, Long enseignantId, Pageable pageable) {
        String mc = motCle == null ? "" : motCle.trim();
        return stageRepository.filtrer(mc, statut, entrepriseId, enseignantId, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Stage> listerParEtudiant(Long etudiantId) {
        return stageRepository.findByEtudiantId(etudiantId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Stage> listerParEnseignant(Long enseignantId) {
        return stageRepository.findByEnseignantId(enseignantId);
    }

    @Override
    public Stage affecterEnseignant(Long stageId, Long enseignantId) {
        Stage stage = trouverParId(stageId);
        Enseignant enseignant = enseignantRepository.findById(enseignantId)
                .orElseThrow(() -> new ResourceNotFoundException("Enseignant introuvable avec l'id : " + enseignantId));
        stage.setEnseignant(enseignant);
        if (stage.getStatut() == StatutStage.EN_ATTENTE) {
            stage.setStatut(StatutStage.EN_COURS);
        }
        verifierStatut(stage);
        return stageRepository.save(stage);
    }

    @Override
    public Stage changerStatut(Long stageId, StatutStage nouveauStatut) {
        if (nouveauStatut == null) {
            throw new BusinessException("Le statut ne peut pas être null.");
        }
        Stage stage = trouverParId(stageId);
        stage.setStatut(nouveauStatut);
        verifierStatut(stage);
        return stageRepository.save(stage);
    }

    @Override
    public Stage declarerAvancement(Long stageId, int pourcentage, String commentaire) {
        if (pourcentage < 0 || pourcentage > 100) {
            throw new BusinessException("Le pourcentage d'avancement doit être compris entre 0 et 100.");
        }
        Stage stage = trouverParId(stageId);
        if (commentaire != null && commentaire.length() > 500)
            throw new BusinessException("Le bilan ne peut dépasser 500 caractères.");
        stage.declarer(pourcentage, commentaire);
        verifierStatut(stage);
        return stageRepository.save(stage);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> calculerStatistiques() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalStages", stageRepository.count());
        stats.put("totalEtudiants", etudiantRepository.count());
        stats.put("totalEnseignants", enseignantRepository.count());
        stats.put("totalEntreprises", entrepriseRepository.count());
        stats.put("stagesSansEncadrant", stageRepository.countByEnseignantIsNull());
        stats.put("totalReunions", reunionSuiviRepository.count());
        stats.put("reunionsPlanifiees", reunionSuiviRepository.countByStatut(StatutReunion.PLANIFIEE));
        stats.put("totalLivrables", livrableRepository.count());

        Double moyenne = stageRepository.calculerAvancementMoyen();
        stats.put("avancementMoyen", moyenne != null ? Math.round(moyenne * 10.0) / 10.0 : 0.0);

        Map<String, Long> parStatut = new LinkedHashMap<>();
        for (StatutStage s : StatutStage.values()) {
            parStatut.put(s.name(), stageRepository.countByStatut(s));
        }
        stats.put("stagesParStatut", parStatut);

        Map<String, Long> parEntreprise = new LinkedHashMap<>();
        for (Object[] row : stageRepository.countStagesParEntreprise()) {
            parEntreprise.put((String) row[0], (Long) row[1]);
        }
        stats.put("stagesParEntreprise", parEntreprise);

        Map<String, Long> parEnseignant = new LinkedHashMap<>();
        for (Object[] row : stageRepository.countStagesParEnseignant()) {
            parEnseignant.put((String) row[0], (Long) row[1]);
        }
        stats.put("stagesParEnseignant", parEnseignant);

        return stats;
    }

    private void validerDates(Stage stage) {
        if (stage.getDateDebut() == null || stage.getDateFin() == null) {
            throw new BusinessException("Les dates de début et de fin sont obligatoires.");
        }
        if (stage.getDateFin().isBefore(stage.getDateDebut())) {
            throw new BusinessException("La date de fin doit être postérieure ou égale à la date de début.");
        }
    }

    private void verifierStatut(Stage stage) {
        if (stage.getStatut() == StatutStage.ANNULE) return;
        if (stage.getEnseignant() == null) {
            stage.setStatut(StatutStage.EN_ATTENTE);
        } else if (stage.getStatut() == StatutStage.EN_ATTENTE) {
            stage.setStatut(StatutStage.EN_COURS);
        }
        if (stage.getStatut() == StatutStage.VALIDE && stage.getProgressionValidee() != 100)
            throw new BusinessException("Toutes les étapes doivent être validées.");
    }
}
