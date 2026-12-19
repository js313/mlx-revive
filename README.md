# MLX Revive

MLX Revive is a personal Android video player project by [Jeenit (@js313)](https://github.com/js313). It aims to recreate the look and feel of **MX Player Pro**: a video browser, uncluttered playback controls, and gestures for seeking, volume, and brightness.

The app is based on [VLC for Android](https://code.videolan.org/videolan/vlc-android) and uses LibVLC for playback and VLC's MediaLibrary for indexing. The MX Player Pro-style interface is a work in progress. Decoder selection follows LibVLC's capabilities, so MX Player Pro's HW/HW+/SW modes aren't part of the project. MLX Revive is unaffiliated with MX Player or VideoLAN.

## Build and debug on macOS

1. Install [Android Studio](https://developer.android.com/studio) for Apple Silicon. In **SDK Manager**, install **Android 16 (API 36)**, **Build-Tools 36.0.0**, and **Platform-Tools**.
2. Download and unpack [Gradle 9.6.0](https://services.gradle.org/distributions/gradle-9.6.0-bin.zip) in the repository root. The commands below assume it was unpacked as `gradle-9.6.0/`.
3. From the repository root, check out the pinned LibVLC JNI module and download the prebuilt Remote Access assets:

   ```bash
   git clone --single-branch --branch libvlcjni-3.x \
     https://code.videolan.org/videolan/libvlcjni.git libvlcjni
   git -C libvlcjni checkout --detach 0c32e70aff29b01a67f5c734f9f7fd72070bbe7b
   ./buildsystem/compile-remoteaccess.sh --download
   ```

4. Build the debug APK using the JDK bundled with Android Studio:

   ```bash
   export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
   export ANDROID_HOME="$HOME/Library/Android/sdk"
   ./gradle-9.6.0/bin/gradle :application:app:assembleDebug
   ```

The APK is written to `application/app/build/outputs/apk/debug/`. To debug in Android Studio, open the repository root, select the local `gradle-9.6.0` distribution and bundled JDK in **Settings → Build, Execution, Deployment → Build Tools → Gradle**, then sync. Run the `debug` variant of `application:app` on an ARM64 emulator or a physical Android phone. The debug package is `org.videolan.vlc.debug`.

## Source and issues

- [`application/app/`](application/app/) packages the Android app.
- [`application/vlc-android/`](application/vlc-android/) contains the phone UI, player controls, and gesture handling.
- [`NEWS`](NEWS) is the upstream VLC for Android changelog.
- Report MLX Revive issues on [GitHub](https://github.com/js313/mlx-revive/issues). For the official VLC Android app, use [VideoLAN's project and issue tracker](https://code.videolan.org/videolan/vlc-android).

## Upstream and license

The starting snapshot is from [VLC for Android at `05e137a96`](https://code.videolan.org/videolan/vlc-android/-/commit/05e137a9666e490a2dc6bca53bfdb6b805217053). VLC's original development history and contributors are credited in the upstream repository. Copyright and license notices for the inherited code remain in the source.

The app inherits VLC for Android's GPLv2-or-later license; its Android dependencies make the combined app GPLv3, as documented upstream. See [`COPYING`](COPYING) and the license notices for the bundled libraries.
