package fr.miageconnect.backend.equivalence.domain;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class SubjectTest {
    @Test
    void creeUneMatiereValide() {
        Subject s1 = new Subject(1L, "Bases de données", "SQL, modèle relationnel", 3, 1L);

        assertEquals("Bases de données", s1.title());
        assertEquals("SQL, modèle relationnel", s1.content());
        assertEquals(3, s1.ects());
    }

    @Test
    void refuseUnIntituleNull() {
        assertThrows(IllegalArgumentException.class, () -> {Subject s1 = new Subject(1L, null, "SQL, modèle relationnel", 3, 1L);});
    }

    @Test
    void refuseUnIntituleVide() {
        assertThrows(IllegalArgumentException.class, () -> {Subject s1 = new Subject(1L, "", "SQL, modèle relationnel", 3, 1L);});
    }

    @Test
    void refuseUnIntituleFaitDEspaces() {
        assertThrows(IllegalArgumentException.class, () -> {Subject s1 = new Subject(1L, "   ", "SQL, modèle relationnel", 3, 1L);});
    }

    @Test
    void refuseUnContenuNull() {
        assertThrows(IllegalArgumentException.class, () -> {Subject s1 = new Subject(1L, "Bases de données", null, 3, 1L);});
    }

    @Test
    void refuseUnContenuVide() {
        assertThrows(IllegalArgumentException.class, () -> {Subject s1 = new Subject(1L, "Bases de données", "", 3, 1L);});
    }

    @Test
    void refuseUnContenuFaitDEspaces() {
        assertThrows(IllegalArgumentException.class, () -> {Subject s1 = new Subject(1L, "Bases de données", "   ", 3, 1L);});
    }

    @Test
    void refuseDesEctsNegatifs() {
        assertThrows(IllegalArgumentException.class, () -> {Subject s1 = new Subject(1L, "Bases de données", "SQL, modèle relationnel", -1, 1L);});
    }

    @Test
    void accepteUneMatiereSansIdNiUniversite() {
        Subject s1 = new Subject(null, "Bases de données", "SQL, modèle relationnel", 3, null);

        assertEquals(null, s1.id());
        assertEquals(null, s1.universityId());
    }

}