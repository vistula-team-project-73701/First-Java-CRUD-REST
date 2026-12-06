# Customer Manager REST

First Java CRUD – REST API Extension · Team Project – IT

- Student ID: **73701** · GitHub: [vistula-team-project-73701](https://github.com/vistula-team-project-73701)
- Partner student ID: **72930** · GitHub: [vistula-team-project-72930](https://github.com/vistula-team-project-72930)
- Repository: https://github.com/vistula-team-project-73701/First-Java-CRUD-REST
- Partner repository: https://github.com/vistula-team-project-72930/First-Java-CRUD-REST

A Spring Boot application for managing customers through a browser interface and a JSON REST API. Both clients use the same service and persistent SQL database.

## Run locally

Install JDK 21 or JDK 25. Maven 3.9.9 is provided by the Maven Wrapper and is downloaded on the first build. No separate database installation is needed.

Windows PowerShell, from this repository:

```powershell
$env:JAVA_HOME = 'C:/path/to/jdk-21'
./mvnw.cmd clean verify
& "$env:JAVA_HOME/bin/java.exe" -jar target/customer-manager-1.0.0.jar
```

Linux/macOS, with JAVA_HOME pointing to a supported JDK:

```sh
sh mvnw clean verify
"$JAVA_HOME/bin/java" -jar target/customer-manager-1.0.0.jar
```

Open http://localhost:8080. The interface supports listing, creating, editing, deleting and filtering customers. The H2 file database is stored at `data/customers.mv.db`, excluded from Git, and survives application restarts. Start the application from the same directory each time. `WRITE_DELAY=0` flushes committed changes immediately.

Default application owner ID: `73701`. Statistics contributor ID: `72930`. Optional environment overrides: `STUDENT_ID`, `CONTRIBUTOR_STUDENT_ID`, `PORT` (default 8080), `DATABASE_URL`, `DATABASE_USER`, `DATABASE_PASSWORD`. Never commit credentials. This classroom application has no authentication and should use synthetic customer data.

## Architecture

```mermaid
flowchart LR
  UI[HTML and JavaScript] -->|HTTP JSON| API[REST controllers]
  HTTP[HTTP client] --> API
  API --> Service[CustomerService]
  Service --> Repository[Spring Data JPA repository]
  Repository --> Database[(H2 file database)]
```

`CustomerInput` validates incoming fields. `CustomerController` maps HTTP operations to `CustomerService`; the service uses constructor injection, transactional writes and `CustomerRepository`. `ApiExceptionHandler` returns structured Problem Details for invalid input and missing records. The database assigns customer IDs.

Table: `customers(id BIGINT identity primary key, first_name VARCHAR(100) not null, last_name VARCHAR(100) not null, email VARCHAR(254) not null)`. Email addresses are validated but are not required to be unique. The simple name filter reads the small teaching dataset and performs a literal, case-insensitive substring search over the full name.

## REST API

Base URL: `http://localhost:8080`. Requests and responses use JSON. POST and PUT require `Content-Type: application/json`.

| Method | Endpoint | Behaviour |
| --- | --- | --- |
| GET | `/api/customers` | 200, all customers as an array |
| GET | `/api/customers/{id}` | 200, one customer; 404 if missing |
| POST | `/api/customers` | 201, stored customer and Location header |
| PUT | `/api/customers/{id}` | 200, replace all editable fields; 404 if missing |
| DELETE | `/api/customers/{id}` | 204, no body; 404 if missing |
| GET | `/api/customers?name=John` | 200, case-insensitive full-name substring matches |
| GET | `/api/info` | 200, public application information |
| GET | `/api/customers/statistics` | 200, live customer count and contributor student ID |

Customer request:

```json
{"firstName":"John","lastName":"Smith","email":"john@example.com"}
```

Example response (the actual generated ID may differ):

```json
{"id":1,"firstName":"John","lastName":"Smith","email":"john@example.com"}
```

Names must not be blank and have a maximum length of 100 characters. Email must not be blank, must have a valid format and has a maximum length of 254 characters. Malformed JSON, unknown fields, invalid parameter types and invalid input return 400. Missing records return 404. A filter with no matches returns 200 and an empty array. A successful DELETE has no response body.

Public information:

```json
{"studentId":"73701","applicationName":"Customer Manager REST","version":"1.0.0"}
```

Statistics response when the database contains two customers:

```json
{"totalCustomers":2,"contributorStudentId":"72930"}
```

`totalCustomers` is calculated from the repository for every request. It is independent of the browser's current name filter.

## Example requests

`requests.http` contains a complete HTTP Client sequence. It saves the POST response ID and reuses it in subsequent requests. With curl in PowerShell:

```powershell
curl.exe -i http://localhost:8080/api/customers
curl.exe -i -X POST http://localhost:8080/api/customers -H "Content-Type: application/json" --data-binary '@doc/customer.json'
curl.exe -i 'http://localhost:8080/api/customers?name=John'
curl.exe -i http://localhost:8080/api/info
curl.exe -i http://localhost:8080/api/customers/statistics
```

For update/delete, replace `RETURNED_ID` with the actual numeric ID returned by POST:

```powershell
curl.exe -i -X PUT http://localhost:8080/api/customers/RETURNED_ID -H "Content-Type: application/json" --data-binary '@doc/customer-update.json'
curl.exe -i -X DELETE http://localhost:8080/api/customers/RETURNED_ID
curl.exe -i http://localhost:8080/api/customers/RETURNED_ID
```

The final GET returns 404 after successful deletion. To check validation, POST `doc/customer-invalid.json`; expect 400.

## Tests and screenshots

Run `./mvnw.cmd clean verify` on Windows or `sh mvnw clean verify` on Linux/macOS. Tests use isolated in-memory H2 databases rather than the local application's file. Coverage includes CRUD, successful status codes, invalid input, malformed JSON, missing records, name filters, the public information endpoint, statistics and the browser entry point.

Actual local execution evidence is stored in [doc/](doc/): application screenshot, GET/POST/PUT/DELETE responses, filtering, validation error, application information and dynamic statistics. The HTTP transcript records the requests and actual responses; screenshots render those captured responses. [Verification details](doc/VERIFICATION.md) describe the environment and results.

## Contributions and Pull Requests

Repository owner (73701): base customer CRUD, shared browser/API data flow, validation, SQL persistence and repository documentation.

Partner account (72930): statistics controller, repository-backed count, browser summary and regression tests through a reviewed Pull Request.

- Partner's merged statistics PR in this repository: [vistula-team-project-72930 — PR #1](https://github.com/vistula-team-project-73701/First-Java-CRUD-REST/pull/1).
- Reciprocal merged statistics PR in the partner repository: [vistula-team-project-73701 — PR #1](https://github.com/vistula-team-project-72930/First-Java-CRUD-REST/pull/1).

## Submission

Choose Online text submission in Platon and submit only:

https://github.com/vistula-team-project-73701/First-Java-CRUD-REST

The repository is separate from previous assignments. No public application deployment is required by this assignment; run it locally using the commands above.

## References

- https://docs.spring.io/spring-boot/3.5/
- https://docs.spring.io/spring-framework/reference/web/webmvc.html
- https://docs.spring.io/spring-data/jpa/reference/
- https://www.h2database.com/html/features.html
- https://www.rfc-editor.org/rfc/rfc9110
- https://www.rfc-editor.org/rfc/rfc9457
