# First Java CRUD REST

Customer CRUD application built with **Java 17 + Spring Boot 3.5**, exposing its functionality through a **REST API** (JSON).
Created for the **Team Project – IT** course at Vistula University (optional advanced assignment).

- **Student ID:** 76034
- **GitHub account:** vistula-team-project-76034-lab

The REST API and the web page (GUI at `http://localhost:8080/`) work on the **same data** – the page itself calls the API.

## Technologies

| Part | Technology |
|------|------------|
| Language | Java 17 |
| Framework | Spring Boot 3.5 (Spring Web, Spring Data JPA, Bean Validation) |
| Database | H2 (embedded, stored in `./data/customers.mv.db`) |
| API documentation / testing | Swagger UI (springdoc-openapi), `requests.http`, curl – screenshots in `doc/` were made with Swagger UI |
| Tests | JUnit 5 + MockMvc (`src/test/java`) |

## Architecture

```
HTTP request (JSON)
      │
      ▼
CustomerController   (@RestController, /api/customers)   ← maps URLs + HTTP methods, returns status codes
      │
      ▼
CustomerService      (@Service)                          ← business logic, throws CustomerNotFoundException
      │
      ▼
CustomerRepository   (Spring Data JPA)                   ← generated SQL queries
      │
      ▼
H2 database          (table CUSTOMER)

ApiExceptionHandler  (@RestControllerAdvice)             ← converts errors to JSON with 400 / 404
InfoController       (/api/info)                         ← application information
```

| File | Purpose |
|------|---------|
| `src/main/java/pl/vistula/crud/FirstJavaCrudRestApplication.java` | Entry point; adds 3 demo customers on first start |
| `customer/Customer.java` | JPA entity + validation rules |
| `customer/CustomerRepository.java` | Database access (Spring Data JPA) |
| `customer/CustomerService.java` | Business logic |
| `customer/CustomerController.java` | REST endpoints |
| `customer/CustomerNotFoundException.java` | Error → 404 |
| `common/ApiExceptionHandler.java` | JSON error responses (400 / 404) |
| `info/InfoController.java` | `GET /api/info` |
| `src/main/resources/application.properties` | Configuration (database, student ID, version) |
| `src/main/resources/static/index.html` | Web page (GUI) using the API |
| `requests.http` | Ready-made requests for IntelliJ IDEA HTTP Client |
| `doc/` | Screenshots of the running application and API tests |

## How to run

**Requirements:** JDK 17 or newer.

### Option A – IntelliJ IDEA (easiest)
1. *File → Open…* and select the project folder (the one with `pom.xml`). Wait until Maven downloads the dependencies.
2. If IntelliJ asks for a JDK: *File → Project Structure → SDK → Download JDK* → version 17 or 21.
3. Open `src/main/java/pl/vistula/crud/FirstJavaCrudRestApplication.java` and click the green ▶ next to `main`.
4. When the console shows `Started FirstJavaCrudRestApplication`, open:
   - GUI: <http://localhost:8080/>
   - Swagger UI: <http://localhost:8080/swagger-ui.html>
   - H2 console: <http://localhost:8080/h2-console> (JDBC URL `jdbc:h2:file:./data/customers`, user `sa`, no password)

### Option B – Maven in a terminal
```bash
mvn spring-boot:run
```

### Run the tests
```bash
mvn test
```
(or right-click `src/test/java` → *Run 'All Tests'* in IntelliJ)

## API endpoints

Base URL: `http://localhost:8080`

| Method | Endpoint | Description | Success | Errors |
|--------|----------|-------------|---------|--------|
| GET | `/api/customers` | Return all customers | 200 OK | – |
| GET | `/api/customers/{id}` | Return a customer by ID | 200 OK | 404 Not Found, 400 (ID not a number) |
| POST | `/api/customers` | Create a customer | 201 Created (+ `Location` header) | 400 Bad Request |
| PUT | `/api/customers/{id}` | Update a customer | 200 OK | 400 Bad Request, 404 Not Found |
| DELETE | `/api/customers/{id}` | Delete a customer | 204 No Content | 404 Not Found |
| GET | `/api/customers?name=John` | Filter by first or last name (contains, case-insensitive) | 200 OK | – |
| GET | `/api/info` | Application information | 200 OK | – |
| GET | `/api/customers/statistics` | Number of customers + contributor ID (added by my partner via PR) | 200 OK | – |

Customer JSON:

```json
{ "id": 1, "firstName": "John", "lastName": "Smith", "email": "john.smith@example.com" }
```

Validation rules: `firstName`, `lastName` and `email` are required, `email` must be a valid e-mail address.

Error response example (`GET /api/customers/999`):

```json
{
  "timestamp": "2026-11-26T10:00:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "Customer with id 999 not found"
}
```

## Example API requests (curl)

```bash
# all customers
curl http://localhost:8080/api/customers

# one customer
curl http://localhost:8080/api/customers/1

# create
curl -X POST http://localhost:8080/api/customers \
     -H "Content-Type: application/json" \
     -d '{"firstName":"Piotr","lastName":"Nowak","email":"piotr.nowak@example.com"}'

# update
curl -X PUT http://localhost:8080/api/customers/1 \
     -H "Content-Type: application/json" \
     -d '{"firstName":"John","lastName":"Brown","email":"john.brown@example.com"}'

# delete
curl -X DELETE http://localhost:8080/api/customers/2

# filter
curl "http://localhost:8080/api/customers?name=John"

# application info
curl http://localhost:8080/api/info
```

> On Windows PowerShell use `curl.exe` instead of `curl`, or use Swagger UI / `requests.http`.

## Screenshots (`doc/`)

| Screenshot | What it shows |
|------------|---------------|
| `doc/01-app-running.png` | Application started locally in IntelliJ IDEA (Spring Boot console) |
| `doc/01b-gui.png` | Web page (GUI) showing the same data as the REST API |
| `doc/02-get-all.png` | `GET /api/customers` → 200 |
| `doc/03-get-by-id.png` | `GET /api/customers/1` → 200 |
| `doc/04-post.png` | `POST /api/customers` → 201 |
| `doc/05-put.png` | `PUT /api/customers/1` → 200 |
| `doc/06-delete.png` | `DELETE /api/customers/{id}` → 204 |
| `doc/07-filter.png` | `GET /api/customers?name=John` → 200 |
| `doc/08-error-404.png` | `GET /api/customers/999` → 404 |
| `doc/09-error-400.png` | `POST` with invalid data → 400 |
| `doc/10-info.png` | `GET /api/info` → 200 |
| `doc/11-statistics.png` | `GET /api/customers/statistics` → 200 (after the partner's Pull Request) |

## Pull Requests (team collaboration)

**Status: pending.** I have not been assigned a partner yet, so the `/api/customers/statistics` Pull Request exchange
has not been completed. Links to both merged Pull Requests will be added here once it is done.

- **Pull Request I created in my partner's repository:** pending
- **Pull Request I received and merged into my repository:** pending
