#!/bin/sh

# Automated Build & Bootstrapper Script for Bill Keeper Cloud Environment
# Matches cloud orchestration requirements.

echo "======================================================"
echo "🛡️  BOOTSTRAPPING BILL KEEPER PRODUCTION BACKEND..."
echo "======================================================"

# Check if Docker is installed
if ! command -v docker >/dev/null 2>&1; then
    echo "❌ Error: Docker is not available in the command space."
    echo "Please download and install Docker: https://docs.docker.com/get-docker/"
    exit 1
fi

# Prepare Persistence Volumes
echo "📁 Instantiating local data synchronization folders..."
mkdir -p data

# Building and running container cluster
echo "⚙️  Triggering build pipeline and spawning daemon instances..."
docker compose up -d --build

# Confirming active logs and health states
echo "\n======================================================"
echo "🚀 CLUSTER CONFIGURED SUCCESSFULLY IN DAEMON MODE!"
echo "Service is listening at: http://localhost:5000"
echo "To view execution logs, run:"
echo "   docker compose logs -f"
echo "------------------------------------------------------"
echo "Running health-check verification..."
echo "======================================================"

sleep 2
curl -s http://localhost:5000/health || echo "⚠️  Warning: Server did not respond immediately, please watch docker logs."
