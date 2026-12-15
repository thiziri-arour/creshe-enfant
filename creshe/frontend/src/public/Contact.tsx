import { useState, type FormEvent } from "react";
import { api, messageErreur } from "../api";
import { useInfos } from "./GabaritPublic";

export function Contact() {
  const infos = useInfos();
  const [f, setF] = useState({ nom: "", email: "", telephone: "", message: "", siteWeb: "" });
  const [envoye, setEnvoye] = useState(false);
  const [erreur, setErreur] = useState<string | null>(null);

  const champ = (k: keyof typeof f) => ({ value: f[k], onChange: (e: { target: { value: string } }) => setF({ ...f, [k]: e.target.value }) });

  async function envoyer(e: FormEvent) {
    e.preventDefault();
    setErreur(null);
    try {
      await api.envoyerContact(f);
      setEnvoye(true);
    } catch (err) {
      setErreur(messageErreur(err));
    }
  }

  return (
    <div className="page-publique contact">
      <header className="tete-page">
        <h1>Nous écrire</h1>
        <p>Une question, une visite à organiser ? Nous répondons sous deux jours ouvrés.</p>
      </header>
      <div className="contact-grille">
        <address className="coordonnees">
          {infos.adresse && <p>{infos.adresse}</p>}
          {infos.telephone && (
            <p>
              <a href={`tel:${infos.telephone.replace(/\s/g, "")}`}>{infos.telephone}</a>
            </p>
          )}
          {infos.email && (
            <p>
              <a href={`mailto:${infos.email}`}>{infos.email}</a>
            </p>
          )}
          {infos.horaires && <p>{infos.horaires}</p>}
        </address>
        {envoye ? (
          <p className="succes" role="status">
            Message envoyé. Merci, nous revenons vers vous très vite.
          </p>
        ) : (
          <form className="formulaire" onSubmit={envoyer}>
            <label>
              Votre nom
              <input {...champ("nom")} required autoComplete="name" />
            </label>
            <div className="duo">
              <label>
                E-mail
                <input type="email" {...champ("email")} required autoComplete="email" />
              </label>
              <label>
                Téléphone <span className="facultatif">(facultatif)</span>
                <input type="tel" {...champ("telephone")} autoComplete="tel" />
              </label>
            </div>
            <label>
              Message
              <textarea {...champ("message")} rows={5} required />
            </label>
            <label className="piege" aria-hidden="true">
              Site web
              <input {...champ("siteWeb")} tabIndex={-1} autoComplete="off" />
            </label>
            {erreur && (
              <p className="erreur" role="alert">
                {erreur}
              </p>
            )}
            <button className="bouton-plein">Envoyer le message</button>
          </form>
        )}
      </div>
    </div>
  );
}
