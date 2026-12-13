# AirOS Android — Version 5.0.0

V5 carries forward the existing full-device touchless control foundation and improves vertical open-palm swipe recognition and Android scroll dispatch. This Android APK project is independent of the Windows/Python AirOS tablet project.

## V5 features

- Air Tap pinch-to-click and existing device-control functionality.
- Floating pointer and front-camera hand tracking.
- Open-palm left and right screen swipes.
- **Open-palm swipe up and swipe down for vertical content scrolling.**
- Dedicated full-screen vertical AccessibilityService gestures through the centre of the display, independent of the pointer's current horizontal position.
- More tolerant vertical swipe recognition with a lower movement threshold, longer recognition window, and separate vertical/horizontal direction checks.
- Foreground notification with Stop action.

## Gestures

- Pinch thumb and index finger together: Air Tap / click.
- Keep an open palm visible and move it left or right: horizontal swipe.
- Keep an open palm visible and move it upward: scroll the current app to later content.
- Keep an open palm visible and move it downward: scroll the current app back to earlier content.

Use a clear, deliberate movement while keeping the palm open. Scroll behaviour can vary in apps that do not expose a vertically scrollable area or intercept accessibility gestures.

## Build APK

1. Open the **Actions** tab.
2. Select **Build AirOS Android APK** on branch `android-apk-v5-reliable-scroll`.
3. Wait for the workflow to finish successfully.
4. Download artifact **AirOS-Android-v5-touchless-device-control-debug-apk**.
5. Extract the ZIP and install `app-debug.apk`.

## Permissions and startup

1. Open AirOS and grant Camera permission.
2. Enable **AirOS Touchless Control** in Android Accessibility settings.
3. Allow AirOS to **Display over other apps**.
4. Return to AirOS and tap **Start full-phone AirOS control**.
5. Leave AirOS and test gestures in another app.
6. Stop from the AirOS notification or reopen AirOS and tap Stop.

## Test status

GitHub Actions confirms whether the APK compiles and is packaged. Real-device scroll recognition and control still need confirmation after installing V5 on the target Android phone.
