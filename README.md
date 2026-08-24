# MoneyFlow API

API REST para la gestión de finanzas personales: autenticación con JWT, CRUD de gastos, filtros avanzados y reportes financieros.

## Features

- **EPI-001 — Autenticación y usuarios:** registro, inicio de sesión (JWT), consulta y actualización de perfil.
- **EPI-002 — Gestión de gastos:** crear, listar, ver detalle, actualizar (PATCH parcial) y eliminar gastos.
- **EPI-003 — Filtros avanzados:** por período predefinido (`LAST_WEEK`, `LAST_MONTH`, `LAST_3_MONTHS`), rango de fechas, categorías y rango de montos.
- **EPI-004 — Reportes:** resumen mensual, distribución por categorías y tendencia mensual de gastos.

## Stack

- Java 21
- Spring Boot 4.1.0
- MariaDB
- Spring Data JPA, Spring Security, Spring Validation, Spring WebMVC
- JWT (jjwt 0.12.6)
- Lombok
- Maven

## Estructura del proyecto

```
moneyflow-api/
├── backend/                # API REST (Spring Boot): código fuente, tests y contenedores
│   ├── src/                # Código fuente Java
│   ├── Dockerfile.yml      # Imagen del backend
│   ├── docker-compose.yml      # Solo el backend en contenedor
│   ├── docker-compose.db.yml   # BD + backend en contenedores
│   └── .env.example            # Plantilla de variables de entorno
├── database/               # Scripts SQL: esquema (init.sql) y usuario de BD (init-user.sql)
├── docs/                   # Documentación del proyecto
│   ├── requirements/       # Épicas e historias de usuario (Documentacion.md)
│   └── diagrams/           # Diagramas C4 (contexto, contenedores, componentes) y entidad-relación
└── postman/                # Colección de Postman documentada
```

## Requisitos previos

- **Opción Docker:** solo [Docker](https://www.docker.com/).
- **Opción local:** JDK 21, MariaDB y Maven 3.9+.

## Configuración

Copia el archivo de ejemplo y completa los valores:

```bash
cp backend/.env.example backend/.env
```

| Variable | Descripción |
|---|---|
| `DB_URL` | Cadena de conexión a MariaDB |
| `DB_USERNAME` | Usuario de la base de datos |
| `DB_PASSWORD` | Contraseña de la base de datos |
| `JWT_KEY` | Clave secreta en base64 (mín. 32 bytes) para firmar los tokens |
| `JWT_EXPIRATION` | Expiración del token en milisegundos (ej. `3600000` = 1 hora) |

## Cómo ejecutar

### Opción Docker (recomendada)

Levanta la base de datos (MariaDB en contenedor) y el backend sin instalar nada:

```bash
cd backend
docker compose -f docker-compose.db.yml up --build
```

La API arranca en `http://localhost:8080`. La BD se inicializa automáticamente con el esquema y el usuario de aplicación (`database/init.sql` y `database/init-user.sql`). Los datos persisten en el volumen `db_data`; para borrarlos: `docker compose -f docker-compose.db.yml down -v`.

### Opción Docker alternativa: solo el backend en contenedor

Para quien ya tiene su propia instancia de MariaDB (local u otro contenedor) y solo quiere levantar la API:

```bash
cd backend
docker compose -f docker-compose.yml up --build
```

Asegúrate de que `DB_URL` en `.env` apunte a una instancia de MariaDB accesible desde el contenedor. Si tu BD corre en la máquina host, usa `host.docker.internal` (Docker Desktop) o la IP de tu máquina en lugar de `localhost`.

### Opción local

1. Crea la base de datos:

```bash
# Ejecuta el script de inicialización (crea la BD moneyflow y las tablas users/expenses)
source database/init.sql
```

2. Ejecuta la API:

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

> La documentación detallada de cada endpoint (parámetros, validaciones y ejemplos) está en la colección de Postman (`postman/MONEYFLOW-API.postman_collection.json`).

### Auth (públicos)

| Método | Ruta | Descripción |
|--------|------|-------------|
| POST | `/api/auth/register` | Registro de usuario |
| POST | `/api/auth/login` | Inicio de sesión (devuelve token JWT) |

### Usuarios (autenticado)

| Método | Ruta | Descripción |
|--------|------|-------------|
| GET | `/api/users/me` | Obtener perfil propio |
| PATCH | `/api/users/me` | Actualizar perfil |

### Gastos (autenticado)

| Método | Ruta | Descripción |
|--------|------|-------------|
| POST | `/api/expense/create` | Crear gasto |
| GET | `/api/expense/list` | Listar gastos (con filtros opcionales) |
| GET | `/api/expense/{id}` | Ver detalle de un gasto |
| PATCH | `/api/expense/{id}` | Actualizar gasto (PATCH parcial) |
| DELETE | `/api/expense/{id}` | Eliminar gasto |

**Filtros de `GET /api/expense/list`:** `category` (una o varias separadas por coma), `expensePeriod` (`LAST_WEEK`, `LAST_MONTH`, `LAST_3_MONTHS`), `expenseStartDate`, `expenseEndDate`, `minAmount`, `maxAmount`.

### Reportes (autenticado)

| Método | Ruta | Descripción |
|--------|------|-------------|
| GET | `/api/report/monthly-summary` | Resumen mensual |
| GET | `/api/report/category-distribution` | Distribución de gastos por categoría |
| GET | `/api/report/trend` | Tendencia mensual de gastos |

## Categorías predefinidas

`GROCERIES`, `LEISURE`, `ELECTRONICS`, `UTILITIES`, `CLOTHING`, `HEALTH`, `TRANSPORT`, `EDUCATION`, `OTHERS`

## Monedas soportadas

`USD`, `EUR`, `COP`

## Postman

La colección de Postman está documentada endpoint por endpoint (descripción, parámetros, validaciones, códigos de respuesta y ejemplos). Impórtala en Postman y usa la vista **Docs** de cada request.

## Licencia

[MIT](LICENSE)
