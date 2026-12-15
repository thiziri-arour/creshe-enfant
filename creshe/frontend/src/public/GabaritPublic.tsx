import { useEffect, useState } from "react";
import { Link, NavLink, Outlet, useLocation, useOutletContext } from "react-router-dom";
import { api, type InfosCreche } from "../api";
import { accueilPour, useAuth } from "../auth";
import "./site.css";

const liens = [
  { to: "/programme", texte: "Programme" },
  { to: "/equipe", texte: "L'équipe" },
  { to: "/agenda", texte: "Agenda" },
  { to: "/actualites", texte: "Actualités" },
  { to: "/contact", texte: "Contact" },
];

/** Infos de la crèche, partagées par toutes les pages publiques. */
export const useInfos = () => useOutletContext<InfosCreche>();

export function GabaritPublic() {
  const { session } = useAuth();
  const [infos, setInfos] = useState<InfosCreche>({});
  const [menuOuvert, setMenuOuvert] = useState(false);
  const { pathname } = useLocation();

  useEffect(() => {
    api.site.infos().then(setInfos).catch(() => {});
  }, []);

  useEffect(() => {
    setMenuOuvert(false);
    window.scrollTo(0, 0);
  }, [pathname]);

  const nom = infos.nom ?? "La crèche";

  return (
    <div className="site">
      <a className="evitement" href="#contenu">
        Aller au contenu
      </a>
      <header className="site-entete">
        <Link to="/" className="site-logo">
          <Empreintes />
          <span>{nom}</span>
        </Link>
        <button
          className="site-burger"
          aria-expanded={menuOuvert}
          aria-controls="site-menu"
          onClick={() => setMenuOuvert((o) => !o)}
        >
          Menu
        </button>
        <nav id="site-menu" className={menuOuvert ? "ouvert" : ""} aria-label="Site de la crèche">
          <ul>
            {liens.map((l) => (
              <li key={l.to}>
                <NavLink to={l.to}>{l.texte}</NavLink>
              </li>
            ))}
          </ul>
          <Link className="bouton-contour" to="/preinscription">
            Préinscription
          </Link>
          <Link className="bouton-plein" to={session ? accueilPour(session.role) : "/connexion"}>
            {session ? "Mon espace" : "Espace famille"}
          </Link>
        </nav>
      </header>

      <main id="contenu">
        <Outlet context={infos} />
      </main>

      <footer className="site-pied">
        <div>
          <p className="pied-nom">{nom}</p>
          {infos.slogan && <p>{infos.slogan}</p>}
        </div>
        <div>
          <p className="pied-titre">Nous trouver</p>
          {infos.adresse && <p>{infos.adresse}</p>}
          {infos.telephone && (
            <p>
              <a href={`tel:${infos.telephone.replace(/\s/g, "")}`}>{infos.telephone}</a>
            </p>
          )}
          {infos.email && (
            <p>
              <a href={`mailto:${infos.email}`}>{infos.email}</a>
            </p>
          )}
        </div>
        <div>
          <p className="pied-titre">Horaires</p>
          <p>{infos.horaires ?? "Horaires bientôt disponibles"}</p>
        </div>
      </footer>
    </div>
  );
}

/** Deux petites empreintes de pas : le motif de la crèche. */
export function Empreintes({ className = "empreintes" }: { className?: string }) {
  return (
    <svg className={className} viewBox="0 0 40 40" aria-hidden="true">
      <g fill="currentColor">
        <ellipse cx="13" cy="25" rx="5" ry="7.5" transform="rotate(-12 13 25)" />
        <circle cx="8.5" cy="14.5" r="1.6" />
        <circle cx="11.6" cy="12.8" r="1.6" />
        <circle cx="15" cy="13.2" r="1.5" />
        <ellipse cx="27" cy="17" rx="5" ry="7.5" transform="rotate(12 27 17)" />
        <circle cx="24.5" cy="6.2" r="1.5" />
        <circle cx="28" cy="5" r="1.6" />
        <circle cx="31.4" cy="6.6" r="1.6" />
      </g>
    </svg>
  );
}
