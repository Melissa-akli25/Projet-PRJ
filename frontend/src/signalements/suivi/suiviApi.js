/*
 * Usage de l'IA : interface générée par l'IA (Claude) sur le modèle de la page Signalements (F7),
 * relue par Hélios LOTT.
 */

const API_URL = '/api/v1/signalements'

/** Les erreurs de F10 sont au format problem+json : le message est dans « detail ». */
async function envoyer(url, options = {}) {
  const reponse = await fetch(url, options)
  const texte = await reponse.text()
  let corps = null
  try {
    corps = texte ? JSON.parse(texte) : null
  } catch {
    corps = null
  }

  if (!reponse.ok) {
    const details = corps?.erreurs ? Object.values(corps.erreurs).join(' ') : ''
    const erreur = new Error(
      [corps?.detail || `La requête a échoué (${reponse.status}).`, details].filter(Boolean).join(' '),
    )
    erreur.status = reponse.status
    throw erreur
  }
  return corps
}

/** Statut, indicateurs (algorithme B) et chronologie d'un signalement publié. */
export function consulterSuivi(signalementId) {
  return envoyer(`${API_URL}/${encodeURIComponent(signalementId)}/suivi`)
}

/** Algorithme A : le motif n'est envoyé que s'il est renseigné. */
export function changerStatutSuivi(signalementId, etudiantId, statut, motif) {
  const parametres = new URLSearchParams({ etudiantId: String(etudiantId) })
  const corps = motif && motif.trim() ? { statut, motif: motif.trim() } : { statut }
  return envoyer(`${API_URL}/${encodeURIComponent(signalementId)}/suivi?${parametres}`, {
    method: 'PATCH',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(corps),
  })
}

/** Algorithme C : signalements en stagnation, du plus en retard au moins en retard. */
export function listerStagnants() {
  return envoyer(`${API_URL}/stagnants`)
}
