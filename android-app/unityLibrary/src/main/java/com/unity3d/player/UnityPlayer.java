package com.unity3d.player;

import android.content.Context;
import android.util.Log;

public class UnityPlayer {
    private Context context;

    public UnityPlayer(Context context) {
        this.context = context;
    }

    public void resume() {
        Log.d("UnityPlayer", "resume called");
    }

    public void pause() {
        Log.d("UnityPlayer", "pause called");
    }

    public void destroy() {
        Log.d("UnityPlayer", "destroy called");
    }

    public static void UnitySendMessage(String gameObject, String methodName, String message) {
        Log.d("UnityPlayer", "UnitySendMessage object: " + gameObject + ", method: " + methodName + ", message: " + message);
    }
}
