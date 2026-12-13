package fr.miageconnect.backend.equivalence.domain;

public record Subject(Long id, String title, String content, int ects, Long universityId) {
    public Subject {
        if(title == null || title.isBlank()) {
            throw new IllegalArgumentException("Le titre ne peut pas être vide");
        }

        if(content == null || content.isBlank()) {
            throw new IllegalArgumentException("Le contenu ne peut pas être vide");
        }

        if(ects < 0) {
            throw new IllegalArgumentException("Les ects ne peuvent pas etre inférieur à 0");
        }
    }
}