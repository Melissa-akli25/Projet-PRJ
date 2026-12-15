import { useEffect, useRef, useState } from 'react'
import {
  confirmerSignalement,
  creerSignalement,
  listerSignalements,
  publierBrouillon,
  retirerConfirmation,
} from './signalementsApi'
import './signalements.css'
import PanneauSuivi from './suivi/PanneauSuivi'
import SignalementsStagnants from './suivi/SignalementsStagnants'

// Le frontend ne dispose pas encore d'une identité de session.
const ETUDIANT_ID_PROTOTYPE = 1

const LIBELLES_STATUT = {
  BROUILLON: 'Brouillon',
  PUBLIE: 'Publié',
}

function formaterDate(date) {
  if (!date) {
    return 'Date indisponible'
  }

  const dateFormatee = new Date(date)
  return Number.isNaN(dateFormatee.getTime())
    ? date
    : dateFormatee.toLocaleString('fr-FR')
}

async function recupererSignalements() {
  const resultat = await listerSignalements(ETUDIANT_ID_PROTOTYPE)
  if (!Array.isArray(resultat)) {
    throw new Error('La réponse reçue n’est pas une liste de signalements.')
  }
  return resultat
}

export default function SignalementsPage() {
  const [signalements, setSignalements] = useState([])
  const [chargement, setChargement] = useState(true)
  const [erreur, setErreur] = useState('')
  const [titre, setTitre] = useState('')
  const [description, setDescription] = useState('')
  const [statutCreation, setStatutCreation] = useState('PUBLIE')
  const [creationEnCours, setCreationEnCours] = useState(false)
  const creationEnCoursRef = useRef(false)
  const [actionsEnCours, setActionsEnCours] = useState(() => new Map())
  const actionsEnCoursRef = useRef(new Set())
  const numeroRechargementRef = useRef(0)

  function lancerRechargement() {
    const numeroRequete = ++numeroRechargementRef.current
    return { numeroRequete, resultat: recupererSignalements() }
  }

  useEffect(() => {
    let actif = true
    const { numeroRequete, resultat } = lancerRechargement()

    resultat
      .then(signalementsRecuperes => {
        if (actif && numeroRequete === numeroRechargementRef.current) {
          setSignalements(signalementsRecuperes)
        }
      })
      .catch(exception => {
        if (actif && numeroRequete === numeroRechargementRef.current) {
          setErreur(exception.message || 'Impossible de charger les signalements.')
        }
      })
      .finally(() => {
        if (actif && numeroRequete === numeroRechargementRef.current) {
          setChargement(false)
        }
      })

    return () => {
      actif = false
      numeroRechargementRef.current += 1
    }
  }, [])

  async function soumettreCreation(evenement) {
    evenement.preventDefault()

    if (creationEnCoursRef.current) {
      return
    }

    const titreSaisi = titre.trim()
    const descriptionSaisie = description.trim()
    if (!titreSaisi || !descriptionSaisie) {
      setErreur('Le titre et la description sont obligatoires.')
      return
    }

    creationEnCoursRef.current = true
    setCreationEnCours(true)
    setErreur('')

    try {
      await creerSignalement({
        etudiantId: ETUDIANT_ID_PROTOTYPE,
        titre: titreSaisi,
        description: descriptionSaisie,
        statut: statutCreation,
      })
      setTitre('')
      setDescription('')

      const requeteListe = lancerRechargement()
      try {
        const listeActualisee = await requeteListe.resultat
        if (requeteListe.numeroRequete === numeroRechargementRef.current) {
          setSignalements(listeActualisee)
          setErreur('')
        }
      } catch (exception) {
        if (requeteListe.numeroRequete === numeroRechargementRef.current) {
          setErreur(`Le signalement a été créé, mais la liste n’a pas pu être actualisée : ${exception.message || 'erreur inconnue.'}`)
        }
      }
    } catch (exception) {
      setErreur(exception.message || 'Impossible de créer le signalement.')
    } finally {
      creationEnCoursRef.current = false
      setCreationEnCours(false)
    }
  }

  async function executerAction(signalementId, action) {
    if (actionsEnCoursRef.current.has(signalementId)) {
      return
    }

    actionsEnCoursRef.current.add(signalementId)
    setActionsEnCours(courantes => new Map(courantes).set(signalementId, action))
    setErreur('')

    try {
      if (action === 'publier') {
        const signalementPublie = await publierBrouillon(
          signalementId,
          ETUDIANT_ID_PROTOTYPE,
        )
        setSignalements(courantes => courantes.map(signalement => (
          signalement.id === signalementId ? signalementPublie : signalement
        )))
      } else if (action === 'confirmer') {
        await confirmerSignalement(signalementId, ETUDIANT_ID_PROTOTYPE)
      } else {
        await retirerConfirmation(signalementId, ETUDIANT_ID_PROTOTYPE)
      }

      const requeteListe = lancerRechargement()
      try {
        const listeActualisee = await requeteListe.resultat
        if (requeteListe.numeroRequete === numeroRechargementRef.current) {
          setSignalements(listeActualisee)
          setErreur('')
        }
      } catch (exception) {
        if (requeteListe.numeroRequete === numeroRechargementRef.current) {
          setErreur(`L’action a réussi, mais la liste n’a pas pu être actualisée : ${exception.message || 'erreur inconnue.'}`)
        }
      }
    } catch (exception) {
      setErreur(exception.message || 'Impossible d’effectuer cette action.')
    } finally {
      actionsEnCoursRef.current.delete(signalementId)
      setActionsEnCours(courantes => {
        const nouvelles = new Map(courantes)
        nouvelles.delete(signalementId)
        return nouvelles
      })
    }
  }

  return (
    <main className="signalements-page">
      <header className="hero signalements-entete">
        <h1>Signalez et partagez les difficultés rencontrées</h1>
        <p>
          Consultez les signalements des étudiants et confirmez les problèmes que vous rencontrez également.
        </p>
        <p className="signalements-identite">
          Mode prototype : étudiant n°{ETUDIANT_ID_PROTOTYPE}
        </p>
      </header>

      <section className="signalement-formulaire">
        <h2>Créer un signalement</h2>
        <form onSubmit={soumettreCreation}>
          <label htmlFor="signalement-titre">Titre</label>
          <input
            id="signalement-titre"
            type="text"
            value={titre}
            onChange={evenement => setTitre(evenement.target.value)}
            required
            disabled={creationEnCours}
          />

          <label htmlFor="signalement-description">Description</label>
          <textarea
            id="signalement-description"
            value={description}
            onChange={evenement => setDescription(evenement.target.value)}
            rows={5}
            required
            disabled={creationEnCours}
          />

          <fieldset className="signalement-choix-statut" disabled={creationEnCours}>
            <legend>Que souhaitez-vous faire ?</legend>
            <label>
              <input
                type="radio"
                name="statut-signalement"
                value="PUBLIE"
                checked={statutCreation === 'PUBLIE'}
                onChange={() => setStatutCreation('PUBLIE')}
              />
              Publier directement
            </label>
            <label>
              <input
                type="radio"
                name="statut-signalement"
                value="BROUILLON"
                checked={statutCreation === 'BROUILLON'}
                onChange={() => setStatutCreation('BROUILLON')}
              />
              Enregistrer comme brouillon
            </label>
          </fieldset>

          <button
            className="signalement-action"
            type="submit"
            disabled={creationEnCours}
          >
            {creationEnCours ? 'Envoi en cours…' : 'Créer le signalement'}
          </button>
        </form>
      </section>

      {/* F10 : signalements en stagnation */}
      <SignalementsStagnants />

      {chargement && (
        <p className="signalements-message" role="status">
          Chargement des signalements…
        </p>
      )}

      {!chargement && erreur && (
        <p className="signalements-message signalements-erreur" role="alert">
          {erreur}
        </p>
      )}

      {!chargement && !erreur && signalements.length === 0 && (
        <p className="signalements-message">
          Aucun signalement visible pour cet étudiant.
        </p>
      )}

      {!chargement && signalements.length > 0 && (
        <div className="signalements-liste">
          {signalements.map(signalement => {
            const estBrouillon = signalement.statut === 'BROUILLON'
            const estAuteurCourant = signalement.auteurEtudiantId === ETUDIANT_ID_PROTOTYPE
            const libelleStatut = LIBELLES_STATUT[signalement.statut] ?? signalement.statut
            const categorieAuteur = estBrouillon
              ? 'brouillon-courant'
              : estAuteurCourant
                ? 'publie-courant'
                : 'publie-autre'
            const libelleAuteur = estBrouillon
              ? 'Votre brouillon'
              : estAuteurCourant
                ? 'Publié par vous'
                : 'Publié par un autre étudiant'
            const actionEnCours = actionsEnCours.get(signalement.id)
            const actionConfirmation = signalement.confirmationActiveParEtudiant
              ? 'retirer'
              : 'confirmer'

            return (
              <article
                className={`signalement-carte ${estBrouillon ? 'signalement-carte--brouillon' : 'signalement-carte--publie'}`}
                key={signalement.id}
              >
                <div className="signalement-carte-entete">
                  <h2>{signalement.titre}</h2>
                  <div className="signalement-badges">
                    <span className={`signalement-statut ${estBrouillon ? 'signalement-statut--brouillon' : 'signalement-statut--publie'}`}>
                      {libelleStatut}
                    </span>
                    <span className={`signalement-auteur signalement-auteur--${categorieAuteur}`}>
                      {libelleAuteur}
                    </span>
                  </div>
                </div>

                <p className="signalement-description">{signalement.description}</p>

                <div className="signalement-informations">
                  <span>Créé le {formaterDate(signalement.dateCreation)}</span>
                  <span>
                    {signalement.nombreConfirmationsActives} confirmation
                    {signalement.nombreConfirmationsActives === 1 ? '' : 's'} active
                    {signalement.nombreConfirmationsActives === 1 ? '' : 's'}
                  </span>
                </div>

                {estBrouillon && estAuteurCourant && (
                  <div className="signalement-actions">
                    <button
                      className="signalement-action"
                      type="button"
                      disabled={actionsEnCours.has(signalement.id)}
                      onClick={() => executerAction(signalement.id, 'publier')}
                    >
                      {actionEnCours === 'publier'
                        ? 'Publication en cours…'
                        : 'Publier'}
                    </button>
                  </div>
                )}

                {/* F10 : suivi du traitement (actions réservées à l'auteur) */}
                {signalement.statut === 'PUBLIE' && (
                  <PanneauSuivi
                    signalementId={signalement.id}
                    etudiantId={ETUDIANT_ID_PROTOTYPE}
                    estAuteur={estAuteurCourant}
                  />
                )}

                {signalement.statut === 'PUBLIE' && !estAuteurCourant && (
                  <div className="signalement-actions">
                    <button
                      className={`signalement-action ${actionConfirmation === 'retirer' ? 'signalement-action--retrait' : ''}`}
                      type="button"
                      disabled={actionsEnCours.has(signalement.id)}
                      onClick={() => executerAction(signalement.id, actionConfirmation)}
                    >
                      {actionEnCours === 'confirmer'
                        ? 'Confirmation en cours…'
                        : actionEnCours === 'retirer'
                          ? 'Retrait en cours…'
                          : actionConfirmation === 'retirer'
                            ? 'Retirer ma confirmation'
                            : 'Confirmer'}
                    </button>
                  </div>
                )}
              </article>
            )
          })}
        </div>
      )}
    </main>
  )
}
