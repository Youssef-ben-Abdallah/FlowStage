package spring.jpa.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Entité centrale Stage : relie un Etudiant, une Entreprise d'accueil et un Enseignant encadrant.
 */
@Entity
@Table(name = "stage")
public class Stage implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(min = 3, max = 150)
    @Column(length = 150, nullable = false)
    private String titre;

    @Size(max = 1000)
    @Column(length = 1000)
    private String description;

    @NotNull
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Column(nullable = false)
    private LocalDate dateDebut;

    @NotNull
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Column(nullable = false)
    private LocalDate dateFin;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(length = 25, nullable = false)
    private StatutStage statut = StatutStage.EN_ATTENTE;

    @Min(0)
    @Max(100)
    @Column(nullable = false)
    private int avancement = 0;

    @Size(max = 500)
    @Column(length = 500)
    private String dernierRapportAvancement;

    @ManyToOne(optional = false)
    @JoinColumn(name = "etudiant_id", nullable = false)
    private Etudiant etudiant;

    @ManyToOne
    @JoinColumn(name = "enseignant_id")
    private Enseignant enseignant;

    @ManyToOne(optional = false)
    @JoinColumn(name = "entreprise_id", nullable = false)
    private Entreprise entreprise;

    @JsonIgnore
    @OneToMany(mappedBy = "stage", cascade = {CascadeType.PERSIST, CascadeType.MERGE, CascadeType.REMOVE}, orphanRemoval = true)
    @OrderBy("ordre ASC")
    private List<EtapeStage> etapes = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "stage", cascade = {CascadeType.PERSIST, CascadeType.MERGE, CascadeType.REMOVE}, orphanRemoval = true)
    @OrderBy("dateReunion DESC")
    private List<ReunionSuivi> reunions = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "stage", cascade = {CascadeType.PERSIST, CascadeType.MERGE, CascadeType.REMOVE}, orphanRemoval = true)
    @OrderBy("dateCreation DESC")
    private List<Observation> observations = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "stage", cascade = {CascadeType.PERSIST, CascadeType.MERGE, CascadeType.REMOVE}, orphanRemoval = true)
    @OrderBy("dateDepot DESC")
    private List<Livrable> livrables = new ArrayList<>();

    public Stage() {
        super();
    }

    public Stage(String titre, String description, LocalDate dateDebut, LocalDate dateFin,
                 Etudiant etudiant, Enseignant enseignant, Entreprise entreprise) {
        super();
        this.titre = titre;
        this.description = description;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.etudiant = etudiant;
        this.enseignant = enseignant;
        this.entreprise = entreprise;
        this.statut = enseignant != null ? StatutStage.EN_COURS : StatutStage.EN_ATTENTE;
        this.avancement = 0;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(LocalDate dateDebut) {
        this.dateDebut = dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public void setDateFin(LocalDate dateFin) {
        this.dateFin = dateFin;
    }

    public StatutStage getStatut() {
        return statut;
    }

    public void setStatut(StatutStage statut) {
        this.statut = statut;
    }

    public int getAvancement() {
        return avancement;
    }

    public void setAvancement(int avancement) {
        this.avancement = avancement;
    }

    public String getDernierRapportAvancement() {
        return dernierRapportAvancement;
    }

    public void setDernierRapportAvancement(String dernierRapportAvancement) {
        this.dernierRapportAvancement = dernierRapportAvancement;
    }

    public Etudiant getEtudiant() {
        return etudiant;
    }

    public void setEtudiant(Etudiant etudiant) {
        this.etudiant = etudiant;
    }

    public Enseignant getEnseignant() {
        return enseignant;
    }

    public void setEnseignant(Enseignant enseignant) {
        this.enseignant = enseignant;
    }

    public Entreprise getEntreprise() {
        return entreprise;
    }

    public void setEntreprise(Entreprise entreprise) {
        this.entreprise = entreprise;
    }

    public List<EtapeStage> getEtapes() {
        return etapes;
    }

    public void setEtapes(List<EtapeStage> etapes) {
        this.etapes = etapes;
    }

    public List<ReunionSuivi> getReunions() {
        return reunions;
    }

    public void setReunions(List<ReunionSuivi> reunions) {
        this.reunions = reunions;
    }

    public List<Observation> getObservations() {
        return observations;
    }

    public void setObservations(List<Observation> observations) {
        this.observations = observations;
    }

    public List<Livrable> getLivrables() {
        return livrables;
    }

    public void setLivrables(List<Livrable> livrables) {
        this.livrables = livrables;
    }

    @Override
    public String toString() {
        return "Stage [id=" + id + ", titre=" + titre + ", statut=" + statut + ", avancement=" + avancement + "%]";
    }

    @jakarta.persistence.Version
    @Column(nullable=false, columnDefinition="bigint default 0")
    private long version;

    @Column(nullable=false, columnDefinition="integer default 0")
    private int progressionValidee;

    @JsonIgnore
    @jakarta.persistence.ElementCollection
    @jakarta.persistence.CollectionTable(name="bilan_stage", joinColumns=@JoinColumn(name="stage_id"))
    @jakarta.persistence.OrderColumn(name="position_bilan")
    private List<Bilan> bilans = new ArrayList<>();

    public long getVersion() { return version; }
    public void setVersion(long version) { this.version = version; }
    public int getProgressionValidee() { return progressionValidee; }
    public void setProgressionValidee(int value) { progressionValidee = value; }
    public List<Bilan> getBilans() { return bilans; }
    public void declarer(int valeur, String texte) {
        avancement = valeur;
        dernierRapportAvancement = texte == null ? "" : texte.trim();
        bilans.add(new Bilan(valeur, dernierRapportAvancement));
    }
}
