# DoctoPasLibre

Projet M1 MIAGE (groupe N9) : plateforme de prise de rendez-vous patients / médecins.

```
backend/    API REST Java 21 + Spring Boot 4 (Maven), base PostgreSQL Supabase
frontend/   application React (à venir)
```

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

## Organisation du code (`fr.doctopaslibre`)

Architecture en couches de l'UML technique (`uml/equipe/` du dossier partagé) :

| Package | Contenu |
|---|---|
| `controller` | contrôleurs REST (`/api/...`) |
| `service` | interface `XxxService` + implémentation `XxxServiceImpl` |
| `dao` | interfaces `XxxDAO extends JpaRepository<Entite, Long>` |
| `model` | entités JPA (`@Entity`) |
| `config` | CORS, `BCryptPasswordEncoder` |

Chaque US crée ses propres classes (voir ses sous-tâches Jira). Les tables sont créées automatiquement par Hibernate à partir des entités (`ddl-auto=update`).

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
