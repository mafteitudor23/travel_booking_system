# Travel Booking System

A full-stack trip booking and reservation platform featuring a Python backend with two separate client applications — a React web app and a JavaFX desktop app — both consuming the same REST API in real time via WebSockets.

## Overview

The system lets a travel agency manage trips (attraction, transport company, departure time, price, available seats) and allows customers to search trips and book reservations. Any change made from either client (web or desktop) is instantly reflected on the other through a WebSocket broadcast — no manual refresh needed.

## Architecture

```
                ┌──────────────────┐
                │   PostgreSQL DB   │
                └─────────▲────────┘
                           │ SQLAlchemy ORM
                ┌──────────────────┐
                │  FastAPI Backend │  ── REST API + WebSocket
                └───▲──────────▲───┘
                    │          │
        ┌───────────┘          └───────────┐
┌───────────────┐                  ┌─────────────────┐
│  React Web App │                  │ JavaFX Desktop  │
└───────────────┘                  └─────────────────┘
```

The backend follows a layered architecture:
- **Models** — SQLAlchemy ORM entities (`Trip`, `Reservation`, `User`)
- **Repositories** — encapsulate all database access and queries
- **REST API** (FastAPI) — exposes CRUD endpoints for trips and reservations
- **WebSocket manager** — broadcasts a `TRIPS_UPDATED` event to all connected clients whenever data changes, so both frontends stay in sync live

## Features

- Browse all available trips
- Search trips by attraction name and departure time window
- Book a reservation, with automatic seat availability validation
- Create, update, and delete trips (admin/agency side)
- Real-time updates across all connected clients via WebSockets
- Two independent frontends sharing one backend:
  - **Web app** (React + Vite)
  - **Desktop app** (JavaFX)

## Tech Stack

| Layer | Technology |
|---|---|
| Backend API | FastAPI, Uvicorn |
| Database / ORM | PostgreSQL, SQLAlchemy |
| Real-time updates | WebSockets |
| Web frontend | React, Vite |
| Desktop frontend | JavaFX (Gradle) |

## Project Structure

```
travel_system/
├── backend/
│   ├── models/             — SQLAlchemy entities (Trip, Reservation, User)
│   ├── repositories/       — DB access layer
│   ├── server/             — server entry point
│   ├── rest_api.py         — FastAPI app, REST + WebSocket endpoints
│   ├── orm_session.py      — SQLAlchemy engine & session factory
│   ├── database.py         — raw DB connection helper
│   └── config.properties   — DB connection config (not committed)
├── frontend-web/            — React web client (Vite)
│   └── src/
│       ├── components/      — UI panels (search, booking, trip table, etc.)
│       └── service/          — API calls to the backend
└── frontend/javafx-simple/  — JavaFX desktop client (Gradle project)
    └── src/main/java/com/travelagency/
        ├── model/            — Trip, Reservation
        ├── network/          — connection to backend
        ├── service/           — client-side trip service
        └── ui/                 — desktop UI windows
```

## Setup & Running

### Prerequisites
- Python 3.10+
- PostgreSQL (running locally or remotely)
- Node.js 18+ (for the React app)
- Java 17+ and Gradle (for the desktop app — uses the included `gradlew` wrapper, no separate Gradle install needed)

### 1. Database

Create a PostgreSQL database, then create `backend/config.properties` with:

```
db_url=postgresql://USER:PASSWORD@localhost:5432/travel_db
```

Tables are created automatically on first run via SQLAlchemy (`Base.metadata.create_all`).

### 2. Backend (FastAPI)

```bash
pip install -r requirements.txt
cd backend
uvicorn rest_api:app --reload --port 8080
```

The API will be available at `http://localhost:8080`, with interactive docs at `http://localhost:8080/docs`.

### 3. Web frontend (React)

```bash
cd frontend-web
npm install
npm run dev
```

Open the URL Vite prints (typically `http://localhost:5173`).

### 4. Desktop frontend (JavaFX)

```bash
cd frontend/javafx-simple
./gradlew run        # Windows: gradlew.bat run
```

Both clients connect to the same backend at `http://localhost:8080` and `ws://localhost:8080/ws`, so you can run them simultaneously and watch changes sync live between the web app and the desktop app.
