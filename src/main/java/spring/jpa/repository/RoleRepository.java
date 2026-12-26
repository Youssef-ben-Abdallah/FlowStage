package spring.jpa.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import spring.jpa.model.Role;

public interface RoleRepository extends JpaRepository<Role, String> {
}
