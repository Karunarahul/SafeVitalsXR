import requests
import logging
import time
from backend.config import settings
from backend.validator import TelemetryPayload

logger = logging.getLogger("TelemetryService")

def post_vitals_to_convex(payload: TelemetryPayload, signal_quality: float, anomalies: list) -> bool:
    """
    Submits sanitized vital telemetry packets to Convex endpoint.
    """
    try:
        url = f"{settings.CONVEX_URL}/record_vitals"
        headers = {
            "Authorization": f"Bearer {settings.DEFAULT_HOSPITAL_SECRET}",
            "Content-Type": "application/json"
        }
        
        # Ensure timestamp is normalized to milliseconds
        timestamp_ms = payload.timestamp if payload.timestamp > 1000000000000 else payload.timestamp * 1000
        
        # Map parameters to matches expected by Convex table schema
        data = {
            "deviceUuid": payload.deviceId,
            "timestamp": timestamp_ms,
            "heartRate": payload.heartRate,
            "spo2": payload.spo2,
            "temperature": payload.temperature if payload.temperature is not None else 37.0,
            "ecg": payload.ecg if payload.ecg is not None else [],
            "motion": {
                "x": payload.motion.x if payload.motion else 0.0,
                "y": payload.motion.y if payload.motion else 1.0,
                "z": payload.motion.z if payload.motion else 0.0
            },
            "signalQuality": signal_quality / 100.0, # Normalizing to 0.0 - 1.0
            "anomalies": anomalies
        }
        
        response = requests.post(url, json=data, headers=headers, timeout=5)
        if response.status_code == 200:
            logger.info(f"Vitals recorded in Convex for device {payload.deviceId}. Response: {response.json()}")
            return True
        else:
            logger.error(f"Failed to record vitals in Convex. Status: {response.status_code}, Body: {response.text}")
            return False
            
    except Exception as e:
        logger.error(f"HTTP connection to Convex failed: {e}")
        return False
