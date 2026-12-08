package fr.miageconnect.backend.domain.ressource;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RessourcePolitiqueAccesTest {

    private static final Long AUTEUR = 1L;
    private static final Long VALIDATEUR = 10L;
    private static final Long ETUDIANT_APPROUVE = 2L;
    private static final Long AUTRE_ETUDIANT = 3L;
    private static final Set<Long> APPROUVES = Set.of(ETUDIANT_APPROUVE);

    private boolean peutConsulter(StatutRessource statut, Visibilite visibilite, Lecteur lecteur) {
        return RessourcePolitiqueAcces.peutConsulter(statut, visibilite, AUTEUR, VALIDATEUR, APPROUVES, lecteur);
    }

    @Test
    void auteurVoitSaRessourceQuelQueSoitLeStatut() {
        assertTrue(peutConsulter(StatutRessource.EN_ATTENTE_VALIDATION, Visibilite.PRIVE, Lecteur.etudiant(AUTEUR)));
        assertTrue(peutConsulter(StatutRessource.REFUSEE, Visibilite.PRIVE, Lecteur.etudiant(AUTEUR)));
    }

    @Test
    void validateurVoitLaRessourceEnAttente() {
        assertTrue(peutConsulter(StatutRessource.EN_ATTENTE_VALIDATION, Visibilite.RESTREINT, Lecteur.professeur(VALIDATEUR)));
    }

    @Test
    void ressourceNonPublieeEstInvisiblePourLesAutres() {
        assertFalse(peutConsulter(StatutRessource.EN_ATTENTE_VALIDATION, Visibilite.PUBLIC, Lecteur.etudiant(AUTRE_ETUDIANT)));
        assertFalse(peutConsulter(StatutRessource.REFUSEE, Visibilite.PUBLIC, Lecteur.etudiant(AUTRE_ETUDIANT)));
    }

    @Test
    void ressourcePubliqueEstVisibleParTous() {
        assertTrue(peutConsulter(StatutRessource.PUBLIEE, Visibilite.PUBLIC, Lecteur.etudiant(AUTRE_ETUDIANT)));
        assertTrue(peutConsulter(StatutRessource.PUBLIEE, Visibilite.PUBLIC, Lecteur.professeur(99L)));
    }

    @Test
    void ressourcePriveeEstReserveeALAuteur() {
        assertFalse(peutConsulter(StatutRessource.PUBLIEE, Visibilite.PRIVE, Lecteur.etudiant(AUTRE_ETUDIANT)));
    }

    @Test
    void ressourceRestreinteEstVisibleUniquementParLesEtudiantsApprouves() {
        assertTrue(peutConsulter(StatutRessource.PUBLIEE, Visibilite.RESTREINT, Lecteur.etudiant(ETUDIANT_APPROUVE)));
        assertFalse(peutConsulter(StatutRessource.PUBLIEE, Visibilite.RESTREINT, Lecteur.etudiant(AUTRE_ETUDIANT)));
    }

    @Test
    void professeurAyantLeMemeIdQueLAuteurNEstPasConsidereCommeAuteur() {
        assertFalse(peutConsulter(StatutRessource.PUBLIEE, Visibilite.PRIVE, Lecteur.professeur(AUTEUR)));
    }
}
