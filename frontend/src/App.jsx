import { useEffect, useState } from 'react'
import './App.css'
import EquivalencePage from './equivalence/EquivalencePage'
import EspaceTravail from './pages/EspaceTravail'
import RessourcesPage from './ressources/RessourcesPage'

const pages = [
  { id: 'matching', label: 'Matching' },
  { id: 'espaces', label: 'Espaces de travail' },
  { id: 'ressources', label: 'Ressources' }
]

function Navigation({ pageActive, onNaviguer }) {
  return (
    <nav className="app-navigation" aria-label="Navigation principale">
      {pages.map(page => (
        <button
          key={page.id}
          type="button"
          className={`app-navigation-link${pageActive === page.id ? ' active' : ''}`}
          aria-current={pageActive === page.id ? 'page' : undefined}
          onClick={() => onNaviguer(page.id)}
        >
          {page.label}
        </button>
      ))}
    </nav>
  )
}

function MatchingPage({
  etudiantsFiltres,
  chargement,
  erreur,
  recherche,
  onRechercheChange,
  onProfilSelectionne
}) {
  return (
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
        onChange={event => onRechercheChange(event.target.value)}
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
                type="button"
                onClick={() => onProfilSelectionne(etudiant)}
              >
                Voir le profil
              </button>
            </article>
          )
        })}
      </div>

      <EquivalencePage />
    </main>
  )
}

function ProfilModal({ profil, onFermer }) {
  if (!profil) return null

  return (
    <div className="modal-overlay" onClick={onFermer}>
      <div
        className="profile-modal"
        onClick={event => event.stopPropagation()}
      >
        <button className="close-button" type="button" onClick={onFermer}>
          ×
        </button>

        <div className="profile-avatar">{profil.prenom?.charAt(0)}</div>

        <h2>{profil.prenom} {profil.nom}</h2>

        <p className="profile-subtitle">
          {profil.formation} · {profil.niveau}
        </p>

        <div className="profile-details">
          <p><strong>Université :</strong> {profil.universite}</p>
          <p><strong>Ville :</strong> {profil.ville}</p>
          <p><strong>Présentation :</strong></p>
          <p>{profil.presentation || 'Aucune présentation disponible.'}</p>
        </div>

        <div className="profile-score">
          Compatibilité : <strong>{profil.score}%</strong>
        </div>

        <button className="contact-button" type="button" onClick={onFermer}>
          Fermer le profil
        </button>
      </div>
    </div>
  )
}

const pages = [
  { id: 'matching', label: 'Matching' },
  { id: 'espaces', label: 'Espaces de travail' }
]

function Navigation({ pageActive, onNaviguer }) {
  return (
    <nav className="app-navigation" aria-label="Navigation principale">
      {pages.map(page => (
        <button
          key={page.id}
          type="button"
          className={`app-navigation-link${pageActive === page.id ? ' active' : ''}`}
          aria-current={pageActive === page.id ? 'page' : undefined}
          onClick={() => onNaviguer(page.id)}
        >
          {page.label}
        </button>
      ))}
    </nav>
  )
}

function MatchingPage({
  etudiantsFiltres,
  chargement,
  erreur,
  recherche,
  onRechercheChange,
  onProfilSelectionne
}) {
  return (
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
        onChange={event => onRechercheChange(event.target.value)}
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
                type="button"
                onClick={() => onProfilSelectionne(etudiant)}
              >
                Voir le profil
              </button>
            </article>
          )
        })}
      </div>

      <EquivalencePage />
    </main>
  )
}

function ProfilModal({ profil, onFermer }) {
  if (!profil) return null

  return (
    <div className="modal-overlay" onClick={onFermer}>
      <div
        className="profile-modal"
        onClick={event => event.stopPropagation()}
      >
        <button className="close-button" type="button" onClick={onFermer}>
          ×
        </button>

        <div className="profile-avatar">{profil.prenom?.charAt(0)}</div>

        <h2>{profil.prenom} {profil.nom}</h2>

        <p className="profile-subtitle">
          {profil.formation} · {profil.niveau}
        </p>

        <div className="profile-details">
          <p><strong>Université :</strong> {profil.universite}</p>
          <p><strong>Ville :</strong> {profil.ville}</p>
          <p><strong>Présentation :</strong></p>
          <p>{profil.presentation || 'Aucune présentation disponible.'}</p>
        </div>

        <div className="profile-score">
          Compatibilité : <strong>{profil.score}%</strong>
        </div>

        <button className="contact-button" type="button" onClick={onFermer}>
          Fermer le profil
        </button>
      </div>
    </div>
  )
}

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
    const etudiant = item.candidat
    const texte = recherche.toLowerCase()

    return (
      `${etudiant.prenom} ${etudiant.nom}`.toLowerCase().includes(texte) ||
      etudiant.universite.toLowerCase().includes(texte) ||
      etudiant.formation.toLowerCase().includes(texte)
    )
  })

  function naviguerVers(pageCible) {
    if (pageCible === 'espaces') {
      setProfilSelectionne(null)
    }

    setPage(pageCible)
  }

  return (
    <div className="app">
      <header className="navbar">
        <h2>StudentConnect</h2>
        <Navigation pageActive={page} onNaviguer={naviguerVers} />
      </header>

      {page === 'espaces' && <EspaceTravail />}

      {page === 'ressources' && <RessourcesPage />}

      {page === 'matching' && (
        <MatchingPage
          etudiantsFiltres={etudiantsFiltres}
          chargement={chargement}
          erreur={erreur}
          recherche={recherche}
          onRechercheChange={setRecherche}
          onProfilSelectionne={setProfilSelectionne}
        />
      )}

      {page === 'matching' && (
        <ProfilModal
          profil={profilSelectionne}
          onFermer={() => setProfilSelectionne(null)}
        />
      )}
    </div>
  )
}

export default App
