import { useEffect, useState, type FormEvent } from "react";
import { Link } from "react-router-dom";
import { api, messageErreur, type DemandePreinscription, type Section } from "../api";

const vierge: DemandePreinscription = {
  firstName: "", lastName: "", birth: "", gender: "", sectionId: null,
  firstNameP: "", lastNameP: "", email: "", telephone: "", adress: "", message: "", siteWeb: "",
};

export function Preinscription() {
  const [sections, setSections] = useState<Section[]>([]);
  const [d, setD] = useState<DemandePreinscription>(vierge);
  const [envoyee, setEnvoyee] = useState(false);
  const [erreur, setErreur] = useState<string | null>(null);
  const [envoi, setEnvoi] = useState(false);

  useEffect(() => {
    api.site.sections().then(setSections).catch(() => {});
  }, []);

  const champ = (k: keyof DemandePreinscription) => ({
    value: (d[k] ?? "") as string,
    onChange: (e: { target: { value: string } }) => setD({ ...d, [k]: e.target.value }),
  });

  async function envoyer(e: FormEvent) {
    e.preventDefault();
    setErreur(null);
    setEnvoi(true);
    try {
      await api.deposerPreinscription(d);
      setEnvoyee(true);
    } catch (err) {
      setErreur(messageErreur(err));
    } finally {
      setEnvoi(false);
    }
  }

  if (envoyee) {
    return (
      <div className="page-publique etroit">
        <header className="tete-page">
          <h1>Demande envoyée</h1>
          <p>
            Merci ! Nous avons bien reçu la demande pour {d.firstName}. Nous vous appelons sous une semaine pour convenir
            d'une visite. Si une place est attribuée, vous recevrez vos identifiants de l'espace famille.
          </p>
        </header>
        <Link className="bouton-plein" to="/">
          Revenir à l'accueil
        </Link>
      </div>
    );
  }

  return (
    <div className="page-publique etroit">
      <header className="tete-page">
        <h1>Préinscription</h1>
        <p>Quelques informations pour préparer votre visite. La demande est gratuite et ne vous engage à rien.</p>
      </header>
      <form className="formulaire" onSubmit={envoyer}>
        <fieldset>
          <legend>Votre enfant</legend>
          <div className="duo">
            <label>
              Prénom
              <input {...champ("firstName")} required autoComplete="off" />
            </label>
            <label>
              Nom
              <input {...champ("lastName")} required autoComplete="off" />
            </label>
          </div>
          <div className="duo">
            <label>
              Date de naissance (ou prévue)
              <input type="date" {...champ("birth")} required />
            </label>
            <label>
              Section souhaitée
              <select
                value={d.sectionId ?? ""}
                onChange={(e) => setD({ ...d, sectionId: e.target.value ? Number(e.target.value) : null })}
              >
                <option value="">Je ne sais pas encore</option>
                {sections.map((s) => (
                  <option key={s.id} value={s.id}>
                    {s.nom} ({s.trancheAge})
                  </option>
                ))}
              </select>
            </label>
          </div>
        </fieldset>
        <fieldset>
          <legend>Vous</legend>
          <div className="duo">
            <label>
              Prénom
              <input {...champ("firstNameP")} required autoComplete="given-name" />
            </label>
            <label>
              Nom
              <input {...champ("lastNameP")} required autoComplete="family-name" />
            </label>
          </div>
          <div className="duo">
            <label>
              E-mail
              <input type="email" {...champ("email")} required autoComplete="email" />
            </label>
            <label>
              Téléphone
              <input type="tel" {...champ("telephone")} required autoComplete="tel" />
            </label>
          </div>
          <label>
            Adresse <span className="facultatif">(facultatif)</span>
            <input {...champ("adress")} autoComplete="street-address" />
          </label>
          <label>
            Un mot pour nous <span className="facultatif">(facultatif)</span>
            <textarea {...champ("message")} rows={3} placeholder="Date d'entrée souhaitée, jours de présence, questions…" />
          </label>
        </fieldset>
        <label className="piege" aria-hidden="true">
          Site web
          <input {...champ("siteWeb")} tabIndex={-1} autoComplete="off" />
        </label>
        {erreur && (
          <p className="erreur" role="alert">
            {erreur}
          </p>
        )}
        <button className="bouton-plein grand" disabled={envoi}>
          {envoi ? "Envoi…" : "Envoyer la demande"}
        </button>
      </form>
    </div>
  );
}
