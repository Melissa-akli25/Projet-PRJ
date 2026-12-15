package fr.miageconnect.backend.signalement.suivi.application;

/*
 * Usage de l'IA : code technique généré par l'IA (Claude) sur le modèle de F7, relu par Hélios LOTT.
 */

import fr.miageconnect.backend.entity.Etudiant;
import fr.miageconnect.backend.entity.Signalement;
import fr.miageconnect.backend.entity.SignalementHistorique;
import fr.miageconnect.backend.entity.SignalementSuivi;
import fr.miageconnect.backend.entity.StatutSignalement;
import fr.miageconnect.backend.signalement.adapters.EtudiantRepository;
import fr.miageconnect.backend.signalement.adapters.SignalementJpaRepository;
import fr.miageconnect.backend.signalement.application.EtudiantIntrouvableException;
import fr.miageconnect.backend.signalement.application.SignalementIntrouvableException;
import fr.miageconnect.backend.signalement.application.SignalementNonPublieException;
import fr.miageconnect.backend.signalement.suivi.adapters.SignalementHistoriqueJpaRepository;
import fr.miageconnect.backend.signalement.suivi.adapters.SignalementSuiviJpaRepository;
import fr.miageconnect.backend.signalement.suivi.adapters.SuiviMapper;
import fr.miageconnect.backend.signalement.suivi.domain.AnalyseHistorique;
import fr.miageconnect.backend.signalement.suivi.domain.AnalyseurHistorique;
import fr.miageconnect.backend.signalement.suivi.domain.DetecteurStagnation;
import fr.miageconnect.backend.signalement.suivi.domain.Motif;
import fr.miageconnect.backend.signalement.suivi.domain.StatutSuivi;
import fr.miageconnect.backend.signalement.suivi.domain.Stagnation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Cas d'utilisation de F10. Les règles et les calculs sont dans le domaine (algorithmes A, B et C) ;
 * ce service charge les données, vérifie les droits, appelle le domaine et enregistre le résultat.
 */
@Service
public class SuiviSignalementService {

    private final SignalementJpaRepository signalementRepository;
    private final EtudiantRepository etudiantRepository;
    private final SignalementSuiviJpaRepository suiviRepository;
    private final SignalementHistoriqueJpaRepository historiqueRepository;
    private final Clock horloge;
    private final AnalyseurHistorique analyseur = new AnalyseurHistorique();
    private final DetecteurStagnation detecteur = new DetecteurStagnation();

    @Autowired
    public SuiviSignalementService(SignalementJpaRepository signalementRepository,
                                   EtudiantRepository etudiantRepository,
                                   SignalementSuiviJpaRepository suiviRepository,
                                   SignalementHistoriqueJpaRepository historiqueRepository) {
        this(signalementRepository, etudiantRepository, suiviRepository, historiqueRepository,
                Clock.systemDefaultZone());
    }

    /** Horloge injectable : les tests fixent « maintenant ». */
    SuiviSignalementService(SignalementJpaRepository signalementRepository,
                            EtudiantRepository etudiantRepository,
                            SignalementSuiviJpaRepository suiviRepository,
                            SignalementHistoriqueJpaRepository historiqueRepository,
                            Clock horloge) {
        this.signalementRepository = signalementRepository;
        this.etudiantRepository = etudiantRepository;
        this.suiviRepository = suiviRepository;
        this.historiqueRepository = historiqueRepository;
        this.horloge = horloge;
    }

    /**
     * Statut, indicateurs et chronologie d'un signalement publié.
     * Le suivi démarre à la première consultation (F7 n'est pas modifiée) : la méthode peut donc écrire.
     */
    @Transactional
    public SuiviDetail consulter(Long signalementId) {
        Signalement signalement = signalementRepository.findById(signalementId)
                .orElseThrow(() -> new SignalementIntrouvableException(signalementId));
        verifierPublie(signalement);
        SignalementSuivi suivi = suiviRepository.findById(signalementId)
                .orElseGet(() -> demarrerAvecVerrou(signalementId));
        return detail(signalement, suivi);
    }

