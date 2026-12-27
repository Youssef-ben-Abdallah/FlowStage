package spring.jpa.controller.mvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;
import org.junit.jupiter.api.Test;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = "app.seed.enabled=true")
@AutoConfigureMockMvc
@TestPropertySource(locations = "classpath:application-test.properties")
class MvcSsrSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void pageLoginEstPublique() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Se connecter")));
    }

    @Test
    void redirectionVersLoginSansSession() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void accueilRedirigeSelonRole() throws Exception {
        mockMvc.perform(get("/accueil").with(user("admin").roles("ADMIN")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dashboard"));

        mockMvc.perform(get("/accueil").with(user("ens1").roles("ENSEIGNANT")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/enseignant/stages"));

        mockMvc.perform(get("/accueil").with(user("etu1").roles("ETUDIANT")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/etudiant/stages"));
    }

    @Test
    void renduThymeleafParRoleEtControleAcces() throws Exception {
        mockMvc.perform(get("/admin/dashboard").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/dashboard"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Tableau de bord")));

        mockMvc.perform(get("/admin/stages").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/stages"));

        mockMvc.perform(get("/admin/dashboard").with(user("etu1").roles("ETUDIANT")))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/enseignant/stages").with(user("ens1").roles("ENSEIGNANT")))
                .andExpect(status().isOk())
                .andExpect(view().name("enseignant/stages"));

        mockMvc.perform(get("/etudiant/stages").with(user("etu1").roles("ETUDIANT")))
                .andExpect(status().isOk())
                .andExpect(view().name("etudiant/stages"));
    }

    @Test
    void suppressionExigePostEtCsrf() throws Exception {
        mockMvc.perform(get("/admin/stages/delete/9999").with(user("admin").roles("ADMIN")))
                .andExpect(status().isMethodNotAllowed());
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                .post("/admin/stages/delete/9999").with(user("admin").roles("ADMIN")))
                .andExpect(status().isForbidden());
    }

    @Autowired spring.jpa.repository.StageRepository stages;

    private spring.jpa.model.Stage own(String username) {
        return stages.findAll().stream().filter(s -> username.equals(s.getEtudiant().getUser().getUsername()))
                .findFirst().orElseThrow();
    }

    @Test
    @Transactional
    void matriceDesPages() throws Exception {
        var s = own("etu1");
        var pages = java.util.Map.of(
                "ADMIN", java.util.List.of("/admin/dashboard", "/admin/stages", "/admin/stages/form",
                    "/admin/stages/edit/" + s.getId(), "/admin/stages/" + s.getId(),
                    "/admin/etudiants", "/admin/etudiants/form", "/admin/etudiants/edit/" + s.getEtudiant().getId(),
                    "/admin/enseignants", "/admin/enseignants/form", "/admin/enseignants/edit/" + s.getEnseignant().getId(),
                    "/admin/entreprises", "/admin/entreprises/form", "/admin/entreprises/edit/" + s.getEntreprise().getId()),
                "ENSEIGNANT", java.util.List.of("/enseignant/stages", "/enseignant/etudiants",
                    "/enseignant/reunions", "/enseignant/stages/" + s.getId()),
                "ETUDIANT", java.util.List.of("/etudiant/stages", "/etudiant/stages/" + s.getId()));
        var users = java.util.Map.of("ADMIN","admin","ENSEIGNANT","ens1","ETUDIANT","etu1");
        for (var group : pages.entrySet()) {
            for (String page : group.getValue()) {
                mockMvc.perform(get(page)).andExpect(status().is3xxRedirection())
                        .andExpect(redirectedUrl("http://localhost/login"));
                for (var account : users.entrySet()) {
                    mockMvc.perform(get(page).with(user(account.getValue()).roles(account.getKey())))
                            .andExpect(account.getKey().equals(group.getKey()) ? status().isOk() : status().isForbidden());
                }
            }
        }
    }

    @Test
    @Transactional
    void droitsSurLesDossiers() throws Exception {
        var mine = own("etu1");
        var other = own("etu2");
        var student = user("etu1").roles("ETUDIANT");
        var teacher = user("ens1").roles("ENSEIGNANT");
        mockMvc.perform(get("/espace/pilotage")).andExpect(status().is3xxRedirection());
        mockMvc.perform(get("/espace/pilotage").with(student))
                .andExpect(jsonPath("$.length()").value(1)).andExpect(jsonPath("$[0].id").value(mine.getId()));
        mockMvc.perform(get("/etudiant/stages/" + other.getId()).with(student)).andExpect(status().isForbidden());
        mockMvc.perform(get("/enseignant/stages/" + other.getId()).with(teacher)).andExpect(status().isForbidden());
        mockMvc.perform(post("/etudiant/stages/" + other.getId() + "/avancement").param("pourcentage","90")
                .with(student).with(csrf())).andExpect(status().isForbidden());
        mockMvc.perform(post("/enseignant/stages/" + mine.getId() + "/etapes/"
                + other.getEtapes().get(0).getId() + "/valider").with(teacher).with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @Transactional
    void suiviDeBoutEnBout() throws Exception {
        var stage = own("etu1");
        var student = user("etu1").roles("ETUDIANT");
        var teacher = user("ens1").roles("ENSEIGNANT");
        String ens = "/enseignant/stages/" + stage.getId();
        String etu = "/etudiant/stages/" + stage.getId();
        mockMvc.perform(post(ens + "/etapes").with(teacher).with(csrf())
                .param("titre","Maquette complète").param("ordre","8")).andExpect(redirectedUrl(ens));
        mockMvc.perform(post(ens + "/reunions").with(teacher).with(csrf())
                .param("dateReunion","2027-04-18T09:30").param("ordreDuJour","Présentation finale"))
                .andExpect(redirectedUrl(ens));
        mockMvc.perform(post(ens + "/observations").with(teacher).with(csrf())
                .param("contenu","Bilan intermédiaire").param("recommandations","Ajouter les annexes"))
                .andExpect(redirectedUrl(ens));
        mockMvc.perform(post(etu + "/avancement").with(student).with(csrf()).param("pourcentage","64"))
                .andExpect(redirectedUrl(etu));
        mockMvc.perform(post(etu + "/livrables").with(student).with(csrf()).param("titre","Rapport de suivi")
                .param("type","CODE_SOURCE").param("urlOuLien","https://example.org/projet"))
                .andExpect(redirectedUrl(etu));
        String studentView = mockMvc.perform(get(etu).with(student)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
        for (String expected : java.util.List.of("Maquette complète","Présentation finale",
                "Bilan intermédiaire","Ajouter les annexes","64","Rapport de suivi")) {
            org.junit.jupiter.api.Assertions.assertTrue(studentView.contains(expected), expected);
        }
        mockMvc.perform(get(ens).with(teacher)).andExpect(content().string(
                org.hamcrest.Matchers.containsString("Rapport de suivi")));
    }

    @Test
    @Transactional
    void creationAffectationValidationSuppression() throws Exception {
        var source = own("etu1");
        var admin = user("admin").roles("ADMIN");
        var teacher = user("ens1").roles("ENSEIGNANT");
        mockMvc.perform(post("/admin/stages/save").with(admin).with(csrf())
                .param("titre","Stage de vérification").param("dateDebut","2028-02-01")
                .param("dateFin","2028-06-30").param("etudiantId",source.getEtudiant().getId().toString())
                .param("entrepriseId",source.getEntreprise().getId().toString()))
                .andExpect(redirectedUrl("/admin/stages"));
        var created = stages.findAll().stream().filter(s -> s.getTitre().equals("Stage de vérification"))
                .findFirst().orElseThrow();
        var id = created.getId();
        String path = "/enseignant/stages/" + id;
        mockMvc.perform(get(path).with(teacher)).andExpect(status().isForbidden());
        mockMvc.perform(post("/admin/stages/" + id + "/affecter").with(admin).with(csrf())
                .param("enseignantId", source.getEnseignant().getId().toString()))
                .andExpect(redirectedUrl("/admin/stages"));
        mockMvc.perform(get(path).with(teacher)).andExpect(status().isOk());
        mockMvc.perform(post(path + "/etapes").with(teacher).with(csrf())
                .param("titre","Validation finale")).andExpect(redirectedUrl(path));
        Long step = steps.findByStageIdOrderByOrdreAsc(id).get(0).getId();
        mockMvc.perform(post(path + "/etapes/" + step + "/valider").with(teacher).with(csrf()))
                .andExpect(redirectedUrl(path));
        org.junit.jupiter.api.Assertions.assertEquals(100, stages.findById(id).orElseThrow().getProgressionValidee());
        mockMvc.perform(post("/admin/stages/delete/" + id).with(admin).with(csrf()))
                .andExpect(redirectedUrl("/admin/stages"));
        stages.flush();
        org.junit.jupiter.api.Assertions.assertFalse(stages.existsById(id));
    }

    @Autowired spring.jpa.repository.EtapeStageRepository steps;

    @Test
    @Transactional
    void modificationReunionControleLeDossierEtLaSaisie() throws Exception {
        var stage = own("etu1");
        var meeting = stage.getReunions().get(0);
        String base = "/enseignant/stages/" + stage.getId();
        String path = base + "/reunions/" + meeting.getId() + "/edit";
        var teacher = user("ens1").roles("ENSEIGNANT");
        mockMvc.perform(post(path).with(teacher)).andExpect(status().isForbidden());
        mockMvc.perform(post(path).with(user("ens2").roles("ENSEIGNANT")).with(csrf()))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/enseignant/stages/" + own("etu2").getId() + "/reunions/" + meeting.getId() + "/edit")
                .with(teacher).with(csrf())).andExpect(status().isForbidden());
        mockMvc.perform(post(path).with(teacher).with(csrf()).param("ordreDuJour","x"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash().attributeExists("errorMsg"));
        mockMvc.perform(post(path).with(teacher).with(csrf()).param("ordreDuJour","Bilan final")
                .param("dateReunion","2027-05-02T11:30").param("statut","REALISEE").param("compteRendu","Tests validés"))
                .andExpect(redirectedUrl(base));
        org.junit.jupiter.api.Assertions.assertEquals("Tests validés", meeting.getCompteRendu());
        org.junit.jupiter.api.Assertions.assertEquals("REALISEE", meeting.getStatut().name());
        mockMvc.perform(get(base).with(teacher)).andExpect(content().string(
                org.hamcrest.Matchers.containsString("2027-05-02T11:30")));
    }

    @Test
    void demoDesactiveeParDefaut() throws Exception {
        mockMvc.perform(get("/login")).andExpect(content().string(
            org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("data-demo="))));
    }

    @Test @Transactional
    void sessionUniqueEtHistorique() throws Exception {
        var stage = own("etu1");
        var count = stage.getBilans().size();
        var session = (org.springframework.mock.web.MockHttpSession) mockMvc.perform(post("/login")
            .with(csrf()).param("username","etu1").param("password","etu123"))
            .andExpect(redirectedUrl("/accueil")).andReturn().getRequest().getSession(false);
        var url = "/espace/stages/" + stage.getId();
        mockMvc.perform(get(url).session(session)).andExpect(status().isOk());
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch(url+"/avancement")
            .session(session)).andExpect(status().isForbidden());
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch(url+"/avancement")
            .session(session).with(csrf()).contentType("application/json")
            .content("{\"pourcentage\":71,\"commentaire\":\"Tests terminés\"}"))
            .andExpect(status().isOk());
        org.junit.jupiter.api.Assertions.assertEquals(count+1,stage.getBilans().size());
        mockMvc.perform(get("/etudiant/stages/"+stage.getId()).session(session))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Tests terminés")));
        mockMvc.perform(get("/espace/stages/"+own("etu2").getId()).session(session))
            .andExpect(status().isForbidden());
    }

    @Autowired spring.jpa.repository.UserRepository users;

    @Test @Transactional
    void compteDesactivePerdSaSession() throws Exception {
        var session = (org.springframework.mock.web.MockHttpSession) mockMvc.perform(post("/login")
                .with(csrf()).param("username","etu1").param("password","etu123"))
                .andExpect(redirectedUrl("/accueil")).andReturn().getRequest().getSession(false);
        users.findById("etu1").orElseThrow().setActived(false);
        users.flush();
        mockMvc.perform(get("/accueil").session(session)).andExpect(redirectedUrl("/login"));
        org.junit.jupiter.api.Assertions.assertTrue(session.isInvalid());
    }

    @Test @Transactional
    void dernierJalonSupprimeEtReouverture() throws Exception {
        var stage = own("etu1");
        var teacher = user("ens1").roles("ENSEIGNANT");
        var ids = steps.findByStageIdOrderByOrdreAsc(stage.getId()).stream()
            .map(spring.jpa.model.EtapeStage::getId).toList();
        var base = "/enseignant/stages/"+stage.getId()+"/etapes/";
        for (var id : ids) mockMvc.perform(post(base+id+"/valider").with(teacher).with(csrf())
                .param("validee","true")).andExpect(status().is3xxRedirection());
        org.junit.jupiter.api.Assertions.assertEquals("VALIDE",stage.getStatut().name());
        mockMvc.perform(post(base+ids.get(0)+"/valider").with(teacher).with(csrf())
                .param("validee","false")).andExpect(status().is3xxRedirection());
        org.junit.jupiter.api.Assertions.assertEquals("EN_COURS",stage.getStatut().name());
        for (var id : ids) mockMvc.perform(post(base+id+"/delete").with(teacher).with(csrf()))
                .andExpect(status().is3xxRedirection());
        org.junit.jupiter.api.Assertions.assertEquals(0,stage.getProgressionValidee());
        org.junit.jupiter.api.Assertions.assertEquals(50,stage.getAvancement());
    }
}
