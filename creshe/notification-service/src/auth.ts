import jwt from "jsonwebtoken";

export interface Utilisateur {
  username: string;
  role: string;
  /** Expiration du jeton (secondes depuis l'epoch), si présente. */
  exp?: number;
}

/**
 * Vérifie un JWT émis par Spring Boot. La clé est la même que côté Java :
 * une chaîne Base64URL décodée en octets (jjwt : Decoders.BASE64URL).
 */
export function verifierJeton(token: string, cleBase64Url: string): Utilisateur {
  const cle = Buffer.from(cleBase64Url, "base64url");
  const payload = jwt.verify(token, cle, { algorithms: ["HS256", "HS384", "HS512"] });
  if (typeof payload === "string" || !payload.sub) {
    throw new Error("Jeton sans sujet");
  }
  return { username: payload.sub, role: String(payload.role ?? ""), exp: payload.exp };
}
