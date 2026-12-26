package spring.jpa.dto;

import java.time.LocalDateTime;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import spring.jpa.model.StatutReunion;

public class ReunionSuiviDTO {

    private Long id;

    @NotNull(message = "La date de la réunion est obligatoire")
    @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime dateReunion;

    @Size(max = 200)
    private String lieuOuLien;

    @NotBlank(message = "L'ordre du jour est obligatoire")
    @Size(min = 3, max = 300)
    private String ordreDuJour;

    @Size(max = 1000)
    private String compteRendu;

    private StatutReunion statut = StatutReunion.PLANIFIEE;
    private Long stageId;
    private String stageTitre;

    public ReunionSuiviDTO() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public LocalDateTime getDateReunion() { return dateReunion; }
    public void setDateReunion(LocalDateTime dateReunion) { this.dateReunion = dateReunion; }
    public String getLieuOuLien() { return lieuOuLien; }
    public void setLieuOuLien(String lieuOuLien) { this.lieuOuLien = lieuOuLien; }
    public String getOrdreDuJour() { return ordreDuJour; }
    public void setOrdreDuJour(String ordreDuJour) { this.ordreDuJour = ordreDuJour; }
    public String getCompteRendu() { return compteRendu; }
    public void setCompteRendu(String compteRendu) { this.compteRendu = compteRendu; }
    public StatutReunion getStatut() { return statut; }
    public void setStatut(StatutReunion statut) { this.statut = statut; }
    public Long getStageId() { return stageId; }
    public void setStageId(Long stageId) { this.stageId = stageId; }
    public String getStageTitre() { return stageTitre; }
    public void setStageTitre(String stageTitre) { this.stageTitre = stageTitre; }
}
