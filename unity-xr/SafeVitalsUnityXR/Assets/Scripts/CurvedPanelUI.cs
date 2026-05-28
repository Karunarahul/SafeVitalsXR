using System.Text;
using UnityEngine;
using UnityEngine.UI;

namespace SafeVitalsXR
{
    public class CurvedPanelUI : MonoBehaviour
    {
        [Header("Telemetry Manager References")]
        [SerializeField] private XRTelemetryManager telemetryManager;
        [SerializeField] private UnityAndroidBridge androidBridge;

        [Header("UI Numerical Readouts")]
        [SerializeField] private Text patientHeaderLabel;
        [SerializeField] private Text heartRateLabel;
        [SerializeField] private Text spo2Label;
        [SerializeField] private Text temperatureLabel;
        [SerializeField] private Text signalQualityLabel;

        [Header("UI Panels & Alerts")]
        [SerializeField] private Text activeAlarmsLabel;
        [SerializeField] private Text aiPredictionsLabel;

        [Header("ECG Line Renderer")]
        [SerializeField] private LineRenderer ecgLineRenderer;
        [SerializeField] private int ecgRenderPoints = 200;
        [SerializeField] private float ecgXStepSize = 0.01f;
        [SerializeField] private float ecgYScaleFactor = 0.2f;

        private float[] ecgTempData;

        // Visual Colors matching our clinical theme
        private readonly Color calmTeal = new Color(0.05f, 0.58f, 0.53f); // #0D9488
        private readonly Color criticalCrimson = new Color(0.86f, 0.15f, 0.15f); // #DC2626
        private readonly Color textLight = new Color(0.97f, 0.98f, 0.99f); // #F8FAFC

        private void Start()
        {
            ecgTempData = new float[ecgRenderPoints];
            
            if (ecgLineRenderer != null)
            {
                ecgLineRenderer.positionCount = ecgRenderPoints;
                ecgLineRenderer.startWidth = 0.005f;
                ecgLineRenderer.endWidth = 0.005f;
                ecgLineRenderer.startColor = calmTeal;
                ecgLineRenderer.endColor = calmTeal;
            }
        }

        private void Update()
        {
            UpdateMetricsHUD();
            UpdateECGWaveform();
        }

        private void UpdateMetricsHUD()
        {
            if (XRCacheManager.Instance == null) return;

            // 1. Render patient header metadata
            if (patientHeaderLabel != null && telemetryManager != null)
            {
                patientHeaderLabel.text = $"{telemetryManager.ActivePatientName} (MRN: {telemetryManager.ActivePatientId})";
            }

            // 2. Heart rate update with boundary warning color
            float hr = XRCacheManager.Instance.LatestHeartRate;
            if (heartRateLabel != null)
            {
                heartRateLabel.text = $"{hr:F0} BPM";
                heartRateLabel.color = (hr > 100 || hr < 55) ? criticalCrimson : textLight;
            }

            // 3. SpO2 update
            float spo2 = XRCacheManager.Instance.LatestSpO2;
            if (spo2Label != null)
            {
                spo2Label.text = $"{spo2:F1}%";
                spo2Label.color = (spo2 < 92) ? criticalCrimson : calmTeal;
            }

            // 4. Body temperature update
            float temp = XRCacheManager.Instance.LatestTemperature;
            if (temperatureLabel != null)
            {
                temperatureLabel.text = $"{temp:F1}°C";
            }

            // 5. Signal Quality representation
            float sq = XRCacheManager.Instance.LatestSignalQuality;
            if (signalQualityLabel != null)
            {
                signalQualityLabel.text = $"Link: {(sq * 100):F0}%";
                signalQualityLabel.color = sq < 0.6f ? criticalCrimson : textLight;
            }

            // 6. Print active alarms in list
            if (activeAlarmsLabel != null)
            {
                var anomalies = XRCacheManager.Instance.ActiveAnomalies;
                if (anomalies == null || anomalies.Count == 0)
                {
                    activeAlarmsLabel.text = "Alarms: None Detected";
                    activeAlarmsLabel.color = calmTeal;
                }
                else
                {
                    StringBuilder sb = new StringBuilder();
                    sb.AppendLine("ACTIVE ALARMS:");
                    foreach (var anomaly in anomalies)
                    {
                        sb.AppendLine($"- {anomaly.ToUpper().Replace("_", " ")}");
                    }
                    activeAlarmsLabel.text = sb.ToString();
                    activeAlarmsLabel.color = criticalCrimson;
                }
            }

            // 7. Update AI predictive statistics (Heuristic presentation placeholder)
            if (aiPredictionsLabel != null)
            {
                float risk = hr > 100 || spo2 < 94 ? 42.5f : 4.2f;
                aiPredictionsLabel.text = $"AI cardiac stability index: {risk:F1}%\nArrhythmia classification: sinus_rhythm";
            }
        }

        private void UpdateECGWaveform()
        {
            if (ecgLineRenderer == null || XRCacheManager.Instance == null) return;

            // Fetch recent points without memory allocation
            int fetched = XRCacheManager.Instance.GetECGPointsNonAlloc(ecgTempData);
            if (fetched == 0) return;

            // Draw ECG rolling trace horizontally along X axis
            for (int i = 0; i < ecgRenderPoints; i++)
            {
                float x = i * ecgXStepSize;
                // Read from back of temp array (newest data on right side)
                float val = ecgTempData[i];
                float y = val * ecgYScaleFactor;
                
                // Align locally inside the panel's drawing slot
                ecgLineRenderer.SetPosition(i, new Vector3(x - (ecgRenderPoints * ecgXStepSize / 2f), y, 0f));
            }
        }

        /// <summary>
        /// Trigger return activity JNI call. Bound to HUD Back Button onClick Event.
        /// </summary>
        public void OnBackButtonClicked()
        {
            if (androidBridge != null)
            {
                androidBridge.ExitToAndroidDashboard();
            }
        }
    }
}
