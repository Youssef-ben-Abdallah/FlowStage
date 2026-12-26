package spring.jpa.dto;

import java.time.LocalDate;
import spring.jpa.model.StatutStage;

public record Pilotage(Long id, String titre, String etudiant, String entreprise,
                       String encadrant, StatutStage statut, LocalDate fin,
                       int avancement, LocalDate prochaineEtape, long etapes, long validees) {}
