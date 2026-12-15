import { useCallback, useEffect, useState } from "react";
import { api, dateLongue, type AcceptationPreinscription, type Preinscription, type Section, type StatutPreinscription } from "../api";
import { useAuth } from "../auth";
import { Entete } from "../components/Entete";
import { Erreur } from "../components/Erreur";
import { useErreur } from "../useErreur";

const libelle: Record<StatutPreinscription, string> = {
  EN_ATTENTE: "À traiter",
  ACCEPTEE: "Acceptée",
  REFUSEE: "Refusée",
};
const classe: Record<StatutPreinscription, string> = {
  EN_ATTENTE: "badge-signalee",
  ACCEPTEE: "badge-justifiee",
  REFUSEE: "badge-non_justifiee",
};

export function Preinscriptions() {
  const token = useAuth().session!.token;
  const { erreur, setErreur, gerer } = useErreur();
  const [liste, setListe] = useState<Preinscription[]>([]);
  const [sections, setSections] = useState<Section[]>([]);
  const [acces, setAcces] = useState<{ demande: Preinscription; r: AcceptationPreinscription } | null>(null);

  const charger = useCallback(() => {
    api.preinscriptions(token).then(setListe).catch(gerer);
  }, [token, gerer]);
  useEffect(() => {
    charger();
    api.site.sections().then(setSections).catch(() => {});
  }, [charger]);

  async function accepter(p: Preinscription) {
    setErreur(null);
    try {
      const r = await api.accepterPreinscription(token, p.idU);
      setAcces({ demande: p, r });
      charger();
    } catch (e) {
      gerer(e);
    }
  }

  async function refuser(p: Preinscription) {
    if (!confirm(`Refuser la demande pour ${p.firstName} ${p.lastName} ?`)) return;
    try {
      await api.refuserPreinscription(token, p.idU);
      charger();
    } catch (e) {
      gerer(e);
    }
  }

  async function supprimer(p: Preinscription) {
    if (!confirm(`Supprimer définitivement la demande pour ${p.firstName} ${p.lastName} ?`)) return;
    try {
      await api.supprimerPreinscription(token, p.idU);
      charger();
    } catch (e) {
      gerer(e);
    }
  }

  const aTraiter = liste.filter((p) => p.statut === "EN_ATTENTE").length;

  return (
    <>
      <Entete titre="Préinscriptions" />
      <main className="page etroite">
        <div className="bandeau">
          <h2>Demandes reçues</h2>
          {aTraiter > 0 && (
            <p>
              <strong>{aTraiter}</strong> à traiter
            </p>
          )}
        </div>
        <Erreur message={erreur} />

        {acces && (
          <section className="panneau acces" role="status" aria-labelledby="titre-acces">
            <h2 id="titre-acces">
              {acces.demande.firstName} est inscrit(e)
            </h2>
            {acces.r.compteExistant ? (
              <p>
                L'enfant a été ajouté au compte existant <strong>{acces.r.username}</strong>. La famille utilise ses identifiants habituels.
              </p>
            ) : (
              <>
                <p>Transmettez ces identifiants à la famille. Le mot de passe ne sera plus affiché après fermeture.</p>
                <dl className="identifiants">
                  <dt>Identifiant</dt>
                  <dd>{acces.r.username}</dd>
                  <dt>Mot de passe provisoire</dt>
                  <dd>{acces.r.motDePasseProvisoire}</dd>
                </dl>
              </>
            )}
            <button className="principal" onClick={() => setAcces(null)}>
              J'ai noté les identifiants
            </button>
          </section>
        )}

        {liste.length === 0 ? (
          <p className="vide">Aucune demande reçue. Celles du formulaire de préinscription du site arriveront ici.</p>
        ) : (
          <ul className="liste-lignes">
            {liste.map((p) => (
              <li key={p.idU} className={p.statut === "EN_ATTENTE" ? "ligne absence-signalee" : "ligne"}>
                <div>
                  <p className="ligne-titre">
                    {p.firstName} {p.lastName}
                    {p.birth ? `, né(e) le ${dateLongue(p.birth.slice(0, 10)).replace(/^\S+\s/, "")}` : ""}
                  </p>
                  <p className="ligne-detail">
                    {sections.find((s) => s.id === p.sectionId)?.nom ?? "Section non précisée"}. Parent : {p.firstNameP}{" "}
                    {p.lastNameP}, <a href={`mailto:${p.email}`}>{p.email}</a>, {p.telephone}
                  </p>
                  {p.message && <p className="carte-texte message-texte">{p.message}</p>}
                </div>
                <span className={`badge ${classe[p.statut]}`}>{libelle[p.statut]}</span>
                <div className="ligne-actions">
                  {p.statut === "EN_ATTENTE" && (
                    <>
                      <button className="petit" onClick={() => accepter(p)}>
                        Accepter et créer le compte
                      </button>
                      <button className="petit secondaire" onClick={() => refuser(p)}>
                        Refuser
                      </button>
                    </>
                  )}
                  <button className="lien danger" onClick={() => supprimer(p)}>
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
