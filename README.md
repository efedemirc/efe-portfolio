# efe-portfolio

My personal portfolio website, built as a real full stack application rather than a static page:
the content lives in a database, a REST API serves it, and the CV is created as a PDF from the same data.

**Stack:** Java 21, Spring Boot 4, PostgreSQL, Flyway, React, TypeScript, Vite, Docker, Caddy, GitHub Actions

> The setup for the server is ready, the site is not online yet.

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/images/site-dark.png" />
  <img src="docs/images/site-light.png" width="600" alt="The site on a desktop screen: name, summary, CV button and the start of the timeline" />
</picture>
<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/images/phone-dark.png" />
  <img src="docs/images/phone-light.png" width="195" alt="The site on a phone" />
</picture>

## Architecture

```mermaid
flowchart LR
    browser([Browser]) -->|HTTPS| caddy[Caddy]
    caddy --> nginx[nginx with the React build]
    nginx -->|"/api"| backend[Spring Boot]
    backend --> db[(PostgreSQL)]
```

- `frontend/`: React and TypeScript single page app. It follows the light or dark mode of the visitor.
- `backend/`: read-only REST API. Every feature has a package of its own, from the table to the endpoint.
  The API returns records, never database entities.
- Flyway owns the database schema and the content. Hibernate only checks that the entities match.
- Caddy is only used on the server, where it takes care of the certificate. In development, Vite sends
  `/api` to the backend.
- The site has no login, no contact form, no analytics and no cookies. It stores nothing about visitors.

| Endpoint | Returns |
| --- | --- |
| `GET /api/profile` | Name, headline, summary and contact links |
| `GET /api/experience`, `/api/education`, `/api/projects` | The entries of the timeline |
| `GET /api/skills`, `/api/languages` | Skills by category, spoken languages with their level |
| `GET /api/cv.pdf` | The CV as a PDF |

## Run it

Requires Docker.

```powershell
docker compose up --build
```

The site then runs on your machine on port 3000 and the API on port 8080.

## Develop locally

Requires Docker, Java 21 and Node.js 22.22.2+ or 24.15+. Maven is not needed, the wrapper downloads it.
Use one terminal for the backend and one for the frontend (PowerShell):

```powershell
docker compose up -d db              # database only

cd backend
.\mvnw.cmd spring-boot:run           # API on :8080

cd frontend
npm install
npm run dev                          # site on :5173
```

On macOS and Linux, use `./mvnw` instead of `.\mvnw.cmd`.

## Environment variables

Development needs none of them. The server does not start without the ones marked as required, which are
read from a file named `.env`, see [`.env.example`](.env.example).

| Variable | Server | Purpose |
| --- | --- | --- |
| `SITE_DOMAIN` | required | Domain of the site, for the certificate and the link previews |
| `DB_USER` | required | Database user, `portfolio` in development |
| `DB_PASSWORD` | required | Database password |
| `DB_URL` | set by Compose | JDBC address of the database, only needed to run the backend elsewhere |
| `SITE_URL` | set by Compose | Address for the link previews, read when the frontend is built |

No secret is ever committed. `.env` is git-ignored and `.env.example` only holds names and fake values.

## Tests

```powershell
cd backend
.\mvnw.cmd verify

cd ..\frontend
npm install
npm run lint
npm test
npm run build
```

The backend tests need a running Docker: Testcontainers starts a temporary PostgreSQL and Flyway
builds the schema in it, so the migrations are tested too. Your local database is not touched. The CV
tests read the finished PDF and check its text, links, fonts and number of pages.

GitHub Actions runs all of this for every pull request. It also starts the setup for the server with
[`scripts/smoke-test.sh`](scripts/smoke-test.sh) and checks HTTPS, open ports, backup and restore.

## Deployment

`compose.prod.yml` runs the site on a server, with HTTPS and a closed database. The steps, updates and
backups are described in [docs/deployment.md](docs/deployment.md).

## CV download

`GET /api/cv.pdf` creates the CV from the same content the site shows, so both always match. The text
can be selected and searched, the fonts are embedded. The last file is kept in memory and only
created again after the content has changed.

- [openhtmltopdf](https://github.com/openhtmltopdf/openhtmltopdf) (LGPL 2.1 or later, used unmodified)
- [Source Sans 3](https://github.com/adobe-fonts/source-sans) (SIL Open Font License, see
  `backend/src/main/resources/fonts/LICENSE.md`)

## Changing the content

The API is read-only and the site has no login, so there is no account that could be attacked. The
content is changed with a new Flyway migration, `V<n>__description.sql` in
`backend/src/main/resources/db/migration`, and goes through a pull request like any other change.
