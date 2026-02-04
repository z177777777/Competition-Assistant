# 竞赛助手 (ZST) Copilot Instructions

## 1. Project Overview
This is a monorepo for "ZST Platform", a competition management system.
- **Root**: `c:/Users/lenovo/Desktop/大二下/竞赛助手/`
- **Backend**: Spring Boot 3 (Java 17)
- **Frontend**: Vue 3 + Vite
- **AI Service**: Python FastAPI
- **Database**: MySQL 8 (managed by Flyway)

## 2. Architecture & Data Flow
- **Service Communication**:
  - Frontend (`:3001`) requests are proxied via Vite to Backend (`:8080`) at `/api`.
  - Prefer relative paths in frontend (e.g., `axios.get('/competitions')`, NOT `http://localhost:8080...`).
- **Data Persistence**:
  - Main data resides in MySQL (`zstdb`).
  - Strict flyway migration rules (`clean-on-validation-error: true`).
  - JSON columns are used for flexible fields (`tags`, `rules`) in MySQL entities.

## 3. Technology Stack & Patterns

### Backend (`/backend`)
- **Framework**: Spring Boot 3.2.1, Hibernate/JPA.
- **Pattern**: Controller (`@RestController`) -> Service -> Repository (`JpaRepository`) -> Entity (`@Entity`).
- **Data Exchange**:
  - Currently uses **Entities directly** in API responses (e.g., `Competition` class).
  - **No separate DTOs** observed for simple CRUD; continue this pattern unless complexity demands otherwise.
- **Database**:
  - `application.yml` manages connection to `localhost:3306`.
  - Migrations: Place SQL files in `backend/src/main/resources/db/migration/`.
  - Naming: `V{version}__{description}.sql`.
- **API**:
  - Prefix: `/api`.
  - CORS: Handled via `@CrossOrigin(origins = "*")` on controllers.

### Frontend (`/frontend`)
- **Framework**: Vue 3 (Composition API), Vite, TypeScript.
- **API Client**:
  - Use `src/utils/api.ts` (pre-configured Axios instance).
  - Endpoints should omit the host domain.
- **Styling**: Standard Vue SFC `<style>` blocks.

### AI Service (`/ai`)
- **Framework**: FastAPI.
- **Key Files**: `app/main.py` contains endpoints (`/predict`, `/crawler/latest`).
- **Dependencies**: Managed in `requirements.txt`.
- **Crawlers**: specialized logic in `main.py` (e.g., using `BeautifulSoup` + `requests`).

## 4. Developer Workflow & Commands

### Prerequisites
- Docker Compose must be running for dependencies (MySQL, Redis).
  ```bash
  docker-compose -f deploy/docker-compose.yml.example up -d mysql redis minio
  ```

### Backend
- **Run**: `mvn spring-boot:run` or main class `com.zst.Application`.
- **Build**: `mvn clean package -DskipTests`.
- **Reset DB**: If Flyway validation fails due to modified SQL files, the service will wipe the DB (configured in `application.yml`).

### Frontend
- **Dev Server**: `npm run dev` (runs on port 3001).
- **Mock Backend**: `npm run mock-backend` (runs on distinct port, useful for UI-only dev).

### AI Service
- **Run**: `uvicorn app.main:app --reload --port 8000`.

## 5. Critical Conventions
- **Entity Fields**: When adding complex data to Entities (like lists of strings/objects), use `@Column(columnDefinition = "json")` and handle serialization if not auto-handled by custom dialects.
- **Port Mapping**:
  - Frontend: 3001
  - Backend: 8080
  - AI Service: 8000
  - MySQL: 3306
- **Version Control**: Do not modify existing `V*__*.sql` migration files if they have run. Create new versions (V+1) instead.
