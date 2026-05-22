# IT Department System

A production-ready REST API for managing IT departments and employee statistics.
Built with **Spring Boot 3 + Spring Security + JWT + PostgreSQL + Swagger**.

---

## Tech Stack

| Layer         | Technology                          |
|---------------|-------------------------------------|
| Language      | Java 17                             |
| Framework     | Spring Boot 3.2.1                   |
| Security      | Spring Security + JWT (JJWT 0.11.5) |
| Persistence   | Spring Data JPA / Hibernate         |
| Database      | PostgreSQL                          |
| API Docs      | SpringDoc OpenAPI 3 (Swagger UI)    |
| Build         | Maven                               |
| Utilities     | Lombok                              |

---

## Project Structure

```
it-department-system/
├── src/main/java/com/example/itdept/
│   ├── ItDepartmentSystemApplication.java   ← entry point
│   ├── config/
│   │   ├── DataInitializer.java             ← seeds DB on startup
│   │   ├── JwtFilter.java
│   │   ├── JwtAuthEntryPoint.java
│   │   ├── SecurityConfig.java
│   │   ├── SwaggerConfig.java
│   │   └── WebConfig.java                  ← CORS
│   ├── controller/
│   │   ├── AuthController.java
│   │   ├── DepartmentController.java
│   │   └── StatsController.java
│   ├── dto/
│   │   ├── AuthRequest.java
│   │   ├── AuthResponse.java
│   │   ├── DepartmentRequest.java
│   │   ├── DepartmentResponse.java
│   │   ├── DepartmentStatsDTO.java
│   │   └── StatsOverviewResponse.java
│   ├── enums/
│   │   └── DepartmentStatus.java           ← ACTIVE | OVERLOADED | UNDERSTAFFED
│   ├── exception/
│   │   ├── BadRequestException.java
│   │   ├── GlobalExceptionHandler.java
│   │   └── NotFoundException.java
│   ├── model/
│   │   ├── ITDepartment.java
│   │   ├── Permission.java
│   │   ├── Role.java
│   │   └── User.java
│   ├── repository/
│   │   ├── ITDepartmentRepository.java
│   │   ├── PermissionRepository.java
│   │   ├── RoleRepository.java
│   │   └── UserRepository.java
│   ├── service/
│   │   ├── DepartmentService.java
│   │   └── StatsService.java
│   └── util/
│       └── JwtUtil.java
├── src/main/resources/
│   ├── application.properties
│   └── schema.sql
└── pom.xml
```

---

## Prerequisites — What to Install

### 1. Java 17+
Download from https://adoptium.net/ (Temurin JDK 17 recommended).

Verify:
```bash
java -version
# java version "17.x.x" ...
```

### 2. Maven 3.8+
Download from https://maven.apache.org/download.cgi or install via package manager.

Verify:
```bash
mvn -version
```

### 3. PostgreSQL 13+
- **Windows**: https://www.postgresql.org/download/windows/
- **macOS**: `brew install postgresql@15`
- **Linux (Ubuntu/Debian)**: `sudo apt install postgresql`

### 4. VS Code (recommended)
Install from https://code.visualstudio.com/ plus:
- **Extension Pack for Java** (Microsoft) — installs JDT, Maven, Debugger
- **Spring Boot Dashboard** (optional but convenient)

---

## PostgreSQL Setup

Open **psql** or **pgAdmin** and run:

```sql
-- 1. Create the database
CREATE DATABASE it_department_system;

-- 2. (Optional) create a dedicated user
CREATE USER itdept_user WITH PASSWORD 'itdept_pass';
GRANT ALL PRIVILEGES ON DATABASE it_department_system TO itdept_user;
```

The schema and seed data are applied **automatically on startup** via
`schema.sql` (tables) and `DataInitializer.java` (roles, users, departments).

---

## Configure application.properties

