import { useCallback, useState } from "react";
import { ApiError, messageErreur } from "./api";
import { useAuth } from "./auth";

/** Message d'erreur à afficher ; une réponse 401 (session expirée) renvoie à la connexion. */
export function useErreur() {
  const { deconnecter } = useAuth();
  const [erreur, setErreur] = useState<string | null>(null);
  const gerer = useCallback(
    (e: unknown) => {
      if (e instanceof ApiError && e.status === 401) return deconnecter();
      setErreur(messageErreur(e));
    },
    [deconnecter],
  );
  return { erreur, setErreur, gerer };
}
