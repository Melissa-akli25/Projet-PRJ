import { useEffect, useState } from 'react'
import { listerBlocages, listerUniversites } from './graviteApi'
import './GravitePage.css'

const LIBELLES_NIVEAU = {
    FAIBLE: 'Faible',
    MODERE: 'Modéré',
    ELEVE: 'Élevé',
    CRITIQUE: 'Critique'
}

function nomUniversite(universite) {
    return universite.name ?? universite.nom ?? `Université ${universite.id}`
}

function pluriel(nombre, mot) {
    return `${nombre} ${mot}${nombre > 1 ? 's' : ''}`
}

function formaterDuree(minutes) {
    if (minutes < 60) return `${minutes} min`
    const heures = Math.floor(minutes / 60)
    const reste = String(minutes % 60).padStart(2, '0')
    return `${heures} h ${reste}`
}

function formaterInstant(instant) {
    return new Date(instant).toLocaleString('fr-FR', {
        day: '2-digit',
        month: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
    })
}

function CarteBlocage({ blocage }) {
    return (
        <article className="gravite__carte" data-niveau={blocage.niveau}>
            <header className="gravite__carte-entete">
                <span className="gravite__badge">
                    {LIBELLES_NIVEAU[blocage.niveau] ?? blocage.niveau}
                </span>
                <span className="gravite__score">
                    {blocage.score}
                    <small>/100</small>
                </span>
            </header>

            <div className="gravite__jauge" role="presentation">
                <div className="gravite__jauge-remplie" style={{ width: `${blocage.score}%` }} />
            </div>

            <p className="gravite__periode">
                {formaterInstant(blocage.debut)} → {formaterInstant(blocage.derniereObservation)}
                {' · '}
                {formaterDuree(blocage.dureeMinutes)}
            </p>

            <p className="gravite__chiffres">
                {pluriel(blocage.nombreSignalements, 'signalement')}
                {' · '}
                {pluriel(blocage.nombreAuteurs, 'personne')}
                {' · '}
                {pluriel(blocage.confirmations, 'confirmation')}
            </p>

            <ul className="gravite__raisons">
                {blocage.raisons.map(raison => (
                    <li key={raison}>{raison}</li>
                ))}
            </ul>
        </article>
    )
}

function GravitePage() {
    const [universites, setUniversites] = useState([])
    const [universiteId, setUniversiteId] = useState('')
    const [erreurUniversites, setErreurUniversites] = useState(false)
    const [actualisation, setActualisation] = useState(0)
    const [etat, setEtat] = useState({ universiteId: '', blocages: [], erreur: '' })

    useEffect(() => {
        let annule = false
        listerUniversites()
            .then(liste => {
                if (annule) return
                setUniversites(liste)
                if (liste.length > 0) setUniversiteId(String(liste[0].id))
            })
            .catch(() => {
                if (!annule) setErreurUniversites(true)
            })
        return () => {
            annule = true
        }
    }, [])

    useEffect(() => {
        if (universiteId === '') return undefined
        let annule = false
        listerBlocages(universiteId)
            .then(blocages => {
                if (!annule) setEtat({ universiteId, blocages, erreur: '' })
            })
            .catch(erreur => {
                if (annule) return
                const message = erreur.message === '404'
                    ? 'Université introuvable.'
                    : 'Impossible de charger les blocages.'
                setEtat({ universiteId, blocages: [], erreur: message })
            })
        return () => {
            annule = true
        }
    }, [universiteId, actualisation])

    const chargement = universiteId !== '' && etat.universiteId !== universiteId
    const blocagesTries = [...etat.blocages].sort(
        (a, b) => new Date(b.debut) - new Date(a.debut)
    )

    return (
        <main className="gravite">
            <section className="gravite__hero">
                <h1>Gravité des blocages</h1>
                <p>Chaque blocage est évalué selon le nombre de personnes qui le signalent, sa durée et ses confirmations.</p>
            </section>

            <div className="gravite__barre">
                <label htmlFor="gravite-universite">Université</label>
                <select
                    id="gravite-universite"
                    value={universiteId}
                    onChange={event => setUniversiteId(event.target.value)}
                >
                    {universites.map(universite => (
                        <option key={universite.id} value={universite.id}>
                            {nomUniversite(universite)}
                        </option>
                    ))}
                </select>
                <button type="button" onClick={() => setActualisation(n => n + 1)}>
                    Actualiser
                </button>
            </div>

            <details className="gravite__explication">
                <summary>Comment le score est-il calculé ?</summary>
                <ul>
                    <li>35 points : nombre de personnes différentes qui signalent (maximum à 6)</li>
                    <li>30 points : durée du blocage (maximum à 2 h)</li>
                    <li>20 points : confirmations des autres étudiants (maximum à 5)</li>
                    <li>15 points : le blocage est toujours en cours</li>
                </ul>
                <p>Niveaux : faible sous 25, modéré sous 50, élevé sous 75, critique à partir de 75.</p>
            </details>

            {erreurUniversites && (
                <p className="gravite__message gravite__message--erreur">
                    Impossible de charger les universités.
                </p>
            )}
            {chargement && <p className="gravite__message">Chargement des blocages...</p>}
            {!chargement && etat.erreur && (
                <p className="gravite__message gravite__message--erreur">{etat.erreur}</p>
            )}
            {!chargement && !etat.erreur && universiteId !== '' && blocagesTries.length === 0 && (
                <p className="gravite__message">Aucun blocage signalé pour cette université.</p>
            )}

            {!chargement && (
                <div className="gravite__liste">
                    {blocagesTries.map(blocage => (
                        <CarteBlocage key={blocage.debut} blocage={blocage} />
                    ))}
                </div>
            )}
        </main>
    )
}

export default GravitePage