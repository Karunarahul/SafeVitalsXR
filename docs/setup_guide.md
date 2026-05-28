# SafeVitals XR OS: Setup & Deployment Guide

This guide provides step-by-step instructions to deploy the Convex backend, run the FastAPI validation edge gateway, execute the sensor simulator, and compile the Android app.

---

## Prerequisites

Before starting, ensure you have the following installed on your machine:
- **Node.js** (v18.x or higher)
- **Python** (v3.9 or higher)
- **Android Studio** (Koala or later, Gradle 8.2+)
- **Unity 6** (with Android Build Support, OpenXR, and URP packages)
- **MQTT Broker** (e.g., EMQX or local Mosquitto)

---

## 1. Convex Database Setup

The backend leverages Convex for real-time reactive tables.

1. Navigate to the root directory and install dependencies:
   ```bash
   cd SafeVitalsXR
   npm init -y
   npm install convex
   ```
2. Initialize and login to Convex:
   ```bash
   npx convex dev
   ```
   *Follow the browser prompts to log in. This creates your Convex project deployment.*
3. Verify that the files in the `convex/` folder have synced to your web dashboard.
4. Add the environment secret `CONVEX_SERVER_SECRET="default_hospital_secret"` inside your Convex web dashboard settings panel to validate requests coming from your FastAPI edge gateway.

---

## 2. FastAPI Edge Gateway Deployment

The edge gateway decrypts, normalizes, and filters telemetry before writing to Convex.

1. Navigate to the `backend/` folder:
   ```bash
   cd SafeVitalsXR/backend
   ```
2. Install python dependencies:
   ```bash
   pip install -r requirements.txt
   ```
3. Set your deployment environment variables. Create a `.env` file containing:
   ```env
   CONVEX_URL="https://your-convex-deployment-url.convex.cloud"
   CONVEX_DEPLOY_KEY="your-convex-deploy-key"
   MQTT_BROKER_HOST="localhost"
   MQTT_BROKER_PORT=1883
   CLERK_ISSUER_URL="https://clerk.safevitalsxr.com"
   ```
4. Run the Uvicorn server:
   ```bash
   python -m uvicorn main:app --host 0.0.0.0 --port 8000 --reload
   ```
5. Confirm server execution by visiting `http://localhost:8000/health`.

---

## 3. MQTT Broker & Device Simulator

The edge validation server subscribes to device data over MQTT.

1. Start your local MQTT broker (e.g., run `mosquitto` or launch EMQX).
2. Install simulator dependencies:
   ```bash
   pip install paho-mqtt
   ```
3. Run the mock telemetry script:
   ```bash
   python firmware/mock_sensor_feed.py
   ```
4. Observe the command console. The simulator will auto-register the device, perform HMAC signature calculations, and transmit vital signs every 2 seconds. The FastAPI edge console will print the validation result and database writes.

---

## 4. Android Studio App Compilation

The Android frontend contains the Clean Architecture classes and binds the Unity XR scene.

1. Launch Android Studio and open the `android-app/` directory.
2. Ensure you have the `unityLibrary` module directory exported from Unity located in `android-app/unityLibrary`.
3. To compile the application and check for compilation errors, run in the terminal:
   ```bash
   cd SafeVitalsXR/android-app
   ./gradlew assembleDebug
   ```
4. Deploy the compiled APK to an Android tablet, phone, or VR headset.

---

## 5. Unity XR Setup

1. Open Unity Hub and Add project `SafeVitalsUnityXR` from `unity-xr/SafeVitalsUnityXR`.
2. Ensure settings are targeted to the **Android** platform.
3. Verify that **OpenXR**, **XR Interaction Toolkit**, and **URP** are checked under Project Settings -> XR Plug-in Management.
4. Under Build Settings -> Check **Export Project** and run Export to generate the Android Gradle structure to be copied into the Android Studio `unityLibrary` directory.
