import os
from pydantic_settings import BaseSettings

class Settings(BaseSettings):
    CONVEX_URL: str = os.getenv("CONVEX_URL", "http://127.0.0.1:3210")
    CONVEX_SITE_URL: str = os.getenv("CONVEX_SITE_URL", "http://127.0.0.1:3211")
    
    MQTT_BROKER_HOST: str = os.getenv("MQTT_BROKER_HOST", "127.0.0.1")
    MQTT_BROKER_PORT: int = int(os.getenv("MQTT_BROKER_PORT", "1883"))
    MQTT_USERNAME: str = os.getenv("MQTT_USERNAME", "")
    MQTT_PASSWORD: str = os.getenv("MQTT_PASSWORD", "")
    
    CLERK_ISSUER_URL: str = os.getenv("CLERK_ISSUER_URL", "https://clerk.safevitalsxr.com")
    DEFAULT_HOSPITAL_SECRET: str = os.getenv("DEFAULT_HOSPITAL_SECRET", "default_hospital_secret")

    class Config:
        env_file = ".env"
        env_file_encoding = "utf-8"

settings = Settings()
