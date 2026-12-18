# Lab 01: Complete the DevConnect API

**Group A** (starter: `ayushsharmasst/DevConnect-2`). Both modules, **Developer** and **Project**, work from HTTP request to PostgreSQL and back, with DTOs at every controller boundary.

## Setup

Needs Java 17+ and PostgreSQL.

```bash
# 1. database (any Postgres works; this is a throwaway one)
docker run -d --name devconnect-pg -e POSTGRES_USER=devconnect_a -e POSTGRES_PASSWORD=<choose-one> \
  -e POSTGRES_DB=devconnecta -p 5432:5432 postgres:15-alpine

# 2. run (no password is stored in the repo)
export DB_PASSWORD=<same-password>
# optional: DB_URL (default jdbc:postgresql://localhost:5432/devconnecta), DB_USERNAME (default devconnect_a)
./mvnw spring-boot:run
```

The app starts on `http://localhost:8080`. Tables are created by Hibernate (`ddl-auto=update`). In an IDE, add `DB_PASSWORD` to the run configuration's environment variables.

## Layers

`controller` (HTTP in/out, DTOs only) -> `service` interface + `Impl` (DTO <-> entity mapping, rules) -> `repository` (JPA, entities only).
Entities never leave the service layer. Skills are sent and returned as **names**; related records are IDs or flat summaries (`ownerId`, `ownerName`, `memberCount`), never nested entities.

## Endpoints

### Developer `/api/v1/developers`

| Method | Path | Request DTO | Success | Errors |
|---|---|---|---|---|
| POST | `/` | `CreateDeveloperRequestDTO` | 201 `DeveloperResponseDTO` | 400 invalid, 409 email/phone exists |
| GET | `/?page=0&size=20&sortBy=name&order=asc` | none | 200 `PageResponseDTO<DeveloperResponseDTO>` (empty page is still 200) | 400 bad page/size/sortBy/order |
| GET | `/{id}` | none | 200 | 404 unknown id |
| PUT | `/{id}` | `UpdateDeveloperRequestDTO` | 200 | 404, 409 email/phone belongs to another developer |
| PATCH | `/{id}` | `PatchDeveloperRequestDTO` | 200 | 404, 409 as PUT |
| GET | `/search?skill=Java` | none | 200 list (case-insensitive, no duplicates) | 404 no match |

### Project `/api/v1/projects`

| Method | Path | Request DTO | Success | Errors |
|---|---|---|---|---|
| POST | `/` | `CreateProjectRequestDTO` | 201 `ProjectResponseDTO`; owner is added as member with role OWNER | 404 owner unknown, 409 same title for this owner |
| GET | `/` | none | 200 list | 404 none exist |
| GET | `/{id}` | none | 200 | 404 unknown id |
| PUT | `/{id}` | `UpdateProjectRequestDTO` | 200 | 404, 409 title clash with owner's other project |
| PATCH | `/{id}` | `PatchProjectRequestDTO` | 200 | 404, 409 as PUT |
| GET | `/search?skill=Java` | none | 200 list (case-insensitive, no duplicates) | 404 no match |
| GET | `/developers/{id}` | none | 200 projects the developer **owns or is a member of**, no duplicates | 404 unknown developer, 404 no projects |

