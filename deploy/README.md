# ----- DEPLOYMENT ----- #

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
docker pull registry.gitlab.com/usi-si-teaching/bachelor-inf/2026/software-atelier-4/team-2-absolutenanokernels/backend/backend:latest
docker pull registry.gitlab.com/usi-si-teaching/bachelor-inf/2026/software-atelier-4/team-2-absolutenanokernels/frontend/frontend:latest
```

# 3. Run Locally with Compose
To spin up the stack using the registry images instead of building them locally, create a temporary override file (e.g., docker-compose.registry-test.yml) containing:

```yml
services:
  backend:
    image: registry.gitlab.com/usi-si-teaching/bachelor-inf/2026/software-atelier-4/team-2-absolutenanokernels/backend/backend:latest
    build: !reset null
  frontend:
    image: registry.gitlab.com/usi-si-teaching/bachelor-inf/2026/software-atelier-4/team-2-absolutenanokernels/frontend/frontend:latest
    build: !reset null
```

Then, start the stack using both files:

```bash
docker compose -f docker-compose.yml -f docker-compose.registry-test.yml.yml --env-file .env.example up -d
```