# AirOS Android — Touchless phone control

AirOS Android is the native Android version of AIR Touch. It uses the phone's front camera to recognise hand gestures and, with permissions explicitly enabled by the phone owner, performs supported touchless actions through Android's Accessibility Service.

> **Current test build: Version 5.0.0**  
> V5 source branch: `android-apk-v5-reliable-scroll`  
> This is a debug/testing APK, not a Play Store release. A successful GitHub Actions build confirms packaging; test gesture behaviour on your own phone before relying on it.

This repository is separate from the Windows/Python AirOS tablet project. Do not copy Android changes into the Windows repository.

## 1. What you need

- An Android phone with a working front camera.
- Internet access to download the APK from GitHub.
- AirOS Android V5 APK built by GitHub Actions.
- Permission to use the camera, display the floating pointer over other apps, and enable the AirOS Accessibility Service.
- A well-lit space and enough room in front of the camera to show your hand.

The current test target is a realme RMX3761 running Android 15. Other Android phones and versions may behave differently.

## 2. Download the V5 APK from GitHub

1. Open the [AirOS Android repository](https://github.com/Mr-Neetesh/AirOS-Android).
2. Tap **Actions**.
3. Open the successful workflow run for **Build AirOS Android APK** on branch `android-apk-v5-reliable-scroll`.
4. Check that the run says **Success**.
5. Scroll to the **Artifacts** section at the bottom of the run page.
6. Download **AirOS-Android-v5-touchless-device-control-debug-apk**. GitHub downloads it as a ZIP file.
7. Open your phone's **Files / Downloads** app and extract the ZIP.
8. Find `app-debug.apk` inside the extracted folder.

You can also open the [V5 build workflow page](https://github.com/Mr-Neetesh/AirOS-Android/actions/workflows/android-apk.yml?query=branch%3Aandroid-apk-v5-reliable-scroll) to find the latest V5 run. If the newest run is still running, wait until it finishes successfully before downloading the artifact.

## 3. Install AirOS on your Android phone

1. Transfer or download `app-debug.apk` onto your phone.
2. Tap the APK file in Downloads or Files.
3. If Android blocks the installation, open the prompt for **Install unknown apps** and allow your browser or Files app to install this APK. The exact menu wording varies by phone.
4. Return to the APK and tap **Install**.
5. When installation finishes, open **AirOS**.

Only install APKs that you built yourself or downloaded from this repository's verified GitHub Actions artifact. You can turn off the unknown-app installation permission again after installation.

## 4. Grant the required permissions

AirOS needs the following permissions for its touchless control features. Android requires you to enable the Accessibility Service manually; AirOS cannot silently enable it for you.

### A. Camera permission

1. Open AirOS.
2. Tap the app's start/setup option if Android asks for camera access.
3. Choose **Allow** for camera access.
4. The front camera is used to detect your hand.

### B. Display over other apps (floating pointer)

1. When AirOS asks, open the overlay permission settings.
2. Find **AirOS** in the list.
3. Enable **Allow display over other apps** / **Display over other apps**.
4. Return to AirOS.

On realme UI, if the prompt does not open automatically, look under **Settings → Apps → Special app access → Display over other apps**. Menu names can differ by software version.

### C. Accessibility Service (required for phone actions)

1. In AirOS, tap **Enable Accessibility Service**.
2. Android opens Accessibility settings.
3. Find **AirOS Touchless Control**. It may appear under **Downloaded apps** or a similar section.
4. Open it and switch the service **On**.
5. Read the Android system warning and enable it only if you understand and agree to the permission.
6. Return to AirOS.

AirOS uses this service to dispatch the tap and swipe gestures you request. Keep it enabled while using AirOS. You can disable it at any time from Android Accessibility settings.

## 5. Start and stop touchless control

1. Return to the AirOS app after granting all three permissions.
2. Tap **Start full-phone AirOS control**.
3. Android may show a persistent notification while the camera and hand tracking are active. This is expected for the foreground service.
4. Keep the phone stable with the front camera facing your hand.
5. You can now leave AirOS and test the gestures in another app.
6. To stop, tap **Stop AirOS control** in the app or use the **Stop** action in the AirOS notification.

If the app says a permission is missing, open the relevant Android settings page, enable it, return to AirOS, and try again.

## 6. How to use the hand gestures

Keep your hand visible to the front camera. Use deliberate movements rather than very fast or very small movements.

| Gesture | Action |
|---|---|
| Bring your thumb and index fingertip together (pinch) | **Air Tap / click** at the pointer position |
| Keep an open palm visible and move your hand left | Swipe left |
| Keep an open palm visible and move your hand right | Swipe right |
| Keep an open palm visible and move your hand upward | **Scroll down the page** to later content |
| Keep an open palm visible and move your hand downward | **Scroll up the page** to earlier content |

### Tips for scrolling

- Show an open palm with your fingers clearly separated and extended.
- Move your hand vertically in a deliberate, smooth motion.
- Keep the palm visible throughout the movement.
- Move mostly up or down; avoid combining a large sideways movement with the scroll.
- Pause briefly between gestures so AirOS can recognise the next movement.
- Test in a page that can normally be scrolled with a finger.

The app's scroll action is a simulated vertical swipe through the centre of the display. Some apps, games, protected screens, system dialogs, or pages that do not have a scrollable area may ignore accessibility gestures. This is an Android/app limitation, not a guarantee of control in every screen.

## 7. Troubleshooting

### AirOS does not start

- Confirm Camera permission is allowed.
- Confirm Display over other apps is enabled.
- Confirm AirOS Touchless Control is enabled in Accessibility settings.
- Return to AirOS and press Start again.
- Restart AirOS if Android has stopped its foreground service.

### The pointer does not appear or hand tracking is unstable

- Check that the front camera is not covered.
- Improve the lighting and keep your hand in the camera's view.
- Move the phone so your hand is clearly visible.
- Close other apps that may be using the camera, then restart AirOS.

### Pinch-to-click does not work

- Bring the thumb and index fingertip close together clearly.
- Hold the pinch briefly, then release before trying another click.
- Confirm the Accessibility Service is still enabled.

### Swipe left/right does not work

- Keep an open palm visible.
- Move horizontally with a clear, deliberate motion.
- Avoid moving diagonally or closing your fingers during the swipe.

### Scroll up/down does not work

- First confirm the Accessibility Service is still switched on.
- Try in a normal, vertically scrollable page such as a long settings page or web page.
- Keep at least three fingers extended and the palm open.
- Move vertically far enough for the camera to see a clear change in palm position.
- Avoid moving sideways at the same time and pause between attempts.
- If one app does not respond, test another app. Some apps intercept or do not support accessibility-dispatched scrolling.

### The APK will not install

- Make sure the ZIP was extracted and you are opening `app-debug.apk`, not the ZIP itself.
- Confirm Android allows the app used to open the APK to install unknown apps.
- Check that you have enough free storage.
- If an older test build causes a signature conflict, uninstall that test build first. Uninstalling may remove its local app data.

## 8. Update to a newer AirOS version

1. Open the repository's **Actions** tab.
2. Choose the latest successful build for the version branch you want to test.
3. Download and extract that version's APK artifact.
4. Install the new APK. If Android offers an update option, use it.
5. If Android reports a package/signature conflict, uninstall the old test APK and install the new one. This may erase local app data.
6. Recheck Camera, overlay, and Accessibility permissions after updating.

Always check the workflow run's branch and version before downloading. Do not install an older artifact by mistake.

## 9. Build the APK yourself with GitHub Actions

The V5 branch is configured to build automatically when it receives a push. To start a manual build:

1. Open the repository's **Actions** tab.
2. Select **Build AirOS Android APK**.
3. Choose **Run workflow**.
4. Select branch `android-apk-v5-reliable-scroll`.
5. Start the workflow and wait for a green **Success** result.
6. Open the run and download the artifact `AirOS-Android-v5-touchless-device-control-debug-apk`.

The workflow uses Java 17, Android SDK 35 and Gradle 8.9, downloads the MediaPipe Hand Landmarker model, builds the debug APK, verifies that the APK exists, and uploads it as a GitHub Actions artifact. Artifacts are retained for 14 days.

## 10. Privacy, permissions and limitations

- Camera processing is required for live hand tracking. Stop AirOS when you do not want camera-based tracking to run.
- The Android Accessibility Service is powerful. Enable it only when you trust the app and understand the system permission prompt.
- AirOS does not bypass Android security, app permissions, protected content, or confirmation dialogs.
- Gesture support can vary by Android version, phone manufacturer, and the app currently on screen.
- A successful GitHub Actions build means the APK compiled and was packaged. It does **not** by itself prove that every gesture works on every phone.
- Test the APK on your own device and report the Android version, phone model, gesture attempted, and app used if you encounter a problem.

## Project links

- [AirOS Android source repository](https://github.com/Mr-Neetesh/AirOS-Android)
- [V5 source branch](https://github.com/Mr-Neetesh/AirOS-Android/tree/android-apk-v5-reliable-scroll)
- [V5 GitHub Actions build](https://github.com/Mr-Neetesh/AirOS-Android/actions/runs/49073356832)
- [AIR Touch website](https://air-touch-app.vercel.app)
