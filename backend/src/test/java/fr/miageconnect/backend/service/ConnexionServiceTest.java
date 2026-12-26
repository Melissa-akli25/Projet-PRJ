package fr.miageconnect.backend.service;

import fr.miageconnect.backend.entity.Etudiant;
import fr.miageconnect.backend.repository.EtudiantRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConnexionServiceTest {

    @Mock
    private EtudiantRepository etudiantRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private ConnexionService connexionService;

    @Test
    void connexionReussie() {
        Etudiant etudiant = new Etudiant();
        etudiant.setEmail("test@miage.fr");
        etudiant.setPasswordHash("hash123");
        etudiant.setActif(true);

        when(etudiantRepository.findByEmail("test@miage.fr"))
                .thenReturn(Optional.of(etudiant));
        when(passwordEncoder.matches("motdepasse", "hash123"))
                .thenReturn(true);

        Etudiant resultat = connexionService.connecter(
                "test@miage.fr", "motdepasse");

        assertEquals("test@miage.fr", resultat.getEmail());
    }

    @Test
    void connexionEchoueeMotDePasseIncorrect() {
        Etudiant etudiant = new Etudiant();
        etudiant.setEmail("test@miage.fr");
        etudiant.setPasswordHash("hash123");
        etudiant.setActif(true);

        when(etudiantRepository.findByEmail("test@miage.fr"))
                .thenReturn(Optional.of(etudiant));
        when(passwordEncoder.matches("incorrect", "hash123"))
                .thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> connexionService.connecter(
                        "test@miage.fr", "incorrect"));
    }
}