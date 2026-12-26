package spring.jpa.model;

import java.io.Serializable;
import java.util.Collection;
import java.util.HashSet;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Entité User pour l'authentification (meme approche que Atelier 6).
 * Séparée de Personne pour découpler la sécurité du modèle métier.
 */
@Entity
@Table(name = "users")
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @NotBlank
    @Size(min = 3, max = 60)
    @Column(length = 60)
    private String username;

    @JsonIgnore
    @NotBlank
    @Column(length = 255, nullable = false)
    private String password;

    private boolean actived = true;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "USERS_ROLES",
            joinColumns = @JoinColumn(name = "user_username"),
            inverseJoinColumns = @JoinColumn(name = "roles_role")
    )
    private Collection<Role> roles = new HashSet<>();

    @JsonIgnore
    @OneToOne(mappedBy = "user")
    private Personne personne;

    public User() {
        super();
    }

    public User(String username, String password, boolean actived, Collection<Role> roles) {
        super();
        this.username = username;
        this.password = password;
        this.actived = actived;
        this.roles = roles != null ? roles : new HashSet<>();
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean isActived() {
        return actived;
    }

    public void setActived(boolean actived) {
        this.actived = actived;
    }

    public Collection<Role> getRoles() {
        return roles;
    }

    public void setRoles(Collection<Role> roles) {
        this.roles = roles;
    }

    public Personne getPersonne() {
        return personne;
    }

    public void setPersonne(Personne personne) {
        this.personne = personne;
    }

    @Override
    public String toString() {
        return "User [username=" + username + ", actived=" + actived + ", roles=" + roles + "]";
    }
}
