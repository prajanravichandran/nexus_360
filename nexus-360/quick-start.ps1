# NEXUS-360 Quick Start Script (PowerShell)
# This script helps you get started with the NEXUS-360 platform

Write-Host "==========================================" -ForegroundColor Cyan
Write-Host "NEXUS-360 Quick Start Script" -ForegroundColor Cyan
Write-Host "==========================================" -ForegroundColor Cyan
Write-Host ""

# Check if Docker is running
try {
    docker info | Out-Null
    Write-Host "✅ Docker is running" -ForegroundColor Green
} catch {
    Write-Host "❌ Docker is not running. Please start Docker and try again." -ForegroundColor Red
    exit 1
}

Write-Host ""

# Start infrastructure services
Write-Host "🚀 Starting infrastructure services..." -ForegroundColor Yellow
docker-compose up -d mysql kafka zookeeper redis neo4j

Write-Host "⏳ Waiting for services to be ready (30 seconds)..." -ForegroundColor Yellow
Start-Sleep -Seconds 30

# Check service health
Write-Host ""
Write-Host "📊 Checking service health..." -ForegroundColor Yellow
docker-compose ps

Write-Host ""
Write-Host "✅ Infrastructure services started!" -ForegroundColor Green
Write-Host ""
Write-Host "Next steps:" -ForegroundColor Cyan
Write-Host "1. Build backend services: cd backend; mvn clean install -DskipTests"
Write-Host "2. Start backend services individually or use: docker-compose up --build"
Write-Host "3. Start frontend: cd frontend/react-app; npm install; npm run dev"
Write-Host ""
Write-Host "📖 For detailed setup instructions, see SETUP.md" -ForegroundColor Cyan
