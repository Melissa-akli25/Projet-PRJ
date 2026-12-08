package fr.miageconnect.backend.signalement.adapters.web;

public record ApiErrorResponse(
        int status,
        String message,
        String path) {
}
