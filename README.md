# efe-portfolio

My personal portfolio website, built as a real full stack application rather than a static page:
the content lives in a database and is served by a REST API.

**Stack:** Java 21, Spring Boot 4, PostgreSQL, Flyway, React, TypeScript, Vite, Docker, GitHub Actions

> Work in progress. Planned next: editing the content in an admin panel and a CV download generated as
> PDF on the server.

## Architecture

```
browser ──> nginx (React build) ──/api──> Spring Boot ──> PostgreSQL
```

- `backend/` Spring Boot REST API. Flyway manages the database schema.
- `frontend/` React + TypeScript single page app, built with Vite.
- In development, Vite proxies `/api` to the backend; in Docker, nginx does the same.

## Run it

Requires Docker. Create your `.env` file first:

```powershell
Copy-Item .env.example .env
```

Then fill in the admin login. The application does not start without it.

1. Choose a password of at most 72 bytes (BCrypt ignores the rest). This command asks for it
   twice and prints `admin:` followed by the hash. Copy only the part after the colon into
   `ADMIN_PASSWORD_HASH`, inside the single quotes.

   ```powershell
   docker run --rm -it httpd:2.4-alpine htpasswd -nBC 12 admin
   ```

2. Create the key that signs the login token and copy it into `JWT_SECRET`:

   ```powershell
   $bytes = New-Object byte[] 32
   [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes)
   [Convert]::ToBase64String($bytes)
   ```

Start everything:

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

## Admin login

- One account, configured through environment variables. Only the content, the health check and the
  login are public, every other request is refused.
- The login token is a signed JWT in an `HttpOnly`, `Secure`, `SameSite=Strict` cookie, so scripts
  cannot read it. Changes also need a CSRF token, because browsers send cookies automatically.
- A token is valid for two hours. Logging out deletes the cookie, a new `JWT_SECRET` ends every session.
- After five failed logins, an address has to wait up to 15 minutes. `X-Forwarded-For` only counts
  when nginx has set it.

## Editing the content

Visitors only read. These requests need the admin login and a CSRF token:

| Request | Effect |
| --- | --- |
| `PUT /api/admin/profile` | Replace the profile |
| `POST /api/admin/{experience,projects,skills}` | Add an item |
| `PUT /api/admin/{experience,projects,skills}/{id}` | Replace an item |
| `DELETE /api/admin/{experience,projects,skills}/{id}` | Delete an item for good |
| `PUT /api/admin/{projects,skills}/order` | Save the order, body `{"ids": [3, 1, 2]}` |

Invalid values are answered with status 400 and a message for each field. A request that cannot be
read at all, for example because of broken JSON, gets a 400 without field messages.

## Secrets

No secret is ever committed. All credentials are read from environment variables;
`.env` is git-ignored and `.env.example` only lists the variable names.
