
import { useState } from 'react'
import './EspaceTravail.css'

function EspaceTravail() {
  const [formulaire, setFormulaire] = useState({
    latitude: '48.9054',
    longitude: '2.21568',
    distanceMaxKm: '20',
    equipementsRequis: [],
    jourSemaine: '2',
    heureDebut: '17:00',
    heureFin: '20:00',
    niveauCalmeMin: '3'
  })

  const [resultats, setResultats] = useState([])
  const [chargement, setChargement] = useState(false)
  const [erreur, setErreur] = useState('')
  const [rechercheEffectuee, setRechercheEffectuee] = useState(false)

  const equipements = [
    { id: 1, nom: 'Wi-Fi' },
    { id: 2, nom: 'Prises électriques' },
    { id: 3, nom: 'Ordinateurs' },
    { id: 4, nom: 'Imprimantes' },
    { id: 5, nom: 'Salles de groupe' },
    { id: 6, nom: 'Tableaux blancs' },
    { id: 7, nom: 'Climatisation' },
    { id: 8, nom: 'Casiers' }
  ]

  function modifierChamp(e) {
    const { name, value } = e.target

    setFormulaire({
      ...formulaire,
      [name]: value
    })
  }

  function modifierEquipement(id) {
    const selection = formulaire.equipementsRequis.includes(id)
      ? formulaire.equipementsRequis.filter(item => item !== id)
      : [...formulaire.equipementsRequis, id]

    setFormulaire({
      ...formulaire,
      equipementsRequis: selection
    })
  }

  async function rechercherEspaces(e) {
    e.preventDefault()

    setErreur('')
    setResultats([])
    setRechercheEffectuee(false)

    const latitude = Number(formulaire.latitude)
    const longitude = Number(formulaire.longitude)
    const distance = Number(formulaire.distanceMaxKm)
    const calme = Number(formulaire.niveauCalmeMin)

    if (
      formulaire.latitude.trim() === '' ||
      formulaire.longitude.trim() === '' ||
      formulaire.distanceMaxKm.trim() === '' ||
      !Number.isFinite(latitude) ||
      !Number.isFinite(longitude) ||
      !Number.isFinite(distance) ||
      distance <= 0
    ) {
      setErreur('Veuillez renseigner des coordonnées et une distance valides.')
      return
    }

    if (formulaire.heureDebut >= formulaire.heureFin) {
      setErreur("L'heure de fin doit être après l'heure de début.")
      return
    }

    setChargement(true)

    try {
      const reponse = await fetch('/api/espaces/recherche', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json'
        },
        body: JSON.stringify({
          latitude,
          longitude,
          distanceMaxKm: distance,
          equipementsRequis: formulaire.equipementsRequis,
          jourSemaine: Number(formulaire.jourSemaine),
          heureDebut: formulaire.heureDebut,
          heureFin: formulaire.heureFin,
          niveauCalmeMin: calme
        })
      })

      if (!reponse.ok) {
        const message = await reponse.text()
        throw new Error(
          message || `Erreur du serveur (${reponse.status}).`
        )
      }

      const data = await reponse.json()

      if (!Array.isArray(data)) {
        throw new Error('Le format des résultats reçus est incorrect.')
      }

      setResultats(data)
      setRechercheEffectuee(true)

    } catch (error) {
      console.error('Erreur recherche F3 :', error)
      setErreur(error.message || 'Impossible de contacter le serveur.')

    } finally {
      setChargement(false)
    }
  }

  return (
    <div className="f3-page">


      <main className="f3-container">

        <section className="f3-hero">
          <h1>Trouvez votre espace de travail idéal</h1>
          <p>
            Des espaces adaptés à vos besoins et à votre organisation.
          </p>
        </section>

        <form className="f3-form" onSubmit={rechercherEspaces}>

          <h2>Personnalisez votre recherche</h2>

          <label htmlFor="latitude">Latitude</label>
          <input
            id="latitude"
            name="latitude"
            type="number"
            step="any"
            value={formulaire.latitude}
            onChange={modifierChamp}
            required
          />

          <label htmlFor="longitude">Longitude</label>
          <input
            id="longitude"
            name="longitude"
            type="number"
            step="any"
            value={formulaire.longitude}
            onChange={modifierChamp}
            required
          />

          <label htmlFor="distanceMaxKm">
            Distance maximale (km)
          </label>
          <input
            id="distanceMaxKm"
            name="distanceMaxKm"
            type="number"
            min="0.1"
            step="any"
            value={formulaire.distanceMaxKm}
            onChange={modifierChamp}
            required
          />

          <label>Équipements nécessaires</label>

          <div className="f3-equipements">
            {equipements.map(equipement => (
              <label
                key={equipement.id}
                className="f3-checkbox"
              >
                <input
                  type="checkbox"
                  checked={formulaire.equipementsRequis.includes(
                    equipement.id
                  )}
                  onChange={() => modifierEquipement(equipement.id)}
                />
                {equipement.nom}
              </label>
            ))}
          </div>

          <label htmlFor="jourSemaine">Jour souhaité</label>
          <select
            id="jourSemaine"
            name="jourSemaine"
            value={formulaire.jourSemaine}
            onChange={modifierChamp}
          >
            <option value="1">Lundi</option>
            <option value="2">Mardi</option>
            <option value="3">Mercredi</option>
            <option value="4">Jeudi</option>
            <option value="5">Vendredi</option>
            <option value="6">Samedi</option>
            <option value="7">Dimanche</option>
          </select>

          <div className="f3-horaires">
            <div>
              <label htmlFor="heureDebut">Heure de début</label>
              <input
                id="heureDebut"
                name="heureDebut"
                type="time"
                value={formulaire.heureDebut}
                onChange={modifierChamp}
                required
              />
            </div>

            <div>
              <label htmlFor="heureFin">Heure de fin</label>
              <input
                id="heureFin"
                name="heureFin"
                type="time"
                value={formulaire.heureFin}
                onChange={modifierChamp}
                required
              />
            </div>
          </div>

          <label htmlFor="niveauCalmeMin">
            Niveau de calme minimum : {formulaire.niveauCalmeMin}/5
          </label>

          <input
            id="niveauCalmeMin"
            name="niveauCalmeMin"
            type="range"
            min="1"
            max="5"
            value={formulaire.niveauCalmeMin}
            onChange={modifierChamp}
          />

          <button type="submit" disabled={chargement}>
            {chargement
              ? 'Recherche en cours...'
              : 'Rechercher des espaces'}
          </button>

        </form>

        {erreur && (
          <p className="f3-erreur" role="alert">
            {erreur}
          </p>
        )}

        <section className="f3-resultats">

          <h2>Résultats de votre recherche</h2>

          {chargement && (
            <p>Recherche des espaces correspondants...</p>
          )}

          {!chargement && rechercheEffectuee && resultats.length === 0 && (
            <p>
              Aucun espace ne correspond à tous vos critères.
              Essayez de modifier votre recherche.
            </p>
          )}

          {!chargement && resultats.map(resultat => (
            <article
              className="f3-carte"
              key={resultat.espace.id}
            >
              <h3>{resultat.espace.nom}</h3>

              <p>
                {resultat.espace.adresse}, {resultat.espace.ville}
              </p>

              <p>
                Distance : {resultat.distanceKm.toFixed(2)} km
              </p>

              <p>
                Niveau de calme : {resultat.espace.niveauCalme}/5
              </p>

              <p>
                Score : {resultat.score.toFixed(2)} / 100
              </p>

              <h4>Pourquoi cet espace ?</h4>

              <ul>
                {resultat.raisons.map((raison, index) => (
                  <li key={index}>{raison}</li>
                ))}
              </ul>
            </article>
          ))}

          {!rechercheEffectuee && !chargement && (
            <p>
              Renseignez vos critères et lancez une recherche
              pour découvrir les espaces disponibles.
            </p>
          )}

        </section>

      </main>
    </div>
  )
}

export default EspaceTravail
