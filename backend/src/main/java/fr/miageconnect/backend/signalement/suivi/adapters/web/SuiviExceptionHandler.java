package fr.miageconnect.backend.signalement.suivi.adapters.web;

/*
 * Usage de l'IA : code technique généré par l'IA (Claude) sur le modèle de F7, relu par Hélios LOTT.
 */

import fr.miageconnect.backend.signalement.application.EtudiantIntrouvableException;
import fr.miageconnect.backend.signalement.application.SignalementIntrouvableException;
import fr.miageconnect.backend.signalement.application.SignalementNonPublieException;
import fr.miageconnect.backend.signalement.suivi.application.ActionSuiviInterditeException;
import fr.miageconnect.backend.signalement.suivi.domain.HistoriqueIncoherentException;
import fr.miageconnect.backend.signalement.suivi.domain.MotifObligatoireException;
import fr.miageconnect.backend.signalement.suivi.domain.TransitionSuiviInterditeException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.Map;
import java.util.stream.Collectors;

/**
 * Erreurs de F10 au format application/problem+json (exigence du dossier).
 * Limité au contrôleur de F10 : la gestion d'erreurs de F7 n'est pas modifiée.
 */
@RestControllerAdvice(assignableTypes = SuiviSignalementController.class)
public class SuiviExceptionHandler {

    @ExceptionHandler({SignalementIntrouvableException.class, EtudiantIntrouvableException.class})
    public ProblemDetail introuvable(RuntimeException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler(ActionSuiviInterditeException.class)
    public ProblemDetail interdit(ActionSuiviInterditeException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, exception.getMessage());
    }

    @ExceptionHandler({SignalementNonPublieException.class, TransitionSuiviInterditeException.class})
    public ProblemDetail conflit(RuntimeException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
    }

    /** Motif manquant (rejet, réouverture) ou de longueur invalide. */
    @ExceptionHandler({MotifObligatoireException.class, IllegalArgumentException.class})
    public ProblemDetail motifInvalide(RuntimeException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail validation(MethodArgumentNotValidException exception) {
        Map<String, String> erreurs = exception.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(FieldError::getField,
                        erreur -> String.valueOf(erreur.getDefaultMessage()),
                        (premier, second) -> premier));
        ProblemDetail probleme = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Requête invalide.");
        probleme.setProperty("erreurs", erreurs);
        return probleme;
    }

    /** Paramètre etudiantId absent ou non numérique, statut inconnu dans le JSON, corps illisible. */
    @ExceptionHandler({MissingServletRequestParameterException.class,
            MethodArgumentTypeMismatchException.class,
            HttpMessageNotReadableException.class})
    public ProblemDetail requeteMalFormee(Exception exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Requête mal formée : " + exception.getMessage());
    }

    /** Le journal en base ne respecte pas ses règles : c'est une anomalie de données, pas une erreur du client. */
    @ExceptionHandler(HistoriqueIncoherentException.class)
    public ProblemDetail historiqueIncoherent(HistoriqueIncoherentException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,
                "Historique de suivi incohérent : " + exception.getMessage());
    }
}
