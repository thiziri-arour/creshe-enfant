import { useEffect, useState } from "react";
import { api, type Newsletter } from "../api";

export function ActualitesPubliques() {
  const [liste, setListe] = useState<Newsletter[]>([]);

  useEffect(() => {
    api.newsletters().then((l) => setListe([...l].reverse())).catch(() => {});
  }, []);

  return (
    <div className="page-publique etroit">
      <header className="tete-page">
        <h1>Actualités</h1>
        <p>Les nouvelles de la crèche, pour les familles et les curieux.</p>
      </header>
      {liste.length === 0 ? (
        <p className="vide">Aucune actualité publiée pour l'instant.</p>
      ) : (
        <ul className="actus">
          {liste.map((n) => (
            <li key={n.id}>
              <article>
                <h2>{n.subject}</h2>
                <p>{n.content}</p>
              </article>
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}
