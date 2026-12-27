package spring.jpa.controller.mvc;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import spring.jpa.exception.BusinessException;
import spring.jpa.model.Enseignant;
import spring.jpa.model.Entreprise;
import spring.jpa.model.Etudiant;
import spring.jpa.model.Stage;
import spring.jpa.model.StatutStage;
import spring.jpa.service.EnseignantService;
import spring.jpa.service.EntrepriseService;
import spring.jpa.service.EtudiantService;
import spring.jpa.service.StageService;
import spring.jpa.service.SuiviStageService;

@Controller
@RequestMapping("/admin")
public class AdminMvcController {

    @org.springframework.web.bind.annotation.InitBinder
    void restrictFields(org.springframework.web.bind.WebDataBinder binder) {
        binder.setDisallowedFields("user", "user.*", "*.user", "*.user.*", "bilans*", "progressionValidee", "avancement", "dernierRapportAvancement", "stages*", "observations*", "livrables*", "etapes*", "reunions*");
    }


    private final StageService stageService;
    private final EtudiantService etudiantService;
    private final EnseignantService enseignantService;
    private final EntrepriseService entrepriseService;
    private final SuiviStageService suiviStageService;

    public AdminMvcController(StageService stageService,
                              EtudiantService etudiantService,
                              EnseignantService enseignantService,
                              EntrepriseService entrepriseService,
                              SuiviStageService suiviStageService) {
        this.stageService = stageService;
        this.etudiantService = etudiantService;
        this.enseignantService = enseignantService;
        this.entrepriseService = entrepriseService;
        this.suiviStageService = suiviStageService;
    }

