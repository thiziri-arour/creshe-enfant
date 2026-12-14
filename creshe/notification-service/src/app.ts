import { createServer, type Server as HttpServer } from "node:http";
import { timingSafeEqual } from "node:crypto";
import express from "express";
import { Server } from "socket.io";
import { verifierJeton, type Utilisateur } from "./auth.js";

export interface Config {
  jwtSecretKey: string;
  internalApiKey: string;
  corsOrigin: string;
}

/** Événement envoyé par Spring Boot après chaque pointage. */
export interface NotificationPointage {
  parentUsername: string;
  type: "ARRIVEE" | "DEPART";
  enfantId: number;
  enfantNom: string;
  horodatage: string;
  message: string;
}

export const salleParent = (username: string) => `parent:${username}`;
export const SALLE_PERSONNEL = "personnel";

function cleValide(recue: string | undefined, attendue: string): boolean {
  if (!recue || !attendue) return false;
  const a = Buffer.from(recue);
  const b = Buffer.from(attendue);
  return a.length === b.length && timingSafeEqual(a, b);
}

function estNotificationValide(corps: unknown): corps is NotificationPointage {
  const c = corps as Partial<NotificationPointage> | null;
  return (
    !!c &&
    typeof c.parentUsername === "string" &&
    c.parentUsername.length > 0 &&
    (c.type === "ARRIVEE" || c.type === "DEPART") &&
    typeof c.enfantNom === "string" &&
    typeof c.message === "string"
  );
}

export function creerApp(config: Config): { httpServer: HttpServer; io: Server } {
  const app = express();
  app.use(express.json());
  const httpServer = createServer(app);
  const io = new Server(httpServer, { cors: { origin: config.corsOrigin } });

  // Chaque socket doit présenter le JWT délivré par Spring Boot.
  io.use((socket, next) => {
    const token = socket.handshake.auth?.token;
    if (typeof token !== "string") return next(new Error("Jeton manquant"));
    try {
      socket.data.utilisateur = verifierJeton(token, config.jwtSecretKey);
      next();
    } catch {
      next(new Error("Jeton invalide"));
    }
  });

  io.on("connection", (socket) => {
    const { username, role, exp } = socket.data.utilisateur as Utilisateur;
    // Le socket ne survit pas au jeton : il est fermé à l'expiration du JWT.
    if (exp) {
      const delai = Math.min(exp * 1000 - Date.now(), 2_147_483_647);
      const minuteur = setTimeout(() => socket.disconnect(true), Math.max(delai, 0));
      socket.on("disconnect", () => clearTimeout(minuteur));
    }
    // Un parent ne rejoint que sa propre salle : il ne reçoit que les alertes de ses enfants.
    if (role === "PARENT") socket.join(salleParent(username));
    if (role === "EDUCATEUR" || role === "ADMIN") socket.join(SALLE_PERSONNEL);
  });

  app.get("/health", (_req, res) => {
    res.json({ status: "ok", connexions: io.engine.clientsCount });
  });

  // Appelé uniquement par Spring Boot, protégé par une clé partagée.
  app.post("/internal/notifications", (req, res) => {
    if (!cleValide(req.header("X-Internal-Key"), config.internalApiKey)) {
      return res.status(401).json({ erreur: "Clé interne invalide" });
    }
    if (!estNotificationValide(req.body)) {
      return res.status(400).json({ erreur: "Notification invalide" });
    }
    const notification = req.body;
    io.to(salleParent(notification.parentUsername)).emit("pointage", notification);
    io.to(SALLE_PERSONNEL).emit("pointage", notification);
    res.status(202).json({ envoyee: true });
  });

  return { httpServer, io };
}
