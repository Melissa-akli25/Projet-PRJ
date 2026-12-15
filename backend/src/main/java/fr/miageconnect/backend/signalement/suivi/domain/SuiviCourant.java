package fr.miageconnect.backend.signalement.suivi.domain;

/*
 * Usage de l'IA : algorithme écrit par Hélios LOTT ; relecture et corrections signalées par l'IA (Claude).
 */

import java.time.Instant;

/** Une ligne de signalement_suivi (statut courant). */
public record SuiviCourant(long signalementId, StatutSuivi statut, Instant dateDernierChangement) {}
