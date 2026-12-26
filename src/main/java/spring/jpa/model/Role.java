package spring.jpa.model;

import java.io.Serializable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Entité Role (meme structure que Atelier 6).
 * Valeurs standard : ADMIN, ENSEIGNANT, ETUDIANT.
 */
@Entity
@Table(name = "roles")
public class Role implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column(length = 30)
    private String role;

    @Column(length = 120)
    private String description;

    public Role() {
        super();
    }

    public Role(String role, String description) {
        super();
        this.role = role;
        this.description = description;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return "Role [role=" + role + ", description=" + description + "]";
    }
}
