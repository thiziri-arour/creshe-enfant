import { useEffect, useState } from "react";
import { api, type MembreEquipe } from "../api";

const teintes = ["#ffc93c", "#bfe3d0", "#c9d8f5", "#f7c9c0", "#e2d4f2", "#fde4a8"];

export function Equipe() {
  const [membres, setMembres] = useState<MembreEquipe[]>([]);

  useEffect(() => {
    api.site.equipe().then(setMembres).catch(() => {});
  }, []);

  return (
    <div className="page-publique">
      <header className="tete-page">
        <h1>L'équipe</h1>
        <p>Des professionnelles et professionnels de la petite enfance, formés et présents au quotidien.</p>
      </header>
      {membres.length === 0 ? (
        <p className="vide">La présentation de l'équipe arrive bientôt.</p>
      ) : (
        <ul className="equipe">
          {membres.map((m, i) => (
            <li key={m.id}>
              {m.photoUrl ? (
                <img className="portrait" src={m.photoUrl} alt="" />
              ) : (
                <span className="portrait" style={{ background: teintes[i % teintes.length] }} aria-hidden="true">
                  {m.prenom.charAt(0)}
                  {m.nom?.charAt(0)}
                </span>
              )}
              <h2>
                {m.prenom} {m.nom}
              </h2>
              <p className="role">{m.role}</p>
              {m.bio && <p>{m.bio}</p>}
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}
