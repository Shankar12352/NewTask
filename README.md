# Employee Management System with JWT Authentication

[![Java Version](https://img.shields.io/badge/Java-17-orange.svg)](https://www.oracle.com/java/technologies/javase-downloads.html)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.1-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Security](https://img.shields.io/badge/Spring%20Security-6.x-blue.svg)](https://spring.io/projects/spring-security)
[![Database](https://img.shields.io/badge/MySQL-8.0-blue.svg)](https://www.mysql.com/)
[![License](https://img.shields.io/badge/License-MIT-green.svg)](https://opensource.org/licenses/MIT)

An Enterprise-level Spring Boot 3.x RESTful application implementing a robust **Employee Management System** secured using stateless **JSON Web Token (JWT) Authentication** and **Role-Based Access Control (RBAC)**.

---

## 🛠️ Tech Stack

- **Core Framework**: Java 17, Spring Boot 3.3.1, Spring Security 6.x
- **Data Layer**: Spring Data JPA, Hibernate ORM, MySQL Database
- **JSON Security**: Java JWT (JJWT 0.11.5)
- **Documentation**: SpringDoc OpenAPI (Swagger 3)
- **Quality & Utility**: Lombok, Jakarta Bean Validation
- **Testing**: JUnit 5, Mockito, H2 Database (for in-memory integration testing)
- **Build Tool**: Maven

---

## 📐 Project Architecture

The application adheres to the industry-standard **Layered (N-Tier) Architecture** to maximize separation of concerns, testability, and SOLID design principles:

```
    Client (Postman / Browser / Swagger)
                    │  ▲
                    ▼  │ (JSON Payload / JWT Bearer)
             [Controller Layer]
                    │  ▲ (DTOs)
                    ▼  │
              [Service Layer] (Interfaces & Implementations)
                    │  ▲ (Entities / Mappers)
                    ▼  │
             [Repository Layer] (Spring Data JPA)
                    │  ▲
                    ▼  │ (SQL Queries)
              [Database Layer] (MySQL)
```

### Key Structural Packages:
- `config`: Custom configuration beans (CORS, Security Filter Chain, Swagger OpenApi specs).
- `controller`: Exposes REST endpoints to parse and map requests.
- `dto`: Request and Response data transfer object schemas.
- `entity`: JPA persistent relational models.
- `exception`: Global Rest controller advice and custom status exceptions.
- `repository`: Data Access Object interfaces executing JPA queries.
- `security`: JWT filter interceptors, token utilities, and UserDetails service mapping.
- `service` & `serviceImpl`: Interfaces and classes wrapping business rules.
- `mapper`: Encapsulates manual builder classes translating entities <-> DTOs.

---

## 🚀 Getting Started

### Prerequisites
- **Java JDK 17** installed and added to your system environment variables.
- **Maven** (build automation).
- **MySQL Server** installed and running on port `3306`.

### 1. Database Configuration
1. Open your MySQL client and execute the [schema.sql](file:///d:/AI%20Projects/Taks1/schema.sql) file to create the database schema and populate security roles:
   ```sql
   SOURCE d:/AI Projects/Taks1/schema.sql;
   ```
2. Open [application.properties](file:///d:/AI%20Projects/Taks1/src/main/resources/application.properties) and update the datasource username and password if different:
   ```properties
   spring.datasource.username=root
   spring.datasource.password=admin
   ```

### 2. Building the Project
Navigate to the project root directory and build the executable jar file:
```bash
mvn clean install
```

### 3. Running the Application
Run the Spring Boot application using Maven:
```bash
mvn spring-boot:run
```
The server will initialize on port **8080** and output the startup console logs. On start, the application seeds `ROLE_USER` and `ROLE_ADMIN` records into the database automatically.

---

## 🔍 API Endpoints

### 🔐 Authentication Module (`/api/auth`)
| HTTP Method | Endpoint | Description | Access | Payload |
|:---|:---|:---|:---|:---|
| **POST** | `/api/auth/register` | Registers a new user account | Public | `RegisterRequest` |
| **POST** | `/api/auth/login` | Validates credentials, returns JWT & Refresh tokens | Public | `LoginRequest` |
| **POST** | `/api/auth/refreshtoken` | Generates a new active JWT using a Refresh token | Public | `TokenRefreshRequest` |
| **POST** | `/api/auth/logout/{id}` | Terminates active refresh session in the database | Protected | URL Path Variable |

### 👥 Employee Module (`/api/employees`)
*Note: All Employee endpoints require passing the Bearer JWT token in the `Authorization` request header.*

| HTTP Method | Endpoint | Description | Required Role | Payload |
|:---|:---|:---|:---|:---|
| **POST** | `/api/employees` | Creates a new employee record | **ADMIN** | `EmployeeRequestDTO` |
| **PUT** | `/api/employees/{id}` | Updates details of an existing employee | **ADMIN** | `EmployeeRequestDTO` |
| **DELETE** | `/api/employees/{id}` | Deletes employee record from the database | **ADMIN** | None |
| **GET** | `/api/employees/{id}` | Retrieves details of a single employee | **USER** or **ADMIN** | None |
| **GET** | `/api/employees` | Returns paginated list. Supports sorting/filtering/search | **USER** or **ADMIN** | Query Params |

#### Filtering, Sorting, and Search Parameters:
- `page`: Page index (default: `0`).
- `size`: Items per page (default: `10`).
- `sortBy`: Field name to sort by (default: `name`).
- `direction`: Sort order (default: `asc` / `desc`).
- `department`: Filter by department name (optional).
- `position`: Filter by position name (optional).
- `search`: Perform case-insensitive wildcard text search across Name, Email, Department, and Position (optional).

---

## 📄 API Documentation (Swagger)

Once the application is running, you can access the interactive Swagger 3.0 API documentation at:
👉 **[http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)**

### To Execute Authorized Requests:
1. Call `/api/auth/login` with your credentials and copy the `token` string from the response.
2. Click the **Authorize** lock button at the top right of the Swagger UI page.
3. Enter your token in the text box (format: Bearer token is automatically handled, so you can just paste the token string directly) and click **Authorize**.

---

## 🧪 Running Automated Tests

Run the test suite including Repository integration tests (using in-memory H2 DB), Service unit tests, and MockMVC Web layer controller tests:
```bash
mvn clean test
```

---

## 📮 Postman Collection Integration

A pre-packaged Postman Collection [Employee_Management_System_JWT.postman_collection.json](file:///d:/AI%20Projects/Taks1/Employee_Management_System_JWT.postman_collection.json) is included.

### How to use:
1. Open Postman and click **Import**. Select the JSON collection file.
2. Register an Admin account via the `/register` request.
3. Execute the `/login` request. The pre-configured **Test Script** will automatically intercept the response and cache the `jwt_token`, `refresh_token`, and `user_id` inside your environment variables.
4. Run any of the employee CRUD operations; they will automatically reference `{{jwt_token}}` to execute successfully.

---

## 📂 Repository File Structure

```
Taks1/
├── src/
│   ├── main/
│   │   ├── java/com/enterprise/ems/
│   │   │   ├── config/             # Security & Swagger configurations
│   │   │   ├── controller/         # REST APIs Controllers
│   │   │   ├── dto/                # Validation DTO requests/responses
│   │   │   ├── entity/             # JPA Relational Entities
│   │   │   ├── exception/          # Global Exception Advising
│   │   │   ├── mapper/             # Entity/DTO custom converters
│   │   │   ├── repository/         # Database access interfaces
│   │   │   ├── security/           # JWT filters & UserDetails service implementations
│   │   │   │   ├── jwt/
│   │   │   │   └── services/
│   │   │   ├── service/            # Core business service contracts
│   │   │   ├── serviceImpl/        # Business logic service implementations
│   │   │   └── EmployeeManagementApplication.java  # Main executable
│   │   └── resources/
│   │       └── application.properties  # Configurations & credentials
│   └── test/
│       └── java/com/enterprise/ems/
│           ├── controller/         # MockMvc Controller tests
│           ├── repository/         # H2 Data JPA tests
│           └── service/            # Mockito Service unit tests
├── schema.sql                      # SQL DDL Database script
├── pom.xml                         # Maven dependencies & build properties
├── Employee_Management_System_JWT.postman_collection.json # Postman collection
└── README.md                       # Documentation
```
