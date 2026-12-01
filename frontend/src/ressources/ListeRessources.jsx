const LIBELLES_STATUT = {
  PUBLIEE: 'Publiée',
  EN_ATTENTE_VALIDATION: 'En attente',
  REFUSEE: 'Refusée',
};

export default function ListeRessources({ ressources, onValider }) {
  if (ressources.length === 0) {
    return <p className="ressources__vide">Aucune ressource.</p>;
  }

  return (
    <ul className="ressources__liste">
      {ressources.map((ressource) => (
        <li key={ressource.id} className="ressources__carte">
          <a href={ressource.lien} target="_blank" rel="noreferrer">{ressource.titre}</a>
          {ressource.description && <p>{ressource.description}</p>}
          <div className="ressources__etiquettes">
            <span className={`ressources__statut ressources__statut--${ressource.statut.toLowerCase()}`}>
              {LIBELLES_STATUT[ressource.statut]}
            </span>
            <span>{ressource.visibilite}</span>
            <span>{ressource.typeOrigine}</span>
          </div>
          {onValider && (
            <div className="ressources__actions">
              <button type="button" onClick={() => onValider(ressource.id, true)}>Accepter</button>
              <button type="button" onClick={() => onValider(ressource.id, false)}>Refuser</button>
            </div>
          )}
        </li>
      ))}
    </ul>
  );
}
