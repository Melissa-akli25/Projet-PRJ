package fr.miageconnect.backend.equivalence.adapters.web;

import fr.miageconnect.backend.equivalence.application.SubjectNotFoundException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class EquivalenceExceptionHandler {

    @ExceptionHandler(SubjectNotFoundException.class)
    public ProblemDetail matiereIntrouvable(SubjectNotFoundException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler({IllegalArgumentException.class, MethodArgumentTypeMismatchException.class})
    public ProblemDetail parametreInvalide(Exception e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Paramètre invalide");
    }
}