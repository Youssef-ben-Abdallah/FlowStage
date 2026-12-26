package spring.jpa.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import spring.jpa.model.Administrateur;

public interface AdministrateurRepository extends JpaRepository<Administrateur, Long> {

    Optional<Administrateur> findByEmail(String email);

    Optional<Administrateur> findByUserUsername(String username);
}
