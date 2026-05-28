using UnityEngine;

namespace SafeVitalsXR
{
    public class DigitalTwinController : MonoBehaviour
    {
        [Header("Animator Settings")]
        [SerializeField] private Animator twinAnimator;
        [SerializeField] private string breathingSpeedParam = "BreatheSpeed";
        [SerializeField] private string pulseTriggerParam = "HeartPulse";

        [Header("Material & Visual Feedback")]
        [SerializeField] private Renderer twinRenderer;
        [SerializeField] private Color normalColor = Color.white;
        [SerializeField] private Color hypoxiaBlueColor = new Color(0.2f, 0.4f, 1f, 1f); // Clinical cyanosis tint
        
        [Header("Emergency Hologram Alert")]
        [SerializeField] private Light warningAuraLight;
        [SerializeField] private Color warningColor = Color.red;

        private float beatTimer = 0f;

        private void Start()
        {
            if (twinAnimator == null)
            {
                twinAnimator = GetComponent<Animator>();
            }
            if (twinRenderer == null)
            {
                twinRenderer = GetComponentInChildren<Renderer>();
            }
        }

        private void Update()
        {
            if (XRCacheManager.Instance == null) return;

            // 1. Fetch live metrics from zero-allocation cache
            float heartRate = XRCacheManager.Instance.LatestHeartRate;
            float spo2 = XRCacheManager.Instance.LatestSpO2;
            var anomalies = XRCacheManager.Instance.ActiveAnomalies;

            // 2. Adjust breathing animator parameter based on heart rate
            // Normal baseline (72 bpm) maps to 1.0x animation speed
            if (twinAnimator != null)
            {
                float speedMultiplier = heartRate / 72.0f;
                twinAnimator.SetFloat(breathingSpeedParam, Mathf.Clamp(speedMultiplier, 0.4f, 3.0f));
            }

            // 3. Heartbeat animation pulsation pulse triggers
            float beatInterval = 60.0f / heartRate; // Seconds per beat
            beatTimer += Time.deltaTime;
            if (beatTimer >= beatInterval)
            {
                beatTimer = 0f;
                TriggerHeartbeatPulse();
            }

            // 4. Cyanosis simulation based on SpO2 desaturation
            if (twinRenderer != null && twinRenderer.material != null)
            {
                if (spo2 < 92.0f)
                {
                    // Linear interpolation to blue/cyanosis body tint as oxygen falls
                    float t = Mathf.InverseLerp(92.0f, 80.0f, spo2);
                    twinRenderer.material.color = Color.Lerp(normalColor, hypoxiaBlueColor, t);
                }
                else
                {
                    twinRenderer.material.color = normalColor;
                }
            }

            // 5. Emergency state warning aura flashing
            bool isEmergency = (anomalies != null && anomalies.Count > 0) || (heartRate > 130) || (spo2 < 90);
            if (warningAuraLight != null)
            {
                if (isEmergency)
                {
                    warningAuraLight.enabled = true;
                    // Flash light using sine wave for pulsing emergency alarm glow
                    warningAuraLight.color = warningColor;
                    warningAuraLight.intensity = (Mathf.Sin(Time.time * 8.0f) + 1.0f) * 2.0f;
                }
                else
                {
                    warningAuraLight.enabled = false;
                }
            }
        }

        private void TriggerHeartbeatPulse()
        {
            if (twinAnimator != null)
            {
                // Trigger beat trigger to pulse avatar chest mesh or heart particle shader
                twinAnimator.SetTrigger(pulseTriggerParam);
            }
        }
    }
}
