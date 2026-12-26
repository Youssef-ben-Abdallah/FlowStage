package spring.jpa.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import spring.jpa.model.Etudiant;

public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {

    Optional<Etudiant> findByMatricule(String matricule);

    Optional<Etudiant> findByEmail(String email);

    Optional<Etudiant> findByUserUsername(String username);

    boolean existsByMatricule(String matricule);

    boolean existsByEmail(String email);

    List<Etudiant> findByFiliereIgnoreCase(String filiere);

    @Query("SELECT e FROM Etudiant e WHERE " +
            "LOWER(e.nom) LIKE LOWER(CONCAT('%', :mc, '%')) OR " +
            "LOWER(e.prenom) LIKE LOWER(CONCAT('%', :mc, '%')) OR " +
            "LOWER(e.matricule) LIKE LOWER(CONCAT('%', :mc, '%')) OR " +
            "LOWER(e.filiere) LIKE LOWER(CONCAT('%', :mc, '%'))")
    Page<Etudiant> rechercher(@Param("mc") String motCle, Pageable pageable);

    @Query("SELECT DISTINCT s.etudiant FROM Stage s WHERE s.enseignant.id = :enseignantId")
    List<Etudiant> findEtudiantsByEnseignantId(@Param("enseignantId") Long enseignantId);
}
