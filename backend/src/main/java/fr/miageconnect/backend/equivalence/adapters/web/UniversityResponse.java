package fr.miageconnect.backend.equivalence.adapters.web;

import fr.miageconnect.backend.entity.Universite;

public record UniversityResponse(Long id, String name, String city, String country) {

    public static UniversityResponse from(Universite universite) {
        return new UniversityResponse(universite.getId(), universite.getNom(), universite.getVille(), universite.getPays());
    }
}