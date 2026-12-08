import { useState } from 'react';

const ETAT_INITIAL = {
  titre: '',
  description: '',
  lien: '',
  typeOrigine: 'ORIGINAL',
  visibilite: 'PUBLIC',
  professeurValidateurId: '',
  etudiantsAutorises: '',
};

export default function FormulaireRessource({ onCreer }) {
  const [ressource, setRessource] = useState(ETAT_INITIAL);

  const modifier = (evenement) =>
    setRessource({ ...ressource, [evenement.target.name]: evenement.target.value });

  const soumettre = async (evenement) => {
    evenement.preventDefault();
    const creee = await onCreer({
      ...ressource,
      professeurValidateurId: ressource.professeurValidateurId
        ? Number(ressource.professeurValidateurId)
        : null,
      etudiantsAutorises: ressource.etudiantsAutorises
        .split(',')
        .map((id) => id.trim())
        .filter(Boolean)
        .map(Number),
    });
    if (creee) {
      setRessource(ETAT_INITIAL);
    }
  };

  return (
    <form className="ressources__formulaire" onSubmit={soumettre}>
      <input name="titre" placeholder="Titre" value={ressource.titre} onChange={modifier} required />
      <input name="lien" placeholder="Lien (https://...)" value={ressource.lien} onChange={modifier} required />
      <textarea name="description" placeholder="Description" value={ressource.description} onChange={modifier} />

      <label>
        Origine
        <select name="typeOrigine" value={ressource.typeOrigine} onChange={modifier}>
          <option value="ORIGINAL">Création personnelle</option>
          <option value="DOMAINE_PUBLIC">Domaine public</option>
          <option value="COURS_PROFESSEUR">Cours d'un professeur</option>
        </select>
      </label>

      {ressource.typeOrigine === 'COURS_PROFESSEUR' && (
        <input
          name="professeurValidateurId"
          type="number"
          min="1"
          placeholder="N° du professeur validateur"
          value={ressource.professeurValidateurId}
          onChange={modifier}
          required
        />
      )}

      <label>
        Visibilité
        <select name="visibilite" value={ressource.visibilite} onChange={modifier}>
          <option value="PUBLIC">Publique</option>
          <option value="PRIVE">Privée</option>
          <option value="RESTREINT">Restreinte</option>
        </select>
      </label>

      {ressource.visibilite === 'RESTREINT' && (
        <input
          name="etudiantsAutorises"
          placeholder="N° des étudiants autorisés (ex : 2, 5)"
          value={ressource.etudiantsAutorises}
          onChange={modifier}
        />
      )}

      <button type="submit">Partager</button>
    </form>
  );
}
