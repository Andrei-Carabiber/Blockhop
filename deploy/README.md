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
* Docker and Docker Compose installed on the VM.
* DNS configured to point `nanokernels.sa4.si.usi.ch` to the VM IP.
* The pre-created docker network `lab-05-network` (set up by USI).

## How the `deploy_vm` Job Works
On a `vX.Y.Z` tag, the `deploy_vm` job in `.gitlab-ci.yml`:
1. Loads the SSH private key from the `DOCKER_CD_KEY` CI/CD variable (Variable type, base64-encoded so GitLab can mask it) and base64-decodes it into `~/.ssh/id_rsa`.
2. SSH-es into the VM as `gitlab-cd`.
3. `docker login` against the GitLab Container Registry using `$CI_JOB_TOKEN`.
4. `cd /home/gitlab-cd/backend/deploy` → `docker compose pull && docker compose up -d`.
5. `cd /home/gitlab-cd/frontend` → `docker compose pull && docker compose up -d`.

This requires the VM to be pre-provisioned with the two deploy directories and their `.env` files. The CI script exports `CI_COMMIT_TAG` over SSH so compose picks the tag-specific image (falls back to `:latest` if no tag).

## First-Time VM Setup
Performed manually once, before the first automated deploy. SSH into the VM as `gitlab-cd`:

```bash
# 1. Clone both repos directly into /home/gitlab-cd/ (use the exact target dir names)
cd /home/gitlab-cd
git clone <backend-repo-url> backend
git clone <frontend-repo-url> frontend

# 2. Verify the external docker network exists (USI pre-created it)
docker network ls | grep lab-05-network

# 3. Generate TLS certificates with certbot in standalone mode
sudo certbot certonly --standalone -d nanokernels.sa4.si.usi.ch
# Certs must end up under /home/gitlab-cd/certbot/etc/letsencrypt

# 4. Backend env file
cd /home/gitlab-cd/backend/deploy
cp .env.example .env
# Edit .env: MongoDB root user/password, Cloudinary creds, CORS_ALLOWED_ORIGINS,
# SPRING_PROFILES_ACTIVE=prod, MONGODB_URI, CI_REGISTRY_IMAGE pointing to the backend registry path.

# 5. Frontend env file
cd /home/gitlab-cd/frontend
cat > .env <<'EOF'
CI_REGISTRY_IMAGE=registry.gitlab.com/usi-si-teaching/bachelor-inf/2026/software-atelier-4/team-2-absolutenanokernels/frontend
EOF
```

## CI/CD Variable Required on GitLab
The `deploy_vm` job needs **one** CI/CD variable, inherited from the group `Team 2 - AbsoluteNanoKernels`:

| Key | Type | Value | Flags |
|---|---|---|---|
| `DOCKER_CD_KEY` | **Variable** | the SSH private key matching the public key authorized on the VM, **base64-encoded** (single line, no newlines — required so GitLab can mask it) | Masked |

This variable is provisioned by the TA at the group level, so both the backend and frontend projects inherit it automatically. The registry credentials (`CI_REGISTRY_USER`, `CI_REGISTRY_PASSWORD`, `CI_REGISTRY`, `CI_REGISTRY_IMAGE`) are predefined by GitLab — no setup needed.

## Deploy a Release
Deployment is fully automated on git tag push:

1. Push a Git tag (e.g., `git tag v1.0.0 && git push origin v1.0.0`) on the backend repo.
2. The pipeline runs the `package-backend-image` job to push `:vX.Y.Z` and `:latest` to the registry.
3. The `deploy_vm` job (rule: `if: $CI_COMMIT_TAG`) runs automatically once `package-backend-image` is green.
4. Smoke test (see below) once the job finishes.

### Smoke Test
Once the CI job completes, verify the deployment is healthy:

```bash
curl -fsSL https://nanokernels.sa4.si.usi.ch/api/actuator/health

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