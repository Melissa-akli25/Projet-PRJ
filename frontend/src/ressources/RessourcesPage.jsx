import { useCallback, useEffect, useState } from 'react';
import FormulaireRessource from './FormulaireRessource';
import ListeRessources from './ListeRessources';
import { creerRessource, listerEnAttente, listerRessources, validerRessource } from './ressourceApi';
import './RessourcesPage.css';

export default function RessourcesPage() {
  const [utilisateur, setUtilisateur] = useState({ type: 'ETUDIANT', id: 1 });
  const [ressources, setRessources] = useState([]);
  const [aValider, setAValider] = useState([]);
  const [erreur, setErreur] = useState('');

  const estProfesseur = utilisateur.type === 'PROFESSEUR';

  const charger = useCallback(async () => {
    try {
      setErreur('');
      setRessources(await listerRessources(utilisateur));
      setAValider(estProfesseur ? await listerEnAttente(utilisateur) : []);
    } catch (exception) {
      setErreur(exception.message);
    }
  }, [utilisateur, estProfesseur]);

  useEffect(() => {
    charger();
  }, [charger]);

  const creer = async (ressource) => {
    try {
      await creerRessource(utilisateur, ressource);
      await charger();
      return true;
    } catch (exception) {
      setErreur(exception.message);
      return false;
    }
  };

  const valider = async (id, acceptee) => {
    try {
      await validerRessource(utilisateur, id, acceptee);
      await charger();
    } catch (exception) {
      setErreur(exception.message);
    }
  };

  return (
    <section className="ressources">
      <h1>Ressources pédagogiques</h1>

      <div className="ressources__identite">
        <label>
          Je suis
          <select
            value={utilisateur.type}
            onChange={(evenement) => setUtilisateur({ ...utilisateur, type: evenement.target.value })}
          >
            <option value="ETUDIANT">Étudiant</option>
            <option value="PROFESSEUR">Professeur</option>
          </select>
        </label>
        <label>
          n°
          <input
            type="number"
            min="1"
            value={utilisateur.id}
            onChange={(evenement) => setUtilisateur({ ...utilisateur, id: Number(evenement.target.value) })}
          />
        </label>
      </div>

      {erreur && <p className="ressources__erreur">{erreur}</p>}

      {estProfesseur ? (
        <>
          <h2>À valider</h2>
          <ListeRessources ressources={aValider} onValider={valider} />
        </>
      ) : (
        <>
          <h2>Partager une ressource</h2>
          <FormulaireRessource onCreer={creer} />
        </>
      )}

      <h2>Ressources consultables</h2>
      <ListeRessources ressources={ressources} />
    </section>
  );
}
