package spring.jpa.controller.mvc;

import org.springframework.security.access.prepost.PreAuthorize;

import java.time.LocalDate;
import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;
import spring.jpa.dto.DtoMapper;
import spring.jpa.dto.ReunionSuiviDTO;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import spring.jpa.model.Enseignant;
import spring.jpa.model.EtapeStage;
import spring.jpa.model.Observation;
import spring.jpa.model.StatutReunion;
import spring.jpa.service.EnseignantService;
import spring.jpa.service.EtudiantService;
import spring.jpa.service.StageService;
import spring.jpa.service.SuiviStageService;

@Controller
@RequestMapping("/enseignant")
public class EnseignantMvcController {

    private final EnseignantService enseignantService;
    private final EtudiantService etudiantService;
    private final StageService stageService;
    private final SuiviStageService suiviStageService;

    public EnseignantMvcController(EnseignantService enseignantService,
                                   EtudiantService etudiantService,
                                   StageService stageService,
                                   SuiviStageService suiviStageService) {
        this.enseignantService = enseignantService;
        this.etudiantService = etudiantService;
        this.stageService = stageService;
        this.suiviStageService = suiviStageService;
    }

    @GetMapping("/stages")
    public String mesStages(Authentication auth, Model model) {
        Enseignant ens = enseignantService.trouverParUsername(auth.getName());
        model.addAttribute("stages", stageService.listerParEnseignant(ens.getId()));
        model.addAttribute("activeNav", "ens-stages");
        return "enseignant/stages";
    }

    @GetMapping("/etudiants")
    public String mesEtudiants(Authentication auth, Model model) {
        Enseignant ens = enseignantService.trouverParUsername(auth.getName());
        model.addAttribute("etudiants", etudiantService.listerParEnseignant(ens.getId()));
        model.addAttribute("activeNav", "ens-etudiants");
        return "enseignant/etudiants";
    }

    @GetMapping("/reunions")
    public String mesReunions(Authentication auth, Model model) {
        Enseignant ens = enseignantService.trouverParUsername(auth.getName());
        model.addAttribute("reunions", suiviStageService.listerReunionsParEnseignant(ens.getId()));
        model.addAttribute("activeNav", "ens-reunions");
        return "enseignant/reunions";
    }

    @PreAuthorize("(hasRole('ADMIN') or @stageAccess.stage(#id, authentication))")
    @GetMapping("/stages/{id}")
    public String detailStage(@PathVariable Long id, Model model) {
        model.addAttribute("stage", stageService.trouverParId(id));
        model.addAttribute("etapes", suiviStageService.listerEtapes(id));
        model.addAttribute("reunions", suiviStageService.listerReunionsParStage(id));
        model.addAttribute("observations", suiviStageService.listerObservations(id));
        model.addAttribute("livrables", suiviStageService.listerLivrables(id));
        model.addAttribute("statutsReunion", StatutReunion.values());
        model.addAttribute("activeNav", "ens-stages");
        return "enseignant/stageDetail";
    }

    @PreAuthorize("(hasRole('ADMIN') or @stageAccess.stage(#stageId, authentication))")
    @PostMapping("/stages/{stageId}/etapes")
    public String ajouterEtape(@PathVariable Long stageId,
                               @RequestParam String titre,
                               @RequestParam(defaultValue = "1") int ordre,
                               @RequestParam(required = false) String description,
                               @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate dateEcheance,
                               RedirectAttributes redirectAttributes) {
        EtapeStage etape = new EtapeStage(titre, description, ordre, dateEcheance, null);
        suiviStageService.ajouterEtape(stageId, etape);
        redirectAttributes.addFlashAttribute("successMsg", "Étape ajoutée.");
        return "redirect:/enseignant/stages/" + stageId;
    }

    @PreAuthorize("(hasRole('ADMIN') or @stageAccess.etape(#etapeId, #stageId, authentication))")
    @PostMapping("/stages/{stageId}/etapes/{etapeId}/valider")
    public String validerEtape(@PathVariable Long stageId,
                               @PathVariable Long etapeId,
                               @RequestParam(defaultValue = "true") boolean validee,
                               RedirectAttributes redirectAttributes) {
        suiviStageService.validerEtape(etapeId, validee);
        redirectAttributes.addFlashAttribute("successMsg", "Statut de l'étape mis à jour (avancement recalculé).");
        return "redirect:/enseignant/stages/" + stageId;
    }

