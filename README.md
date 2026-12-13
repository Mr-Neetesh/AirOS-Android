# AirOS Android — Version 3.0.0

Dedicated native Android APK project for testing on the realme RMX3761 (Android 15). This repository is independent of the Windows/Python AirOS tablet project.

## Version 3 full-device control foundation

- Native Kotlin Android application.
- CameraX front-camera analysis runs in a user-started foreground service.
- MediaPipe Hand Landmarker runs without keeping the AirOS activity open.
- Floating pointer overlay can remain visible over other apps.
- Pinch transition detection for Air Tap.
- Open-palm directional swipe recognition (left and right).
- Dedicated open-palm scroll up/down gestures using longer vertical accessibility swipes.
- Android Accessibility Service dispatches taps and swipes across the active screen.
- Persistent foreground notification with a Stop action.
- User must enable Camera, Accessibility Service, and Display over other apps permissions.

## Important Android 14/15 behaviour

Start the camera service from the visible AirOS activity after granting camera permission. Android restricts starting camera foreground services from the background. AirOS therefore does not silently start camera tracking at boot. The foreground notification remains visible while control is active.

## Build APK

1. Open the **Actions** tab.
2. Select **Build AirOS Android APK** on branch `android-apk-v3-full-device-control`.
3. Wait for the workflow to finish successfully.
4. Download artifact **AirOS-Android-v3-full-device-control-debug-apk**.
5. Extract the ZIP and install `app-debug.apk`.

## Enable full-phone control

1. Open AirOS and grant Camera permission.
2. Enable **AirOS Touchless Control** in Android Accessibility settings.
3. Allow AirOS to **Display over other apps**.
4. Return to AirOS and tap **Start full-phone AirOS control**.
5. Leave AirOS and open another app. The floating pointer and accessibility gestures should remain active while the foreground service notification is present.
6. Stop from the AirOS notification or reopen AirOS and tap Stop.

## Current V3 scope and test status

V3 includes background-capable control, screen-wide pointer/gesture dispatch, Air Tap, left/right swipes, and dedicated open-palm scroll up/down. It still requires a successful CI build and on-device testing. Gesture accuracy, screen coordinate mapping, Android vendor camera restrictions, and battery behaviour must be validated on the RMX3761 before calling it production-ready. Drag-and-drop, double-tap, right-click, and a virtual keyboard are not included in this build.
