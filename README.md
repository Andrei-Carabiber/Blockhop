# BlockHop — Frontend

Vue 3 single-page application for the BlockHop platformer level editor and player.

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Framework | Vue 3 (Options API) |
| Build tool | Vite |
| State management | Pinia |
| Routing | Vue Router 4 |
| Game engine | Phaser 3 |
| Styling | Tailwind CSS |

---

## Prerequisites

- Node.js 18+
- npm
- Backend server running (see `../backend/README.md`)

---

## Setup

```bash
npm install
```

---

## Running

```bash
# Development server with hot-reload (default: http://localhost:5173)
npm run dev

# Production build
npm run build

# Preview production build
npm run preview
```

---

## Application Structure

```
src/
├── components/
│   ├── editor/         # Level editor canvas, toolbars, property panels
│   ├── creator/        # Creator dashboard components
│   ├── levels/         # Published level cards
│   └── levelPlayer/    # Phaser game scenes and event bus
├── views/
│   ├── HomeView.vue                  # Published levels browsing
│   ├── CreatorDashboardView.vue      # Level management dashboard
│   ├── LevelEditorView.vue           # Terrain & object editor
│   ├── LevelPlayerView.vue           # Playable level view
│   ├── LevelMetadataEditorView.vue   # Title/description/clear condition editor
│   └── AboutView.vue                 # Level details page
├── services/           # API client modules (REST calls to backend)
├── stores/             # Pinia stores (users, counter)
├── utils/              # Level translator (API format → Tiled JSON)
└── router/             # Vue Router configuration
```

---

## Key Features

### Level Editor
- **Terrain layer**: place/erase tiles from a tileset on a 256×14 grid. Tiles cannot be placed on top of existing objects.
- **Object layer**: place collectibles and enemies on empty tiles (cannot be placed on top of terrain tiles).
- **Play mode**: test the level directly from the editor — a "Back to Editor" button is shown during the test session.

### Creator Dashboard
- Create, edit, and manage your levels.
- The **Publish** button is only enabled once you have **completed the level yourself**.
- Unpublish a level to edit it and republish — stats reset automatically on each republish.

### Play Mode
- Tracks coins collected, enemies killed, boxes broken.
- Evaluates the clear condition in real time and emits a `ClearConditionCompleted` event when met.
- Records attempts via the backend API (start + complete).

### Published Levels
- Browse levels sorted by number of players or clear rate.
- Shows **N/A** for Clear Rate when a level has no recorded plays yet.

---

## Authentication

The app uses OAuth2 via the backend (GitHub). All routes except `/login` require authentication. The router guard in `src/router/index.js` redirects unauthenticated users to `/login` automatically.

---

## Environment

The Vite dev server proxies API calls to `http://localhost:8080` by default. See `vite.config.js` for proxy configuration.
