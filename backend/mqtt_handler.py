import json
import logging
import time
import threading
import paho.mqtt.client as mqtt
from typing import Dict
from backend.config import settings
from backend.validator import validate_telemetry_packet, TelemetryPayload
from backend.telemetry_service import post_vitals_to_convex
from backend.device_service import register_device_in_convex, send_heartbeat_to_convex

logger = logging.getLogger("MQTTHandler")

# Local cache for cryptographic keys to prevent database fetch storms
device_profile_cache: Dict[str, dict] = {}
cache_lock = threading.Lock()

def get_device_trust_key(device_id: str) -> str:
    """
    Retrieves the trust key for signature verification.
    """
    with cache_lock:
        if device_id in device_profile_cache:
            entry = device_profile_cache[device_id]
            if time.time() - entry["fetched_at"] < 60:
                return entry["trust_key"]
                
    # In production, we'd query Convex. For this rollout, we utilize the key 
    # flashed to our ESP32-WROOM-32 hardware nodes.
    trust_key = "hospital_sec_key_4432"
    
    with cache_lock:
        device_profile_cache[device_id] = {
            "trust_key": trust_key,
            "fetched_at": time.time()
        }
    return trust_key

def on_connect(client, userdata, flags, rc):
    logger.info(f"Connected to MQTT Broker with code {rc}")
    # Subscribe to telemetry, registration, and heartbeat feeds
    client.subscribe("safevitals/device/+")
    client.subscribe("safevitals/devices/+/register")
    client.subscribe("safevitals/devices/+/heartbeat")

def on_message(client, userdata, msg):
    topic = msg.topic
    try:
        raw_payload = msg.payload.decode("utf-8")
        data = json.loads(raw_payload)
    except Exception as e:
        logger.error(f"Malformed JSON packet discarded: {e}")
        return

    parts = topic.split("/")
    
    # Auto-Registration Route
    if "register" in topic:
        device_uuid = parts[2]
        logger.info(f"Received registration packet from device: {device_uuid}")
        register_device_in_convex(data)
        
    # Heartbeat Diagnostics Route
    elif "heartbeat" in topic:
        device_uuid = parts[2]
        logger.debug(f"Heartbeat received from device: {device_uuid}")
        send_heartbeat_to_convex(
            device_id=device_uuid,
            battery=data.get("batteryLevel", 100),
            rssi=data.get("signalStrength", -50),
            health=data.get("deviceHealth", "healthy")
        )
        
    # Real-Time Telemetry Route
    else:
        device_id = parts[2]
        # Ensure we have the device's trust key
        trust_key = get_device_trust_key(device_id)
        
        try:
            # Map into Pydantic model
            payload = TelemetryPayload(**data)
        except Exception as e:
            logger.warning(f"Discarding schema-mismatched packet from {device_id}: {e}")
            return
            
        # Validate data
        res = validate_telemetry_packet(payload, trust_key=trust_key, raw_dict=data)
        if not res.is_valid:
            logger.warning(f"Telemetry from {device_id} rejected: {res.reason}")
            return
            
        # Simple local anomaly detection (Arrhythmia tachycardia / Bradycardia / Hypoxia)
        anomalies = []
        sanitized = res.sanitized
        if sanitized.heartRate > 120:
            anomalies.append("tachycardia")
        elif sanitized.heartRate < 50:
            anomalies.append("bradycardia")
            
        if sanitized.spo2 < 92:
            anomalies.append("hypoxia")
            
        # Post validated packet to Convex database
        post_vitals_to_convex(sanitized, sanitized.signalQuality, anomalies)

class MQTTBackgroundService:
    def __init__(self):
        self.client = mqtt.Client(callback_api_version=mqtt.CallbackAPIVersion.VERSION1)
        self.client.on_connect = on_connect
        self.client.on_message = on_message
        
        if settings.MQTT_USERNAME:
            self.client.username_pw_set(settings.MQTT_USERNAME, settings.MQTT_PASSWORD)
            
        self._thread = None
        self._stop_event = threading.Event()

    def start(self):
        self._thread = threading.Thread(target=self._run)
        self._thread.daemon = True
        self._thread.start()
        logger.info("MQTT background worker initiated.")

    def _run(self):
        while not self._stop_event.is_set():
            try:
                logger.info(f"Connecting to MQTT Broker at {settings.MQTT_BROKER_HOST}:{settings.MQTT_BROKER_PORT}")
                self.client.connect(settings.MQTT_BROKER_HOST, settings.MQTT_BROKER_PORT, 60)
                self.client.loop_forever()
            except Exception as e:
                logger.error(f"MQTT Broker disconnected: {e}. Reconnecting in 5 seconds...")
                time.sleep(5)

    def stop(self):
        self._stop_event.set()
        self.client.disconnect()
        if self._thread:
            self._thread.join(timeout=2)
            logger.info("MQTT background worker stopped.")
