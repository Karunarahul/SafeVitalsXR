import time
from typing import Dict
from backend.validation.validator import TelemetryPacket

class ClockDriftNormalizer:
    def __init__(self):
        # Store clock offsets per device to smooth out jitter
        self.device_offsets: Dict[str, float] = {}

    def normalize(self, packet: TelemetryPacket) -> TelemetryPacket:
        device_id = packet.deviceUuid
        server_now_ms = int(time.time() * 1000)
        
        # Calculate single-point offset: server_time - device_time
        instant_offset = server_now_ms - packet.timestamp
        
        # Apply exponential moving average to smooth offset adjustments
        if device_id not in self.device_offsets:
            self.device_offsets[device_id] = instant_offset
        else:
            alpha = 0.05 # slow update rate to prevent sudden jumps
            self.device_offsets[device_id] = (alpha * instant_offset) + ((1.0 - alpha) * self.device_offsets[device_id])
            
        smoothed_offset = int(self.device_offsets[device_id])
        
        # Adjust packet timestamp
        packet.timestamp = packet.timestamp + smoothed_offset
        return packet

normalizer = ClockDriftNormalizer()
