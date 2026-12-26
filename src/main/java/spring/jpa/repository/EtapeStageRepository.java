package spring.jpa.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import spring.jpa.model.EtapeStage;

public interface EtapeStageRepository extends JpaRepository<EtapeStage, Long> {

    List<EtapeStage> findByStageIdOrderByOrdreAsc(Long stageId);

    long countByStageId(Long stageId);

    long countByStageIdAndValideeTrue(Long stageId);
}
