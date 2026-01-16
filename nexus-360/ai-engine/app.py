"""
NEXUS-360 AI Engine
FastAPI microservice hosting ML models for trust score prediction
"""
from fastapi import FastAPI, HTTPException, Query
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel
from typing import Optional
import numpy as np
import logging
from models.ml_models import MLModelService

# Configure logging
logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

app = FastAPI(
    title="NEXUS-360 AI Engine",
    description="ML models for trust score prediction",
    version="1.0.0"
)

# CORS middleware
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# Initialize ML Model Service
ml_service = MLModelService()

class TrustScoreResponse(BaseModel):
    financialHealth: float
    onlineReputation: float
    complianceScore: float
    relationshipRisk: float
    geoActivity: float
    stabilityIndex: float

class SubsidyAnomalyResponse(BaseModel):
    isAnomaly: bool
    anomalyScore: float

@app.get("/")
def root():
    return {
        "service": "NEXUS-360 AI Engine",
        "status": "running",
        "models": ["XGBoost", "BERT", "Isolation Forest", "Graph ML"]
    }

@app.get("/health")
def health():
    return {"status": "healthy"}

@app.get("/predict/trust", response_model=TrustScoreResponse)
def predict_trust_score(msme_id: int = Query(..., description="MSME ID")):
    """
    Predict trust score components for an MSME
    
    Returns normalized scores (0-1) for:
    - Financial Health (XGBoost)
    - Online Reputation (BERT)
    - Compliance Score
    - Relationship Risk (Graph ML)
    - Geo Activity
    - Stability Index
    """
    try:
        logger.info(f"Predicting trust score for MSME ID: {msme_id}")
        
        # Get predictions from ML models
        predictions = ml_service.predict_all(msme_id)
        
        return TrustScoreResponse(
            financialHealth=float(predictions['financial_health']),
            onlineReputation=float(predictions['online_reputation']),
            complianceScore=float(predictions['compliance_score']),
            relationshipRisk=float(predictions['relationship_risk']),
            geoActivity=float(predictions['geo_activity']),
            stabilityIndex=float(predictions['stability_index'])
        )
    except Exception as e:
        logger.error(f"Error predicting trust score: {str(e)}")
        raise HTTPException(status_code=500, detail=f"Prediction error: {str(e)}")

@app.get("/predict/subsidy-anomaly", response_model=SubsidyAnomalyResponse)
def predict_subsidy_anomaly(msme_id: int = Query(..., description="MSME ID")):
    """
    Detect subsidy claim anomalies using Isolation Forest
    """
    try:
        logger.info(f"Detecting subsidy anomaly for MSME ID: {msme_id}")
        
        is_anomaly, anomaly_score = ml_service.detect_subsidy_anomaly(msme_id)
        
        return SubsidyAnomalyResponse(
            isAnomaly=is_anomaly,
            anomalyScore=float(anomaly_score)
        )
    except Exception as e:
        logger.error(f"Error detecting subsidy anomaly: {str(e)}")
        raise HTTPException(status_code=500, detail=f"Anomaly detection error: {str(e)}")

if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=8000)
