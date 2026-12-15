import { useEffect, useState } from "react";
import { api, type Section, type ThemeProgramme } from "../api";
import { useInfos } from "./GabaritPublic";

export function Programme() {
  const infos = useInfos();
  const [sections, setSections] = useState<Section[]>([]);
  const [themes, setThemes] = useState<ThemeProgramme[]>([]);

  useEffect(() => {
    api.site.sections().then(setSections).catch(() => {});
    api.site.programme().then(setThemes).catch(() => {});
  }, []);

  const etapes = (infos.journeeType ?? "")
    .split("\n")
    .map((l) => l.trim())
    .filter(Boolean)
    .map((l) => {
      const [heure, ...reste] = l.split(/\s+[–-]\s+/);
      return { heure, texte: reste.join(" – ") };
    });
  const communs = themes.filter((t) => !t.section);

  return (
    <div className="page-publique">
      <header className="tete-page">
        <h1>Le programme</h1>
        <p>Jouer, bouger, parler, essayer seul : ce que les enfants vivent chez nous, section par section.</p>
      </header>

      {etapes.length > 0 && (
        <section className="bande" aria-labelledby="titre-journee">
          <h2 id="titre-journee" className="titre-section">
            Une journée type
          </h2>
          <ol className="journee">
            {etapes.map((e, i) => (
              <li key={i}>
                <span className="heure">{e.heure}</span>
                <span>{e.texte}</span>
              </li>
            ))}
          </ol>
        </section>
      )}

      {sections.map((s) => {
        const liste = themes.filter((t) => t.section?.id === s.id);
        return (
          <section key={s.id} className="bande" aria-labelledby={`section-${s.id}`}>
            <h2 id={`section-${s.id}`} className="titre-section">
              {s.nom} <span className="age-titre">{s.trancheAge}</span>
            </h2>
            {s.description && <p className="texte-long">{s.description}</p>}
            {liste.length > 0 && (
              <ul className="themes">
                {liste.map((t) => (
                  <li key={t.id}>
                    <h3>{t.titre}</h3>
                    <p>{t.description}</p>
                  </li>
                ))}
              </ul>
            )}
          </section>
        );
      })}

      {communs.length > 0 && (
        <section className="bande">
          <h2 className="titre-section">Pour tous les âges</h2>
          <ul className="themes">
            {communs.map((t) => (
              <li key={t.id}>
                <h3>{t.titre}</h3>
                <p>{t.description}</p>
              </li>
            ))}
          </ul>
        </section>
      )}

      {etapes.length === 0 && themes.length === 0 && <p className="vide">Le programme sera bientôt en ligne.</p>}
    </div>
  );
}
