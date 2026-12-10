# Todo Agenda

A small Spring Boot REST API for managing todos and a daily agenda, with a
scheduled background service that checks for due todos and emits reminders.

## Features

- Create, read, update, and delete todos
- Filter todos by completed / active status
- Due dates and automatic "reminder" checks on a schedule
- Per-todo reminder cooldown to avoid spamming
- H2 in-memory database with a browser console for local development

## Tech Stack

| Area      | Technology                      |
|-----------|---------------------------------|
| Language  | Java 21                         |
| Framework | Spring Boot 3.3.5               |
| Web       | Spring MVC (REST)               |
| Persistence | Spring Data JPA / Hibernate, H2 |
| Scheduling | Spring `@Scheduled`            |
| Build     | Maven                           |
| Testing   | JUnit 5, Mockito, AssertJ       |

## Architecture

The app follows a conventional layered Spring structure:

```
controller  ->  repository  ->  H2 database
    |               ^
    |               |
    +--> domain.Todo <-- service.ReminderService (scheduled)
```

- **`TodoAgendaApplication`** – Spring Boot entry point; enables scheduling.
- **`controller/TodoController`** – REST endpoints under `/api/todos`; uses the
  repository directly for CRUD.
- **`repository/TodoRepository`** – Spring Data JPA repository with derived
  query methods (completed/active filtering, due-date lookup).
- **`domain/Todo`** – JPA entity (`id`, `title`, `description`, `completed`,
  `createdDate`, `dueDate`, `lastReminderSent`).
- **`service/ReminderService`** – polls for due, incomplete todos and records a
  reminder (currently logs only) while respecting a cooldown window.

## Getting Started

### Prerequisites

- JDK 21
- Maven 3.9+

### Run the app

```bash
mvn spring-boot:run
```

The API starts on http://localhost:8080.

### Build

```bash
mvn clean package
```

### Run tests

```bash
mvn test
```

### H2 console (local)

- URL: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:todoagenda`
- User: `sa` · Password: *(empty)*

## API

Base path: `/api/todos`

| Method | Path                   | Description                 |
|--------|------------------------|-----------------------------|
| GET    | `/api/todos`           | List all todos              |
| GET    | `/api/todos/{id}`      | Get a todo by id            |
| POST   | `/api/todos`           | Create a todo               |
| PUT    | `/api/todos/{id}`      | Update a todo               |
| DELETE | `/api/todos/{id}`      | Delete a todo               |
| GET    | `/api/todos/completed` | List completed todos        |
| GET    | `/api/todos/active`    | List active (incomplete) todos |

### Example

```bash
# Create
curl -X POST http://localhost:8080/api/todos \
  -H "Content-Type: application/json" \
  -d '{"title":"Buy milk","description":"2%","dueDate":"2026-12-11T09:00:00"}'

# List active
curl http://localhost:8080/api/todos/active
```

## Configuration

Key settings live in `src/main/resources/application.yml`:

| Property                            | Default   | Purpose                          |
|-------------------------------------|-----------|----------------------------------|
| `server.port`                       | `8080`    | HTTP port                        |
| `app.reminders.polling.interval-ms` | `1800000` | Scheduler interval (30 min)      |
| `app.reminders.cooldown.seconds`    | `3600`    | Min time between reminders (1 h) |
| `app.reminders.email.enabled`       | `false`   | Email reminders (not wired yet)  |
| `app.reminders.push.enabled`        | `false`   | Push reminders (not wired yet)   |

Mail/SMTP settings are placeholders; email and push delivery are not yet
implemented — reminders are currently written to the application log.
