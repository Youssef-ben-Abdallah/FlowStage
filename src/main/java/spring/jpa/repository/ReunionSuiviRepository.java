package spring.jpa.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import spring.jpa.model.ReunionSuivi;
import spring.jpa.model.StatutReunion;

public interface ReunionSuiviRepository extends JpaRepository<ReunionSuivi, Long> {

    List<ReunionSuivi> findByStageIdOrderByDateReunionDesc(Long stageId);

    List<ReunionSuivi> findByStageEnseignantIdOrderByDateReunionDesc(Long enseignantId);

    List<ReunionSuivi> findByStatut(StatutReunion statut);

    long countByStatut(StatutReunion statut);
}
