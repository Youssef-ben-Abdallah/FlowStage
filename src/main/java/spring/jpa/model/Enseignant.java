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
 * Acteur : Enseignant encadrant.
 */
@Entity
@Table(name = "enseignant")
@DiscriminatorValue("ENSEIGNANT")
public class Enseignant extends Personne {

    private static final long serialVersionUID = 1L;

    @NotBlank
    @Size(max = 40)
    @Column(length = 40, nullable = false, unique = true)
    private String matricule;

    @Size(max = 80)
    @Column(length = 80)
    private String grade;

    @Size(max = 100)
    @Column(length = 100)
    private String specialite;

    @JsonIgnore
    @OneToMany(mappedBy = "enseignant")
    private Collection<Stage> stagesEncadres = new ArrayList<>();

    public Enseignant() {
        super();
    }

    public Enseignant(String nom, String prenom, String email, String telephone,
                      String matricule, String grade, String specialite) {
        super(nom, prenom, email, telephone);
        this.matricule = matricule;
        this.grade = grade;
        this.specialite = specialite;
    }

    public String getMatricule() {
        return matricule;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public String getSpecialite() {
        return specialite;
    }

    public void setSpecialite(String specialite) {
        this.specialite = specialite;
    }

    public Collection<Stage> getStagesEncadres() {
        return stagesEncadres;
    }

    public void setStagesEncadres(Collection<Stage> stagesEncadres) {
        this.stagesEncadres = stagesEncadres;
    }
}
