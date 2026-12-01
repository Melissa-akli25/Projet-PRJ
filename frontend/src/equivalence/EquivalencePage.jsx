import { useEffect, useState } from 'react'
import './equivalence.css'

export default function EquivalencePage() {
  const [universites, setUniversites] = useState({})
  const [titre, setTitre] = useState('')
  const [contenu, setContenu] = useState('')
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

  function rechercher(event) {
    event.preventDefault()
    setChargement(true)
    setErreur('')
    setResultats(null)

    fetch('/api/v1/subjects/equivalents/search', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ title: titre, content: contenu }),
    })
      .then(response => {
        if (!response.ok) throw new Error()
        return response.json()
      })
      .then(data => setResultats(data))
      .catch(() => setErreur('La recherche a échoué. Vérifie le titre et le contenu.'))
      .finally(() => setChargement(false))
  }

  return (
    <section className="eq-page">
      <h2>Équivalences de matières</h2>

      <form className="eq-form" onSubmit={rechercher}>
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
  )
}