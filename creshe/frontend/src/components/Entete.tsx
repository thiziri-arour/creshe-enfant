import { useAuth } from "../auth";
import type { EtatConnexion } from "../useNotifications";

const libelles: Record<EtatConnexion, string> = {
  connexion: "Connexion aux alertes…",
  connecte: "Alertes en direct",
  deconnecte: "Alertes indisponibles",
};

export function Entete({ titre, etat }: { titre: string; etat: EtatConnexion }) {
  const { session, deconnecter } = useAuth();
  return (
    <header className="entete">
      <div className="marque" aria-hidden="true">
        <span className="pastille" />
      </div>
      <h1>{titre}</h1>
      <p className={`direct direct-${etat}`} role="status">
        {libelles[etat]}
      </p>
      <p className="qui">{session?.username}</p>
      <button className="lien" onClick={deconnecter}>
        Se déconnecter
      </button>
    </header>
  );
}
