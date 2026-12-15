export const API_URL = import.meta.env.VITE_API_URL ?? "http://localhost:8080";
export const NOTIF_URL = import.meta.env.VITE_NOTIF_URL ?? "http://localhost:4000";

export type Role = "PARENT" | "EDUCATEUR" | "ADMIN" | string;
export type TypePointage = "ARRIVEE" | "DEPART";
export type Statut = "PRESENT" | "PARTI" | "ABSENT" | "NON_ARRIVE";
export type StatutAbsence = "SIGNALEE" | "JUSTIFIEE" | "NON_JUSTIFIEE";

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
  activiteIds: number[];
  evenementIds: number[];
}

export interface Absence {
  id: number;
  enfantId: number;
  enfantNom: string;
  date: string;
  raison: string | null;
  statut: StatutAbsence;
  signalePar: string;
}

export interface Activite {
  idA: number;
  name: string;
  description: string | null;
  date: string | null;
  type: string | null;
  nbInscrits: number;
}

export interface Evenement {
  idE: number;
  name: string;
  description: string | null;
  date: string | null;
  nbInscrits: number;
}

export interface Newsletter {
  id: number;
  subject: string;
  content: string;
}

export type StatutPreinscription = "EN_ATTENTE" | "ACCEPTEE" | "REFUSEE";

export interface Preinscription {
  idU: number;
  firstName: string;
  lastName: string;
  birth: string | null;
  gender: string | null;
  sectionId: number | null;
  firstNameP: string | null;
  lastNameP: string | null;
  email: string | null;
  telephone: string | null;
  adress: string | null;
  message: string | null;
  statut: StatutPreinscription;
  demandeLe: string | null;
}

export interface AcceptationPreinscription {
  parentId: number;
  username: string;
  motDePasseProvisoire: string | null;
  compteExistant: boolean;
  enfantId: number;
}

export interface InfosCreche {
  nom?: string;
  slogan?: string;
  presentation?: string;
  journeeType?: string;
  adresse?: string;
  telephone?: string;
  email?: string;
  horaires?: string;
  capacite?: number;
}

export interface Section {
  id: number;
  nom: string;
  trancheAge: string | null;
  description: string | null;
  capacite: number | null;
  ordre: number | null;
}

export interface ThemeProgramme {
  id: number;
  titre: string;
  description: string | null;
  section: Section | null;
  ordre: number | null;
}

export interface MembreEquipe {
  id: number;
  prenom: string;
  nom: string | null;
  role: string;
  bio: string | null;
  photoUrl: string | null;
  ordre: number | null;
}

export interface MessageContact {
  id: number;
  nom: string;
  email: string;
  telephone: string | null;
  message: string;
  recuLe: string;
  lu: boolean;
}

export interface DemandePreinscription {
  firstName: string;
  lastName: string;
  birth: string;
  gender: string;
  sectionId: number | null;
  firstNameP: string;
  lastNameP: string;
  email: string;
  telephone: string;
  adress: string;
  message: string;
  siteWeb: string;
}

export interface EnfantInscrit {
  idEn: number;
  firstName: string;
  lastName: string;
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
  if (reponse.status === 204 || reponse.headers.get("Content-Length") === "0") return undefined as T;
  const type = reponse.headers.get("Content-Type") ?? "";
  if (type.includes("json")) return reponse.json() as Promise<T>;
  if (type.startsWith("text")) return reponse.text() as Promise<T>;
  return reponse.blob() as Promise<T>;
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

  absences: (token: string) => requete<Absence[]>("/absences", token),
  absencesDuJour: (token: string) => requete<Absence[]>("/absences/aujourdhui", token),
  absencesEnfant: (token: string, enfantId: number) => requete<Absence[]>(`/absences/enfant/${enfantId}`, token),
  declarerAbsence: (token: string, corps: { enfantId: number; date: string; raison: string; statut?: StatutAbsence }) =>
    requete<Absence>("/absences", token, { method: "POST", body: JSON.stringify(corps) }),
  statutAbsence: (token: string, id: number, statut: StatutAbsence) =>
    requete<Absence>(`/absences/${id}/statut`, token, { method: "PUT", body: JSON.stringify({ statut }) }),
  supprimerAbsence: (token: string, id: number) => requete<void>(`/absences/${id}`, token, { method: "DELETE" }),

  activites: () => requete<Activite[]>("/activites/all", null),
  creerActivite: (token: string, a: Omit<Activite, "idA" | "nbInscrits">) =>
    requete<Activite>("/activites/add", token, { method: "POST", body: JSON.stringify(a) }),
  supprimerActivite: (token: string, id: number) => requete<void>(`/activites/delete/${id}`, token, { method: "DELETE" }),

