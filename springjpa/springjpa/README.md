# Student Management REST API

A Java 17+, Spring Boot, Spring Data JPA, and H2 REST API. The project currently uses Gradle (the existing project build system). H2 runs in memory by default; no database installation is required.

## Run the application

Open the project in IntelliJ IDEA and run `StudentApiApplication`, or from a terminal in the project directory run:

```text
.\gradlew.bat bootRun
```

The API listens at `http://localhost:8080`. H2 console: `http://localhost:8080/h2-console` with JDBC URL `jdbc:h2:mem:studentdb`, username `sa`, and an empty password.

## API authentication

All `/api/**` requests use HTTP Basic authentication. In Postman, open the **Authorization** tab, choose **Basic Auth**, and enter the development defaults:

- Username: `student`
- Password: `change-me`

Override these defaults with the `STUDENT_API_AUTH_USERNAME` and `STUDENT_API_AUTH_PASSWORD` environment variables before starting the application. The configured password is BCrypt-encoded and checked by `DaoAuthenticationProvider` against the configured `UserDetailsService`. This example uses an in-memory user store for practice; use a persistent user store and secure credentials for a deployed application.

## API conventions

All endpoints use `/api/students` and require Basic Auth. Send and receive JSON. For POST and PUT, use `Content-Type: application/json`. `StudentRequest` requires a non-blank name and department, valid email, year 1–6, and a phone number containing 7–15 digits with an optional leading `+`. Emails are trimmed and stored lowercase; duplicates are rejected without regard to case.

Example request body (use for POST and PUT):

```json
{
  "name": "Asha Sharma",
  "email": "asha@example.com",
  "department": "Computer Science",
  "year": 2,
  "phoneNumber": "+919876543210"
}
```

## Postman tests

Create a collection or use the following requests. For requests with a body, select **Body → raw → JSON** and paste the example above. Replace `1` in ID URLs with the ID returned by create.

| Test | Method and URL | Expected |
|---|---|---|
| Create a student | `POST http://localhost:8080/api/students` | `201 Created`; student JSON including generated `id` |
| Retrieve all students | `GET http://localhost:8080/api/students` | `200 OK`; JSON array |
| Retrieve one student | `GET http://localhost:8080/api/students/1` | `200 OK`; student JSON |
| Update a student | `PUT http://localhost:8080/api/students/1` | `200 OK`; updated student JSON |
| Delete a student | `DELETE http://localhost:8080/api/students/1` | `204 No Content` |
| Retrieve nonexistent student | `GET http://localhost:8080/api/students/999999` | `404 Not Found`; JSON error |
| Invalid email | `POST http://localhost:8080/api/students` with `"email": "not-an-email"` | `400 Bad Request`; `validationErrors.email` explains the format error |
| Duplicate email | Create a student, then POST again with the same email (case-insensitive) | `409 Conflict`; JSON error |

Error responses have this shape; `validationErrors` is empty except for bean-validation failures:

```json
{
  "timestamp": "2026-01-01T10:00:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "Student with id 999999 was not found",
  "path": "/api/students/999999",
  "validationErrors": {}
}
```

## Design and important annotations

- `@SpringBootApplication` enables Boot auto-configuration and component scanning.
- `@Entity`, `@Id`, and `@GeneratedValue` map `Student` to a JPA table with a generated ID. A database unique constraint protects email uniqueness as well as the service-level duplicate check.
- `@RestController` and the mapping annotations expose HTTP endpoints; the controller delegates business operations to `StudentService`.
- `@Service` marks the business layer; constructor injection supplies `StudentRepository`. `@Transactional` makes write operations transactional and read methods read-only.
- `JpaRepository` provides persistence operations; derived `existsBy...` methods check email collisions.
- `@Valid` runs Jakarta Bean Validation on request DTOs. `@RestControllerAdvice` converts exceptions into consistent JSON error responses.
- Request/response DTO records keep persistence entities out of the public API.

## Switch to MySQL later

MySQL Server is required for a MySQL connection; MySQL Workbench alone is a client and does not provide the database server. Create a database after installing/running MySQL Server:

```sql
CREATE DATABASE studentdb CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

Then make these changes in `build.gradle`:

1. Remove `runtimeOnly 'com.h2database:h2'`.
2. Add `runtimeOnly 'com.mysql:mysql-connector-j'`.

Configure the connection without changing any API or service code. For example, set these environment variables before starting the app:

```text
DB_URL=jdbc:mysql://localhost:3306/studentdb
DB_DRIVER=com.mysql.cj.jdbc.Driver
DB_USERNAME=your_mysql_user
DB_PASSWORD=your_mysql_password
DDL_AUTO=update
```

Use your locally configured database credentials; do not commit them. The existing `application.properties` reads these variables and defaults to H2 when `DB_URL` is unset. `DDL_AUTO=update` is convenient for local development; for production, use a schema migration tool such as Flyway and set `DDL_AUTO=validate`. H2 data is in-memory and is not copied into MySQL—create the schema and repopulate/import any data separately.

## Tests

Run the API integration tests with:

```text
.\gradlew.bat test
```
