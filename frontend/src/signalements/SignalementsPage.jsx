import { useEffect, useRef, useState } from 'react'
import { listerSignalements, publierBrouillon } from './signalementsApi'
import './signalements.css'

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
  const [publicationsEnCours, setPublicationsEnCours] = useState(() => new Set())
  const publicationsEnCoursRef = useRef(new Set())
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

  async function publier(signalementId) {
    if (publicationsEnCoursRef.current.has(signalementId)) {
      return
    }

    publicationsEnCoursRef.current.add(signalementId)
    setPublicationsEnCours(courantes => new Set(courantes).add(signalementId))
    setErreur('')

    try {
      const signalementPublie = await publierBrouillon(
        signalementId,
        ETUDIANT_ID_PROTOTYPE,
      )
      setSignalements(courantes => courantes.map(signalement => (
        signalement.id === signalementId ? signalementPublie : signalement
      )))

      const requeteListe = lancerRechargement()
      try {
        const listeActualisee = await requeteListe.resultat
        if (requeteListe.numeroRequete === numeroRechargementRef.current) {
          setSignalements(listeActualisee)
          setErreur('')
        }
      } catch (exception) {
        if (requeteListe.numeroRequete === numeroRechargementRef.current) {
          setErreur(`Le brouillon a été publié, mais la liste n’a pas pu être actualisée : ${exception.message || 'erreur inconnue.'}`)
        }
      }
    } catch (exception) {
      setErreur(exception.message || 'Impossible de publier ce brouillon.')
    } finally {
      publicationsEnCoursRef.current.delete(signalementId)
      setPublicationsEnCours(courantes => {
        const nouvelles = new Set(courantes)
        nouvelles.delete(signalementId)
        return nouvelles
      })
    }
  }

  return (
    <main className="signalements-page">
      <header className="signalements-entete">
        <h1>Signalements</h1>
        <p>Consultez les signalements publiés et vos brouillons.</p>
        <p className="signalements-identite">
          Mode prototype : étudiant n°{ETUDIANT_ID_PROTOTYPE}
        </p>
      </header>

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
                      className="signalement-publier"
                      type="button"
                      disabled={publicationsEnCours.has(signalement.id)}
                      onClick={() => publier(signalement.id)}
                    >
                      {publicationsEnCours.has(signalement.id)
                        ? 'Publication en cours…'
                        : 'Publier'}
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
