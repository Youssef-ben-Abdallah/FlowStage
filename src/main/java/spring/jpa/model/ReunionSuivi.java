package spring.jpa.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import org.springframework.format.annotation.DateTimeFormat;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Réunion de suivi entre l'enseignant encadrant et l'étudiant stagiaire.
 */
@Entity
@Table(name = "reunion_suivi")
public class ReunionSuivi implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    @Column(nullable = false)
    private LocalDateTime dateReunion;

    @Size(max = 200)
    @Column(length = 200)
    private String lieuOuLien;

    @NotBlank
    @Size(min = 3, max = 300)
    @Column(length = 300, nullable = false)
    private String ordreDuJour;

    @Size(max = 1000)
    @Column(length = 1000)
    private String compteRendu;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private StatutReunion statut = StatutReunion.PLANIFIEE;

    @NotNull
    @ManyToOne(optional = false)
    @JoinColumn(name = "stage_id", nullable = false)
    private Stage stage;

    public ReunionSuivi() {
        super();
    }

    public ReunionSuivi(LocalDateTime dateReunion, String lieuOuLien, String ordreDuJour,
                        String compteRendu, StatutReunion statut, Stage stage) {
        super();
        this.dateReunion = dateReunion;
        this.lieuOuLien = lieuOuLien;
        this.ordreDuJour = ordreDuJour;
        this.compteRendu = compteRendu;
        this.statut = statut != null ? statut : StatutReunion.PLANIFIEE;
        this.stage = stage;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getDateReunion() {
        return dateReunion;
    }

    public void setDateReunion(LocalDateTime dateReunion) {
        this.dateReunion = dateReunion;
    }

    public String getLieuOuLien() {
        return lieuOuLien;
    }

    public void setLieuOuLien(String lieuOuLien) {
        this.lieuOuLien = lieuOuLien;
    }

    public String getOrdreDuJour() {
        return ordreDuJour;
    }

    public void setOrdreDuJour(String ordreDuJour) {
        this.ordreDuJour = ordreDuJour;
    }

    public String getCompteRendu() {
        return compteRendu;
    }

    public void setCompteRendu(String compteRendu) {
        this.compteRendu = compteRendu;
    }

    public StatutReunion getStatut() {
        return statut;
    }

    public void setStatut(StatutReunion statut) {
        this.statut = statut;
    }

    public Stage getStage() {
        return stage;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    @Override
    public String toString() {
        return "ReunionSuivi [id=" + id + ", dateReunion=" + dateReunion + ", statut=" + statut + "]";
    }
}
