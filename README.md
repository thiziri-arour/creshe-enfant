# Gestion d'une crèche

Inscriptions, présences, suivi des enfants et communication avec les parents.

**Spring Boot 3, Spring Security (JWT), MySQL, ZXing · React + TypeScript · Node.js (Socket.IO)**

## Fonctionnalités

- **Site public** : accueil, programme, équipe, agenda, actualités, préinscription et contact.
- **Espace parent** : présence du jour, historique, absences, inscriptions aux activités, alertes en direct.
- **Espace éducateur** : pointage des arrivées et départs (QR codes), absences, activités, actualités.
- **Espace admin** : préinscriptions (l'acceptation crée le compte parent), messages, contenus du site.

## Structure

```
creshe/
├── creche-main/            API Spring Boot (JWT, rôles, MySQL, ZXing)
├── notification-service/   Service Node.js + Socket.IO (alertes en temps réel)
└── frontend/               Front React + TypeScript (Vite)
```

Quand un éducateur pointe un enfant, l'API enregistre le pointage puis prévient le service Node, qui envoie l'alerte au parent connecté.

## Lancer en local

Prérequis : JDK 17, Node.js 20+, MySQL 8.

Les trois parties partagent deux secrets :

```bash
export JWT_SECRET_KEY=$(openssl rand -base64 64 | tr -d '\n=' | tr '+/' '-_')
export INTERNAL_API_KEY=$(openssl rand -hex 24)
```

**API** (port 8080) :

```bash
cd creshe/creche-main
export DB_USERNAME=... DB_PASSWORD=... ADMIN_USERNAME=admin ADMIN_PASSWORD=...
export DEMO_DATA=true   # facultatif : crèche de démo
./mvnw spring-boot:run
```

**Notifications** (port 4000) :

```bash
cd creshe/notification-service
cp .env.example .env    # mêmes JWT_SECRET_KEY et INTERNAL_API_KEY
npm install && npm run dev
```

**Front** (port 3000) :

```bash
cd creshe/frontend
cp .env.example .env.local
npm install && npm run dev
```

## Comptes de démo

Avec `DEMO_DATA=true`, mot de passe `demo1234` :

| Compte | Rôle |
|---|---|
| `directrice` | admin |
| `edu.sophie`, `edu.lucas` | éducateur |
| `maman.camille`, `papa.julien` | parent |

## Tests

```bash
cd creshe/creche-main && ./mvnw test
cd creshe/notification-service && npm test
```

## Limites connues

- Après une déconnexion, le service Node accepte encore le jeton jusqu'à son expiration (24 h).
- Les formulaires publics n'ont pas de limitation de débit.
