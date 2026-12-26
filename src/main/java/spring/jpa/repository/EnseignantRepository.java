package spring.jpa.repository;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import spring.jpa.model.Enseignant;

public interface EnseignantRepository extends JpaRepository<Enseignant, Long> {

    Optional<Enseignant> findByMatricule(String matricule);

    Optional<Enseignant> findByEmail(String email);

    Optional<Enseignant> findByUserUsername(String username);

    boolean existsByMatricule(String matricule);

    boolean existsByEmail(String email);

    @Query("SELECT e FROM Enseignant e WHERE " +
            "LOWER(e.nom) LIKE LOWER(CONCAT('%', :mc, '%')) OR " +
            "LOWER(e.prenom) LIKE LOWER(CONCAT('%', :mc, '%')) OR " +
            "LOWER(e.matricule) LIKE LOWER(CONCAT('%', :mc, '%')) OR " +
            "LOWER(COALESCE(e.specialite, '')) LIKE LOWER(CONCAT('%', :mc, '%'))")
    Page<Enseignant> rechercher(@Param("mc") String motCle, Pageable pageable);
}
