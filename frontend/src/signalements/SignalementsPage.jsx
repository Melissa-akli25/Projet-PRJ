import { useEffect, useState } from 'react'
import { listerSignalements } from './signalementsApi'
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

export default function SignalementsPage() {
  const [signalements, setSignalements] = useState([])
  const [chargement, setChargement] = useState(true)
  const [erreur, setErreur] = useState('')

  useEffect(() => {
    listerSignalements(ETUDIANT_ID_PROTOTYPE)
      .then(resultat => {
        if (!Array.isArray(resultat)) {
          throw new Error('La réponse reçue n’est pas une liste de signalements.')
        }
        setSignalements(resultat)
      })
      .catch(exception => {
        setErreur(exception.message || 'Impossible de charger les signalements.')
      })
      .finally(() => setChargement(false))
  }, [])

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

      {!chargement && !erreur && signalements.length > 0 && (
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
              </article>
            )
          })}
        </div>
      )}
    </main>
  )
}
