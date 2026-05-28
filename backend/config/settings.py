import os
from pydantic_settings import BaseSettings

class Settings(BaseSettings):
    CONVEX_URL: str = os.getenv("CONVEX_URL", "https://happy-otter-123.convex.cloud")
    CONVEX_DEPLOY_KEY: str = os.getenv("CONVEX_DEPLOY_KEY", "prod:happy-otter-123-fakekey")
    
    MQTT_BROKER_HOST: str = os.getenv("MQTT_BROKER_HOST", "localhost")
    MQTT_BROKER_PORT: int = int(os.getenv("MQTT_BROKER_PORT", "1883"))
    MQTT_USERNAME: str = os.getenv("MQTT_USERNAME", "")
    MQTT_PASSWORD: str = os.getenv("MQTT_PASSWORD", "")
    
    CLERK_ISSUER_URL: str = os.getenv("CLERK_ISSUER_URL", "https://clerk.safevitalsxr.com")

    class Config:
        env_file = ".env"

settings = Settings()
