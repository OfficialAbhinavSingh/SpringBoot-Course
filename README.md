# SpringBoot-Course: DevConnect

Code and notes from the SST "Intro to Spring Boot" course. The course builds one project, **DevConnect**, a backend where students find teammates for hackathons based on their skills. The code grows lecture by lecture; each lecture is one commit and has a git tag (`lecture-01`, `lecture-02`, ...).

## Lectures

| # | Date | Topic | Code | Notes |
|---|------|-------|------|-------|
| 1 | 30 Oct | Backend Foundations: Why Frameworks, Why Spring Boot? | theory only | [notes](notes/lecture-01-backend-foundations.md) |
| 2 | 3 Nov | REST APIs and Developer Profiles | project setup, `/health`, `/api/v1/status`, `Developer` model | [notes](notes/lecture-02-rest-apis-and-developer-profiles.md) |
| 3 | 16 Nov | Service Layers and Dependency Injection | annotations, beans/IoC, `GET /api/v1/developers` | [notes](notes/lecture-03-service-layers-and-dependency-injection.md) |
| 4 | 17 Nov | Relational Data and Persistent Profiles | full CRUD on `/api/v1/developers` with in-memory store, search by skill | [notes](notes/lecture-04-relational-data-and-persistent-profiles.md) |

Upcoming: 23 Nov Modeling Projects, Skills, and Team Membership · 30 Nov Validation and Predictable API Errors · 1 Dec Finding Projects and Documenting the API

## Homework: Project model

Same layering as developers (controller -> service interface -> `Impl`, in-memory store):

- `model/Project.java`, `model/ProjectStatus.java` (`OPEN`, `IN_PROGRESS`, `COMPLETED`, `CANCELLED`)
- `controller/ProjectController.java`
- `service/ProjectService.java`, `service/Impl/ProjectServiceImpl.java`

| Method | Endpoint | Controller method |
|---|---|---|
| POST | `/api/v1/projects` | `create()` (returns 201) |
| GET | `/api/v1/projects` | `getAllProjects()` |
| GET | `/api/v1/projects/search?skill=Java` | `getProjectsBySkill()` (case-insensitive) |
| GET | `/api/v1/projects/{id}` | `getProjectById()` (404 if missing) |
| GET | `/api/v1/projects/developer/{developerId}` | `getAllProjectsForDeveloper()` (projects owned by that developer) |
| PUT | `/api/v1/projects/{id}` | `updateProject()` (only fields sent are changed, 404 if missing) |

```bash
P=localhost:8080/api/v1/projects
curl -X POST $P -H 'Content-Type: application/json' \
  -d '{"title":"Hackathon Matcher","description":"Find teammates by skill","ownerId":1,"techStack":["Java","Spring Boot"]}'
curl $P
curl "$P/search?skill=java"
curl $P/1
curl $P/developer/1
curl -X PUT $P/1 -H 'Content-Type: application/json' -d '{"status":"IN_PROGRESS","techStack":["Java","Spring Boot","React"]}'
```

## Run

Needs Java 17+.

```bash
./mvnw spring-boot:run
```

The app starts on `http://localhost:8080`.
