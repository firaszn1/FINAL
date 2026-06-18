# 🏁 Fresh Machine Setup Guide (Zero to Running Application)

This guide walks you through setting up and running the **CV Filter Platform** on a completely clean machine, starting from absolute zero (only a Git repository URL). 

Follow these steps in order. Select the commands appropriate for your operating system.

---

## 📋 Table of Contents
1. [Step 1: Install System Prerequisites](#step-1-install-system-prerequisites)
2. [Step 2: Install and Start Docker](#step-2-install-and-start-docker)
3. [Step 3: Install and Configure Ollama (AI Engine)](#step-3-install-and-configure-ollama-ai-engine)
4. [Step 4: Clone the Repository](#step-4-clone-the-repository)
5. [Step 5: Run the Infrastructure Stack](#step-5-run-the-infrastructure-stack)
6. [Step 6: Configure Keycloak (Identity Provider)](#step-6-configure-keycloak-identity-provider)
7. [Step 7: Build & Run the Backend (Spring Boot)](#step-7-build--run-the-backend-spring-boot)
8. [Step 8: Build & Run the Frontend (Angular)](#step-8-build--run-the-frontend-angular)
9. [Step 9: System Verification](#step-9-system-verification)

---

## 🛠️ Step 1: Install System Prerequisites

You need **Java 21 (JDK)**, **Node.js (v20 or v22)**, and **Git** installed on your system.

### Option A: Windows (using PowerShell as Administrator)
We recommend using **winget** (Windows Package Manager, built into Windows 10/11) to install dependencies cleanly.

1. Open **PowerShell as Administrator** and run:
   ```powershell
   # Install Git
   winget install --id Git.Git -e --source winget

   # Install Eclipse Temurin JDK 21
   winget install --id Eclipse.Temurin.21.JDK -e --source winget

   # Install Node.js LTS (v22)
   winget install --id OpenJS.NodeJS.LTS -e --source winget
   ```
2. Restart your terminal to refresh the environment variables (`PATH`).

### Option B: macOS (using Homebrew)
1. Open a Terminal. If Homebrew is not installed, install it first:
   ```bash
   /bin/bash -c "$(curl -fsSL https://raw.githubusercontent.com/Homebrew/install/HEAD/install.sh)"
   ```
2. Run the following commands to install dependencies:
   ```bash
   # Install Git
   brew install git

   # Install Eclipse Temurin JDK 21
   brew install --cask temurin@21

   # Install Node.js v22
   brew install node@22
   ```
3. Restart your terminal.

### Option C: Linux (Ubuntu/Debian)
1. Open a Terminal and run:
   ```bash
   sudo apt update

   # Install Git
   sudo apt install -y git

   # Install OpenJDK 21
   sudo apt install -y openjdk-21-jdk

   # Install Node.js v22
   curl -fsSL https://deb.nodesource.com/setup_22.x | sudo -E bash -
   sudo apt install -y nodejs
   ```

---

## 🐳 Step 2: Install and Start Docker

The application relies on containerized databases and services (MongoDB, PostgreSQL, Keycloak, Alfresco).

- **Windows & macOS**: Download and install [Docker Desktop](https://www.docker.com/products/docker-desktop/). Launch Docker Desktop and ensure the engine status displays a green "running" indicator.
- **Linux (Ubuntu)**: Run the following commands to install Docker and Docker Compose:
  ```bash
  sudo apt install -y docker.io docker-compose-v2
  sudo usermod -aG docker $USER
  # Log out and log back in for group changes to take effect.
  ```

---

## 🤖 Step 3: Install and Configure Ollama (AI Engine)

Ollama runs the LLM locally. Running Ollama *on the host machine* (outside Docker) is **critical** so that it can access your local GPU for hardware acceleration.

1. Download and install Ollama:
   - **Windows**: Download and run the installer from [Ollama.com](https://ollama.com/download/windows).
   - **macOS**: Download the app from [Ollama.com](https://ollama.com/download/mac).
   - **Linux**: Run:
     ```bash
     curl -fsSL https://ollama.com/install.sh | sh
     ```
2. Pull the default embedding model (`embeddinggemma`) required for CV Filter's semantic search:
   ```bash
   ollama pull embeddinggemma
   ```
3. Verify Ollama is running and responsive:
   ```bash
   curl http://localhost:11434
   # Expected output: "Ollama is running"
   ```

---

## 📥 Step 4: Clone the Repository

Clone the project to your local workspace and navigate to the project directory:

```bash
# Needs Confirmation: Replace with your actual repository URL if different
git clone https://github.com/firaszn1/pfe-cv-management-Final.git

cd pfe-cv-management
```

Create your local environment configuration file:
```bash
# Windows
copy .env.example .env

# macOS & Linux
cp .env.example .env
```

---

## 🧱 Step 5: Run the Infrastructure Stack

Start the MongoDB and Keycloak services. In development, you can optionally run Alfresco (document management). Note that Alfresco is resource-intensive; the backend will gracefully handle its absence by saving files to local memory/skipping document storage if not running.

### Mode A: Standard Developer Stack (Recommended)
This starts Keycloak, PostgreSQL (for Keycloak), and MongoDB. It uses minimal system resources.
```bash
docker compose up -d mongodb kc-postgres keycloak
```

### Mode B: Full Enterprise Stack (Includes Alfresco)
This runs the full suite including Alfresco Content Services. Ensure you have at least 12GB of RAM allocated to Docker.
```bash
docker compose up -d
```

Verify that containers are up:
```bash
docker compose ps
```

---

## 🔐 Step 6: Configure Keycloak (Identity Provider)

Since Keycloak launches empty, you must configure the security realm and client manually.

1. Open your browser and go to: **[http://localhost:8080](http://localhost:8080)**
2. Click **Administration Console** and log in with default credentials:
   - **Username:** `admin`
   - **Password:** `admin123`
3. **Create the Realm**:
   - In the top-left dropdown (under "Keycloak"), click **Create Realm**.
   - Set **Realm name** to: `cv-realm`
   - Click **Create**.
4. **Select the Branded Login Theme**:
   - Navigate to **Realm settings** (left menu) -> **Themes** tab.
   - For **Login theme**, select `cv-smartmatch` from the dropdown list (this theme is mounted from `./keycloak/themes`).
   - Click **Save**.
5. **Create Realm Roles**:
   - Navigate to **Realm roles** (left menu) -> Click **Create role**.
   - Create a role named: `ADMIN`
   - Click **Save**.
   - Click **Create role** again and create a role named: `HR`
   - Click **Save**.
6. **Create the Frontend Client**:
   - Navigate to **Clients** (left menu) -> Click **Create client**.
   - **Client ID:** `cv-frontend`
   - Click **Next**.
   - Ensure **Client authentication** is set to **Off** (Public client).
   - Ensure **Standard flow** is checked (Authorization Code Flow).
   - Click **Next**.
   - Set **Root URL**: `http://localhost:4200`
   - Set **Base URL**: `http://localhost:4200`
   - Set **Valid redirect URIs**: `http://localhost:4200/*`
   - Set **Web origins**: `http://localhost:4200`
   - Click **Save**.
7. **Create the Bootstrap Administrator User**:
   - Navigate to **Users** (left menu) -> Click **Add user**.
   - **Username:** `superadmin`
   - **Email:** `admin@example.com`
   - **First Name:** `System`
   - **Last Name:** `Administrator`
   - Click **Create**.
   - Go to the **Credentials** tab -> Click **Set password**.
   - Set **Password** to: `admin123`
   - Toggle **Temporary** to **Off**.
   - Click **Save** -> **Save password**.
   - Go to the **Role mapping** tab -> Click **Assign role**.
   - Filter by realm roles, select `ADMIN` (and optionally `HR`), and click **Assign**.

---

## ☕ Step 7: Build & Run the Backend (Spring Boot)

Now, start the Spring Boot REST API. The Maven wrapper (`mvnw`) will automatically download the correct Maven version and project dependencies on first execution.

### On Windows (PowerShell):
```powershell
cd cv-filter-back\cvfilterback
.\mvnw.cmd spring-boot:run
```

### On macOS & Linux:
```bash
cd cv-filter-back/cvfilterback
chmod +x mvnw
./mvnw spring-boot:run
```

Ensure the logs end with a success statement indicating it started on port `8081`:
`Tomcat started on port 8081 (http) with context path '/'`

---

## 🅰️ Step 8: Build & Run the Frontend (Angular)

Open a **new terminal window**, navigate to the frontend directory, install dependencies, and start the Angular development server.

```bash
cd cv-filter-front
npm install
npm start
```

Once compilation completes, the frontend will be available at: **[http://localhost:4200](http://localhost:4200)**.

---

## 🏆 Step 9: System Verification

Verify the entire installation is working correctly by executing this verification flow:

### 1. Registration Flow
1. Navigate to **[http://localhost:4200/register](http://localhost:4200/register)** (or click "Request HR Account" from the login page).
2. Register a new user:
   - **Username:** `john_hr`
   - **Email:** `john@company.com`
   - **Password:** `password123`
   - **First/Last Name:** `John` `Recruiter`
3. Click **Submit Request**. Note: The account is registered but disabled, pending Admin approval.

### 2. Admin Approval Flow
1. Navigate to **[http://localhost:4200](http://localhost:4200)** and log in with your bootstrap admin user:
   - **Username:** `superadmin`
   - **Password:** `admin123`
2. Once logged in, navigate to the **Admin Dashboard** -> **User Management** (or go to [http://localhost:4200/admin/users](http://localhost:4200/admin/users)).
3. Click on the **Pending Requests** tab.
4. You will see `john_hr` listed. Click **Approve**.
5. Log out of the admin account.

### 3. Log in as HR and Upload a CV
1. Log in with the newly approved HR user:
   - **Username:** `john_hr`
   - **Password:** `password123`
2. Navigate to **Upload CV**.
3. Upload a sample CV (PDF or DOCX format under 10MB). 
4. The system will extract the text, send it to Ollama to generate vector embeddings, parse details (name, email, skills, experience), and display the parsed candidate profile.
5. Search for candidates in **Smart Search** (e.g., query "Java Spring Boot developer") and verify the AI scoring breakdown and semantic search results display correctly.

---

### 🚀 Troubleshooting & Diagnostics
- **Ollama Offline**: If you see exceptions like `ResourceAccessException: Connection refused` pointing to `11434`, make sure the Ollama app is launched and running on the host computer.
- **Keycloak Errors**: If Keycloak redirects to an error page, ensure the client ID is exactly `cv-frontend` and the redirect URI includes `http://localhost:4200/*` in the Keycloak admin console.
- **Port Conflict**: If port 8080 (Keycloak), 8081 (Backend), or 4200 (Frontend) is already in use, stop the conflicting application or map alternative ports in your `.env` and configuration files.
