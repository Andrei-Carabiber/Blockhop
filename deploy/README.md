# ----- DEPLOYMENT RUNBOOK ----- #

# -- Versioning Scheme -- #
This project follows **Semantic Versioning (SemVer)**. Release tags use the format `vX.Y.Z` (e.g., `v1.0.0`).
- Pushes to the `dev` branch automatically update the `:latest` tag.
- Git tag events generate Docker images specifically tagged with that exact version.

# -- Pull and Run Images Locally (Release 2A) -- #
To test the CI/CD-packaged images locally without building them from the source code, follow these steps:

# 1. Authenticate with the Registry
You need to authenticate with the GitLab Container Registry to pull the images:

```bash
docker login registry.gitlab.com -u <your-username> -p <your-personal-access-token>

```

# 2. Pull the Images
Fetch the latest backend and frontend images:

```bash
docker pull [registry.gitlab.com/usi-si-teaching/bachelor-inf/2026/software-atelier-4/team-2-absolutenanokernels/backend/backend:latest](https://registry.gitlab.com/usi-si-teaching/bachelor-inf/2026/software-atelier-4/team-2-absolutenanokernels/backend/backend:latest)
docker pull [registry.gitlab.com/usi-si-teaching/bachelor-inf/2026/software-atelier-4/team-2-absolutenanokernels/frontend/frontend:latest](https://registry.gitlab.com/usi-si-teaching/bachelor-inf/2026/software-atelier-4/team-2-absolutenanokernels/frontend/frontend:latest)

```

# 3. Run Locally with Compose
To spin up the stack using the registry images instead of building them locally, create a temporary override file (e.g., docker-compose.registry-test.yml) containing:

```yml
services:
  backend:
    image: [registry.gitlab.com/usi-si-teaching/bachelor-inf/2026/software-atelier-4/team-2-absolutenanokernels/backend/backend:latest](https://registry.gitlab.com/usi-si-teaching/bachelor-inf/2026/software-atelier-4/team-2-absolutenanokernels/backend/backend:latest)
    build: !reset null
  frontend:
    image: [registry.gitlab.com/usi-si-teaching/bachelor-inf/2026/software-atelier-4/team-2-absolutenanokernels/frontend/frontend:latest](https://registry.gitlab.com/usi-si-teaching/bachelor-inf/2026/software-atelier-4/team-2-absolutenanokernels/frontend/frontend:latest)
    build: !reset null

```

Then, start the stack using both files:

```bash
docker compose -f docker-compose.yml -f docker-compose.registry-test.yml --env-file .env.example up -d

```

---

# -- VM Deployment Runbook (Release 2B) --

## Prerequisites
* SSH access to the VM (`nanokernels.sa4.si.usi.ch`).
* Docker and Docker Compose installed on the VM.
* DNS configured to point `nanokernels.sa4.si.usi.ch` to the VM IP.

## First-Time Setup
If this is the first time the VM is being provisioned, SSH into the machine as `gitlab-cd` and perform the following steps manually:

```bash
# 1. Clone the repository
git clone <repository_url>
cd <repository_dir>

# 2. Create the external network
docker network create lab-05-network

# 3. Generate TLS certificates (Standalone mode)
sudo certbot certonly --standalone -d nanokernels.sa4.si.usi.ch
# Ensure certs are placed in /home/gitlab-cd/certbot/etc/letsencrypt

# 4. Configure environment variables
cd backend/deploy
cp .env.example .env
# Edit .env with real secrets and credentials. DO NOT use root/root for Mongo.

# 5. Registry Authentication
# Important: Do NOT use a Personal Access Token on the VM. 
# Go to GitLab -> Settings -> Repository -> Deploy Tokens and create a token with `read_registry` scope.
docker login registry.gitlab.com -u <deploy-token-username> -p <deploy-token-password>

```

## Deploy a Release
Deployments are fully automated via GitLab CI/CD:

1. Create a Git tag (e.g., `v1.0.0`) and push it.
2. Ensure the pipeline successfully builds and packages the images to the registry.
3. Manually trigger the `deploy_vm` job in the GitLab UI for your tag.

### Smoke Test
Once the CI job completes, verify the deployment is healthy:

```bash
curl -fsSL [https://nanokernels.sa4.si.usi.ch/api/actuator/health](https://nanokernels.sa4.si.usi.ch/api/actuator/health)

```

## Rollback
Tags are immutable. If a deployed release is broken:

1. Do not overwrite or move the existing tag.
2. In GitLab CI/CD, find the pipeline of the previous stable tag.
3. Manually re-trigger the `deploy_vm` job for that previous stable tag.
4. Cut a new patch release (e.g., `v1.0.1`) to introduce the fix.

## Common Troubleshooting
* **HTTPS/Cert Errors:** Confirm `/home/gitlab-cd/certbot/etc/letsencrypt` is correctly mounted into the frontend container.
* **CORS Errors:** Verify `CORS_ALLOWED_ORIGINS=https://nanokernels.sa4.si.usi.ch` is correctly set in the VM's `.env` file.
* **OAuth Redirect URI Mismatch:** Ensure the production realm issuer and callback URIs match `https://nanokernels.sa4.si.usi.ch` exactly.
* **Mongo Data Persistence:** Confirm the `mongo_data` named volume exists and is mounted.

## Presentation Group Coordination
* **Live Demo URL:** `https://nanokernels.sa4.si.usi.ch`
* During the presentation, ensure seeded levels are loaded. If the live demo breaks, SSH into the VM, navigate to the deploy directory, and inspect the stack with `docker compose ps` and `docker compose logs`.

```