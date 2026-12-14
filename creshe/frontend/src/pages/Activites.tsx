import { useCallback, useEffect, useState, type FormEvent } from "react";
import { api, dateLongue, type Activite, type EnfantInscrit, type EnfantResume, type Evenement } from "../api";
import { useAuth } from "../auth";
import { Entete } from "../components/Entete";
import { Erreur } from "../components/Erreur";
import { useErreur } from "../useErreur";

type Quoi = "activites" | "evenements";

/** Activité ou événement, sous une forme commune pour l'affichage. */
interface Element {
  id: number;
  quoi: Quoi;
  nom: string;
  description: string | null;
  date: string | null;
  type?: string | null;
  nbInscrits: number;
}

const depuisActivite = (a: Activite): Element => ({
  id: a.idA, quoi: "activites", nom: a.name, description: a.description, date: a.date, type: a.type, nbInscrits: a.nbInscrits,
});
const depuisEvenement = (e: Evenement): Element => ({
  id: e.idE, quoi: "evenements", nom: e.name, description: e.description, date: e.date, nbInscrits: e.nbInscrits,
});
const parDate = (a: Element, b: Element) => (a.date ?? "9999").localeCompare(b.date ?? "9999");

export function Activites() {
  const { session } = useAuth();
  const token = session!.token;
  const estParent = session!.role === "PARENT";
  const { erreur, setErreur, gerer } = useErreur();
  const [activites, setActivites] = useState<Element[]>([]);
  const [evenements, setEvenements] = useState<Element[]>([]);
  const [enfants, setEnfants] = useState<EnfantResume[]>([]);

  const charger = useCallback(async () => {
    try {
      const [a, e] = await Promise.all([api.activites(), api.evenements()]);
      setActivites(a.map(depuisActivite).sort(parDate));
      setEvenements(e.map(depuisEvenement).sort(parDate));
      if (estParent) setEnfants(await api.enfantsDuParent(token, session!.username));
    } catch (err) {
      gerer(err);
    }
  }, [token, session, estParent, gerer]);

  useEffect(() => {
    charger();
  }, [charger]);

  async function basculer(el: Element, enfant: EnfantResume, inscrit: boolean) {
    setErreur(null);
    try {
      if (inscrit) await api.desinscrire(token, el.quoi, el.id, enfant.idEn);
      else await api.inscrire(token, el.quoi, el.id, enfant.idEn);
      charger();
    } catch (err) {
      gerer(err);
    }
  }

  async function supprimer(el: Element) {
    if (!confirm(`Supprimer « ${el.nom} » ?`)) return;
    try {
      if (el.quoi === "activites") await api.supprimerActivite(token, el.id);
      else await api.supprimerEvenement(token, el.id);
      charger();
    } catch (err) {
      gerer(err);
    }
  }

  const props = { estParent, enfants, basculer, supprimer, token, gerer };

  return (
    <>
      <Entete titre="Activités et événements" />
      <main className={estParent ? "page etroite" : "page deux-colonnes"}>
        <div>
          <Erreur message={erreur} />
          <Liste titre="Activités" elements={activites} vide="Aucune activité prévue pour l'instant." {...props} />
          <Liste titre="Événements" elements={evenements} vide="Aucun événement prévu pour l'instant." {...props} />
        </div>
        {!estParent && <FormulaireCreation token={token} apresCreation={charger} gerer={gerer} />}
      </main>
    </>
  );
}

interface ListeProps {
  titre: string;
  elements: Element[];
  vide: string;
  estParent: boolean;
  enfants: EnfantResume[];
  token: string;
  basculer: (el: Element, enfant: EnfantResume, inscrit: boolean) => void;
  supprimer: (el: Element) => void;
  gerer: (e: unknown) => void;
}

function Liste({ titre, elements, vide, ...props }: ListeProps) {
  return (
    <section className="bloc" aria-label={titre}>
      <h2>{titre}</h2>
      {elements.length === 0 ? (
        <p className="vide">{vide}</p>
      ) : (
        <ul className="cartes">
          {elements.map((el) => (
            <Carte key={`${el.quoi}-${el.id}`} el={el} {...props} />
          ))}
        </ul>
      )}
    </section>
  );
}

