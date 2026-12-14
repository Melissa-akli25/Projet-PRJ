const API_URL = '/api/v1/signalements'

function urlAvecEtudiantId(url, etudiantId) {
  const parametres = new URLSearchParams({ etudiantId: String(etudiantId) })
  return `${url}?${parametres.toString()}`
}

async function lireCorps(reponse) {
  const texte = await reponse.text()

  if (!texte) {
    return null
  }

  try {
    return JSON.parse(texte)
  } catch {
    return null
  }
}

async function envoyer(url, options = {}) {
  const reponse = await fetch(url, options)
  const corps = await lireCorps(reponse)

  if (!reponse.ok) {
    const erreur = new Error(
      corps?.message || `La requête a échoué (${reponse.status}).`,
    )
    erreur.name = 'ApiError'
    erreur.status = reponse.status
    erreur.path = corps?.path || url
    erreur.apiError = corps
    throw erreur
  }

  return corps
}

export function listerSignalements(etudiantId) {
  const url = urlAvecEtudiantId(API_URL, etudiantId)
  return envoyer(url)
}

export function creerSignalement(signalement) {
  return envoyer(API_URL, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(signalement),
  })
}

export function publierBrouillon(signalementId, etudiantId) {
  const url = urlAvecEtudiantId(
    `${API_URL}/${encodeURIComponent(signalementId)}/publication`,
    etudiantId,
  )
  return envoyer(url, { method: 'PATCH' })
}

export function confirmerSignalement(signalementId, etudiantId) {
  const url = urlAvecEtudiantId(
    `${API_URL}/${encodeURIComponent(signalementId)}/confirmations`,
    etudiantId,
  )
  return envoyer(url, { method: 'POST' })
}

export function retirerConfirmation(signalementId, etudiantId) {
  const url = urlAvecEtudiantId(
    `${API_URL}/${encodeURIComponent(signalementId)}/confirmations`,
    etudiantId,
  )
  return envoyer(url, { method: 'DELETE' })
}
