import type { ReactNode } from "react";
import { Navigate } from "react-router-dom";
import { accueilPour, useAuth } from "../auth";

/** Affiche la page seulement si l'utilisateur est connecté avec un des rôles attendus. */
export function RouteProtegee({ roles, children }: { roles: string[]; children: ReactNode }) {
  const { session } = useAuth();
  if (!session) return <Navigate to="/connexion" replace />;
  if (!roles.includes(session.role)) return <Navigate to={accueilPour(session.role)} replace />;
  return <>{children}</>;
}
