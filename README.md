# Full-Stack E-Shop — CI/CD & Cloud Deployment

A production-ready, containerized full-stack e-commerce application featuring an automated **GitLab CI/CD** pipeline, multi-environment deployments (**Dev/Preview** & **Production**), stateless container orchestration via **Docker Compose** on **DigitalOcean**, and a managed **TiDB Cloud** database.

## Architecture Overview

The system follows a decoupled, stateless client-server architecture packaged as lightweight Docker containers and deployed to a Linux cloud VM, backed by a managed **TiDB Cloud** (MySQL-compatible) cluster.

```
┌───────────────────────────────────────────────────────────────────┐
│                         GitLab CI/CD                              │
│  [Test (JUnit/Vitest)] ──▶ [Build & Push Images] ──▶ [Deploy SSH] │
└────────────────────────────────┬──────────────────────────────────┘
                                 │
                    GitLab Container Registry
                                 │
                                 ▼
┌───────────────────────────────────────────────────────────────────┐
│                 DigitalOcean Droplet (Ubuntu)                     │
│                                                                   │
│  ┌─────────────────────────────┐ ┌─────────────────────────────┐  │
│  │     Production Stack        │ │    Dev / Preview Stack      │  │
│  │  • Frontend (Vue)   :80     │ │  • Frontend (Vue)   :81     │  │
│  │  • Backend (Java)   :8080   │ │  • Backend (Java)   :8081   │  │
│  └──────────────┬──────────────┘ └──────────────┬──────────────┘  │
└─────────────────┼───────────────────────────────┼─────────────────┘
                  │                               │
                  └───────────────┬───────────────┘
                                  ▼
                  ┌───────────────────────────────┐
                  │   TiDB Cloud (Managed MySQL)  │
                  └───────────────────────────────┘
```

### Tech Stack

* **Backend:** Java / Javalin REST API
* **Frontend:** Vue.js (with Vite & Vitest)
* **Database:** TiDB Cloud (Managed MySQL-compatible distributed database)
* **Containerization:** Docker & Docker Compose (v2 plugin)
* **CI/CD:** GitLab CI/CD & GitLab Container Registry
* **Cloud Infrastructure:** DigitalOcean Droplet (Ubuntu Linux)

## CI/CD Pipeline Workflow

The `.gitlab-ci.yml` pipeline automates testing, image building, and remote deployments using SSH/SCP:

1. **Test Stage:**
   * Executes automated unit and integration tests for both the Java backend and the Vue frontend (`Vitest`).
2. **Build Stage:**
   * Builds optimized Docker images for frontend and backend services.
   * Tags and pushes images to the **GitLab Container Registry** using commit-specific tags.
3. **Deploy Stage:**
   * Uses `workflow:rules` and branch/merge-request conditions to route deployments to the appropriate environment.
   * Securely transfers the environment-specific `docker-compose` file via `SCP` and triggers `docker compose pull && docker compose up -d` over `SSH`.
   * Exposes dynamic environment URLs directly inside the GitLab UI (`Deployments > Environments`).

## Environments & Port Mapping

Both environments coexist on the same host without port collisions:

| Environment | Service | Container Name | Host Port | Container Port |
| :--- | :--- | :--- | :--- | :--- |
| **Production** | Frontend | `eshop-frontend-prod` | `80` | `80` |
| **Production** | Backend | `eshop-backend-prod` | `8080` | `8080` |
| **Dev / Preview** | Frontend | `eshop-frontend-dev` | `81` | `80` |
| **Dev / Preview** | Backend | `eshop-backend-dev` | `8081` | `8080` |

## Configuration & Secrets Management

Sensitive credentials and environment-specific settings are injected at runtime via **GitLab CI/CD Variables** (masked & protected where applicable) and never hardcoded in the repository:

* `SERVER_HOST` — Public IP address of the DigitalOcean Droplet
* `SSH_PRIVATE_KEY` — Private key used by the GitLab Runner for remote deployment
* `BACKEND_IMAGE` / `FRONTEND_IMAGE` — Registry image paths and tags
* `DB_URL`, `DB_USER`, `DB_PASSWORD` — TiDB Cloud connection parameters
* `JWT_SECRET` — Secret key for authentication token signing

## Local Development

### Prerequisites

* **Docker** & **Docker Compose** (v2)
* A **TiDB Cloud** cluster (free tier) or any MySQL-compatible database instance

### Setup & Run

```bash
# 1. Clone the repository
git clone https://gitlab.com/devops7332747/eshop.git
cd eshop

# 2. Create a local .env file from the template and fill in your TiDB Cloud credentials
cp .env.example .env

# 3. Build and start the containers
docker compose up -d --build
```

Example `.env` variables:

```env
DB_URL=jdbc:mysql://<your-tidb-host>:4000/eshop?sslMode=VERIFY_IDENTITY
DB_USER=<your-tidb-username>
DB_PASSWORD=<your-tidb-password>
JWT_SECRET=<your-jwt-secret>
```

Once running, access the application locally at:

* **Frontend:** `http://localhost`
* **Backend API:** `http://localhost:8080`

## Roadmap

* [ ] **Infrastructure as Code (IaC):** Provision and manage the DigitalOcean Droplet, Cloud Firewalls, and SSH keys declaratively using **Terraform**.