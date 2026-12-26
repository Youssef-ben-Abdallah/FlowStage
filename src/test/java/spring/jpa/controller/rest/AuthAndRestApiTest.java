package spring.jpa.controller.rest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest(properties = "app.seed.enabled=true")
@AutoConfigureMockMvc
@TestPropertySource(locations = "classpath:application-test.properties")
class AuthAndRestApiTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    private String loginAndGetToken(String username, String password) throws Exception {
        String body = objectMapper.writeValueAsString(java.util.Map.of(
                "username", username,
                "password", password
        ));
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.type").value("Bearer"))
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("token").asText();
    }

    @Test
    void accesApiSansJwtRetourne401() throws Exception {
        mockMvc.perform(get("/api/stages"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void mauvaisIdentifiantsRetournent401() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"wrong\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void workflowJwtParRoleAdminEnseignantEtudiant() throws Exception {
        // 1. Admin : accès statistiques + rejet validation DTO
        String adminToken = loginAndGetToken("admin", "admin123");

        mockMvc.perform(get("/api/stages/statistiques")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalStages").value(3))
                .andExpect(jsonPath("$.totalEtudiants").value(3));

        mockMvc.perform(post("/api/etudiants")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"A\",\"email\":\"invalide\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details").exists());

        // 2. Étudiant : interdit sur stats admin (403), autorisé sur ses stages (200)
        String etuToken = loginAndGetToken("etu1", "etu123");

        mockMvc.perform(get("/api/stages/statistiques")
                        .header("Authorization", "Bearer " + etuToken))
                .andExpect(status().isForbidden());

        MvcResult stagesResult = mockMvc.perform(get("/api/stages/mes-stages")
                        .header("Authorization", "Bearer " + etuToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titre").isNotEmpty())
                .andReturn();

        Long stageId = objectMapper.readTree(stagesResult.getResponse().getContentAsString())
                .get(0).get("id").asLong();

        mockMvc.perform(patch("/api/stages/" + stageId + "/avancement")
                        .header("Authorization", "Bearer " + etuToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"pourcentage\":75,\"commentaire\":\"Tests REST en cours\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.avancement").value(75));

        mockMvc.perform(post("/api/stages/" + stageId + "/livrables")
                        .header("Authorization", "Bearer " + etuToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titre\":\"Demo JWT\",\"type\":\"CODE_SOURCE\",\"urlOuLien\":\"https://github.com/demo/jwt\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.titre").value("Demo JWT"));

        // 3. Enseignant : mes étudiants & mes réunions
        String ensToken = loginAndGetToken("ens1", "ens123");

        mockMvc.perform(get("/api/etudiants/mes-etudiants")
                        .header("Authorization", "Bearer " + ensToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nom").isNotEmpty());

        mockMvc.perform(get("/api/users/me")
                        .header("Authorization", "Bearer " + ensToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("ens1"));
    }

    @Test
    void dossiersPrivesEtLiens() throws Exception {
        String etu = "Bearer " + loginAndGetToken("etu1", "etu123");
        String ens = "Bearer " + loginAndGetToken("ens2", "ens123");
        String json = mockMvc.perform(get("/api/stages/mes-stages").header("Authorization", etu))
                .andReturn().getResponse().getContentAsString();
        long id = objectMapper.readTree(json).get(0).get("id").asLong();
        String path = "/api/stages/" + id;
        mockMvc.perform(get(path).header("Authorization", ens)).andExpect(status().isForbidden());
        mockMvc.perform(get(path + "/observations").header("Authorization", ens))
                .andExpect(status().isForbidden());
        mockMvc.perform(post(path + "/livrables").header("Authorization", etu)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(java.util.Map.of("titre", "Demo", "type", "CODE_SOURCE",
                        "urlOuLien", "javascript:alert(1)")))).andExpect(status().isBadRequest());
        String steps = mockMvc.perform(get(path + "/etapes").header("Authorization", etu))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        long stepId = objectMapper.readTree(steps).get(0).get("id").asLong();
        mockMvc.perform(patch("/api/etapes/" + stepId + "/valider").header("Authorization", ens))
                .andExpect(status().isForbidden());
    }

    @Test
    void pilotageEtAnnuaires() throws Exception {
        mockMvc.perform(get("/api/pilotage")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/pilotage").header("Authorization","Bearer token-invalide"))
                .andExpect(status().isUnauthorized());
        for (String name : java.util.List.of("admin","ens1","etu2")) {
            boolean admin = name.equals("admin");
            String jwt = "Bearer " + loginAndGetToken(name, admin ? "admin123" : name.substring(0,3) + "123");
            mockMvc.perform(get("/api/pilotage").header("Authorization", jwt))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(admin ? 3 : 1));
            for (String path : java.util.List.of("etudiants","enseignants","entreprises","stages","stages/statistiques")) {
                mockMvc.perform(get("/api/" + path).header("Authorization", jwt))
                        .andExpect(admin ? status().isOk() : status().isForbidden());
            }
        }
    }

    @Test
    @org.springframework.transaction.annotation.Transactional
    void auteurObservationDetermineParLeCompteEnseignant() throws Exception {
        String auth = "Bearer " + loginAndGetToken("ens1", "ens123");
        var dossiers = mockMvc.perform(get("/api/stages/mes-encadrements").header("Authorization", auth))
                .andExpect(status().isOk()).andReturn().getResponse();
        var stage = objectMapper.readTree(dossiers.getContentAsString()).get(0);
        mockMvc.perform(post("/api/stages/" + stage.get("id").asLong() + "/observations")
                .header("Authorization", auth).contentType(MediaType.APPLICATION_JSON)
                .content("{\"contenu\":\"Bilan intermédiaire\",\"auteurId\":99999}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.auteurId").value(stage.get("enseignantId").asInt()));
    }

    @Test
    @org.springframework.transaction.annotation.Transactional
    void affectationInitialeSansStatutPuisRetrait() throws Exception {
        String auth = "Bearer " + loginAndGetToken("admin", "admin123");
        var list = mockMvc.perform(get("/api/stages").header("Authorization", auth))
                .andReturn().getResponse();
        JsonNode source = objectMapper.readTree(list.getContentAsString()).get(0);
        var body = objectMapper.createObjectNode();
        for (String key : java.util.List.of("etudiantId","entrepriseId","dateDebut","dateFin","titre"))
            body.set(key, source.get(key));
        var teachers = mockMvc.perform(get("/api/enseignants").header("Authorization", auth))
                .andReturn().getResponse();
        body.set("enseignantId", objectMapper.readTree(teachers.getContentAsString()).get(0).get("id"));
        var created = mockMvc.perform(post("/api/stages").header("Authorization", auth)
                .contentType(MediaType.APPLICATION_JSON).content(body.toString()))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.statut").value("EN_COURS"))
                .andReturn().getResponse();
        body.putNull("enseignantId");
        body.put("statut","EN_ATTENTE");
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put(
                "/api/stages/" + objectMapper.readTree(created.getContentAsString()).get("id").asLong())
                .header("Authorization",auth).contentType(MediaType.APPLICATION_JSON).content(body.toString()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.enseignantId").isEmpty());
    }
}
