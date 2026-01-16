# NEXUS-360: AI-Driven MSME Digital Trust Infrastructure

A national-scale microservices platform that generates Digital Trust Scores for MSMEs (Micro, Small, and Medium Enterprises) to prevent fraud, subsidy leakage, and credit risk.

## 🏗️ Architecture

```
┌─────────────┐
│   React     │
│  Frontend   │
└──────┬──────┘
       │
┌──────▼──────────────────┐
│  API Gateway            │
│  (Spring Cloud Gateway) │
└──────┬──────────────────┘
       │
   ┌───┴───┬──────────┬──────────┬──────────┬──────────┐
   │       │          │          │          │          │
┌──▼──┐ ┌──▼──┐  ┌───▼───┐  ┌───▼───┐  ┌───▼───┐  ┌───▼───┐
│User │ │Trust│  │ Fraud │  │Subsidy│  │ Graph │  │  AI   │
│Svc  │ │Score│  │Detect │  │Analyze│  │Relat. │  │Engine │
└──┬──┘ └──┬──┘  └───┬───┘  └───┬───┘  └───┬───┘  └───┬───┘
   │       │          │          │          │          │
   └───────┴──────────┴──────────┴──────────┴──────────┘
                    │
         ┌──────────┴──────────┐
         │   Apache Kafka      │
         └──────────┬──────────┘
                    │
    ┌───────────────┼───────────────┐
    │               │               │
┌───▼───┐      ┌───▼───┐      ┌───▼───┐
│ MySQL │      │ Neo4j │      │ Redis │
└───────┘      └───────┘      └───────┘
```

## 🚀 Tech Stack

- **Frontend**: React 18 + Tailwind CSS
- **Backend**: Spring Boot 3.x (Microservices)
- **API Gateway**: Spring Cloud Gateway
- **Event Streaming**: Apache Kafka + Zookeeper
- **Databases**: MySQL 8, Neo4j, Redis
- **AI/ML**: Python FastAPI (XGBoost, BERT, Isolation Forest, Graph ML)
- **Security**: JWT Authentication + AES-256 Encryption
- **Containerization**: Docker Compose

## 📦 Services

1. **user-service**: User registration, authentication, KYC verification
2. **trust-score-service**: Core scoring engine, calculates final Trust Score
3. **fraud-detection-service**: Flags suspicious financial activities
4. **subsidy-analyzer-service**: Analyzes subsidy claims using Isolation Forest
5. **graph-relationship-service**: Detects shell companies, circular trading via Neo4j
6. **ai-engine**: ML model predictions (XGBoost, BERT, Isolation Forest, Graph ML)

## 🧮 Trust Score Formula

```
TrustScore = 
  0.30 * FinancialHealth + 
  0.20 * OnlineReputation + 
  0.15 * ComplianceScore + 
  0.15 * RelationshipRisk + 
  0.10 * GeoActivity + 
  0.10 * StabilityIndex
```

## 🛠️ Setup Instructions

### Prerequisites
- Docker & Docker Compose
- Java 17+
- Node.js 18+
- Python 3.9+
- Maven 3.8+

### Quick Start

1. **Clone and navigate to project**
   ```bash
   cd nexus-360
   ```

2. **Start infrastructure services**
   ```bash
   docker-compose up -d mysql kafka zookeeper redis neo4j
   ```

3. **Build Spring Boot services**
   ```bash
   cd backend
   mvn clean install -DskipTests
   ```

4. **Start Spring Boot services** (in separate terminals)
   ```bash
   # Terminal 1: API Gateway
   cd api-gateway && mvn spring-boot:run
   
   # Terminal 2: User Service
   cd user-service && mvn spring-boot:run
   
   # Terminal 3: Trust Score Service
   cd trust-score-service && mvn spring-boot:run
   
   # Terminal 4: Fraud Detection Service
   cd fraud-detection-service && mvn spring-boot:run
   
   # Terminal 5: Subsidy Analyzer Service
   cd subsidy-analyzer-service && mvn spring-boot:run
   
   # Terminal 6: Graph Relationship Service
   cd graph-relationship-service && mvn spring-boot:run
   ```

5. **Start AI Engine**
   ```bash
   cd ai-engine
   pip install -r requirements.txt
   uvicorn app:app --host 0.0.0.0 --port 8000
   ```

6. **Start Frontend**
   ```bash
   cd frontend/react-app
   npm install
   npm start
   ```

### Docker Compose (All Services)

Alternatively, start all services with Docker Compose:
```bash
docker-compose up --build
```

## 📡 API Endpoints

### API Gateway (Port 8080)
- `POST /api/auth/register` - Register new MSME
- `POST /api/auth/login` - User login
- `GET /api/trust/{msmeId}` - Get trust score
- `GET /api/users/{id}` - Get user details

### User Service (Port 8081)
- `POST /api/users/register` - Register MSME
- `POST /api/users/kyc/verify` - Verify KYC documents
- `GET /api/users/{id}` - Get user by ID

### Trust Score Service (Port 8082)
- `GET /api/trust/{msmeId}` - Get trust score
- `POST /api/trust/calculate/{msmeId}` - Trigger score calculation

## 🔐 Security

- JWT tokens for authentication
- AES-256 encryption for sensitive KYC data (Aadhaar, PAN)
- Role-based access control (MSME, BANK, ADMIN)
- API Gateway handles authentication

## 📊 Kafka Topics

- `msme-onboarded` - Published when MSME is registered
- `fraud-check-done` - Published after fraud check
- `subsidy-analyzed` - Published after subsidy analysis
- `graph-risk-done` - Published after graph analysis
- `trust-score-ready` - Published when final score is ready

## 🧪 Sample Data

```json
{
  "company_name": "GreenLeaf Textiles Pvt Ltd",
  "owner_name": "Ravi Sharma",
  "aadhaar": "XXXX-XXXX-1234",
  "pan": "ABCDE1234F",
  "gstin": "29ABCDE1234F1Z5",
  "email": "ravi@greenleaf.in",
  "phone": "9876543210"
}
```

## 📝 License

Proprietary - TCS Internal Project

## 👥 Team

Principal Software Architect - TCS
