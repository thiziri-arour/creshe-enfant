import { afterAll, beforeAll, describe, expect, it } from "vitest";
import type { AddressInfo } from "node:net";
import jwt from "jsonwebtoken";
import { io as connecter, type Socket } from "socket.io-client";
import { creerApp, type NotificationPointage } from "../src/app.js";
import { verifierJeton } from "../src/auth.js";

// Clé au même format que côté Spring Boot (Base64URL, 64 octets -> HS512)
const CLE = Buffer.alloc(64, 7).toString("base64url");
const CLE_INTERNE = "cle-interne-test";

const jeton = (sub: string, role: string, cle = CLE) =>
  jwt.sign({ sub, role }, Buffer.from(cle, "base64url"), { algorithm: "HS512", expiresIn: "1h" });

const notification = (parentUsername: string): NotificationPointage => ({
  parentUsername,
  type: "ARRIVEE",
  enfantId: 1,
  enfantNom: "Adam Benali",
  horodatage: "2026-12-14T08:30:00",
  message: "Adam Benali est arrivé(e) à la crèche",
});

describe("verifierJeton", () => {
  it("accepte un jeton signé avec la clé partagée", () => {
    expect(verifierJeton(jeton("maman.lina", "PARENT"), CLE)).toMatchObject({ username: "maman.lina", role: "PARENT" });
  });

  it("refuse un jeton signé avec une autre clé", () => {
    const autreCle = Buffer.alloc(64, 9).toString("base64url");
    expect(() => verifierJeton(jeton("maman.lina", "PARENT", autreCle), CLE)).toThrow();
  });
});

describe("service de notifications", () => {
  const { httpServer, io } = creerApp({ jwtSecretKey: CLE, internalApiKey: CLE_INTERNE, corsOrigin: "*" });
  let url = "";
  const sockets: Socket[] = [];

  beforeAll(async () => {
    await new Promise<void>((resolve) => httpServer.listen(0, resolve));
    url = `http://localhost:${(httpServer.address() as AddressInfo).port}`;
  });

  afterAll(async () => {
    sockets.forEach((s) => s.disconnect());
    await new Promise<void>((resolve) => io.close(() => resolve()));
  });

  function connexion(token?: string): Promise<Socket> {
    const socket = connecter(url, { auth: token ? { token } : {}, transports: ["websocket"], reconnection: false });
    sockets.push(socket);
    return new Promise((resolve, reject) => {
      socket.on("connect", () => resolve(socket));
      socket.on("connect_error", reject);
    });
  }

  const envoyer = (corps: unknown, cle = CLE_INTERNE) =>
    fetch(`${url}/internal/notifications`, {
      method: "POST",
      headers: { "Content-Type": "application/json", "X-Internal-Key": cle },
      body: JSON.stringify(corps),
    });

  it("refuse une connexion socket sans jeton valide", async () => {
    await expect(connexion()).rejects.toThrow("Jeton manquant");
    await expect(connexion("pas-un-jwt")).rejects.toThrow("Jeton invalide");
  });

  it("refuse une notification sans la bonne clé interne", async () => {
    const reponse = await envoyer(notification("maman.lina"), "mauvaise-cle");
    expect(reponse.status).toBe(401);
  });

  it("refuse une notification mal formée", async () => {
    const reponse = await envoyer({ parentUsername: "maman.lina" });
    expect(reponse.status).toBe(400);
  });

  it("n'envoie l'alerte qu'au parent concerné", async () => {
    const lina = await connexion(jeton("maman.lina", "PARENT"));
    const autre = await connexion(jeton("papa.karim", "PARENT"));
    let autreNotifie = false;
    autre.on("pointage", () => (autreNotifie = true));

    const recue = new Promise<NotificationPointage>((resolve) => lina.once("pointage", resolve));
    const reponse = await envoyer(notification("maman.lina"));

    expect(reponse.status).toBe(202);
    expect(await recue).toMatchObject({ enfantNom: "Adam Benali", type: "ARRIVEE" });
    await new Promise((r) => setTimeout(r, 100));
    expect(autreNotifie).toBe(false);
  });

  it("ferme le socket quand le jeton expire", async () => {
    const court = jwt.sign({ sub: "maman.lina", role: "PARENT" }, Buffer.from(CLE, "base64url"), {
      algorithm: "HS512",
      expiresIn: 1,
    });
    const socket = await connexion(court);
    await new Promise<void>((resolve) => socket.once("disconnect", () => resolve()));
    expect(socket.connected).toBe(false);
  }, 5000);

  it("informe aussi le personnel de la crèche", async () => {
    const educ = await connexion(jeton("edu.sara", "EDUCATEUR"));
    const recue = new Promise<NotificationPointage>((resolve) => educ.once("pointage", resolve));
    await envoyer(notification("maman.lina"));
    expect((await recue).parentUsername).toBe("maman.lina");
  });
});
