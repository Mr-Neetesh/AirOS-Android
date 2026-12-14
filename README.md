# AirOS Android — V7 Natural Control

V7 is a separate development branch built on the V6 camera compatibility baseline. V5 and V6 remain unchanged.

## V7 additions
- **System navigation poses:** hold a closed fist for Home, hold an index-and-middle-finger V pose for Back, and hold a thumb-up pose for Recent Apps. Each pose needs a deliberate hold (about 0.85 seconds) to reduce accidental activation.
- **Air Tap:** thumb-index pinch selects the item under the pointer, including keys on the phone's normal on-screen keyboard.
- **Open-palm movement:** horizontal swipes and vertical scroll gestures remain available.
- **AirOS app launcher:** the AirOS home screen includes a list of launchable apps. Start AirOS, open the launcher, and select an app using the pointer and Air Tap.
- **System controls:** Home, Back, Recent Apps, Notifications and Quick Settings shortcuts are also available in the AirOS screen.

## Gesture reference

| Gesture | Action |
|---|---|
| Thumb + index pinch | Air Tap / select |
| Open palm, move left or right | Horizontal swipe |
| Open palm, move up or down | Scroll |
| Hold closed fist | Home |
| Hold index + middle fingers in a V | Back |
| Hold thumb-up | Recent Apps |

For closing an app, open Recent Apps and use the Android recent-apps screen to swipe its card away. OEM launchers may present that screen differently.

## Typing
V7 deliberately keeps the installed Android keyboard (Gboard, Samsung Keyboard, or another IME). Focus a text field, use Air Tap on the displayed keys, and use the keyboard's own suggestions, language switcher, emoji and dictation controls. Voice dictation is provided by the installed keyboard/voice input provider; AirOS does not record or upload speech.

## Build
GitHub Actions builds a debug APK for this branch:
- Workflow: **Build AirOS Android APK**
- Artifact: `AirOS-Android-v7-natural-control-debug-apk`

## Setup
1. Install the V7 debug APK.
2. Grant Camera permission and Allow restricted settings if Samsung/Android blocks Accessibility activation.
3. Enable **AirOS Touchless Control** in Accessibility.
4. Allow the floating pointer overlay.
5. Open AirOS and press **Start full-phone AirOS control**.
6. Keep the front camera unobstructed and use good lighting.

## Compatibility and safety notes
- V7 is an experimental build. A successful APK build does not prove correct operation on every Android device.
- Test on the Realme RMX3761 and Samsung SM-A176B/DS, then report gesture accuracy and any OEM-specific restrictions.
- Accessibility permission is powerful. AirOS currently requests gesture execution but does not request access to window text/content.
- Android secure screens, permission dialogs and some system surfaces may restrict automated gestures.
- The app launcher lists apps exposed by Android's package visibility rules.
