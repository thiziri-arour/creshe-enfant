import { useCallback, useEffect, useState, type FormEvent } from "react";
import { api, type InfosCreche, type MembreEquipe, type Section, type ThemeProgramme } from "../../api";
import { useAuth } from "../../auth";
import { Entete } from "../../components/Entete";
import { Erreur } from "../../components/Erreur";
import { useErreur } from "../../useErreur";

type Onglet = "infos" | "sections" | "programme" | "equipe";

const onglets: { id: Onglet; texte: string }[] = [
  { id: "infos", texte: "La crèche" },
  { id: "sections", texte: "Sections" },
  { id: "programme", texte: "Programme" },
  { id: "equipe", texte: "Équipe" },
];

export function SitePublic() {
  const token = useAuth().session!.token;
  const { erreur, setErreur, gerer } = useErreur();
  const [onglet, setOnglet] = useState<Onglet>("infos");
  const [info, setInfo] = useState<string | null>(null);

  const ok = (msg: string) => {
    setErreur(null);
    setInfo(msg);
  };

  return (
    <>
      <Entete titre="Site public" />
      <main className="page">
        <div className="onglets" role="tablist" aria-label="Contenus du site">
          {onglets.map((o) => (
            <button
              key={o.id}
              role="tab"
              aria-selected={onglet === o.id}
              className={onglet === o.id ? "onglet actif" : "onglet"}
              onClick={() => {
                setOnglet(o.id);
                setInfo(null);
              }}
            >
              {o.texte}
            </button>
          ))}
        </div>
        <Erreur message={erreur} />
        {info && (
          <p className="succes" role="status">
            {info}
          </p>
        )}
        {onglet === "infos" && <FormInfos token={token} ok={ok} gerer={gerer} />}
        {onglet === "sections" && <ListeSections token={token} ok={ok} gerer={gerer} />}
        {onglet === "programme" && <ListeProgramme token={token} ok={ok} gerer={gerer} />}
        {onglet === "equipe" && <ListeEquipe token={token} ok={ok} gerer={gerer} />}
      </main>
    </>
  );
}

interface Props {
  token: string;
  ok: (msg: string) => void;
  gerer: (e: unknown) => void;
}

function FormInfos({ token, ok, gerer }: Props) {
  const [infos, setInfos] = useState<InfosCreche>({});
  useEffect(() => {
    api.site.infos().then(setInfos).catch(gerer);
  }, [gerer]);

  const champ = (k: keyof InfosCreche) => ({
    value: (infos[k] ?? "") as string,
    onChange: (e: { target: { value: string } }) => setInfos({ ...infos, [k]: e.target.value }),
  });

  async function enregistrer(e: FormEvent) {
    e.preventDefault();
    try {
      setInfos(await api.site.modifierInfos(token, { ...infos, capacite: infos.capacite ? Number(infos.capacite) : undefined }));
      ok("Informations enregistrées. Elles sont déjà visibles sur le site.");
    } catch (err) {
      gerer(err);
    }
  }

  return (
    <form className="panneau form-large" onSubmit={enregistrer}>
      <div className="duo-admin">
        <label>
          Nom de la crèche
          <input {...champ("nom")} required />
        </label>
        <label>
          Phrase d'accueil
          <input {...champ("slogan")} />
        </label>
      </div>
      <label>
        Présentation <span className="aide-champ">(un paragraphe par ligne vide)</span>
        <textarea {...champ("presentation")} rows={6} />
      </label>
      <label>
        Journée type <span className="aide-champ">(une étape par ligne : « 9 h 00 – Rituel du matin »)</span>
        <textarea {...champ("journeeType")} rows={8} />
      </label>
      <div className="duo-admin">
        <label>
          Adresse
          <input {...champ("adresse")} />
        </label>
        <label>
          Horaires
          <input {...champ("horaires")} />
        </label>
        <label>
          Téléphone
          <input {...champ("telephone")} />
        </label>
        <label>
          E-mail
          <input type="email" {...champ("email")} />
        </label>
        <label>
          Nombre de places
          <input type="number" min={0} {...champ("capacite")} />
        </label>
      </div>
      <button className="principal">Enregistrer</button>
    </form>
  );
}

/** Liste éditable générique : une carte-formulaire par élément, plus une carte vide pour ajouter. */
function ListeEditable<T extends { id?: number }>({
  quoi, nouveau, rendu, titre, ok, gerer, token, charger,
}: Props & {
  quoi: "sections" | "programme" | "equipe";
  nouveau: T;
  titre: (el: T) => string;
  rendu: (el: T, maj: (patch: Partial<T>) => void) => React.ReactNode;
  charger: () => Promise<T[]>;
}) {
  const [liste, setListe] = useState<T[]>([]);
  const recharger = useCallback(() => {
    charger().then(setListe).catch(gerer);
  }, [charger, gerer]);
  useEffect(recharger, [recharger]);

  return (
    <ul className="editables">
      {[...liste, nouveau].map((el, i) => (
        <Editable
          key={el.id ?? `nouveau-${liste.length}`}
          initial={el}
          estNouveau={!el.id}
          titre={titre}
          rendu={rendu}
          enregistrer={async (v) => {
            try {
              await api.site.enregistrer(token, quoi, v);
              ok(v.id ? `« ${titre(v)} » enregistré.` : `« ${titre(v)} » ajouté.`);
              recharger();
            } catch (e) {
              gerer(e);
            }
          }}
          supprimer={async () => {
            if (!el.id || !confirm(`Supprimer « ${titre(el)} » du site ?`)) return;
            try {
              await api.site.supprimer(token, quoi, el.id);
              ok(`« ${titre(el)} » supprimé.`);
              recharger();
            } catch (e) {
              gerer(e);
            }
          }}
          index={i}
        />
      ))}
    </ul>
  );
}

