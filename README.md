# Full-Stack E-Shop — CI/CD & Cloud Deployment

A production-ready, containerized full-stack e-commerce application featuring an automated **GitHub Actions** CI/CD pipeline, multi-environment deployments (**Dev/Preview** & **Production**), reverse proxying and SSL termination via **Nginx Proxy Manager** with **Let's Encrypt**, stateless container orchestration via **Docker Compose** on **DigitalOcean**, and a managed **TiDB Cloud** database.

## Architecture Overview

The system follows a decoupled, stateless client-server architecture packaged as lightweight Docker containers and deployed to a Linux cloud VM, backed by a managed **TiDB Cloud** (MySQL-compatible) cluster. Incoming traffic to production is routed through **Nginx Proxy Manager** on ports `80`/`443` with automatic HTTPS termination via **Let's Encrypt** and a **DuckDNS** custom domain.

![E-Shop Architecture](docs/images/architecture.png)

### Tech Stack

- **Backend:** Node.js / NestJS REST API (TypeScript)
- **Frontend:** Vue.js (with Vite & Vitest)
- **Database:** TiDB Cloud (Managed MySQL-compatible distributed database)
- **Reverse Proxy & SSL:** Nginx Proxy Manager, Let's Encrypt (Auto-Renewing TLS), DuckDNS
- **Containerization:** Docker & Docker Compose (v2 plugin)
- **CI/CD:** GitHub Actions & GitHub Container Registry (`ghcr.io`)
- **Cloud Infrastructure:** DigitalOcean Droplet (Ubuntu Linux) & Cloud Firewalls

## CI/CD Pipeline Workflow

The `.github/workflows/ci-cd.yml` pipeline automates testing, image building, and remote deployments using SSH/SCP:

1. **Test Stage (`test_frontend`):**

- Executes automated tests for the Vue frontend (`Vitest`).

2. **Build Stage (`build_images`):**

- Builds multi-stage Docker images for frontend and backend services.
- Tags and pushes images to the **GitHub Container Registry (`ghcr.io`)** using lowercase repository paths and commit-specific tags (`${{ github.sha }}`).

3. **Deploy Stage (`deploy_review` & `deploy_prod`):**

- Uses workflow triggers (`on: push` / `on: pull_request`) and branch conditions (`github.ref`) to route deployments to the appropriate environment (`preview/<branch>` vs. `production`).
- Securely transfers the environment-specific `docker-compose` file via `SCP` and triggers `docker compose down --remove-orphans && docker compose pull && docker compose up -d` over `SSH`.
- Exposes environment URLs in GitHub Actions / GitHub Environments, including `https://my-eshop.duckdns.org` for production.

## Environments, Reverse Proxy & Port Mapping

All services, environments, and the reverse proxy coexist on the same host without port collisions:

| Layer / Environment | Service             | Container Name        | Host Port   | Container Port | Notes                                                         |
| :------------------ | :------------------ | :-------------------- | :---------- | :------------- | :------------------------------------------------------------ |
| **Reverse Proxy**   | Nginx Proxy Manager | `npm`                 | `80`, `443` | `80`, `443`    | Public HTTP/HTTPS entrypoint (`https://my-eshop.duckdns.org`) |
| **Reverse Proxy**   | NPM Admin UI        | `npm`                 | `81`        | `81`           | Web dashboard for proxy & SSL management                      |
| **Production**      | Frontend            | `eshop-frontend-prod` | `3000`      | `80`           | Internal upstream behind NPM (`Force SSL` enabled)            |
| **Production**      | Backend             | `eshop-backend-prod`  | `8080`      | `8080`         | Production NestJS REST API                                    |
| **Dev / Preview**   | Frontend            | `eshop-frontend-dev`  | `5173`      | `80`           | Preview UI build                                              |
| **Dev / Preview**   | Backend             | `eshop-backend-dev`   | `8081`      | `8080`         | Preview NestJS REST API                                       |

### SSL / HTTPS & Reverse Proxy Architecture

- **Custom Domain & DNS:** Configured a dynamic DNS hostname (`my-eshop.duckdns.org`) pointing to the DigitalOcean Droplet's public IPv4 address.
- **Zero-Downtime Proxy Layer:** **Nginx Proxy Manager** runs as a standalone persistent container (`--restart unless-stopped`) backed by Docker volumes (`npm_data` and `npm_ssl`), decoupled from application deployments so SSL certificates remain intact across CI/CD runs.
- **TLS Termination & HSTS/Force SSL:** Provisioned a free **Let's Encrypt** SSL certificate for `my-eshop.duckdns.org` with automatic HTTP-to-HTTPS redirection (`Force SSL`), forwarding decrypted traffic internally to `eshop-frontend-prod` on port `3000`.

## Configuration & Secrets Management

Sensitive credentials and environment-specific settings are injected at runtime via **GitHub Actions Secrets & Variables** (configured under _Settings > Secrets and variables > Actions_) and never hardcoded in the repository:

- `SERVER_HOST` — Public IP address of the DigitalOcean Droplet (Repository/Environment variable)
- `SSH_KEY` — Private SSH key used by the GitHub Actions runner for remote deployment
- `BACKEND_IMAGE` / `FRONTEND_IMAGE` — `ghcr.io` image paths (lowercase owner) and commit SHA tags
- `DB_URL`, `DB_USER`, `DB_PASSWORD` — TiDB Cloud connection parameters
- `JWT_SECRET` — Secret key for authentication token signing
