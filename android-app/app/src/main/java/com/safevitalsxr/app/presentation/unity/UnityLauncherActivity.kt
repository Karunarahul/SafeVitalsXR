package com.safevitalsxr.app.presentation.unity

import android.content.Intent
import android.os.Bundle
import android.util.Log
import com.unity3d.player.UnityPlayer
import com.unity3d.player.UnityPlayerActivity
import com.safevitalsxr.app.presentation.MainActivity

class UnityLauncherActivity : UnityPlayerActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.i("UnityLauncherActivity", "Initializing embedded Unity scene...")
        
        // Pass initial state to Unity (e.g. selected patient MRN / Token)
        val patientId = intent.getStringExtra("PATIENT_ID") ?: "pat_1"
        val patientName = intent.getStringExtra("PATIENT_NAME") ?: "Sarah Jenkins"
        
        // Schedule message delivery after player finishes loading
        window.decorView.postDelayed({
            try {
                // Send patient configuration payload to Unity Telemetry Manager
                UnityPlayer.UnitySendMessage(
                    "XRTelemetryManager", 
                    "InitializePatientContext", 
                    "{\"patientId\":\"$patientId\",\"patientName\":\"$patientName\"}"
                )
                Log.d("UnityLauncherActivity", "Patient context sent to Unity: $patientId")
            } catch (e: Exception) {
                Log.e("UnityLauncherActivity", "Failed to message UnityPlayer: ${e.message}")
            }
        }, 3000) // Delay to ensure scene is loaded
    }

    override fun onResume() {
        super.onResume()
        mUnityPlayer.resume()
    }

    override fun onPause() {
        super.onPause()
        mUnityPlayer.pause()
    }

    override fun onDestroy() {
        mUnityPlayer.destroy()
        super.onDestroy()
    }

    // Static bridge entry points called from Unity C# scripts via AndroidJavaClass/AndroidJavaObject JNI
    companion object {
        private const val TAG = "UnityBridge"

        @JvmStatic
        fun exitUnityScene(activityInstance: UnityLauncherActivity) {
            Log.i(TAG, "Exit command received from Unity. Returning to Android dashboard...")
            val intent = Intent(activityInstance, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            }
            activityInstance.startActivity(intent)
            activityInstance.finish()
        }

        @JvmStatic
        fun logMessageFromUnity(message: String) {
            Log.d(TAG, "Unity: $message")
        }
    }
}
