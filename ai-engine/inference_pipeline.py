import os
import json
from typing import List, Dict, Any

class AIInferencePipeline:
    def __init__(self, model_dir: str = "ai-engine/models"):
        self.model_dir = model_dir
        self.onnx_available = False
        self.model_path = os.path.join(model_dir, "ecg_classifier.onnx")
        
        # Check for ONNX Runtime library availability
        try:
            import onnxruntime as ort
            if os.path.exists(self.model_path):
                self.session = ort.InferenceSession(self.model_path)
                self.onnx_available = True
                print(f"[AI Engine] Loaded ONNX model from {self.model_path}")
            else:
                print(f"[AI Engine] ONNX model not found at {self.model_path}. Running heuristics fallback.")
        except ImportError:
            print("[AI Engine] onnxruntime not installed. Running heuristics fallback.")

    def analyze_ecg(self, ecg_signal: List[float]) -> Dict[str, Any]:
        """
        Runs inference on a sequence of raw ECG voltages to detect arrhythmias.
        """
        if not ecg_signal:
            return {"classification": "unknown", "risk_score": 0.0, "reason": "No ECG signal provided"}

        if self.onnx_available:
            try:
                # Prepare input tensor: expects shape [1, sequence_length]
                # For this blueprint, assume the model matches our 10-point buffer or expands it
                import numpy as np
                input_data = np.array([ecg_signal], dtype=np.float32)
                inputs = {self.session.get_inputs()[0].name: input_data}
                outputs = self.session.run(None, inputs)
                
                # Assume output logits represent: [Normal Sinus, Bradycardia, Tachycardia, Arrhythmia]
                logits = outputs[0][0]
                exp_logits = np.exp(logits - np.max(logits))
                probs = exp_logits / np.sum(exp_logits)
                
                classes = ["sinus_rhythm", "bradycardia", "tachycardia", "arrhythmia_warning"]
                max_idx = int(np.argmax(probs))
                
                return {
                    "classification": classes[max_idx],
                    "confidence": float(probs[max_idx]),
                    "risk_score": float(probs[3]) * 100.0, # Arrhythmia probability
                    "engine": "ONNX_Runtime"
                }
            except Exception as e:
                print(f"[AI Engine] ONNX inference error: {e}. Falling back to heuristics.")

        # Heuristics Fallback Engine
        # Assess signal variability and peak spikes
        max_v = max(ecg_signal)
        min_v = min(ecg_signal)
        variance = max_v - min_v
        
        classification = "sinus_rhythm"
        risk_score = 4.2
        reason = "Normal wave pattern"

        if variance < 0.1:
            classification = "asystole_leads_off"
            risk_score = 99.0
            reason = "Flatline detected. Immediate cardiac event or electrode disconnected."
        elif variance > 4.0:
            classification = "ventricular_fibrillation"
            risk_score = 92.5
            reason = "Extreme high voltage spikes indicating fibrillation."
        elif len(ecg_signal) > 5:
            # Check for irregular rhythm: difference between peak locations
            # Simplistic zero-crossing intervals
            crossings = []
            for idx in range(1, len(ecg_signal)):
                if (ecg_signal[idx-1] < 0 and ecg_signal[idx] >= 0) or (ecg_signal[idx-1] > 0 and ecg_signal[idx] <= 0):
                    crossings.append(idx)
            if len(crossings) > 2:
                diffs = [crossings[i] - crossings[i-1] for i in range(1, len(crossings))]
                if len(set(diffs)) > 1:
                    classification = "arrhythmia_warning"
                    risk_score = 65.0
                    reason = "Irregular beat intervals detected."

        return {
            "classification": classification,
            "risk_score": risk_score,
            "reason": reason,
            "engine": "Heuristics_Analyzer_L1"
        }
        
    def forecast_cardiac_risk(self, vital_history: List[Dict[str, Any]]) -> Dict[str, Any]:
        """
        Runs time-series forecasting on historical heartrate/SpO2 readings to predict risk of critical event.
        """
        if len(vital_history) < 5:
            return {"risk_trend": "stable", "risk_index": 5.0, "reason": "Insufficient history"}

        hr_trend = [float(v["heartRate"]) for v in vital_history]
        spo2_trend = [float(v["spo2"]) for v in vital_history]
        
        # Check for downward SpO2 trend and upward HR trend (typical shock indicators)
        hr_rising = hr_trend[0] > hr_trend[-1] # Newest is [0], oldest is [-1]
        spo2_falling = spo2_trend[0] < spo2_trend[-1]
        
        if hr_rising and spo2_falling:
            return {
                "risk_trend": "increasing",
                "risk_index": 78.2,
                "reason": "Simultaneous rising heart rate and declining oxygen saturation (possible shock onset)."
            }
            
        return {
            "risk_trend": "stable",
            "risk_index": 12.0,
            "reason": "Stable vital signs trends."
        }
