
import { useEffect, useState } from 'react'
import './App.css'
import EquivalencePage from './equivalence/EquivalencePage'
import EspaceTravail from './pages/EspaceTravail'
import SignalementsPage from './signalements/SignalementsPage'

function App() {
  const [page, setPage] = useState('matching')

  const [etudiants, setEtudiants] = useState([])
  const [chargement, setChargement] = useState(true)
  const [erreur, setErreur] = useState('')
  const [recherche, setRecherche] = useState('')
  const [profilSelectionne, setProfilSelectionne] = useState(null)

  useEffect(() => {
    fetch('/api/v1/matching/1')
      .then(response => {
        if (!response.ok) throw new Error()
        return response.json()
      })
      .then(data => setEtudiants(data))
      .catch(() => setErreur('Impossible de charger les étudiants.'))
      .finally(() => setChargement(false))
  }, [])

  const etudiantsFiltres = etudiants.filter(item => {
    const e = item.candidat
    const texte = recherche.toLowerCase()

    return (
      `${e.prenom} ${e.nom}`.toLowerCase().includes(texte) ||
      e.universite.toLowerCase().includes(texte) ||
      e.formation.toLowerCase().includes(texte)
    )
  })

  return (
    <div className="app">
      <header className="navbar">
        <h2>StudentConnect</h2>

        <nav className="navbar-links" aria-label="Navigation principale">
          <button className={page === 'matching' ? 'navbar-link active' : 'navbar-link'} aria-current={page === 'matching' ? 'page' : undefined} onClick={() => setPage('matching')}>
            Matching
          </button>

          <button className={page === 'equivalences' ? 'navbar-link active' : 'navbar-link'} aria-current={page === 'equivalences' ? 'page' : undefined} onClick={() => setPage('equivalences')}>
            Équivalences
          </button>

          <button className={page === 'espaces' ? 'navbar-link active' : 'navbar-link'} aria-current={page === 'espaces' ? 'page' : undefined} onClick={() => setPage('espaces')}>
            Espaces de travail
          </button>

          <button className={page === 'signalements' ? 'navbar-link active' : 'navbar-link'} aria-current={page === 'signalements' ? 'page' : undefined} onClick={() => setPage('signalements')}>
            Signalements
          </button>
        </nav>
      </header>

      {page === 'matching' && (
        <main className="container">
          <section className="hero">
            <h1>Trouvez vos futurs partenaires d'étude</h1>
            <p>Connectez-vous avec des étudiants d'autres universités.</p>
          </section>

          <h2 className="section-title">Vos meilleurs matchs</h2>

          <input
            className="search-input"
            type="text"
            placeholder="Rechercher par nom, université ou formation..."
            value={recherche}
            onChange={e => setRecherche(e.target.value)}
          />

          {chargement && <p>Chargement des profils...</p>}
          {erreur && <p>{erreur}</p>}

          {!chargement && !erreur && etudiantsFiltres.length === 0 && (
            <p className="no-results">Aucun étudiant trouvé.</p>
          )}

          <div className="students-grid">
            {etudiantsFiltres.map(item => {
              const etudiant = item.candidat

              return (
                <article className="student-card" key={etudiant.id}>
                  <div className="card-top">
                    <div className="avatar">
                      {etudiant.prenom?.charAt(0)}
                    </div>

                    <div>
                      <h3>{etudiant.prenom} {etudiant.nom}</h3>
                      <p>{etudiant.formation} · {etudiant.niveau}</p>
                    </div>
                  </div>

                  <div className="university">
                    🎓 {etudiant.universite}
                    <span>{etudiant.ville}</span>
                  </div>

                  <p className="presentation">
                    {etudiant.presentation}
                  </p>

                  <div className="score-label">
                    <span>Compatibilité</span>
                    <strong>{etudiant.score}%</strong>
                  </div>

                  <div className="progress">
                    <div style={{ width: `${etudiant.score}%` }} />
                  </div>

                  <button
                    className="contact-button"
                    onClick={() => setProfilSelectionne(etudiant)}
                  >
                    Voir le profil
                  </button>
                </article>
              )
            })}
          </div>
        </main>
      )}

      {page === 'matching' && profilSelectionne && (
        <div
          className="modal-overlay"
          onClick={() => setProfilSelectionne(null)}
        >
          <div
            className="profile-modal"
            onClick={event => event.stopPropagation()}
          >
            <button
              className="close-button"
              onClick={() => setProfilSelectionne(null)}
            >
              ×
            </button>

            <div className="profile-avatar">
              {profilSelectionne.prenom?.charAt(0)}
            </div>

            <h2>
              {profilSelectionne.prenom} {profilSelectionne.nom}
            </h2>

            <p className="profile-subtitle">
              {profilSelectionne.formation} · {profilSelectionne.niveau}
            </p>

            <div className="profile-details">
              <p><strong>Université :</strong> {profilSelectionne.universite}</p>
              <p><strong>Ville :</strong> {profilSelectionne.ville}</p>
              <p><strong>Présentation :</strong></p>
              <p>{profilSelectionne.presentation || 'Aucune présentation disponible.'}</p>
            </div>

            <div className="profile-score">
              Compatibilité : <strong>{profilSelectionne.score}%</strong>
            </div>

            <button
              className="contact-button"
              onClick={() => setProfilSelectionne(null)}
            >
              Fermer le profil
            </button>
          </div>
        </div>
      )}

      {page === 'equivalences' && <EquivalencePage />}
      {page === 'espaces' && <EspaceTravail />}
      {page === 'signalements' && <SignalementsPage />}
    </div>
  )
}

export default App