    /** Algorithme A : seul l'auteur change le statut ; la transition et le motif sont vérifiés par le domaine. */
    @Transactional
    public SuiviDetail changerStatut(Long signalementId, Long etudiantId, StatutSuivi cible, String motif) {
        Signalement signalement = signalementRepository.findByIdForUpdate(signalementId)
                .orElseThrow(() -> new SignalementIntrouvableException(signalementId));
        verifierPublie(signalement);
        Etudiant acteur = etudiantRepository.findById(etudiantId)
                .orElseThrow(() -> new EtudiantIntrouvableException(etudiantId));
        if (!signalement.getAuteur().getId().equals(etudiantId)) {
            throw new ActionSuiviInterditeException(signalementId);
        }

        SignalementSuivi suivi = suiviRepository.findById(signalementId)
                .orElseGet(() -> demarrer(signalement));
        // TransitionSuiviInterditeException (409), MotifObligatoireException (400), motif invalide (400)
        SignalementHistorique entree = suivi.changerStatut(cible, Motif.depuis(motif), acteur, maintenant());
        historiqueRepository.save(entree);
        return detail(signalement, suivi);
    }

    /** Algorithme C : signalements non terminés dont le dernier changement dépasse le seuil de leur statut. */
    @Transactional
    public List<SignalementStagnant> stagnants() {
        suiviRepository.signalementsPubliesSansSuivi().forEach(this::demarrer);

        Instant instant = horloge.instant();
        Map<StatutSuivi, Instant> limites = detecteur.datesLimites(instant);
        List<SignalementSuivi> candidats = suiviRepository.candidatsStagnation(
                SuiviMapper.limite(limites, StatutSuivi.SIGNALE),
                SuiviMapper.limite(limites, StatutSuivi.PRIS_EN_CHARGE),
                SuiviMapper.limite(limites, StatutSuivi.EN_TRAITEMENT));

        Map<Long, String> titres = candidats.stream().collect(Collectors.toMap(
                SignalementSuivi::getSignalementId, s -> s.getSignalement().getTitre()));
        List<Stagnation> stagnations = detecteur.detecter(
                candidats.stream().map(SuiviMapper::versDomaine).toList(), instant);
        return stagnations.stream()
                .map(s -> new SignalementStagnant(titres.get(s.signalementId()), s))
                .toList();
    }

    // ------------------------------------------------------------------ outils

    private SuiviDetail detail(Signalement signalement, SignalementSuivi suivi) {
        List<SignalementHistorique> historique = historiqueRepository.historiqueDe(signalement.getId());
        AnalyseHistorique analyse = analyseur.analyser(
                historique.stream().map(SuiviMapper::versDomaine).toList(), horloge.instant());
        return new SuiviDetail(signalement.getId(), signalement.getTitre(), signalement.getAuteur().getId(),
                suivi.getStatut(), suivi.getDateDernierChangement(), analyse,
                historique.stream().map(EntreeHistorique::depuis).toList());
    }

    /** Deux premières consultations simultanées : le verrou sur le signalement évite de créer deux suivis. */
    private SignalementSuivi demarrerAvecVerrou(Long signalementId) {
        Signalement verrouille = signalementRepository.findByIdForUpdate(signalementId)
                .orElseThrow(() -> new SignalementIntrouvableException(signalementId));
        return suiviRepository.findById(signalementId).orElseGet(() -> demarrer(verrouille));
    }

    /** Suivi au statut SIGNALE, daté de la publication et attribué à l'auteur. */
    private SignalementSuivi demarrer(Signalement signalement) {
        LocalDateTime debut = signalement.getDatePublication() != null
                ? signalement.getDatePublication()
                : signalement.getDateCreation();
        SignalementSuivi suivi = suiviRepository.save(SignalementSuivi.demarrer(signalement, debut));
        historiqueRepository.save(SignalementHistorique.premiereEntree(signalement, signalement.getAuteur(), debut));
        return suivi;
    }

    private static void verifierPublie(Signalement signalement) {
        if (signalement.getStatut() != StatutSignalement.PUBLIE) {
            throw new SignalementNonPublieException(signalement.getId());
        }
    }

    private LocalDateTime maintenant() {
        return LocalDateTime.now(horloge);
    }
}
