import { useCallback, useEffect, useMemo, useState, type FormEvent } from "react";
import { api, aujourdhuiIso, dateLongue, type Absence, type Enfant, type StatutAbsence } from "../api";
import { useAuth } from "../auth";
import { Entete } from "../components/Entete";
import { Erreur } from "../components/Erreur";
import { useErreur } from "../useErreur";

export const libelleStatut: Record<StatutAbsence, string> = {
  SIGNALEE: "À traiter",
  JUSTIFIEE: "Justifiée",
  NON_JUSTIFIEE: "Non justifiée",
};

export function AbsencesEducateur() {
  const token = useAuth().session!.token;
  const { erreur, setErreur, gerer } = useErreur();
  const [absences, setAbsences] = useState<Absence[]>([]);
  const [enfants, setEnfants] = useState<Enfant[]>([]);
  const [enfantId, setEnfantId] = useState("");
  const [date, setDate] = useState(aujourdhuiIso());
  const [raison, setRaison] = useState("");
  const [statut, setStatut] = useState<StatutAbsence>("NON_JUSTIFIEE");

  const charger = useCallback(() => {
    Promise.all([api.absences(token), api.enfants(token)])
      .then(([a, e]) => {
        setAbsences(a);
        setEnfants(e);
      })
      .catch(gerer);
  }, [token, gerer]);

  useEffect(charger, [charger]);

  // Regroupement par jour, du plus proche au plus lointain
  const parJour = useMemo(() => {
    const m = new Map<string, Absence[]>();
    for (const a of absences) m.set(a.date, [...(m.get(a.date) ?? []), a]);
    return [...m.entries()];
  }, [absences]);
  const aTraiter = absences.filter((a) => a.statut === "SIGNALEE").length;

  async function enregistrer(e: FormEvent) {
    e.preventDefault();
    setErreur(null);
    try {
      await api.declarerAbsence(token, { enfantId: Number(enfantId), date, raison, statut });
      setRaison("");
      charger();
    } catch (err) {
      gerer(err);
    }
  }

  async function changer(a: Absence, s: StatutAbsence) {
    try {
      const maj = await api.statutAbsence(token, a.id, s);
      setAbsences((l) => l.map((x) => (x.id === maj.id ? maj : x)));
    } catch (err) {
      gerer(err);
    }
  }

  async function supprimer(a: Absence) {
    if (!confirm(`Supprimer l'absence de ${a.enfantNom} du ${dateLongue(a.date)} ?`)) return;
    try {
      await api.supprimerAbsence(token, a.id);
      setAbsences((l) => l.filter((x) => x.id !== a.id));
    } catch (err) {
      gerer(err);
    }
  }

  return (
    <>
      <Entete titre="Absences" />
      <main className="page deux-colonnes">
        <section aria-labelledby="titre-liste">
          <div className="bandeau">
            <h2 id="titre-liste">Absences récentes et à venir</h2>
            {aTraiter > 0 && (
              <p>
                <strong>{aTraiter}</strong> {aTraiter > 1 ? "signalements à traiter" : "signalement à traiter"}
              </p>
            )}
          </div>
          <Erreur message={erreur} />
          {parJour.length === 0 ? (
            <p className="vide">Aucune absence sur les 30 derniers jours ni à venir.</p>
          ) : (
            parJour.map(([jour, liste]) => (
              <section key={jour} className="groupe-jour">
                <h3>{jour === aujourdhuiIso() ? "Aujourd'hui" : dateLongue(jour)}</h3>
                <ul className="liste-lignes">
                  {liste.map((a) => (
                    <li key={a.id} className={`ligne absence-${a.statut.toLowerCase()}`}>
                      <div>
                        <p className="ligne-titre">{a.enfantNom}</p>
                        <p className="ligne-detail">
                          {a.raison || "Sans motif"}, signalée par {a.signalePar}
                        </p>
                      </div>
                      <span className={`badge badge-${a.statut.toLowerCase()}`}>{libelleStatut[a.statut]}</span>
                      <div className="ligne-actions">
                        {a.statut !== "JUSTIFIEE" && (
                          <button className="petit" onClick={() => changer(a, "JUSTIFIEE")}>
                            Justifier
                          </button>
                        )}
                        {a.statut !== "NON_JUSTIFIEE" && (
                          <button className="petit secondaire" onClick={() => changer(a, "NON_JUSTIFIEE")}>
                            Non justifiée
                          </button>
                        )}
                        <button className="lien" onClick={() => supprimer(a)}>
                          Supprimer
                        </button>
                      </div>
                    </li>
                  ))}
                </ul>
              </section>
            ))
          )}
        </section>

        <aside className="panneau" aria-labelledby="titre-form">
          <h2 id="titre-form">Enregistrer une absence</h2>
          <form onSubmit={enregistrer}>
            <label>
              Enfant
              <select value={enfantId} onChange={(e) => setEnfantId(e.target.value)} required>
                <option value="">Choisir un enfant</option>
                {enfants.map((e) => (
                  <option key={e.idEn} value={e.idEn}>
                    {e.firstName} {e.lastName}
                  </option>
                ))}
              </select>
            </label>
            <label>
              Date
              <input type="date" value={date} onChange={(e) => setDate(e.target.value)} required />
            </label>
            <label>
              Motif
              <input value={raison} onChange={(e) => setRaison(e.target.value)} placeholder="Ex. : malade, vacances" />
            </label>
            <label>
              Statut
              <select value={statut} onChange={(e) => setStatut(e.target.value as StatutAbsence)}>
                <option value="NON_JUSTIFIEE">Non justifiée</option>
                <option value="JUSTIFIEE">Justifiée</option>
              </select>
            </label>
            <button className="principal">Enregistrer l'absence</button>
          </form>
        </aside>
      </main>
    </>
  );
}
