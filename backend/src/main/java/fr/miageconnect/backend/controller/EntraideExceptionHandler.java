package fr.miageconnect.backend.controller;

/*
 * Usage de l'IA : code technique généré par l'IA (Claude) sur le modèle de F4, relu et adapté par Hélios LOTT.
 */

import fr.miageconnect.backend.domain.entraide.TransitionStatutInterditeException;
import fr.miageconnect.backend.service.AuteurNonAutoriseException;
import fr.miageconnect.backend.service.EntraideIntrouvableException;
import fr.miageconnect.backend.service.EtudiantInactifException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.Map;
import java.util.stream.Collectors;

/** Traduit les erreurs de F5 en réponses application/problem+json (même principe que F4). */
@RestControllerAdvice(assignableTypes = DemandeEntraideController.class)
public class EntraideExceptionHandler {

    @ExceptionHandler(EntraideIntrouvableException.class)
    public ProblemDetail introuvable(EntraideIntrouvableException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler(AuteurNonAutoriseException.class)
    public ProblemDetail nonAutorise(AuteurNonAutoriseException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, exception.getMessage());
    }

    @ExceptionHandler(TransitionStatutInterditeException.class)
    public ProblemDetail transitionInterdite(TransitionStatutInterditeException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
    }

    @ExceptionHandler(EtudiantInactifException.class)
    public ProblemDetail etudiantInactif(EtudiantInactifException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(422), exception.getMessage());
    }

    /** Invariants du domaine et de l'entité (libellé vide, longueurs, nombre de compétences...). */
    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail regleMetier(IllegalArgumentException exception) {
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

    @ExceptionHandler({MissingRequestHeaderException.class,
            MissingServletRequestParameterException.class,
            MethodArgumentTypeMismatchException.class,
            HandlerMethodValidationException.class,
            HttpMessageNotReadableException.class})
    public ProblemDetail requeteMalFormee(Exception exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Requête mal formée : " + exception.getMessage());
    }
}
