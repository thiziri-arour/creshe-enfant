import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { api, dateLongue, type Evenement, type Section } from "../api";
import { useInfos } from "./GabaritPublic";
import { Chemin } from "./Illustration";

const engagements = [
  {
    titre: "Une référente pour chaque enfant",
    texte: "La même personne l'accueille le matin, le connaît par cœur et vous raconte sa journée le soir.",
  },
  {
    titre: "Des petits groupes",
    texte: "Trois sections par âge, pour que chacun avance à son rythme, sans brûler les étapes.",
  },
  {
    titre: "Vous suivez sa journée",
    texte: "Arrivée, départ, absences : votre espace famille vous prévient en direct sur votre téléphone.",
  },
];

export function Accueil() {
  const infos = useInfos();
  const [sections, setSections] = useState<Section[]>([]);
  const [evenements, setEvenements] = useState<Evenement[]>([]);

  useEffect(() => {
    api.site.sections().then(setSections).catch(() => {});
    api
      .evenements()
      .then((l) => {
        const aujourdhui = new Date().toISOString().slice(0, 10);
        setEvenements(l.filter((e) => e.date && e.date >= aujourdhui).sort((a, b) => a.date!.localeCompare(b.date!)).slice(0, 3));
      })
      .catch(() => {});
  }, []);

  return (
    <>
      <section className="accueil-hero">
        <div className="hero-texte">
          <h1>{infos.slogan ?? "Grandir à son rythme, entouré de douceur"}</h1>
          <p className="hero-intro">
            {infos.nom ?? "Notre crèche"} accueille les enfants de 3 mois à 5 ans
            {infos.adresse ? `, ${infos.adresse.split(",").slice(-2).join(",").trim()}` : ""}.
          </p>
          <div className="hero-actions">
            <Link className="bouton-plein grand" to="/preinscription">
              Demander une place
            </Link>
            <Link className="lien-fort" to="/programme">
              Découvrir une journée chez nous
            </Link>
          </div>
        </div>
        <Chemin />
      </section>

      <section className="bande" aria-labelledby="titre-engagements">
        <h2 id="titre-engagements" className="titre-section">
          Ce qui compte pour nous
        </h2>
        <ul className="engagements">
          {engagements.map((e) => (
            <li key={e.titre}>
              <h3>{e.titre}</h3>
              <p>{e.texte}</p>
            </li>
          ))}
        </ul>
      </section>

      {infos.presentation && (
        <section className="bande presentation">
          <h2 className="titre-section">La maison</h2>
          <div className="texte-long">
            {infos.presentation.split("\n\n").map((p, i) => (
              <p key={i}>{p}</p>
            ))}
          </div>
        </section>
      )}

      {sections.length > 0 && (
        <section className="bande" aria-labelledby="titre-sections">
          <h2 id="titre-sections" className="titre-section">
            Trois sections, trois âges
          </h2>
          <ol className="sections-age">
            {sections.map((s) => (
              <li key={s.id}>
                <p className="age">{s.trancheAge}</p>
                <h3>{s.nom}</h3>
                <p>{s.description}</p>
                {s.capacite ? <p className="detail">{s.capacite} places</p> : null}
              </li>
            ))}
          </ol>
        </section>
      )}

      {evenements.length > 0 && (
        <section className="bande" aria-labelledby="titre-evenements">
          <h2 id="titre-evenements" className="titre-section">
            Bientôt à la crèche
          </h2>
          <ul className="liste-agenda">
            {evenements.map((e) => (
              <li key={e.idE}>
                <p className="agenda-date">{dateLongue(e.date!)}</p>
                <div>
                  <h3>{e.name}</h3>
                  <p>{e.description}</p>
                </div>
              </li>
            ))}
          </ul>
          <Link className="lien-fort" to="/agenda">
            Voir tout l'agenda
          </Link>
        </section>
      )}

      <section className="appel">
        <h2>Une place pour votre enfant ?</h2>
        <p>Remplissez la demande en ligne : nous vous rappelons sous une semaine pour organiser une visite.</p>
        <Link className="bouton-plein grand" to="/preinscription">
          Faire une demande de préinscription
        </Link>
      </section>
    </>
  );
}
