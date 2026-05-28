import logging
import uvicorn
from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel
import requests
import os
from dotenv import load_dotenv

load_dotenv()

# Configure logging
logging.basicConfig(level=logging.INFO, format="%(asctime)s [%(levelname)s] %(name)s: %(message)s")
logger = logging.getLogger("EdgeGateway")

app = FastAPI(
    title="SafeVitals XR OS - Gateway Core",
    description="Edge validation and anomaly labeling gateway mapping hardware ESP32 feeds into Supabase.",
    version="2.0.0"
)

# Enable CORS for clinician dashboards
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

SUPABASE_URL = os.getenv("SUPABASE_URL", "https://placeholder.supabase.co")
SUPABASE_KEY = os.getenv("SUPABASE_KEY", "placeholder-key")

class ESP32VitalsPayload(BaseModel):
    heart_rate: int
    spo2: int
    temperature: float
    motion: str
    patient_id: str = "00000000-0000-0000-0000-000000000000" # default testing UUID

@app.get("/health", tags=["Diagnostics"])
def health_check():
    return {
        "status": "healthy",
        "database": "supabase",
        "active_sensors": ["ESP32-WROOM-32", "MAX30105", "MLX90614", "AD8232", "MPU6050", "DHT22"]
    }

@app.post("/api/esp32/vitals", tags=["ESP32"])
def receive_esp32_data(payload: ESP32VitalsPayload):
    """
    Endpoint for ESP32 to POST JSON vitals data.
    Routes data to Supabase Realtime DB.
    """
    logger.info(f"Received from ESP32: {payload.dict()}")
    
    headers = {
        "apikey": SUPABASE_KEY,
        "Authorization": f"Bearer {SUPABASE_KEY}",
        "Content-Type": "application/json",
        "Prefer": "return=minimal"
    }
    
    data = {
        "patient_id": payload.patient_id,
        "heart_rate": payload.heart_rate,
        "spo2": payload.spo2,
        "temperature": payload.temperature,
        "motion": payload.motion
    }
    
    try:
        response = requests.post(f"{SUPABASE_URL}/rest/v1/live_vitals", json=data, headers=headers)
        if response.status_code in [200, 201, 204]:
            return {"status": "success", "message": "Vitals stored in Supabase"}
        else:
            logger.error(f"Supabase error: {response.text}")
            raise HTTPException(status_code=500, detail="Failed to route to Supabase")
    except Exception as e:
        logger.error(f"Routing error: {str(e)}")
        raise HTTPException(status_code=500, detail="Internal server error")

if __name__ == "__main__":
    uvicorn.run("backend.main:app", host="0.0.0.0", port=8000, reload=True)
