/*
 * Usage de l'IA : interface générée par l'IA (Claude) sur le modèle de la page Signalements (F7),
 * relue par Hélios LOTT.
 */

import { useEffect, useState } from 'react'
import { listerStagnants } from './suiviApi'
import { LIBELLES_SUIVI } from './statutsSuivi'
import './suivi.css'

function formaterAnciennete(heures) {
  const jours = Math.floor(heures / 24)
  return jours > 0 ? `${jours} j ${heures % 24} h` : `${heures} h`
}

/** Algorithme C : signalements qui n'avancent plus, du plus en retard au moins en retard. */
export default function SignalementsStagnants() {
  const [stagnants, setStagnants] = useState([])
  const [chargement, setChargement] = useState(true)
  const [erreur, setErreur] = useState('')
  const [version, setVersion] = useState(0)

  useEffect(() => {
    let actif = true
    listerStagnants()
      .then(resultat => {
        if (actif) {
          setStagnants(resultat)
          setErreur('')
        }
      })
      .catch(exception => actif && setErreur(exception.message))
      .finally(() => actif && setChargement(false))
    return () => {
      actif = false
    }
  }, [version])

  return (
    <section className="suivi-stagnants">
      <div className="suivi-entete">
        <h2>Signalements en stagnation</h2>
        <button type="button" className="suivi-bouton-secondaire" onClick={() => setVersion(v => v + 1)}>
          Actualiser
        </button>
      </div>
      <p className="suivi-aide">
        Un signalement stagne quand il n'a pas changé de statut depuis plus de 3 jours (signalé),
        5 jours (pris en charge) ou 10 jours (en traitement).
      </p>

      {chargement && <p className="suivi-message" role="status">Chargement…</p>}
      {erreur && <p className="suivi-message suivi-erreur" role="alert">{erreur}</p>}
      {!chargement && !erreur && stagnants.length === 0 && (
        <p className="suivi-message">Aucun signalement en stagnation.</p>
      )}

      {stagnants.length > 0 && (
        <table className="suivi-tableau">
          <thead>
            <tr>
              <th scope="col">Signalement</th>
              <th scope="col">Statut</th>
              <th scope="col">Sans changement depuis</th>
              <th scope="col">Retard</th>
            </tr>
          </thead>
          <tbody>
            {stagnants.map(s => (
              <tr key={s.signalementId}>
                <td>{s.titre} <span className="suivi-aide">n°{s.signalementId}</span></td>
                <td>{LIBELLES_SUIVI[s.statut]}</td>
                <td>{formaterAnciennete(s.ancienneteHeures)} (seuil {s.seuilJours} j)</td>
                <td><strong>× {s.retardRelatif.toLocaleString('fr-FR')}</strong></td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </section>
  )
}
