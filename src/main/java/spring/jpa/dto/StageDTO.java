package spring.jpa.dto;

import java.time.LocalDate;
import spring.jpa.model.StatutStage;

public class StageDTO {

    private Long id;
    private String titre;
    private String description;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private StatutStage statut;
    private int avancement;
    private String dernierRapportAvancement;

    private Long etudiantId;
    private String etudiantNomComplet;
    private String etudiantMatricule;

    private Long enseignantId;
    private String enseignantNomComplet;

    private Long entrepriseId;
    private String entrepriseNom;
    private String entrepriseVille;
    private String tuteurEntreprise;

    public StageDTO() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDate getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDate dateDebut) { this.dateDebut = dateDebut; }
    public LocalDate getDateFin() { return dateFin; }
    public void setDateFin(LocalDate dateFin) { this.dateFin = dateFin; }
    public StatutStage getStatut() { return statut; }
    public void setStatut(StatutStage statut) { this.statut = statut; }
    public int getAvancement() { return avancement; }
    public void setAvancement(int avancement) { this.avancement = avancement; }
    public String getDernierRapportAvancement() { return dernierRapportAvancement; }
    public void setDernierRapportAvancement(String dernierRapportAvancement) { this.dernierRapportAvancement = dernierRapportAvancement; }
    public Long getEtudiantId() { return etudiantId; }
    public void setEtudiantId(Long etudiantId) { this.etudiantId = etudiantId; }
    public String getEtudiantNomComplet() { return etudiantNomComplet; }
    public void setEtudiantNomComplet(String etudiantNomComplet) { this.etudiantNomComplet = etudiantNomComplet; }
    public String getEtudiantMatricule() { return etudiantMatricule; }
    public void setEtudiantMatricule(String etudiantMatricule) { this.etudiantMatricule = etudiantMatricule; }
    public Long getEnseignantId() { return enseignantId; }
    public void setEnseignantId(Long enseignantId) { this.enseignantId = enseignantId; }
    public String getEnseignantNomComplet() { return enseignantNomComplet; }
    public void setEnseignantNomComplet(String enseignantNomComplet) { this.enseignantNomComplet = enseignantNomComplet; }
    public Long getEntrepriseId() { return entrepriseId; }
    public void setEntrepriseId(Long entrepriseId) { this.entrepriseId = entrepriseId; }
    public String getEntrepriseNom() { return entrepriseNom; }
    public void setEntrepriseNom(String entrepriseNom) { this.entrepriseNom = entrepriseNom; }
    public String getEntrepriseVille() { return entrepriseVille; }
    public void setEntrepriseVille(String entrepriseVille) { this.entrepriseVille = entrepriseVille; }
    public String getTuteurEntreprise() { return tuteurEntreprise; }
    public void setTuteurEntreprise(String tuteurEntreprise) { this.tuteurEntreprise = tuteurEntreprise; }

    private Long version;
    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }
    private int progressionValidee;
    public int getProgressionValidee() { return progressionValidee; }
    public void setProgressionValidee(int v) { progressionValidee = v; }
}
