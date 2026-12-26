package spring.jpa.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Observation et recommandations ajoutées par l'enseignant encadrant sur un stage.
 */
@Entity
@Table(name = "observation")
public class Observation implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(min = 3, max = 1000)
    @Column(length = 1000, nullable = false)
    private String contenu;

    @Size(max = 1000)
    @Column(length = 1000)
    private String recommandations;

    @Column(nullable = false)
    private LocalDateTime dateCreation;

    @NotNull
    @ManyToOne(optional = false)
    @JoinColumn(name = "stage_id", nullable = false)
    private Stage stage;

    @ManyToOne
    @JoinColumn(name = "auteur_id")
    private Enseignant auteur;

    public Observation() {
        super();
    }

    public Observation(String contenu, String recommandations, Stage stage, Enseignant auteur) {
        super();
        this.contenu = contenu;
        this.recommandations = recommandations;
        this.stage = stage;
        this.auteur = auteur;
        this.dateCreation = LocalDateTime.now();
    }

    @PrePersist
    protected void onCreate() {
        if (this.dateCreation == null) {
            this.dateCreation = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getContenu() {
        return contenu;
    }

    public void setContenu(String contenu) {
        this.contenu = contenu;
    }

    public String getRecommandations() {
        return recommandations;
    }

    public void setRecommandations(String recommandations) {
        this.recommandations = recommandations;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public Stage getStage() {
        return stage;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    public Enseignant getAuteur() {
        return auteur;
    }

    public void setAuteur(Enseignant auteur) {
        this.auteur = auteur;
    }

    @Override
    public String toString() {
        return "Observation [id=" + id + ", dateCreation=" + dateCreation + "]";
    }
}
