# DailyTech — milestone 3

DailyTech is a learning app for tech learners. Milestone 1 established account registration and sign-in, session-protected APIs, PostgreSQL/Flyway, and the first Software Engineering track. Milestone 2 added persisted study plans with day-by-day outlines. Milestone 3 adds lesson reading and saved per-user completion progress. Quizzes, email, and AI generation remain later milestones.

## Architecture in this milestone

- `backend/`: Java 21, Spring Boot REST API, Spring Security session authentication, Spring Data JPA, Flyway.
- `frontend/`: React + TypeScript + Vite. The development server proxies `/api` requests to Spring Boot.
- `docker-compose.yml`: local PostgreSQL only. Both app processes run directly on your computer for easy debugging.
- `backend/src/main/resources/db/migration/`: Flyway migrations. V2 adds the ordered starter curriculum and study plans; V3 adds lesson content and completion tracking.

Passwords are BCrypt-hashed. Browser sessions use an HTTP-only session cookie and a CSRF token. No AI or email credentials exist in this starter.

## Requirements

- JDK 21
- Maven 3.9+
- Node.js 20+
- Docker Desktop with Docker Compose

## Run locally

1. Start PostgreSQL from the repository root:

   ```sh
   docker compose up -d postgres
   ```

   Local-only database defaults are in `docker-compose.yml` and `backend/src/main/resources/application.properties`. For a different password, export `DATABASE_PASSWORD` before starting Docker and the backend.

2. Start the API in a terminal:

   ```sh
   cd backend
   mvn spring-boot:run
   ```

   Startup runs any pending Flyway migrations, creates account, track, curriculum, plan, lesson, and progress tables, and seeds the Software Engineering track, curriculum, and starter lesson text. On an existing local database, Flyway applies V3 automatically; do not delete the Docker volume.

3. In another terminal, install frontend packages and start Vite:

   ```sh
   cd frontend
   npm install
   npm run dev
   ```

4. Open the Vite URL shown in the terminal (normally `http://localhost:5173`). Create an account and sign in. Choose Software Engineering, set the plan duration, daily study minutes, and start date, preview the plan, then save it. The saved plan unlocks the lesson panel; open the next lesson, mark it complete, and watch progress advance.

## Run tests

From `backend/`:

```sh
mvn test
```

The API integration tests use an in-memory H2 database with a test schema and short curriculum fixture; Docker/PostgreSQL is not required for tests. The production PostgreSQL schema and full curriculum are created by Flyway when the app connects to PostgreSQL.

From `frontend/`:

```sh
npm test
npm run build
```

## API starter endpoints

- `GET /api/auth/csrf` — initialize/read the CSRF token for the browser.
- `POST /api/auth/register` — create an account (email, password, displayName).
- `POST /api/auth/login` — create an authenticated session.
- `GET /api/auth/me` — current signed-in user.
- `POST /api/auth/logout` — invalidate the session.
- `GET /api/tracks` — list active tracks (requires sign-in).
- `POST /api/study-plan/preview` — calculate the schedule and fit warnings without saving.
- `POST /api/study-plan` — create or replace the signed-in user's study plan.
- `GET /api/study-plan` — retrieve the signed-in user's saved plan.
- `GET /api/learning` — get lesson completion totals and the next uncompleted lesson in the saved plan.
- `POST /api/learning/{curriculumItemId}/complete` — mark a planned lesson complete; repeated completion is safe.

## Planning behavior

The starter Software Engineering curriculum has a fixed learning order and estimated minutes per activity. The planner fills each local calendar day in order without splitting an activity. If one activity alone takes longer than the daily time setting, the day is flagged. If the selected duration ends before all curriculum activities are placed, the preview reports how many remain. Previewing is non-persistent; saving replaces the current user's previous plan. Dates are interpreted and returned as local dates alongside the IANA time-zone identifier from the browser.

The first release is a learning scaffold, not a production deployment: production requires HTTPS, managed secrets, account recovery, rate limiting, email verification, and deployment-specific session/cookie settings.
