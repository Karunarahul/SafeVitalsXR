using System;
using System.Collections.Generic;
using UnityEngine;

namespace SafeVitalsXR
{
    [Serializable]
    public class AndroidContextPayload
    {
        public string patientId;
        public string patientName;
    }

    [Serializable]
    public class AndroidVitalPayload
    {
        public float heartRate;
        public float spo2;
        public float temperature;
        public float[] ecg;
        public float motionX;
        public float motionY;
        public float motionZ;
        public float signalQuality;
        public string[] anomalies;
    }

    public class XRTelemetryManager : MonoBehaviour
    {
        public string ActivePatientId { get; private set; } = "pat_1";
        public string ActivePatientName { get; private set; } = "Sarah Jenkins";

        [Header("Editor Mock Settings")]
        [SerializeField] private bool runMockInEditor = true;
        private float mockTimer = 0f;

        private void Start()
        {
            UnityAndroidBridge.LogToAndroid("XRTelemetryManager initialized.");
        }

        private void Update()
        {
            // Simulate live ECG/vitals stream if running in editor
            #if UNITY_EDITOR
            if (runMockInEditor)
            {
                mockTimer += Time.deltaTime;
                if (mockTimer >= 0.5f) // Update twice per second
                {
                    mockTimer = 0f;
                    GenerateEditorMockTelemetry();
                }
            }
            #endif
        }

        /// <summary>
        /// Native callback invoked via JNI from Android UnityLauncherActivity on startup.
        /// </summary>
        public void InitializePatientContext(string jsonPayload)
        {
            try
            {
                var payload = JsonUtility.FromJson<AndroidContextPayload>(jsonPayload);
                ActivePatientId = payload.patientId;
                ActivePatientName = payload.patientName;
                Debug.Log($"[Unity] Loaded clinical context for patient: {ActivePatientName} ({ActivePatientId})");
                UnityAndroidBridge.LogToAndroid($"Unity handshaked with Patient MRN Context: {ActivePatientId}");
            }
            catch (Exception ex)
            {
                Debug.LogError("[Unity] Failed to parse initial context payload: " + ex.Message);
            }
        }

        /// <summary>
        /// Real-time callback called from Android native layer when new vitals arrive in local Room cache.
        /// </summary>
        public void ReceiveLiveTelemetry(string jsonPayload)
        {
            try
            {
                var payload = JsonUtility.FromJson<AndroidVitalPayload>(jsonPayload);
                
                // Push values to high performance cache
                XRCacheManager.Instance.UpdateTelemetry(
                    payload.heartRate,
                    payload.spo2,
                    payload.temperature,
                    new Vector3(payload.motionX, payload.motionY, payload.motionZ),
                    payload.signalQuality,
                    payload.anomalies != null ? new List<string>(payload.anomalies) : new List<string>()
                );

                if (payload.ecg != null && payload.ecg.Length > 0)
                {
                    XRCacheManager.Instance.PushECGPoints(payload.ecg);
                }
            }
            catch (Exception ex)
            {
                Debug.LogError("[Unity] Error parsing telemetry stream: " + ex.Message);
            }
        }

        private void GenerateEditorMockTelemetry()
        {
            float mockHR = UnityEngine.Random.Range(70f, 75f);
            float mockSpO2 = UnityEngine.Random.Range(97.5f, 99f);
            float mockTemp = UnityEngine.Random.Range(36.4f, 37.0f);
            
            XRCacheManager.Instance.UpdateTelemetry(
                mockHR,
                mockSpO2,
                mockTemp,
                new Vector3(0.01f, 0.98f, -0.02f),
                1.0f,
                new List<string>()
            );

            // Simulate rolling ECG buffer
            float[] ecgChunk = new float[10];
            for (int i = 0; i < ecgChunk.Length; i++)
            {
                // Basic simulated QRS waveform
                float val = Mathf.Sin(i * 0.6f);
                if (i == 4) val = 2.4f; // Spike
                if (i == 5) val = -0.6f; // Drop
                ecgChunk[i] = val;
            }
            XRCacheManager.Instance.PushECGPoints(ecgChunk);
        }
    }
}
