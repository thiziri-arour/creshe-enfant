import { useCallback, useEffect, useState } from "react";
import { api, dateLongue, type Preinscription } from "../api";
import { useAuth } from "../auth";
import { Entete } from "../components/Entete";
import { Erreur } from "../components/Erreur";
import { useErreur } from "../useErreur";

export function Preinscriptions() {
  const token = useAuth().session!.token;
  const { erreur, gerer } = useErreur();
  const [liste, setListe] = useState<Preinscription[]>([]);

  const charger = useCallback(() => {
    api.preinscriptions(token).then(setListe).catch(gerer);
  }, [token, gerer]);

  useEffect(charger, [charger]);

  async function supprimer(p: Preinscription) {
    if (!confirm(`Supprimer la préinscription de ${p.firstName} ${p.lastName} ? Cette action est définitive.`)) return;
    try {
      await api.supprimerPreinscription(token, p.idU);
      charger();
    } catch (e) {
      gerer(e);
    }
  }

  return (
    <>
      <Entete titre="Préinscriptions" />
      <main className="page">
        <Erreur message={erreur} />
        {liste.length === 0 ? (
          <p className="vide">Aucune demande de préinscription reçue.</p>
        ) : (
          <div className="tableau-defilant">
            <table className="tableau">
              <thead>
                <tr>
                  <th scope="col">Enfant</th>
                  <th scope="col">Naissance</th>
                  <th scope="col">Section</th>
                  <th scope="col">Parent</th>
                  <th scope="col">Contact</th>
                  <th scope="col">Acompte</th>
                  <th scope="col">
                    <span className="visuellement-cache">Actions</span>
                  </th>
                </tr>
              </thead>
              <tbody>
                {liste.map((p) => (
                  <tr key={p.idU}>
                    <td>
                      {p.firstName} {p.lastName}
                    </td>
                    <td>{p.birth ? dateLongue(p.birth.slice(0, 10)) : "—"}</td>
                    <td>{p.section ?? "—"}</td>
                    <td>
                      {p.firstNameP} {p.lastNamep}
                    </td>
                    <td>
                      {p.email ?? "—"}
                      {p.num ? <br /> : null}
                      {p.num || null}
                    </td>
                    <td>
                      <span className={`badge ${p.prepaiment ? "badge-justifiee" : "badge-signalee"}`}>
                        {p.prepaiment ? "Payé" : "En attente"}
                      </span>
                    </td>
                    <td>
                      <button className="lien danger" onClick={() => supprimer(p)}>
                        Supprimer
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </main>
    </>
  );
}
