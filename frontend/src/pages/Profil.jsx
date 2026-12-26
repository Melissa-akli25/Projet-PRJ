import { useEffect, useState } from 'react'
import './Profil.css'

const profilInitial = {
  prenom: '',
  nom: '',
  email: '',
  presentation: '',
  formationId: '',
  ville: '',
  region: '',
  modeTravail: '',
  objectifsMatching: ''
}

async function lireReponse(response) {
  const texte = await response.text()
  if (!texte) return {}
  try {
    return JSON.parse(texte)
  } catch {
    return { message: texte }
  }
}

function Profil({ etudiantId }) {
  const [profil, setProfil] = useState(profilInitial)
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
    let actif = true

    async function chargerProfil() {
      setChargement(true)
      setErreur('')
      try {
        const [profilResponse, formationsResponse] = await Promise.all([
          fetch(`/api/profil/${etudiantId}`),
          fetch('/api/formations')
        ])
        const [profilData, formationsData] = await Promise.all([
          lireReponse(profilResponse),
          lireReponse(formationsResponse)
        ])

        if (!profilResponse.ok) {
          throw new Error(profilData.message || 'Impossible de charger votre profil.')
        }
        if (!formationsResponse.ok) {
          throw new Error(formationsData.message || 'Impossible de charger les formations.')
        }

        if (actif) {
          setProfil({
            prenom: profilData.prenom ?? '',
            nom: profilData.nom ?? '',
            email: profilData.email ?? '',
            presentation: profilData.presentation ?? '',
            formationId: profilData.formationId ?? '',
            ville: profilData.ville ?? '',
            region: profilData.region ?? '',
            modeTravail: profilData.modeTravail ?? '',
            objectifsMatching: profilData.objectifsMatching ?? ''
          })
          setFormations(Array.isArray(formationsData) ? formationsData : [])
        }
      } catch (error) {
        if (actif) setErreur(error.message || 'Erreur lors du chargement du profil.')
      } finally {
        if (actif) setChargement(false)
      }
    }

    if (etudiantId) chargerProfil()
    else {
      setErreur('Aucun étudiant connecté.')
      setChargement(false)
    }

    return () => { actif = false }
  }, [etudiantId])

  function modifierChamp(event) {
    const { name, value } = event.target
    setProfil(previous => ({ ...previous, [name]: value }))
  }

  function modifierMotDePasse(event) {
    const { name, value } = event.target
    setMotDePasse(previous => ({ ...previous, [name]: value }))
  }

  async function enregistrerProfil(event) {
    event.preventDefault()
    setMessage('')
    setErreur('')

    if (!profil.formationId) {
      setErreur('Veuillez sélectionner une formation.')
      return
    }

    setEnregistrement(true)
    try {
      const response = await fetch(`/api/profil/${etudiantId}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          ...profil,
          formationId: Number(profil.formationId)
        })
      })
      const data = await lireReponse(response)
      if (!response.ok) throw new Error(data.message || 'Erreur lors de la modification du profil.')

      setProfil({
        prenom: data.prenom ?? '',
        nom: data.nom ?? '',
        email: data.email ?? '',
        presentation: data.presentation ?? '',
        formationId: data.formationId ?? '',
        ville: data.ville ?? '',
        region: data.region ?? '',
        modeTravail: data.modeTravail ?? '',
        objectifsMatching: data.objectifsMatching ?? ''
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
      setErreurMotDePasse('Le nouveau mot de passe doit contenir au moins 8 caractères.')
      return
    }
    if (motDePasse.nouveauMotDePasse !== motDePasse.confirmationMotDePasse) {
      setErreurMotDePasse('Les deux nouveaux mots de passe ne correspondent pas.')
      return
    }

    setEnregistrementMotDePasse(true)
    try {
      const response = await fetch(`/api/profil/${etudiantId}/mot-de-passe`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(motDePasse)
      })
      const data = await lireReponse(response)
      if (!response.ok) throw new Error(data.message || 'Erreur lors du changement de mot de passe.')

      setMessageMotDePasse(data.message || 'Votre mot de passe a été modifié.')
      setMotDePasse({ ancienMotDePasse: '', nouveauMotDePasse: '', confirmationMotDePasse: '' })
    } catch (error) {
      setErreurMotDePasse(error.message || 'Erreur lors du changement de mot de passe.')
    } finally {
      setEnregistrementMotDePasse(false)
    }
  }

  if (chargement) return <p>Chargement de votre profil...</p>

  return (
    <div className="profil-page">
      <div className="profil-introduction">
        <span className="feature-label">ESPACE PERSONNEL</span>
        <h1>Mon profil</h1>
        <p>Consultez et modifiez vos informations personnelles et vos préférences de matching.</p>
      </div>

      <form className="profil-form" onSubmit={enregistrerProfil}>
        <div className="profil-avatar">{profil.prenom.charAt(0).toUpperCase()}</div>
        <h2>Informations personnelles</h2>

        {message && <div className="profil-message">{message}</div>}
        {erreur && <div className="profil-erreur">{erreur}</div>}

        <div className="profil-fields">
          <div className="profil-field">
            <label htmlFor="prenom">Prénom</label>
            <input id="prenom" name="prenom" value={profil.prenom} onChange={modifierChamp} required />
          </div>
          <div className="profil-field">
            <label htmlFor="nom">Nom</label>
            <input id="nom" name="nom" value={profil.nom} onChange={modifierChamp} required />
          </div>
          <div className="profil-field">
            <label htmlFor="email">Adresse email</label>
            <input id="email" type="email" name="email" value={profil.email} onChange={modifierChamp} required />
          </div>
          <div className="profil-field">
            <label htmlFor="formationId">Formation</label>
            <select id="formationId" name="formationId" value={profil.formationId} onChange={modifierChamp} required>
              <option value="">Choisir une formation</option>
              {formations.map(formation => (
                <option key={formation.id} value={formation.id}>
                  {formation.nom}{formation.universite ? ` - ${formation.universite}` : ''}
                </option>
              ))}
            </select>
          </div>
          <div className="profil-field">
            <label htmlFor="ville">Ville</label>
            <input id="ville" name="ville" value={profil.ville} onChange={modifierChamp} placeholder="Ex. Paris" />
          </div>
          <div className="profil-field">
            <label htmlFor="region">Région</label>
            <input id="region" name="region" value={profil.region} onChange={modifierChamp} placeholder="Ex. Île-de-France" />
          </div>
          <div className="profil-field profil-field-full">
            <label htmlFor="presentation">Présentation</label>
            <textarea id="presentation" name="presentation" value={profil.presentation} onChange={modifierChamp} placeholder="Présentez-vous aux autres étudiants..." rows="4" />
          </div>
        </div>

        <section className="profil-preferences">
          <h2>Préférences de matching</h2>
          <p>Ces informations permettront de mieux orienter les propositions de collaboration.</p>
          <div className="profil-fields">
            <div className="profil-field profil-field-full">
              <label htmlFor="modeTravail">Mode de travail souhaité</label>
              <select id="modeTravail" name="modeTravail" value={profil.modeTravail} onChange={modifierChamp}>
                <option value="">Non renseigné</option>
                <option value="PRESENTIEL">Présentiel</option>
                <option value="DISTANCIEL">À distance</option>
                <option value="HYBRIDE">Hybride</option>
                <option value="INDIFFERENT">Sans préférence</option>
              </select>
            </div>
            <div className="profil-field profil-field-full">
              <label htmlFor="objectifsMatching">Mes objectifs de collaboration</label>
              <textarea id="objectifsMatching" name="objectifsMatching" value={profil.objectifsMatching} onChange={modifierChamp} placeholder="Ex. trouver un partenaire de projet, réviser en groupe, progresser en développement web..." rows="4" />
              <small>Décrivez ce que vous recherchez chez les autres étudiants.</small>
            </div>
          </div>
        </section>

        <button type="submit" className="profil-save-button" disabled={enregistrement}>
          {enregistrement ? 'Enregistrement...' : 'Enregistrer les modifications'}
        </button>
      </form>

      <form className="profil-form profil-security-form" onSubmit={enregistrerMotDePasse}>
        <h2>Sécurité</h2>
        <p>Modifiez votre mot de passe pour sécuriser votre compte.</p>
        {messageMotDePasse && <div className="profil-message">{messageMotDePasse}</div>}
        {erreurMotDePasse && <div className="profil-erreur">{erreurMotDePasse}</div>}
        <div className="profil-fields">
          <div className="profil-field profil-field-full">
            <label htmlFor="ancienMotDePasse">Mot de passe actuel</label>
            <input id="ancienMotDePasse" type="password" name="ancienMotDePasse" value={motDePasse.ancienMotDePasse} onChange={modifierMotDePasse} autoComplete="current-password" required />
          </div>
          <div className="profil-field">
            <label htmlFor="nouveauMotDePasse">Nouveau mot de passe</label>
            <input id="nouveauMotDePasse" type="password" name="nouveauMotDePasse" value={motDePasse.nouveauMotDePasse} onChange={modifierMotDePasse} minLength="8" autoComplete="new-password" required />
          </div>
          <div className="profil-field">
            <label htmlFor="confirmationMotDePasse">Confirmer le nouveau mot de passe</label>
            <input id="confirmationMotDePasse" type="password" name="confirmationMotDePasse" value={motDePasse.confirmationMotDePasse} onChange={modifierMotDePasse} minLength="8" autoComplete="new-password" required />
          </div>
        </div>
        <button type="submit" className="profil-save-button" disabled={enregistrementMotDePasse}>
          {enregistrementMotDePasse ? 'Modification en cours...' : 'Modifier mon mot de passe'}
        </button>
      </form>
    </div>
  )
}

export default Profil
