import { useEffect, useState } from 'react'
import './Inscription.css'

function Inscription({ onConnexion }) {
  const [formations, setFormations] = useState([])
  const [message, setMessage] = useState('')
  const [erreur, setErreur] = useState('')
  const [chargement, setChargement] = useState(false)

  const [formulaire, setFormulaire] = useState({
    prenom: '',
    nom: '',
    email: '',
    motDePasse: '',
    formationId: ''
  })

  useEffect(() => {
    fetch('/api/formations')
      .then(response => {
        if (!response.ok) throw new Error()
        return response.json()
      })
      .then(data => setFormations(data))
      .catch(() => setErreur('Impossible de charger les formations.'))
  }, [])

  function modifierChamp(event) {
    setFormulaire({
      ...formulaire,
      [event.target.name]: event.target.value
    })
  }

  async function inscrire(event) {
    event.preventDefault()
    setErreur('')
    setMessage('')
    setChargement(true)

    try {
      const response = await fetch('/api/auth/inscription', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json'
        },
        body: JSON.stringify({
          ...formulaire,
          formationId: Number(formulaire.formationId)
        })
      })

      if (!response.ok) {
        const texte = await response.text()
        throw new Error(texte || 'Erreur lors de l’inscription.')
      }

      setMessage('Votre compte a été créé avec succès !')

      setFormulaire({
        prenom: '',
        nom: '',
        email: '',
        motDePasse: '',
        formationId: ''
      })

    } catch (error) {
      setErreur(error.message)
    } finally {
      setChargement(false)
    }
  }

  return (
    <div className="inscription-page">
      <div className="inscription-card">

        <h1>Créer un compte</h1>
        <p>Rejoignez la communauté StudentConnect.</p>

        {erreur && <p className="inscription-error">{erreur}</p>}
        {message && <p className="inscription-success">{message}</p>}

        <form onSubmit={inscrire}>

          <label>Prénom</label>
          <input
            type="text"
            name="prenom"
            value={formulaire.prenom}
            onChange={modifierChamp}
            required
          />

          <label>Nom</label>
          <input
            type="text"
            name="nom"
            value={formulaire.nom}
            onChange={modifierChamp}
            required
          />

          <label>Adresse email</label>
          <input
            type="email"
            name="email"
            value={formulaire.email}
            onChange={modifierChamp}
            required
          />

          <label>Mot de passe</label>
          <input
            type="password"
            name="motDePasse"
            value={formulaire.motDePasse}
            onChange={modifierChamp}
            minLength="8"
            required
          />

          <label>Formation</label>
          <select
            name="formationId"
            value={formulaire.formationId}
            onChange={modifierChamp}
            required
          >
            <option value="">Choisir une formation</option>

            {formations.map(formation => (
              <option key={formation.id} value={formation.id}>
                {formation.nom} - {formation.niveau} - {formation.universite}
              </option>
            ))}
          </select>

          <button type="submit" disabled={chargement}>
            {chargement ? 'Inscription...' : 'Créer mon compte'}
          </button>

        </form>

        <div className="inscription-footer">
          Vous avez déjà un compte ?
          <button type="button" onClick={onConnexion}>
            Se connecter
          </button>
        </div>

      </div>
    </div>
  )
}

export default Inscription