# AirOS Android — V6 Universal Compatibility

AirOS is an Android touchless-control prototype. It uses the device camera for hand tracking, draws a floating pointer, and uses an explicitly enabled Android Accessibility Service to dispatch taps and swipe gestures.

## V6 compatibility work

V6 is based on the V5 gesture implementation. This branch begins broad-device compatibility work without changing the stable V5 branch.

- Android **7.0 (API 24) and newer** is the current declared minimum.
- The front camera is preferred.
- If a device has no usable front camera, AirOS tries its rear camera instead.
- Camera hardware is no longer declared as a mandatory install-time feature, so compatible tablets and devices are not filtered out solely for lacking a front camera.
- Camera, overlay and Accessibility permissions are checked during setup.
- The same APK is intended to cover phones and tablets; real-device testing is still required across manufacturers and Android releases.

**Important:** “Universal compatibility” is a development target, not a claim that every Android device is already verified. Devices without a usable camera, devices that block camera access in the background, and manufacturer-specific restrictions may need additional handling.

## Download the V6 test APK

1. Open the [AirOS Android GitHub Actions page](https://github.com/Mr-Neetesh/AirOS-Android/actions).
2. Select the latest successful **Build AirOS Android APK** run for branch `android-apk-v6-universal-compatibility`.
3. In **Artifacts**, download `AirOS-Android-v6-universal-compatibility-debug-apk`.
4. Extract the ZIP and install `app-debug.apk`. If Android blocks installation, allow your browser or file manager to install unknown apps.

Do not use an APK from a failed or still-running workflow.

## First-time phone setup

1. Open AirOS and grant **Camera** permission.
2. Tap **Allow floating pointer** and enable display over other apps.
3. Tap **Enable Accessibility Service**. Find AirOS Touchless Control and enable it manually.
4. Return to AirOS and tap **Start full-phone AirOS control**.
5. Keep the camera unobstructed and use good, even lighting. The front camera is preferred; the rear camera is used only when no front camera is available.
6. Android shows an ongoing notification while AirOS is active. Use its Stop action or the app's Stop button to end control.

Manufacturer settings may require allowing AirOS to run in the background or disabling aggressive battery optimisation. The exact setting name differs between Android brands.

## Gestures carried forward from V5

| Hand action | Result |
|---|---|
| Pinch thumb and index finger | Air Tap / click |
| Open palm move left | Swipe left |
| Open palm move right | Swipe right |
| Open palm move upward | Scroll content down |
| Open palm move downward | Scroll content up |

The app being controlled must accept the corresponding gesture. Some system screens and protected apps may restrict accessibility-driven input.

## Compatibility and testing

The Android framework and camera implementations vary by manufacturer. Test the APK on a representative device matrix before public release:

- Android 7–9, Android 10–12, Android 13–15 and newer supported releases.
- Samsung, Google Pixel, Xiaomi/Redmi, Realme, Oppo, Vivo, Motorola and OnePlus devices.
- Front-camera phones, rear-camera-only tablets, different camera aspect ratios and screen sizes.
- Permission denial/re-grant, screen rotation, app backgrounding, battery saver, low-light conditions and camera interruptions.

Report issues with device model, Android version, manufacturer UI version, camera used, and the exact failure (install, camera start, pointer, click, swipe or scroll). Do not send personal data or camera recordings unless necessary and explicitly consented to.

## Build from source

The GitHub Actions workflow builds the debug APK automatically when changes are pushed to this V6 branch, or can be started manually with **Run workflow**.

Build requirements: JDK 17, Android SDK platform 35, Android build-tools 35.0.0 and Gradle 8.9. The workflow downloads the MediaPipe Hand Landmarker model into the app assets before building.

## Project links

- Repository: https://github.com/Mr-Neetesh/AirOS-Android
- V6 compatibility branch: https://github.com/Mr-Neetesh/AirOS-Android/tree/android-apk-v6-universal-compatibility
- Stable V5 branch: https://github.com/Mr-Neetesh/AirOS-Android/tree/android-apk-v5-reliable-scroll

AirOS Android is a prototype. Compatibility claims should be based on actual device tests, not APK build success alone.
