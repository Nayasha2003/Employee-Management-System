# Employee Management System

A full-stack **Role-Based Employee Management Platform** built with **Java 17**, **Spring Boot 3.2**, and **MySQL**.

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Java 17 |
| Framework | Spring Boot 3.2 |
| Security | Spring Security + JWT |
| Database | MySQL 8.x |
| ORM | Spring Data JPA / Hibernate |
| Validation | Jakarta Bean Validation |
| API Docs | SpringDoc OpenAPI (Swagger UI) |
| Build Tool | Maven |

---

## Features

- **Role-based access control** — ADMIN, MANAGER, EMPLOYEE
- **JWT authentication** — stateless, token-based
- **CRUD operations** for Employees, Departments, and User Accounts
- **Pagination, sorting & filtering** on all list endpoints
- **Advanced search** with multi-field keyword matching
- **Validation & exception handling** with structured API responses
- **Optimized SQL queries** with custom JPQL and indexed columns
- **Swagger UI** for interactive API exploration

---

## Getting Started

### 1. Prerequisites
- Java 17+
- Maven 3.8+
- MySQL 8.x

### 2. Configure Database

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/ems_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD
```

### 3. Build & Run

```bash
cd employee-management-system
mvn clean install
mvn spring-boot:run
```

The app starts at: `http://localhost:8080`

---

## Default Credentials (Seeded on First Start)

| Role | Username | Password |
|------|----------|----------|
| Admin | `admin` | `Admin@1234` |
| Manager | `manager` | `Manager@1234` |
| Employee | `employee` | `Employee@1234` |

---

## API Documentation

Swagger UI: `http://localhost:8080/swagger-ui.html`

### Authentication Flow

```
POST /api/auth/login
Body: { "username": "admin", "password": "Admin@1234" }

→ Returns: { "token": "eyJ...", "role": "ROLE_ADMIN", ... }

Use in header: Authorization: Bearer <token>
```

---

## API Endpoints

### Auth
| Method | Endpoint | Access |
|--------|----------|--------|
| POST | `/api/auth/login` | Public |

### Departments
| Method | Endpoint | Roles |
|--------|----------|-------|
| POST | `/api/departments` | ADMIN, MANAGER |
| GET | `/api/departments` | ALL |
| GET | `/api/departments/{id}` | ALL |
| GET | `/api/departments/search?keyword=` | ALL |
| PUT | `/api/departments/{id}` | ADMIN, MANAGER |
| DELETE | `/api/departments/{id}` | ADMIN, MANAGER |

### Employees
| Method | Endpoint | Roles |
|--------|----------|-------|
| POST | `/api/employees` | ADMIN, MANAGER |
| GET | `/api/employees` | ALL |
| GET | `/api/employees/{id}` | ALL |
| GET | `/api/employees/email/{email}` | ALL |
| GET | `/api/employees/department/{id}` | ALL |
| GET | `/api/employees/search?keyword=&departmentId=&status=` | ALL |
| PUT | `/api/employees/{id}` | ADMIN, MANAGER |
| PATCH | `/api/employees/{id}/status?status=` | ADMIN, MANAGER |
| DELETE | `/api/employees/{id}` | ADMIN, MANAGER |

### User Accounts
| Method | Endpoint | Roles |
|--------|----------|-------|
| POST | `/api/users` | ADMIN |
| GET | `/api/users` | ADMIN |
| GET | `/api/users/{id}` | ADMIN |
| PUT | `/api/users/{id}` | ADMIN |
| PATCH | `/api/users/{id}/toggle-status` | ADMIN |
| DELETE | `/api/users/{id}` | ADMIN |

---

## Project Structure

```
src/main/java/com/ems/
├── config/              # Security, JWT, OpenAPI, DataSeeder
├── controller/          # REST controllers
├── dto/                 # Request/Response DTOs
├── entity/              # JPA entities
├── enums/               # Role, EmploymentStatus
├── exception/           # Custom exceptions & GlobalExceptionHandler
├── repository/          # Spring Data JPA repositories
├── service/             # Service interfaces
└── serviceImpl/         # Service implementations
```

---

## Database Schema

```
departments       → id, name, description, location, timestamps
employees         → id, first_name, last_name, email, phone, hire_date,
                    job_title, salary, status, department_id, timestamps
user_accounts     → id, username, password, role, is_active, employee_id, timestamps
```

---

## Running Tests

```bash
mvn test
```
