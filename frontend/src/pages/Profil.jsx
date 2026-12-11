
import { useEffect, useState } from 'react'
import './Profil.css'

function Profil({ etudiantId }) {
  const [profil, setProfil] = useState({
    prenom: '',
    nom: '',
    email: '',
    presentation: '',
    formationId: ''
  })

  const [formations, setFormations] = useState([])
  const [chargement, setChargement] = useState(true)
  const [enregistrement, setEnregistrement] = useState(false)
  const [message, setMessage] = useState('')
  const [erreur, setErreur] = useState('')

  const [motDePasse, setMotDePasse] = useState({
    ancienMotDePasse: '',
    nouveauMotDePasse: '',
    confirmationMotDePasse: ''
  })

  const [enregistrementMotDePasse, setEnregistrementMotDePasse] = useState(false)
  const [messageMotDePasse, setMessageMotDePasse] = useState('')
  const [erreurMotDePasse, setErreurMotDePasse] = useState('')

  useEffect(() => {
    async function chargerProfil() {
      try {
        const [profilResponse, formationsResponse] = await Promise.all([
          fetch(`/api/profil/${etudiantId}`),
          fetch('/api/formations')
        ])

        if (!profilResponse.ok || !formationsResponse.ok) {
          throw new Error('Impossible de charger les informations.')
        }

        const profilData = await profilResponse.json()
        const formationsData = await formationsResponse.json()

        setProfil({
          prenom: profilData.prenom ?? '',
          nom: profilData.nom ?? '',
          email: profilData.email ?? '',
          presentation: profilData.presentation ?? '',
          formationId: profilData.formationId ?? ''
        })

        setFormations(formationsData)
      } catch (error) {
        setErreur(error.message)
      } finally {
        setChargement(false)
      }
    }

    chargerProfil()
  }, [etudiantId])

  function modifierChamp(event) {
    const { name, value } = event.target

    setProfil(previous => ({
      ...previous,
      [name]: value
    }))
  }

  function modifierMotDePasse(event) {
    const { name, value } = event.target

    setMotDePasse(previous => ({
      ...previous,
      [name]: value
    }))
  }

  async function enregistrerProfil(event) {
    event.preventDefault()

    setMessage('')
    setErreur('')
    setEnregistrement(true)

    try {
      const response = await fetch(`/api/profil/${etudiantId}`, {
        method: 'PUT',
        headers: {
          'Content-Type': 'application/json'
        },
        body: JSON.stringify({
          ...profil,
          formationId: Number(profil.formationId)
        })
      })

      const data = await response.json()

      if (!response.ok) {
        throw new Error(data.message || data)
      }

      setProfil({
        prenom: data.prenom,
        nom: data.nom,
        email: data.email,
        presentation: data.presentation ?? '',
        formationId: data.formationId
      })

      setMessage('Votre profil a été mis à jour avec succès.')
    } catch (error) {
      setErreur(error.message || 'Erreur lors de la modification.')
    } finally {
      setEnregistrement(false)
    }
  }

  async function enregistrerMotDePasse(event) {
    event.preventDefault()

    setMessageMotDePasse('')
    setErreurMotDePasse('')

    if (motDePasse.nouveauMotDePasse.length < 8) {
      setErreurMotDePasse(
        'Le nouveau mot de passe doit contenir au moins 8 caractères.'
      )
      return
    }

    if (motDePasse.nouveauMotDePasse !== motDePasse.confirmationMotDePasse) {
      setErreurMotDePasse('Les deux nouveaux mots de passe ne correspondent pas.')
      return
    }

    setEnregistrementMotDePasse(true)

    try {
      const response = await fetch(
        `/api/profil/${etudiantId}/mot-de-passe`,
        {
          method: 'PUT',
          headers: {
            'Content-Type': 'application/json'
          },
          body: JSON.stringify(motDePasse)
        }
      )

      const data = await response.json()

      if (!response.ok) {
        throw new Error(data.message || data)
      }

      setMessageMotDePasse(data.message)

      setMotDePasse({
        ancienMotDePasse: '',
        nouveauMotDePasse: '',
        confirmationMotDePasse: ''
      })
    } catch (error) {
      setErreurMotDePasse(
        error.message || 'Erreur lors du changement de mot de passe.'
      )
    } finally {
      setEnregistrementMotDePasse(false)
    }
  }

  if (chargement) {
    return <p>Chargement de votre profil...</p>
  }

  return (
    <div className="profil-page">

      <div className="profil-introduction">
        <span className="feature-label">ESPACE PERSONNEL</span>
        <h1>Mon profil</h1>
        <p>
          Consultez et modifiez vos informations personnelles
          et votre parcours universitaire.
        </p>
      </div>

      {/* Informations personnelles */}
      <form className="profil-form" onSubmit={enregistrerProfil}>

        <div className="profil-avatar">
          {profil.prenom.charAt(0).toUpperCase()}
        </div>

        <h2>Informations personnelles</h2>

        {message && (
          <div className="profil-message">{message}</div>
        )}

        {erreur && (
          <div className="profil-erreur">{erreur}</div>
        )}

        <div className="profil-fields">

          <div className="profil-field">
            <label>Prénom</label>
            <input
              type="text"
              name="prenom"
              value={profil.prenom}
              onChange={modifierChamp}
              required
            />
          </div>

          <div className="profil-field">
            <label>Nom</label>
            <input
              type="text"
              name="nom"
              value={profil.nom}
              onChange={modifierChamp}
              required
            />
          </div>

          <div className="profil-field">
            <label>Adresse email</label>
            <input
              type="email"
              name="email"
              value={profil.email}
              onChange={modifierChamp}
              required
            />
          </div>

          <div className="profil-field">
            <label>Formation</label>
            <select
              name="formationId"
              value={profil.formationId}
              onChange={modifierChamp}
              required
            >
              <option value="">Choisir une formation</option>

              {formations.map(formation => (
                <option key={formation.id} value={formation.id}>
                  {formation.nom} - {formation.universite}
                </option>
              ))}
            </select>
          </div>

          <div className="profil-field profil-field-full">
            <label>Présentation</label>
            <textarea
              name="presentation"
              value={profil.presentation}
              onChange={modifierChamp}
              placeholder="Présentez-vous aux autres étudiants..."
              rows="5"
            />
          </div>

        </div>

        <button
          type="submit"
          className="profil-save-button"
          disabled={enregistrement}
        >
          {enregistrement
            ? 'Enregistrement...'
            : 'Enregistrer les modifications'}
        </button>

      </form>

      {/* Sécurité : changement du mot de passe */}
      <form
        className="profil-form profil-security-form"
        onSubmit={enregistrerMotDePasse}
      >

        <h2>Sécurité</h2>
        <p>Modifiez votre mot de passe pour sécuriser votre compte.</p>

        {messageMotDePasse && (
          <div className="profil-message">{messageMotDePasse}</div>
        )}

        {erreurMotDePasse && (
          <div className="profil-erreur">{erreurMotDePasse}</div>
        )}

        <div className="profil-fields">

          <div className="profil-field profil-field-full">
            <label>Mot de passe actuel</label>
            <input
              type="password"
              name="ancienMotDePasse"
              value={motDePasse.ancienMotDePasse}
              onChange={modifierMotDePasse}
              autoComplete="current-password"
              required
            />
          </div>

          <div className="profil-field">
            <label>Nouveau mot de passe</label>
            <input
              type="password"
              name="nouveauMotDePasse"
              value={motDePasse.nouveauMotDePasse}
              onChange={modifierMotDePasse}
              minLength="8"
              autoComplete="new-password"
              required
            />
          </div>

          <div className="profil-field">
            <label>Confirmer le nouveau mot de passe</label>
            <input
              type="password"
              name="confirmationMotDePasse"
              value={motDePasse.confirmationMotDePasse}
              onChange={modifierMotDePasse}
              minLength="8"
              autoComplete="new-password"
              required
            />
          </div>

        </div>

        <button
          type="submit"
          className="profil-save-button"
          disabled={enregistrementMotDePasse}
        >
          {enregistrementMotDePasse
            ? 'Modification en cours...'
            : 'Modifier mon mot de passe'}
        </button>

      </form>

    </div>
  )
}

export default Profil
