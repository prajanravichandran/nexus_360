#!/bin/bash

# NEXUS-360 Quick Start Script
# This script helps you get started with the NEXUS-360 platform

echo "=========================================="
echo "NEXUS-360 Quick Start Script"
echo "=========================================="
echo ""

# Check if Docker is running
if ! docker info > /dev/null 2>&1; then
    echo "❌ Docker is not running. Please start Docker and try again."
    exit 1
fi

echo "✅ Docker is running"
echo ""

# Start infrastructure services
echo "🚀 Starting infrastructure services..."
docker-compose up -d mysql kafka zookeeper redis neo4j

echo "⏳ Waiting for services to be ready (30 seconds)..."
sleep 30

# Check service health
echo ""
echo "📊 Checking service health..."
docker-compose ps

echo ""
echo "✅ Infrastructure services started!"
echo ""
echo "Next steps:"
echo "1. Build backend services: cd backend && mvn clean install -DskipTests"
echo "2. Start backend services individually or use: docker-compose up --build"
echo "3. Start frontend: cd frontend/react-app && npm install && npm run dev"
echo ""
echo "📖 For detailed setup instructions, see SETUP.md"
