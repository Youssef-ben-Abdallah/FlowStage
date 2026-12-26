package spring.jpa.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Size;

/**
 * Acteur : Administrateur pédagogique.
 */
@Entity
@Table(name = "administrateur")
@DiscriminatorValue("ADMIN")
public class Administrateur extends Personne {

    private static final long serialVersionUID = 1L;

    @Size(max = 80)
    @Column(length = 80)
    private String departement;

    @Size(max = 80)
    @Column(length = 80)
    private String fonction;

    public Administrateur() {
        super();
    }

    public Administrateur(String nom, String prenom, String email, String telephone, String departement, String fonction) {
        super(nom, prenom, email, telephone);
        this.departement = departement;
        this.fonction = fonction;
    }

    public String getDepartement() {
        return departement;
    }

    public void setDepartement(String departement) {
        this.departement = departement;
    }

    public String getFonction() {
        return fonction;
    }

    public void setFonction(String fonction) {
        this.fonction = fonction;
    }
}
