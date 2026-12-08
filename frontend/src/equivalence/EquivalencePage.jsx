import { useEffect, useState } from 'react'
import './equivalence.css'

export default function EquivalencePage() {
  const [universites, setUniversites] = useState({})
  const [titre, setTitre] = useState('')
  const [contenu, setContenu] = useState('')
  const [sourceUniversityId, setSourceUniversityId] = useState('')
  const [modeRecherche, setModeRecherche] = useState('texte')
  const [matieres, setMatieres] = useState([])
  const [matiereSelectionnee, setMatiereSelectionnee] = useState('')
  const [chargementMatieres, setChargementMatieres] = useState(false)
  const [matieresChargees, setMatieresChargees] = useState(false)
  const [erreurMatieres, setErreurMatieres] = useState('')
  const [resultats, setResultats] = useState(null)
  const [chargement, setChargement] = useState(false)
  const [erreur, setErreur] = useState('')

  useEffect(() => {
    fetch('/api/v1/universities')
      .then(response => {
        if (!response.ok) throw new Error()
        return response.json()
      })
      .then(data => {
        setUniversites(Object.fromEntries(data.map(u => [u.id, u.name])))
      })
      .catch(() => setErreur('Impossible de charger les universités.'))
  }, [])

  useEffect(() => {
    if (modeRecherche !== 'enregistree' || matieresChargees) return

    setChargementMatieres(true)
    setErreurMatieres('')
    fetch('/api/v1/subjects')
      .then(response => {
        if (!response.ok) throw new Error()
        return response.json()
      })
      .then(data => {
        setMatieres(data)
        setMatieresChargees(true)
      })
      .catch(() => setErreurMatieres('Impossible de charger les matières enregistrées.'))
      .finally(() => setChargementMatieres(false))
  }, [modeRecherche, matieresChargees])

  function rechercher(event) {
    event.preventDefault()
    setChargement(true)
    setErreur('')
    setResultats(null)

    const requete = modeRecherche === 'enregistree'
      ? fetch(`/api/v1/subjects/${encodeURIComponent(matiereSelectionnee)}/equivalents`)
      : fetch('/api/v1/subjects/equivalents/search', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          title: titre,
          content: contenu,
          sourceUniversityId: Number(sourceUniversityId),
        }),
      })

    requete
      .then(response => {
        if (!response.ok) throw new Error()
        return response.json()
      })
      .then(data => setResultats(data))
      .catch(() => setErreur('La recherche a échoué. Vérifie le titre et le contenu.'))
      .finally(() => setChargement(false))
  }

  return (
    <main className="container">
      <header className="hero">
        <h1>Trouvez les équivalences entre matières</h1>
        <p>
          Comparez les matières de différentes universités et découvrez celles qui présentent des contenus similaires.
        </p>
      </header>

      <section className="eq-page">

      <form className="eq-form" onSubmit={rechercher}>
        <label htmlFor="search-mode">Mode de recherche</label>
        <select
          id="search-mode"
          value={modeRecherche}
          onChange={e => {
            setModeRecherche(e.target.value)
            setResultats(null)
            setErreur('')
          }}
        >
          <option value="texte">Saisir une matière</option>
          <option value="enregistree">Choisir une matière enregistrée</option>
        </select>

        {modeRecherche === 'texte' ? (
          <>
            <label htmlFor="source-university">Votre université</label>
            <select
              id="source-university"
              value={sourceUniversityId}
              onChange={e => setSourceUniversityId(e.target.value)}
              required
            >
              <option value="">Choisir une université</option>
              {Object.entries(universites).map(([id, name]) => (
                <option key={id} value={id}>{name}</option>
              ))}
            </select>
            <input
              type="text"
              placeholder="Titre de la matière"
              value={titre}
              maxLength={255}
              onChange={e => setTitre(e.target.value)}
              required
            />
            <textarea
              placeholder="Contenu / programme de la matière"
              value={contenu}
              maxLength={10000}
              rows={5}
              onChange={e => setContenu(e.target.value)}
              required
            />
          </>
        ) : (
          <>
            <label htmlFor="saved-subject">Matière enregistrée</label>
            <select
              id="saved-subject"
              value={matiereSelectionnee}
              onChange={e => {
                setMatiereSelectionnee(e.target.value)
                setResultats(null)
                setErreur('')
              }}
              required
              disabled={chargementMatieres || matieres.length === 0}
            >
              <option value="">
                {chargementMatieres ? 'Chargement des matières…' : 'Choisir une matière'}
              </option>
              {matieres.map(matiere => (
                <option key={matiere.id} value={matiere.id}>
                  {matiere.title} — {universites[matiere.universityId] ?? `Université n°${matiere.universityId}`} · {matiere.ects} ECTS
                </option>
              ))}
            </select>
            {erreurMatieres && <p className="eq-erreur">{erreurMatieres}</p>}
            {!chargementMatieres && !erreurMatieres && matieresChargees && matieres.length === 0 && (
              <p>Aucune matière enregistrée à sélectionner.</p>
            )}
          </>
        )}
        <button type="submit" disabled={chargement}>
          {chargement ? 'Recherche...' : 'Chercher des équivalences'}
        </button>
      </form>

      {erreur && <p className="eq-erreur">{erreur}</p>}

      {resultats && resultats.length === 0 && (
        <p>Aucune matière équivalente trouvée.</p>
      )}

      {resultats && resultats.length > 0 && (
        <ul className="eq-resultats">
          {resultats.map(r => (
            <li key={r.id} className="eq-carte">
              <div className="eq-carte-tete">
                <strong>{r.title}</strong>
                <span className="eq-score">{Math.round(r.score * 100)} %</span>
              </div>
              <p className="eq-meta">
                {universites[r.universityId] ?? `Université n°${r.universityId}`} · {r.ects} ECTS
              </p>
              <p className="eq-contenu">
                {r.content.length > 200 ? r.content.slice(0, 200) + '…' : r.content}
              </p>
            </li>
          ))}
        </ul>
      )}
      </section>
    </main>
  )
}
