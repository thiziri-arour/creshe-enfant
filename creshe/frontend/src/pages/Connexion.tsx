import { useState, type FormEvent } from "react";
import { Link, Navigate, useNavigate } from "react-router-dom";
import { ApiError } from "../api";
import { accueilPour, useAuth } from "../auth";

export function Connexion() {
  const { session, connecter } = useAuth();
  const navigate = useNavigate();
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [erreur, setErreur] = useState<string | null>(null);
  const [envoi, setEnvoi] = useState(false);

  if (session) return <Navigate to={accueilPour(session.role)} replace />;

  async function soumettre(e: FormEvent) {
    e.preventDefault();
    setErreur(null);
    setEnvoi(true);
    try {
      const s = await connecter(username.trim(), password);
      navigate(accueilPour(s.role), { replace: true });
    } catch (err) {
      setErreur(
        err instanceof ApiError && err.status === 401
          ? "Identifiant ou mot de passe incorrect. Vérifiez-les et réessayez."
          : "Le serveur ne répond pas. Vérifiez que l'API est lancée.",
      );
    } finally {
      setEnvoi(false);
    }
  }

  return (
    <main className="connexion">
      <section className="connexion-carte">
        <Link className="lien" to="/">
          Retour au site
        </Link>
        <h1>Espace famille</h1>
        <p className="sous-titre">Parents et équipe : connectez-vous pour suivre la journée des enfants.</p>
        <form onSubmit={soumettre}>
          <label>
            Identifiant
            <input value={username} onChange={(e) => setUsername(e.target.value)} autoComplete="username" required />
          </label>
          <label>
            Mot de passe
            <input
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              autoComplete="current-password"
              required
            />
          </label>
          {erreur && (
            <p className="erreur" role="alert">
              {erreur}
            </p>
          )}
          <button className="principal" disabled={envoi}>
            {envoi ? "Connexion…" : "Se connecter"}
          </button>
        </form>
      </section>
    </main>
  );
}
