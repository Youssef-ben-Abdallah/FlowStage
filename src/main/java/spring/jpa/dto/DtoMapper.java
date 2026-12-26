package spring.jpa.dto;

import spring.jpa.model.Enseignant;
import spring.jpa.model.Entreprise;
import spring.jpa.model.EtapeStage;
import spring.jpa.model.Etudiant;
import spring.jpa.model.Livrable;
import spring.jpa.model.Observation;
import spring.jpa.model.ReunionSuivi;
import spring.jpa.model.Stage;

/**
 * Classe utilitaire de conversion Entités JPA <-> DTO.
 */
public final class DtoMapper {

    private DtoMapper() {
    }

    public static EtudiantDTO toDTO(Etudiant e) {
        EtudiantDTO dto = new EtudiantDTO();
        dto.setId(e.getId());
        dto.setNom(e.getNom());
        dto.setPrenom(e.getPrenom());
        dto.setEmail(e.getEmail());
        dto.setTelephone(e.getTelephone());
        dto.setMatricule(e.getMatricule());
        dto.setFiliere(e.getFiliere());
        dto.setNiveau(e.getNiveau());
        dto.setUsername(e.getUser() != null ? e.getUser().getUsername() : null);
        return dto;
    }

    public static Etudiant toEntity(EtudiantDTO dto) {
        return new Etudiant(dto.getNom(), dto.getPrenom(), dto.getEmail(),
                dto.getTelephone(), dto.getMatricule(), dto.getFiliere(), dto.getNiveau());
    }

    public static EnseignantDTO toDTO(Enseignant e) {
        EnseignantDTO dto = new EnseignantDTO();
        dto.setId(e.getId());
        dto.setNom(e.getNom());
        dto.setPrenom(e.getPrenom());
        dto.setEmail(e.getEmail());
        dto.setTelephone(e.getTelephone());
        dto.setMatricule(e.getMatricule());
        dto.setGrade(e.getGrade());
        dto.setSpecialite(e.getSpecialite());
        dto.setUsername(e.getUser() != null ? e.getUser().getUsername() : null);
        return dto;
    }

    public static Enseignant toEntity(EnseignantDTO dto) {
        return new Enseignant(dto.getNom(), dto.getPrenom(), dto.getEmail(),
                dto.getTelephone(), dto.getMatricule(), dto.getGrade(), dto.getSpecialite());
    }

    public static EntrepriseDTO toDTO(Entreprise e) {
        EntrepriseDTO dto = new EntrepriseDTO();
        dto.setId(e.getId());
        dto.setNom(e.getNom());
        dto.setSecteur(e.getSecteur());
        dto.setAdresse(e.getAdresse());
        dto.setVille(e.getVille());
        dto.setEmail(e.getEmail());
        dto.setTelephone(e.getTelephone());
        dto.setTuteurEntreprise(e.getTuteurEntreprise());
        return dto;
    }

    public static Entreprise toEntity(EntrepriseDTO dto) {
        return new Entreprise(dto.getNom(), dto.getSecteur(), dto.getAdresse(),
                dto.getVille(), dto.getEmail(), dto.getTelephone(), dto.getTuteurEntreprise());
    }

    public static StageDTO toDTO(Stage s) {
        StageDTO dto = new StageDTO();
        dto.setId(s.getId());
        dto.setTitre(s.getTitre());
        dto.setDescription(s.getDescription());
        dto.setDateDebut(s.getDateDebut());
        dto.setDateFin(s.getDateFin());
        dto.setStatut(s.getStatut());
        dto.setAvancement(s.getAvancement());
        dto.setVersion(s.getVersion());
        dto.setProgressionValidee(s.getProgressionValidee());
        dto.setDernierRapportAvancement(s.getDernierRapportAvancement());
        if (s.getEtudiant() != null) {
            dto.setEtudiantId(s.getEtudiant().getId());
            dto.setEtudiantNomComplet(s.getEtudiant().getPrenom() + " " + s.getEtudiant().getNom());
            dto.setEtudiantMatricule(s.getEtudiant().getMatricule());
        }
        if (s.getEnseignant() != null) {
            dto.setEnseignantId(s.getEnseignant().getId());
            dto.setEnseignantNomComplet(s.getEnseignant().getPrenom() + " " + s.getEnseignant().getNom());
        }
        if (s.getEntreprise() != null) {
            dto.setEntrepriseId(s.getEntreprise().getId());
            dto.setEntrepriseNom(s.getEntreprise().getNom());
            dto.setEntrepriseVille(s.getEntreprise().getVille());
            dto.setTuteurEntreprise(s.getEntreprise().getTuteurEntreprise());
        }
        return dto;
    }

