package fr.miageconnect.backend.domain.entraide;

/**
 * Objet valeur immuable : un libellé de compétence tel qu'affiché, et sa forme normalisée.
 * Deux libellés sont égaux si leurs formes normalisées sont égales (« Java » = « JAVA »).
 */
public final class LibelleCompetence {

    private final String affiche;
    private final String normalise;

    public LibelleCompetence(String affiche) {
        // TODO (Hélios) : refuser un libellé vide après normalisation ou de plus de 150 caractères
        //                 (IllegalArgumentException), puis remplir les deux champs.
        throw new UnsupportedOperationException("À écrire");
    }

    public String affiche() { return affiche; }

    public String normalise() { return normalise; }

    @Override
    public boolean equals(Object o) {
        // TODO (Hélios) : égalité sur normalise uniquement.
        throw new UnsupportedOperationException("À écrire");
    }

    @Override
    public int hashCode() {
        // TODO (Hélios) : cohérent avec equals -> basé sur normalise uniquement.
        throw new UnsupportedOperationException("À écrire");
    }

    @Override
    public String toString() { return affiche; }
}
