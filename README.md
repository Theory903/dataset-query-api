# JSON Dataset Group-By and Sort-By API

This is a Spring Boot application designed to process, store, and query semi-structured JSON dataset records. It uses a relational database (PostgreSQL) and exposes robust REST APIs for dynamic group-by and sort-by operations.

## Features
- **Insert Record API**: Dynamically accept free-form JSON data and store it under a specific dataset name.
- **Dynamic Query API**: Retrieve datasets with powerful Group-By and Sort-By (asc/desc) capabilities done entirely in memory for absolute schema flexibility.
- **Testcontainers & Docker support**: Uses modern test-containers for testing.
- **OpenAPI Integration**: Live Swagger UI for interactive testing.

## Prerequisites
- Java 25 or higher
- Gradle
- Docker & Docker Compose (for PostgreSQL)

---

## 🚀 How to Run the Application

### 1. Start the Database
From the root directory of the project, start the companion PostgreSQL instance:
```bash
docker-compose up -d
```

### 2. Run the Spring Boot Application
Use the Gradle wrapper to start the server:
```bash
./gradlew bootRun
```
The application will be running on **http://localhost:8080**

---

## 🧪 How to run tests

You can run the full test suite using Gradle. The integration tests using Testcontainers require Docker to be executing.
We have an explicit system property toggle to enable Database dependent tests (like Integration ones) so they don't break simple CI/CD environments.

```bash
# Run unit tests only:
./gradlew test

# Run all tests including DB-dependent Integration Tests:
./gradlew test -Ddb.available=true
```

---

## 📖 API Documentation (Swagger)
You can visually explore and test the APIs via the automatically generated Swagger-UI:

**URL:** http://localhost:8080/swagger-ui.html

---

## 🛠 Testing with Postman (cURL Examples)

Alternatively, use Postman by importing these cURL commands:

### 1. Insert a Record (Create)
```bash
curl --location 'http://localhost:8080/api/dataset/employee_dataset/record' \
--header 'Content-Type: application/json' \
--data '{
    "id": 1,
    "name": "John Doe",
    "age": 30,
    "department": "Engineering"
}'
```

```bash
curl --location 'http://localhost:8080/api/dataset/employee_dataset/record' \
--header 'Content-Type: application/json' \
--data '{
    "id": 2,
    "name": "Jane Smith",
    "age": 25,
    "department": "Engineering"
}'
```

```bash
curl --location 'http://localhost:8080/api/dataset/employee_dataset/record' \
--header 'Content-Type: application/json' \
--data '{
    "id": 3,
    "name": "Alice Brown",
    "age": 28,
    "department": "Marketing"
}'
```

### 2. Query Dataset (Group-By)
```bash
curl --location 'http://localhost:8080/api/dataset/employee_dataset/query?groupBy=department'
```

### 3. Query Dataset (Sort-By)
```bash
# Sort by Age (ascending)
curl --location 'http://localhost:8080/api/dataset/employee_dataset/query?sortBy=age&order=asc'

# Sort by Name (descending)
curl --location 'http://localhost:8080/api/dataset/employee_dataset/query?sortBy=name&order=desc'
```

## Approach Documentation
- **Architecture**: Separated into Controller, Service, and Repository layers.
- **Relational Strategy**: Used a simple relational mapping (`DatasetRecord`) featuring an `id`, `datasetName`, and a text column (`json_data`).
- **Dynamic Queries**: The dynamic queries have been accomplished by fetching mapped rows based on `dataset_Name` and mapping strings back into memory `Map<String, Object>` using `ObjectMapper` allowing complex stream manipulations regardless of nesting deepness. This guarantees schema agnosticism across variable datasets.