Open `src/main/resources/application.properties` and adjust the credentials:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/it_department_system
spring.datasource.username=postgres
spring.datasource.password=postgres
```

If you created a dedicated user replace accordingly:

```properties
spring.datasource.username=itdept_user
spring.datasource.password=itdept_pass
```

---

## Running the Project

### Option A — VS Code

1. `File → Open Folder` → select the `it-department-system` folder
2. Wait for Maven to resolve dependencies (bottom status bar)
3. Open `ItDepartmentSystemApplication.java`
4. Click the **▶ Run** button above `main()`  
   **OR** open the **Spring Boot Dashboard** panel → click ▶ next to the app

### Option B — Terminal

```bash
cd it-department-system
mvn spring-boot:run
```

### Option C — Build JAR and run

```bash
mvn clean package -DskipTests
java -jar target/it-department-system-0.0.1-SNAPSHOT.jar
```

Successful startup output ends with something like:
```
INFO  ... Started ItDepartmentSystemApplication in 3.2 seconds
INFO  ... === Seed data initialization complete ===
```

---

## Default Seed Data

On first startup the application creates:

**Users**

| Username | Password | Role  |
|----------|----------|-------|
| admin    | 12345678 | ADMIN |
| user     | 12345678 | USER  |

**IT Departments**

| Department  | Employees | Manager        | Status       |
|-------------|-----------|----------------|--------------|
| Service Desk| 15        | Alice Johnson  | ACTIVE       |
| Onsite      | 8         | Bob Smith      | UNDERSTAFFED |
| Network     | 12        | Carol White    | ACTIVE       |
| Wintel      | 10        | David Brown    | OVERLOADED   |

---

## API Documentation (Swagger)

After startup open:

- **Swagger UI**: http://localhost:8080/swagger-ui/index.html
- **OpenAPI JSON**: http://localhost:8080/v3/api-docs

---

## API Endpoints

### Authentication — `/api/auth`

| Method | Path              | Auth | Description              |
|--------|-------------------|------|--------------------------|
| POST   | `/register`       | No   | Register a new user      |
| POST   | `/login`          | No   | Login, receive JWT token |
| POST   | `/refresh`        | No   | Refresh access token     |
| POST   | `/logout`         | No   | Clear auth cookies       |

### Departments — `/api/departments`

| Method | Path         | Auth      | Description           |
|--------|--------------|-----------|-----------------------|
| GET    | `/`          | Any user  | List all departments  |
| GET    | `/{id}`      | Any user  | Get department by ID  |
| POST   | `/`          | ADMIN     | Create department     |
| PUT    | `/{id}`      | ADMIN     | Update department     |
| DELETE | `/{id}`      | ADMIN     | Delete department     |

### Statistics — `/api/stats`

| Method | Path           | Auth     | Description                  |
|--------|----------------|----------|------------------------------|
| GET    | `/overview`    | Any user | Global employee/dept summary |
| GET    | `/departments` | ADMIN    | Per-dept stats ranked by #   |

---

## How to Test the API

### Step 1 — Register (optional, seed users exist)

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"myuser","password":"password123"}'
```

### Step 2 — Login and get JWT token

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"12345678"}'
```

Response:
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "username": "admin",
  "message": "Login successful"
}
```

Copy the `token` value.

### Step 3 — Use the token

```bash
export TOKEN="eyJhbGciOiJIUzI1NiJ9..."

# List departments
curl -H "Authorization: Bearer $TOKEN" \
     http://localhost:8080/api/departments

# Get stats overview
curl -H "Authorization: Bearer $TOKEN" \
     http://localhost:8080/api/stats/overview

# Create a department (ADMIN required)
curl -X POST http://localhost:8080/api/departments \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Security",
    "employeeCount": 5,
    "managerName": "Eve Adams",
    "status": "ACTIVE"
  }'

# Update a department
curl -X PUT http://localhost:8080/api/departments/1 \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Service Desk",
    "employeeCount": 18,
    "managerName": "Alice Johnson",
    "status": "OVERLOADED"
  }'

# Delete a department
curl -X DELETE http://localhost:8080/api/departments/5 \
  -H "Authorization: Bearer $TOKEN"
```

### Step 4 — Authorize in Swagger UI

1. Open http://localhost:8080/swagger-ui/index.html
2. Click the **Authorize 🔒** button (top right)
3. In the `bearerAuth` field enter: `Bearer eyJhbGciOiJ...` (your token)
4. Click **Authorize → Close**
5. All endpoints are now accessible — click **Try it out** on any endpoint

---

## DepartmentStatus Values

| Value        | Meaning                                      |
|--------------|----------------------------------------------|
| ACTIVE       | Normal staffing level                        |
| OVERLOADED   | Too many tickets/tasks relative to headcount |
| UNDERSTAFFED | Not enough employees to handle workload      |

---

## Security Notes

- JWT tokens are valid for **24 hours**; refresh tokens for **7 days**
- The JWT secret is hardcoded in `JwtUtil.java` — move it to `application.properties` for production
- CORS is currently open to `localhost:3000` and `localhost:4200`; adjust for production

---

## Troubleshooting

| Problem | Solution |
|---------|----------|
| `Connection refused` on port 5432 | Start PostgreSQL service |
| `database "it_department_system" does not exist` | Run `CREATE DATABASE it_department_system;` in psql |
| `401 Unauthorized` on all endpoints | Include `Authorization: Bearer <token>` header |
| `403 Forbidden` on POST/PUT/DELETE | Log in as `admin` not `user` |
| Port 8080 already in use | Change `server.port=8081` in `application.properties` |
| Maven build fails | Run `mvn dependency:resolve` to re-download dependencies |
