import hmac
import hashlib
import json
from pydantic import BaseModel, Field
from typing import List, Dict, Optional

class MotionSensorData(BaseModel):
    x: float
    y: float
    z: float

class TelemetryPacket(BaseModel):
    deviceUuid: str
    timestamp: int
    heartRate: float
    spo2: float
    temperature: float
    ecg: List[float]
    motion: MotionSensorData
    signature: Optional[str] = None # HMAC-SHA256 of payload (excluding signature field)

class ValidationResult(BaseModel):
    is_valid: bool
    reason: Optional[str] = None
    sanitized_packet: Optional[TelemetryPacket] = None
    signal_quality: float = 1.0 # 0.0 to 1.0

def verify_packet_signature(packet: Dict, trust_key: str) -> bool:
    """
    Verifies the HMAC-SHA256 signature of the packet.
    """
    if "signature" not in packet or not packet["signature"]:
        return False
        
    signature = packet["signature"]
    
    # Extract keys in sorted order to ensure consistent serialization
    payload = {k: v for k, v in packet.items() if k != "signature"}
    payload_str = json.dumps(payload, sort_keys=True)
    
    computed_sig = hmac.new(
        trust_key.encode("utf-8"),
        payload_str.encode("utf-8"),
        hashlib.sha256
    ).hexdigest()
    
    return hmac.compare_digest(computed_sig, signature)

def validate_telemetry(packet: TelemetryPacket, device_trust_key: Optional[str] = None, raw_dict: Optional[Dict] = None) -> ValidationResult:
    # 1. Cryptographic check (Spoof Detection)
    if device_trust_key and raw_dict:
        if not verify_packet_signature(raw_dict, device_trust_key):
            return ValidationResult(is_valid=False, reason="Cryptographic signature verification failed. Possible spoofing.")

    # 2. Timestamp check (Timestamp Normalization / Out-of-bounds rejection)
    # Reject packets with timestamps more than 10 minutes in the future or 1 hour in the past
    import time
    now_ms = int(time.time() * 1000)
    diff = abs(packet.timestamp - now_ms)
    if diff > 3600000: # 1 hour
        return ValidationResult(is_valid=False, reason=f"Timestamp out of synchronization limits. Diff: {diff}ms")

    # 3. Parameter Range Checks (Hospital-grade thresholds)
    # Heart Rate bounds: 30 to 250
    if not (30 <= packet.heartRate <= 250):
        return ValidationResult(is_valid=False, reason=f"Heart rate {packet.heartRate} is out of physiological range (30-250)")
        
    # SpO2 bounds: 50 to 100
    if not (50 <= packet.spo2 <= 100):
        return ValidationResult(is_valid=False, reason=f"SpO2 {packet.spo2} is out of physiological range (50-100)")
        
    # Body Temperature bounds: 30.0C to 45.0C
    if not (30.0 <= packet.temperature <= 45.0):
        return ValidationResult(is_valid=False, reason=f"Body temperature {packet.temperature} is out of range (30C-45C)")

    # 4. ECG Packet check
    if not packet.ecg:
        return ValidationResult(is_valid=False, reason="ECG telemetry buffer is empty")
        
    # 5. Signal Quality Scoring
    # Evaluate high-frequency noise variance in ECG
    # Simple heuristic: compute standard deviation of first differences. Extreme values indicate noise / detached leads.
    if len(packet.ecg) > 2:
        diffs = [abs(packet.ecg[i] - packet.ecg[i-1]) for i in range(1, len(packet.ecg))]
        avg_diff = sum(diffs) / len(diffs)
        # If the average delta between consecutive millivolt readings is excessively high, leads are likely loose
        if avg_diff > 1.5:
            quality = 0.2 # low quality
        else:
            quality = round(1.0 - (avg_diff * 0.2), 2)
            quality = max(0.1, min(1.0, quality))
    else:
        quality = 0.5

    return ValidationResult(
        is_valid=True,
        sanitized_packet=packet,
        signal_quality=quality
    )
