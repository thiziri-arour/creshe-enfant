import { useCallback, useEffect, useMemo, useState } from "react";
import { api, ApiError, heure, jour, type Absence, type Enfant, type NotificationPointage, type Pointage, type TypePointage } from "../api";
import { useAuth } from "../auth";
import { Entete } from "../components/Entete";
import { useNotifications } from "../useNotifications";

export function EspaceEducateur() {
  const { session, deconnecter } = useAuth();
  const token = session!.token;
  const [enfants, setEnfants] = useState<Enfant[]>([]);
  const [journal, setJournal] = useState<Pointage[]>([]);
  const [absents, setAbsents] = useState<Map<number, Absence>>(new Map());
  const [erreur, setErreur] = useState<string | null>(null);
  const [enCours, setEnCours] = useState<number | null>(null);
  const [qr, setQr] = useState<{ enfant: Enfant; url: string } | null>(null);

  const gererErreur = useCallback(
    (e: unknown) => {
      if (e instanceof ApiError && e.status === 401) return deconnecter();
      setErreur(e instanceof ApiError ? e.message : "Le serveur ne répond pas.");
    },
    [deconnecter],
  );

  const charger = useCallback(async () => {
    try {
      const [liste, duJour, absences] = await Promise.all([
        api.enfants(token),
        api.pointagesDuJour(token),
        api.absencesDuJour(token),
      ]);
      setEnfants(liste);
      setJournal(duJour);
      setAbsents(new Map(absences.map((a) => [a.enfantId, a])));
    } catch (e) {
      gererErreur(e);
    }
  }, [token, gererErreur]);

  useEffect(() => {
    charger();
  }, [charger]);

  // Un pointage fait par une collègue apparaît aussi ici, en direct.
  const surPointage = useCallback((_n: NotificationPointage) => {
    api.pointagesDuJour(token).then(setJournal).catch(() => {});
  }, [token]);
  const etat = useNotifications(token, surPointage);

  // Dernier pointage du jour par enfant (le journal est trié du plus récent au plus ancien)
  const dernier = useMemo(() => {
    const m = new Map<number, Pointage>();
    for (const p of journal) if (!m.has(p.enfantId)) m.set(p.enfantId, p);
    return m;
  }, [journal]);

  async function pointer(enfant: Enfant, type: TypePointage) {
    setErreur(null);
    setEnCours(enfant.idEn);
    try {
      const p = await api.pointer(token, enfant.idEn, type);
      setJournal((j) => [p, ...j.filter((x) => x.id !== p.id)]);
    } catch (e) {
      gererErreur(e);
    } finally {
      setEnCours(null);
    }
  }

  async function afficherQr(enfant: Enfant) {
    try {
      const blob = await api.qrCode(token, enfant.idEn);
      setQr({ enfant, url: URL.createObjectURL(blob) });
    } catch (e) {
      gererErreur(e);
    }
  }

  const presents = enfants.filter((e) => dernier.get(e.idEn)?.type === "ARRIVEE").length;

  return (
    <>
      <Entete titre="Accueil des enfants" etat={etat} />
      <main className="educateur">
        <section aria-labelledby="titre-casiers">
          <div className="bandeau">
            <h2 id="titre-casiers">{jour(new Date().toISOString())}</h2>
            <p>
              <strong>{presents}</strong> sur {enfants.length} {enfants.length > 1 ? "enfants présents" : "enfant présent"}
            </p>
          </div>
          {erreur && (
            <p className="erreur" role="alert">
              {erreur}
            </p>
          )}
          {enfants.length === 0 ? (
            <p className="vide">Aucun enfant inscrit pour l'instant. Ajoutez-en depuis l'API pour commencer le pointage.</p>
          ) : (
            <ul className="casiers">
              {enfants.map((enfant) => {
                const p = dernier.get(enfant.idEn);
                const present = p?.type === "ARRIVEE";
                const absence = !p ? absents.get(enfant.idEn) : undefined;
                return (
                  <li key={enfant.idEn} className={`casier ${present ? "present" : p ? "parti" : absence ? "absent" : ""}`}>
                    <div className="etiquette">
                      <span className="initiale" aria-hidden="true">
                        {enfant.firstName.charAt(0)}
                      </span>
                      <div>
                        <p className="prenom">{enfant.firstName}</p>
                        <p className="nom">{enfant.lastName}</p>
                      </div>
                    </div>
                    <p className="etat">
                      {present
                        ? `Arrivé(e) à ${heure(p!.horodatage)}`
                        : p
                          ? `Parti(e) à ${heure(p.horodatage)}`
                          : absence
                            ? `Absent(e)${absence.raison ? ` : ${absence.raison}` : ""}`
                            : "Pas encore arrivé(e)"}
                    </p>
                    <div className="actions">
                      {present ? (
                        <button className="depart" disabled={enCours === enfant.idEn} onClick={() => pointer(enfant, "DEPART")}>
                          Pointer le départ
                        </button>
                      ) : (
                        <button className="arrivee" disabled={enCours === enfant.idEn} onClick={() => pointer(enfant, "ARRIVEE")}>
                          Pointer l'arrivée
                        </button>
                      )}
                      <button className="lien" onClick={() => afficherQr(enfant)}>
                        QR code
                      </button>
                    </div>
                  </li>
                );
              })}
            </ul>
          )}
        </section>

        <aside className="journal" aria-labelledby="titre-journal">
          <h2 id="titre-journal">Journal du jour</h2>
          {journal.length === 0 ? (
            <p className="vide">Les arrivées et départs pointés aujourd'hui s'afficheront ici.</p>
          ) : (
            <ol>
              {journal.map((p) => (
                <li key={p.id} className={p.type === "ARRIVEE" ? "j-arrivee" : "j-depart"}>
                  <time dateTime={p.horodatage}>{heure(p.horodatage)}</time>
                  <span>
                    {p.enfantNom} {p.type === "ARRIVEE" ? "est arrivé(e)" : "est parti(e)"}
                  </span>
                </li>
              ))}
            </ol>
          )}
        </aside>
      </main>

      {qr && (
        <div className="voile" role="dialog" aria-modal="true" aria-label={`QR code de ${qr.enfant.firstName}`} onClick={() => setQr(null)}>
          <div className="qr" onClick={(e) => e.stopPropagation()}>
            <img src={qr.url} alt={`QR code de pointage de ${qr.enfant.firstName} ${qr.enfant.lastName}`} />
            <p>
              À imprimer sur le casier de <strong>{qr.enfant.firstName}</strong> : il sert à pointer l'enfant en le scannant.
            </p>
            <button className="principal" onClick={() => setQr(null)} autoFocus>
              Fermer
            </button>
          </div>
        </div>
      )}
    </>
  );
}
