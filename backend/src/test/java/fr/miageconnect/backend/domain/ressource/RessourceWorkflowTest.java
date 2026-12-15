package fr.miageconnect.backend.domain.ressource;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RessourceWorkflowTest {

    private static final Long PROF_VALIDATEUR = 10L;
    private static final Long AUTRE_PROF = 20L;

    @Test
    void ressourceOriginaleEstPublieeAvecAccesApprouves() {
        assertEquals(StatutRessource.PUBLIEE,
                RessourceWorkflow.determinerStatutInitial(TypeOrigine.ORIGINAL, null));
        assertTrue(RessourceWorkflow.accesApprouvesInitialement(TypeOrigine.ORIGINAL));
    }

    @Test
    void ressourceDomainePublicEstPubliee() {
        assertEquals(StatutRessource.PUBLIEE,
                RessourceWorkflow.determinerStatutInitial(TypeOrigine.DOMAINE_PUBLIC, null));
        assertTrue(RessourceWorkflow.accesApprouvesInitialement(TypeOrigine.DOMAINE_PUBLIC));
    }

    @Test
    void coursProfesseurEstEnAttenteAvecAccesNonApprouves() {
        assertEquals(StatutRessource.EN_ATTENTE_VALIDATION,
                RessourceWorkflow.determinerStatutInitial(TypeOrigine.COURS_PROFESSEUR, PROF_VALIDATEUR));
        assertFalse(RessourceWorkflow.accesApprouvesInitialement(TypeOrigine.COURS_PROFESSEUR));
    }

    @Test
    void coursProfesseurSansValidateurEstRejete() {
        assertThrows(RegleMetierException.class,
                () -> RessourceWorkflow.determinerStatutInitial(TypeOrigine.COURS_PROFESSEUR, null));
    }

    @Test
    void validateurAccepteLaRessource() {
        assertEquals(StatutRessource.PUBLIEE, RessourceWorkflow.traiterValidation(
                StatutRessource.EN_ATTENTE_VALIDATION, PROF_VALIDATEUR, PROF_VALIDATEUR, true));
    }

    @Test
    void validateurRefuseLaRessource() {
        assertEquals(StatutRessource.REFUSEE, RessourceWorkflow.traiterValidation(
                StatutRessource.EN_ATTENTE_VALIDATION, PROF_VALIDATEUR, PROF_VALIDATEUR, false));
    }

    @Test
    void autreProfesseurNePeutPasValider() {
        assertThrows(AccesInterditException.class, () -> RessourceWorkflow.traiterValidation(
                StatutRessource.EN_ATTENTE_VALIDATION, PROF_VALIDATEUR, AUTRE_PROF, true));
    }

    @Test
    void ressourceDejaPublieeNePeutPasEtreRevalidee() {
        assertThrows(RegleMetierException.class, () -> RessourceWorkflow.traiterValidation(
                StatutRessource.PUBLIEE, PROF_VALIDATEUR, PROF_VALIDATEUR, true));
    }
}
