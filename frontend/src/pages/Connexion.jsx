import { useState } from 'react'
import './Connexion.css'

function Connexion({ onInscription, onConnexionReussie }) {
  const [email, setEmail] = useState('')
  const [motDePasse, setMotDePasse] = useState('')
  const [erreur, setErreur] = useState('')
  const [chargement, setChargement] = useState(false)

  async function connecter(event) {
    event.preventDefault()
    setErreur('')
    setChargement(true)

    try {
      const response = await fetch('/api/auth/connexion', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json'
        },
        body: JSON.stringify({ email, motDePasse })
      })

      const data = await response.json()

      if (!response.ok) {
        throw new Error(data.message || data)
      }

      onConnexionReussie(data)

    } catch (error) {
      setErreur(error.message || 'Impossible de se connecter.')
    } finally {
      setChargement(false)
    }
  }

  return (
    <div className="connexion-page">
      <div className="connexion-card">
        <h1>Bienvenue sur MiageConnect</h1>
        <p>Connectez-vous à votre compte étudiant</p>

        <form onSubmit={connecter}>
          <label>Adresse email</label>
          <input
            type="email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            placeholder="exemple@email.com"
            required
          />

          <label>Mot de passe</label>
          <input
            type="password"
            value={motDePasse}
            onChange={(e) => setMotDePasse(e.target.value)}
            placeholder="Votre mot de passe"
            required
          />

          {erreur && <p className="erreur-message">{erreur}</p>}

          <button type="submit" disabled={chargement}>
            {chargement ? 'Connexion...' : 'Se connecter'}
          </button>
        </form>

        <div className="connexion-footer">
          Vous n'avez pas encore de compte ?
          <button type="button" onClick={onInscription}>
            Créer un compte
          </button>
        </div>
      </div>
    </div>
  )
}

export default Connexion