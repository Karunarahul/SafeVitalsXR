import hmac
import hashlib
import json
import time
import random
import paho.mqtt.client as mqtt

MQTT_BROKER = "127.0.0.1"
MQTT_PORT = 1883
DEVICE_ID = "SV-DEVICE-001"
TRUST_KEY = "hospital_sec_key_4432"

def compute_signature(payload: dict, secret_key: str) -> str:
    clean_payload = {k: v for k, v in payload.items() if k != "signature"}
    serialized = json.dumps(clean_payload, sort_keys=True)
    return hmac.new(
        secret_key.encode("utf-8"),
        serialized.encode("utf-8"),
        hashlib.sha256
    ).hexdigest()

def generate_mock_max30105_vitals() -> dict:
    # Typical normal readings for MAX30105
    hr = round(random.normalvariate(74, 3), 1)
    spo2 = round(random.uniform(97.2, 99.4), 1)
    
    # 5% chance of vital threshold breaches (clinical testing)
    anomaly_choice = random.random()
    if anomaly_choice < 0.02:
        hr = round(random.uniform(152, 168), 1)  # Tachycardia
    elif anomaly_choice < 0.04:
        spo2 = round(random.uniform(85, 89), 1)  # Hypoxia
        
    return {
        "deviceId": DEVICE_ID,
        "heartRate": hr,
        "spo2": spo2,
        "signalQuality": 100.0,
        "status": "connected",
        "timestamp": int(time.time())
    }

def main():
    print(f"Connecting mock MAX30105 sensor feed to MQTT Broker '{MQTT_BROKER}'...")
    client = mqtt.Client(callback_api_version=mqtt.CallbackAPIVersion.VERSION1)
    try:
        client.connect(MQTT_BROKER, MQTT_PORT, 60)
        client.loop_start()
    except Exception as e:
        print(f"MQTT connection failed: {e}. Exiting.")
        return

    # 1. Send Auto-Registration
    reg_topic = f"safevitals/devices/{DEVICE_ID}/register"
    reg_payload = {
        "deviceUuid": DEVICE_ID,
        "deviceName": "MAX30105 Sensor Simulation Node",
        "firmwareVersion": "1.1.0-Sim",
        "hardwareRevision": "ESP32_WROOM_32",
        "deviceCertificate": "PEM_CRT_MOCK_SECRET",
        "trustKey": TRUST_KEY,
        "hospitalBinding": "Ward_4C_Bed_12"
    }
    client.publish(reg_topic, json.dumps(reg_payload))
    print(f"Sent mock registration for device: {DEVICE_ID}")
    time.sleep(1.0)

    # 2. Main telemetry loop
    vitals_topic = f"safevitals/device/{DEVICE_ID}"
    heartbeat_topic = f"safevitals/devices/{DEVICE_ID}/heartbeat"
    print("Starting simulation stream (500ms intervals). Press Ctrl+C to terminate.")
    
    count = 0
    try:
        while True:
            # Publish vital data
            payload = generate_mock_max30105_vitals()
            sig = compute_signature(payload, TRUST_KEY)
            payload["signature"] = sig
            
            client.publish(vitals_topic, json.dumps(payload))
            print(f"[{count}] Transmitted vitals: HR={payload['heartRate']} bpm, SpO2={payload['spo2']}%")
            
            # Send status heartbeat every 10 seconds
            if count % 20 == 0:
                hb_payload = {
                    "batteryLevel": 97,
                    "signalStrength": -48,
                    "deviceHealth": "healthy"
                }
                client.publish(heartbeat_topic, json.dumps(hb_payload))
                print(f"[{count}] Transmitted device diagnostic heartbeat")
                
            count += 1
            time.sleep(0.5)  # 500ms publishing frequency
    except KeyboardInterrupt:
        print("Telemetry simulation stopped.")
    finally:
        client.loop_stop()
        client.disconnect()

if __name__ == "__main__":
    main()
