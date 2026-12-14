import { useCallback, useEffect, useState } from "react";
import { api, ApiError, heure, jour, type EnfantResume, type NotificationPointage, type Pointage } from "../api";
import { useAuth } from "../auth";
import { Entete } from "../components/Entete";
import { useNotifications } from "../useNotifications";

function phraseStatut(e: EnfantResume, dernier?: Pointage) {
  if (e.statut === "PRESENT") return `${e.firstName} est à la crèche${dernier ? ` depuis ${heure(dernier.horodatage)}` : ""}.`;
  if (e.statut === "PARTI") return `${e.firstName} a quitté la crèche${dernier ? ` à ${heure(dernier.horodatage)}` : ""}.`;
  if (e.statut === "ABSENT") return `${e.firstName} est absent(e) aujourd'hui.`;
  return `${e.firstName} n'est pas encore arrivé(e) aujourd'hui.`;
}

export function EspaceParent() {
  const { session, deconnecter } = useAuth();
  const token = session!.token;
  const [enfants, setEnfants] = useState<EnfantResume[]>([]);
  const [historiques, setHistoriques] = useState<Record<number, Pointage[]>>({});
  const [alertes, setAlertes] = useState<NotificationPointage[]>([]);
  const [bandeau, setBandeau] = useState<NotificationPointage | null>(null);
  const [erreur, setErreur] = useState<string | null>(null);

  const charger = useCallback(async () => {
    try {
      const liste = await api.enfantsDuParent(token, session!.username);
      setEnfants(liste);
      const h = await Promise.all(liste.map((e) => api.historique(token, e.idEn)));
      setHistoriques(Object.fromEntries(liste.map((e, i) => [e.idEn, h[i]])));
    } catch (e) {
      if (e instanceof ApiError && e.status === 401) return deconnecter();
      setErreur(e instanceof ApiError ? e.message : "Le serveur ne répond pas.");
    }
  }, [token, session, deconnecter]);

  useEffect(() => {
    charger();
  }, [charger]);

  const surPointage = useCallback(
    (n: NotificationPointage) => {
      setAlertes((a) => [n, ...a].slice(0, 20));
      setBandeau(n);
      charger();
    },
    [charger],
  );
  const etat = useNotifications(token, surPointage);

  useEffect(() => {
    if (!bandeau) return;
    const t = setTimeout(() => setBandeau(null), 6000);
    return () => clearTimeout(t);
  }, [bandeau]);

  return (
    <>
      <Entete titre="Mes enfants" etat={etat} />
      {bandeau && (
        <div className={`alerte-direct ${bandeau.type === "ARRIVEE" ? "arrivee" : "depart"}`} role="status" aria-live="polite">
          <strong>{heure(bandeau.horodatage)}</strong> {bandeau.message}
        </div>
      )}
      <main className="parent">
        {erreur && (
          <p className="erreur" role="alert">
            {erreur}
          </p>
        )}
        {enfants.length === 0 && !erreur && (
          <p className="vide">Aucun enfant n'est encore rattaché à votre compte. La crèche s'en occupe lors de l'inscription.</p>
        )}
        {enfants.map((e) => {
          const h = historiques[e.idEn] ?? [];
          return (
            <article key={e.idEn} className={`enfant statut-${e.statut.toLowerCase()}`}>
              <p className="phrase">{phraseStatut(e, h[0])}</p>
              <h2>Derniers pointages de {e.firstName}</h2>
              {h.length === 0 ? (
                <p className="vide">Aucun pointage enregistré pour l'instant.</p>
              ) : (
                <ol className="historique">
                  {h.slice(0, 10).map((p) => (
                    <li key={p.id}>
                      <span className="quand">
                        {jour(p.horodatage)}, {heure(p.horodatage)}
                      </span>
                      <span className={p.type === "ARRIVEE" ? "j-arrivee" : "j-depart"}>
                        {p.type === "ARRIVEE" ? "Arrivée" : "Départ"}
                      </span>
                    </li>
                  ))}
                </ol>
              )}
            </article>
          );
        })}

        <section className="alertes" aria-labelledby="titre-alertes">
          <h2 id="titre-alertes">Alertes reçues</h2>
          {alertes.length === 0 ? (
            <p className="vide">Vous serez prévenu(e) ici dès qu'une éducatrice pointe l'arrivée ou le départ de votre enfant.</p>
          ) : (
            <ul>
              {alertes.map((a, i) => (
                <li key={`${a.horodatage}-${i}`}>
                  <time dateTime={a.horodatage}>{heure(a.horodatage)}</time> {a.message}
                </li>
              ))}
            </ul>
          )}
        </section>
      </main>
    </>
  );
}
