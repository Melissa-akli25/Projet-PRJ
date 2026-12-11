import { useEffect, useState } from 'react'
import './App.css'
import Inscription from './pages/Inscription'
import Connexion from './pages/Connexion'
import Profil from './pages/Profil'
import EquivalencePage from './equivalence/EquivalencePage'
import EspaceTravail from './pages/EspaceTravail'

const navigation = [
  { id: 'dashboard', label: 'Tableau de bord', icon: '⌂' },
  { id: 'matching', label: 'Matching', icon: '◎' },
  { id: 'groupes', label: 'Groupes de travail', icon: '♧' },
  { id: 'espaces', label: 'Espaces de travail', icon: '▦' },
  { id: 'equivalence', label: 'Équivalence', icon: '⇄' },
  { id: 'profil', label: 'Mon profil', icon: '👤' }
]

function App() {
  const [page, setPage] = useState('connexion')
  const [estConnecte, setEstConnecte] = useState(false)
  const [etudiantConnecte, setEtudiantConnecte] = useState(null)
  const [etudiants, setEtudiants] = useState([])
  const [chargement, setChargement] = useState(true)
  const [erreur, setErreur] = useState('')
  const [recherche, setRecherche] = useState('')
  const [profilSelectionne, setProfilSelectionne] = useState(null)

  useEffect(() => {
    if (!estConnecte) return

    if (!etudiantConnecte?.id) return

    setChargement(true)
    setErreur('')
    fetch(`/api/v1/matching/${etudiantConnecte.id}`)
      .then(response => {
        if (!response.ok) throw new Error()
        return response.json()
      })
      .then(data => setEtudiants(data))
      .catch(() => setErreur('Impossible de charger les étudiants.'))
      .finally(() => setChargement(false))
  }, [estConnecte, etudiantConnecte?.id])

  const etudiantsFiltres = etudiants.filter(item => {
    const etudiant = item.candidat
    const texte = recherche.toLowerCase()

    return (
      `${etudiant.prenom ?? ''} ${etudiant.nom ?? ''}`
        .toLowerCase().includes(texte) ||
      (etudiant.universite ?? '').toLowerCase().includes(texte) ||
      (etudiant.formation ?? '').toLowerCase().includes(texte)
    )
  })

  function naviguerVers(pageCible) {
    setPage(pageCible)
    setProfilSelectionne(null)
  }

  function gererConnexion(etudiant) {
    setEtudiantConnecte(etudiant)
    setEstConnecte(true)
    setPage('dashboard')
    setChargement(true)
    setErreur('')
  }

  if (!estConnecte) {
    return (
      <div className="auth-layout">
        <main className="auth-content">
          {page === 'connexion' && (
            <Connexion
              onInscription={() => naviguerVers('inscription')}
              onConnexionReussie={gererConnexion}
            />
          )}
          {page === 'inscription' && (
            <Inscription onConnexion={() => naviguerVers('connexion')} />
          )}
        </main>
      </div>
    )
  }

  return (
    <div className="app-layout">

      <aside className="sidebar">
        <div className="sidebar-brand">
          <div className="brand-icon">S</div>
          <div>
            <h2>StudentConnect</h2>
            <span>Connecter les étudiants</span>
          </div>
        </div>

        <div className="sidebar-section-title">
          MENU PRINCIPAL
        </div>

        <nav className="sidebar-navigation">
          {navigation.map(item => (
            <button
              key={item.id}
              className={`sidebar-link ${page === item.id ? 'active' : ''}`}
              onClick={() => naviguerVers(item.id)}
            >
              <span className="sidebar-icon">{item.icon}</span>
              <span>{item.label}</span>
            </button>
          ))}
        </nav>

        <button
          type="button"
          className="sidebar-link"
          onClick={() => {
            setEstConnecte(false)
            setEtudiantConnecte(null)
            setPage('connexion')
            setEtudiants([])
            setProfilSelectionne(null)
          }}
        >
          <span className="sidebar-icon">↪</span>
          <span>Déconnexion</span>
        </button>

        <div className="sidebar-footer">
          <div className="user-avatar">{etudiantConnecte?.prenom?.charAt(0) || 'E'}</div>
          <div>
            <strong>{etudiantConnecte?.prenom} {etudiantConnecte?.nom}</strong>
            <span>Étudiant</span>
          </div>
        </div>
      </aside>

      <div className="main-layout">

        <header className="topbar">
          <div>
            <span className="topbar-label">ESPACE ÉTUDIANT</span>
            <h2>
              {navigation.find(item => item.id === page)?.label}
            </h2>
          </div>

          <div className="topbar-profile">
            <div className="user-avatar">{etudiantConnecte?.prenom?.charAt(0) || 'E'}</div>
            <span>{etudiantConnecte?.prenom} {etudiantConnecte?.nom}</span>
          </div>
        </header>

        <main className="main-content">

          {page === 'dashboard' && (
            <Dashboard
              etudiants={etudiants}
              chargement={chargement}
              onNaviguer={naviguerVers}
            />
          )}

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

          {page === 'groupes' && (
            <GroupesPage etudiantId={etudiantConnecte.id} />
          )}

          {page === 'espaces' && (
            <EspaceTravail />
          )}

          {page === 'equivalence' && (
            <EquivalencePage />
          )}

          {page === 'profil' && (
            <Profil etudiantId={etudiantConnecte.id} />
          )}

        </main>
      </div>

      {page === 'matching' && (
        <ProfilModal
          profil={profilSelectionne}
          onFermer={() => setProfilSelectionne(null)}
        />
      )}

    </div>
  )
}

