# BlockHop — Backend

Spring Boot REST API for the BlockHop platformer level editor and player.

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Framework | Spring Boot 4 |
| Database | MongoDB (Spring Data) |
| Auth | OAuth2 (GitHub via Spring Security) |
| Image storage | Cloudinary |
| Build | Gradle |

---

## Prerequisites

- Java 21+
- MongoDB instance (local or Atlas)
- Cloudinary account
- GitHub OAuth App (for authentication)

---

## Configuration

Create a `.env` file in the backend root (not committed) with the following properties:

```properties
MONGODB_URI=mongodb://localhost:27017/blockhop

CLOUDINARY_CLOUD_NAME=YOUR_CLOUD_NAME
CLOUDINARY_API_KEY=YOUR_API_KEY
CLOUDINARY_API_SECRET=YOUR_API_SECRET
```

This file is imported by `application.yml` via `spring.config.import` and treated as a `.properties` file.

Then run with the `local` profile active:

```bash
./gradlew bootRun
```

---

## Running

```bash
# Start the server (default port 8080)
./gradlew bootRun
```

---

## API Overview

All endpoints are prefixed with `/` and require OAuth2 authentication unless noted.

### Levels

| Method | Path | Description | Auth |
|--------|------|-------------|------|
| `GET` | `/levels` | List all published levels | Public |
| `GET` | `/levels/my` | List levels created by authenticated user | Required |
| `POST` | `/levels` | Create a new level | Required |
| `GET` | `/levels/{id}` | Get level details | Public |
| `PATCH` | `/levels/{id}` | Update level metadata (unpublished only) | Required |
| `POST` | `/levels/{id}/publish` | Publish a level | Required (creator) |
| `POST` | `/levels/{id}/unpublish` | Unpublish a level | Required (creator) |
| `POST` | `/levels/{id}/thumbnail` | Upload level thumbnail | Required (creator) |
| `GET` | `/levels/{id}/play` | Get playable level data | Required |
| `POST` | `/levels/{id}/duplicate` | Duplicate a level | Required (creator) |

### World Layer (terrain tiles)

| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/levels/{id}/world-layer` | Get the world layer grid |
| `PATCH` | `/levels/{id}/world-layer/tile` | Place a terrain tile |
| `DELETE` | `/levels/{id}/world-layer/tile` | Remove a terrain tile |

### Object Layer (coins, enemies, etc.)

| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/levels/{id}/objects` | Get all objects in the level |
| `POST` | `/levels/{id}/objects` | Place an object |
| `DELETE` | `/levels/{id}/objects` | Remove an object |
| `PATCH` | `/levels/{id}/objects/{x}/{y}` | Update object properties |

### Attempts (play sessions)

| Method | Path | Description |
|--------|------|-------------|
| `POST` | `/levels/{levelId}/attempts` | Start a play attempt |
| `POST` | `/attempts/{attemptId}/complete` | Complete an attempt with stats |

### Users

| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/users/me` | Get authenticated user profile |
| `GET` | `/users/me/stats` | Get play/completion stats |

---

## Publishing Rules

A level can only be published when:
1. The creator has **completed the level** themselves (clears the clear condition).
2. A **thumbnail** has been uploaded.
3. The level is **not already published**.

Stats (`playersPlayed`, `clearRate`) are reset on each (re-)publish — only attempts recorded **after** the latest publish date are counted.

---

## Project Structure

```
src/main/java/ch/usi/inf/bsc/sa4/blockhop/
├── controller/         # REST controllers + DTOs
├── model/              # MongoDB document models
├── repository/         # Spring Data MongoDB repositories
├── service/            # Business logic
└── BlockhopApplication.java
```

## License
This project is licensed under the GNU General Public License v3.0 — see the [LICENSE](LICENSE) file for details.