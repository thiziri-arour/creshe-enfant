# Gestion d'une crèche

Inscriptions, présences, suivi des enfants et communication avec les parents.

**Spring Boot 3, Spring Security (JWT), MySQL, ZXing · React + TypeScript · Node.js (Socket.IO)**

- **Back-end Spring Boot** : API REST (enfants, parents, absences, pointages, activités, événements, actualités), JWT et rôles, QR codes de pointage.
- **Front React + TypeScript** : espaces parent et éducateur connectés à l'API.

## Ce que permet le site

| | Parent | Éducateur / admin |
|---|---|---|
| **Accueil** | Statut du jour de chaque enfant (présent, parti, absent), historique des pointages, alertes en direct | Un casier par enfant pour pointer l'arrivée ou le départ, QR code de pointage, journal du jour |
| **Absences** | Signaler l'absence d'un enfant, suivre son traitement | Absences récentes et à venir, justifier ou non, saisir une absence |
| **Activités** | Voir les activités et événements, y inscrire ses enfants | Programmer, supprimer, voir les inscrits |
| **Actualités** | Lire les actualités de la crèche | Publier (et envoyer par e-mail si la messagerie est configurée) |
| **Préinscriptions** | | Liste des demandes et de leur acompte (admin uniquement) |
- **Service Node.js** : alertes en temps réel aux parents via Socket.IO (modèle non bloquant).

## Architecture

```
                         ┌───────────────────────────┐
   Navigateur            │  API Spring Boot  :8080   │
 ┌──────────────┐  REST  │  JWT + rôles, BCrypt      │──── MySQL
 │ Front React  │───────▶│  pointages, QR (ZXing)    │
 │  :3000       │        └─────────────┬─────────────┘
 │              │                      │ POST /internal/notifications
 │              │                      │ (clé X-Internal-Key, asynchrone)
 │              │  Socket.IO   ┌───────▼─────────────┐
 │              │◀════════════▶│ Service Node.js     │
 └──────────────┘  (même JWT)  │ Express + Socket.IO │
                               │  :4000              │
                               └─────────────────────┘
```

Quand une éducatrice pointe une arrivée :

1. Le front envoie `POST /pointages` à l'API avec son JWT (rôle `EDUCATEUR` ou `ADMIN`).
2. Spring enregistre le pointage et répond aussitôt.
3. Après la validation de la transaction, un écouteur asynchrone transmet l'événement au service Node.
4. Le service Node le pousse dans la salle Socket.IO du parent concerné : l'alerte s'affiche en direct dans l'espace parent.

### Pourquoi Node.js pour le temps réel ?

- **Connexions longues et nombreuses** : chaque parent connecté garde un WebSocket ouvert, la plupart du temps inactif. La boucle d'événements de Node tient des milliers de connexions sur un seul processus, sans un thread par connexion.
- **Modèle non bloquant** : le service ne fait que relayer des messages (pas de calcul lourd) ; c'est exactement le cas où l'I/O asynchrone de Node est la plus efficace.
- **Découplage** : l'API reste sans état et ne dépend pas du temps réel. Si le service Node est arrêté, les pointages sont quand même enregistrés (l'appel est asynchrone, avec un délai court et l'erreur journalisée).
- **Socket.IO** gère la reconnexion automatique, les salles (une par parent) et le repli si les WebSockets sont bloqués.

### Sécurité

