# AirOS Android — RMX3761 development baseline

Separate native Android project for the realme RMX3761 device. It is independent of the existing Windows/Python AirOS repository.

## Current scope

- Native Kotlin Android app
- CameraX front-camera preview
- MediaPipe Hand Landmarker integration
- Index-fingertip pointer overlay
- Accessibility Service declaration and explicit Android Settings entry point
- Tap/swipe dispatch helper (not wired to gesture recognition yet)

## Build an APK with GitHub Actions (recommended)

1. Create a **new, separate GitHub repository** for this Android project; do not replace or merge it into the Windows AirOS repository.
2. Upload the complete contents of this folder, including `.github/workflows/android-apk.yml`, to the new repository's `main` branch.
3. Open the repository's **Actions** tab. Enable Actions if GitHub asks.
4. Select **Build AirOS Android APK** and choose **Run workflow**, or push a commit to trigger it automatically.
5. When the run finishes successfully, open the run and download the artifact named **AirOS-Android-debug-apk**. Extract the ZIP to get `app-debug.apk`.
6. Transfer the APK to the RMX3761, install it, and grant Camera permission. A debug APK is suitable for testing; it is not a Play Store release build.

The workflow installs JDK 17, Android SDK and Gradle 8.9 on GitHub's runner, downloads the official MediaPipe Hand Landmarker task asset, builds the debug APK, and stores the APK as a 14-day workflow artifact.

## Local Android Studio build

1. Open this folder in Android Studio (current stable version).
2. Use JDK 17 and allow Gradle sync to download dependencies.
3. Obtain the official MediaPipe Hand Landmarker `.task` model and place it at `app/src/main/assets/hand_landmarker.task`.
4. Build the `app` debug variant and install it on the device.

## Device validation checklist

- Confirm Android version and security patch on the test phone.
- Confirm front camera permission and preview.
- Confirm model loads and fingertip coordinates remain stable.
- Measure latency, thermal behavior, and battery use during a 10-minute test.
- Verify orientation/mirroring against the real display.
- Test Accessibility Service only after explaining its permissions and enabling it manually in Android Settings.

## Safety and platform limits

Android Accessibility gesture dispatch is user-enabled and subject to Android version, OEM, and app policy restrictions. This prototype does not promise unrestricted control of every app, protected screen, system dialog, or privileged operation. Delete/update actions depend on the target app's own permissions and confirmation flows. Gesture-to-action integration is not yet implemented in this baseline.

## Current status

Source foundation with a GitHub Actions build workflow. **It has not yet been compiled, installed, or device-tested.** A successful Actions run is required before treating the APK as a buildable test artifact; real-device validation is still required.
