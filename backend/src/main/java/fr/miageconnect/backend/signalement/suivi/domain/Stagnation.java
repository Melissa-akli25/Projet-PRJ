package fr.miageconnect.backend.signalement.suivi.domain;

/*
 * Usage de l'IA : algorithme écrit par Hélios LOTT ; relecture et corrections signalées par l'IA (Claude).
 */

import java.time.Duration;

/** Un signalement en stagnation, tel que renvoyé par GET /api/v1/signalements/stagnants. */
public record Stagnation(long signalementId, StatutSuivi statut, Duration anciennete,
                         Duration seuil, double retardRelatif) {}