function Dashboard({ etudiants, chargement, onNaviguer }) {
  return (
    <div className="dashboard-page">

      <section className="dashboard-hero">
        <div>
          <span className="hero-tag">BIENVENUE SUR STUDENTCONNECT</span>
          <h1>Construisez votre réussite ensemble.</h1>
          <p>
            Trouvez des étudiants compatibles, créez des groupes
            de travail et partagez vos connaissances.
          </p>
          <button onClick={() => onNaviguer('matching')}>
            Découvrir les étudiants →
          </button>
        </div>
        <div className="hero-decoration">✦</div>
      </section>

      <div className="dashboard-heading">
        <h2>Votre espace de collaboration</h2>
        <p>Retrouvez les principales fonctionnalités de la plateforme.</p>
      </div>

      <div className="stats-grid">
        <div className="stat-card">
          <span>Étudiants compatibles</span>
          <strong>{chargement ? '...' : etudiants.length}</strong>
          <small>Résultats du matching</small>
        </div>

        <div className="stat-card">
          <span>Groupes de travail</span>
          <strong>F6</strong>
          <small>Constitution de groupes</small>
        </div>

        <div className="stat-card">
          <span>Fonctionnalités</span>
          <strong>5</strong>
          <small>Services disponibles</small>
        </div>
      </div>

      <div className="dashboard-heading">
        <h2>Accès rapide</h2>
        <p>Choisissez une fonctionnalité pour commencer.</p>
      </div>

      <div className="features-grid">

        <FeatureCard
          icon="◎"
          title="Matching interuniversitaire"
          description="Découvrez des étudiants qui partagent vos intérêts académiques."
          label="F1"
          onClick={() => onNaviguer('matching')}
        />

        <FeatureCard
          icon="♧"
          title="Groupes de travail"
          description="Trouvez des partenaires et constituez votre groupe de travail."
          label="F6"
          onClick={() => onNaviguer('groupes')}
        />

        <FeatureCard
          icon="▦"
          title="Espaces de travail"
          description="Recherchez des espaces adaptés à vos besoins."
          label="F3"
          onClick={() => onNaviguer('espaces')}
        />

        <FeatureCard
          icon="⇄"
          title="Équivalence des matières"
          description="Comparez les matières proposées par différentes universités."
          label="F2"
          onClick={() => onNaviguer('equivalence')}
        />

      </div>
    </div>
  )
}

