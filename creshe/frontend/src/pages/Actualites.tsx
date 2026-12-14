import { useCallback, useEffect, useState, type FormEvent } from "react";
import { api, type Newsletter } from "../api";
import { useAuth } from "../auth";
import { Entete } from "../components/Entete";
import { Erreur } from "../components/Erreur";
import { useErreur } from "../useErreur";

export function Actualites() {
  const { session } = useAuth();
  const token = session!.token;
  const estParent = session!.role === "PARENT";
  const { erreur, setErreur, gerer } = useErreur();
  const [actualites, setActualites] = useState<Newsletter[]>([]);
  const [sujet, setSujet] = useState("");
  const [contenu, setContenu] = useState("");
  const [info, setInfo] = useState<string | null>(null);

  const charger = useCallback(() => {
    api.newsletters().then((l) => setActualites([...l].reverse())).catch(gerer);
  }, [gerer]);

  useEffect(charger, [charger]);

  async function publier(e: FormEvent) {
    e.preventDefault();
    setErreur(null);
    try {
      const r = await api.publierNewsletter(token, sujet, contenu);
      setInfo(
        r.emailsEnvoyes > 0
          ? `Actualité publiée et envoyée par e-mail à ${r.emailsEnvoyes} ${r.emailsEnvoyes > 1 ? "personnes" : "personne"}.`
          : "Actualité publiée. Aucun e-mail envoyé : la messagerie n'est pas configurée ou aucun compte n'a d'adresse.",
      );
      setSujet("");
      setContenu("");
      charger();
    } catch (err) {
      gerer(err);
    }
  }

  async function supprimer(n: Newsletter) {
    if (!confirm(`Supprimer « ${n.subject} » ?`)) return;
    try {
      await api.supprimerNewsletter(token, n.id);
      charger();
    } catch (err) {
      gerer(err);
    }
  }

  return (
    <>
      <Entete titre="Actualités" />
      <main className={estParent ? "page etroite" : "page deux-colonnes"}>
        <section aria-label="Actualités publiées">
          <Erreur message={erreur} />
          {actualites.length === 0 ? (
            <p className="vide">
              {estParent ? "La crèche n'a encore rien publié." : "Rien de publié pour l'instant. Rédigez la première actualité."}
            </p>
          ) : (
            <ul className="actualites">
              {actualites.map((n) => (
                <li key={n.id}>
                  <article>
                    <h2>{n.subject}</h2>
                    <p className="carte-texte">{n.content}</p>
                    {!estParent && (
                      <button className="lien danger" onClick={() => supprimer(n)}>
                        Supprimer
                      </button>
                    )}
                  </article>
                </li>
              ))}
            </ul>
          )}
        </section>

        {!estParent && (
          <aside className="panneau" aria-labelledby="titre-rediger">
            <h2 id="titre-rediger">Rédiger une actualité</h2>
            <p className="aide">Elle s'affiche dans l'espace des parents et leur est envoyée par e-mail.</p>
            <form onSubmit={publier}>
              <label>
                Titre
                <input value={sujet} onChange={(e) => setSujet(e.target.value)} required />
              </label>
              <label>
                Message
                <textarea value={contenu} onChange={(e) => setContenu(e.target.value)} rows={6} required />
              </label>
              <button className="principal">Publier</button>
            </form>
            {info && (
              <p className="succes" role="status">
                {info}
              </p>
            )}
          </aside>
        )}
      </main>
    </>
  );
}
