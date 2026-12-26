package spring.jpa.model;

import java.util.ArrayList;
import java.util.Collection;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Acteur : Étudiant stagiaire.
 */
@Entity
@Table(name = "etudiant")
@DiscriminatorValue("ETUDIANT")
public class Etudiant extends Personne {

    private static final long serialVersionUID = 1L;

    @NotBlank
    @Size(max = 40)
    @Column(length = 40, nullable = false, unique = true)
    private String matricule;

    @NotBlank
    @Size(max = 80)
    @Column(length = 80, nullable = false)
    private String filiere;

    @NotBlank
    @Size(max = 40)
    @Column(length = 40, nullable = false)
    private String niveau;

    @JsonIgnore
    @OneToMany(mappedBy = "etudiant")
    private Collection<Stage> stages = new ArrayList<>();

    public Etudiant() {
        super();
    }

    public Etudiant(String nom, String prenom, String email, String telephone,
                    String matricule, String filiere, String niveau) {
        super(nom, prenom, email, telephone);
        this.matricule = matricule;
        this.filiere = filiere;
        this.niveau = niveau;
    }

    public String getMatricule() {
        return matricule;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
    }

    public String getFiliere() {
        return filiere;
    }

    public void setFiliere(String filiere) {
        this.filiere = filiere;
    }

    public String getNiveau() {
        return niveau;
    }

    public void setNiveau(String niveau) {
        this.niveau = niveau;
    }

    public Collection<Stage> getStages() {
        return stages;
    }

    public void setStages(Collection<Stage> stages) {
        this.stages = stages;
    }
}
