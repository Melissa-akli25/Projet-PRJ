package fr.miageconnect.backend.service;

import fr.miageconnect.backend.domain.ressource.AccesInterditException;
import fr.miageconnect.backend.domain.ressource.Lecteur;
import fr.miageconnect.backend.domain.ressource.StatutRessource;
import fr.miageconnect.backend.domain.ressource.TypeOrigine;
import fr.miageconnect.backend.domain.ressource.Visibilite;
import fr.miageconnect.backend.dto.ressource.CreerRessourceRequest;
import fr.miageconnect.backend.dto.ressource.RessourceResponse;
import fr.miageconnect.backend.dto.ressource.ValiderRessourceRequest;
import fr.miageconnect.backend.entity.Etudiant;
import fr.miageconnect.backend.entity.Professeur;
import fr.miageconnect.backend.entity.Ressource;
import fr.miageconnect.backend.entity.RessourceAcces;
import fr.miageconnect.backend.repository.ProfesseurRepository;
import fr.miageconnect.backend.repository.RessourceAccesRepository;
import fr.miageconnect.backend.repository.RessourceRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RessourceServiceTest {

    private static final Long AUTEUR_ID = 1L;
    private static final Long AUTRE_ETUDIANT_ID = 2L;
    private static final Long PROF_ID = 10L;
    private static final Long RESSOURCE_ID = 5L;

    @Mock
    private RessourceRepository ressourceRepository;
    @Mock
    private RessourceAccesRepository ressourceAccesRepository;
    @Mock
    private ProfesseurRepository professeurRepository;
    @Mock
    private EntityManager entityManager;

    @InjectMocks
    private RessourceService ressourceService;

    private Etudiant auteur;
    private Etudiant autreEtudiant;
    private Professeur professeur;

    @BeforeEach
    void initialiser() {
        auteur = etudiantAvecId(AUTEUR_ID);
        autreEtudiant = etudiantAvecId(AUTRE_ETUDIANT_ID);
        professeur = mock(Professeur.class);
        lenient().when(professeur.getId()).thenReturn(PROF_ID);
    }

    @Test
    void creerUnCoursProfesseurLeMetEnAttenteAvecAccesNonApprouves() {
        when(entityManager.find(Etudiant.class, AUTEUR_ID)).thenReturn(auteur);
        when(entityManager.find(Etudiant.class, AUTRE_ETUDIANT_ID)).thenReturn(autreEtudiant);
        when(professeurRepository.findById(PROF_ID)).thenReturn(Optional.of(professeur));
        when(ressourceRepository.save(any(Ressource.class))).thenAnswer(invocation -> invocation.getArgument(0));

        RessourceResponse reponse = ressourceService.creer(Lecteur.etudiant(AUTEUR_ID), new CreerRessourceRequest(
                "Cours SQL", null, "https://exemple.fr/sql.pdf",
                TypeOrigine.COURS_PROFESSEUR, Visibilite.RESTREINT, PROF_ID, Set.of(AUTRE_ETUDIANT_ID)));

        assertEquals(StatutRessource.EN_ATTENTE_VALIDATION, reponse.statut());
        ArgumentCaptor<RessourceAcces> acces = ArgumentCaptor.forClass(RessourceAcces.class);
        verify(ressourceAccesRepository).save(acces.capture());
        assertFalse(acces.getValue().isApprouveParProf());
    }

    @Test
    void unProfesseurNePeutPasPartagerDeRessource() {
        CreerRessourceRequest requete = new CreerRessourceRequest(
                "Cours SQL", null, "https://exemple.fr/sql.pdf",
                TypeOrigine.ORIGINAL, Visibilite.PUBLIC, null, null);

        assertThrows(AccesInterditException.class,
                () -> ressourceService.creer(Lecteur.professeur(PROF_ID), requete));
        verifyNoInteractions(ressourceRepository);
    }

    @Test
    void ressourcePriveeEstInterditeAUnAutreEtudiant() {
        when(ressourceRepository.findById(RESSOURCE_ID))
                .thenReturn(Optional.of(ressource(StatutRessource.PUBLIEE, Visibilite.PRIVE)));

        assertThrows(AccesInterditException.class,
                () -> ressourceService.consulter(RESSOURCE_ID, Lecteur.etudiant(AUTRE_ETUDIANT_ID)));
    }

    @Test
    void ressourceInexistanteLeveUneErreurIntrouvable() {
        when(ressourceRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ElementIntrouvableException.class,
                () -> ressourceService.consulter(99L, Lecteur.etudiant(AUTEUR_ID)));
    }

    @Test
    void validationAccepteePublieLaRessourceEtApprouveLesAcces() {
        Ressource ressource = ressource(StatutRessource.EN_ATTENTE_VALIDATION, Visibilite.RESTREINT);
        RessourceAcces acces = new RessourceAcces(ressource, autreEtudiant, false);
        when(ressourceRepository.findById(RESSOURCE_ID)).thenReturn(Optional.of(ressource));
        when(ressourceAccesRepository.findByRessourceId(RESSOURCE_ID)).thenReturn(List.of(acces));

        RessourceResponse reponse = ressourceService.valider(
                RESSOURCE_ID, Lecteur.professeur(PROF_ID), new ValiderRessourceRequest(true));

        assertEquals(StatutRessource.PUBLIEE, reponse.statut());
        assertTrue(acces.isApprouveParProf());
    }

    @Test
    void unEtudiantAyantLIdDuValidateurNePeutPasValider() {
        when(ressourceRepository.findById(RESSOURCE_ID))
                .thenReturn(Optional.of(ressource(StatutRessource.EN_ATTENTE_VALIDATION, Visibilite.PUBLIC)));

        assertThrows(AccesInterditException.class, () -> ressourceService.valider(
                RESSOURCE_ID, Lecteur.etudiant(PROF_ID), new ValiderRessourceRequest(true)));
    }

    private Ressource ressource(StatutRessource statut, Visibilite visibilite) {
        return new Ressource("Cours SQL", null, "https://exemple.fr/sql.pdf",
                TypeOrigine.COURS_PROFESSEUR, statut, visibilite, auteur, professeur);
    }

    private static Etudiant etudiantAvecId(Long id) {
        Etudiant etudiant = mock(Etudiant.class);
        lenient().when(etudiant.getId()).thenReturn(id);
        return etudiant;
    }
}