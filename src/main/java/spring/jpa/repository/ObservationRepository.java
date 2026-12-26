package spring.jpa.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import spring.jpa.model.Observation;

public interface ObservationRepository extends JpaRepository<Observation, Long> {

    List<Observation> findByStageIdOrderByDateCreationDesc(Long stageId);

    List<Observation> findByAuteurIdOrderByDateCreationDesc(Long auteurId);
}