- `/login` vérifie le mot de passe (BCrypt via l'`AuthenticationManager`) et renvoie **401** sinon.
- Les sockets s'authentifient avec **le même JWT** que l'API (clé Base64URL partagée) ; un parent ne rejoint que sa propre salle et le socket est fermé à l'expiration du jeton.
- `POST /internal/notifications` n'est accepté qu'avec la clé partagée `X-Internal-Key`.
- Les éducateurs sont créés par un `ADMIN` ; parents et enfants par un `EDUCATEUR` ou un `ADMIN`.
- Limites connues :
  - un jeton révoqué par `/logout` reste accepté par le service Node jusqu'à son expiration (24 h), car celui-ci ne consulte pas la table des jetons de l'API ;
  - le retour de paiement `POST /preins/valide` ne vérifie pas la signature du prestataire (Chargily) : n'importe qui peut marquer un acompte comme payé ;
  - la clé de test Chargily est écrite dans `PreinsService.java` ; elle devrait venir d'une variable d'environnement.

## Structure

```
creshe/
├── creche-main/            API Spring Boot (Java 17, Maven)
├── notification-service/   Service Node.js + TypeScript (Express, Socket.IO, Vitest)
└── frontend/               Front React + TypeScript (Vite)
```

## Principaux endpoints

| Méthode | Route | Accès |
|---|---|---|
| POST | `/login` | public |
| POST | `/educateurs` | ADMIN |
| POST | `/parents/add`, `/enfants/add` | EDUCATEUR, ADMIN |
| GET | `/enfants/parent/{username}` | le parent concerné, EDUCATEUR, ADMIN |
| POST | `/pointages` (`enfantId` ou `qrCode`, `type` = `ARRIVEE`/`DEPART`) | EDUCATEUR, ADMIN |
| GET | `/pointages/enfant/{id}` | le parent de l'enfant, EDUCATEUR, ADMIN |
| GET | `/pointages/aujourdhui` | EDUCATEUR, ADMIN |
| GET | `/pointages/qrcode/{enfantId}` (PNG, contenu `CRECHE-ENFANT-{id}`) | EDUCATEUR, ADMIN |
| POST | `/absences` (`enfantId`, `date`, `raison`) | le parent de l'enfant (aujourd'hui ou plus tard), EDUCATEUR, ADMIN |
| GET | `/absences/enfant/{id}` | le parent de l'enfant, EDUCATEUR, ADMIN |
| GET | `/absences`, `/absences/aujourdhui` | EDUCATEUR, ADMIN |
| PUT | `/absences/{id}/statut` (`JUSTIFIEE` / `NON_JUSTIFIEE`) | EDUCATEUR, ADMIN |
| DELETE | `/absences/{id}` | EDUCATEUR, ADMIN, ou le parent tant qu'elle n'est pas traitée |
| GET | `/activites/all`, `/evenements`, `/newsletters` | public |
| POST | `/activites/add`, `/evenements`, `/newsletters/addnewsletter` | EDUCATEUR, ADMIN |
| POST / DELETE | `/activites/{id}/inscriptions/{enfantId}` (idem `/evenements`) | le parent de l'enfant, EDUCATEUR, ADMIN |
| GET | `/activites/{id}/inscriptions` (idem `/evenements`) | EDUCATEUR, ADMIN |
| GET / DELETE | `/preins/Allpreins`, `/preins/delete/{id}` | ADMIN |
| * | `/users/**` | ADMIN |

## Lancer le projet en local

Prérequis : **JDK 17** (avec le compilateur `javac`), **Node.js 20+**, **MySQL 8** démarré.

### Variables communes

Générez une fois les secrets de développement ; les mêmes valeurs servent à l'API et au service Node :

```bash
export JWT_SECRET_KEY=$(openssl rand -base64 64 | tr -d '\n=' | tr '+/' '-_')   # Base64URL
export INTERNAL_API_KEY=$(openssl rand -hex 24)
```

### 1. API Spring Boot (terminal 1)

```bash
cd creshe/creche-main
export DB_USERNAME=...          # utilisateur MySQL ayant les droits sur la base creche2
export DB_PASSWORD=...
export JWT_SECRET_KEY=...       # valeur générée ci-dessus
export INTERNAL_API_KEY=...     # valeur générée ci-dessus
export ADMIN_USERNAME=admin     # premier compte administrateur, créé au démarrage
export ADMIN_PASSWORD=...
./mvnw spring-boot:run
```

L'API écoute sur `http://localhost:8080` (changez-le avec `PORT=8081` si le port est pris). La base `creche2` est créée automatiquement.

### 2. Service de notifications (terminal 2)

```bash
cd creshe/notification-service
cp .env.example .env            # puis renseigner JWT_SECRET_KEY et INTERNAL_API_KEY (mêmes valeurs)
npm install
npm test                        # tests Vitest
npm run dev
```

### 3. Front React (terminal 3)

```bash
cd creshe/frontend
cp .env.example .env.local      # à adapter si l'API n'est pas sur le port 8080
npm install
npm run dev
```

Ouvrez <http://localhost:3000>.

### Créer des comptes de test

```bash
API=http://localhost:8080
TA=$(curl -s -H 'Content-Type: application/json' -d "{\"username\":\"admin\",\"password\":\"$ADMIN_PASSWORD\"}" $API/login | jq -r .token)
curl -s -H 'Content-Type: application/json' -H "Authorization: Bearer $TA" \
  -d '{"firstName":"Sara","lastName":"Edu","username":"edu.sara","password":"test123"}' $API/educateurs
TE=$(curl -s -H 'Content-Type: application/json' -d '{"username":"edu.sara","password":"test123"}' $API/login | jq -r .token)
PID=$(curl -s -H 'Content-Type: application/json' -H "Authorization: Bearer $TE" \
  -d '{"firstName":"Lina","lastName":"Benali","username":"maman.lina","password":"test123","enfant":[]}' $API/parents/add | jq .idU)
curl -s -H 'Content-Type: application/json' -H "Authorization: Bearer $TE" \
  -d "{\"firstName\":\"Adam\",\"lastName\":\"Benali\",\"idp\":$PID}" $API/enfants/add
```

Pour voir le temps réel : connectez-vous avec `edu.sara` dans une fenêtre et `maman.lina` dans une fenêtre de navigation privée. Un clic sur « Pointer l'arrivée » côté éducateur affiche l'alerte immédiatement côté parent.
