import "dotenv/config";
import { creerApp } from "./app.js";

function requis(nom: string): string {
  const valeur = process.env[nom];
  if (!valeur) {
    console.error(`Variable d'environnement manquante : ${nom}`);
    process.exit(1);
  }
  return valeur;
}

const port = Number(process.env.PORT ?? 4000);
const { httpServer } = creerApp({
  jwtSecretKey: requis("JWT_SECRET_KEY"),
  internalApiKey: requis("INTERNAL_API_KEY"),
  corsOrigin: process.env.CORS_ORIGIN ?? "http://localhost:3000",
});

httpServer.listen(port, () => {
  console.log(`Service de notifications à l'écoute sur http://localhost:${port}`);
});
