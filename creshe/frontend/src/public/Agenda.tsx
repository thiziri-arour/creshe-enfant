import { useEffect, useState } from "react";
import { api, dateLongue } from "../api";

interface Rendezvous {
  cle: string;
  nom: string;
  description: string | null;
  date: string;
  genre: string;
}

export function Agenda() {
  const [liste, setListe] = useState<Rendezvous[] | null>(null);

  useEffect(() => {
    const aujourdhui = new Date().toISOString().slice(0, 10);
    Promise.all([api.activites(), api.evenements()])
      .then(([a, e]) =>
        setListe(
          [
            ...a.filter((x) => x.date).map((x) => ({ cle: `a${x.idA}`, nom: x.name, description: x.description, date: x.date!, genre: x.type ?? "Activité" })),
            ...e.filter((x) => x.date).map((x) => ({ cle: `e${x.idE}`, nom: x.name, description: x.description, date: x.date!, genre: "Événement" })),
          ]
            .filter((r) => r.date >= aujourdhui)
            .sort((x, y) => x.date.localeCompare(y.date)),
        ),
      )
      .catch(() => setListe([]));
  }, []);

  return (
    <div className="page-publique">
      <header className="tete-page">
        <h1>Agenda</h1>
        <p>Ateliers, sorties et fêtes des prochaines semaines.</p>
      </header>
      {liste && liste.length === 0 && <p className="vide">Rien de prévu pour l'instant : revenez bientôt.</p>}
      {liste && liste.length > 0 && (
        <ul className="liste-agenda">
          {liste.map((r) => (
            <li key={r.cle}>
              <p className="agenda-date">{dateLongue(r.date)}</p>
              <div>
                <p className="genre">{r.genre}</p>
                <h2>{r.nom}</h2>
                {r.description && <p>{r.description}</p>}
              </div>
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}