function Editable<T extends { id?: number }>({
  initial, estNouveau, titre, rendu, enregistrer, supprimer,
}: {
  initial: T;
  estNouveau: boolean;
  titre: (el: T) => string;
  rendu: (el: T, maj: (patch: Partial<T>) => void) => React.ReactNode;
  enregistrer: (v: T) => Promise<void>;
  supprimer: () => void;
  index: number;
}) {
  const [v, setV] = useState<T>(initial);
  useEffect(() => setV(initial), [initial]);
  return (
    <li className={estNouveau ? "editable nouveau" : "editable"}>
      <form
        onSubmit={async (e) => {
          e.preventDefault();
          await enregistrer(v);
          if (estNouveau) setV(initial);
        }}
      >
        <p className="editable-titre">{estNouveau ? "Ajouter" : titre(v) || "Sans titre"}</p>
        {rendu(v, (patch) => setV({ ...v, ...patch }))}
        <div className="ligne-actions">
          <button className="petit">{estNouveau ? "Ajouter" : "Enregistrer"}</button>
          {!estNouveau && (
            <button type="button" className="lien danger" onClick={supprimer}>
              Supprimer
            </button>
          )}
        </div>
      </form>
    </li>
  );
}

const nombre = (s: string) => (s === "" ? null : Number(s));

function ListeSections(props: Props) {
  return (
    <ListeEditable<Partial<Section>>
      {...props}
      quoi="sections"
      nouveau={{ nom: "", trancheAge: "", description: "", capacite: null, ordre: null }}
      titre={(s) => s.nom ?? ""}
      charger={api.site.sections}
      rendu={(s, maj) => (
        <>
          <div className="duo-admin">
            <label>
              Nom
              <input value={s.nom ?? ""} onChange={(e) => maj({ nom: e.target.value })} required />
            </label>
            <label>
              Âges
              <input value={s.trancheAge ?? ""} onChange={(e) => maj({ trancheAge: e.target.value })} placeholder="3 à 18 mois" />
            </label>
            <label>
              Places
              <input type="number" min={0} value={s.capacite ?? ""} onChange={(e) => maj({ capacite: nombre(e.target.value) })} />
            </label>
            <label>
              Ordre d'affichage
              <input type="number" value={s.ordre ?? ""} onChange={(e) => maj({ ordre: nombre(e.target.value) })} />
            </label>
          </div>
          <label>
            Description
            <textarea rows={3} value={s.description ?? ""} onChange={(e) => maj({ description: e.target.value })} />
          </label>
        </>
      )}
    />
  );
}

function ListeProgramme(props: Props) {
  const [sections, setSections] = useState<Section[]>([]);
  useEffect(() => {
    api.site.sections().then(setSections).catch(() => {});
  }, []);
  return (
    <ListeEditable<Partial<ThemeProgramme>>
      {...props}
      quoi="programme"
      nouveau={{ titre: "", description: "", section: null, ordre: null }}
      titre={(t) => t.titre ?? ""}
      charger={api.site.programme}
      rendu={(t, maj) => (
        <>
          <div className="duo-admin">
            <label>
              Titre
              <input value={t.titre ?? ""} onChange={(e) => maj({ titre: e.target.value })} required />
            </label>
            <label>
              Section
              <select
                value={t.section?.id ?? ""}
                onChange={(e) => maj({ section: sections.find((s) => s.id === Number(e.target.value)) ?? null })}
              >
                <option value="">Tous les âges</option>
                {sections.map((s) => (
                  <option key={s.id} value={s.id}>
                    {s.nom}
                  </option>
                ))}
              </select>
            </label>
            <label>
              Ordre d'affichage
              <input type="number" value={t.ordre ?? ""} onChange={(e) => maj({ ordre: nombre(e.target.value) })} />
            </label>
          </div>
          <label>
            Description
            <textarea rows={3} value={t.description ?? ""} onChange={(e) => maj({ description: e.target.value })} />
          </label>
        </>
      )}
    />
  );
}

function ListeEquipe(props: Props) {
  return (
    <ListeEditable<Partial<MembreEquipe>>
      {...props}
      quoi="equipe"
      nouveau={{ prenom: "", nom: "", role: "", bio: "", photoUrl: "", ordre: null }}
      titre={(m) => `${m.prenom ?? ""} ${m.nom ?? ""}`.trim()}
      charger={api.site.equipe}
      rendu={(m, maj) => (
        <>
          <div className="duo-admin">
            <label>
              Prénom
              <input value={m.prenom ?? ""} onChange={(e) => maj({ prenom: e.target.value })} required />
            </label>
            <label>
              Nom
              <input value={m.nom ?? ""} onChange={(e) => maj({ nom: e.target.value })} />
            </label>
            <label>
              Rôle
              <input value={m.role ?? ""} onChange={(e) => maj({ role: e.target.value })} required placeholder="Auxiliaire de puériculture" />
            </label>
            <label>
              Ordre d'affichage
              <input type="number" value={m.ordre ?? ""} onChange={(e) => maj({ ordre: nombre(e.target.value) })} />
            </label>
          </div>
          <label>
            Présentation
            <textarea rows={2} value={m.bio ?? ""} onChange={(e) => maj({ bio: e.target.value })} />
          </label>
          <label>
            Adresse d'une photo <span className="aide-champ">(facultatif)</span>
            <input type="url" value={m.photoUrl ?? ""} onChange={(e) => maj({ photoUrl: e.target.value })} />
          </label>
        </>
      )}
    />
  );
}
