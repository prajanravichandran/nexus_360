# NEXUS-360 Architecture Documentation

## System Overview

NEXUS-360 is a microservices-based platform that generates Digital Trust Scores for MSMEs using AI/ML models. The system is designed for national-scale deployment with high availability and scalability.

## Architecture Diagram

```
┌─────────────────────────────────────────────────────────────┐
│                        Frontend Layer                        │
│                    React + Tailwind CSS                      │
│                      (Port 3000)                             │
└───────────────────────┬─────────────────────────────────────┘
                        │
┌───────────────────────▼─────────────────────────────────────┐
│                    API Gateway                              │
│              Spring Cloud Gateway                           │
│                    (Port 8080)                             │
└───────┬───────────┬───────────┬───────────┬───────────────┘
        │           │           │           │
┌───────▼───┐ ┌─────▼────┐ ┌───▼────┐ ┌────▼────┐
│   User   │ │  Trust   │ │ Fraud  │ │ Subsidy │
│ Service  │ │  Score   │ │Detection│ │Analyzer │
│ (8081)   │ │ (8082)   │ │ (8083)  │ │ (8084)  │
└─────┬────┘ └────┬─────┘ └────┬───┘ └────┬────┘
      │           │            │          │
      └───────────┴────────────┴──────────┘
                    │
        ┌───────────┴───────────┐
        │    Apache Kafka        │
        │   Event Streaming      │
        └───────────┬───────────┘
                    │
    ┌───────────────┼───────────────┐
    │               │               │
┌───▼───┐      ┌───▼───┐      ┌───▼───┐
│ MySQL │      │ Neo4j │      │ Redis │
│ (3306)│      │(7687) │      │(6379) │
└───────┘      └───────┘      └───────┘
                    │
            ┌───────▼───────┐
            │  AI Engine    │
            │  Python FastAPI│
            │   (Port 8000) │
            └───────────────┘
```

## Microservices

### 1. API Gateway
- **Technology**: Spring Cloud Gateway
- **Port**: 8080
- **Responsibilities**:
  - Route requests to appropriate services
  - CORS handling
  - Rate limiting
  - Request/Response transformation

### 2. User Service
- **Technology**: Spring Boot 3.2
- **Port**: 8081
- **Database**: MySQL
- **Responsibilities**:
  - User registration and authentication
  - KYC verification (Aadhaar, PAN, GST)
  - AES-256 encryption for sensitive data
  - JWT token generation
  - Publishes `MSME_ONBOARDED` event

### 3. Trust Score Service
- **Technology**: Spring Boot 3.2
- **Port**: 8082
- **Databases**: MySQL, Redis (caching)
- **Responsibilities**:
  - Consumes `MSME_ONBOARDED` event
  - Calls AI Engine for predictions
  - Calculates final Trust Score using weighted formula
  - Caches scores in Redis
  - Publishes `TRUST_SCORE_READY` event

### 4. Fraud Detection Service
- **Technology**: Spring Boot 3.2
- **Port**: 8083
- **Responsibilities**:
  - Consumes `MSME_ONBOARDED` event
  - Analyzes transaction patterns
  - Flags suspicious activities
  - Publishes `FRAUD_CHECK_DONE` event

### 5. Subsidy Analyzer Service
- **Technology**: Spring Boot 3.2
- **Port**: 8084
- **Responsibilities**:
  - Consumes `MSME_ONBOARDED` event
  - Calls AI Engine for Isolation Forest analysis
  - Detects subsidy claim anomalies
  - Publishes `SUBSIDY_ANALYZED` event

### 6. Graph Relationship Service
- **Technology**: Spring Boot 3.2
- **Port**: 8085
- **Database**: Neo4j
- **Responsibilities**:
  - Consumes `MSME_ONBOARDED` event
  - Builds graph relationships
  - Detects shell companies, circular trading, shared directors
  - Uses Graph ML algorithms
  - Publishes `GRAPH_RISK_DONE` event

### 7. AI Engine
- **Technology**: Python FastAPI
- **Port**: 8000
- **ML Models**:
  - **XGBoost**: Financial Health / Credit Risk Prediction
  - **BERT**: NLP sentiment analysis and website reputation
  - **Isolation Forest**: Subsidy anomaly detection
  - **Graph ML**: Relationship risk embeddings (Node2Vec, PageRank)
- **Responsibilities**:
  - Hosts trained ML models
  - Provides prediction endpoints
  - Returns normalized scores (0-1)

## Data Flow

### MSME Registration Flow

1. User registers via Frontend → API Gateway → User Service
2. User Service:
   - Validates input
   - Encrypts Aadhaar (AES-256)
   - Hashes password (BCrypt)
   - Saves to MySQL
   - Publishes `MSME_ONBOARDED` event to Kafka

