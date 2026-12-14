package fr.miageconnect.backend.signalement.adapters.web;

import fr.miageconnect.backend.entity.Etudiant;
import fr.miageconnect.backend.entity.Formation;
import fr.miageconnect.backend.entity.Signalement;
import fr.miageconnect.backend.entity.StatutSignalement;
import fr.miageconnect.backend.entity.Universite;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Transactional
class SignalementConfirmationHttpIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EntityManager entityManager;

    @Test
    void uneDeuxiemeConfirmationActiveRetourneUnConflitApi() throws Exception {
        Etudiant auteur = creerEtudiant("auteur.http-confirmation@example.test");
        Etudiant confirmateur = creerEtudiant("confirmateur.http-confirmation@example.test");
        Signalement signalement = creerSignalementPublie(auteur);
        entityManager.flush();

        String chemin = "/api/v1/signalements/" + signalement.getId() + "/confirmations";

        mockMvc.perform(post(chemin)
                        .queryParam("etudiantId", confirmateur.getId().toString())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andExpect(content().string(""));

        mockMvc.perform(post(chemin)
                        .queryParam("etudiantId", confirmateur.getId().toString())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value(
                        "L'étudiant " + confirmateur.getId()
                                + " a déjà une confirmation active pour le signalement " + signalement.getId()))
                .andExpect(jsonPath("$.path").value(chemin));
    }

    private Etudiant creerEtudiant(String email) {
        Universite universite = new Universite();
        universite.setNom("Université de test");
        universite.setVille("Paris");
        entityManager.persist(universite);

        Formation formation = new Formation();
        formation.setNom("MIAGE");
        formation.setNiveau("M1");
        formation.setUniversite(universite);
        entityManager.persist(formation);

        Etudiant etudiant = new Etudiant();
        etudiant.setPrenom("Test");
        etudiant.setNom("Étudiant");
        etudiant.setEmail(email);
        etudiant.setActif(true);
        etudiant.setFormation(formation);
        entityManager.persist(etudiant);
        return etudiant;
    }

    private Signalement creerSignalementPublie(Etudiant auteur) {
        Signalement signalement = new Signalement();
        signalement.setAuteur(auteur);
        signalement.setTitre("Blocage de test HTTP");
        signalement.setDescription("Description du blocage de test HTTP");
        signalement.setStatut(StatutSignalement.PUBLIE);
        signalement.setDateCreation(LocalDateTime.now());
        signalement.setDatePublication(LocalDateTime.now());
        entityManager.persist(signalement);
        return signalement;
    }
}
