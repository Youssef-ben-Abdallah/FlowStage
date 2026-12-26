package spring.jpa.model;

import java.io.Serializable;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Étape de progression d'un stage (validée par l'enseignant encadrant).
 */
@Entity
@Table(name = "etape_stage")
public class EtapeStage implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(min = 2, max = 120)
    @Column(length = 120, nullable = false)
    private String titre;

    @Size(max = 500)
    @Column(length = 500)
    private String description;

    @Min(1)
    @Column(nullable = false)
    private int ordre = 1;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateEcheance;

    @Column(nullable = false)
    private boolean validee = false;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateValidation;

    @NotNull
    @ManyToOne(optional = false)
    @JoinColumn(name = "stage_id", nullable = false)
    private Stage stage;

    public EtapeStage() {
        super();
    }

    public EtapeStage(String titre, String description, int ordre, LocalDate dateEcheance, Stage stage) {
        super();
        this.titre = titre;
        this.description = description;
        this.ordre = ordre;
        this.dateEcheance = dateEcheance;
        this.stage = stage;
        this.validee = false;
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

    public int getOrdre() {
        return ordre;
    }

    public void setOrdre(int ordre) {
        this.ordre = ordre;
    }

    public LocalDate getDateEcheance() {
        return dateEcheance;
    }

    public void setDateEcheance(LocalDate dateEcheance) {
        this.dateEcheance = dateEcheance;
    }

    public boolean isValidee() {
        return validee;
    }

    public void setValidee(boolean validee) {
        this.validee = validee;
    }

    public LocalDate getDateValidation() {
        return dateValidation;
    }

    public void setDateValidation(LocalDate dateValidation) {
        this.dateValidation = dateValidation;
    }

    public Stage getStage() {
        return stage;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    @Override
    public String toString() {
        return "EtapeStage [id=" + id + ", titre=" + titre + ", ordre=" + ordre + ", validee=" + validee + "]";
    }
}
