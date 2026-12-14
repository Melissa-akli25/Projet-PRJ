package fr.miageconnect.backend.signalement.adapters.web;

import fr.miageconnect.backend.signalement.application.AuteurNePeutConfirmerException;
import fr.miageconnect.backend.signalement.application.ConfirmationActiveIntrouvableException;
import fr.miageconnect.backend.signalement.application.ConfirmationDejaActiveException;
import fr.miageconnect.backend.signalement.application.DonneesSignalementInvalidesException;
import fr.miageconnect.backend.signalement.application.EtudiantIntrouvableException;
import fr.miageconnect.backend.signalement.application.PublicationSignalementInterditeException;
import fr.miageconnect.backend.signalement.application.SignalementDejaPublieException;
import fr.miageconnect.backend.signalement.application.SignalementIntrouvableException;
import fr.miageconnect.backend.signalement.application.SignalementNonPublieException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.sql.SQLException;
import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Deque;
import java.util.IdentityHashMap;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@RestControllerAdvice(basePackageClasses = SignalementController.class)
@Order(Ordered.HIGHEST_PRECEDENCE)
public class SignalementExceptionHandler {

    private static final String CONTRAINTE_CONFIRMATION_ACTIVE = "uq_signalement_confirmation_active";

    @ExceptionHandler({
            DonneesSignalementInvalidesException.class,
            EtudiantIntrouvableException.class,
            SignalementIntrouvableException.class,
            PublicationSignalementInterditeException.class,
            SignalementDejaPublieException.class,
            SignalementNonPublieException.class,
            AuteurNePeutConfirmerException.class,
            ConfirmationDejaActiveException.class,
            ConfirmationActiveIntrouvableException.class
    })
    public ResponseEntity<ApiErrorResponse> gererExceptionMetier(
            RuntimeException exception, HttpServletRequest request) {
        HttpStatus status = determinerStatut(exception);
        return reponse(status, exception.getMessage(), request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> gererValidationCorps(
            MethodArgumentNotValidException exception, HttpServletRequest request) {
        String message = exception.getBindingResult().getFieldErrors().stream()
                .map(erreur -> erreur.getField() + " : " + erreur.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return reponse(HttpStatus.BAD_REQUEST, message, request);
    }

    @ExceptionHandler({
            MissingServletRequestParameterException.class,
            MethodArgumentTypeMismatchException.class,
            HttpMessageNotReadableException.class
    })
    public ResponseEntity<ApiErrorResponse> gererRequeteInvalide(
            Exception exception, HttpServletRequest request) {
        String message;
        if (exception instanceof MissingServletRequestParameterException manquant) {
            message = "Le paramètre obligatoire '" + manquant.getParameterName() + "' est absent.";
        } else if (exception instanceof MethodArgumentTypeMismatchException invalide) {
            message = "Le paramètre '" + invalide.getName() + "' a une valeur invalide.";
        } else {
            message = "Le corps JSON est invalide.";
        }
        return reponse(HttpStatus.BAD_REQUEST, message, request);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiErrorResponse> gererViolationIntegrite(
            DataIntegrityViolationException exception, HttpServletRequest request) {
        if (!estViolationUniciteConfirmationActive(exception)) {
            throw exception;
        }
        return reponse(HttpStatus.CONFLICT,
                "Une confirmation active existe déjà pour cet étudiant et ce signalement.", request);
    }

    private HttpStatus determinerStatut(RuntimeException exception) {
        if (exception instanceof DonneesSignalementInvalidesException) {
            return HttpStatus.BAD_REQUEST;
        }
        if (exception instanceof EtudiantIntrouvableException
                || exception instanceof SignalementIntrouvableException
                || exception instanceof ConfirmationActiveIntrouvableException) {
            return HttpStatus.NOT_FOUND;
        }
        if (exception instanceof PublicationSignalementInterditeException) {
            return HttpStatus.FORBIDDEN;
        }
        return HttpStatus.CONFLICT;
    }

    private boolean estViolationUniciteConfirmationActive(Throwable exception) {
        Deque<Throwable> aVerifier = new ArrayDeque<>();
        Set<Throwable> visites = Collections.newSetFromMap(new IdentityHashMap<>());
        aVerifier.add(exception);

        while (!aVerifier.isEmpty()) {
            Throwable courant = aVerifier.removeFirst();
            if (!visites.add(courant)) {
                continue;
            }
            if (courant instanceof SQLException sqlException
                    && sqlException.getErrorCode() == 1062
                    && contientNomContrainte(sqlException.getMessage())) {
                return true;
            }
            if (courant.getCause() != null) {
                aVerifier.addLast(courant.getCause());
            }
            if (courant instanceof SQLException sqlException) {
                for (SQLException suivante = sqlException.getNextException();
                     suivante != null;
                     suivante = suivante.getNextException()) {
                    aVerifier.addLast(suivante);
                }
            }
        }
        return false;
    }

    private boolean contientNomContrainte(String message) {
        return message != null
                && message.toLowerCase(Locale.ROOT).contains(CONTRAINTE_CONFIRMATION_ACTIVE);
    }

    private ResponseEntity<ApiErrorResponse> reponse(
            HttpStatus status, String message, HttpServletRequest request) {
        ApiErrorResponse body = new ApiErrorResponse(status.value(), message, request.getRequestURI());
        return ResponseEntity.status(status).body(body);
    }
}
