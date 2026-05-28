from typing import List
from backend.validation.validator import TelemetryPacket

class AnomalyDetector:
    def detect_anomalies(self, packet: TelemetryPacket) -> List[str]:
        anomalies = []
        
        # 1. Heart Rate checks
        if packet.heartRate > 100:
            anomalies.append("tachycardia")
        elif packet.heartRate < 60:
            anomalies.append("bradycardia")
            
        # 2. SpO2 checks (Desaturation)
        if packet.spo2 < 95:
            if packet.spo2 < 90:
                anomalies.append("severe_hypoxia")
            else:
                anomalies.append("desaturation")
                
        # 3. Body Temperature checks (Fever/Hypothermia)
        if packet.temperature > 38.0:
            anomalies.append("hyperthermia_fever")
        elif packet.temperature < 35.0:
            anomalies.append("hypothermia")

        # 4. Fall Detection using Accelerometer (Motion values in Gs)
        # Total G-Force acceleration = sqrt(x^2 + y^2 + z^2)
        import math
        g_force = math.sqrt(packet.motion.x**2 + packet.motion.y**2 + packet.motion.z**2)
        # A simple fall detection threshold: rapid spike (impact > 3.0 Gs) followed by absolute stillness (near 0 Gs)
        # Note: In production, we would buffer accelerometer frames or run ONNX inference
        if g_force > 3.2:
            anomalies.append("high_impact_event")
            
        # 5. Simple ECG arrhythmia detection (Checking heart rate variability / extreme peaks)
        if len(packet.ecg) > 10:
            max_val = max(packet.ecg)
            min_val = min(packet.ecg)
            peak_to_peak = max_val - min_val
            # An abnormally flat ECG signal indicates lead detachment or cardiac arrest
            if peak_to_peak < 0.1:
                anomalies.append("asystole_leads_off")
            elif peak_to_peak > 4.5:
                anomalies.append("arrhythmia_voltage_spike")

        return anomalies

detector = AnomalyDetector()
