package spring.jpa.dto;

import java.time.LocalDateTime;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ObservationDTO {

    private Long id;

    @NotBlank(message = "Le contenu de l'observation est obligatoire")
    @Size(min = 3, max = 1000)
    private String contenu;

    @Size(max = 1000)
    private String recommandations;

    private LocalDateTime dateCreation;
    private Long stageId;
    private Long auteurId;
    private String auteurNomComplet;

    public ObservationDTO() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getContenu() { return contenu; }
    public void setContenu(String contenu) { this.contenu = contenu; }
    public String getRecommandations() { return recommandations; }
    public void setRecommandations(String recommandations) { this.recommandations = recommandations; }
    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }
    public Long getStageId() { return stageId; }
    public void setStageId(Long stageId) { this.stageId = stageId; }
    public Long getAuteurId() { return auteurId; }
    public void setAuteurId(Long auteurId) { this.auteurId = auteurId; }
    public String getAuteurNomComplet() { return auteurNomComplet; }
    public void setAuteurNomComplet(String auteurNomComplet) { this.auteurNomComplet = auteurNomComplet; }
}