    public static Stage toEntity(StageRequestDTO dto) {
        Stage s = new Stage();
        s.setTitre(dto.getTitre());
        s.setDescription(dto.getDescription());
        s.setDateDebut(dto.getDateDebut());
        s.setDateFin(dto.getDateFin());
        s.setStatut(dto.getStatut());
        if (dto.getVersion() != null) s.setVersion(dto.getVersion());
        return s;
    }

    public static EtapeStageDTO toDTO(EtapeStage e) {
        EtapeStageDTO dto = new EtapeStageDTO();
        dto.setId(e.getId());
        dto.setTitre(e.getTitre());
        dto.setDescription(e.getDescription());
        dto.setOrdre(e.getOrdre());
        dto.setDateEcheance(e.getDateEcheance());
        dto.setValidee(e.isValidee());
        dto.setDateValidation(e.getDateValidation());
        dto.setStageId(e.getStage() != null ? e.getStage().getId() : null);
        return dto;
    }

    public static EtapeStage toEntity(EtapeStageDTO dto) {
        EtapeStage e = new EtapeStage();
        e.setTitre(dto.getTitre());
        e.setDescription(dto.getDescription());
        e.setOrdre(dto.getOrdre());
        e.setDateEcheance(dto.getDateEcheance());
        e.setValidee(false);
        return e;
    }

    public static ReunionSuiviDTO toDTO(ReunionSuivi r) {
        ReunionSuiviDTO dto = new ReunionSuiviDTO();
        dto.setId(r.getId());
        dto.setDateReunion(r.getDateReunion());
        dto.setLieuOuLien(r.getLieuOuLien());
        dto.setOrdreDuJour(r.getOrdreDuJour());
        dto.setCompteRendu(r.getCompteRendu());
        dto.setStatut(r.getStatut());
        if (r.getStage() != null) {
            dto.setStageId(r.getStage().getId());
            dto.setStageTitre(r.getStage().getTitre());
        }
        return dto;
    }

    public static ReunionSuivi toEntity(ReunionSuiviDTO dto) {
        ReunionSuivi r = new ReunionSuivi();
        r.setDateReunion(dto.getDateReunion());
        r.setLieuOuLien(dto.getLieuOuLien());
        r.setOrdreDuJour(dto.getOrdreDuJour());
        r.setCompteRendu(dto.getCompteRendu());
        r.setStatut(dto.getStatut());
        return r;
    }

    public static ObservationDTO toDTO(Observation o) {
        ObservationDTO dto = new ObservationDTO();
        dto.setId(o.getId());
        dto.setContenu(o.getContenu());
        dto.setRecommandations(o.getRecommandations());
        dto.setDateCreation(o.getDateCreation());
        dto.setStageId(o.getStage() != null ? o.getStage().getId() : null);
        if (o.getAuteur() != null) {
            dto.setAuteurId(o.getAuteur().getId());
            dto.setAuteurNomComplet(o.getAuteur().getPrenom() + " " + o.getAuteur().getNom());
        }
        return dto;
    }

    public static Observation toEntity(ObservationDTO dto) {
        Observation o = new Observation();
        o.setContenu(dto.getContenu());
        o.setRecommandations(dto.getRecommandations());
        return o;
    }

    public static LivrableDTO toDTO(Livrable l) {
        LivrableDTO dto = new LivrableDTO();
        dto.setId(l.getId());
        dto.setTitre(l.getTitre());
        dto.setType(l.getType());
        dto.setDescription(l.getDescription());
        dto.setUrlOuLien(l.getUrlOuLien());
        dto.setDateDepot(l.getDateDepot());
        dto.setStageId(l.getStage() != null ? l.getStage().getId() : null);
        return dto;
    }

    public static Livrable toEntity(LivrableDTO dto) {
        Livrable l = new Livrable();
        l.setTitre(dto.getTitre());
        l.setType(dto.getType());
        l.setDescription(dto.getDescription());
        l.setUrlOuLien(dto.getUrlOuLien());
        return l;
    }
}
