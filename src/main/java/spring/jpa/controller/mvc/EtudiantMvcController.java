package spring.jpa.controller.mvc;

import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import spring.jpa.model.Etudiant;
import spring.jpa.model.Livrable;
import spring.jpa.model.TypeLivrable;
import spring.jpa.service.EtudiantService;
import spring.jpa.service.StageService;
import spring.jpa.service.SuiviStageService;

@Controller
@RequestMapping("/etudiant")
public class EtudiantMvcController {

    private final EtudiantService etudiantService;
    private final StageService stageService;
    private final SuiviStageService suiviStageService;

    public EtudiantMvcController(EtudiantService etudiantService,
                                 StageService stageService,
                                 SuiviStageService suiviStageService) {
        this.etudiantService = etudiantService;
        this.stageService = stageService;
        this.suiviStageService = suiviStageService;
    }

    @GetMapping("/stages")
    public String mesStages(Authentication auth, Model model) {
        Etudiant etu = etudiantService.trouverParUsername(auth.getName());
        model.addAttribute("stages", stageService.listerParEtudiant(etu.getId()));
        model.addAttribute("activeNav", "etu-stages");
        return "etudiant/stages";
    }

    @PreAuthorize("(hasRole('ADMIN') or @stageAccess.stage(#id, authentication))")
    @GetMapping("/stages/{id}")
    public String detailStage(@PathVariable Long id, Model model) {
        model.addAttribute("stage", stageService.trouverParId(id));
        model.addAttribute("etapes", suiviStageService.listerEtapes(id));
        model.addAttribute("reunions", suiviStageService.listerReunionsParStage(id));
        model.addAttribute("observations", suiviStageService.listerObservations(id));
        model.addAttribute("livrables", suiviStageService.listerLivrables(id));
        model.addAttribute("typesLivrable", TypeLivrable.values());
        model.addAttribute("activeNav", "etu-stages");
        return "etudiant/stageDetail";
    }

    @PreAuthorize("(hasRole('ADMIN') or @stageAccess.stage(#stageId, authentication))")
    @PostMapping("/stages/{stageId}/avancement")
    public String declarerAvancement(@PathVariable Long stageId,
                                     @RequestParam int pourcentage,
                                     @RequestParam(required = false) String commentaire,
                                     RedirectAttributes redirectAttributes) {
        stageService.declarerAvancement(stageId, pourcentage, commentaire);
        redirectAttributes.addFlashAttribute("successMsg", "Avancement enregistré.");
        return "redirect:/etudiant/stages/" + stageId;
    }

    @PreAuthorize("(hasRole('ADMIN') or @stageAccess.stage(#stageId, authentication))")
    @PostMapping("/stages/{stageId}/livrables")
    public String deposerLivrable(@PathVariable Long stageId,
                                  @RequestParam String titre,
                                  @RequestParam TypeLivrable type,
                                  @RequestParam String urlOuLien,
                                  @RequestParam(required = false) String description,
                                  RedirectAttributes redirectAttributes) {
        suiviStageService.deposerLivrable(stageId, new Livrable(titre, type, description, urlOuLien, null));
        redirectAttributes.addFlashAttribute("successMsg", "Livrable déposé avec succès.");
        return "redirect:/etudiant/stages/" + stageId;
    }

    @PreAuthorize("(hasRole('ADMIN') or @stageAccess.livrable(#livrableId, #stageId, authentication))")
    @PostMapping("/stages/{stageId}/livrables/{livrableId}/delete")
    public String supprimerLivrable(@PathVariable Long stageId,
                                    @PathVariable Long livrableId,
                                    RedirectAttributes redirectAttributes) {
        suiviStageService.supprimerLivrable(livrableId);
        redirectAttributes.addFlashAttribute("successMsg", "Livrable supprimé.");
        return "redirect:/etudiant/stages/" + stageId;
    }
}