function Carte({ el, estParent, enfants, basculer, supprimer, token, gerer }: { el: Element } & Omit<ListeProps, "titre" | "elements" | "vide">) {
  const [inscrits, setInscrits] = useState<EnfantInscrit[] | null>(null);

  async function voirInscrits() {
    if (inscrits) return setInscrits(null);
    try {
      setInscrits(await api.inscrits(token, el.quoi, el.id));
    } catch (e) {
      gerer(e);
    }
  }

  return (
    <li className="carte">
      <div className="carte-date">
        {el.date ? dateLongue(el.date) : "Date à venir"}
        {el.type && <span className="etiquette-type">{el.type}</span>}
      </div>
      <h3>{el.nom}</h3>
      {el.description && <p className="carte-texte">{el.description}</p>}

      {estParent ? (
        <div className="inscriptions">
          {enfants.map((enfant) => {
            const ids = el.quoi === "activites" ? enfant.activiteIds : enfant.evenementIds;
            const inscrit = ids.includes(el.id);
            return (
              <button
                key={enfant.idEn}
                className={inscrit ? "petit secondaire" : "petit"}
                aria-pressed={inscrit}
                onClick={() => basculer(el, enfant, inscrit)}
              >
                {inscrit ? `Désinscrire ${enfant.firstName}` : `Inscrire ${enfant.firstName}`}
              </button>
            );
          })}
        </div>
      ) : (
        <>
          <div className="ligne-actions">
            <button className="lien" onClick={voirInscrits} aria-expanded={!!inscrits}>
              {el.nbInscrits} {el.nbInscrits > 1 ? "enfants inscrits" : "enfant inscrit"}
            </button>
            <button className="lien danger" onClick={() => supprimer(el)}>
              Supprimer
            </button>
          </div>
          {inscrits && (
            <p className="carte-texte">
              {inscrits.length === 0 ? "Personne pour l'instant." : inscrits.map((i) => `${i.firstName} ${i.lastName}`).join(", ")}
            </p>
          )}
        </>
      )}
    </li>
  );
}

function FormulaireCreation({ token, apresCreation, gerer }: { token: string; apresCreation: () => void; gerer: (e: unknown) => void }) {
  const [quoi, setQuoi] = useState<Quoi>("activites");
  const [nom, setNom] = useState("");
  const [description, setDescription] = useState("");
  const [date, setDate] = useState("");
  const [type, setType] = useState("");

  async function creer(e: FormEvent) {
    e.preventDefault();
    try {
      if (quoi === "activites") {
        await api.creerActivite(token, { name: nom, description, date: date || null, type: type || null });
      } else {
        await api.creerEvenement(token, { name: nom, description, date: date || null });
      }
      setNom("");
      setDescription("");
      setDate("");
      setType("");
      apresCreation();
    } catch (err) {
      gerer(err);
    }
  }

  return (
    <aside className="panneau" aria-labelledby="titre-creation">
      <h2 id="titre-creation">Programmer</h2>
      <form onSubmit={creer}>
        <fieldset className="choix">
          <legend>Type</legend>
          <label>
            <input type="radio" name="quoi" checked={quoi === "activites"} onChange={() => setQuoi("activites")} /> Activité
          </label>
          <label>
            <input type="radio" name="quoi" checked={quoi === "evenements"} onChange={() => setQuoi("evenements")} /> Événement
          </label>
        </fieldset>
        <label>
          Nom
          <input value={nom} onChange={(e) => setNom(e.target.value)} required />
        </label>
        <label>
          Date
          <input type="date" value={date} onChange={(e) => setDate(e.target.value)} />
        </label>
        {quoi === "activites" && (
          <label>
            Catégorie
            <input value={type} onChange={(e) => setType(e.target.value)} placeholder="Ex. : atelier, sortie, éveil musical" />
          </label>
        )}
        <label>
          Description
          <textarea value={description} onChange={(e) => setDescription(e.target.value)} rows={3} />
        </label>
        <button className="principal">{quoi === "activites" ? "Programmer l'activité" : "Programmer l'événement"}</button>
      </form>
    </aside>
  );
}
