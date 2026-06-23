# Blockhop

A platformer game developed during my 4th-semester university project with classmates. The project utilizes Spring Boot and MongoDB to manage the backend, and Vue.js for the frontend. Everything is containerized with Docker, uses Nginx as a reverse proxy, and is equipped with a GitLab CI/CD pipeline.

---

## About the Game

Blockhop is a community-driven platformer game where users can create, share, and play levels[cite: 1]. Players control an alien character navigating through various environments to complete objectives[cite: 1]. The platform is highly competitive, allowing gamers to challenge themselves by trying to solve the hardest levels designed by other users in the system[cite: 1].

---

## Core Features

*   **Edu-ID Authentication:** Secure login integration using SWITCH Edu-Id credentials via OAuth2 and OpenID protocols[cite: 1].
*   **Player Hub:** Users can browse a catalogue of available levels published by other creators[cite: 1].
*   **Level Sorting:** The platform sorts playable levels by popularity or clear rate[cite: 1].
*   **Personal Dashboard:** Users have a profile page tracking their played levels, successful completions, and created levels[cite: 1].
*   **Level Editor:** Creators can build new levels from scratch or clone and modify their existing unpublished levels[cite: 1].
*   **Custom Clear Conditions:** Creators can set specific rules to open the exit door, such as destroying a set number of boxes, collecting a specific coin value, or defeating certain enemies[cite: 1].

---

## Game Mechanics & Engine

*   **Grid-Based Worlds:** Every level is a self-contained space fixed at 14 tiles high and 256 tiles long[cite: 1].
*   **Layered Architecture:** The game engine renders levels using a JSON format separated into a World Layer for terrain and an Object Layer for interactive elements[cite: 1].
*   **Tile System:** Visual elements are mapped using unique integer IDs from a standardized tileset[cite: 1].
*   **Interactive Environments:** Levels feature ground blocks, decorative items, destructible boxes, and collectible coins of varying values[cite: 1].
*   **Dynamic Enemies:** Players encounter different enemies, including slimes that can be defeated by jumping on them, and snails that hide inside throwable shells[cite: 1].

---

## Tech Stack Summary

*   **Frontend:** Vue.js
*   **Backend:** Java / Spring Boot
*   **Database:** MongoDB
*   **Infrastructure:** Docker, Nginx, GitLab CI/CD
*   **Authentication:** Spring Security (OAuth2/OpenID)[cite: 1]