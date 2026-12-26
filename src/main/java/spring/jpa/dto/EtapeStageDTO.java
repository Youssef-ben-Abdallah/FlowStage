package spring.jpa.dto;

import java.time.LocalDate;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class EtapeStageDTO {

    private Long id;

    @NotBlank(message = "Le titre de l'étape est obligatoire")
    @Size(min = 2, max = 120)
    private String titre;

    @Size(max = 500)
    private String description;

    @Min(1)
    private int ordre = 1;

    private LocalDate dateEcheance;
    private boolean validee;
    private LocalDate dateValidation;
    private Long stageId;

    public EtapeStageDTO() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public int getOrdre() { return ordre; }
    public void setOrdre(int ordre) { this.ordre = ordre; }
    public LocalDate getDateEcheance() { return dateEcheance; }
    public void setDateEcheance(LocalDate dateEcheance) { this.dateEcheance = dateEcheance; }
    public boolean isValidee() { return validee; }
    public void setValidee(boolean validee) { this.validee = validee; }
    public LocalDate getDateValidation() { return dateValidation; }
    public void setDateValidation(LocalDate dateValidation) { this.dateValidation = dateValidation; }
    public Long getStageId() { return stageId; }
    public void setStageId(Long stageId) { this.stageId = stageId; }
}
