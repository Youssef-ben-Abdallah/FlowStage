package spring.jpa.config;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import spring.jpa.model.Administrateur;
import spring.jpa.model.Enseignant;
import spring.jpa.model.Entreprise;
import spring.jpa.model.EtapeStage;
import spring.jpa.model.Etudiant;
import spring.jpa.model.Livrable;
import spring.jpa.model.Observation;
import spring.jpa.model.ReunionSuivi;
import spring.jpa.model.Role;
import spring.jpa.model.Stage;
import spring.jpa.model.StatutReunion;
import spring.jpa.model.StatutStage;
import spring.jpa.model.TypeLivrable;
import spring.jpa.model.User;
import spring.jpa.repository.AdministrateurRepository;
import spring.jpa.repository.EnseignantRepository;
import spring.jpa.repository.EntrepriseRepository;
import spring.jpa.repository.EtapeStageRepository;
import spring.jpa.repository.EtudiantRepository;
import spring.jpa.repository.LivrableRepository;
import spring.jpa.repository.ObservationRepository;
import spring.jpa.repository.ReunionSuiviRepository;
import spring.jpa.repository.RoleRepository;
import spring.jpa.repository.StageRepository;
import spring.jpa.repository.UserRepository;

/**
 * Initialise des données de démonstration cohérentes au premier démarrage (idempotent).
 * Désactivable via la propriété app.seed.enabled=false (utilisée dans les tests).
 */
