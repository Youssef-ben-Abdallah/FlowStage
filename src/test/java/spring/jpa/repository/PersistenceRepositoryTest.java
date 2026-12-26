package spring.jpa.repository;

import static org.assertj.core.api.Assertions.assertThat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.TestPropertySource;
import spring.jpa.model.Administrateur;
import spring.jpa.model.Enseignant;
import spring.jpa.model.Entreprise;
import spring.jpa.model.EtapeStage;
import spring.jpa.model.Etudiant;
import spring.jpa.model.Livrable;
import spring.jpa.model.Observation;
import spring.jpa.model.Personne;
import spring.jpa.model.ReunionSuivi;
import spring.jpa.model.Role;
import spring.jpa.model.Stage;
import spring.jpa.model.StatutReunion;
import spring.jpa.model.StatutStage;
import spring.jpa.model.TypeLivrable;
import spring.jpa.model.User;

@DataJpaTest
@TestPropertySource(locations = "classpath:application-test.properties")
class PersistenceRepositoryTest {

    @Autowired private TestEntityManager entityManager;
    @Autowired private RoleRepository roleRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private PersonneRepository personneRepository;
    @Autowired private AdministrateurRepository administrateurRepository;
    @Autowired private EnseignantRepository enseignantRepository;
    @Autowired private EtudiantRepository etudiantRepository;
    @Autowired private EntrepriseRepository entrepriseRepository;
    @Autowired private StageRepository stageRepository;
    @Autowired private EtapeStageRepository etapeStageRepository;
    @Autowired private ReunionSuiviRepository reunionSuiviRepository;
    @Autowired private ObservationRepository observationRepository;
    @Autowired private LivrableRepository livrableRepository;

    @Test
    void testHeritageJoinedEtLienUserRole() {
        Role rAdmin = roleRepository.save(new Role("ADMIN", "Administrateur"));
        Role rEns = roleRepository.save(new Role("ENSEIGNANT", "Enseignant"));
        Role rEtu = roleRepository.save(new Role("ETUDIANT", "Etudiant"));

        User uAdmin = userRepository.save(new User("admin_t", "hash", true, Collections.singleton(rAdmin)));
        User uEns = userRepository.save(new User("ens_t", "hash", true, Collections.singleton(rEns)));
        User uEtu = userRepository.save(new User("etu_t", "hash", true, Collections.singleton(rEtu)));

        Administrateur admin = new Administrateur("Zayani", "Ali", "admin.t@iit.tn", "74000001", "Info", "Chef");
        admin.setUser(uAdmin);
        administrateurRepository.save(admin);

        Enseignant ens = new Enseignant("Ben Ali", "Sami", "ens.t@iit.tn", "74000002", "ENS-T1", "Prof", "Java");
        ens.setUser(uEns);
        enseignantRepository.save(ens);

        Etudiant etu = new Etudiant("Gharbi", "Lina", "etu.t@iit.tn", "50000003", "ETU-T1", "GL", "3ème");
        etu.setUser(uEtu);
        etudiantRepository.save(etu);

        List<Personne> toutes = personneRepository.findAll();
        assertThat(toutes).hasSize(3);
        assertThat(etudiantRepository.findByUserUsername("etu_t")).isPresent();
        assertThat(enseignantRepository.findByMatricule("ENS-T1")).isPresent();
        assertThat(administrateurRepository.findByUserUsername("admin_t")).isPresent();
    }

