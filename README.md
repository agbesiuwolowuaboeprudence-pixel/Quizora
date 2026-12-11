# Quizora

BECE/WASSCE practice-quiz platform: a static HTML/CSS/JS frontend (repository root)
plus a Spring Boot API under [`backend/`](backend/). See [`FRONTEND.md`](FRONTEND.md)
for frontend–backend wiring and [`backend/README.md`](backend/README.md) for the API.

## Run locally

**Backend (zero-setup demo profile — in-memory H2, seeded demo accounts):**

```powershell
cd backend
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=demo"
```

Demo accounts (demo profile only): `admin@quizora.app` / `Admin@123`,
`student@demo.com` / `Student@123`, `school@demo.com` / `School@123`
(institution licence `DEMO-CODE-1234`).

**Frontend:** serve the repository root over HTTP (e.g. VS Code Live Server) and open
`index.html` — do not use `file://`. The frontend's API base URL is configured in
[`api-config.js`](api-config.js) (currently the production Railway backend); set
`window.QUIZORA_API_BASE_URL` to `http://localhost:8080` before `api.js` loads to use
a local backend.

**Production backend** requires PostgreSQL and env vars `DB_PASSWORD`,
`JWT_SECRET` (≥32 chars) and `CORS_ORIGINS` — see `backend/.env.example`.

## Tests

```powershell
cd backend
.\mvnw.cmd test
```

## Fixes in progress

See the fix report on the developer's Desktop (`Quizora-Fixes.md`) and the prepared,
not-yet-applied replacement for `script.js` in `script.js.new`. Nothing here is
committed until explicitly confirmed.
