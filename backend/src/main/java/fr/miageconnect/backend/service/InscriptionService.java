package fr.miageconnect.backend.service;

import fr.miageconnect.backend.entity.Etudiant;
import fr.miageconnect.backend.entity.Formation;
import fr.miageconnect.backend.repository.EtudiantRepository;
import fr.miageconnect.backend.repository.FormationRepository;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InscriptionService {

    private final EtudiantRepository etudiantRepository;
    private final FormationRepository formationRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public InscriptionService(
            EtudiantRepository etudiantRepository,
            FormationRepository formationRepository) {

        this.etudiantRepository = etudiantRepository;
        this.formationRepository = formationRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    @Transactional
    public Etudiant inscrire(
            String prenom,
            String nom,
            String email,
            String motDePasse,
            Long formationId) {

        // Vérifier si l'email existe déjà
        if (etudiantRepository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                    "Cette adresse email est déjà utilisée.");
        }

        // Vérifier si la formation existe
        Formation formation = formationRepository.findById(formationId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Formation introuvable."));

        // Créer le nouvel étudiant
        Etudiant etudiant = new Etudiant();

        etudiant.setPrenom(prenom);
        etudiant.setNom(nom);
        etudiant.setEmail(email);
        etudiant.setPasswordHash(passwordEncoder.encode(motDePasse));
        etudiant.setFormation(formation);
        etudiant.setActif(true);

        return etudiantRepository.save(etudiant);
    }
}