package spring.jpa.repository;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import spring.jpa.model.Entreprise;

public interface EntrepriseRepository extends JpaRepository<Entreprise, Long> {

    Optional<Entreprise> findByNomIgnoreCase(String nom);

    boolean existsByNomIgnoreCase(String nom);

    @Query("SELECT e FROM Entreprise e WHERE " +
            "LOWER(e.nom) LIKE LOWER(CONCAT('%', :mc, '%')) OR " +
            "LOWER(COALESCE(e.secteur, '')) LIKE LOWER(CONCAT('%', :mc, '%')) OR " +
            "LOWER(COALESCE(e.ville, '')) LIKE LOWER(CONCAT('%', :mc, '%'))")
    Page<Entreprise> rechercher(@Param("mc") String motCle, Pageable pageable);
}