    @Test
    void testCycleCompletStageSuiviEtStatistiques() {
        Enseignant ens = enseignantRepository.save(
                new Enseignant("Trabelsi", "Karim", "karim@iit.tn", "74111111", "ENS-100", "MC", "Spring"));
        Etudiant etu1 = etudiantRepository.save(
                new Etudiant("Khelifi", "Sonia", "sonia@iit.tn", "50111111", "ETU-100", "GL", "3ème"));
        Etudiant etu2 = etudiantRepository.save(
                new Etudiant("Mansouri", "Yassine", "yassine@iit.tn", "50222222", "ETU-101", "Cloud", "2ème"));
        Entreprise ent = entrepriseRepository.save(
                new Entreprise("Vermeg", "Fintech", "El Ghazala", "Tunis", "rh@vermeg.com", "71000000", "M. Sami"));

        Stage s1 = new Stage("Plateforme Spring", "API REST + JWT",
                LocalDate.of(2026, 2, 1), LocalDate.of(2026, 6, 30), etu1, ens, ent);
        s1.setAvancement(50);
        s1 = stageRepository.save(s1);

        Stage s2 = new Stage("DevOps K8s", "Pipeline CI/CD",
                LocalDate.of(2026, 3, 1), LocalDate.of(2026, 7, 15), etu2, null, ent);
        s2 = stageRepository.save(s2);

        EtapeStage etape1 = new EtapeStage("Analyse", "UML", 1, LocalDate.of(2026, 2, 20), s1);
        etape1.setValidee(true);
        etapeStageRepository.save(etape1);
        etapeStageRepository.save(new EtapeStage("Backend", "Spring Boot", 2, LocalDate.of(2026, 4, 1), s1));

        reunionSuiviRepository.save(new ReunionSuivi(
                LocalDateTime.of(2026, 3, 5, 10, 0), "Salle B10", "Suivi initial",
                "Bon départ", StatutReunion.REALISEE, s1));

        observationRepository.save(new Observation("Très bon travail", "Ajouter tests", s1, ens));
        livrableRepository.save(new Livrable("Rapport v1", TypeLivrable.RAPPORT_INTERMEDIAIRE,
                "Version initiale", "https://example.com/rapport.pdf", s1));

        // Vérifications requêtes dérivées, filtrage paginé et statistiques
        assertThat(etudiantRepository.findEtudiantsByEnseignantId(ens.getId())).hasSize(1);
        assertThat(etapeStageRepository.countByStageId(s1.getId())).isEqualTo(2);
        assertThat(etapeStageRepository.countByStageIdAndValideeTrue(s1.getId())).isEqualTo(1);
        assertThat(reunionSuiviRepository.findByStageEnseignantIdOrderByDateReunionDesc(ens.getId())).hasSize(1);
        assertThat(observationRepository.findByStageIdOrderByDateCreationDesc(s1.getId())).hasSize(1);
        assertThat(livrableRepository.countByStageId(s1.getId())).isEqualTo(1);

        Page<Stage> filtres = stageRepository.filtrer("spring", StatutStage.EN_COURS, ent.getId(), ens.getId(), PageRequest.of(0, 10));
        assertThat(filtres.getTotalElements()).isEqualTo(1);

        assertThat(stageRepository.countByEnseignantIsNull()).isEqualTo(1);
        assertThat(stageRepository.calculerAvancementMoyen()).isEqualTo(25.0);
        assertThat(stageRepository.countStagesParEntreprise()).hasSize(1);
        assertThat(stageRepository.countStagesParEnseignant()).hasSize(1);

        // Vérifier cascade REMOVE après rechargement du contexte de persistance
        Long s1Id = s1.getId();
        Long s2Id = s2.getId();
        entityManager.flush();
        entityManager.clear();

        Stage stageRecharge = stageRepository.findById(s1Id).orElseThrow();
        stageRepository.delete(stageRecharge);
        stageRepository.flush();
        assertThat(etapeStageRepository.countByStageId(s1Id)).isZero();
        assertThat(reunionSuiviRepository.findByStageIdOrderByDateReunionDesc(s1Id)).isEmpty();
        assertThat(observationRepository.findByStageIdOrderByDateCreationDesc(s1Id)).isEmpty();
        assertThat(livrableRepository.countByStageId(s1Id)).isZero();
        assertThat(stageRepository.existsById(s2Id)).isTrue();
    }
}