  evenements: () => requete<Evenement[]>("/evenements", null),
  creerEvenement: (token: string, e: Omit<Evenement, "idE" | "nbInscrits">) =>
    requete<Evenement>("/evenements", token, { method: "POST", body: JSON.stringify(e) }),
  supprimerEvenement: (token: string, id: number) => requete<string>(`/evenements/${id}`, token, { method: "DELETE" }),

  inscrits: (token: string, quoi: "activites" | "evenements", id: number) =>
    requete<EnfantInscrit[]>(`/${quoi}/${id}/inscriptions`, token),
  inscrire: (token: string, quoi: "activites" | "evenements", id: number, enfantId: number) =>
    requete<void>(`/${quoi}/${id}/inscriptions/${enfantId}`, token, { method: "POST" }),
  desinscrire: (token: string, quoi: "activites" | "evenements", id: number, enfantId: number) =>
    requete<void>(`/${quoi}/${id}/inscriptions/${enfantId}`, token, { method: "DELETE" }),

  newsletters: () => requete<Newsletter[]>("/newsletters", null),
  publierNewsletter: (token: string, subject: string, content: string) =>
    requete<{ newsletter: Newsletter; emailsEnvoyes: number }>("/newsletters/addnewsletter", token, {
      method: "POST",
      body: JSON.stringify({ subject, content }),
    }),
  supprimerNewsletter: (token: string, id: number) => requete<void>(`/newsletters/${id}`, token, { method: "DELETE" }),

  preinscriptions: (token: string) => requete<Preinscription[]>("/preins/Allpreins", token),
  supprimerPreinscription: (token: string, id: number) =>
    requete<void>(`/preins/delete/${id}`, token, { method: "DELETE" }),
  accepterPreinscription: (token: string, id: number) =>
    requete<AcceptationPreinscription>(`/preins/${id}/accepter`, token, { method: "POST" }),
  refuserPreinscription: (token: string, id: number) =>
    requete<Preinscription>(`/preins/${id}/refuser`, token, { method: "POST" }),
  deposerPreinscription: (corps: DemandePreinscription) =>
    requete<{ message: string }>("/preins/add", null, { method: "POST", body: JSON.stringify(corps) }),

  envoyerContact: (corps: { nom: string; email: string; telephone: string; message: string; siteWeb: string }) =>
    requete<{ message: string }>("/contact", null, { method: "POST", body: JSON.stringify(corps) }),
  messages: (token: string) => requete<MessageContact[]>("/contact", token),
  marquerLu: (token: string, id: number) => requete<MessageContact>(`/contact/${id}/lu`, token, { method: "PUT" }),
  supprimerMessage: (token: string, id: number) => requete<void>(`/contact/${id}`, token, { method: "DELETE" }),

  site: {
    infos: () => requete<InfosCreche>("/site/infos", null),
    sections: () => requete<Section[]>("/site/sections", null),
    programme: () => requete<ThemeProgramme[]>("/site/programme", null),
    equipe: () => requete<MembreEquipe[]>("/site/equipe", null),
    modifierInfos: (token: string, infos: InfosCreche) =>
      requete<InfosCreche>("/site/infos", token, { method: "PUT", body: JSON.stringify(infos) }),
    /** Création (sans id) ou modification (avec id) d'une section, d'un thème ou d'un membre. */
    enregistrer: <T extends { id?: number }>(token: string, quoi: "sections" | "programme" | "equipe", el: T) =>
      requete<T>(el.id ? `/site/${quoi}/${el.id}` : `/site/${quoi}`, token, {
        method: el.id ? "PUT" : "POST",
        body: JSON.stringify(el),
      }),
    supprimer: (token: string, quoi: "sections" | "programme" | "equipe", id: number) =>
      requete<void>(`/site/${quoi}/${id}`, token, { method: "DELETE" }),
  },
};

export const dateLongue = (iso: string) =>
  new Date(iso + (iso.length === 10 ? "T12:00:00" : "")).toLocaleDateString("fr-FR", {
    weekday: "long",
    day: "numeric",
    month: "long",
  });

/** Date du jour au format AAAA-MM-JJ, dans le fuseau local. */
export const aujourdhuiIso = () => {
  const d = new Date();
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}-${String(d.getDate()).padStart(2, "0")}`;
};

export const messageErreur = (e: unknown) =>
  e instanceof ApiError ? e.message : "Le serveur ne répond pas. Vérifiez que l'API est lancée.";

export const heure = (iso: string) =>
  new Date(iso).toLocaleTimeString("fr-FR", { hour: "2-digit", minute: "2-digit" }).replace(":", " h ");

export const jour = (iso: string) =>
  new Date(iso).toLocaleDateString("fr-FR", { weekday: "long", day: "numeric", month: "long" });
