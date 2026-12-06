# Note Manager

A REST API built with Spring Boot and Java 21 for managing
and categorizing notes, backed by PostgreSQL.

## Features

- CRUD operations for categories and notes
- One-to-many relationship between categories and notes
- Filtering notes by category
- Moving notes between categories
- Request validation and standardized error responses
- Unique category names
- Protection against deleting categories containing notes
- OpenAPI and Swagger UI
- Docker Compose setup
- Automated testing and code quality checks
- Automated Maven artifact publishing to GitHub Packages

## Technologies

- Java 21
- Spring Boot
- Spring Data JPA
- Hibernate
- PostgreSQL
- Maven
- Lombok
- Bean Validation
- OpenAPI / Swagger UI
- JUnit 5
- Mockito
- MockMvc
- H2 Database
- JaCoCo
- Checkstyle
- Docker and Docker Compose
- GitHub Actions
- GitHub Packages

## Getting started

### Prerequisites

- Git
- Docker with Docker Compose

### Clone the repository

```bash
git clone https://github.com/TakacsSandor/note-manager.git
cd note-manager
```

### Environment configuration

Create a `.env` file by copying `.env.example` and configure
the database credentials.

### Start the application

```bash
docker compose up -d --build
```

Both the Spring Boot application and the PostgreSQL
database run in Docker containers.

### Application URLs

- API: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs

### Stop the application

```bash
docker compose down
```

## API endpoints

### Categories

| Method | Endpoint               | Description          |
|--------|------------------------|----------------------|
| GET    | `/api/categories`      | Get all categories   |
| GET    | `/api/categories/{id}` | Get a category by ID |
| POST   | `/api/categories`      | Create a category    |
| PUT    | `/api/categories/{id}` | Update a category    |
| DELETE | `/api/categories/{id}` | Delete a category    |

### Notes

| Method | Endpoint                  | Description              |
|--------|---------------------------|--------------------------|
| GET    | `/api/notes`              | Get all notes            |
| GET    | `/api/notes?categoryId=1` | Filter notes by category |
| GET    | `/api/notes/{id}`         | Get a note by ID         |
| POST   | `/api/notes`              | Create a note            |
| PUT    | `/api/notes/{id}`         | Update a note            |
| DELETE | `/api/notes/{id}`         | Delete a note            |

## Testing and code quality

Java 21 is required to run the Maven build locally.

Run tests and code quality checks on Windows:

```cmd
mvnw.cmd clean verify
```

On Linux or macOS:

```bash
./mvnw clean verify
```

The project includes:

- 56 automated tests
- Isolated H2 test database
- JaCoCo code coverage analysis
- Minimum 80% line and branch coverage
- Checkstyle with Google Java Style

Reports:

- JaCoCo: `target/site/jacoco/index.html`
- Checkstyle: `target/checkstyle-result.xml`

## Continuous integration

GitHub Actions automatically performs:

1. Maven build and automated tests
2. JaCoCo coverage verification
3. Checkstyle verification
4. Docker image build
5. Maven artifact publishing on pushes to the main branch
6. Code quality report upload

Published Maven artifacts are available in GitHub Packages.