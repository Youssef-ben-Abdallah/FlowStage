package spring.jpa.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import spring.jpa.exception.BusinessException;
import spring.jpa.model.Enseignant;
import spring.jpa.model.Entreprise;
import spring.jpa.model.EtapeStage;
import spring.jpa.model.Etudiant;
import spring.jpa.model.Stage;
import spring.jpa.model.StatutStage;
import spring.jpa.repository.EnseignantRepository;
import spring.jpa.repository.EntrepriseRepository;
import spring.jpa.repository.EtapeStageRepository;
import spring.jpa.repository.EtudiantRepository;
import spring.jpa.repository.LivrableRepository;
import spring.jpa.repository.ObservationRepository;
import spring.jpa.repository.ReunionSuiviRepository;
import spring.jpa.repository.StageRepository;
import spring.jpa.service.impl.StageServiceImpl;
import spring.jpa.service.impl.SuiviStageServiceImpl;

@ExtendWith(MockitoExtension.class)
class StageAndSuiviServiceTest {

    @Mock private StageRepository stageRepository;
    @Mock private EtudiantRepository etudiantRepository;
    @Mock private EnseignantRepository enseignantRepository;
    @Mock private EntrepriseRepository entrepriseRepository;
    @Mock private EtapeStageRepository etapeStageRepository;
    @Mock private ReunionSuiviRepository reunionSuiviRepository;
    @Mock private ObservationRepository observationRepository;
    @Mock private LivrableRepository livrableRepository;

    @InjectMocks private StageServiceImpl stageService;
    @InjectMocks private SuiviStageServiceImpl suiviStageService;

    @Test
    void creerStageAvecDatesInvalidesLeveBusinessException() {
        Stage stage = new Stage();
        stage.setTitre("Stage invalide");
        stage.setDateDebut(LocalDate.of(2026, 6, 1));
        stage.setDateFin(LocalDate.of(2026, 5, 1));

        assertThatThrownBy(() -> stageService.creer(stage, 1L, 1L, null))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("date de fin");
    }

    @Test
    void affecterEnseignantPasseStageEnCours() {
        Stage stage = new Stage("Test", "Desc", LocalDate.of(2026, 2, 1), LocalDate.of(2026, 6, 1),
                new Etudiant(), null, new Entreprise());
        stage.setId(10L);
        stage.setStatut(StatutStage.EN_ATTENTE);

        Enseignant ens = new Enseignant("Ben", "Karim", "k@iit.tn", "74", "ENS-1", "MC", "Web");
        ens.setId(2L);

        when(stageRepository.findById(10L)).thenReturn(Optional.of(stage));
        when(enseignantRepository.findById(2L)).thenReturn(Optional.of(ens));
        when(stageRepository.save(any(Stage.class))).thenAnswer(inv -> inv.getArgument(0));

        Stage res = stageService.affecterEnseignant(10L, 2L);
        assertThat(res.getEnseignant()).isEqualTo(ens);
        assertThat(res.getStatut()).isEqualTo(StatutStage.EN_COURS);
    }

    @Test
    void declarerAvancementInvalideLeveBusinessException() {
        assertThatThrownBy(() -> stageService.declarerAvancement(1L, 120, "trop haut"))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void validerToutesLesEtapesPasseAvancementA100EtStatutValide() {
        Stage stage = new Stage("Test", "Desc", LocalDate.of(2026, 2, 1), LocalDate.of(2026, 6, 1),
                new Etudiant(), new Enseignant(), new Entreprise());
        stage.setId(5L);
        stage.setStatut(StatutStage.EN_COURS);

        EtapeStage etape = new EtapeStage("Soutenance", "Finale", 2, LocalDate.of(2026, 5, 20), stage);
        etape.setId(9L);

        when(etapeStageRepository.findById(9L)).thenReturn(Optional.of(etape));
        when(etapeStageRepository.save(any(EtapeStage.class))).thenAnswer(inv -> inv.getArgument(0));
        when(etapeStageRepository.countByStageId(5L)).thenReturn(2L);
        when(etapeStageRepository.countByStageIdAndValideeTrue(5L)).thenReturn(2L);
        when(stageRepository.save(any(Stage.class))).thenAnswer(inv -> inv.getArgument(0));

        EtapeStage res = suiviStageService.validerEtape(9L, true);

        assertThat(res.isValidee()).isTrue();
        assertThat(res.getDateValidation()).isNotNull();
        assertThat(stage.getProgressionValidee()).isEqualTo(100);
        assertThat(stage.getStatut()).isEqualTo(StatutStage.VALIDE);
    }

    @Test
    void versionObsoleteRefuseeAvantModification() {
        Stage stage = new Stage();
        stage.setVersion(2);
        stage.setTitre("Original");
        when(stageRepository.findById(1L)).thenReturn(Optional.of(stage));
        Stage details = new Stage("Édition", "Texte", LocalDate.now(), LocalDate.now(),
                new Etudiant(), new Enseignant(), new Entreprise());
        details.setVersion(1);
        assertThatThrownBy(() -> stageService.modifier(1L, details, null, null))
            .isInstanceOf(org.springframework.dao.OptimisticLockingFailureException.class);
        assertThat(stage.getTitre()).isEqualTo("Original");
    }
}