@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = false)
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final AdministrateurRepository administrateurRepository;
    private final EnseignantRepository enseignantRepository;
    private final EtudiantRepository etudiantRepository;
    private final EntrepriseRepository entrepriseRepository;
    private final StageRepository stageRepository;
    private final EtapeStageRepository etapeStageRepository;
    private final ReunionSuiviRepository reunionSuiviRepository;
    private final ObservationRepository observationRepository;
    private final LivrableRepository livrableRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(RoleRepository roleRepository,
                           UserRepository userRepository,
                           AdministrateurRepository administrateurRepository,
                           EnseignantRepository enseignantRepository,
                           EtudiantRepository etudiantRepository,
                           EntrepriseRepository entrepriseRepository,
                           StageRepository stageRepository,
                           EtapeStageRepository etapeStageRepository,
                           ReunionSuiviRepository reunionSuiviRepository,
                           ObservationRepository observationRepository,
                           LivrableRepository livrableRepository,
                           PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.administrateurRepository = administrateurRepository;
        this.enseignantRepository = enseignantRepository;
        this.etudiantRepository = etudiantRepository;
        this.entrepriseRepository = entrepriseRepository;
        this.stageRepository = stageRepository;
        this.etapeStageRepository = etapeStageRepository;
        this.reunionSuiviRepository = reunionSuiviRepository;
        this.observationRepository = observationRepository;
        this.livrableRepository = livrableRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        // 1. Rôles
        Role roleAdmin = getOrCreateRole("ADMIN", "Administrateur pédagogique");
        Role roleEnseignant = getOrCreateRole("ENSEIGNANT", "Enseignant encadrant");
        Role roleEtudiant = getOrCreateRole("ETUDIANT", "Étudiant stagiaire");

        // Ne pas dupliquer les données métier si déjà présentes
        if (stageRepository.count() > 0 || administrateurRepository.count() > 0) {
            return;
        }

        // 2. Administrateur pédagogique (admin / admin123)
        User adminUser = userRepository.save(new User(
                "admin", passwordEncoder.encode("admin123"), true, Collections.singleton(roleAdmin)));
        Administrateur admin = new Administrateur(
                "Zayani", "Mohamed", "admin@iit.tn", "+216 74 000 001",
                "Génie Informatique", "Responsable pédagogique des stages");
        admin.setUser(adminUser);
        administrateurRepository.save(admin);

        // 3. Enseignants encadrants (ens1 / ens123, ens2 / ens123)
        User ens1User = userRepository.save(new User(
                "ens1", passwordEncoder.encode("ens123"), true, Collections.singleton(roleEnseignant)));
        Enseignant ens1 = new Enseignant(
                "Ben Salem", "Karim", "karim.bensalem@iit.tn", "+216 74 111 001",
                "ENS-2026-001", "Maître Assistant", "Architecture logicielle & Spring");
        ens1.setUser(ens1User);
        ens1 = enseignantRepository.save(ens1);

        User ens2User = userRepository.save(new User(
                "ens2", passwordEncoder.encode("ens123"), true, Collections.singleton(roleEnseignant)));
        Enseignant ens2 = new Enseignant(
                "Trabelsi", "Amira", "amira.trabelsi@iit.tn", "+216 74 111 002",
                "ENS-2026-002", "Professeur", "Cloud & DevOps");
        ens2.setUser(ens2User);
        ens2 = enseignantRepository.save(ens2);

        // 4. Étudiants stagiaires (etu1 / etu123, etu2 / etu123, etu3 / etu123)
        User etu1User = userRepository.save(new User(
                "etu1", passwordEncoder.encode("etu123"), true, Collections.singleton(roleEtudiant)));
        Etudiant etu1 = new Etudiant(
                "Gharbi", "Yassine", "yassine.gharbi@iit.tn", "+216 50 222 001",
                "ETU-2026-101", "Génie Logiciel", "3ème année");
        etu1.setUser(etu1User);
        etu1 = etudiantRepository.save(etu1);

        User etu2User = userRepository.save(new User(
                "etu2", passwordEncoder.encode("etu123"), true, Collections.singleton(roleEtudiant)));
        Etudiant etu2 = new Etudiant(
                "Khelifi", "Sonia", "sonia.khelifi@iit.tn", "+216 50 222 002",
                "ETU-2026-102", "Génie Logiciel", "3ème année");
        etu2.setUser(etu2User);
        etu2 = etudiantRepository.save(etu2);

        User etu3User = userRepository.save(new User(
                "etu3", passwordEncoder.encode("etu123"), true, Collections.singleton(roleEtudiant)));
        Etudiant etu3 = new Etudiant(
                "Mansouri", "Oussama", "oussama.mansouri@iit.tn", "+216 50 222 003",
                "ETU-2026-103", "Réseaux & Cloud", "2ème année");
        etu3.setUser(etu3User);
        etu3 = etudiantRepository.save(etu3);

        // 5. Entreprises d'accueil
        Entreprise ent1 = entrepriseRepository.save(new Entreprise(
                "Vermeg", "Fintech & Logiciels", "Technopole El Ghazala", "Tunis",
                "rh@vermeg.com", "+216 71 100 200", "M. Sami Haddad"));
        Entreprise ent2 = entrepriseRepository.save(new Entreprise(
                "Sofrecom Tunisie", "IT & Télécoms", "Zone Urbaine Nord", "Tunis",
                "stages@sofrecom.tn", "+216 71 300 400", "Mme Nadia Jaziri"));
        Entreprise ent3 = entrepriseRepository.save(new Entreprise(
                "Sfax Tech Hub", "Développement Web & IA", "Route de Tunis Km 3", "Sfax",
                "contact@sfaxtech.tn", "+216 74 500 600", "M. Walid Ayadi"));

        // 6. Stages
        Stage s1 = new Stage(
                "Conception d'une plateforme microservices Spring Boot",
                "Migration d'un module monolithique vers une architecture modulaire Spring Boot & Docker.",
                LocalDate.now().plusDays(-85), LocalDate.now().plusDays(64),
                etu1, ens1, ent1);
        s1.setStatut(StatutStage.EN_COURS);
        s1.setProgressionValidee(50);
        s1.declarer(15, "Cadrage du sujet et définition des objectifs.");
        s1.declarer(50, "Modèle JPA terminé et API REST en cours de test.");
        s1 = stageRepository.save(s1);

        Stage s2 = new Stage(
                "Automatisation CI/CD et supervision Kubernetes",
                "Mise en place d'un pipeline Jenkins/GitHub Actions avec tableaux de bord Grafana.",
                LocalDate.now().plusDays(-71), LocalDate.now().plusDays(49),
                etu2, ens2, ent2);
        s2.setStatut(StatutStage.EN_COURS);
        s2.setProgressionValidee(33);
        s2.declarer(15, "Cadrage du sujet et définition des objectifs.");
        s2.declarer(33, "Conteneurisation Docker validée sur l'environnement de staging.");
        s2 = stageRepository.save(s2);

        Stage s3 = new Stage(
                "Portail collaboratif de gestion des projets étudiants",
                "Application web full-stack avec authentification JWT et tableau de bord analytique.",
                LocalDate.now().plusDays(-55), LocalDate.now().plusDays(79),
                etu3, null, ent3);
        s3.setStatut(StatutStage.EN_ATTENTE);
        s3.setAvancement(0);
        s3.setDateFin(LocalDate.now().plusDays(16));
        s3 = stageRepository.save(s3);

        // 7. Étapes de progression (Stage 1 : 2/4 validées = 50%)
        EtapeStage e1 = new EtapeStage("Analyse et cahier des charges", "Rédaction des spécifications et diagrammes UML", 1, LocalDate.now().plusDays(-66), s1);
        e1.setValidee(true);
        e1.setDateValidation(LocalDate.now().plusDays(-68));
        etapeStageRepository.save(e1);

        EtapeStage e2 = new EtapeStage("Conception BD et entités JPA", "Mapping objet-relationnel et tests de persistance", 2, LocalDate.now().plusDays(-41), s1);
        e2.setValidee(true);
        e2.setDateValidation(LocalDate.now().plusDays(-42));
        etapeStageRepository.save(e2);

        etapeStageRepository.save(new EtapeStage("Développement API REST & JWT", "Exposition des endpoints sécurisés avec DTO", 3, LocalDate.now().plusDays(4), s1));
        etapeStageRepository.save(new EtapeStage("Intégration Docker et soutenance", "Déploiement Compose et rapport final", 4, LocalDate.now().plusDays(49), s1));

        // Étapes (Stage 2 : 1/3 validée = 33%)
        EtapeStage e21 = new EtapeStage("Audit de l'existant", "Cartographie des services et dépendances", 1, LocalDate.now().plusDays(-55), s2);
        e21.setValidee(true);
        e21.setDateValidation(LocalDate.now().plusDays(-58));
        etapeStageRepository.save(e21);
        etapeStageRepository.save(new EtapeStage("Pipeline CI/CD", "Automatisation build/test/deploy", 2, LocalDate.now().plusDays(-6), s2));
        etapeStageRepository.save(new EtapeStage("Monitoring Grafana", "Métriques, logs et alertes", 3, LocalDate.now().plusDays(35), s2));

        // 8. Réunions de suivi
        reunionSuiviRepository.save(new ReunionSuivi(
                LocalDate.now().plusDays(-14).atTime(10, 0), "Salle B12 - IIT",
                "Validation du modèle de données et de la stratégie d'héritage JOINED",
                "Modèle validé. Penser à ajouter les tests @DataJpaTest.", StatutReunion.REALISEE, s1));
        reunionSuiviRepository.save(new ReunionSuivi(
                LocalDate.now().plusDays(3).atTime(14, 30), "https://meet.jit.si/iit-stage-s1",
                "Point d'avancement API REST et sécurité JWT",
                null, StatutReunion.PLANIFIEE, s1));
        reunionSuiviRepository.save(new ReunionSuivi(
                LocalDate.now().plusDays(7).atTime(9, 30), "Salle A04 - IIT",
                "Revue du Dockerfile et des workflows CI/CD",
                null, StatutReunion.PLANIFIEE, s2));

        // 9. Observations et recommandations
        observationRepository.save(new Observation(
                "Très bonne structuration des couches métier et des repositories.",
                "Ajouter la documentation des endpoints REST et vérifier les cas limites de dates.",
                s1, ens1));
        observationRepository.save(new Observation(
                "Environnement Docker fonctionnel et bien isolé.",
                "Ajouter un healthcheck sur la base de données dans docker-compose.yml.",
                s2, ens2));

        // 10. Livrables
        livrableRepository.save(new Livrable(
                "Cahier des charges v1.0", TypeLivrable.CAHIER_DES_CHARGES,
                "Spécifications fonctionnelles et diagrammes UML initiaux",
                "https://github.com/iit-stages/s1-docs/cahier-des-charges-v1.pdf", s1));
        livrableRepository.save(new Livrable(
                "Dépôt GitHub Backend", TypeLivrable.CODE_SOURCE,
                "Code Spring Boot avec couches JPA, Service et Security",
                "https://github.com/iit-stages/s1-backend", s1));
        livrableRepository.save(new Livrable(
                "Rapport intermédiaire", TypeLivrable.RAPPORT_INTERMEDIAIRE,
                "Avancement sur la conteneurisation et le pipeline CI",
                "https://github.com/iit-stages/s2-docs/rapport-intermediaire.pdf", s2));
    }

    private Role getOrCreateRole(String name, String description) {
        return roleRepository.findById(name)
                .orElseGet(() -> roleRepository.save(new Role(name, description)));
    }
}