    // ===================== TABLEAU DE BORD & STATS =====================

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("stats", stageService.calculerStatistiques());
        model.addAttribute("activeNav", "dashboard");
        return "admin/dashboard";
    }

    // ===================== STAGES (PAGINATION + FILTRES + AFFECTATION) =====================

    @GetMapping("/stages")
    public String listerStages(Model model,
                               @RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "") String motCle,
                               @RequestParam(required = false) StatutStage statut,
                               @RequestParam(required = false) Long entrepriseId) {
        Page<Stage> pg = stageService.filtrer(motCle, statut, entrepriseId, null,
                PageRequest.of(Math.max(0, page), 6, Sort.by("id").descending()));
        ajouterPagination(model, pg, page);
        model.addAttribute("motCle", motCle);
        model.addAttribute("statut", statut);
        model.addAttribute("entrepriseId", entrepriseId);
        model.addAttribute("statuts", StatutStage.values());
        model.addAttribute("entreprises", entrepriseService.listerToutes());
        model.addAttribute("enseignants", enseignantService.listerTous());
        model.addAttribute("activeNav", "stages");
        return "admin/stages";
    }

    @GetMapping("/stages/form")
    public String formStage(Model model) {
        model.addAttribute("stage", new Stage());
        preparerListesStage(model);
        model.addAttribute("activeNav", "stages");
        return "admin/formStage";
    }

    @GetMapping("/stages/edit/{id}")
    public String editStage(@PathVariable Long id, Model model) {
        model.addAttribute("stage", stageService.trouverParId(id));
        preparerListesStage(model);
        model.addAttribute("activeNav", "stages");
        return "admin/formStage";
    }

    @PostMapping("/stages/save")
    public String saveStage(@Valid @ModelAttribute("stage") Stage stage,
                            BindingResult bindingResult,
                            @RequestParam(required = false) Long etudiantId,
                            @RequestParam Long entrepriseId,
                            @RequestParam(required = false) Long enseignantId,
                            Model model,
                            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            preparerListesStage(model);
            model.addAttribute("activeNav", "stages");
            return "admin/formStage";
        }
        try {
            if (stage.getId() == null) {
                if (etudiantId == null) {
                    throw new BusinessException("Veuillez sélectionner un étudiant stagiaire.");
                }
                stageService.creer(stage, etudiantId, entrepriseId, enseignantId);
                redirectAttributes.addFlashAttribute("successMsg", "Stage créé avec succès.");
            } else {
                stageService.modifier(stage.getId(), stage, entrepriseId, enseignantId);
                redirectAttributes.addFlashAttribute("successMsg", "Stage mis à jour avec succès.");
            }
            return "redirect:/admin/stages";
        } catch (BusinessException ex) {
            model.addAttribute("errorMsg", ex.getMessage());
            preparerListesStage(model);
            model.addAttribute("activeNav", "stages");
            return "admin/formStage";
        }
    }

    @PostMapping("/stages/{stageId}/affecter")
    public String affecterEnseignant(@PathVariable Long stageId,
                                     @RequestParam Long enseignantId,
                                     RedirectAttributes redirectAttributes) {
        stageService.affecterEnseignant(stageId, enseignantId);
        redirectAttributes.addFlashAttribute("successMsg", "Enseignant encadrant affecté.");
        return "redirect:/admin/stages";
    }

    @PostMapping("/stages/delete/{id}")
    public String deleteStage(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        stageService.supprimer(id);
        redirectAttributes.addFlashAttribute("successMsg", "Stage supprimé.");
        return "redirect:/admin/stages";
    }

    @GetMapping("/stages/{id}")
    public String detailStage(@PathVariable Long id, Model model) {
        model.addAttribute("stage", stageService.trouverParId(id));
        model.addAttribute("etapes", suiviStageService.listerEtapes(id));
        model.addAttribute("reunions", suiviStageService.listerReunionsParStage(id));
        model.addAttribute("observations", suiviStageService.listerObservations(id));
        model.addAttribute("livrables", suiviStageService.listerLivrables(id));
        model.addAttribute("activeNav", "stages");
        return "admin/stageDetail";
    }

    // ===================== ÉTUDIANTS =====================

    @GetMapping("/etudiants")
    public String listerEtudiants(Model model,
                                  @RequestParam(defaultValue = "0") int page,
                                  @RequestParam(defaultValue = "") String motCle) {
        Page<Etudiant> pg = etudiantService.rechercher(motCle, PageRequest.of(Math.max(0, page), 6, Sort.by("nom").ascending()));
        ajouterPagination(model, pg, page);
        model.addAttribute("motCle", motCle);
        model.addAttribute("activeNav", "etudiants");
        return "admin/etudiants";
    }

    @GetMapping("/etudiants/form")
    public String formEtudiant(Model model) {
        model.addAttribute("etudiant", new Etudiant());
        model.addAttribute("activeNav", "etudiants");
        return "admin/formEtudiant";
    }

    @GetMapping("/etudiants/edit/{id}")
    public String editEtudiant(@PathVariable Long id, Model model) {
        model.addAttribute("etudiant", etudiantService.trouverParId(id));
        model.addAttribute("activeNav", "etudiants");
        return "admin/formEtudiant";
    }

    @PostMapping("/etudiants/save")
    public String saveEtudiant(@Valid @ModelAttribute("etudiant") Etudiant etudiant,
                               BindingResult bindingResult,
                               @RequestParam(required = false) String username,
                               @RequestParam(required = false) String rawPassword,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("activeNav", "etudiants");
            return "admin/formEtudiant";
        }
        try {
            if (etudiant.getId() == null) {
                if (username != null && !username.isBlank()) {
                    if (rawPassword == null || rawPassword.isBlank()) {
                        throw new BusinessException("Le mot de passe est obligatoire pour créer un compte.");
                    }
                    etudiantService.creerAvecCompte(etudiant, username.trim(), rawPassword);
                } else {
                    etudiantService.creer(etudiant);
                }
                redirectAttributes.addFlashAttribute("successMsg", "Étudiant ajouté avec succès.");
            } else {
                etudiantService.modifier(etudiant.getId(), etudiant);
                redirectAttributes.addFlashAttribute("successMsg", "Étudiant modifié avec succès.");
            }
            return "redirect:/admin/etudiants";
        } catch (BusinessException ex) {
            model.addAttribute("errorMsg", ex.getMessage());
            model.addAttribute("activeNav", "etudiants");
            return "admin/formEtudiant";
        }
    }

    @PostMapping("/etudiants/delete/{id}")
    public String deleteEtudiant(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        etudiantService.supprimer(id);
        redirectAttributes.addFlashAttribute("successMsg", "Étudiant supprimé.");
        return "redirect:/admin/etudiants";
    }

    // ===================== ENSEIGNANTS =====================

    @GetMapping("/enseignants")
    public String listerEnseignants(Model model,
                                    @RequestParam(defaultValue = "0") int page,
                                    @RequestParam(defaultValue = "") String motCle) {
        Page<Enseignant> pg = enseignantService.rechercher(motCle, PageRequest.of(Math.max(0, page), 6, Sort.by("nom").ascending()));
        ajouterPagination(model, pg, page);
        model.addAttribute("motCle", motCle);
        model.addAttribute("activeNav", "enseignants");
        return "admin/enseignants";
    }

    @GetMapping("/enseignants/form")
    public String formEnseignant(Model model) {
        model.addAttribute("enseignant", new Enseignant());
        model.addAttribute("activeNav", "enseignants");
        return "admin/formEnseignant";
    }

    @GetMapping("/enseignants/edit/{id}")
    public String editEnseignant(@PathVariable Long id, Model model) {
        model.addAttribute("enseignant", enseignantService.trouverParId(id));
        model.addAttribute("activeNav", "enseignants");
        return "admin/formEnseignant";
    }

    @PostMapping("/enseignants/save")
    public String saveEnseignant(@Valid @ModelAttribute("enseignant") Enseignant enseignant,
                                 BindingResult bindingResult,
                                 @RequestParam(required = false) String username,
                                 @RequestParam(required = false) String rawPassword,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("activeNav", "enseignants");
            return "admin/formEnseignant";
        }
        try {
            if (enseignant.getId() == null) {
                if (username != null && !username.isBlank()) {
                    if (rawPassword == null || rawPassword.isBlank()) {
                        throw new BusinessException("Le mot de passe est obligatoire pour créer un compte.");
                    }
                    enseignantService.creerAvecCompte(enseignant, username.trim(), rawPassword);
                } else {
                    enseignantService.creer(enseignant);
                }
                redirectAttributes.addFlashAttribute("successMsg", "Enseignant ajouté avec succès.");
            } else {
                enseignantService.modifier(enseignant.getId(), enseignant);
                redirectAttributes.addFlashAttribute("successMsg", "Enseignant modifié avec succès.");
            }
            return "redirect:/admin/enseignants";
        } catch (BusinessException ex) {
            model.addAttribute("errorMsg", ex.getMessage());
            model.addAttribute("activeNav", "enseignants");
            return "admin/formEnseignant";
        }
    }

    @PostMapping("/enseignants/delete/{id}")
    public String deleteEnseignant(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        enseignantService.supprimer(id);
        redirectAttributes.addFlashAttribute("successMsg", "Enseignant supprimé.");
        return "redirect:/admin/enseignants";
    }

    // ===================== ENTREPRISES =====================

    @GetMapping("/entreprises")
    public String listerEntreprises(Model model,
                                    @RequestParam(defaultValue = "0") int page,
                                    @RequestParam(defaultValue = "") String motCle) {
        Page<Entreprise> pg = entrepriseService.rechercher(motCle, PageRequest.of(Math.max(0, page), 6, Sort.by("nom").ascending()));
        ajouterPagination(model, pg, page);
        model.addAttribute("motCle", motCle);
        model.addAttribute("activeNav", "entreprises");
        return "admin/entreprises";
    }

    @GetMapping("/entreprises/form")
    public String formEntreprise(Model model) {
        model.addAttribute("entreprise", new Entreprise());
        model.addAttribute("activeNav", "entreprises");
        return "admin/formEntreprise";
    }

    @GetMapping("/entreprises/edit/{id}")
    public String editEntreprise(@PathVariable Long id, Model model) {
        model.addAttribute("entreprise", entrepriseService.trouverParId(id));
        model.addAttribute("activeNav", "entreprises");
        return "admin/formEntreprise";
    }

    @PostMapping("/entreprises/save")
    public String saveEntreprise(@Valid @ModelAttribute("entreprise") Entreprise entreprise,
                                 BindingResult bindingResult,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("activeNav", "entreprises");
            return "admin/formEntreprise";
        }
        try {
            if (entreprise.getId() == null) {
                entrepriseService.creer(entreprise);
                redirectAttributes.addFlashAttribute("successMsg", "Entreprise ajoutée avec succès.");
            } else {
                entrepriseService.modifier(entreprise.getId(), entreprise);
                redirectAttributes.addFlashAttribute("successMsg", "Entreprise modifiée avec succès.");
            }
            return "redirect:/admin/entreprises";
        } catch (BusinessException ex) {
            model.addAttribute("errorMsg", ex.getMessage());
            model.addAttribute("activeNav", "entreprises");
            return "admin/formEntreprise";
        }
    }

    @PostMapping("/entreprises/delete/{id}")
    public String deleteEntreprise(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        entrepriseService.supprimer(id);
        redirectAttributes.addFlashAttribute("successMsg", "Entreprise supprimée.");
        return "redirect:/admin/entreprises";
    }

    // ===================== UTILITAIRES =====================

    private void preparerListesStage(Model model) {
        model.addAttribute("etudiants", etudiantService.listerTous());
        model.addAttribute("enseignants", enseignantService.listerTous());
        model.addAttribute("entreprises", entrepriseService.listerToutes());
        model.addAttribute("statuts", StatutStage.values());
    }

    private void ajouterPagination(Model model, Page<?> pg, int pageCourante) {
        int[] pages = new int[pg.getTotalPages()];
        for (int i = 0; i < pg.getTotalPages(); i++) {
            pages[i] = i;
        }
        model.addAttribute("pageData", pg);
        model.addAttribute("pages", pages);
        model.addAttribute("pageCourante", pageCourante);
    }
}
