package spring.jpa.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Embeddable
public class Bilan {
    private LocalDateTime dateBilan;
    private int pourcentage;
    @Column(length=500)
    private String commentaire;

    protected Bilan() {}
    public Bilan(int pourcentage, String commentaire) {
        this.dateBilan = LocalDateTime.now();
        this.pourcentage = pourcentage;
        this.commentaire = commentaire;
    }
    public LocalDateTime getDateBilan() { return dateBilan; }
    public int getPourcentage() { return pourcentage; }
    public String getCommentaire() { return commentaire; }
}
