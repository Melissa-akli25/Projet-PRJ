package fr.miageconnect.backend.service;

import fr.miageconnect.backend.entity.Etudiant;
import fr.miageconnect.backend.repository.EtudiantRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class ConnexionService {

    private final EtudiantRepository etudiantRepository;
    private final PasswordEncoder passwordEncoder;

    public ConnexionService(
            EtudiantRepository etudiantRepository,
            PasswordEncoder passwordEncoder) {
        this.etudiantRepository = etudiantRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Etudiant connecter(String email, String motDePasse) {

        Etudiant etudiant = etudiantRepository.findByEmail(email.trim())
                .orElseThrow(() ->
                        new IllegalArgumentException("Adresse email ou mot de passe incorrect."));

        if (etudiant.getPasswordHash() == null ||
                !passwordEncoder.matches(motDePasse, etudiant.getPasswordHash())) {
            throw new IllegalArgumentException(
                    "Adresse email ou mot de passe incorrect.");
        }

        if (!Boolean.TRUE.equals(etudiant.getActif())) {
            throw new IllegalArgumentException("Ce compte est désactivé.");
        }

        return etudiant;
    }
}