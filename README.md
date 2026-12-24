# Enterprise Workflow Demo

A Java/Spring Boot portfolio project with three related modules in one application:

1. **Document intake** — create document records and track status.
2. **Device telemetry** — submit fictional readings and search them by device.
3. **Reporting** — summarize document status counts and telemetry counts by device.

This is an independent learning project with fictional data. It is not software from or for any employer or client.

## Stack

Java 21, Spring Boot 3.5, Spring Web, Jakarta Bean Validation, Spring Data JPA, PostgreSQL, Maven, Docker, GitHub Actions.

## Run it

Requirements: Java 21, Maven 3.6.3 or later, and Docker Compose.

Start the API and database:

```bash
docker compose up --build
```

The API base URL is `http://localhost:8080`. Stop containers with `docker compose down`; add `-v` only when you also want to delete the local database volume.

Run the Maven build:

```bash
mvn verify
```

JUnit 5 and Mockito tests cover the document, telemetry, and reporting services. A MockMvc test also covers document API creation and request validation.

## API endpoints

| Method | Path | Purpose |
| --- | --- | --- |
| `POST` | `/api/documents` | Create a document intake record |
| `GET` | `/api/documents?page=0&size=20` | List documents with pagination |
| `GET` | `/api/documents/{id}` | Get one document |
| `PATCH` | `/api/documents/{id}/status` | Change a document status |
| `POST` | `/api/telemetry` | Submit a device reading |
| `GET` | `/api/telemetry/{id}` | Get one reading |
| `GET` | `/api/telemetry?deviceId=US-100&page=0&size=50` | List readings for one device |
| `GET` | `/api/reports/summary` | Get status and device totals |

## Try the API

Create a document:

```bash
curl -X POST http://localhost:8080/api/documents \
  -H 'Content-Type: application/json' \
  -d '{"fileName":"sample-1042.pdf","documentType":"CLAIM","submittedBy":"demo@example.com"}'
```

Change its status (replace `1` with the ID returned above):

```bash
curl -X PATCH http://localhost:8080/api/documents/1/status \
  -H 'Content-Type: application/json' \
  -d '{"status":"PROCESSING"}'
```

Submit a fictional telemetry reading:

```bash
curl -X POST http://localhost:8080/api/telemetry \
  -H 'Content-Type: application/json' \
  -d '{"deviceId":"US-100","readingType":"probe-temperature","value":36.7,"unit":"C"}'
```

Get the combined summary:

```bash
curl http://localhost:8080/api/reports/summary
```

## Project structure

See [`PROJECT_ARCHITECTURE.md`](PROJECT_ARCHITECTURE.md) for the architecture diagram, request flow, entity fields, module responsibilities, and suggested learning sequence.

Test classes are under `src/test/java/com/vinay/enterpriseworkflow/`. They use Mockito to isolate services from repositories and MockMvc to exercise the document HTTP endpoint and validation behavior.

## Learning path

Work through the intake module first, then telemetry, and then reporting. Read the corresponding tests after implementing each service; try changing a behavior and updating its test. The GitHub Actions workflow runs `mvn verify` on pushes and pull requests to `main`.