    @PreAuthorize("(hasRole('ADMIN') or @stageAccess.etape(#etapeId, #stageId, authentication))")
    @PostMapping("/stages/{stageId}/etapes/{etapeId}/delete")
    public String supprimerEtape(@PathVariable Long stageId,
                                 @PathVariable Long etapeId,
                                 RedirectAttributes redirectAttributes) {
        suiviStageService.supprimerEtape(etapeId);
        redirectAttributes.addFlashAttribute("successMsg", "Étape supprimée.");
        return "redirect:/enseignant/stages/" + stageId;
    }

    @PreAuthorize("(hasRole('ADMIN') or @stageAccess.stage(#stageId, authentication))")
    @PostMapping("/stages/{stageId}/reunions")
    public String planifierReunion(@PathVariable Long stageId, @Valid ReunionSuiviDTO reunion,
                                   BindingResult errors, RedirectAttributes flash) {
        return enregistrerReunion(stageId, null, reunion, errors, flash);
    }

    @PreAuthorize("@stageAccess.reunion(#reunionId, #stageId, authentication)")
    @PostMapping("/stages/{stageId}/reunions/{reunionId}/edit")
    public String modifierReunion(@PathVariable Long stageId, @PathVariable Long reunionId,
                                 @Valid ReunionSuiviDTO reunion, BindingResult errors, RedirectAttributes flash) {
        return enregistrerReunion(stageId, reunionId, reunion, errors, flash);
    }

    private String enregistrerReunion(Long stageId, Long reunionId, ReunionSuiviDTO reunion,
                                      BindingResult errors, RedirectAttributes flash) {
        if (errors.hasErrors()) {
            flash.addFlashAttribute("errorMsg", "Vérifiez la date, le statut et l’ordre du jour (3 à 300 caractères).");
        } else {
            var details = DtoMapper.toEntity(reunion);
            if (reunionId == null) {
                suiviStageService.planifierReunion(stageId, details);
            } else {
                suiviStageService.modifierReunion(reunionId, details);
            }
            flash.addFlashAttribute("successMsg", "Réunion de suivi enregistrée.");
        }
        return "redirect:/enseignant/stages/" + stageId;
    }

    @PreAuthorize("(hasRole('ADMIN') or @stageAccess.reunion(#reunionId, #stageId, authentication))")
    @PostMapping("/stages/{stageId}/reunions/{reunionId}/delete")
    public String supprimerReunion(@PathVariable Long stageId,
                                   @PathVariable Long reunionId,
                                   RedirectAttributes redirectAttributes) {
        suiviStageService.supprimerReunion(reunionId);
        redirectAttributes.addFlashAttribute("successMsg", "Réunion supprimée.");
        return "redirect:/enseignant/stages/" + stageId;
    }

    @PreAuthorize("(hasRole('ADMIN') or @stageAccess.stage(#stageId, authentication))")
    @PostMapping("/stages/{stageId}/observations")
    public String ajouterObservation(@PathVariable Long stageId,
                                     @RequestParam String contenu,
                                     @RequestParam(required = false) String recommandations,
                                     Authentication auth,
                                     RedirectAttributes redirectAttributes) {
        Enseignant ens = enseignantService.trouverParUsername(auth.getName());
        suiviStageService.ajouterObservation(stageId, ens.getId(), new Observation(contenu, recommandations, null, null));
        redirectAttributes.addFlashAttribute("successMsg", "Observation publiée.");
        return "redirect:/enseignant/stages/" + stageId;
    }

    @PreAuthorize("(hasRole('ADMIN') or @stageAccess.observation(#obsId, #stageId, authentication))")
    @PostMapping("/stages/{stageId}/observations/{obsId}/delete")
    public String supprimerObservation(@PathVariable Long stageId,
                                       @PathVariable Long obsId,
                                       RedirectAttributes redirectAttributes) {
        suiviStageService.supprimerObservation(obsId);
        redirectAttributes.addFlashAttribute("successMsg", "Observation supprimée.");
        return "redirect:/enseignant/stages/" + stageId;
    }
}
