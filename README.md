# 🛴 Scooter Backend — Scooter Sharing & Delivery Platform API

A production-style **Spring Boot 3** backend for a scooter-sharing service: scooter fleet management, ride lifecycle, driver orders, **real-time location tracking (Redis Pub/Sub + WebSocket/STOMP)**, an admin dashboard, and an **AI assistant (Spring AI + OpenAI function calling)** that finds the nearest available scooter.

Fully containerized — the whole stack (API + PostgreSQL + Redis) starts with a single `docker compose up`.

---

## ✨ Features

- **JWT authentication** — register, login, refresh token, logout with Redis token blacklist
- **Role-based access control** — `ADMIN`, `OPERATOR`, `DRIVER`, `USER`
- **Scooter management** — CRUD, status (`ACTIVE / INACTIVE / CHARGING / BROKEN`), battery level, price per km, soft delete
- **Ride lifecycle** — start, finish, cancel, ride history, distance & duration estimation (Haversine formula)
- **Driver & order flow** — online/offline presence, available orders, accept / complete, operator cancellation
- **Real-time tracking** — scooter and driver locations broadcast over WebSocket (STOMP), scaled with Redis Pub/Sub
- **Nearest scooter search** — native SQL geo-distance query sorted by distance
- **Admin dashboard** — live counts, weekly ride statistics, online drivers, user & scooter management
- **AI assistant** — natural-language chat (Uzbek) powered by Spring AI; uses OpenAI *function calling* to query the database for the nearest scooter
- **Scheduled cleanup** — nightly job removes stale location data
- **OpenAPI / Swagger UI** documentation
- **Demo accounts** seeded automatically on startup

## 🧰 Tech Stack

| Layer | Technology |
|---|---|
| Language / Framework | Java 17, Spring Boot 3.3 |
| Security | Spring Security, JWT (jjwt), BCrypt |
| Persistence | Spring Data JPA, Hibernate, PostgreSQL 15 |
| Cache / Messaging | Redis 7 (Pub/Sub, token blacklist) |
| Real-time | Spring WebSocket, STOMP |
| AI | Spring AI (OpenAI `gpt-4o-mini`, function calling) |
| Docs | springdoc-openapi (Swagger UI) |
| DevOps | Docker (multi-stage build), Docker Compose |

## 🏗 Architecture

```
Client (Web / Mobile)
   │  REST + JWT            WebSocket (/ws, STOMP /topic/**)
   ▼                               ▲
┌──────────────────────────────────┴──────┐
│        Spring Boot API (scooter-app)    │
│ Controllers → Services → Repositories   │
│ Security (JWT filter)   Spring AI tools │
└──────┬───────────────────┬──────────────┘
       │                   │ Pub/Sub, blacklist
       ▼                   ▼
  PostgreSQL 15         Redis 7          OpenAI API
```

## 🚀 Quick Start (Docker)

```bash
git clone https://github.com/Qoxxoraliyev/scooter-backend.git
cd scooter-backend
# optional: enable the AI assistant
echo "OPENAI_API_KEY=sk-..." > .env
docker compose up -d --build
```

- API: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui/index.html

### 🔑 Demo accounts

| Role | Phone | Password |
|---|---|---|
| Admin | `+998900000001` | `admin123` |
| User | `+998900000002` | `user123` |

Login via `POST /api/auth/login`, then click **Authorize** in Swagger and paste the `accessToken`.

## 📡 Main API Endpoints

| Area | Endpoints |
|---|---|
| Auth | `POST /api/auth/register`, `/login`, `/refresh`, `/logout` |
| Scooters | `GET /api/scooters`, `GET /api/scooters/nearest`, `PATCH /api/scooters/{id}/status`, `DELETE /api/scooters/{id}` |
| Rides | `POST /api/rides/start`, `/finish`, `/cancel/{id}`, `/calculate`, `GET /api/rides/all` |
| Driver | `POST /api/driver/{id}/online`, `/offline`, `POST /api/driver/location` |
| Driver orders | `GET /api/driver/orders/available`, `POST /api/driver/orders/{id}/accept`, `/complete` |
| Admin | `GET /api/admin/dashboard`, `/statistics/weekly-rides`, `/drivers/online`, `/users`, `/scooters/locations` |
| AI | `POST /api/v1/ai/chat` — `{"message": "..."}` |

### WebSocket topics
Connect to `/ws` (STOMP) and subscribe to `/topic/scooters/location`, `/topic/rides/{id}`, driver location and order topics.

## ⚙️ Configuration

| Variable | Description | Default |
|---|---|---|
| `JWT_SECRET`, `JWT_EXPIRATION` | JWT signing key and lifetime (ms) | set in compose |
| `OPENAI_API_KEY` | Enables the AI assistant | `not-set` |
| `OPENAI_MODEL` | OpenAI chat model | `gpt-4o-mini` |
| `DEMO_ENABLED` | Seed demo accounts | `true` |

## 👤 Author

**Muhammadali Qoxxoraliyev** — Java Backend Developer
GitHub: [@Qoxxoraliyev](https://github.com/Qoxxoraliyev)
