# DevConnect — Group B

Backend REST API for **DevConnect**, built with Spring Boot 4.1.2, Spring Data JPA, and PostgreSQL to manage developer profiles, projects, skills, and project memberships.

---

## Setup & Database Instructions

### Prerequisites
- **Java 17+** (verified on Java 21)
- **PostgreSQL** running on `localhost:5432`

### 1. Create the PostgreSQL Role and Database
Default configuration in `src/main/resources/application.properties`:
- URL: `jdbc:postgresql://localhost:5432/devconnectB`
- Username: `devconnect_b`
- Password: `scaler123`
- Schema mode: `spring.jpa.hibernate.ddl-auto=update`

Run these statements in `psql` or pgAdmin (one at a time):
```sql
CREATE USER devconnect_b WITH PASSWORD 'scaler123';
CREATE DATABASE "devconnectB" OWNER devconnect_b;
```

### 2. Build, Test, and Run
```powershell
# Run full test suite (requires PostgreSQL running)
.\mvnw.cmd test

# Start the application on http://localhost:8080
.\mvnw.cmd spring-boot:run
```
*(On macOS/Linux, use `./mvnw` instead of `.\mvnw.cmd`.)*

---

## Endpoint List

### Health & Status
| Method | Route | Description | Status Codes |
| :--- | :--- | :--- | :--- |
| `GET` | `/health` | Basic health check | `200` |
| `GET` | `/api/v1/status` | Service metadata & timestamp | `200` |

### Developers (`/api/v1/developers`)
| Method | Route | Description | Status Codes |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/developers` | Create developer | `201`, `400`, `409` |
| `GET` | `/api/v1/developers` | List all developers (summary DTO) | `200`, `204` |
| `GET` | `/api/v1/developers/{id}` | Retrieve developer by ID | `200`, `404` |
| `PUT` | `/api/v1/developers/{id}` | Full update of developer | `200`, `400`, `404`, `409` |
| `PATCH` | `/api/v1/developers/{id}` | Partial update of developer | `200`, `400`, `404`, `409` |
| `GET` | `/api/v1/developers/search?skill=...` | Search developers by skill (case-insensitive) | `200`, `204`, `400` |
| `GET` | `/api/v1/developers/{id}/projects` | List projects owned by or enrolling developer | `200`, `204`, `404` |

### Projects (`/api/v1/projects`)
| Method | Route | Description | Status Codes |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/projects` | Create project | `201`, `400`, `404`, `409` |
| `GET` | `/api/v1/projects` | List all projects (summary DTO) | `200`, `204` |
| `GET` | `/api/v1/projects/{id}` | Retrieve project by ID | `200`, `404` |
| `PUT` | `/api/v1/projects/{id}` | Full update of project | `200`, `400`, `404`, `409` |
| `PATCH` | `/api/v1/projects/{id}` | Partial update of project | `200`, `400`, `404`, `409` |
| `GET` | `/api/v1/projects/search?skill=...` | Search projects by skill (case-insensitive) | `200`, `204`, `400` |
| `GET` | `/api/v1/projects/developer/{developerId}` | List projects associated with a developer | `200`, `204`, `404` |

---

## Request & Response DTO Contracts

Generated IDs (`id` / `developerId` / `projectId`) and timestamps (`createdAt`, `updatedAt`, `joinedAt`) are **server-controlled** and excluded from all request DTOs.

### Developer DTOs
- **`CreateDeveloperRequestDTO`** (`POST`) / **`ReplaceDeveloperRequestDTO`** (`PUT`):
  - Required: `name` (2–100 chars), `email` (valid email), `phoneNumber` (7–20 phone chars), `bio` (max 2000 chars), `yearsOfExperience` (0–60).
  - Optional: `city` (max 100 chars), `gitHubUrl` (GitHub username or profile URL), `linkedInUrl` (max 255 chars), `skills` (`List<String>` of skill names).
  - On `PUT`, omitted or `null` optional fields are cleared (`null` / empty list).
- **`PatchDeveloperRequestDTO`** (`PATCH`):
  - Same mutable fields, all optional.
  - **Omitted fields** remain unchanged.
  - **Explicit `null` on required fields** (`name`, `email`, `phoneNumber`, `bio`, `yearsOfExperience`) returns `400 Bad Request`.
  - **Explicit `null` on optional scalar fields** (`city`, `gitHubUrl`, `linkedInUrl`) clears the field to `null`; **explicit `null` or `[]` on `skills`** clears skills.
