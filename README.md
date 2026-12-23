# efe-portfolio

My personal portfolio website, built as a real full stack application rather than a static page:
the content lives in a database and is served by a REST API.

**Stack:** Java 21, Spring Boot 4, PostgreSQL, Flyway, React, TypeScript, Vite, Docker, GitHub Actions

> Work in progress. Planned next: projects and skills sections, contact links, an admin panel with
> JWT login, and a CV download generated as PDF on the server.

## Architecture

```
browser ──> nginx (React build) ──/api──> Spring Boot ──> PostgreSQL
```

- `backend/` Spring Boot REST API. Flyway manages the database schema.
- `frontend/` React + TypeScript single page app, built with Vite.
- In development, Vite proxies `/api` to the backend; in Docker, nginx does the same.

## Run it

Requires Docker.

```bash
cp .env.example .env   # then edit the values
docker compose up --build
```

- Website: http://localhost:3000
- API: http://localhost:8080/api/profile and http://localhost:8080/api/experience
- Health check: http://localhost:8080/actuator/health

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

## Secrets

No secret is ever committed. All credentials are read from environment variables;
`.env` is git-ignored and `.env.example` only lists the variable names.
