# VolumeControl for Oppo Reno 7 (Android)

A lightweight native Android app that replaces physical volume buttons with:

1. **Quick Settings Tile** — Swipe down from the top bar and tap **Volume** to collapse the shade and pop up the native ColorOS volume slider over any app.
2. **Persistent Notification Bar Controller** — Adjust **Vol −**, **Vol +**, or **Mute** directly from the notification shade, or tap the notification to open the system volume sliders.
3. **Full In-App Mixer** — Control **Media**, **Ring**, **Notification**, and **Alarm** volume levels with sliders and step buttons.

## Option 1: Build APK with GitHub Actions (No PC / Android Studio Needed)

1. Create a new GitHub repository and upload all files from this folder (including `.github/workflows/build-apk.yml`).
2. Open the **Actions** tab in your GitHub repository.
3. Wait for **Build VolumeControl APK** to finish (or click **Run workflow**).
4. Download **VolumeControl-debug-apk**, unzip it, and install `app-debug.apk` on your Oppo Reno 7.

## Option 2: Build with Android Studio

1. Open this folder in Android Studio.
2. Wait for Gradle sync to finish.
3. Connect your Oppo Reno 7 (with USB Debugging enabled) and click **Run**, or choose **Build → Build Bundle(s) / APK(s) → Build APK(s)**.

## Oppo Reno 7 (ColorOS) Setup Tips

- **Add Quick Settings Tile**: Swipe down twice from the top of the screen → tap the **Edit (pencil)** icon → drag **Volume** into your active tiles.
- **Keep Notification Bar Alive**: Go to **Settings → Apps → App management → Volume Control → Battery usage** and enable **Allow background activity** and **Allow auto-launch** so ColorOS does not stop the notification controller.
