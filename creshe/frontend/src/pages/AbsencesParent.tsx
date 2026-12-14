import { useCallback, useEffect, useState, type FormEvent } from "react";
import { api, aujourdhuiIso, dateLongue, type Absence, type EnfantResume } from "../api";
import { useAuth } from "../auth";
import { Entete } from "../components/Entete";
import { Erreur } from "../components/Erreur";
import { useErreur } from "../useErreur";
import { libelleStatut } from "./AbsencesEducateur";

export function AbsencesParent() {
  const { session } = useAuth();
  const token = session!.token;
  const { erreur, setErreur, gerer } = useErreur();
  const [enfants, setEnfants] = useState<EnfantResume[]>([]);
  const [absences, setAbsences] = useState<Absence[]>([]);
  const [enfantId, setEnfantId] = useState("");
  const [date, setDate] = useState(aujourdhuiIso());
  const [raison, setRaison] = useState("");
  const [confirmation, setConfirmation] = useState<string | null>(null);

  const charger = useCallback(async () => {
    try {
      const liste = await api.enfantsDuParent(token, session!.username);
      setEnfants(liste);
      if (liste.length === 1) setEnfantId(String(liste[0].idEn));
      const toutes = (await Promise.all(liste.map((e) => api.absencesEnfant(token, e.idEn)))).flat();
      setAbsences(toutes.sort((a, b) => b.date.localeCompare(a.date)));
    } catch (e) {
      gerer(e);
    }
  }, [token, session, gerer]);

  useEffect(() => {
    charger();
  }, [charger]);

  async function signaler(e: FormEvent) {
    e.preventDefault();
    setErreur(null);
    setConfirmation(null);
    try {
      const a = await api.declarerAbsence(token, { enfantId: Number(enfantId), date, raison });
      setConfirmation(`Absence de ${a.enfantNom.split(" ")[0]} signalée pour ${dateLongue(a.date)}. La crèche va la traiter.`);
      setRaison("");
      charger();
    } catch (err) {
      gerer(err);
    }
  }

  async function annuler(a: Absence) {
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
      <main className="page etroite">
        <section className="panneau" aria-labelledby="titre-signaler">
          <h2 id="titre-signaler">Signaler une absence</h2>
          <p className="aide">Prévenez la crèche dès que vous savez que votre enfant ne viendra pas.</p>
          {enfants.length === 0 ? (
            <p className="vide">Aucun enfant n'est rattaché à votre compte.</p>
          ) : (
            <form onSubmit={signaler}>
              <label>
                Enfant
                <select value={enfantId} onChange={(e) => setEnfantId(e.target.value)} required>
                  <option value="">Choisir un enfant</option>
                  {enfants.map((e) => (
                    <option key={e.idEn} value={e.idEn}>
                      {e.firstName}
                    </option>
                  ))}
                </select>
              </label>
              <label>
                Jour d'absence
                <input type="date" min={aujourdhuiIso()} value={date} onChange={(e) => setDate(e.target.value)} required />
              </label>
              <label>
                Motif
                <input value={raison} onChange={(e) => setRaison(e.target.value)} placeholder="Ex. : fièvre, rendez-vous médical" />
              </label>
              <button className="principal">Signaler l'absence</button>
            </form>
          )}
          {confirmation && (
            <p className="succes" role="status">
              {confirmation}
            </p>
          )}
          <Erreur message={erreur} />
        </section>

        <section aria-labelledby="titre-historique">
          <h2 id="titre-historique">Absences enregistrées</h2>
          {absences.length === 0 ? (
            <p className="vide">Aucune absence enregistrée pour vos enfants.</p>
          ) : (
            <ul className="liste-lignes">
              {absences.map((a) => (
                <li key={a.id} className="ligne">
                  <div>
                    <p className="ligne-titre">
                      {a.enfantNom.split(" ")[0]}, {dateLongue(a.date)}
                    </p>
                    <p className="ligne-detail">{a.raison || "Sans motif"}</p>
                  </div>
                  <span className={`badge badge-${a.statut.toLowerCase()}`}>
                    {a.statut === "SIGNALEE" ? "Signalée" : libelleStatut[a.statut]}
                  </span>
                  {a.statut === "SIGNALEE" && (
                    <div className="ligne-actions">
                      <button className="lien" onClick={() => annuler(a)}>
                        Annuler le signalement
                      </button>
                    </div>
                  )}
                </li>
              ))}
            </ul>
          )}
        </section>
      </main>
    </>
  );
}
