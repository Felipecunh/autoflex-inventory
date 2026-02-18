# Autoflex Inventory Management System

Full-stack web application for managing products, raw materials, and production planning. The system calculates which products can be produced based on available raw material stock, prioritizing higher-value products to maximize production value.

## Tech Stack

| Layer | Technology |
|-------|------------|
| **Backend** | Java 17, Quarkus 3.8, Hibernate ORM with Panache |
| **Frontend** | React 18, TypeScript, Redux Toolkit, React Router v6 |
| **Database** | PostgreSQL 16, Flyway migrations |
| **Testing** | JUnit 5, REST Assured, Mockito, Cypress (E2E) |
| **API Docs** | Swagger UI (OpenAPI 3.0) |
| **Infrastructure** | Docker Compose |

## Prerequisites

- **Java 17+** (JDK)
- **Maven 3.8+** (or use the included `mvnw` wrapper)
- **Node.js 18+** and **npm**
- **Docker** and **Docker Compose** (recommended) or a local PostgreSQL 14+ instance

## Getting Started

### 1. Clone the repository

```bash
git clone https://github.com/felipecunh/autoflex-inventory.git
cd autoflex-inventory
```

### 2. Start the database

**Option A — Docker (recommended):**

```bash
docker-compose up -d
```

This starts a PostgreSQL 16 container on port `5430` with the database `autoflex_inventory` ready to use.

**Option B — Manual PostgreSQL:**

Create a database named `autoflex_inventory` in your local PostgreSQL instance, then set the connection details via environment variables:

```bash
export DB_URL=jdbc:postgresql://localhost:5432/autoflex_inventory
export DB_USERNAME=your_user
export DB_PASSWORD=your_password
```

### 3. Start the backend

```bash
cd backend

# Linux / macOS
./mvnw quarkus:dev

# Windows
mvn quarkus:dev
```

The API starts at **http://localhost:8080**. Flyway automatically creates all database tables on first startup.

### 4. Start the frontend

```bash
cd frontend
npm install
npm start
```

The application opens at **http://localhost:3000**.

## API Documentation

Once the backend is running, the interactive Swagger UI is available at:

**http://localhost:8080/q/swagger-ui**

The OpenAPI 3.0 spec (JSON) is available at `http://localhost:8080/q/openapi`.

All endpoints are organized by tags: **Products**, **Raw Materials**, **Product-Raw Material Association**, and **Production**.

## Running Tests

### Backend tests

The backend uses **H2 in-memory database** for tests — no external database required.

```bash
cd backend

# Linux / macOS
./mvnw test

# Windows
mvn test
```

- **Unit tests** (Mockito): Production suggestion algorithm — validates sorting, stock deduction, decimal handling, and edge cases (7 tests)
- **Integration tests** (REST Assured): Full CRUD lifecycle for Products and Raw Materials endpoints, including validation and error handling (12 tests)

### Frontend unit tests

```bash
cd frontend
npm test
```

### Cypress E2E tests

Cypress tests require both the backend (`http://localhost:8080`) and frontend (`http://localhost:3000`) to be running.

```bash
cd frontend

# Interactive mode (opens Cypress UI)
npm run cypress:open

# Headless mode (CI-friendly)
npm run cypress:run
```

**Test coverage:**
- `products.cy.ts` — Create, edit, delete products; manage raw material associations
- `rawMaterials.cy.ts` — Create, edit, delete raw materials
- `productionSuggestion.cy.ts` — Summary card rendering, production items, currency formatting, recalculation

## API Endpoints

### Products (`/api/products`)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/products` | List all products |
| GET | `/api/products/{id}` | Get product by ID |
| POST | `/api/products` | Create product |
| PUT | `/api/products/{id}` | Update product |
| DELETE | `/api/products/{id}` | Delete product |

### Raw Materials (`/api/raw-materials`)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/raw-materials` | List all raw materials |
| GET | `/api/raw-materials/{id}` | Get raw material by ID |
| POST | `/api/raw-materials` | Create raw material |
| PUT | `/api/raw-materials/{id}` | Update raw material |
| DELETE | `/api/raw-materials/{id}` | Delete raw material |

### Product-Raw Material Association
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/products/{id}/raw-materials` | List materials for a product |
| POST | `/api/products/{id}/raw-materials` | Associate material to product |
| PUT | `/api/products/{id}/raw-materials/{prmId}` | Update required quantity |
| DELETE | `/api/products/{id}/raw-materials/{prmId}` | Remove association |

### Production Suggestion
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/production/suggestion` | Calculate optimal production plan |

## Architecture

### Production Suggestion Algorithm

The core business logic is in `ProductionService.java`. It uses a **greedy algorithm** to determine which products should be produced with available raw materials:

1. **Sort** all products by unit value in descending order (highest value first)
2. **For each product**, calculate the maximum producible quantity by finding the bottleneck material: `min(available_stock / required_quantity)` across all required materials, using floor rounding
3. **Deduct** consumed materials from a working copy of the stock
4. **Move** to the next product and repeat with the remaining stock
5. **Return** the production plan with quantities, subtotals, material usage breakdown, and total estimated value

This greedy approach ensures that when raw materials are shared across multiple products, higher-value products are prioritized to maximize total production value.

### Backend Layers

The backend follows a standard layered architecture: **Resource** (REST endpoints) → **Service** (business logic) → **Repository** (data access via Panache) → **Entity** (JPA/Hibernate). DTOs are used for API input/output with bean validation. A global exception handler ensures consistent JSON error responses.

### Frontend State Management

The frontend uses Redux Toolkit with three slices (`products`, `rawMaterials`, `production`), each with async thunks for API calls and proper loading/error states. TypeScript strict mode is enabled.

## Project Structure

```
autoflex-inventory/
├── backend/
│   └── src/
│       ├── main/java/com/autoflex/inventory/
│       │   ├── entity/          # JPA entities (Product, RawMaterial, ProductRawMaterial)
│       │   ├── repository/      # Panache repositories (data access layer)
│       │   ├── dto/             # Data transfer objects with validation
│       │   ├── service/         # Business logic and production algorithm
│       │   ├── resource/        # REST endpoints with OpenAPI annotations
│       │   ├── mapper/          # Entity-DTO conversion
│       │   └── exception/       # Global exception handling
│       ├── main/resources/
│       │   ├── application.properties
│       │   └── db/migration/    # Flyway SQL scripts
│       └── test/                # Unit and integration tests
├── frontend/
│   ├── cypress/
│   │   ├── e2e/            # Cypress E2E test specs
│   │   └── support/        # Custom commands and setup
│   └── src/
│       ├── pages/          # Products, RawMaterials, ProductionSuggestion
│       ├── store/          # Redux Toolkit slices
│       ├── services/       # Axios API client
│       ├── components/     # Layout and shared components
│       ├── hooks/          # Typed Redux hooks
│       ├── types/          # TypeScript interfaces
│       └── styles/         # Responsive CSS (dark navy theme)
└── docker-compose.yml      # PostgreSQL development database
```
