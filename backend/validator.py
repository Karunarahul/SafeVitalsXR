import hmac
import hashlib
import json
import logging
import time
from typing import Dict, Optional, List
from pydantic import BaseModel, Field

logger = logging.getLogger("TelemetryValidator")

class MotionData(BaseModel):
    x: float = 0.0
    y: float = 1.0
    z: float = 0.0

class TelemetryPayload(BaseModel):
    deviceId: str
    heartRate: float
    spo2: float
    signalQuality: float = 100.0
    status: str = "connected"
    timestamp: int
    temperature: Optional[float] = 37.0
    ecg: Optional[List[float]] = Field(default_factory=list)
    motion: Optional[MotionData] = Field(default_factory=MotionData)
    signature: Optional[str] = None

class ValidationResult(BaseModel):
    is_valid: bool
    reason: Optional[str] = None
    sanitized: Optional[TelemetryPayload] = None

def verify_payload_signature(payload_dict: Dict, trust_key: str) -> bool:
    """
    Verifies the HMAC-SHA256 signature of the telemetry payload.
    """
    if "signature" not in payload_dict or not payload_dict["signature"]:
        return False
        
    signature = payload_dict["signature"]
    
    # Exclude the signature itself from the hashing input
    clean_payload = {k: v for k, v in payload_dict.items() if k != "signature"}
    payload_str = json.dumps(clean_payload, sort_keys=True)
    
    computed_sig = hmac.new(
        trust_key.encode("utf-8"),
        payload_str.encode("utf-8"),
        hashlib.sha256
    ).hexdigest()
    
    return hmac.compare_digest(computed_sig, signature)

def validate_telemetry_packet(payload: TelemetryPayload, trust_key: Optional[str] = None, raw_dict: Optional[Dict] = None) -> ValidationResult:
    # 1. Cryptographic spoofing detection
    if trust_key and raw_dict:
        if not verify_payload_signature(raw_dict, trust_key):
            return ValidationResult(is_valid=False, reason="Cryptographic HMAC verification failed. Rejected.")

    # 2. Time boundaries check (allow within 1 hour variance)
    now_ms = int(time.time() * 1000)
    # Convert payload time to ms if it is in seconds
    device_time_ms = payload.timestamp if payload.timestamp > 1000000000000 else payload.timestamp * 1000
    if abs(device_time_ms - now_ms) > 3600000:
        return ValidationResult(is_valid=False, reason="Timestamp synchronization delta exceeds bounds (1 hour).")

    # 3. Medical physiological range checks
    if not (30.0 <= payload.heartRate <= 250.0):
        return ValidationResult(is_valid=False, reason=f"Heart rate value {payload.heartRate} is physiologically impossible.")
        
    if not (50.0 <= payload.spo2 <= 100.0):
        return ValidationResult(is_valid=False, reason=f"Oxygen saturation value {payload.spo2} is physiologically impossible.")

    # 4. Fill defaults for missing modular sensor fields
    if payload.temperature is None:
        payload.temperature = 37.0
    if payload.ecg is None:
        payload.ecg = []
    if payload.motion is None:
        payload.motion = MotionData()

    return ValidationResult(is_valid=True, sanitized=payload)
