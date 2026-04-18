#!/bin/bash
# ============================================
# Deploy / Redeploy Script
# Run from the project root on the EC2 instance
# Usage: chmod +x deploy/deploy.sh && ./deploy/deploy.sh
# ============================================

set -e

echo "=========================================="
echo "  StudentHub - Deploying Application"
echo "=========================================="

# Check .env file exists
if [ ! -f .env ]; then
    echo "ERROR: .env file not found!"
    echo "Create one from the example: cp .env.example .env"
    exit 1
fi

echo "[1/4] Pulling latest code..."
git pull origin main 2>/dev/null || echo "Skipping git pull (not a git repo or no remote)"

echo "[2/4] Stopping existing containers..."
docker compose down 2>/dev/null || true

echo "[3/4] Building and starting containers..."
docker compose up -d --build

echo "[4/4] Waiting for application to start..."
echo "Checking health status..."
for i in {1..30}; do
    if curl -s -o /dev/null -w "%{http_code}" http://localhost:8080/students | grep -q "200"; then
        echo ""
        echo "=========================================="
        echo "  Deployment Successful!"
        echo "=========================================="
        echo "  Application: http://localhost:8080"
        echo "  Logs: docker compose logs -f app"
        echo "=========================================="
        exit 0
    fi
    echo -n "."
    sleep 5
done

echo ""
echo "WARNING: Application may still be starting. Check logs:"
echo "  docker compose logs -f app"
