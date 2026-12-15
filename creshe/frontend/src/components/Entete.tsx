import { Link, NavLink } from "react-router-dom";
import { useAuth } from "../auth";
import type { EtatConnexion } from "../useNotifications";

const libelles: Record<EtatConnexion, string> = {
  connexion: "Connexion aux alertes…",
  connecte: "Alertes en direct",
  deconnecte: "Alertes indisponibles",
};

const liensParent = [
  { to: "/parent", texte: "Mes enfants" },
  { to: "/parent/absences", texte: "Absences" },
  { to: "/parent/activites", texte: "Activités" },
  { to: "/parent/actualites", texte: "Actualités" },
];

const liensPersonnel = [
  { to: "/educateur", texte: "Accueil" },
  { to: "/educateur/absences", texte: "Absences" },
  { to: "/educateur/activites", texte: "Activités" },
  { to: "/educateur/actualites", texte: "Actualités" },
];

export function Entete({ titre, etat }: { titre: string; etat?: EtatConnexion }) {
  const { session, deconnecter } = useAuth();
  const liens =
    session?.role === "PARENT"
      ? liensParent
      : session?.role === "ADMIN"
        ? [
            ...liensPersonnel,
            { to: "/educateur/preinscriptions", texte: "Préinscriptions" },
            { to: "/educateur/messages", texte: "Messages" },
            { to: "/educateur/site", texte: "Site public" },
          ]
        : liensPersonnel;

  return (
    <header className="entete">
      <div className="entete-haut">
        <span className="pastille" aria-hidden="true" />
        <h1>{titre}</h1>
        {etat && (
          <p className={`direct direct-${etat}`} role="status">
            {libelles[etat]}
          </p>
        )}
        <Link className="lien" to="/">
          Voir le site
        </Link>
        <p className="qui">{session?.username}</p>
        <button className="lien" onClick={deconnecter}>
          Se déconnecter
        </button>
      </div>
      <nav aria-label="Navigation principale">
        <ul>
          {liens.map((l) => (
            <li key={l.to}>
              <NavLink to={l.to} end>
                {l.texte}
              </NavLink>
            </li>
          ))}
        </ul>
      </nav>
    </header>
  );
}
