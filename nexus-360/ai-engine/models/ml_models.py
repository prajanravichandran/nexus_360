"""
ML Model Service - Wraps all ML models for predictions
"""
import numpy as np
import logging
from typing import Dict
import joblib
import os

logger = logging.getLogger(__name__)

class MLModelService:
    """
    Service class that manages all ML models:
    - XGBoost for Financial Health
    - BERT for Online Reputation
    - Isolation Forest for Subsidy Anomaly Detection
    - Graph ML for Relationship Risk
    """
    
    def __init__(self):
        self.models_dir = os.path.join(os.path.dirname(__file__), "..", "models")
        self._load_models()
    
    def _load_models(self):
        """Load or initialize ML models"""
        try:
            # Try to load saved models, otherwise use mock models
            xgboost_path = os.path.join(self.models_dir, "xgboost_model.pkl")
            iso_forest_path = os.path.join(self.models_dir, "iso_forest.pkl")
            
            if os.path.exists(xgboost_path):
                self.xgboost_model = joblib.load(xgboost_path)
                logger.info("Loaded XGBoost model from file")
            else:
                self.xgboost_model = None
                logger.warning("XGBoost model not found, using mock predictions")
            
            if os.path.exists(iso_forest_path):
                self.iso_forest_model = joblib.load(iso_forest_path)
                logger.info("Loaded Isolation Forest model from file")
            else:
                self.iso_forest_model = None
                logger.warning("Isolation Forest model not found, using mock predictions")
            
            # BERT model would be loaded here (using transformers library)
            # For now, using mock predictions
            logger.info("ML Model Service initialized")
        except Exception as e:
            logger.error(f"Error loading models: {str(e)}")
            self.xgboost_model = None
            self.iso_forest_model = None
    
    def predict_all(self, msme_id: int) -> Dict[str, float]:
        """
        Predict all trust score components for an MSME
        
        Returns dictionary with normalized scores (0-1)
        """
        # Generate deterministic but varied predictions based on MSME ID
        np.random.seed(msme_id)
        
        predictions = {
            'financial_health': self._predict_financial_health(msme_id),
            'online_reputation': self._predict_online_reputation(msme_id),
            'compliance_score': self._predict_compliance_score(msme_id),
            'relationship_risk': self._predict_relationship_risk(msme_id),
            'geo_activity': self._predict_geo_activity(msme_id),
            'stability_index': self._predict_stability_index(msme_id)
        }
        
        return predictions
    
    def _predict_financial_health(self, msme_id: int) -> float:
        """XGBoost model for financial health prediction"""
        if self.xgboost_model:
            # In production, would prepare feature vector from MSME data
            # features = prepare_features(msme_id)
            # return self.xgboost_model.predict(features)[0]
            pass
        
        # Mock prediction: deterministic based on MSME ID
        # Simulates credit risk score (0-1, higher is better)
        score = 0.5 + (msme_id % 100) / 200.0
        return np.clip(score, 0.0, 1.0)
    
    def _predict_online_reputation(self, msme_id: int) -> float:
        """BERT model for NLP sentiment and website analysis"""
        # Mock prediction: simulates reputation score from text analysis
        score = 0.6 + (msme_id % 50) / 150.0
        return np.clip(score, 0.0, 1.0)
    
    def _predict_compliance_score(self, msme_id: int) -> float:
        """Compliance score based on regulatory checks"""
        # Mock prediction: simulates compliance score
        score = 0.7 + (msme_id % 30) / 100.0
        return np.clip(score, 0.0, 1.0)
    
    def _predict_relationship_risk(self, msme_id: int) -> float:
        """Graph ML (Node2Vec, PageRank) for relationship risk"""
        # Mock prediction: simulates relationship risk (lower is better)
        # Inverted so higher score = lower risk
        risk = 0.3 + (msme_id % 40) / 120.0
        return np.clip(1.0 - risk, 0.0, 1.0)
    
    def _predict_geo_activity(self, msme_id: int) -> float:
        """Geographic activity score"""
        score = 0.5 + (msme_id % 60) / 180.0
        return np.clip(score, 0.0, 1.0)
    
    def _predict_stability_index(self, msme_id: int) -> float:
        """Business stability index"""
        score = 0.6 + (msme_id % 45) / 160.0
        return np.clip(score, 0.0, 1.0)
    
    def detect_subsidy_anomaly(self, msme_id: int) -> tuple[bool, float]:
        """
        Isolation Forest for subsidy anomaly detection
        
        Returns: (is_anomaly: bool, anomaly_score: float)
        """
        if self.iso_forest_model:
            # In production, would prepare feature vector from subsidy claim data
            # features = prepare_subsidy_features(msme_id)
            # anomaly_score = self.iso_forest_model.decision_function(features)[0]
            # is_anomaly = self.iso_forest_model.predict(features)[0] == -1
            pass
        
        # Mock prediction: ~10% chance of anomaly
        np.random.seed(msme_id * 2)
        anomaly_score = np.random.uniform(-0.5, 0.5)
        is_anomaly = anomaly_score < -0.1  # Threshold for anomaly
        
        return is_anomaly, float(anomaly_score)
