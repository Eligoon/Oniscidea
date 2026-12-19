# Oniscidea

## Project Overview

### Vision

Oniscidea is a backend API for planning and tracking training. Users can organize profiles, calendars, training programs, exercises, and workout logs. Training sessions are scheduled and managed through Oniscidea's own training calendar.

### Links

- **Deployed API:** https://api.oniscidea.dk
- **Source code repository:** https://github.com/Eligoon/Oniscidea
- **Portfolio website:** https://eligoon.github.io/portfolio-2026/

## Architecture

### System overview

Oniscidea is a Java REST API. HTTP requests are handled by controllers, business rules and workflows are implemented in services, and DAOs provide database access through JPA/Hibernate. The application uses PostgreSQL for data persistence and JWT authentication for protected API routes.

### Application structure

- **Controllers (`app.controllers`)** — map HTTP routes to application operations and translate requests and responses.
- **Services (`app.services`)** — contain business logic for users, profiles, training calendars and sessions, programs, exercises, logs, and notes.
- **DAOs (`app.daos`)** — handle persistence and retrieval through the JPA entity manager.
- **Entities (`app.entities`)** — represent the domain model and its database relationships.
- **DTOs (`app.dtos`)** — define request and response data shapes.
- **Authentication** — `JwtService` creates and handles JWTs, and `JwtAuthentication` protects API routes.
- **Tests (`src/test`)** — automated tests for application behavior.

### Technologies

- Java 25 (project configuration)
- Javalin
- JPA / Hibernate
- PostgreSQL
- Maven
- JWT authentication
- JUnit, Gherkin and Cucumber and the testing tools configured in the project
- Docker, Caddy and Watchtower for deployment
- Git and GitHub for version control

### Architecture diagram

![Architecture diagram](img.png)

### Key design decisions

**Layered architecture.** Controllers, services, DAOs, and entities have separate responsibilities. This keeps HTTP handling separate from business logic and database operations, making the application easier to maintain and test.

**JWT authentication.** The login endpoint issues a token. Protected `/api/` routes require authentication, while registration, login, and selected public read endpoints are exceptions.

**DTOs for the API.** Request and response DTOs keep API payloads separate from the persistence entities.

**Centralized error handling.** The Javalin application maps API exceptions to HTTP status codes and structured error responses.

## Data Model

### ERD

![Entity relationship diagram](docs/ERD.png)

### Important entities and relationships

- **User** — registered account with a name, email, password, timestamps, and one or more profiles.
- **Profile** — belongs to a user. A profile groups that user's training calendars, training programs, and notes.
- **TrainingCalendar** — belongs to a profile and contains training sessions.
- **TrainingSession** — belongs to a training calendar and a training program. It stores the date, start and end times, completion state, and notes. A session can have exercise logs and can optionally belong to a recurring training session series.
- **TrainingSessionSeries** — defines an optional weekly recurring schedule. It stores the start date, optional end date, start and end times, associated calendar and training program, and whether the series is active. Each generated occurrence is an independent training session.
- **TrainingProgram** — belongs to a profile and contains ordered training-program exercises.
- **TrainingProgramExercise** — joins a training program to an exercise and stores its order and planned sets, reps, and rest time.
- **Exercise** — stores an exercise name and description. It can be a shared exercise or owned by a user, and it can be associated with multiple body parts.
- **BodyPart** — has a name and color and can be associated with multiple exercises.
- **ExerciseLog** — records an exercise performed in a training session and belongs to that session and an exercise. It contains set logs.
- **SetLog** — records an individual set, including set number, weight, reps, RIR (reps in reserve), and completion state.
- **Note** — a titled text note belonging to a profile.

The main ownership path is `User → Profile → TrainingCalendar → TrainingSession`. Profiles also own training programs and notes. Training sessions reference a training program and can optionally belong to a `TrainingSessionSeries`. A series generates independent weekly training sessions within the requested date range. Workout results are recorded through `TrainingSession → ExerciseLog → SetLog`. Training programs connect to exercises through `TrainingProgramExercise`, and exercises and body parts have a many-to-many relationship.

## API Documentation

All application endpoints use the `/api` prefix. Except for the public routes described below, requests must include a valid JWT in the `Authorization` header using the `Bearer <token>` format. The exact JSON fields for each operation are defined by the corresponding DTOs.

### Authentication and users

| Method | Endpoint | Purpose |
|---|---|---|
| `POST` | `/api/users` | Register a user |
| `POST` | `/api/login` | Log in and receive authentication credentials |
| `GET` | `/api/users` | List users (authenticated) |
| `GET` | `/api/users/{id}` | Get a user |
| `PUT` | `/api/users/{id}` | Update a user |
| `DELETE` | `/api/users/{id}` | Delete a user |

### Profiles

| Method | Endpoint | Purpose |
|---|---|---|
| `POST` | `/api/profiles` | Create a profile |
| `GET` | `/api/profiles` | List profiles |
| `GET` | `/api/profiles/{id}` | Get a profile |
| `PUT` | `/api/profiles/{id}` | Update a profile |
| `DELETE` | `/api/profiles/{id}` | Delete a profile |

### Training programs and exercises in programs

| Method | Endpoint | Purpose |
|---|---|---|
| `POST` | `/api/training-programs` | Create a training program |
| `GET` | `/api/training-programs` | List training programs |
| `GET` | `/api/training-programs/{id}` | Get a training program |
| `PUT` | `/api/training-programs/{id}` | Update a training program |
| `DELETE` | `/api/training-programs/{id}` | Delete a training program |
| `POST` | `/api/training-programs/{id}/exercises` | Add an exercise to a program |
| `DELETE` | `/api/training-programs/{id}/exercises/{exerciseId}` | Remove an exercise from a program |

