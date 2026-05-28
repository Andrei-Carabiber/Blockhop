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
docker pull https://registry.gitlab.com/usi-si-teaching/bachelor-inf/2026/software-atelier-4/team-2-absolutenanokernels/backend/backend:latest
docker pull registry.gitlab.com/usi-si-teaching/bachelor-inf/2026/software-atelier-4/team-2-absolutenanokernels/frontend/frontend:latest

```

# 3. Run Locally with Compose
To spin up the stack using the registry images instead of building them locally, create a temporary override file (e.g., docker-compose.registry-test.yml) containing:

```yml
services:
  backend:
    image: https://registry.gitlab.com/usi-si-teaching/bachelor-inf/2026/software-atelier-4/team-2-absolutenanokernels/backend/backend:latest
    build: !reset null
  frontend:
    image: https://registry.gitlab.com/usi-si-teaching/bachelor-inf/2026/software-atelier-4/team-2-absolutenanokernels/frontend/frontend:latest
    build: !reset null

```

Then, start the stack using both files:

```bash
docker compose -f docker-compose.yml -f docker-compose.registry-test.yml --env-file .env.example up -d

```

---

# -- VM Deployment Runbook (Release 2B) --

## Prerequisites
* SSH access to the VM (`nanokernels.sa4.si.usi.ch`) as user `gitlab-cd`.
* Docker installed on the VM (no local docker compose needed: the runner drives the remote daemon over SSH).
* DNS configured to point `nanokernels.sa4.si.usi.ch` to the VM IP.
* The pre-created docker network `lab-05-network` (set up by USI).
* TLS certificates from certbot mounted into the frontend container.

## How the deploy works
The deploy follows the lab pattern: the GitLab runner creates a **docker context** with SSH transport pointing at the VM, then runs `docker --context remote compose ...` locally. The compose file is read on the runner; the containers run on the VM. The VM is "dumb" — it only exposes its docker daemon over SSH and runs containers. No repo clone, no `.env` file on the VM.

Two independent jobs deploy the two microservices:
* `deploy_backend` in `backend/.gitlab-ci.yml` — triggers on `$CI_COMMIT_TAG`, deploys mongo + backend via `backend/deploy/docker-compose.yml`.
* `deploy_frontend` in `frontend/.gitlab-ci.yml` — triggers on `$CI_COMMIT_TAG`, deploys nginx via `frontend/docker-compose.yml`.

Each pipeline:
1. Loads the SSH private key from `DOCKER_CD_KEY` (base64-encoded) into the runner's ssh-agent.
2. `docker login` against the GitLab Container Registry on the runner.
3. `docker context create --docker "host=ssh://gitlab-cd@nanokernels.sa4.si.usi.ch" remote` and `docker context use remote`.
4. Exports env vars needed by the compose file (CI variables interpolated into `${VAR}` placeholders).
5. `docker --context remote compose -f <compose-file> pull` then `up -d`.

The image tag selected is `${CI_COMMIT_TAG}` if set, else `latest` (see the `image:` line in each compose file).

## First-Time VM Setup
Performed manually once, before the first automated deploy. SSH into the VM as `gitlab-cd`:

```bash
# 1. Verify the external docker network exists (USI pre-created it)
docker network ls | grep lab-05-network

# 2. Generate TLS certificates with certbot in standalone mode
sudo certbot certonly --standalone -d nanokernels.sa4.si.usi.ch
# Certs must end up under /home/gitlab-cd/certbot/etc/letsencrypt (mounted into the frontend container)

