# EmployeeHub

EmployeeHub is a production-quality, enterprise-grade Employee Management System REST API built using **Spring Boot 3.x**, **Java 21**, **Spring Data JPA**, and **MySQL**.

This application is designed following industry-standard clean layered architecture, SOLID design principles, constructor injection, and robust exception handling. It is fully resume-worthy and mimics real-world backend services.

---

## Features

- **Full RESTful CRUD Operations**: Create, read, update, and delete employee records with proper status codes.
- **Dynamic Search Endpoint**: Perform partial, case-insensitive searches on employee names, emails, and departments.
- **Pagination & Sorting**: Support page-by-page fetching with adjustable size, sorting column, and direction.
- **Advanced Filtering**: Filter employees dynamically by department, salary range, and date-of-joining ranges.
- **Aggregated Statistics API**: Fetch analytics such as headcount, average salary, highest/lowest salary, and employee count per department in a single aggregation request.
- **Common Response Wrapper**: All APIs return a consistent JSON response layout containing standard status indicators and request timestamps.
- **Global Exception Handling**: Returns structured, client-friendly error payloads for validation errors (400), not found records (404), and unexpected failures (500).
- **CORS Configured**: Pre-configured Cross-Origin Resource Sharing settings for seamless frontend connectivity.
- **Self-Contained Automated Testing**: Test suite configured to run independently using an in-memory H2 database.

---

## Tech Stack

- **Core**: Java 21, Spring Boot 3.3.0
- **Data Access**: Spring Data JPA, Hibernate ORM
- **Database**: MySQL (for production/development), H2 (for unit and integration tests)
- **Validation**: Jakarta Bean Validation (Hibernate Validator)
- **Utilities**: Lombok, SLF4J Logger
- **Build Tool**: Maven

---

## Architecture & Design Patterns

The project follows a **layered clean architecture** to achieve high modularity and separation of concerns:

```
[Client] ──> [Controller Layer] ──> [Service Layer] ──> [Data Access Layer] ──> [MySQL DB]
                  │                      │                     │
             (Validates DTO)        (Business Logic)       (JPA Repository)
```

1. **Presentation (Controller) Layer**: Exposes REST resources. Does not contain business rules. Uses `ApiResponse` wrapper.
2. **Business (Service) Layer**: Encapsulates transactional methods, logging, specifications execution, and stats computations.
3. **Data Access (Repository) Layer**: Interfaces with the database. Employs JPA Specifications for dynamic filtering.
4. **Data Transfer Objects (DTOs)**: Decouple the client representation from the database entity schema, preventing exposure of internal fields.

---

## Folder Structure

```
EmployeeHub/
├── .gitignore
├── pom.xml
├── README.md
├── EmployeeHub.postman_collection.json
└── src/
    ├── main/
    │   ├── java/
    │   │   └── com/
    │   │       └── employeehub/
    │   │           ├── EmployeeHubApplication.java
    │   │           ├── config/
    │   │           │   └── WebConfig.java
    │   │           ├── controller/
    │   │           │   ├── EmployeeController.java
    │   │           │   └── HealthController.java
    │   │           ├── dto/
    │   │           │   ├── ApiResponse.java
    │   │           │   ├── EmployeeRequestDTO.java
    │   │           │   ├── EmployeeResponseDTO.java
    │   │           │   └── EmployeeStatsDTO.java
    │   │           ├── entity/
    │   │           │   └── Employee.java
    │   │           ├── exception/
    │   │           │   ├── EmployeeNotFoundException.java
    │   │           │   ├── ErrorResponse.java
    │   │           │   └── GlobalExceptionHandler.java
    │   │           ├── mapper/
    │   │           │   └── EmployeeMapper.java
    │   │           ├── repository/
    │   │           │   └── EmployeeRepository.java
    │   │           └── specification/
    │   │               └── EmployeeSpecification.java
    │   └── resources/
    │       ├── application.properties
    │       ├── static/
    │       └── templates/
    └── test/
        ├── java/
        │   └── com/
        │       └── employeehub/
        │           ├── EmployeeControllerTest.java
        │           ├── EmployeeHubApplicationTests.java
        │           └── EmployeeServiceTest.java
        └── resources/
            └── application-test.properties
```

---

## MySQL Configuration

The application is set to automatically connect to a local MySQL instance and create/update the database table structure automatically. 

### Database Schema DDL

If you want to manually initialize the database schema in MySQL, run the following SQL script:

```sql
CREATE DATABASE IF NOT EXISTS employeehub_db;
USE employeehub_db;

CREATE TABLE IF NOT EXISTS employees (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    department VARCHAR(255) NOT NULL,
    salary DOUBLE NOT NULL,
    date_of_joining DATE NOT NULL
) ENGINE=InnoDB;
```

---

## Installation & How to Run

### Prerequisites
- **Java Development Kit (JDK)**: version 21
- **Apache Maven**: version 3.9+
- **MySQL Server**: running on port 3306

### Step 1: Clone and Configure
1. Navigate to the project directory:
   ```bash
   cd EmployeeHub
   ```
2. Open `src/main/resources/application.properties` and verify your MySQL database credentials:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/employeehub_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
   spring.datasource.username=root
   spring.datasource.password=root
   ```

### Step 2: Build the Application
Run a clean compile and verify all tests pass:
```bash
mvn clean package
```

### Step 3: Run the Server
Launch the Spring Boot embedded Tomcat container:
```bash
mvn spring-boot:run
```
The server will boot up on port `8080` (accessible at `http://localhost:8080`).

---

## Postman Collection

The file `EmployeeHub.postman_collection.json` is located in the root workspace folder of this repository. You can import this directly into Postman to test all endpoints instantly.

---

## Future Enhancements

1. **Authentication & Authorization**: Integrate Spring Security and JWT token authentication.
2. **Audit Logging**: Add `@CreatedBy`, `@CreatedDate`, `@LastModifiedBy`, and `@LastModifiedDate` JPA auditing.
3. **Caching**: Integrate Redis cache to store analytics stats and employee profiles.
4. **Soft Delete**: Support archiving records via `@SQLDelete` and `@Where` annotations.
