# MoneyFlow API

REST API for personal finance management: JWT authentication, expense CRUD, advanced filters and financial reports.

## Features

- **EPI-001 — Authentication and users:** registration, login (JWT), profile retrieval and update.
- **EPI-002 — Expense management:** create, list, view details, update (partial PATCH) and delete expenses.
- **EPI-003 — Advanced filters:** by predefined period (`LAST_WEEK`, `LAST_MONTH`, `LAST_3_MONTHS`), custom date range, categories and amount range.
- **EPI-004 — Reports:** monthly summary, category distribution and monthly spending trend.

## Stack

- Java 21
- Spring Boot 4.1.0
- MariaDB
- Spring Data JPA, Spring Security, Spring Validation, Spring WebMVC
- JWT (jjwt 0.12.6)
- Lombok
- Maven

## Project structure

```
moneyflow-api/
├── backend/                # REST API (Spring Boot): source code, tests and containers
│   ├── src/                # Java source code
│   ├── Dockerfile.yml      # Backend image
│   ├── docker-compose.yml      # Backend only in a container
│   ├── docker-compose.db.yml   # DB + backend in containers
│   └── .env.example            # Environment variables template
├── database/               # SQL scripts: schema (init.sql) and DB user (init-user.sql)
├── docs/                   # Project documentation
│   ├── requirements/       # Epics and user stories (Documentacion.md)
│   └── diagrams/           # C4 diagrams (context, containers, components) and entity-relationship
└── postman/                # Documented Postman collection
```

## Prerequisites

- **Docker option:** only [Docker](https://www.docker.com/).
- **Local option:** JDK 21, MariaDB and Maven 3.9+.

## Configuration

Copy the example file and fill in the values:

```bash
cp backend/.env.example backend/.env
```

| Variable | Description |
|---|---|
| `DB_URL` | MariaDB connection string |
| `DB_USERNAME` | Database user |
| `DB_PASSWORD` | Database password |
| `JWT_KEY` | Base64 secret key (min. 32 bytes) to sign tokens |
| `JWT_EXPIRATION` | Token expiration in milliseconds (e.g. `3600000` = 1 hour) |

## How to run

### Docker option (recommended)

Runs the database (MariaDB container) and the backend without installing anything:

```bash
cd backend
docker compose -f docker-compose.db.yml up --build
```

The API starts at `http://localhost:8080`. The DB is initialized automatically with the schema and the application user (`database/init.sql` and `database/init-user.sql`). Data persists in the `db_data` volume; to delete it: `docker compose -f docker-compose.db.yml down -v`.

### Alternative Docker option: backend only in a container

For those who already have their own MariaDB instance (local or another container) and only want to run the API:

```bash
cd backend
docker compose -f docker-compose.yml up --build
```

Make sure `DB_URL` in `.env` points to a MariaDB instance reachable from the container. If your DB runs on the host machine, use `host.docker.internal` (Docker Desktop) or your machine's IP instead of `localhost`.

### Local option

1. Create the database:

```bash
# Run the initialization script (creates the moneyflow DB and the users/expenses tables)
source database/init.sql
```

2. Run the API:

```bash
cd backend
./mvnw spring-boot:run
```

## Tests

```bash
cd backend
./mvnw test
```

## Endpoints

> Detailed documentation for each endpoint (parameters, validations and examples) is available in the Postman collection (`postman/MONEYFLOW-API.postman_collection.json`).

### Auth (public)

| Method | Route | Description |
|--------|-------|-------------|
| POST | `/api/auth/register` | User registration |
| POST | `/api/auth/login` | Login (returns a JWT token) |

### Users (authenticated)

| Method | Route | Description |
|--------|-------|-------------|
| GET | `/api/users/me` | Get own profile |
| PATCH | `/api/users/me` | Update profile |

### Expenses (authenticated)

| Method | Route | Description |
|--------|-------|-------------|
| POST | `/api/expense/create` | Create expense |
| GET | `/api/expense/list` | List expenses (with optional filters) |
| GET | `/api/expense/{id}` | Get expense details |
| PATCH | `/api/expense/{id}` | Update expense (partial PATCH) |
| DELETE | `/api/expense/{id}` | Delete expense |

**`GET /api/expense/list` filters:** `category` (one or more comma-separated), `expensePeriod` (`LAST_WEEK`, `LAST_MONTH`, `LAST_3_MONTHS`), `expenseStartDate`, `expenseEndDate`, `minAmount`, `maxAmount`.

### Reports (authenticated)

| Method | Route | Description |
|--------|-------|-------------|
| GET | `/api/report/monthly-summary` | Monthly summary |
| GET | `/api/report/category-distribution` | Expense distribution by category |
| GET | `/api/report/trend` | Monthly spending trend |

## Predefined categories

`GROCERIES`, `LEISURE`, `ELECTRONICS`, `UTILITIES`, `CLOTHING`, `HEALTH`, `TRANSPORT`, `EDUCATION`, `OTHERS`

## Supported currencies

`USD`, `EUR`, `COP`

## Postman

The Postman collection is documented endpoint by endpoint (description, parameters, validations, response codes and examples). Import it into Postman and use the **Docs** view of each request.

## License

[MIT](LICENSE)