The search endpoints and the project list return 404 when nothing is found (the starter's convention); the paginated developer list returns 200 with an empty page. Errors come back as `{status, error, message, path, timestamp}` (`ErrorResponseDTO`, via `GlobalExceptionHandler`).

### Pagination (`GET /api/v1/developers`)

`page` (0-indexed, default 0), `size` (1-100, default 20), `sortBy` (`name`, `email`, `yearsOfExperience`, `createdAt`, `developerId`; default `name`), `order` (`asc`/`desc`, default `asc`). Anything else is a 400. The response is `{content, page, size, totalElements, totalPages, first, last, empty}`. The service builds `PageRequest.of(page, size, sort)`, calls `developerRepository.findAll(pageable)` and maps the `Page<Developer>` to DTOs; skills are loaded in batches (`default_batch_fetch_size`).

### Errors

All errors are `{status, error, message, path, timestamp}` (plus `errors` for field validation) from `exception/handler/GlobalExceptionHandler`. Stack traces, SQL, table/constraint names and hostnames are never returned (they tell an attacker about the database); they are logged server-side instead.

## DTO fields

**Create/PUT developer:** `name`, `email`, `phoneNumber` (E.164, e.g. `+919876543210`), `bio`, `yearsOfExperience` (0-60) required; `githubUrl`, `linkedInUrl`, `skills` (list of names) optional.
**Developer response:** `id`, `name`, `email`, `bio`, `yearsOfExperience`, `githubUrl`, `linkedinUrl`, `skills` (names), `activeProjectCount`, `createdAt`, `updatedAt`. `phoneNumber` is accepted but not returned.

**Create project:** `projectTitle`, `description`, `ownerId` required; `githubUrl`, `skills` optional. **PUT project:** `projectTitle`, `description` required; `githubUrl`, `skills` optional. The owner cannot change.
**Project response:** `projectId`, `projectTitle`, `description`, `githubUrl`, `ownerId`, `ownerName`, `skills` (names), `memberCount`, `createdAt`.

`id` and `createdAt` are always server-controlled. `updatedAt` changes on every update.

**PUT vs PATCH.** PUT replaces every editable field; optional fields left out (github/linkedin URL, skills) are cleared. PATCH changes only the fields sent. A field omitted **or sent as an explicit `null`** stays unchanged (null never clears a value). For `skills`: omitted/`null` = unchanged, a list (even `[]`) replaces all skills.

## Checks performed

Run on a fresh PostgreSQL 15 container, empty database, 2026-12-18. 42 requests in order (see `postman/DevConnect-Lab01.postman_collection.json`, all 42 passed):

- Developer: create, duplicate email 409, paginated list (defaults, page/size/sort, page past the end, bad size/sortBy/order 400), get by id, non-numeric id 400, unknown id 404, search skill match (any case) and no match 404, PUT (fields replaced, optional ones cleared), PUT with another developer's email 409, PATCH one field (others unchanged), PATCH with explicit null (unchanged), PATCH skills, PATCH with another developer's phone 409, unknown id 404 on PUT/PATCH.
- Project: create (owner auto-added, `memberCount` 1), duplicate title 409, unknown owner 404, list, get by id, unknown id 404, search skill match and no match, projects by developer as owner, unknown developer 404, PUT, PUT/PATCH title clash 409, PATCH one field (others unchanged), PATCH with explicit null, unknown id 404.
- Projects by developer as a **member** (not owner): added a `project_members` row for a second developer with SQL (there is no add-member endpoint yet); the project then appears once in that developer's list and `memberCount` is 2.
- Persistence: stopped and restarted the app with the database still running; developers, projects, skills and member counts were identical. Rows also checked with `psql`.
- Response JSON contains no entity fields (`members`, `projectsOwned`, `techStack`, `owner`).

## Not done / limits

- No endpoint to add or remove project members, or to delete a developer/project (not in the lab).
- Only the owner is added as a member automatically; the member-not-owner check above used SQL.
- `DevConnectApplicationTests.contextLoads` needs a running database, so run `./mvnw -DskipTests package` without one.
- Bean Validation, `GlobalExceptionHandler` and custom exceptions go beyond what the lab requires; authentication and pagination are not implemented.

## Course context

Code and notes from the SST "Intro to Spring Boot" course. The course builds one project, **DevConnect**, a backend where students find teammates for hackathons based on their skills. The code grows lecture by lecture; each lecture is one commit and has a git tag (`lecture-01`, `lecture-02`, ...).

## Lectures

| # | Date | Topic | Code | Notes |
|---|------|-------|------|-------|
| 1 | 30 Oct | Backend Foundations: Why Frameworks, Why Spring Boot? | theory only | [notes](notes/lecture-01-backend-foundations.md) |
| 2 | 3 Nov | REST APIs and Developer Profiles | project setup, `/health`, `/api/v1/status`, `Developer` model | [notes](notes/lecture-02-rest-apis-and-developer-profiles.md) |
| 3 | 16 Nov | Service Layers and Dependency Injection | annotations, beans/IoC, `GET /api/v1/developers` | [notes](notes/lecture-03-service-layers-and-dependency-injection.md) |
| 4 | 17 Nov | Relational Data and Persistent Profiles | full CRUD on `/api/v1/developers` with in-memory store, search by skill | [notes](notes/lecture-04-relational-data-and-persistent-profiles.md) |

Upcoming: 23 Nov Modeling Projects, Skills, and Team Membership · 30 Nov Validation and Predictable API Errors · 1 Dec Finding Projects and Documenting the API
