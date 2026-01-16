# NEXUS-360 Setup Guide

Complete setup instructions for the NEXUS-360 MSME Digital Trust Infrastructure platform.

## Prerequisites

- **Docker & Docker Compose** (for containerized deployment)
- **Java 17+** (for local Spring Boot development)
- **Maven 3.8+** (for building Spring Boot services)
- **Node.js 18+** (for frontend development)
- **Python 3.9+** (for AI Engine)
- **MySQL 8** (if running databases locally)
- **Kafka & Zookeeper** (if running locally)
- **Redis** (if running locally)
- **Neo4j** (if running locally)

## Quick Start with Docker Compose

### 1. Start Infrastructure Services

```bash
# Start MySQL, Kafka, Zookeeper, Redis, Neo4j
docker-compose up -d mysql kafka zookeeper redis neo4j

# Wait for services to be ready (30-60 seconds)
docker-compose ps
```

### 2. Build Backend Services

```bash
cd backend

# Build all services
mvn clean install -DskipTests

# Or build individual services
cd user-service && mvn clean install -DskipTests
cd ../trust-score-service && mvn clean install -DskipTests
# ... etc
```

### 3. Start All Services with Docker Compose

```bash
# From project root
docker-compose up --build
```

This will start all services:
- API Gateway (port 8080)
- User Service (port 8081)
- Trust Score Service (port 8082)
- Fraud Detection Service (port 8083)
- Subsidy Analyzer Service (port 8084)
- Graph Relationship Service (port 8085)
- AI Engine (port 8000)

### 4. Start Frontend

```bash
cd frontend/react-app
npm install
npm run dev
```

Frontend will be available at http://localhost:3000

## Manual Setup (Without Docker)

### 1. Start Infrastructure

#### MySQL
```bash
docker run -d \
  --name nexus-mysql \
  -e MYSQL_ROOT_PASSWORD=rootpassword \
  -e MYSQL_DATABASE=nexus360 \
  -e MYSQL_USER=nexususer \
  -e MYSQL_PASSWORD=nexuspass \
  -p 3306:3306 \
  mysql:8
```

#### Kafka & Zookeeper
```bash
# Start Zookeeper
docker run -d --name nexus-zookeeper -p 2181:2181 confluentinc/cp-zookeeper:latest

# Start Kafka
docker run -d --name nexus-kafka \
  -p 9092:9092 \
  -e KAFKA_BROKER_ID=1 \
  -e KAFKA_ZOOKEEPER_CONNECT=localhost:2181 \
  -e KAFKA_ADVERTISED_LISTENERS=PLAINTEXT://localhost:9092 \
  confluentinc/cp-kafka:latest
```

#### Redis
```bash
docker run -d --name nexus-redis -p 6379:6379 redis:7-alpine
```

#### Neo4j
```bash
docker run -d --name nexus-neo4j \
  -p 7474:7474 -p 7687:7687 \
  -e NEO4J_AUTH=neo4j/neo4jpassword \
  neo4j:5
```

### 2. Initialize Database

```bash
# Run initialization script
mysql -u nexususer -pnexuspass < backend/database/init.sql
```

### 3. Start Backend Services

Open multiple terminals and run each service:

```bash
# Terminal 1: API Gateway
cd backend/api-gateway
mvn spring-boot:run

# Terminal 2: User Service
cd backend/user-service
mvn spring-boot:run

# Terminal 3: Trust Score Service
cd backend/trust-score-service
mvn spring-boot:run

# Terminal 4: Fraud Detection Service
cd backend/fraud-detection-service
mvn spring-boot:run

# Terminal 5: Subsidy Analyzer Service
cd backend/subsidy-analyzer-service
mvn spring-boot:run

# Terminal 6: Graph Relationship Service
cd backend/graph-relationship-service
mvn spring-boot:run
```

### 4. Start AI Engine

```bash
cd ai-engine
pip install -r requirements.txt
uvicorn app:app --host 0.0.0.0 --port 8000
```

### 5. Start Frontend

```bash
cd frontend/react-app
npm install
npm start
```

## Testing the System

### 1. Register a New MSME

```bash
curl -X POST http://localhost:8080/api/users/register \
  -H "Content-Type: application/json" \
  -d '{
    "companyName": "GreenLeaf Textiles Pvt Ltd",
    "ownerName": "Ravi Sharma",
    "aadhaar": "1234-5678-9012",
    "pan": "ABCDE1234F",
    "gstin": "29ABCDE1234F1Z5",
    "email": "ravi@greenleaf.in",
    "phone": "9876543210",
    "password": "password123"
  }'
```

### 2. Login

```bash
curl -X POST http://localhost:8080/api/users/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "ravi@greenleaf.in",
    "password": "password123"
  }'
```

### 3. Get Trust Score

```bash
# Replace {msmeId} with actual MSME ID from registration
curl http://localhost:8080/api/trust/1
```

### 4. Check AI Engine

```bash
curl http://localhost:8000/predict/trust?msme_id=1
```

## Kafka Topics

The system uses the following Kafka topics:
- `msme-onboarded` - Published when MSME registers
- `fraud-check-done` - Published after fraud check
- `subsidy-analyzed` - Published after subsidy analysis
- `graph-risk-done` - Published after graph analysis
- `trust-score-ready` - Published when final score is ready

## Environment Variables

### Backend Services
- `SPRING_PROFILES_ACTIVE` - Set to `docker` for Docker deployment
- `SPRING_DATASOURCE_URL` - MySQL connection URL
- `KAFKA_BOOTSTRAP_SERVERS` - Kafka broker address
- `AI_ENGINE_URL` - AI Engine service URL

### AI Engine
- `PYTHONUNBUFFERED=1` - For Docker logging

## Troubleshooting

### Services not starting
- Check Docker containers are running: `docker ps`
- Check logs: `docker-compose logs [service-name]`
- Verify ports are not in use: `netstat -an | grep [port]`

### Database connection issues
- Verify MySQL is running: `docker ps | grep mysql`
- Check connection string in `application.yml`
- Verify database exists: `mysql -u nexususer -pnexuspass -e "SHOW DATABASES;"`

### Kafka connection issues
- Verify Kafka is running: `docker ps | grep kafka`
- Check Kafka logs: `docker logs nexus-kafka`
- Verify Zookeeper is running first

### Frontend not connecting to backend
- Verify API Gateway is running on port 8080
- Check CORS settings in API Gateway
- Verify proxy settings in `vite.config.js`

## Production Deployment

For production deployment:

1. **Use Kubernetes** instead of Docker Compose
2. **Configure proper secrets** for JWT and AES keys
3. **Set up monitoring** (Prometheus, Grafana)
4. **Configure load balancers** for services
5. **Use managed services** (RDS for MySQL, MSK for Kafka, ElastiCache for Redis)
6. **Enable SSL/TLS** for all services
7. **Set up CI/CD pipelines**
8. **Configure backup strategies** for databases

## Support

For issues or questions, contact the NEXUS-360 development team.
