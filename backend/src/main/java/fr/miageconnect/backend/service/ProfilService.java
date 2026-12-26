package fr.miageconnect.backend.service;

import fr.miageconnect.backend.entity.Etudiant;
import fr.miageconnect.backend.entity.Formation;
import fr.miageconnect.backend.repository.EtudiantRepository;
import fr.miageconnect.backend.repository.FormationRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProfilService {

    private final EtudiantRepository etudiantRepository;
    private final FormationRepository formationRepository;
    private final PasswordEncoder passwordEncoder;

    public ProfilService(
            EtudiantRepository etudiantRepository,
            FormationRepository formationRepository,
            PasswordEncoder passwordEncoder) {
        this.etudiantRepository = etudiantRepository;
        this.formationRepository = formationRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public Etudiant consulterProfil(Long id) {
        return etudiantRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Étudiant introuvable."));
    }

    @Transactional
    public Etudiant modifierProfil(
            Long id,
            String prenom,
            String nom,
            String email,
            String presentation,
            Long formationId,
            String ville,
            String region,
            String modeTravail,
            String objectifsMatching) {

        Etudiant etudiant = consulterProfil(id);

        if (prenom == null || prenom.isBlank()
                || nom == null || nom.isBlank()
                || email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "Le prénom, le nom et l'email sont obligatoires.");
        }
        if (formationId == null) {
            throw new IllegalArgumentException("Veuillez sélectionner une formation.");
        }

        prenom = prenom.trim();
        nom = nom.trim();
        email = email.trim();

        final String emailFinal = email;
        etudiantRepository.findByEmail(emailFinal)
                .filter(existant -> !existant.getId().equals(id))
                .ifPresent(existant -> {
                    throw new IllegalArgumentException(
                            "Cette adresse email est déjà utilisée.");
                });

        Formation formation = formationRepository.findById(formationId)
                .orElseThrow(() -> new IllegalArgumentException("Formation introuvable."));

        etudiant.setPrenom(prenom);
        etudiant.setNom(nom);
        etudiant.setEmail(email);
        etudiant.setPresentation(presentation);
        etudiant.setFormation(formation);
        etudiant.setVille(nettoyer(ville));
        etudiant.setRegion(nettoyer(region));
        etudiant.setModeTravail(nettoyer(modeTravail));
        etudiant.setObjectifsMatching(nettoyer(objectifsMatching));

        return etudiantRepository.save(etudiant);
    }

    private String nettoyer(String valeur) {
        return valeur == null || valeur.isBlank() ? null : valeur.trim();
    }

    @Transactional
    public void modifierMotDePasse(
            Long id,
            String ancienMotDePasse,
            String nouveauMotDePasse,
            String confirmationMotDePasse) {

        Etudiant etudiant = consulterProfil(id);

        if (ancienMotDePasse == null || ancienMotDePasse.isBlank()
                || etudiant.getPasswordHash() == null
                || !passwordEncoder.matches(ancienMotDePasse, etudiant.getPasswordHash())) {
            throw new IllegalArgumentException("Votre ancien mot de passe est incorrect.");
        }
        if (nouveauMotDePasse == null || nouveauMotDePasse.length() < 8) {
            throw new IllegalArgumentException(
                    "Le nouveau mot de passe doit contenir au moins 8 caractères.");
        }
        if (!nouveauMotDePasse.equals(confirmationMotDePasse)) {
            throw new IllegalArgumentException(
                    "Les deux nouveaux mots de passe ne correspondent pas.");
        }
        if (passwordEncoder.matches(nouveauMotDePasse, etudiant.getPasswordHash())) {
            throw new IllegalArgumentException(
                    "Le nouveau mot de passe doit être différent de l'ancien.");
        }

        etudiant.setPasswordHash(passwordEncoder.encode(nouveauMotDePasse));
        etudiantRepository.save(etudiant);
    }
}
