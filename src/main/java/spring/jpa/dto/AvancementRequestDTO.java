package spring.jpa.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public class AvancementRequestDTO {

    @Min(value = 0, message = "L'avancement minimum est 0%")
    @Max(value = 100, message = "L'avancement maximum est 100%")
    @jakarta.validation.constraints.NotNull
    private Integer pourcentage;

    @Size(max = 500)
    private String commentaire;

    public AvancementRequestDTO() {
    }

    public Integer getPourcentage() { return pourcentage; }
    public void setPourcentage(Integer pourcentage) { this.pourcentage = pourcentage; }
    public String getCommentaire() { return commentaire; }
    public void setCommentaire(String commentaire) { this.commentaire = commentaire; }
}
