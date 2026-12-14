import { useEffect, useState } from "react";
import { io } from "socket.io-client";
import { NOTIF_URL, type NotificationPointage } from "./api";

export type EtatConnexion = "connexion" | "connecte" | "deconnecte";

/** Écoute les pointages diffusés en temps réel par le service Node.js. */
export function useNotifications(token: string, surPointage: (n: NotificationPointage) => void) {
  const [etat, setEtat] = useState<EtatConnexion>("connexion");

  useEffect(() => {
    const socket = io(NOTIF_URL, { auth: { token } });
    socket.on("connect", () => setEtat("connecte"));
    socket.on("disconnect", () => setEtat("deconnecte"));
    socket.on("connect_error", () => setEtat("deconnecte"));
    socket.on("pointage", surPointage);
    return () => {
      socket.disconnect();
    };
    // surPointage est stable (useCallback) chez les appelants
  }, [token, surPointage]);

  return etat;
}
