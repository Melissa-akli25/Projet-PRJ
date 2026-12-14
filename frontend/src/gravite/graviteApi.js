const BASE = '/api/v1'

async function lireJson(reponse) {
    if (!reponse.ok) throw new Error(String(reponse.status))
    return reponse.json()
}

export function listerUniversites() {
    return fetch(`${BASE}/universities`).then(lireJson)
}

export function listerBlocages(universiteId) {
    return fetch(`${BASE}/universites/${universiteId}/blocages`).then(lireJson)
}