### Training calendars and sessions

| Method | Endpoint | Purpose |
|---|---|---|
| `POST` | `/api/calendars` | Create a training calendar |
| `GET` | `/api/calendars` | List training calendars |
| `GET` | `/api/calendars/{id}` | Get a calendar |
| `PUT` | `/api/calendars/{id}` | Update a calendar |
| `DELETE` | `/api/calendars/{id}` | Delete a calendar |
| `POST` | `/api/training-sessions` | Create a training session, optionally with weekly recurrence |
| `GET` | `/api/training-sessions` | List training sessions |
| `GET` | `/api/training-sessions/range?from={date}&to={date}` | Get training sessions within a date range and generate any missing recurring occurrences |
| `GET` | `/api/training-sessions/{id}` | Get a session |
| `PUT` | `/api/training-sessions/{id}` | Update a session |
| `DELETE` | `/api/training-sessions/{id}` | Delete a session |
| `POST` | `/api/training-session-series/{id}/stop?removeFutureUncompleted={true\|false}` | Stop a recurring series, optionally removing future uncompleted sessions |

Example request to create a training session:

```http
POST /api/training-sessions
Content-Type: application/json
Authorization: Bearer <token>
```

```json
{
  "calendarId": 4,
  "trainingProgramId": 1,
  "date": "2026-11-06",
  "startTime": "10:00:00",
  "endTime": "10:45:00",
  "notes": "Strength training",
  "repeatWeekly": true,
  "recurrenceEndDate": "2026-12-18"
}
```

The `repeatWeekly` and `recurrenceEndDate` fields are optional. When `repeatWeekly` is true, the session starts a weekly recurring series. The end date is optional; when omitted, the series continues until manually stopped.

A recurring series can also be edited from a selected occurrence onward. Changes apply to the selected and future uncompleted occurrences, while completed sessions retain their original details and workout logs. When the date is changed, future occurrences are shifted by the same number of days.

Recurring occurrences are generated when sessions are requested for a date range. Existing occurrences are not duplicated when the same range is requested again. Each occurrence is an independent training session with its own completion state, notes, and exercise logs.

A recurring series can be stopped while retaining all existing sessions, or stopped while removing future uncompleted sessions. Completed sessions and their exercise logs are preserved.

A successful response includes the created session's ID and its fields, including recurrence information when applicable.

### Exercises and body parts

| Method | Endpoint | Purpose |
|---|---|---|
| `POST` | `/api/exercises` | Create an exercise |
| `GET` | `/api/exercises` | List exercises |
| `GET` | `/api/exercises/{id}` | Get an exercise |
| `PUT` | `/api/exercises/{id}` | Update an exercise |
| `DELETE` | `/api/exercises/{id}` | Delete an exercise |
| `POST` | `/api/exercises/{id}/body-parts/{bodyPartId}` | Associate a body part with an exercise |
| `DELETE` | `/api/exercises/{id}/body-parts/{bodyPartId}` | Remove a body-part association |
| `POST` | `/api/body-parts` | Create a body part |
| `GET` | `/api/body-parts` | List body parts |
| `GET` | `/api/body-parts/{id}` | Get a body part |
| `PUT` | `/api/body-parts/{id}` | Update a body part |
| `DELETE` | `/api/body-parts/{id}` | Delete a body part |

### Logs and notes

| Method | Endpoint | Purpose |
|---|---|---|
| `POST` | `/api/training-sessions/{id}/logs` | Create an exercise log for a session |
| `GET` | `/api/exercise-logs/{id}` | Get an exercise log |
| `POST` | `/api/exercise-logs/{id}/sets` | Create a set log |
| `GET` | `/api/set-logs/{id}` | Get a set log |
| `POST` | `/api/notes` | Create a note |
| `GET` | `/api/notes` | List notes |
| `GET` | `/api/notes/{id}` | Get a note |
| `PUT` | `/api/notes/{id}` | Update a note |
| `DELETE` | `/api/notes/{id}` | Delete a note |

### Other API behavior

- `GET /` returns a simple message indicating that the API is running.
- `GET /api/exercises` and `GET /api/body-parts` are configured as public read endpoints, as are `GET /api/exercises/{id}` and `GET /api/body-parts/{id}`. Registration and login are also public routes.
- API errors use HTTP status codes and JSON error responses. A missing training session returns `404`.

## User Stories

- As a user, I want to register an account.
- As a user, I want to log in and out, and receive a token.
- As a user, I want to be able to pick or create a training session on a calendar.
- As a user, I want to be able to schedule weekly recurring training sessions.
- As a user, I want to be able to stop a recurring series while keeping completed sessions and their workout logs.
- As a user, I want body parts in an exercise to be color coded.
- As a user, I want to be able to write notes for my training sessions.
- As a user, I want to be able to mark if I've done my training or not.
- As a user, I want to be able to write separate notes from training sessions.
- As a user, I want to be able to have several profiles which each have their calendars and notes.
- As a user, I want to view RIR (reps in reserve) and have it calculated automatically.

## Development Notes

The project separates API handling, business logic, and persistence into different layers. Training sessions are managed through Oniscidea's own training calendar, with session dates, times, completion state, and notes stored in the application's database. Weekly recurring sessions are generated as needed when a date range is requested.

For local development, configure the database connection outside source control. Never commit real passwords, access tokens, or other secrets.