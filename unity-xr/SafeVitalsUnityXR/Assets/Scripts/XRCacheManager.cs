using System;
using System.Collections.Generic;
using UnityEngine;

namespace SafeVitalsXR
{
    public class XRCacheManager : MonoBehaviour
    {
        public static XRCacheManager Instance { get; private set; }

        // Circular ring buffer parameters
        private const int ECG_BUFFER_SIZE = 1000;
        private readonly float[] ecgRingBuffer = new float[ECG_BUFFER_SIZE];
        private int ecgHeadIndex = 0;
        private int ecgTailIndex = 0;
        private int ecgCount = 0;

        // Thread-safe lock object
        private readonly object bufferLock = new object();

        // Cached latest vitals telemetry
        public float LatestHeartRate { get; private set; } = 72.0f;
        public float LatestSpO2 { get; private set; } = 98.4f;
        public float LatestTemperature { get; private set; } = 36.6f;
        public Vector3 LatestMotion { get; private set; } = Vector3.up; // gravity
        public float LatestSignalQuality { get; private set; } = 1.0f;
        public List<string> ActiveAnomalies { get; private set; } = new List<string>();

        private void Awake()
        {
            if (Instance == null)
            {
                Instance = this;
                DontDestroyOnLoad(gameObject);
            }
            else
            {
                Destroy(gameObject);
            }
        }

        /// <summary>
        /// Push a telemetry update into local memory cache.
        /// </summary>
        public void UpdateTelemetry(float hr, float spo2, float temp, Vector3 motion, float signalQuality, List<string> anomalies)
        {
            lock (bufferLock)
            {
                LatestHeartRate = hr;
                LatestSpO2 = spo2;
                LatestTemperature = temp;
                LatestMotion = motion;
                LatestSignalQuality = signalQuality;
                ActiveAnomalies = anomalies;
            }
        }

        /// <summary>
        /// Write multiple ECG millivolt points into the pre-allocated circular ring buffer.
        /// </summary>
        public void PushECGPoints(float[] points)
        {
            if (points == null || points.Length == 0) return;

            lock (bufferLock)
            {
                foreach (float val in points)
                {
                    ecgRingBuffer[ecgHeadIndex] = val;
                    ecgHeadIndex = (ecgHeadIndex + 1) % ECG_BUFFER_SIZE;

                    if (ecgCount < ECG_BUFFER_SIZE)
                    {
                        ecgCount++;
                    }
                    else
                    {
                        // Buffer overflow: push tail to discard oldest item
                        ecgTailIndex = (ecgTailIndex + 1) % ECG_BUFFER_SIZE;
                    }
                }
            }
        }

        /// <summary>
        /// Retrieve all currently cached ECG points for rendering, avoiding heap allocations.
        /// </summary>
        public int GetECGPointsNonAlloc(float[] targetArray)
        {
            if (targetArray == null || targetArray.Length == 0) return 0;

            lock (bufferLock)
            {
                int copyCount = Mathf.Min(ecgCount, targetArray.Length);
                for (int i = 0; i < copyCount; i++)
                {
                    int index = (ecgTailIndex + i) % ECG_BUFFER_SIZE;
                    targetArray[i] = ecgRingBuffer[index];
                }
                return copyCount;
            }
        }

        /// <summary>
        /// Clear the memory buffer.
        /// </summary>
        public void ClearBuffer()
        {
            lock (bufferLock)
            {
                ecgHeadIndex = 0;
                ecgTailIndex = 0;
                ecgCount = 0;
                Array.Clear(ecgRingBuffer, 0, ECG_BUFFER_SIZE);
            }
        }
    }
}
