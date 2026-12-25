# Student Management System (Spring Boot REST API)

A RESTful backend for managing students and courses, built with **Spring Boot 4.2**, **Java 17**, **Spring Data JPA (Hibernate)**, **MySQL 8.0**, and **Maven**.

This project is an upgrade of my earlier desktop version ([student-management-system](https://github.com/prabhSinghhere/student-management-system)) built with Core Java, Swing, JDBC, and MySQL — moving from manual SQL and console/desktop flows to a layered REST API with validation, centralized error handling, pagination, and automated tests.

---

## Tech Stack

- **Java 17** (records, streams, text blocks)
- **Spring Boot 4.2.1** (Web MVC, Data JPA, Validation)
- **MySQL 8.0** (default database) / **H2** (in-memory profile for quick testing)
- **Maven Wrapper** (`mvnw` / `mvnw.cmd`)
- **JUnit 5**, **Mockito**, and **MockMvc**

---

## What Changed from JDBC to Spring Boot

| Core Java + JDBC | Spring Boot + Spring Data JPA |
|---|---|
| `DriverManager.getConnection(...)` per call | Auto-configured `DataSource` with HikariCP connection pool |
| Manual `PreparedStatement` & `ResultSet` loops | `JpaRepository` derived queries + custom JPQL |
| Desktop UI / direct method calls | REST endpoints (`GET`, `POST`, `PUT`, `PATCH`, `DELETE`) returning JSON |
| Manual `if/else` input checks | Jakarta Bean Validation (`@Valid`, `@NotBlank`, `@Email`, `@Min`, `@Max`) |
| Console error prints | `@RestControllerAdvice` returning consistent HTTP codes (`201`, `204`, `400`, `404`, `409`) |
| Manual row-to-object mapping | Java `record` DTOs (`StudentRequestDto`, `StudentResponseDto`) |
| Manual SQL joins | `@ManyToOne` + `@EntityGraph` to avoid N+1 queries |

---

## Project Structure

```text
student-management-springboot/
├── pom.xml
├── mvnw.cmd
├── database/schema.sql
├── postman/Student_Management_API.postman_collection.json
└── src/
    ├── main/
    │   ├── java/com/student/management/
    │   │   ├── StudentManagementApplication.java
    │   │   ├── controller/     # CourseController, StudentController
    │   │   ├── service/        # Business logic & transactions
    │   │   ├── repository/     # Spring Data JPA repositories
    │   │   ├── entity/         # Course, Student entities
    │   │   ├── dto/            # Request/response Java records
    │   │   └── exception/      # Custom exceptions & GlobalExceptionHandler
    │   └── resources/
    │       ├── application.properties       # MySQL 8.0 (default)
    │       └── application-h2.properties    # H2 in-memory profile
    └── test/                   # Unit & integration tests
```

---

## Running Locally

### Prerequisites
- **JDK 17** (`JAVA_HOME` configured)
- **MySQL 8.0** (optional — the `h2` profile works without MySQL)

### Option 1: Run with MySQL 8.0 (Default)
1. Optionally run `database/schema.sql` in MySQL Workbench to pre-load sample courses and students.
2. Start the server with your MySQL credentials:
```powershell
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "YOUR_MYSQL_PASSWORD"
.\mvnw.cmd spring-boot:run
```

### Option 2: Run with H2 In-Memory Database
```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=h2"
```
H2 Console: `http://localhost:8080/h2-console`  
JDBC URL: `jdbc:h2:mem:student_management_db` | User: `sa` | Password: *(empty)*

### Run Tests
```powershell
.\mvnw.cmd test
```

---

## API Endpoints

### Courses (`/api/courses`)
| Method | Endpoint | Description | Status |
|---|---|---|---|
| `POST` | `/api/courses` | Create a new course | `201`, `400`, `409` |
| `GET` | `/api/courses` | List all courses | `200` |
| `GET` | `/api/courses/{id}` | Get course by ID | `200`, `404` |
| `DELETE` | `/api/courses/{id}` | Delete course (if no students enrolled) | `204`, `404`, `409` |

### Students (`/api/students`)
| Method | Endpoint | Description | Status |
|---|---|---|---|
| `POST` | `/api/students` | Create a new student | `201`, `400`, `404`, `409` |
| `GET` | `/api/students` | List all students (`?course=BCA` or `?search=rahul`) | `200` |
| `GET` | `/api/students/page` | Paginate and sort (`?page=0&size=5&sortBy=marks&dir=desc`) | `200`, `400` |
| `GET` | `/api/students/{id}` | Get student by ID | `200`, `404` |
| `GET` | `/api/students/roll/{rollNumber}` | Get student by roll number | `200`, `404` |
| `PUT` | `/api/students/{id}` | Full update student | `200`, `400`, `404`, `409` |
| `PATCH` | `/api/students/{id}/marks` | Update only marks (`{"marks": 94}`) | `200`, `400`, `404` |
| `GET` | `/api/students/top?minMarks=75` | Get top scorers (custom JPQL) | `200`, `400` |
| `GET` | `/api/students/stats` | Total, average, min/max marks & count per course | `200` |
| `DELETE` | `/api/students/{id}` | Delete student | `204`, `404` |

---

## Testing with Postman / Thunder Client

Import `postman/Student_Management_API.postman_collection.json` into Postman or Thunder Client. Create a course first (`POST /api/courses`), then test the student endpoints.
