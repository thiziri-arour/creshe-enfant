import { createContext, useCallback, useContext, useMemo, useState, type ReactNode } from "react";
import { api, type Session } from "./api";

interface AuthContexte {
  session: Session | null;
  connecter: (username: string, password: string) => Promise<Session>;
  deconnecter: () => void;
}

const Contexte = createContext<AuthContexte | null>(null);
const CLE = "creche.session";

function sessionEnregistree(): Session | null {
  try {
    const brute = localStorage.getItem(CLE);
    if (!brute) return null;
    const session = JSON.parse(brute) as Session;
    // Jeton expiré : on repart de l'écran de connexion
    const exp = JSON.parse(atob(session.token.split(".")[1].replace(/-/g, "+").replace(/_/g, "/"))).exp;
    return exp * 1000 > Date.now() ? session : null;
  } catch {
    return null;
  }
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const [session, setSession] = useState<Session | null>(sessionEnregistree);

  const connecter = useCallback(async (username: string, password: string) => {
    const nouvelle = await api.connexion(username, password);
    localStorage.setItem(CLE, JSON.stringify(nouvelle));
    setSession(nouvelle);
    return nouvelle;
  }, []);

  const deconnecter = useCallback(() => {
    localStorage.removeItem(CLE);
    setSession(null);
  }, []);

  const valeur = useMemo(() => ({ session, connecter, deconnecter }), [session, connecter, deconnecter]);
  return <Contexte.Provider value={valeur}>{children}</Contexte.Provider>;
}

export function useAuth(): AuthContexte {
  const ctx = useContext(Contexte);
  if (!ctx) throw new Error("useAuth doit être utilisé dans AuthProvider");
  return ctx;
}

export const accueilPour = (role: string) => (role === "PARENT" ? "/parent" : "/educateur");
