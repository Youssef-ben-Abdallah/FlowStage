package spring.jpa.repository;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import spring.jpa.model.Stage;
import spring.jpa.model.StatutStage;

public interface StageRepository extends JpaRepository<Stage, Long> {

    List<Stage> findByEtudiantId(Long etudiantId);

    List<Stage> findByEnseignantId(Long enseignantId);

    List<Stage> findByEntrepriseId(Long entrepriseId);

    List<Stage> findByStatut(StatutStage statut);

    Page<Stage> findByStatut(StatutStage statut, Pageable pageable);

    Page<Stage> findByEntrepriseId(Long entrepriseId, Pageable pageable);

    Page<Stage> findByEnseignantId(Long enseignantId, Pageable pageable);

    Page<Stage> findByDateDebutBetween(LocalDate d1, LocalDate d2, Pageable pageable);

    long countByStatut(StatutStage statut);

    long countByEnseignantIsNull();

    @Query("SELECT AVG(s.avancement) FROM Stage s")
    Double calculerAvancementMoyen();

    @Query("SELECT s.entreprise.nom, COUNT(s) FROM Stage s GROUP BY s.entreprise.nom ORDER BY COUNT(s) DESC")
    List<Object[]> countStagesParEntreprise();

    @Query("SELECT CONCAT(s.enseignant.prenom, ' ', s.enseignant.nom, ' · ', s.enseignant.matricule), COUNT(s) FROM Stage s WHERE s.enseignant IS NOT NULL GROUP BY s.enseignant.id, s.enseignant.prenom, s.enseignant.nom, s.enseignant.matricule ORDER BY COUNT(s) DESC")
    List<Object[]> countStagesParEnseignant();

    @Query("SELECT s FROM Stage s WHERE " +
            "LOWER(s.titre) LIKE LOWER(CONCAT('%', :mc, '%')) OR " +
            "LOWER(s.etudiant.nom) LIKE LOWER(CONCAT('%', :mc, '%')) OR " +
            "LOWER(s.etudiant.prenom) LIKE LOWER(CONCAT('%', :mc, '%')) OR " +
            "LOWER(s.entreprise.nom) LIKE LOWER(CONCAT('%', :mc, '%'))")
    Page<Stage> rechercher(@Param("mc") String motCle, Pageable pageable);

    @Query("SELECT s FROM Stage s WHERE " +
            "(:mc = '' OR LOWER(s.titre) LIKE LOWER(CONCAT('%', :mc, '%')) OR " +
            "LOWER(s.etudiant.nom) LIKE LOWER(CONCAT('%', :mc, '%')) OR " +
            "LOWER(s.etudiant.prenom) LIKE LOWER(CONCAT('%', :mc, '%')) OR " +
            "LOWER(s.entreprise.nom) LIKE LOWER(CONCAT('%', :mc, '%'))) AND " +
            "(:statut IS NULL OR s.statut = :statut) AND " +
            "(:entrepriseId IS NULL OR s.entreprise.id = :entrepriseId) AND " +
            "(:enseignantId IS NULL OR s.enseignant.id = :enseignantId)")
    Page<Stage> filtrer(
            @Param("mc") String motCle,
            @Param("statut") StatutStage statut,
            @Param("entrepriseId") Long entrepriseId,
            @Param("enseignantId") Long enseignantId,
            Pageable pageable);

    boolean existsByEtudiantIdAndStatutIn(Long etudiantId, List<StatutStage> statuts);

    @Query("""
        select new spring.jpa.dto.Pilotage(s.id, s.titre, concat(e.prenom, ' ', e.nom), c.nom,
            case when a.id is null then null else concat(a.prenom, ' ', a.nom) end,
            s.statut, s.dateFin, s.avancement,
            min(case when t.validee = false then t.dateEcheance end),
            count(t.id), sum(case when t.validee = true then 1L else 0L end))
        from Stage s join s.etudiant e join s.entreprise c left join s.enseignant a
        left join e.user eu left join a.user au left join s.etapes t
        where :admin = true or eu.username = :student or au.username = :teacher
        group by s.id, s.titre, e.prenom, e.nom, c.nom, a.id, a.prenom, a.nom,
                 s.statut, s.dateFin, s.avancement
        order by s.dateFin, s.id
        """)
    List<spring.jpa.dto.Pilotage> pilotage(@Param("admin") boolean admin,
            @Param("student") String student, @Param("teacher") String teacher);
}
