# DailyTech — Foundation 1

A small full-stack foundation for DailyTech: account registration and sign-in, secure session-based access, and a seeded Software Engineering learning track. This repository intentionally contains milestone 1 only; personalized study plans and later milestones remain in the main development workspace.

## Stack

- Java 21, Spring Boot 3.4.3, Spring Security, Spring Data JPA, Flyway
- React 19, TypeScript, Vite, Vitest
- PostgreSQL 17 (Docker Compose)

## Requirements

Install Java 21, Maven 3.9+, Node.js 20+, npm, and Docker Desktop.

## Run locally

1. Copy `.env.example` to `.env` and adjust the local database password if desired.
2. Start PostgreSQL with `docker compose up -d`.
3. In `backend`, run `mvn spring-boot:run`.
4. In another terminal, enter `frontend`, run `npm install`, then `npm run dev`.
5. Open the Vite URL shown in the terminal (typically http://localhost:5173).

The API uses `http://localhost:8080`; Vite proxies `/api` requests to it. Flyway applies the initial schema and inserts the first track at startup.

## Verify

- Backend: `cd backend && mvn test`
- Frontend tests: `cd frontend && npm install && npm test`
- Frontend production build: `cd frontend && npm run build`

## Foundation endpoints

- `GET /api/auth/csrf` — initialize browser CSRF protection
- `POST /api/auth/register` — create an account
- `POST /api/auth/login` — authenticate and create a server session
- `GET /api/auth/me` — current signed-in user
- `POST /api/auth/logout` — invalidate the session
- `GET /api/tracks` — list available learning tracks (requires sign-in)

Mutating browser requests require the CSRF token returned by the CSRF endpoint in the `X-XSRF-TOKEN` header. Passwords are stored as BCrypt hashes.
