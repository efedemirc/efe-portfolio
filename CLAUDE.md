# CLAUDE.md

Personal portfolio website: a CV-style site backed by a full stack application.

## Stack

- Backend: Java 21, Spring Boot 4.1, Spring Data JPA, PostgreSQL, Flyway (`backend/`)
- Frontend: React + TypeScript, Vite, oxlint (`frontend/`)
- Infra: Docker Compose, Caddy (HTTPS), nginx (serves the frontend and proxies `/api`), GitHub Actions

## Commands

- Database only: `docker compose up -d db`
- Backend: `cd backend && ./mvnw spring-boot:run` (Windows: `.\mvnw.cmd spring-boot:run`)
- Backend tests: `cd backend && ./mvnw verify` (needs Docker, uses Testcontainers)
- Frontend: `cd frontend && npm install && npm run dev` (http://localhost:5173)
- Frontend checks: `npm run lint && npm test && npm run build`
- Full stack: `docker compose up --build` (http://localhost:3000)
- Server: see `docs/deployment.md`

## Conventions

- One feature per branch (`feature/<name>`), one pull request per feature. Never push to `main` directly.
- Backend packages are organized by feature: `com.efedemirc.portfolio.<feature>` containing
  entity, repository, service, controller and a response record. The API returns records,
  never entities.
- Flyway owns the schema (`ddl-auto: validate`). Never edit an applied migration;
  every change is a new `V<n>__description.sql` in `backend/src/main/resources/db/migration`.
- Use `Locale.ROOT` for `toUpperCase` / `toLowerCase`, so the result does not depend on the machine.
- Site content is in English.
- No secrets in the repository. Configuration comes from environment variables;
  `.env` is git-ignored and `.env.example` lists names only.
