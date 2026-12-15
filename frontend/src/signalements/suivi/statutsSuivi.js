/*
 * Usage de l'IA : interface générée par l'IA (Claude) sur le modèle de la page Signalements (F7),
 * relue par Hélios LOTT.
 */

export const LIBELLES_SUIVI = {
  SIGNALE: 'Signalé',
  PRIS_EN_CHARGE: 'Pris en charge',
  EN_TRAITEMENT: 'En traitement',
  RESOLU: 'Résolu',
  REJETE: 'Rejeté',
}

/**
 * Copie du tableau de la fiche F10, uniquement pour n'afficher que les actions possibles.
 * C'est le back (StatutSuivi) qui fait foi : une transition interdite y est refusée (409).
 */
export const TRANSITIONS_SUIVI = {
  SIGNALE: ['PRIS_EN_CHARGE', 'REJETE'],
  PRIS_EN_CHARGE: ['EN_TRAITEMENT', 'RESOLU', 'REJETE'],
  EN_TRAITEMENT: ['RESOLU', 'REJETE'],
  RESOLU: ['SIGNALE'],
  REJETE: [],
}

export function libelleAction(depuis, vers) {
  if (depuis === 'RESOLU' && vers === 'SIGNALE') return 'Rouvrir'
  return {
    PRIS_EN_CHARGE: 'Pris en charge',
    EN_TRAITEMENT: 'En traitement',
    RESOLU: 'Marquer résolu',
    REJETE: 'Rejeter',
  }[vers]
}

/** Un rejet ou une réouverture doit être justifié (10 à 500 caractères). */
export function exigeMotif(depuis, vers) {
  return vers === 'REJETE' || (depuis === 'RESOLU' && vers === 'SIGNALE')
}

/** 93600 -> « 1 j 2 h » ; 2700 -> « 45 min ». */
export function formaterDuree(secondes) {
  if (secondes == null) return '—'
  const jours = Math.floor(secondes / 86400)
  const heures = Math.floor((secondes % 86400) / 3600)
  const minutes = Math.floor((secondes % 3600) / 60)
  if (jours > 0) return heures > 0 ? `${jours} j ${heures} h` : `${jours} j`
  if (heures > 0) return minutes > 0 ? `${heures} h ${minutes} min` : `${heures} h`
  return `${minutes} min`
}