# 3. Confirm the gitlab-cd user can run docker without sudo (member of the docker group)
docker ps
```

No git clone is required on the VM. No `.env` file is required on the VM. The compose file is read on the runner; env vars come from GitLab CI variables.

## CI/CD Variables Required on GitLab

Inherited from the group `Team 2 - AbsoluteNanoKernels`:

| Key | Where | Flags | Purpose |
|---|---|---|---|
| `DOCKER_CD_KEY` | Group | Masked | SSH private key for `gitlab-cd@nanokernels.sa4.si.usi.ch`, **base64-encoded** (single line) |

Defined on the **backend** project:

| Key | Flags | Purpose |
|---|---|---|
| `MONGODB_URI_PROD` | Protected + Masked | Full MongoDB connection URI for prod (e.g. `mongodb://<user>:<pass>@mongodb:27017/blockhop?authSource=admin`) |
| `MONGO_INITDB_ROOT_USERNAME` | Protected + Masked | Root user created on mongo container first boot (must match the user in `MONGODB_URI_PROD`) |
| `MONGO_INITDB_ROOT_PASSWORD` | Protected + Masked | Root password (must match the password in `MONGODB_URI_PROD`) |
| `CLOUDINARY_CLOUD_NAME` | Masked | Cloudinary cloud name |
| `CLOUDINARY_API_KEY` | Masked | Cloudinary API key |
| `CLOUDINARY_API_SECRET` | Masked | Cloudinary API secret |

Defined on the **frontend** project:

| Key | Flags | Purpose |
|---|---|---|
| `VITE_API_BASE_URL` | (none) | Public URL of the backend API, baked into the JS at build time (e.g. `https://nanokernels.sa4.si.usi.ch/api`) |

> **Protected tags**: the deploy jobs run on `$CI_COMMIT_TAG`. The CI variables marked Protected are only exposed to jobs running on a protected ref. Verify `v*` is in Settings → Repository → Protected tags on **both** the backend and frontend projects.

The registry credentials (`CI_REGISTRY_USER`, `CI_REGISTRY_PASSWORD`, `CI_REGISTRY`, `CI_REGISTRY_IMAGE`) are predefined by GitLab — no setup needed.

## Deploy a Release
Each microservice is independently deployable. To cut a full release, tag **both** repos with the same `vX.Y.Z`:

```bash
# Backend repo
git tag v1.0.0 && git push origin v1.0.0
# Frontend repo
git tag v1.0.0 && git push origin v1.0.0
```

On each repo the pipeline:
1. Builds and packages the image, pushing `:vX.Y.Z` and `:latest` to the registry.
2. Runs the `deploy_backend` / `deploy_frontend` job (rule: `if: $CI_COMMIT_TAG`) once the package job is green.
3. Pulls and restarts the relevant container(s) on the VM via the remote docker context.

You can also deploy a single microservice in isolation by tagging only its repo (useful for patch releases on one side only).

### Smoke Test
Once the CI job completes, verify the deployment is healthy:

```bash
curl -fsSL https://nanokernels.sa4.si.usi.ch/api/actuator/health

```

## Rollback
Tags are immutable. If a deployed release is broken:

1. Do not overwrite or move the existing tag.
2. In GitLab CI/CD, find the pipeline of the previous stable tag (on the affected repo: backend, frontend, or both).
3. Manually re-trigger the `deploy_backend` / `deploy_frontend` job for that previous stable tag.
4. Cut a new patch release (e.g., `v1.0.1`) to introduce the fix.

## Common Troubleshooting
* **HTTPS/Cert Errors:** Confirm `/home/gitlab-cd/certbot/etc/letsencrypt` exists on the VM and is mounted into the frontend container.
* **CORS Errors:** Verify `CORS_ALLOWED_ORIGINS=https://nanokernels.sa4.si.usi.ch` is exported in the `deploy_backend` job (or hardcoded in `deploy/docker-compose.yml`).
* **OAuth Redirect URI Mismatch:** Ensure the production realm issuer and callback URIs match `https://nanokernels.sa4.si.usi.ch` exactly.
* **Mongo Authentication Failed:** The values of `MONGO_INITDB_ROOT_USERNAME/PASSWORD` and the user:pass embedded in `MONGODB_URI_PROD` must match exactly.
* **`ssh: Connection refused / timed out` on the runner:** verify the job uses `tags: [ci-dev-runner]` (USI internal runner). Public SaaS runners are blocked by the VM firewall.
* **Mongo Data Persistence:** Confirm the `mongo_data` named volume exists on the VM (`docker volume ls`).

## Presentation Group Coordination
* **Live Demo URL:** `https://nanokernels.sa4.si.usi.ch`
* During the presentation, ensure seeded levels are loaded. If the live demo breaks, SSH into the VM, navigate to the deploy directory, and inspect the stack with `docker compose ps` and `docker compose logs`.

```