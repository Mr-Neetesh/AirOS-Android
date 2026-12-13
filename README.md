# AirOS Android — Version 4.0.0

Version 4 carries forward the V3 full-device touchless control features and adds dedicated open-palm vertical scrolling. This Android APK project is independent of the Windows/Python AirOS tablet project.

## Version 4 features

- All V3 device-control functionality is carried forward.
- Native Kotlin Android application.
- CameraX front-camera analysis runs in a user-started foreground service.
- MediaPipe Hand Landmarker tracks one hand while AirOS control is active.
- Floating pointer overlay remains visible over other apps when permission is enabled.
- Pinch transition detection for Air Tap.
- Open-palm left and right directional swipes.
- **Open-palm scroll up and scroll down** using dedicated vertical accessibility swipes.
- Android Accessibility Service dispatches taps and swipes across the active screen.
- Persistent foreground notification with a Stop action.
- Requires Camera, Accessibility Service, and Display over other apps permissions.

## Scroll gestures

Keep an open palm visible to the camera and move it vertically:
- Move your open palm upward to scroll the current app's content upward (reveal items further down).
- Move your open palm downward to scroll the current app's content downward (reveal items further up).

Horizontal open-palm movements continue to trigger left/right swipes. Air Tap remains the pinch transition.

## Important Android 14/15 behaviour

Start the camera service from the visible AirOS activity after granting camera permission. Android restricts starting camera foreground services from the background. AirOS therefore does not silently start camera tracking at boot. The foreground notification remains visible while control is active.

## Build APK

1. Open the **Actions** tab.
2. Select **Build AirOS Android APK** on branch `android-apk-v4-scroll-control`.
3. Wait for the workflow to finish successfully.
4. Download artifact **AirOS-Android-v4-touchless-device-control-debug-apk**.
5. Extract the ZIP and install `app-debug.apk`.

## Enable full-phone control

1. Open AirOS and grant Camera permission.
2. Enable **AirOS Touchless Control** in Android Accessibility settings.
3. Allow AirOS to **Display over other apps**.
4. Return to AirOS and tap **Start full-phone AirOS control**.
5. Leave AirOS and open another app. The floating pointer and accessibility gestures should remain active while the foreground service notification is present.
6. Stop from the AirOS notification or reopen AirOS and tap Stop.

## Testing note

The V3 feature set is the baseline for V4. The V4 APK must complete its GitHub Actions build and the added vertical scrolling must be tested on the target phone. Gesture reliability, coordinate mapping, camera restrictions, and battery behaviour can vary by Android device and app.
