#!/bin/bash
# ================================================================
# deploy.sh — On-Premises Deployment Script
# Usage:
#   ./scripts/deploy.sh dev     — Docker Compose (dev)
#   ./scripts/deploy.sh prod    — Docker Compose (prod)
#   ./scripts/deploy.sh k8s     — Kubernetes (prod)
#   ./scripts/deploy.sh rollback — K8s rollback
# ================================================================
set -e

ENV=${1:-dev}
NAMESPACE=hotel-prod

echo ""
echo "🏨  OHMS Deployment Script"
echo "═══════════════════════════════════════════"
echo "  Environment : $ENV"
echo "  Date        : $(date)"
echo "═══════════════════════════════════════════"
echo ""

case "$ENV" in

  dev)
    echo "▶ Starting DEV environment (Docker Compose + on-prem MySQL)..."
    cp .env.example .env 2>/dev/null || true
    docker compose -f docker-compose.dev.yml up --build -d
    echo ""
    echo "✅ DEV environment started!"
    echo "  Frontend  : http://localhost:3000"
    echo "  Backend   : http://localhost:8080/api/v1"
    echo "  Swagger   : http://localhost:8080/api/v1/swagger-ui.html"
    echo "  Adminer   : http://localhost:8888"
    echo "  DB        : localhost:3306 (hotel_db)"
    ;;

  prod)
    echo "▶ Starting PROD environment (Docker Compose + on-prem MySQL)..."
    echo ""
    # Validate secrets directory
    if [ ! -d "./secrets" ]; then
      echo "❌ ./secrets/ directory not found. Create it and add secret files."
      echo "  Required: db_root_password.txt, db_user.txt, db_password.txt, jwt_secret.txt"
      exit 1
    fi
    docker compose -f docker-compose.prod.yml pull
    docker compose -f docker-compose.prod.yml up -d
    echo ""
    echo "✅ PROD environment started!"
    echo "  Application : https://hotel.yourdomain.com"
    ;;

  k8s)
    echo "▶ Deploying to Kubernetes (on-prem)..."
    echo ""

    # Apply manifests in order
    echo "  [1/5] Namespace..."
    kubectl apply -f k8s/00-namespace.yaml

    echo "  [2/5] Secrets & ConfigMap..."
    kubectl apply -f k8s/01-secrets-configmap.yaml

    echo "  [3/5] MySQL StatefulSet..."
    kubectl apply -f k8s/02-mysql.yaml
    echo "  Waiting for MySQL to be ready..."
    kubectl rollout status statefulset/hotel-mysql -n $NAMESPACE --timeout=300s

    echo "  [4/5] Backend Deployment..."
    kubectl apply -f k8s/03-backend.yaml
    kubectl rollout status deployment/hotel-backend -n $NAMESPACE --timeout=300s

    echo "  [5/5] Frontend + Ingress..."
    kubectl apply -f k8s/04-frontend-ingress.yaml
    kubectl rollout status deployment/hotel-frontend -n $NAMESPACE --timeout=120s

    echo ""
    echo "✅ Kubernetes deployment complete!"
    kubectl get all -n $NAMESPACE
    ;;

  rollback)
    echo "🔄 Rolling back Kubernetes deployments..."
    kubectl rollout undo deployment/hotel-backend  -n $NAMESPACE
    kubectl rollout undo deployment/hotel-frontend -n $NAMESPACE
    echo "✅ Rollback complete."
    kubectl get pods -n $NAMESPACE
    ;;

  logs)
    echo "📋 Showing backend logs..."
    kubectl logs -f deployment/hotel-backend -n $NAMESPACE --tail=100
    ;;

  status)
    echo "📊 Cluster status..."
    kubectl get all -n $NAMESPACE
    echo ""
    echo "📊 HPA status..."
    kubectl get hpa -n $NAMESPACE
    ;;

  down)
    echo "⏹  Stopping Docker Compose..."
    docker compose -f docker-compose.dev.yml down
    ;;

  *)
    echo "Usage: $0 {dev|prod|k8s|rollback|logs|status|down}"
    exit 1
    ;;
esac
