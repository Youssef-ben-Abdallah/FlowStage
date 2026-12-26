package spring.jpa.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Entreprise d'accueil des étudiants stagiaires.
 */
@Entity
@Table(name = "entreprise")
public class Entreprise implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(min = 2, max = 100)
    @Column(length = 100, nullable = false, unique = true)
    private String nom;

    @Size(max = 80)
    @Column(length = 80)
    private String secteur;

    @Size(max = 200)
    @Column(length = 200)
    private String adresse;

    @Size(max = 60)
    @Column(length = 60)
    private String ville;

    @Email
    @Size(max = 120)
    @Column(length = 120)
    private String email;

    @Size(max = 30)
    @Column(length = 30)
    private String telephone;

    @Size(max = 100)
    @Column(length = 100)
    private String tuteurEntreprise;

    @JsonIgnore
    @OneToMany(mappedBy = "entreprise")
    private Collection<Stage> stages = new ArrayList<>();

    public Entreprise() {
        super();
    }

    public Entreprise(String nom, String secteur, String adresse, String ville,
                      String email, String telephone, String tuteurEntreprise) {
        super();
        this.nom = nom;
        this.secteur = secteur;
        this.adresse = adresse;
        this.ville = ville;
        this.email = email;
        this.telephone = telephone;
        this.tuteurEntreprise = tuteurEntreprise;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getSecteur() {
        return secteur;
    }

    public void setSecteur(String secteur) {
        this.secteur = secteur;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getVille() {
        return ville;
    }

    public void setVille(String ville) {
        this.ville = ville;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getTuteurEntreprise() {
        return tuteurEntreprise;
    }

    public void setTuteurEntreprise(String tuteurEntreprise) {
        this.tuteurEntreprise = tuteurEntreprise;
    }

    public Collection<Stage> getStages() {
        return stages;
    }

    public void setStages(Collection<Stage> stages) {
        this.stages = stages;
    }

    @Override
    public String toString() {
        return "Entreprise [id=" + id + ", nom=" + nom + ", secteur=" + secteur + ", ville=" + ville + "]";
    }
}
