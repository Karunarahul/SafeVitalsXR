import requests
import logging
from backend.config import settings

logger = logging.getLogger("DeviceService")

def register_device_in_convex(payload: dict) -> bool:
    """
    Register a newly provisioned device in Convex via the gateway.
    """
    try:
        url = f"{settings.CONVEX_URL}/register_device"
        headers = {
            "Authorization": f"Bearer {settings.DEFAULT_HOSPITAL_SECRET}",
            "Content-Type": "application/json"
        }
        
        # Ensure correct fields for Convex router register schema
        data = {
            "deviceUuid": payload.get("deviceUuid", payload.get("deviceId", "unknown")),
            "deviceName": payload.get("deviceName", "MAX30105 Telemetry Node"),
            "firmwareVersion": payload.get("firmwareVersion", "1.1.0"),
            "hardwareRevision": payload.get("hardwareRevision", "ESP32"),
            "deviceCertificate": payload.get("deviceCertificate", "CERT_X509_PEM_STRING"),
            "trustKey": payload.get("trustKey", "hospital_sec_key_4432"),
            "hospitalBinding": payload.get("hospitalBinding", "General Ward")
        }
        
        response = requests.post(url, json=data, headers=headers, timeout=5)
        if response.status_code == 200:
            logger.info(f"Device registration logged in Convex. ID: {response.json()}")
            return True
        else:
            logger.error(f"Device registration failed. Status: {response.status_code}, Body: {response.text}")
            return False
    except Exception as e:
        logger.error(f"Device registration error communicating with Convex: {e}")
        return False

def send_heartbeat_to_convex(device_id: str, battery: int = 100, rssi: int = -50, health: str = "healthy", status: str = "online") -> bool:
    """
    Post periodic connection heartbeat diagnostics to Convex.
    """
    try:
        url = f"{settings.CONVEX_URL}/heartbeat_device"
        headers = {
            "Authorization": f"Bearer {settings.DEFAULT_HOSPITAL_SECRET}",
            "Content-Type": "application/json"
        }
        data = {
            "deviceUuid": device_id,
            "batteryLevel": battery,
            "signalStrength": rssi,
            "deviceHealth": health,
            "connectionStatus": status
        }
        response = requests.post(url, json=data, headers=headers, timeout=3)
        return response.status_code == 200
    except Exception as e:
        logger.error(f"Heartbeat post failed for device {device_id}: {e}")
        return False
