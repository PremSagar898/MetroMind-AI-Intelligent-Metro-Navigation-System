# MetroMind AI — Intelligent Metro Navigation Platform

A full-stack enterprise-grade metro navigation system with ML-powered congestion prediction,
built on Java Spring Boot + React + Python Flask.

## Tech Stack
| Layer | Technology |
|---|---|
| Backend | Java 17 · Spring Boot 3.2 · Spring Security · JWT · Hibernate/JPA |
| Frontend | React 18 · Vite · Tailwind CSS · Framer Motion · Recharts |
| Database | MySQL 8 |
| ML Service | Python 3.11 · Flask · Scikit-learn · Random Forest |
| Deployment | Vercel (frontend) · Render (backend) · Railway (MySQL) |

## Project Structure
```
metromind-ai/
├── backend/          # Spring Boot API
│   └── src/main/java/com/metromind/
│       ├── model/          # JPA entities
│       ├── repository/     # Spring Data repos
│       ├── service/        # Business logic + Dijkstra
│       ├── controller/     # REST endpoints
│       ├── security/       # JWT filter + util
│       ├── config/         # Security, CORS, WebClient
│       ├── dto/            # Request/Response DTOs
│       └── exception/      # Global error handler
├── frontend/         # React SPA
│   └── src/
│       ├── pages/          # All pages
│       ├── components/     # Reusable components
│       ├── api/            # Axios + service calls
│       └── context/        # Auth context
└── ml-service/       # Python ML microservice
    ├── app.py              # Flask API
    ├── train_model.py      # Model training
    └── generate_dataset.py # Synthetic data
```

## Quick Start

### 1. MySQL
```sql
CREATE DATABASE metromind_db;
-- Run backend/src/main/resources/schema.sql
```

### 2. ML Service
```bash
cd ml-service
pip install -r requirements.txt
python generate_dataset.py
python train_model.py
python app.py          # Runs on port 5000
```

### 3. Backend
```bash
cd backend
# Edit src/main/resources/application.properties — set DB password
mvn spring-boot:run    # Runs on port 8080
```

### 4. Frontend
```bash
cd frontend
npm install
npm run dev            # Runs on port 5173
```

## API Summary
| Method | Endpoint | Auth | Description |
|---|---|---|---|
| POST | /api/auth/register | Public | Register user |
| POST | /api/auth/login | Public | Login + get JWT |
| GET  | /api/stations | Public | All stations |
| POST | /api/routes/search | Optional | Find optimal route |
| GET  | /api/user/trips | JWT | Travel history |
| GET  | /api/user/favorites | JWT | Saved routes |
| GET  | /api/admin/analytics | ADMIN | Dashboard stats |
| PUT  | /api/admin/stations/:id/delay | ADMIN | Set station delay |

## ML Predictions
- **Congestion**: Random Forest classifier (87% accuracy) — LOW/MEDIUM/HIGH per station per hour
- **Delay probability**: Random Forest regressor (MAE 0.067) — 0.0 to 1.0 score
- **Dijkstra weighting**: Congestion score multiplies edge weights so the algorithm avoids busy stations

## Test Credentials
- Admin: `admin@metromind.com` / `Admin@1234`

## Resume Points
- Designed and implemented a full-stack metro navigation platform (Java 17 · Spring Boot 3.2 · React 18)
- Built graph-based route optimization using Dijkstra's algorithm on a weighted adjacency-list model of the Hyderabad Metro (HMRL) network
- Integrated a Python Flask ML microservice with a Random Forest congestion classifier (87% accuracy) that dynamically adjusts Dijkstra edge weights for real-time route optimization
- Implemented JWT authentication with access/refresh token lifecycle, BCrypt password hashing, and role-based access control using Spring Security
- Deployed frontend on Vercel and backend on Render with a GitHub Actions CI/CD pipeline

## Interview Points
**Q: Why Dijkstra over BFS?**
A: BFS finds fewest hops; Dijkstra finds minimum-weight path. Our weights are time × congestion_factor, so Dijkstra correctly routes around congested stations even if it means taking more stops.

**Q: Why a separate Python service?**
A: Python is the canonical ML ecosystem (scikit-learn, pandas). Keeping it separate means we can retrain or replace models independently without touching the Java backend. Communication is REST HTTP.

**Q: How does the JWT system work?**
A: On login, we issue a short-lived access token (24h) and a long-lived refresh token (7d). The JwtAuthenticationFilter intercepts every request, validates the token signature and expiry, and sets the SecurityContext. Logout is client-side (clear tokens); statelessness means no server-side session storage.
