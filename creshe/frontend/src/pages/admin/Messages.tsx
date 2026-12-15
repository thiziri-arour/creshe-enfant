import { useCallback, useEffect, useState } from "react";
import { api, type MessageContact } from "../../api";
import { useAuth } from "../../auth";
import { Entete } from "../../components/Entete";
import { Erreur } from "../../components/Erreur";
import { useErreur } from "../../useErreur";

const quand = (iso: string) =>
  new Date(iso).toLocaleString("fr-FR", { weekday: "long", day: "numeric", month: "long", hour: "2-digit", minute: "2-digit" });

export function Messages() {
  const token = useAuth().session!.token;
  const { erreur, gerer } = useErreur();
  const [liste, setListe] = useState<MessageContact[]>([]);

  const charger = useCallback(() => {
    api.messages(token).then(setListe).catch(gerer);
  }, [token, gerer]);
  useEffect(charger, [charger]);

  async function lu(m: MessageContact) {
    try {
      const maj = await api.marquerLu(token, m.id);
      setListe((l) => l.map((x) => (x.id === maj.id ? maj : x)));
    } catch (e) {
      gerer(e);
    }
  }

  async function supprimer(m: MessageContact) {
    if (!confirm(`Supprimer le message de ${m.nom} ?`)) return;
    try {
      await api.supprimerMessage(token, m.id);
      charger();
    } catch (e) {
      gerer(e);
    }
  }

  const nonLus = liste.filter((m) => !m.lu).length;

  return (
    <>
      <Entete titre="Messages" />
      <main className="page etroite">
        <div className="bandeau">
          <h2>Messages reçus par le site</h2>
          {nonLus > 0 && (
            <p>
              <strong>{nonLus}</strong> {nonLus > 1 ? "non lus" : "non lu"}
            </p>
          )}
        </div>
        <Erreur message={erreur} />
        {liste.length === 0 ? (
          <p className="vide">Aucun message pour l'instant. Ceux du formulaire de contact arriveront ici.</p>
        ) : (
          <ul className="liste-lignes">
            {liste.map((m) => (
              <li key={m.id} className={m.lu ? "ligne" : "ligne absence-signalee"}>
                <div>
                  <p className="ligne-titre">{m.nom}</p>
                  <p className="ligne-detail">
                    <a href={`mailto:${m.email}`}>{m.email}</a>
                    {m.telephone ? `, ${m.telephone}` : ""}. Reçu {quand(m.recuLe)}
                  </p>
                </div>
                {!m.lu && <span className="badge badge-signalee">Nouveau</span>}
                <p className="carte-texte message-texte">{m.message}</p>
                <div className="ligne-actions">
                  {!m.lu && (
                    <button className="petit" onClick={() => lu(m)}>
                      Marquer comme lu
                    </button>
                  )}
                  <button className="lien danger" onClick={() => supprimer(m)}>
                    Supprimer
                  </button>
                </div>
              </li>
            ))}
          </ul>
        )}
      </main>
    </>
  );
}
