# 🏨 Online Hotel Management System (OHMS)

Full-stack hotel management system with **Java Spring Boot** REST API, **React.js** frontend, **on-premises MySQL** database — containerized with **Docker** and orchestrated with **Kubernetes**.

---

## Tech Stack

| Layer       | Technology                        |
|-------------|-----------------------------------|
| Backend     | Java 17 · Spring Boot 3.x         |
| Frontend    | React.js 18.x                     |
| Database    | MySQL 8.0 (on-premises)           |
| Auth        | JWT (Spring Security)             |
| Container   | Docker 24.x                       |
| Orchestration | Kubernetes 1.28+                |
| CI/CD       | GitHub Actions                    |
| Migrations  | Flyway                            |
| Docs        | Swagger / OpenAPI 3.0             |

---

## Project Structure

```
ohms/
├── hotel-backend/              # Spring Boot REST API
│   ├── src/main/java/com/hotel/
│   │   ├── controller/         # REST controllers
│   │   ├── service/            # Business logic
│   │   ├── repository/         # JPA repositories
│   │   ├── model/              # JPA entities
│   │   ├── dto/                # Request/Response DTOs
│   │   ├── security/           # JWT + Spring Security
│   │   └── exception/          # Global exception handler
│   ├── src/main/resources/
│   │   ├── application.yml     # Multi-profile config
│   │   └── db/migration/       # Flyway SQL scripts
│   └── Dockerfile              # Multi-stage build
│
├── hotel-frontend/             # React.js SPA
│   ├── src/
│   │   ├── pages/              # Route-level pages
│   │   ├── components/         # Reusable UI components
│   │   ├── services/api.js     # Axios API client
│   │   └── store/index.js      # Redux state management
│   ├── nginx.conf              # Nginx config for SPA
│   └── Dockerfile              # Multi-stage build
│
├── k8s/                        # Kubernetes manifests
│   ├── 00-namespace.yaml
│   ├── 01-secrets-configmap.yaml
│   ├── 02-mysql.yaml           # On-prem MySQL StatefulSet
│   ├── 03-backend.yaml         # Deployment + HPA + PDB
│   └── 04-frontend-ingress.yaml
│
├── docker-compose.dev.yml      # Dev environment
├── docker-compose.prod.yml     # Prod (on-prem)
├── .github/workflows/deploy.yml # CI/CD pipeline
└── scripts/deploy.sh           # Master deployment script
```

---

## Quick Start — Development

### Prerequisites
- Docker Desktop (v24+)
- Docker Compose v2

```bash
# 1. Clone the repo
git clone https://github.com/yourorg/ohms.git && cd ohms

# 2. Copy environment file
cp .env.example .env

# 3. Start all services (MySQL + Backend + Frontend)
docker compose -f docker-compose.dev.yml up --build

# Or use the deploy script
./scripts/deploy.sh dev
```

### Access (DEV)
| Service    | URL                                          |
|------------|----------------------------------------------|
| Frontend   | http://localhost:3000                        |
| Backend    | http://localhost:8080/api/v1                 |
| Swagger    | http://localhost:8080/api/v1/swagger-ui.html |
| DB Admin   | http://localhost:8888 (Adminer)              |

### Default Login
| Role         | Email                 | Password   |
|--------------|-----------------------|------------|
| Admin        | admin@hotel.com       | Admin@123  |
| Receptionist | reception@hotel.com   | Staff@123  |

---

## Production — Docker Compose (On-Prem)

```bash
# Create secrets directory
mkdir -p secrets
echo "SecureRootPass123" > secrets/db_root_password.txt
echo "hoteluser"         > secrets/db_user.txt
echo "SecurePass456"     > secrets/db_password.txt
echo "super-secret-jwt-key-256-bits" > secrets/jwt_secret.txt
echo "mail@hotel.com"   > secrets/mail_username.txt
echo "mailpass"         > secrets/mail_password.txt

# Build images
docker build -t hotel/hotel-backend:latest  ./hotel-backend
docker build -t hotel/hotel-frontend:latest ./hotel-frontend

# Start production
./scripts/deploy.sh prod
```

---

## Production — Kubernetes (On-Prem)

```bash
# Prerequisites: kubectl configured, ingress-nginx installed

# 1. Install Nginx Ingress Controller (bare-metal/on-prem)
kubectl apply -f https://raw.githubusercontent.com/kubernetes/ingress-nginx/controller-v1.9.4/deploy/static/provider/baremetal/deploy.yaml

# 2. Create Kubernetes secrets
kubectl create secret generic hotel-secrets \
  --from-literal=DB_URL="jdbc:mysql://hotel-mysql-svc:3306/hotel_db?useSSL=false&serverTimezone=UTC" \
  --from-literal=DB_USERNAME="hoteluser" \
  --from-literal=DB_PASSWORD="SecurePass456" \
  --from-literal=DB_ROOT_PASSWORD="SecureRoot123" \
  --from-literal=JWT_SECRET="your-256-bit-secret-key" \
  --from-literal=MAIL_USERNAME="mail@hotel.com" \
  --from-literal=MAIL_PASSWORD="mailpassword" \
  -n hotel-prod

# 3. (Optional) TLS cert for your domain
kubectl create secret tls hotel-tls-cert \
  --cert=tls.crt --key=tls.key -n hotel-prod

# 4. Deploy everything
./scripts/deploy.sh k8s
```

### Useful Commands
```bash
./scripts/deploy.sh status    # Show all K8s resources
./scripts/deploy.sh logs      # Tail backend logs
./scripts/deploy.sh rollback  # Rollback last deployment

kubectl get pods -n hotel-prod
kubectl top pods -n hotel-prod
kubectl get hpa  -n hotel-prod
```

---

## API Documentation

Swagger UI auto-generates from code at:
`http://localhost:8080/api/v1/swagger-ui.html`

Key endpoints:
- `POST /auth/login` — Login
- `POST /auth/register` — Register guest
- `GET  /rooms/available?checkInDate=&checkOutDate=&guests=` — Search rooms
- `POST /bookings` — Create booking
- `PATCH /bookings/{id}/checkin` — Check in
- `PATCH /bookings/{id}/checkout` — Check out + generate invoice
- `GET  /dashboard` — Admin stats

---

## CI/CD

Push to `main` → GitHub Actions:
1. ✅ Run tests (unit + integration with MySQL service)
2. 🐳 Build & push Docker images (SHA tags)
3. 🔒 Trivy security scan (block on CRITICAL CVEs)
4. 🚀 Rolling deploy to Kubernetes
5. 🩺 Smoke test → auto-rollback on failure
