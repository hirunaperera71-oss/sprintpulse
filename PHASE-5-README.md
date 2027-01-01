# SprintPulse Phase 5 — Frontend

## Includes
React + TypeScript + Vite + Tailwind; sign-in; project list/create; sprint overview; task list/create/status updates; dashboard counters.

## Important API assumptions
The frontend defaults to gateway `http://localhost:8080`, login `POST /api/auth/login` returning `accessToken` or `token`, projects `/api/projects`, sprints `/api/projects/{id}/sprints`, tasks `/api/tasks`. These are assumptions, not verified mappings. Compare with your real Phase 1–3 controllers and edit `frontend/src/services/api.ts` if paths or JSON fields differ. Task creation currently sends title, assigneeEmail, status, priority and taskType; add projectId/sprintId if your TaskController requires them.

## Setup (PowerShell)
From repository root, copy `frontend` into your repo. Then:
```powershell
cd frontend
Copy-Item .env.example .env
npm install
npm run dev
```
Open `http://localhost:5173`. Keep the backend gateway running. For production compilation:
```powershell
npm run build
```

## Common errors
- `npm is not recognized`: close/reopen PowerShell, then check `node -v` and `npm -v`.
- `Missing script: dev`: run commands inside the `frontend` folder and confirm `package.json`.
- `Failed to resolve import`: check the import path and filename spelling.
- `Failed to fetch` / network error: start API Gateway and verify `VITE_API_BASE_URL` in `.env`; restart Vite after editing `.env`.
- `401`: login route or token invalid/expired; inspect AuthController and login response.
- `403`: authenticated user lacks permission; inspect backend roles/security rules, don't disable security.
- `404`: frontend URL differs from backend controller mapping; fix `src/services/api.ts`.
- CORS blocked: configure CORS in API Gateway for origin `http://localhost:5173`, methods `GET,POST,PUT,PATCH,DELETE,OPTIONS`, headers `Authorization,Content-Type`. Avoid wildcard origins with credentials.
- `Unexpected token '<'`: API call received HTML; usually wrong gateway URL or route.
- `Login response has no accessToken/token`: inspect actual Phase 2 response JSON and change token extraction in api.ts.
- `Port 5173 already in use`: stop the other Vite process or change port in `vite.config.ts`.
- TypeScript error: run `npm run build`, fix the first error reported; later errors may be cascading.

## Gemini / AI error prompt
Paste the exact error and relevant backend controller code:
```text
I am debugging SprintPulse Phase 5 (React + TypeScript + Vite) on Windows.
Backend is Spring Boot microservices behind an API Gateway.

Diagnose the first/root-cause error. Explain it in simple English.
Identify exact file and line. Give the smallest safe fix and exact PowerShell
verification command. Do not invent endpoint mappings or DTO fields. Compare
frontend requests with the backend controller code I provide. Do not disable
authentication or CORS security as a shortcut.

Command:
[PASTE COMMAND]
Full browser console/terminal error:
[PASTE FULL ERROR]
API base URL from .env:
[PASTE VALUE]
Relevant backend controller and DTO:
[PASTE CODE]
```

## Checklist
- [ ] Frontend copied into repo
- [ ] npm install succeeds
- [ ] Gateway and backend services running
- [ ] Login works
- [ ] Projects load/create
- [ ] Sprint list loads
- [ ] Tasks load/create/update
- [ ] npm run build succeeds

Suggested commit:
```powershell
git add frontend PHASE-5-README.md
git commit -m "feat(frontend): add SprintPulse React workspace"
```

This is a starter frontend. Full Kanban drag-and-drop, attachments UI, analytics and admin screens are not included yet. The frontend has not been run against your local backend, so verify actual API contracts before assuming integration is complete.