- **`DeveloperResponseDTO`** (single-object response for `GET /{id}`, `POST`, `PUT`, `PATCH`):
  - `id`, `name`, `email`, `phoneNumber`, `bio`, `city`, `yearsOfExperience`, `githubUrl`, `linkedinUrl`, `skills` (`List<String>`), `ownedProjects` (`List<DeveloperOwnedProjectSummaryDTO>`: `projectId`, `title`, `status`), `enrolledProjects` (`List<DeveloperEnrolledProjectSummaryDTO>`: `projectId`, `title`, `status`, `memberRole`, `joinedAt`), `createdAt`, `updatedAt`.
- **`DeveloperSummaryResponseDTO`** (list item for `GET /` and `GET /search`):
  - `id`, `name`, `email`, `city`, `yearsOfExperience`, `githubUrl`, `skills`, `ownedProjectCount`, `enrolledProjectCount`.

### Project DTOs
- **`CreateProjectRequestDTO`** (`POST`) / **`ReplaceProjectRequestDTO`** (`PUT`):
  - Required on `POST`: `title` (3–150 chars), `description` (max 2000 chars), `ownerId` (positive `Long` developer ID). `status` (`OPEN`, `IN_PROGRESS`, `COMPLETED`, `CANCELLED`) is optional on `POST` and defaults to `OPEN`.
  - Required on `PUT`: `title`, `description`, `status`, `ownerId`.
  - Optional: `skills` (`List<String>`), `members` (`List<ProjectMemberRequestDTO>` with `developerId` and `memberRole`: `OWNER`, `ADMIN`, `MENTOR`, `CONTRIBUTOR`). On `PUT`, omitted/null `skills` or `members` clear existing assignments.
- **`PatchProjectRequestDTO`** (`PATCH`):
  - **Omitted fields** remain unchanged.
  - **Explicit `null` on required fields** (`title`, `description`, `status`, `ownerId`) returns `400 Bad Request`.
  - **Explicit `null` or `[]` on `skills` or `members`** clears that collection.
- **`ProjectResponseDTO`** (single-object response for `GET /{id}`, `POST`, `PUT`, `PATCH`):
  - `id`, `title`, `description`, `status`, `owner` (`ProjectOwnerSummaryDTO`: `id`, `name`, `email`), `members` (`List<ProjectMemberSummaryDTO>`: `developerId`, `developerName`, `memberRole`, `joinedAt`), `skills` (`List<String>`), `createdAt`, `updatedAt`.
- **`ProjectSummaryResponseDTO`** (list item for `GET /`, `GET /search`, and developer-projects endpoints):
  - `id`, `title`, `description`, `status`, `ownerId`, `ownerName`, `skills`, `memberCount`, `createdAt`.

---

## Checks Performed
1. **Automated Test Suite (`.\mvnw.cmd test`)**: **39/39 passing** (`0` failures, `0` errors):
   - `DeveloperControllerTest` (13 `@WebMvcTest` cases)
   - `ProjectControllerTest` (12 `@WebMvcTest` cases)
   - `DeveloperServiceImplTest` (6 unit tests)
   - `ProjectServiceImplTest` (7 unit tests)
   - `DevConnectApplicationTests` (1 full Spring Boot + Hibernate context test against PostgreSQL `devconnectB`)
2. **Live End-to-End & Restart Persistence Verification**:
   - Packaged `target\DevConnect-0.0.1-SNAPSHOT.jar` and ran live HTTP calls against PostgreSQL `devconnectB`:
     - Developer & Project `POST` (`201`), `GET` (`200`), list (`200`), `PUT` (`200`), `PATCH` (`200`/`400`), skill searches (matching `200`, non-matching `204`), projects by developer ID (`200`/`404`), unknown IDs (`404`), and duplicate conflicts (`409`).
     - Stopped and restarted the server JAR and re-queried records to confirm `PATCH` updates, cleared fields, skills, and project memberships persisted in PostgreSQL.

---

## Incomplete / Out-of-Scope Work
- `DELETE` endpoints for `Developer` and `Project` are not implemented.
- Standalone CRUD controllers for `Skill` and `ProjectMember` are not included (skills are resolved/created on demand and memberships are managed through Project endpoints).
- Pagination and sorting on list/search endpoints are not implemented.
- Authentication and authorization are not included in this milestone.
