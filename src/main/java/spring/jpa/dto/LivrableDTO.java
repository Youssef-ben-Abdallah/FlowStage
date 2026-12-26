package spring.jpa.dto;

import java.time.LocalDateTime;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import spring.jpa.model.TypeLivrable;

public class LivrableDTO {

    private Long id;

    @NotBlank(message = "Le titre du livrable est obligatoire")
    @Size(min = 2, max = 150)
    private String titre;

    private TypeLivrable type = TypeLivrable.AUTRE;

    @Size(max = 500)
    private String description;

    @NotBlank(message = "Le lien ou chemin du livrable est obligatoire")
    @Size(max = 500)
    private String urlOuLien;

    private LocalDateTime dateDepot;
    private Long stageId;

    public LivrableDTO() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }
    public TypeLivrable getType() { return type; }
    public void setType(TypeLivrable type) { this.type = type; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getUrlOuLien() { return urlOuLien; }
    public void setUrlOuLien(String urlOuLien) { this.urlOuLien = urlOuLien; }
    public LocalDateTime getDateDepot() { return dateDepot; }
    public void setDateDepot(LocalDateTime dateDepot) { this.dateDepot = dateDepot; }
    public Long getStageId() { return stageId; }
    public void setStageId(Long stageId) { this.stageId = stageId; }
}