3. Multiple services consume `MSME_ONBOARDED`:
   - **Trust Score Service**: Triggers score calculation
   - **Fraud Detection Service**: Performs fraud check
   - **Subsidy Analyzer Service**: Analyzes subsidy claims
   - **Graph Relationship Service**: Builds graph relationships

4. Trust Score Service:
   - Calls AI Engine for predictions
   - Calculates weighted final score
   - Saves to MySQL
   - Caches in Redis
   - Publishes `TRUST_SCORE_READY` event

### Trust Score Calculation

```
TrustScore = 
  0.30 × FinancialHealth + 
  0.20 × OnlineReputation + 
  0.15 × ComplianceScore + 
  0.15 × RelationshipRisk + 
  0.10 × GeoActivity + 
  0.10 × StabilityIndex
```

## Database Schemas

### MySQL Tables

#### msme_user
- `id` (BIGINT, PK)
- `company_name` (VARCHAR)
- `owner_name` (VARCHAR)
- `aadhaar_encrypted` (TEXT) - AES-256 encrypted
- `pan` (VARCHAR, UNIQUE)
- `gstin` (VARCHAR, UNIQUE)
- `email` (VARCHAR, UNIQUE)
- `phone` (VARCHAR)
- `role` (ENUM: MSME, BANK, ADMIN)
- `status` (ENUM: PENDING, VERIFIED, REJECTED, SUSPENDED)
- `password` (VARCHAR) - BCrypt hashed
- `created_at`, `updated_at` (TIMESTAMP)

#### trust_score
- `id` (BIGINT, PK)
- `msme_id` (BIGINT, FK, UNIQUE)
- `financial_health` (DECIMAL(5,2))
- `online_reputation` (DECIMAL(5,2))
- `compliance_score` (DECIMAL(5,2))
- `relationship_risk` (DECIMAL(5,2))
- `geo_activity` (DECIMAL(5,2))
- `stability_index` (DECIMAL(5,2))
- `final_score` (DECIMAL(5,2))
- `calculated_at` (TIMESTAMP)
- `status` (VARCHAR)

### Neo4j Graph

#### Nodes
- **Company**: `{msmeId, companyName, pan, gstin}`
- **Person**: `{name, aadhaar}`
- **Vendor**: `{vendorId, name}`
- **Account**: `{accountNumber, bankName}`

#### Relationships
- `OWNS`: Person → Company
- `DIRECTOR_OF`: Person → Company
- `SUPPLIES_TO`: Company → Company
- `TRANSFERS_FUNDS_TO`: Company → Company

## Security

### Authentication & Authorization
- **JWT Tokens**: Stateless authentication
- **Role-Based Access Control**: MSME, BANK, ADMIN roles
- **Password Hashing**: BCrypt with salt

### Data Encryption
- **AES-256**: For sensitive KYC data (Aadhaar)
- **TLS/SSL**: For data in transit (production)

### API Security
- **API Gateway**: Single entry point
- **Rate Limiting**: Prevents abuse
- **CORS**: Configured for frontend
- **Input Validation**: All endpoints validated

## Event-Driven Architecture

### Kafka Topics

1. **msme-onboarded**
   - Published by: User Service
   - Consumed by: Trust Score, Fraud Detection, Subsidy Analyzer, Graph Relationship Services

2. **fraud-check-done**
   - Published by: Fraud Detection Service
   - Contains: Risk level, suspicious flags

3. **subsidy-analyzed**
   - Published by: Subsidy Analyzer Service
   - Contains: Anomaly detection results

4. **graph-risk-done**
   - Published by: Graph Relationship Service
   - Contains: Relationship risk score

5. **trust-score-ready**
   - Published by: Trust Score Service
   - Contains: Final trust score and components

## Scalability Considerations

### Horizontal Scaling
- All services are stateless (except databases)
- Can run multiple instances behind load balancer
- Kafka partitions allow parallel processing

### Caching Strategy
- Redis for trust score caching
- Reduces database load
- Improves response times

### Database Scaling
- MySQL: Read replicas for read-heavy operations
- Neo4j: Cluster mode for graph queries
- Redis: Cluster mode for high availability

## Monitoring & Observability

### Recommended Tools
- **Prometheus**: Metrics collection
- **Grafana**: Visualization
- **ELK Stack**: Log aggregation
- **Jaeger**: Distributed tracing

### Key Metrics
- API response times
- Kafka lag
- Database query performance
- ML model prediction latency
- Error rates

## Deployment

### Development
- Docker Compose for local development
- All services run in containers
- Easy setup and teardown

### Production
- Kubernetes for orchestration
- Managed services (RDS, MSK, ElastiCache)
- Auto-scaling based on load
- Blue-green deployments

## Future Enhancements

1. **Real-time Scoring**: WebSocket support for live updates
2. **Advanced ML Models**: Deep learning for better predictions
3. **Blockchain Integration**: Immutable trust score records
4. **Mobile App**: React Native application
5. **Analytics Dashboard**: Advanced reporting and insights
