using UnityEngine;

namespace SafeVitalsXR
{
    public class UnityAndroidBridge : MonoBehaviour
    {
        private const string ANDROID_BRIDGE_CLASS = "com.safevitalsxr.app.presentation.unity.UnityLauncherActivity";

        /// <summary>
        /// Exit the Unity embedded player process and return to the native Android activity stack.
        /// </summary>
        public void ExitToAndroidDashboard()
        {
            Debug.Log("[Unity] Requesting exit to Android dashboard...");

            if (Application.platform == RuntimePlatform.Android)
            {
                try
                {
                    using (var unityPlayerClass = new AndroidJavaClass("com.unity3d.player.UnityPlayer"))
                    {
                        using (var currentActivity = unityPlayerClass.GetStatic<AndroidJavaObject>("currentActivity"))
                        {
                            using (var bridgeClass = new AndroidJavaClass(ANDROID_BRIDGE_CLASS))
                            {
                                bridgeClass.CallStatic("exitUnityScene", currentActivity);
                            }
                        }
                    }
                }
                catch (System.Exception ex)
                {
                    Debug.LogError("[Unity] JNI execution error during exit hook: " + ex.Message);
                    // Fallback for editor debug: close application or load mock menu
                    #if UNITY_EDITOR
                    UnityEditor.EditorApplication.isPlaying = false;
                    #else
                    Application.Quit();
                    #endif
                }
            }
            else
            {
                Debug.LogWarning("[Unity] Exit command triggered, but platform is not Android.");
            }
        }

        /// <summary>
        /// Send a log trace back to the Android system logcat via JNI.
        /// </summary>
        public static void LogToAndroid(string message)
        {
            if (Application.platform == RuntimePlatform.Android)
            {
                try
                {
                    using (var bridgeClass = new AndroidJavaClass(ANDROID_BRIDGE_CLASS))
                    {
                        bridgeClass.CallStatic("logMessageFromUnity", message);
                    }
                }
                catch
                {
                    // Fail silently to prevent console pollution
                }
            }
        }
    }
}
