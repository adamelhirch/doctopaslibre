# DoctoPasLibre

Projet M1 MIAGE (groupe N9) : plateforme de prise de rendez-vous patients / médecins.

```
backend/    API REST Java 21 + Spring Boot 4 (Maven), base PostgreSQL Supabase
frontend/   application web React 19 + Vite (npm)
docs/       diagrammes UML, MCD et MLD
```

## Modèle de données et architecture

### Architecture

```mermaid
flowchart LR
    U[Navigateur] --> R["Front React<br/>pages/ · composants/ · api.js"]
    R -- "JSON + cookie de session<br/>http://localhost:8080/api/..." --> C
    subgraph B["Back Spring Boot"]
        C[controller] --> S["service<br/>interface + Impl"] --> D["dao<br/>JpaRepository"] --> M[model<br/>entités JPA]
    end
    D --> DB[("PostgreSQL<br/>Supabase")]
```

Diagrammes techniques du sprint 1 (contrôleurs, services, DAO). Chaque US a son propre controller et son propre service (interface + Impl), pour que deux personnes ne modifient pas le même fichier :

Comptes (création, connexion, déconnexion, profil, suppression, santé+, consentement) :

![Technique comptes](docs/uml/DoctoPasLibre-sprint1-technique-comptes.png)

Recherche et rendez-vous (liste des médecins, proximité, prise de RDV, annulation, historique) :

![Technique recherche et RDV](docs/uml/DoctoPasLibre-sprint1-technique-rdv.png)

Espace médecin (spécialités, horaires, politique d'annulation, spécialité préférée, dermatologie, kiné, chirurgie) :

![Technique espace médecin](docs/uml/DoctoPasLibre-sprint1-technique-medecin.png)

### Diagramme de classes (UML)

![Diagramme de classes du sprint 1](docs/uml/DoctoPasLibre-sprint1.png)

### MCD

![MCD du sprint 1](docs/mcd/mcd-sprint1.png)

Le MLD (tables, clés, choix d'héritage JPA) est dans [docs/mcd/MCD-MLD.md](docs/mcd/MCD-MLD.md).

Sources modifiables : `docs/uml/*.puml` (PlantUML), `docs/uml/DoctoPasLibre-sprint1.mdj` (StarUML), `docs/mcd/mcd-sprint1.mcd` (Mocodo).

## Lancer le back-end

Prérequis : **Java 21** (rien d'autre, Maven est fourni par `mvnw`).

1. Copier `backend/.env.example` en `backend/.env`.
2. Remplir les 3 variables avec les infos Supabase (projet *DoctoPasLibre* > bouton **Connect** > onglet **Session pooler**, demander le mot de passe de la base à Adam) :

   | Variable | Exemple |
   |---|---|
   | `DB_URL` | `jdbc:postgresql://aws-0-eu-west-2.pooler.supabase.com:5432/postgres?sslmode=require` |
   | `DB_USER` | `postgres.lwzjiizfstqujzwrmagt` |
   | `DB_PASSWORD` | le mot de passe de la base |

3. Lancer :

   ```bash
   cd backend
   ./mvnw spring-boot:run        # Windows : mvnw.cmd spring-boot:run
   ```

   Dans IntelliJ : ouvrir le dossier `backend/`, puis lancer `DoctoPasLibreApplication`.

4. Vérifier : <http://localhost:8080/api/sante> doit répondre `"baseDeDonnees":"OK"`.

Variables optionnelles : `PORT` (8080), `DDL_AUTO` (`update`), `SHOW_SQL` (`false`), `CORS_ORIGINES` (`http://localhost:5173,http://localhost:3000`).

⚠️ Le fichier `.env` contient le mot de passe : il est ignoré par Git, ne jamais le commiter.

## Lancer le front-end

Prérequis : **Node.js 20 ou plus** (avec npm). Le back doit tourner en même temps.

```bash
cd frontend
npm install      # la première fois seulement
npm run dev
```

Ouvrir <http://localhost:5173> : la page d'accueil affiche « API : OK » et « Base de données : OK » si le front, le back et la base communiquent.

L'API est appelée sur `http://localhost:8080` par défaut. Pour changer d'adresse, copier `frontend/.env.example` en `frontend/.env.local`.

### Organisation du front (`frontend/src`)

| Fichier / dossier | Contenu |
|---|---|
| `api.js` | client de l'API : `api.get('/api/...')`, `api.post(...)`, envoie le cookie de session |
| `App.jsx` | liste des routes (une `<Route>` par écran) |
| `pages/` | un écran par fichier, ex. `InscriptionPage.jsx` |
| `composants/` | morceaux réutilisables (`Entete.jsx`, formulaires, cartes…) |

Commandes utiles : `npm run build` (version de production dans `dist/`), `npm run lint`.

## Organisation du back (`fr.doctopaslibre`)

Architecture en couches de l'UML technique (`uml/equipe/` du dossier partagé) :

| Package | Contenu |
|---|---|
| `controller` | contrôleurs REST (`/api/...`) |
| `service` | interface `XxxService` + implémentation `XxxServiceImpl` |
| `dao` | interfaces `XxxDAO extends JpaRepository<Entite, Long>` |
| `model` | entités JPA (`@Entity`) |
| `config` | CORS, `BCryptPasswordEncoder` |

Chaque US crée ses propres classes : un `XxxController` et un `XxxService` + `XxxServiceImpl` par US (voir ses sous-tâches Jira). Les entités et les DAO partagés sont créés une seule fois par l'US indiquée dans Jira ; une autre US ne les modifie que si sa sous-tâche le dit. Les tables sont créées automatiquement par Hibernate à partir des entités (`ddl-auto=update`).

Front React : les appels vers l'API se font sur `http://localhost:8080/api/...` avec `credentials: 'include'` (la connexion utilise la session).

## Routes

| Méthode | Route | Rôle |
|---|---|---|
| GET | `/api/sante` | API et base OK (200) ou base injoignable (503) |

Chaque US ajoute ici ses routes.

## Tests

```bash
cd backend && ./mvnw test
```
