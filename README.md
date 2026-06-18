# 🚀 CV Filter: AI-Powered Applicant Tracking System

> **AI-powered Applicant Tracking System (ATS) featuring intelligent CV parsing, hybrid semantic/structured candidate search, recruitment analytics, and enterprise-grade identity/document management integration.**

CV Filter is a modern, flagship end-of-study internship project (Projet de Fin d'Études) designed to streamline recruitment pipelines. It utilizes local Artificial Intelligence (Ollama) to extract CV information and calculate vector embeddings for semantic search, integrates Keycloak for role-based authentication, and secures original CV documents inside Alfresco Content Services—all wrapped in a premium, glassmorphic dark-themed SaaS interface.

---

## 🏁 Fresh Machine Setup (Zero to Running)
If you are setting this project up on a completely empty computer with no software installed, please refer to the step-by-step [Fresh Machine Setup Guide](file:///c:/dev/pfe-cv-management/FRESH_MACHINE_SETUP.md). It covers installation of prerequisites (Node, Java, Docker, Ollama) and complete environment configuration.

---

## 📋 Table of Contents
1. [Project Overview](#1-project-overview)
2. [Prerequisites](#2-prerequisites)
3. [Repository Setup](#3-repository-setup)
4. [Environment Configuration](#4-environment-configuration)
5. [Dependency Installation](#5-dependency-installation)
6. [Database Setup](#6-database-setup)
7. [Running the Project](#7-running-the-project)
8. [Project Structure](#8-project-structure)
9. [Testing](#9-testing)
10. [Troubleshooting](#10-troubleshooting)
11. [Deployment](#11-deployment)
12. [Verification](#12-verification)

---

## 1. Project Overview

CV Filter is designed with a decoupled architecture divided into three key layers:
- **Frontend (Angular)**: Rich, interactive, glassmorphic SPA built on Angular 20, served via Nginx.
- **Backend (Spring Boot)**: Java 21 REST API managing candidate data, analytics, audit logs, and external services orchestration.
- **Databases & Infrastructure**: MongoDB for core profiles, PostgreSQL for Keycloak and Alfresco metadata, Keycloak for SSO, Alfresco for file storage, and Ollama for vector embeddings.

### Core Tech Stack
- **Frontend**: Angular 20, TypeScript, RxJS, SCSS / Tailwind CSS
- **Backend**: Spring Boot 4.0.5, Spring Security, Spring Data MongoDB, Apache PDFBox, Apache POI
- **Identity Provider**: Keycloak 26.6 (OIDC Client)
- **Databases**: MongoDB 8 (Candidate Data), PostgreSQL 16 (Keycloak & Alfresco Meta)
- **Document Management**: Alfresco Community
- **AI & Embeddings**: Ollama (Local LLM & Vector Embeddings)

Detailed architecture notes can be found in the [docs/technical-overview/](file:///c:/dev/pfe-cv-management/docs/technical-overview/README.md) directory.

---

## 2. Prerequisites

Ensure you have the following software installed with the specified versions:

| Software | Required Version | Purpose | Official Installation Link |
| :--- | :--- | :--- | :--- |
| **Java JDK** | JDK 21 (Eclipse Temurin) | Backend Runtime & Build | [Adoptium JDK 21](https://adoptium.net/temurin/releases/?version=21) |
| **Node.js** | v20.x or v22.x (LTS) | Frontend Runtime & Build | [Node.js Downloads](https://nodejs.org/) |
| **Docker** | v4.x+ (Docker Desktop) | Database/Services Stack | [Docker Desktop](https://www.docker.com/products/docker-desktop/) |
| **Ollama** | v0.1.x+ | Local AI Embedding Engine | [Ollama AI](https://ollama.com/) |

---

## 3. Repository Setup

1. Clone the repository from GitHub:
   ```bash
   # Needs Confirmation: Replace with your actual repository URL
   git clone https://github.com/your-username/pfe-cv-management.git
   ```
2. Navigate into the project root directory:
   ```bash
   cd pfe-cv-management
   ```

---

## 4. Environment Configuration

The backend Spring Boot service uses environment variables to configure its connection endpoints, databases, and admin credentials. 

1. Copy the environment configuration template:
   ```bash
   # On Windows (CMD / PowerShell)
   copy .env.example .env

   # On macOS / Linux
   cp .env.example .env
   ```
2. Open `.env` and verify the values. Below is a description of the key variables:

| Variable | Default Value | Description |
| :--- | :--- | :--- |
| `SPRING_PROFILES_ACTIVE` | `dev` | Active profile (`dev` for local run, `prod` for Docker stack deployment). |
| `SERVER_PORT` | `8081` | Port on which the Spring Boot REST API listens. |
| `MONGODB_URI` | `mongodb://localhost:27017/cvdb` | Connection string to MongoDB database. |
| `KEYCLOAK_SERVER_URL` | `http://localhost:8080` | Keycloak base administration URL. |
| `KEYCLOAK_ISSUER_URI` | `http://localhost:8080/realms/cv-realm` | Realm OIDC token issuer endpoint. |
| `KEYCLOAK_ADMIN_USERNAME`| `admin` | Bootstrap Keycloak master admin username. |
| `KEYCLOAK_ADMIN_PASSWORD`| `admin123` | Bootstrap Keycloak master admin password. |
| `ALFRESCO_BASE_URL` | `http://localhost:8082` | Alfresco REST API endpoint (exposes internal port `8080`). |
| `OLLAMA_BASE_URL` | `http://localhost:11434` | Ollama host address (use `http://host.docker.internal:11434` inside containers). |
| `OLLAMA_EMBEDDING_MODEL`| `embeddinggemma` | The model pulled in Ollama for generating candidate vector embeddings. |

---

## 5. Dependency Installation

### Frontend (Angular)
Install Node dependencies:
```bash
cd cv-filter-front
npm install
```

### Backend (Spring Boot)
Dependencies are automatically managed by Maven. Run a mock compilation to download plugins and libraries:
```bash
cd ../cv-filter-back/cvfilterback
# On macOS / Linux
chmod +x mvnw
./mvnw dependency:go-offline

# On Windows (PowerShell)
.\mvnw.cmd dependency:go-offline
```

### Services (Docker Images)
Docker compose automatically pulls images (MongoDB, PostgreSQL, Keycloak, Alfresco) on the first start command.

---

## 6. Database Setup

### Database Creation & Migrations
- **MongoDB**: Automatically creates the `cvdb` database and corresponding collections on the first write. No manual setup or schema migration files are required.
- **PostgreSQL**: The containers (`kc-postgres` and `alfresco-postgres`) automatically initialize the database schemas and required structures on start using environment properties in `docker-compose.yml`.

### Keycloak Identity Seeding (Manual Step)
Keycloak starts blank. You must set up the realm, roles, and client manually to enable authentication:

1. Visit **[http://localhost:8080](http://localhost:8080)** and log in using `admin` / `admin123`.
2. Click **Create Realm** (top-left dropdown) -> set name to `cv-realm` -> Click **Create**.
3. Under **Realm Settings** -> **Themes**, set **Login theme** to `cv-smartmatch` -> Click **Save**.
4. Go to **Realm Roles** -> Create role `ADMIN` and role `HR`.
5. Go to **Clients** -> Create Client:
   - **Client ID**: `cv-frontend`
   - **Client authentication**: `Off` (Public Client)
   - **Standard flow**: Enabled
   - **Root URL / Base URL**: `http://localhost:4200`
   - **Valid redirect URIs**: `http://localhost:4200/*`
   - **Web origins**: `http://localhost:4200`
6. Go to **Users** -> Add user `superadmin` -> Go to **Credentials** -> Set password to `admin123` (Temporary: `Off`) -> Go to **Role mapping** -> Assign the `ADMIN` role.

---

## 7. Running the Project

Ensure your local Docker Desktop is running before starting the services.

### Development Mode (Hybrid Setup)
This runs the databases in Docker and runs the Angular frontend and Spring Boot backend services locally on the host machine.

1. **Start Databases & Keycloak**:
   ```bash
   # From project root
   docker compose up -d mongodb kc-postgres keycloak
   ```
2. **Start Ollama Engine & Pull Model**:
   ```bash
   ollama pull embeddinggemma
   ```
3. **Run Backend REST API**:
   ```bash
   cd cv-filter-back/cvfilterback
   # Windows
   .\mvnw.cmd spring-boot:run
   # macOS/Linux
   ./mvnw spring-boot:run
   ```
4. **Run Frontend Angular UI**:
   Open a new terminal window:
   ```bash
   cd cv-filter-front
   npm start
   ```
   Open **[http://localhost:4200](http://localhost:4200)** in your browser.

---

### Production Simulation Mode (All-in-Docker)
To compile, package, and orchestrate all services inside a container network:

1. Ensure Ollama is running on your host machine on port `11434`.
2. Build and run the docker stack from the project root:
   ```bash
   docker compose up --build -d
   ```
3. Access the application directly at **[http://localhost:4200](http://localhost:4200)** (Nginx inside the frontend container proxies the `/api` requests to the backend container automatically).

---

## 8. Project Structure

```
pfe-cv-management/
├── cv-filter-back/cvfilterback/   # Spring Boot backend project
│   ├── src/main/java/             # Backend source files
│   ├── src/main/resources/        # application.yml and profile configs
│   ├── Dockerfile                 # Multi-stage JDK compiler + runtime image builder
│   └── pom.xml                    # Maven configuration and dependencies
├── cv-filter-front/               # Angular frontend project
│   ├── src/app/                   # App routes, components, page views, and services
│   ├── src/environments/          # Compile-time environment files (port mapping)
│   ├── Dockerfile                 # Multi-stage Node builder + Nginx image proxy
│   └── package.json               # Frontend dependencies and npm script hooks
├── keycloak/                      # Custom Keycloak files
│   └── themes/cv-smartmatch/      # Branded custom login theme with registration redirect
├── alfresco-keystore/             # Keystore folder for Alfresco content repository encryption
├── docs/                          # Detailed Technical Overview
│   ├── technical-overview/        # Modular developer documents (01-09)
│   └── ATS_PLATFORM_GUIDE.md      # Fast references
├── docker-compose.yml             # Orchestration profile for MongoDB, PostgreSQL, Keycloak, Alfresco
├── FRESH_MACHINE_SETUP.md         # Clean setup onboarding guide
└── README.md                      # Project master readme (this file)
```

---

## 9. Testing

### Backend Unit & Integration Tests
Runs JUnit & Mockito test classes, verifying parsing heuristics, scoring configurations, and endpoint authorization:
```bash
cd cv-filter-back/cvfilterback
# Windows
.\mvnw.cmd test
# macOS/Linux
./mvnw test
```

### Frontend Unit Tests
Runs frontend test suites using Karma and Jasmine:
```bash
cd cv-filter-front
npm test
```

### Code Formatting
Prettier is used to enforce visual coding styles on the Angular client:
```bash
cd cv-filter-front
# Format code
npx prettier --write "src/**/*.ts"
# Check code alignment
npx prettier --check "src/**/*.ts"
```
*(Needs Confirmation: If any checkstyle or code linter is configured for Java backend).*

---

## 10. Troubleshooting

### OS-Specific Developer Notes
- **Windows**: Use `.\mvnw.cmd` instead of `./mvnw` to build. If execution policy blocks script runs, use `Set-ExecutionPolicy Bypass -Scope Process` in your PowerShell session.
- **macOS / Linux**: If building the backend fails with permission errors, verify the execution bit on the Maven wrapper (`chmod +x mvnw`).

### Common Errors & Fixes
- **Ollama Connection Refused (`11434`)**: Make sure you have Ollama running on the host. If running backend inside Docker, `OLLAMA_BASE_URL` must point to `http://host.docker.internal:11434` (Windows/macOS) or your host machine's IP (Linux).
- **Keycloak Realm Missing error on Frontend login**: Ensure you created the realm exactly as `cv-realm` and client as `cv-frontend`. Ensure client authentication is `Off` (public).
- **Alfresco Upload Errors**: If candidate CV upload fails on Alfresco storage, check that the `alfresco` container is fully started (it can take up to 2 minutes on slower machines). The backend will automatically fall back to saving candidate metadata in MongoDB if Alfresco is unreachable.
- **Port Conflict Errors**: Ensure ports `8080` (Keycloak), `8081` (Backend API), `4200` (Frontend Angular/Nginx), `27017` (MongoDB), and `5433` (Postgres) are free.

---

## 11. Deployment

### Production Checklist
1. **SSL/TLS**: Configure HTTPS on the front-facing Nginx load balancer.
2. **CORS Configuration**: Open `SecurityConfig.java` and replace `allowedOrigins("http://localhost:4200")` with your actual domain URL.
3. **Keycloak Admin Credentials**: Change `admin` / `admin123` credentials in `docker-compose.yml` to strong random values.
4. **Secure Databases**: Set `security.authorization: enabled` in MongoDB and define corresponding credentials in your production `.env` file.
5. **Ollama Deployment**: Deploy Ollama on a machine equipped with a dedicated CUDA GPU and adjust `OLLAMA_BASE_URL` in `.env` to query this remote server.

*(Needs Confirmation: Cloud provider targets, automated deployment scripts, or container registry credentials).*

---

## 12. Verification

Ensure all services are running, then run through the three verification steps to ensure system functionality:

1. **Access Keycloak Console**: Visit [http://localhost:8080](http://localhost:8080) and check that Keycloak resolves.
2. **HR Self-Registration Flow**:
   - Go to [http://localhost:4200/register](http://localhost:4200/register).
   - Enter candidate registration info and submit.
   - Logs for `john_hr` request should display in backend output.
3. **Admin Approval UI**:
   - Log in to [http://localhost:4200](http://localhost:4200) as `superadmin` / `admin123`.
   - Go to "Admin Users" -> Approve the registration.
4. **CV Extraction & Parsing**:
   - Log in as the approved HR user.
   - Upload a sample PDF CV.
   - Verify that parsing finishes, name, experience, and skills appear in the fields, and status shows as `NEW` or `NEEDS_REVIEW`.
   - Run a search query (e.g. "React developer") in **Smart Search** and verify that matching bars and AI match percentages display correctly.
