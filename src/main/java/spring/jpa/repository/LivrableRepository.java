package spring.jpa.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import spring.jpa.model.Livrable;
import spring.jpa.model.TypeLivrable;

public interface LivrableRepository extends JpaRepository<Livrable, Long> {

    List<Livrable> findByStageIdOrderByDateDepotDesc(Long stageId);

    List<Livrable> findByStageIdAndType(Long stageId, TypeLivrable type);

    long countByStageId(Long stageId);
}
