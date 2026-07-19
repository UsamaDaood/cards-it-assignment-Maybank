# Cards IT – Java Backend Interview Assignment

**Department:** Delivery & Ops CFS & Core Banking
**Section:** Cards IT

A Spring Boot REST API that manages `CardAccount` records, demonstrating layered
architecture, transactional DB access (MYSQL), request/response logging,
pagination, and a nested 3rd-party API call.

## 🎥 Demo Video

## 🎥 Demo Video

<a href="https://drive.google.com/file/d/1LIFIo6blFdO_E68mQY9K5xDaLaAGwZCE/view?usp=sharing" target="_blank" rel="noopener noreferrer">Watch the demo video</a> — a walkthrough of the API in action via Swagger UI — creating, updating,
paginating, and fetching a card's live currency info via the nested 3rd-party
API call, plus a look at the request/response log file updating in real time.

## 1. Project Structure

```
cards-it-assignment/
├── pom.xml
├── sql/schema.sql                     # reference DDL (auto-created by Hibernate too)
├── postman/Cards-IT-Assignment.postman_collection.json
└── src/main/
    ├── java/com/maybank/cardsit/
    │   ├── CardsItApplication.java    # main class
    │   ├── config/                    # RestTemplate + Swagger config
    │   ├── controller/                # REST endpoints
    │   ├── dto/                       # request/response payloads
    │   ├── entity/                    # JPA entities & enums
    │   ├── exception/                 # custom exceptions + @RestControllerAdvice
    │   ├── filter/                    # request/response logging filter
    │   ├── repository/                # Spring Data JPA repository
    │   └── service/ , service/impl/   # business logic (transactional)
    └── resources/
        ├── application.properties     # MSSQL / server / logging config
        └── logback-spring.xml         # log file appenders
```

## 2. Prerequisites

- Java 17+
- Maven 3.8+
- MSSQL Server running on `localhost:1433` (SQL Server Developer/Express edition is fine)
- A database named **TESTDB** (see `sql/schema.sql` – the app will also auto-create
  the `CARD_ACCOUNT` table on startup via `ddl-auto=update`)

## 3. Configure the Database

Edit `src/main/resources/application.properties` if your local SQL Server
credentials differ from the defaults:

```properties
spring.datasource.url=jdbc:sqlserver://localhost:1433;databaseName=TESTDB;encrypt=false;trustServerCertificate=true
spring.datasource.username=sa
spring.datasource.password=YourStrong@Passw0rd
```

## 4. Run the Application

```bash
mvn spring-boot:run
```

The app starts on `http://localhost:8080`.

- Swagger UI (optional, for quick manual exploration): `http://localhost:8080/swagger-ui.html`
- Logs are written to the `logs/` folder at the project root:
  - `logs/application.log` – general application logs
  - `logs/request-response.log` – every API call's REQUEST and RESPONSE (requirement #4)

## 5. API Endpoints

| #   | Method | Endpoint                           | Description                                                                              | @Transactional |
| --- | ------ | ---------------------------------- | ---------------------------------------------------------------------------------------- | -------------- |
| 1   | POST   | `/api/v1/cards`                    | Create (INSERT) a card                                                                   | ✔              |
| 2   | PUT    | `/api/v1/cards/{id}`               | Update a card                                                                            | ✔              |
| 3   | GET    | `/api/v1/cards/{id}`               | Get a card by id                                                                         | ✔ (readOnly)   |
| 4   | GET    | `/api/v1/cards?page=0&size=10`     | Get all cards, paginated (10/page)                                                       | ✔ (readOnly)   |
| 5   | DELETE | `/api/v1/cards/{id}`               | Delete a card                                                                            | ✔              |
| 6   | GET    | `/api/v1/cards/{id}/currency-info` | **Nested call**: fetch card, then call a 3rd-party FX rate API using the card's currency | ✔ (readOnly)   |

### Nested API call (requirement #7)

`GET /api/v1/cards/{id}/currency-info` flow:

```
Postman/Client -> CardController -> CardService (fetch card from DB)
                                  -> ExternalRateService -> https://open.er-api.com/v6/latest/{currency}
                                  -> merged response returned to client
```

This is a free public API that needs no key, so the endpoint works out of the box.

## 6. Testing with Postman

Import `postman/Cards-IT-Assignment.postman_collection.json` into Postman.

- Collection variable `baseUrl` defaults to `http://localhost:8080`
- Collection variable `cardId` is auto-populated by the "Create Card" request's
  test script, and reused by the following requests
- Suggested run order: Create → Update → Get By Id → Get All (Paginated) →
  Currency Info (nested call) → Delete
- Two negative tests are included (validation error, not-found)

## 7. Sample Request Body (Create/Update Card)

```json
{
  "cardNumber": "4111111111111111",
  "cardHolderName": "John Tan",
  "cardType": "CREDIT",
  "cardStatus": "ACTIVE",
  "expiryDate": "2030-12-31",
  "creditLimit": 15000.0,
  "currency": "USD"
}
```

## 8. Notes

- All responses are wrapped in a consistent `ApiResponse<T>` envelope
  (`success`, `message`, `data`, `timestamp`).
- Validation errors, not-found errors, duplicate card numbers, and 3rd-party
  API failures are all handled centrally by `GlobalExceptionHandler` and
  return meaningful HTTP status codes (400, 404, 409, 502, 500).
- Pagination is capped at 10 records per page server-side, per requirement #6.
