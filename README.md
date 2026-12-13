# AirOS Android — Version 2.0.0

Dedicated native Android APK project for testing on the realme RMX3761 (Android 15). This repository is independent of the Windows/Python AirOS tablet project.

## Version 2 features

- Native Kotlin Android application.
- CameraX front-camera capture and MediaPipe Hand Landmarker.
- Mirrored index-finger pointer preview.
- Pinch transition detection for Air Tap.
- Open-palm directional swipe recognition (left, right, up, down).
- Android Accessibility Service gesture dispatch after the user explicitly enables it.
- GitHub Actions debug APK build with the official MediaPipe model downloaded at build time.

## Build APK

1. Open the **Actions** tab.
2. Select **Build AirOS Android APK**.
3. Select **Run workflow** on branch `android-apk-v2`, or push a commit to that branch.
4. Wait for the workflow to finish successfully.
5. Open the completed run and download artifact **AirOS-Android-v2-debug-apk**.
6. Extract the ZIP and install `app-debug.apk` on the phone.

The APK is a debug/testing build, not a signed Play Store release.

## First-run setup

1. Install and open AirOS.
2. Grant camera permission.
3. Open Android Settings > Accessibility > Downloaded apps (wording varies by phone) > AirOS Touchless Control, and enable it yourself.
4. Return to AirOS and keep its camera screen open while testing.
5. Point with your index finger; pinch thumb and index to send an Air Tap; hold an open palm and move it clearly to trigger a directional swipe.

## Important current limitations

- Camera tracking currently runs while the AirOS activity is visible. It stops when the activity is closed or backgrounded. A user-started camera foreground service and floating system pointer are a separate next milestone.
- The current Air Tap and swipe dispatch uses screen-center gestures as a first control test; it does not yet map the fingertip to arbitrary screen coordinates.
- Android restricts accessibility gestures on some protected screens and system surfaces. The service must be enabled manually by the device owner; AirOS does not bypass Android permission prompts.
- Test on the actual RMX3761 for camera orientation, gesture thresholds, latency, thermal behavior, and battery impact before treating this as production-ready.

## Build configuration

- JDK 17
- Android Gradle Plugin from root build configuration
- Gradle 8.9
- compileSdk / targetSdk 35
- minSdk 24
- versionCode 2 / versionName 2.0.0
- MediaPipe Tasks Vision 0.10.14
