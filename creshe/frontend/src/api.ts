export const API_URL = import.meta.env.VITE_API_URL ?? "http://localhost:8080";
export const NOTIF_URL = import.meta.env.VITE_NOTIF_URL ?? "http://localhost:4000";

export type Role = "PARENT" | "EDUCATEUR" | "ADMIN" | string;
export type TypePointage = "ARRIVEE" | "DEPART";
export type Statut = "PRESENT" | "PARTI" | "NON_ARRIVE";

export interface Session {
  token: string;
  username: string;
  role: Role;
}

export interface Enfant {
  idEn: number;
  firstName: string;
  lastName: string;
}

export interface EnfantResume extends Enfant {
  statut: Statut;
}

export interface Pointage {
  id: number;
  enfantId: number;
  enfantNom: string;
  type: TypePointage;
  horodatage: string;
  pointePar: string;
}

export interface NotificationPointage {
  parentUsername: string;
  type: TypePointage;
  enfantId: number;
  enfantNom: string;
  horodatage: string;
  message: string;
}

export class ApiError extends Error {
  constructor(public status: number, message: string) {
    super(message);
  }
}

async function requete<T>(chemin: string, token: string | null, init: RequestInit = {}): Promise<T> {
  const reponse = await fetch(API_URL + chemin, {
    ...init,
    headers: {
      "Content-Type": "application/json",
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
      ...init.headers,
    },
  });
  if (!reponse.ok) {
    const corps = await reponse.json().catch(() => null);
    throw new ApiError(reponse.status, corps?.message ?? `Erreur ${reponse.status}`);
  }
  const type = reponse.headers.get("Content-Type") ?? "";
  return (type.includes("json") ? reponse.json() : reponse.blob()) as Promise<T>;
}

export const api = {
  connexion: (username: string, password: string) =>
    requete<Session>("/login", null, { method: "POST", body: JSON.stringify({ username, password }) }),

  enfants: (token: string) => requete<Enfant[]>("/enfants/all", token),
  enfantsDuParent: (token: string, username: string) =>
    requete<EnfantResume[]>(`/enfants/parent/${encodeURIComponent(username)}`, token),

  pointer: (token: string, enfantId: number, type: TypePointage) =>
    requete<Pointage>("/pointages", token, { method: "POST", body: JSON.stringify({ enfantId, type }) }),
  pointagesDuJour: (token: string) => requete<Pointage[]>("/pointages/aujourdhui", token),
  historique: (token: string, enfantId: number) => requete<Pointage[]>(`/pointages/enfant/${enfantId}`, token),
  qrCode: (token: string, enfantId: number) => requete<Blob>(`/pointages/qrcode/${enfantId}`, token),
};

export const heure = (iso: string) =>
  new Date(iso).toLocaleTimeString("fr-FR", { hour: "2-digit", minute: "2-digit" }).replace(":", " h ");

export const jour = (iso: string) =>
  new Date(iso).toLocaleDateString("fr-FR", { weekday: "long", day: "numeric", month: "long" });
