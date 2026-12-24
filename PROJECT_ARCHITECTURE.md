# Enterprise Workflow Demo: Architecture

## Purpose

One Spring Boot application contains three business modules. The modules share a PostgreSQL database and common API error handling. This is an independent portfolio project with fictional data. The module themes are inspired by document intake, device telemetry, and business reporting work; this repository is not employer or client software.

## Architecture overview

```mermaid
flowchart LR
    Client["API client"] --> Web["Spring REST API"]
    Web --> Intake["Intake module"]
    Web --> Telemetry["Telemetry module"]
    Web --> Reporting["Reporting module"]
    Intake --> IntakeService["Document service"]
    Telemetry --> TelemetryService["Telemetry service"]
    Reporting --> ReportService["Report service"]
    IntakeService --> DocumentRepo["Document repository"]
    TelemetryService --> TelemetryRepo["Telemetry repository"]
    ReportService --> DocumentRepo
    ReportService --> TelemetryRepo
    DocumentRepo --> DB[("PostgreSQL")]
    TelemetryRepo --> DB
```

## Request flow

1. A client sends JSON to a controller endpoint.
2. Jakarta Bean Validation checks the request DTO.
3. The controller delegates the operation to its module service.
4. The service applies workflow rules and calls a Spring Data JPA repository.
5. The repository reads or writes a PostgreSQL entity.
6. The service maps the entity to a response record; the controller returns JSON.
7. `ApiExceptionHandler` converts validation, malformed-body, and not-found exceptions into consistent HTTP Problem Details responses.

## Modules and boundaries

| Module | Domain responsibility | Main endpoints | Resume skill themes |
| --- | --- | --- | --- |
| `intake` | Accept document metadata and track its workflow status | `/api/documents` | Java, OOP, Spring Boot, REST, SQL/JPA, validation, exception handling |
| `telemetry` | Store and retrieve fictional device readings | `/api/telemetry` | Java, REST, persistence, data validation, troubleshooting concepts |
| `reporting` | Summarize document statuses and readings by device | `/api/reports/summary` | SQL-backed reporting, aggregation, business metrics |

## Data model

### `documents`

- `id`: generated primary key
- `file_name`: required filename
- `document_type`: required category
- `submitted_by`: required email address
- `status`: `RECEIVED`, `PROCESSING`, `APPROVED`, `NEEDS_REVIEW`, or `REJECTED`
- `submitted_at`: timestamp assigned when saved

### `telemetry_readings`

- `id`: generated primary key
- `device_id`: required device identifier
- `reading_type`: required measurement name
- `value`: decimal measurement
- `unit`: required unit label
- `recorded_at`: timestamp assigned when saved

## Source layout

```text
src/main/java/com/vinay/enterpriseworkflow/
├── EnterpriseWorkflowApplication.java
├── common/
│   ├── ApiExceptionHandler.java
│   └── ResourceNotFoundException.java
├── intake/
│   ├── DocumentController.java
│   ├── DocumentRecord.java
│   ├── DocumentRepository.java
│   ├── DocumentResponse.java
│   ├── DocumentService.java
│   ├── DocumentStatus.java
│   ├── CreateDocumentRequest.java
│   └── UpdateDocumentStatusRequest.java
├── telemetry/
│   ├── TelemetryController.java
│   ├── TelemetryRecord.java
│   ├── TelemetryRepository.java
│   ├── TelemetryResponse.java
│   ├── TelemetryService.java
│   └── CreateTelemetryRequest.java
└── reporting/
    ├── ReportController.java
    ├── ReportService.java
    └── ReportSummary.java

src/test/java/com/vinay/enterpriseworkflow/
├── intake/
│   ├── DocumentServiceTest.java
│   └── DocumentControllerTest.java
├── telemetry/
│   └── TelemetryServiceTest.java
└── reporting/
    └── ReportServiceTest.java
```

## Design choices

- The code is a modular monolith: one deployable application, with separate packages for each business area.
- Controllers handle HTTP mapping; services handle operations; repositories handle database access.
- Request and response records separate external API shapes from database entities.
- Database credentials are configurable through environment variables. The values in Docker Compose are for local development only.
- Hibernate schema update is convenient for this learning demo. A production system should use versioned database migrations and stricter schema management.
- Pagination is enabled for document and device-reading list endpoints.

## Build sequence for learning

1. Read `pom.xml` and start the empty application.
2. Implement and understand the intake entity, DTOs, repository, service, and controller.
3. Add the telemetry module using the same layering pattern.
4. Add the reporting service that reads through both repositories.
5. Study the JUnit/Mockito service tests and MockMvc API test; add tests for additional cases such as invalid telemetry and report summaries with no data.
6. Run locally, inspect logs, and try invalid requests.
7. Add README examples, then commit small changes to GitHub.

## Later extensions (only after the core works)

- Add Spring Batch to generate a scheduled daily report.
- Add a Python utility that submits sample telemetry using the API.
- Add Kafka only if you want to practice asynchronous events; keep the first version synchronous and easy to debug.
- Add deployment manifests or an AWS environment only when you can explain the configuration and security choices.
