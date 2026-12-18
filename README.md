# Cybergame Hub

Starter Android launcher project for Android 16 (compileSdk 36, targetSdk 36, minSdk 26).

## Included in this first build
- PS5-inspired dark/blue dashboard UI (original branding/assets; not affiliated with Sony).
- Lists manually selected installed apps and launches them.
- Android HOME intent filter so it can be selected as the default Home app.
- Controller diagnostic page for Android gamepad key events and joystick axes.
- Bluetooth and USB OTG controllers are handled through Android's standard InputDevice APIs.

## Build
Requires JDK 17, Android SDK Platform 36 and Android Gradle Plugin 8.9.1:
`gradle assembleDebug`
APK output: `app/build/outputs/apk/debug/app-debug.apk`

## Limitations of this starter
- The first version is a functional foundation, not a full PS5 clone.
- Gamepad mapping depends on the controller's Android key mapping. Some controllers expose triggers as keys rather than analog axes.
- DualSense touchpad, adaptive triggers, and vibration are not implemented in this starter.
- Android 11+ package visibility is handled with a launcher intent query.
- To use as the Home app: Settings > Apps > Default apps > Home app > Cybergame Hub.
