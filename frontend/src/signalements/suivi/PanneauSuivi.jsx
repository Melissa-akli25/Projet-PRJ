/*
 * Usage de l'IA : interface générée par l'IA (Claude) sur le modèle de la page Signalements (F7),
 * relue par Hélios LOTT.
 */

import { useState } from 'react'
import { changerStatutSuivi, consulterSuivi } from './suiviApi'
import {
  exigeMotif,
  formaterDuree,
  libelleAction,
  LIBELLES_SUIVI,
  TRANSITIONS_SUIVI,
} from './statutsSuivi'
import './suivi.css'

function formaterDate(date) {
  const valeur = new Date(date)
  return Number.isNaN(valeur.getTime()) ? date : valeur.toLocaleString('fr-FR')
}

/**
 * Suivi d'un signalement publié (F10) : badge de statut, indicateurs, chronologie,
 * et actions de changement de statut réservées à l'auteur.
 */
export default function PanneauSuivi({ signalementId, etudiantId, estAuteur }) {
  const [ouvert, setOuvert] = useState(false)
  const [suivi, setSuivi] = useState(null)
  const [chargement, setChargement] = useState(false)
  const [erreur, setErreur] = useState('')
  const [actionMotif, setActionMotif] = useState(null)
  const [motif, setMotif] = useState('')
  const [envoiEnCours, setEnvoiEnCours] = useState(false)

  async function basculer() {
    if (ouvert) {
      setOuvert(false)
      return
    }
    setOuvert(true)
    setChargement(true)
    setErreur('')
    try {
      setSuivi(await consulterSuivi(signalementId))
    } catch (exception) {
      setErreur(exception.message)
    } finally {
      setChargement(false)
    }
  }

  async function changer(cible, motifSaisi) {
    setEnvoiEnCours(true)
    setErreur('')
    try {
      setSuivi(await changerStatutSuivi(signalementId, etudiantId, cible, motifSaisi))
      setActionMotif(null)
      setMotif('')
    } catch (exception) {
      setErreur(exception.message)
    } finally {
      setEnvoiEnCours(false)
    }
  }

  function demanderAction(cible) {
    if (exigeMotif(suivi.statut, cible)) {
      setActionMotif(cible)
      setMotif('')
    } else {
      changer(cible, null)
    }
  }

  const indicateurs = suivi?.indicateurs
  const actions = suivi && estAuteur ? TRANSITIONS_SUIVI[suivi.statut] : []
  const longueurMotif = motif.trim().length

  return (
    <section className="suivi">
      <div className="suivi-entete">
        <button type="button" className="suivi-bouton-secondaire" onClick={basculer} aria-expanded={ouvert}>
          {ouvert ? 'Masquer le suivi' : 'Voir le suivi'}
        </button>
        {suivi && (
          <span className={`suivi-badge suivi-badge--${suivi.statut.toLowerCase()}`}>
            {LIBELLES_SUIVI[suivi.statut]}
          </span>
        )}
      </div>

      {ouvert && chargement && <p className="suivi-message" role="status">Chargement du suivi…</p>}
      {ouvert && erreur && <p className="suivi-message suivi-erreur" role="alert">{erreur}</p>}

      {ouvert && suivi && (
        <div className="suivi-contenu">
          <dl className="suivi-indicateurs">
            <div>
              <dt>Délai de prise en charge</dt>
              <dd>{formaterDuree(indicateurs.delaiPriseEnChargeSecondes)}</dd>
            </div>
            <div>
              <dt>Délai de résolution</dt>
              <dd>{formaterDuree(indicateurs.delaiResolutionSecondes)}</dd>
            </div>
            <div>
              <dt>Réouvertures</dt>
              <dd>{indicateurs.nombreReouvertures}</dd>
            </div>
          </dl>

          <ul className="suivi-temps">
            {Object.entries(LIBELLES_SUIVI)
              .filter(([statut]) => indicateurs.secondesParStatut[statut] > 0)
              .map(([statut, libelle]) => (
                <li key={statut}>{libelle} : {formaterDuree(indicateurs.secondesParStatut[statut])}</li>
              ))}
          </ul>

          <ol className="suivi-chronologie">
            {suivi.historique.map(entree => (
              <li key={entree.id}>
                <span className="suivi-date">{formaterDate(entree.date)}</span>
                {entree.ancienStatut
                  ? `${LIBELLES_SUIVI[entree.ancienStatut]} → ${LIBELLES_SUIVI[entree.nouveauStatut]}`
                  : 'Signalement publié'}
                {entree.motif && <em className="suivi-motif"> « {entree.motif} »</em>}
              </li>
            ))}
          </ol>

          {actions.length > 0 && !actionMotif && (
            <div className="suivi-actions">
              {actions.map(cible => (
                <button
                  key={cible}
                  type="button"
                  className={cible === 'REJETE' ? 'suivi-bouton-secondaire' : 'suivi-bouton'}
                  disabled={envoiEnCours}
                  onClick={() => demanderAction(cible)}
                >
                  {libelleAction(suivi.statut, cible)}
                </button>
              ))}
            </div>
          )}

          {actionMotif && (
            <form
              className="suivi-formulaire-motif"
              onSubmit={evenement => {
                evenement.preventDefault()
                changer(actionMotif, motif)
              }}
            >
              <label htmlFor={`motif-${signalementId}`}>
                Motif ({libelleAction(suivi.statut, actionMotif).toLowerCase()}), 10 à 500 caractères
              </label>
              <textarea
                id={`motif-${signalementId}`}
                value={motif}
                onChange={evenement => setMotif(evenement.target.value)}
                maxLength={500}
                rows={3}
              />
              <div className="suivi-actions">
                <button type="submit" className="suivi-bouton" disabled={envoiEnCours || longueurMotif < 10}>
                  Valider
                </button>
                <button type="button" className="suivi-bouton-secondaire" onClick={() => setActionMotif(null)}>
                  Annuler
                </button>
              </div>
            </form>
          )}
        </div>
      )}
    </section>
  )
}
