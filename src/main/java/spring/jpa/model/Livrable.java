package spring.jpa.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
 * Livrable (ou lien vers un livrable) déposé par l'étudiant stagiaire.
 */
@Entity
@Table(name = "livrable")
public class Livrable implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(min = 2, max = 150)
    @Column(length = 150, nullable = false)
    private String titre;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(length = 30, nullable = false)
    private TypeLivrable type = TypeLivrable.AUTRE;

    @Size(max = 500)
    @Column(length = 500)
    private String description;

    @NotBlank
    @Size(max = 500)
    @Column(length = 500, nullable = false)
    private String urlOuLien;

    @Column(nullable = false)
    private LocalDateTime dateDepot;

    @NotNull
    @ManyToOne(optional = false)
    @JoinColumn(name = "stage_id", nullable = false)
    private Stage stage;

    public Livrable() {
        super();
    }

    public Livrable(String titre, TypeLivrable type, String description, String urlOuLien, Stage stage) {
        super();
        this.titre = titre;
        this.type = type != null ? type : TypeLivrable.AUTRE;
        this.description = description;
        this.urlOuLien = urlOuLien;
        this.stage = stage;
        this.dateDepot = LocalDateTime.now();
    }

    @PrePersist
    protected void onCreate() {
        if (this.dateDepot == null) {
            this.dateDepot = LocalDateTime.now();
        }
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

    public TypeLivrable getType() {
        return type;
    }

    public void setType(TypeLivrable type) {
        this.type = type;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isLienValide() {
        if (urlOuLien == null || urlOuLien.length() > 500) return false;
        try {
            java.net.URI uri = java.net.URI.create(urlOuLien);
            return uri.getHost() != null && uri.getUserInfo() == null
                    && ("https".equalsIgnoreCase(uri.getScheme()) || "http".equalsIgnoreCase(uri.getScheme()));
        } catch (IllegalArgumentException invalid) {
            return false;
        }
    }

    public String getUrlOuLien() {
        return urlOuLien;
    }

    public void setUrlOuLien(String urlOuLien) {
        this.urlOuLien = urlOuLien;
    }

    public LocalDateTime getDateDepot() {
        return dateDepot;
    }

    public void setDateDepot(LocalDateTime dateDepot) {
        this.dateDepot = dateDepot;
    }

    public Stage getStage() {
        return stage;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    @Override
    public String toString() {
        return "Livrable [id=" + id + ", titre=" + titre + ", type=" + type + "]";
    }
}
