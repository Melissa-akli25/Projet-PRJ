const API_URL = `${import.meta.env.VITE_API_URL ?? 'http://localhost:8080'}/api/v1/ressources`;

function entetes(utilisateur) {
  return {
    'Content-Type': 'application/json',
    'X-Utilisateur-Type': utilisateur.type,
    'X-Utilisateur-Id': String(utilisateur.id),
  };
}

async function envoyer(url, options) {
  const reponse = await fetch(url, options);
  const corps = await reponse.json().catch(() => null);
  if (!reponse.ok) {
    throw new Error(corps?.detail ?? `Erreur ${reponse.status}`);
  }
  return corps;
}

export function listerRessources(utilisateur) {
  return envoyer(API_URL, { headers: entetes(utilisateur) });
}

export function listerEnAttente(utilisateur) {
  return envoyer(`${API_URL}/en-attente`, { headers: entetes(utilisateur) });
}

export function creerRessource(utilisateur, ressource) {
  return envoyer(API_URL, {
    method: 'POST',
    headers: entetes(utilisateur),
    body: JSON.stringify(ressource),
  });
}

export function validerRessource(utilisateur, id, acceptee) {
  return envoyer(`${API_URL}/${id}/validation`, {
    method: 'PATCH',
    headers: entetes(utilisateur),
    body: JSON.stringify({ acceptee }),
  });
}
