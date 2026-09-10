# Wedora - Wedding Planner

Wedora is a web-based wedding planning application designed to help couples manage their wedding in one place.

## Features

- JWT-based user registration and login
- User profile and avatar management
- Wedding creation and management
- Wedding members and role-based permissions
- Checklist and task assignment
- Budget management
- Guest list and guest groups
- Wedding table management
- Guest Excel import/export
- Online wedding invitations
- Invitation template and visual customization
- Public invitation links and QR-code sharing
- AI assistant and conversation history
- Admin dashboard and user/wedding management

## Technology Stack

| Layer | Technology |
|---|---|
| Frontend | Vue.js + Vite |
| Backend | Spring Boot + Java |
| Database | MySQL |
| Migration | Flyway |
| Authentication | JWT |
| Image Storage | Cloudinary |
| Testing | JUnit, Mockito, Postman |
| Architecture | Modular Monolith |

## Architecture

```text
Vue.js Frontend
      |
      | REST API
      v
Spring Boot Modular Monolith
      |
      +---- MySQL
      |
      +---- Cloudinary
      |
      +---- AI Service
```

Backend modules are organized by business responsibility, including `auth`, `user`, `wedding`, `checklist`, `budget`, `guest`, `invitation`, `assistant`, and `admin`.

## Repository Structure

```text
wedora/
├── backend/
├── frontend/
├── docs/
│   ├── database-design.md
│   └── api-docs.md
└── README.md
```

## Prerequisites

Install:

- Git
- Java JDK compatible with the backend project
- Maven
- Node.js and npm
- MySQL
- Postman (optional, for API testing)
- Cloudinary account (if image upload is enabled)
- AI API credentials (if the AI assistant is enabled)

## 1. Clone the Repository

```bash
git clone <repository-url>
cd <repository-folder>
```

## 2. Database Setup

Create the database:

```sql
CREATE DATABASE wedora_db
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;
```

Flyway manages the schema migrations. The current migrations are located at:

```text
backend/src/main/resources/db/migration/
```

Do not manually recreate the application tables when Flyway is enabled.

## 3. Backend Configuration

Go to the backend:

```bash
cd backend
```

Configure the required environment variables, including:

```text
DB_USERNAME=<mysql-username>
DB_PASSWORD=<mysql-password>
```

The local database connection uses:

```text
jdbc:mysql://localhost:3306/wedora_db
```

Configure additional secrets as required by the project, such as JWT, Cloudinary, and AI service credentials.

**Never commit passwords, API keys, JWT secrets, or other credentials to GitHub.**

## 4. Run the Backend

With Maven:

```bash
mvn spring-boot:run
```

Or, if Maven Wrapper is included:

### Windows

```powershell
.\mvnw.cmd spring-boot:run
```

### macOS / Linux

```bash
./mvnw spring-boot:run
```

Default backend:

```text
http://localhost:8080
```

API base URL:

```text
http://localhost:8080/api
```

## 5. Run the Frontend

Open another terminal:

```bash
cd frontend
npm install
npm run dev
```

Default frontend:

```text
http://localhost:5173
```

For local development, configure:

```text
VITE_API_BASE_URL=http://localhost:8080/api
```

Then open the frontend URL in a browser.


## 6. Unit Testing

Backend unit tests use JUnit and Mockito.

Run:

```bash
mvn test
```

or:

```powershell
.\mvnw.cmd test
```

Unit tests focus on individual business logic, such as checklist assignment and guest-group validation.

## 7. API Testing

Postman can be used for black-box API testing.

Recommended flow:

```text
Register
  ↓
Login
  ↓
Get current user
  ↓
Create wedding
  ↓
List members
  ↓
Create assigned task
  ↓
Create guest group
  ↓
Create guest
  ↓
Test unauthenticated request
```

Postman scripts can automatically verify HTTP status codes, JWT tokens, returned IDs, relationship fields, and authentication behavior.

See [API Documentation](docs/api-docs.md).

## 8. Documentation

| File | Purpose |
|---|---|
| `README.md` | Project overview, installation, running, and testing |
| `docs/database-design.md` | Database schema and relationships |
| `docs/api-docs.md` | REST API reference |

## Security Notes

Do not commit:

```text
.env
application-local.properties
database passwords
Cloudinary secrets
JWT secrets
AI API keys
access tokens
refresh tokens
```

Use environment variables or local configuration instead.

## License

This project is developed as an academic software engineering project.
