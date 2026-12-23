# efe-portfolio

My personal portfolio website, built as a real full stack application rather than a static page:
the content lives in a database and is served by a REST API.

**Stack:** Java 21, Spring Boot 4, PostgreSQL, Flyway, React, TypeScript, Vite, Docker, GitHub Actions

> Work in progress. The setup for the server is ready, the site is not online yet.

## Architecture

```
browser ──> nginx (React build) ──/api──> Spring Boot ──> PostgreSQL
```

- `backend/` Spring Boot REST API. Flyway manages the database schema.
- `frontend/` React + TypeScript single page app, built with Vite.
- In development, Vite proxies `/api` to the backend; in Docker, nginx does the same.

## Run it

Requires Docker.

```powershell
Copy-Item .env.example .env   # then edit the values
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
builds the schema in it, so the migrations are tested too. Your local database is not touched.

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

## Secrets

No secret is ever committed. All credentials are read from environment variables;
`.env` is git-ignored and `.env.example` only lists the variable names.