function FeatureCard({ icon, title, description, label, onClick }) {
  return (
    <article className="feature-card">
      <div className="feature-card-top">
        <span className="feature-icon">{icon}</span>
        <span className="feature-label">{label}</span>
      </div>

      <h3>{title}</h3>
      <p>{description}</p>

      <button onClick={onClick}>
        Accéder à la fonctionnalité →
      </button>
    </article>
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
    <div className="feature-page">

      <div className="page-introduction">
        <span className="feature-label">F1 · MATCHING</span>
        <h1>Trouvez vos futurs partenaires d'étude</h1>
        <p>
          Connectez-vous avec des étudiants d'autres universités
          qui partagent votre parcours académique.
        </p>
      </div>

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
                onClick={() => onProfilSelectionne(etudiant)}
              >
                Voir le profil
              </button>
            </article>
          )
        })}
      </div>
    </div>
  )
}

function GroupesPage({ etudiantId }) {

  const [matieres, setMatieres] = useState([])
  const [matiereId, setMatiereId] = useState('')
  const [partenaires, setPartenaires] = useState([])
  const [demandesRecues, setDemandesRecues] = useState([])
  const [demandesEnvoyees, setDemandesEnvoyees] = useState([])
  const [chargement, setChargement] = useState(false)
  const [message, setMessage] = useState('')
  const [erreur, setErreur] = useState('')

  useEffect(() => {
    fetch('/api/v1/matieres')
      .then(response => {
        if (!response.ok) throw new Error()
        return response.json()
      })
      .then(data => setMatieres(data))
      .catch(() => setErreur('Impossible de charger les matières.'))

    chargerDemandes()
  }, [etudiantId])

  async function chargerDemandes() {
    try {
      const [recues, envoyees] = await Promise.all([
        fetch(`/api/v1/demandes-groupe/recues/${etudiantId}`),
        fetch(`/api/v1/demandes-groupe/envoyees/${etudiantId}`)
      ])

      if (!recues.ok || !envoyees.ok) throw new Error()

      setDemandesRecues(await recues.json())
      setDemandesEnvoyees(await envoyees.json())
    } catch {
      setErreur('Impossible de charger les demandes.')
    }
  }

  async function rechercherPartenaires() {
    if (!matiereId) {
      setErreur('Veuillez sélectionner une matière.')
      return
    }

    setChargement(true)
    setErreur('')
    setMessage('')
    setPartenaires([])

    try {
      const response = await fetch(
        `/api/v1/demandes-groupe/partenaires/${etudiantId}/${matiereId}`
      )

      if (!response.ok) throw new Error()

      const data = await response.json()
      setPartenaires(data)

      if (data.length === 0) {
        setMessage('Aucun partenaire compatible trouvé pour cette matière.')
      }
    } catch {
      setErreur('Erreur lors de la recherche des partenaires.')
    } finally {
      setChargement(false)
    }
  }

  async function envoyerDemande(destinataireId) {
    setErreur('')
    setMessage('')

    try {
      const response = await fetch('/api/v1/demandes-groupe', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          expediteurId: etudiantId,
          destinataireId,
          matiereId: Number(matiereId)
        })
      })

      if (!response.ok) {
        const data = await response.json()
        throw new Error(data.message || 'Impossible d’envoyer la demande.')
      }

      setMessage('Demande envoyée avec succès !')
      await chargerDemandes()
    } catch (error) {
      setErreur(error.message)
    }
  }

  async function traiterDemande(demandeId, action) {
    setErreur('')
    setMessage('')

    try {
      const response = await fetch(
        `/api/v1/demandes-groupe/${demandeId}/${action}/${etudiantId}`,
        { method: 'PUT' }
      )

      if (!response.ok) throw new Error()

      setMessage(
        action === 'accepter'
          ? 'Demande acceptée. Le groupe a été créé !'
          : 'Demande refusée.'
      )

      await chargerDemandes()
    } catch {
      setErreur('Impossible de traiter cette demande.')
    }
  }

  return (
    <div className="feature-page">
      <div className="page-introduction">
        <span className="feature-label">F6 · GROUPES DE TRAVAIL</span>
        <h1>Constituez votre groupe de travail</h1>
        <p>
          Trouvez des étudiants compatibles et envoyez-leur
          une invitation pour travailler ensemble.
        </p>
      </div>

      {erreur && <p className="f6-message f6-error">{erreur}</p>}
      {message && <p className="f6-message f6-success">{message}</p>}

      <section className="f6-section">
        <h2>1. Trouver des partenaires</h2>

        <div className="f6-search">
          <select
            value={matiereId}
            onChange={event => setMatiereId(event.target.value)}
          >
            <option value="">Sélectionner une matière</option>
            {matieres.map(matiere => (
              <option key={matiere.id} value={matiere.id}>
                {matiere.nom}
              </option>
            ))}
          </select>

          <button onClick={rechercherPartenaires}>
            Rechercher
          </button>
        </div>

        {chargement && <p>Recherche des partenaires...</p>}

        <div className="students-grid">
          {partenaires.map(item => {
            const candidat = item.candidat

            return (
              <article className="student-card" key={candidat.id}>
                <div className="card-top">
                  <div className="avatar">
                    {candidat.prenom?.charAt(0)}
                  </div>
                  <div>
                    <h3>{candidat.prenom} {candidat.nom}</h3>
                    <p>{candidat.formation} · {candidat.niveau}</p>
                  </div>
                </div>

                <div className="university">
                  🎓 {candidat.universite}
                  <span>{candidat.ville}</span>
                </div>

                <p className="presentation">
                  {candidat.presentation || 'Aucune présentation disponible.'}
                </p>

                <div className="score-label">
                  <span>Compatibilité</span>
                  <strong>{candidat.score}%</strong>
                </div>

                <button
                  className="contact-button"
                  onClick={() => envoyerDemande(candidat.id)}
                >
                  Envoyer une demande
                </button>
              </article>
            )
          })}
        </div>
      </section>

      <section className="f6-section">
        <h2>2. Demandes reçues</h2>

        {demandesRecues.length === 0 && (
          <p>Aucune demande reçue.</p>
        )}

        {demandesRecues.map(demande => (
          <div className="f6-request" key={demande.id}>
            <div>
              <strong>
                {demande.expediteur?.prenom} {demande.expediteur?.nom}
              </strong>
              <p>Matière : {demande.matiere?.nom}</p>
              <small>Compatibilité : {demande.scoreCompatibilite}%</small>
              <p>Statut : {demande.statut}</p>
            </div>

            {demande.statut === 'EN_ATTENTE' && (
              <div className="f6-actions">
                <button onClick={() => traiterDemande(demande.id, 'accepter')}>
                  Accepter
                </button>
                <button onClick={() => traiterDemande(demande.id, 'refuser')}>
                  Refuser
                </button>
              </div>
            )}
          </div>
        ))}
      </section>

      <section className="f6-section">
        <h2>3. Demandes envoyées</h2>

        {demandesEnvoyees.length === 0 && (
          <p>Aucune demande envoyée.</p>
        )}

        {demandesEnvoyees.map(demande => (
          <div className="f6-request" key={demande.id}>
            <div>
              <strong>
                {demande.destinataire?.prenom} {demande.destinataire?.nom}
              </strong>
              <p>Matière : {demande.matiere?.nom}</p>
              <p>Statut : {demande.statut}</p>
            </div>
          </div>
        ))}
      </section>
    </div>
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
        <button className="close-button" onClick={onFermer}>×</button>

        <div className="profile-avatar">
          {profil.prenom?.charAt(0)}
        </div>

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

        <button className="contact-button" onClick={onFermer}>
          Fermer le profil
        </button>
      </div>
    </div>
  )
}

export default App