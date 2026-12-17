# PAC TV — Made by Katleho Lethibelane

A native Android maze-chase game. The same APK runs on an Android phone and an Android / Google TV box. It does not run on Samsung Tizen or LG webOS without an Android TV device.

## Install and play

1. Download `PAC-TV-Katleho.apk` and install it on your Android phone.
2. Copy the same APK to your Android / Google TV device (for example, using a USB drive and the TV's file manager) and install it there. If Android prompts, allow installation from the specific app opening the APK; you can turn that permission off afterward.
3. Connect the TV and phone to the same home Wi-Fi network. Avoid guest Wi-Fi, which may isolate devices.
4. Open PAC TV on the TV. After the five-second screen saying **Made by Katleho Lethibelane**, choose **Play on this TV**.
5. The TV displays its local numeric address and a six-digit PIN.
6. Open PAC TV on the phone, choose **Phone controller**, enter that address and PIN, and connect.
7. Tap **Start / continue**, then tap the arrows. Turns are buffered until a path opens; you do not need to hold the buttons.

On TV, remote OK starts/pauses once paired. Back opens the menu dialog. Solo mode also works with the remote's D-pad or a keyboard. On the phone, Pause/resume and Restart are provided. The app pauses on controller disconnect or when the TV app is backgrounded. Returning to the phone controller after leaving the app requires Reconnect.

## Audio and credits

- Five-second native startup credit: **Made by Katleho Lethibelane**.
- Original beat-driven menu track and original chiptune gameplay track, synthesized by the included `make_music.py`.
- These are **not the actual Payback or Pac-Man recordings**. Those recordings were not supplied. Replace `res/raw/menu.wav` and `res/raw/play.wav` with audio you have permission to use, then rebuild, to use specific tracks.
- Music can be muted from the main menu. Music plays on the TV during gameplay; the phone controller is silent.

## Performance design

Native Canvas rendering, a cached RGB565 maze bitmap, bounded 30 fps gameplay drawing, no browser, no WebView, no internet polling, and persistent direct TCP with `TCP_NODELAY`. Idle gameplay screens do not run a continuous draw loop. The phone displays measured local round-trip time once each second. That number is network round-trip time, not total touch-to-display latency.

The app requires a local Wi-Fi connection for phone control, but no internet, account, server subscription, or online sign-in. A six-digit PIN protects the TV game session. Only one controller can pair at once. The local socket exists only while hosting. Gameplay messages are local and unencrypted; do not use this protocol to carry personal data.

## Verification and limits

- Compiled against Android API 35; minimum Android API 23 (Android 6).
- APK signature and alignment verified.
- JVM engine tests: every pellet reachable, blocked and buffered turns, scoring, power pellets, ghost collisions, pause, levels, and 10,000 random simulated steps.
- Socket integration test: real TCP host/client, invalid PIN rejection, pairing, direction delivery, heartbeat, and disconnect detection.
- Not run on an Android emulator or a physical phone/TV in this environment. UI layout, audio playback, device compatibility, and real-device latency still need device testing. This is a personal sideload build, not a Play Store release.
- The original hosted website is unchanged. Install this APK to use the native/local version.

## Rebuild

Use Java 17, Android SDK Build Tools 35.0.0, Android Platform 35, Eclipse ECJ 3.33.0, and Python 3. Run:

```sh
ANDROID_SDK_ROOT=/path/to/android-sdk ECJ_JAR=/path/to/ecj-3.33.0.jar ./build.sh
```

The build script supports `ANDROID_BUILD_TOOLS` and `ANDROID_PLATFORM_JAR` overrides. Android tooling is from Google's official SDK repository; ECJ is from Maven Central. There are no third-party runtime app libraries. Build outputs appear in `build/`; the final APK is at the project root. Audio is already generated; `make_music.py` is only needed to regenerate it.

The `signing/` directory contains the personal build certificate used for this APK, with the conventional development password `android`. Preserve it privately for compatible APK updates. Do not publish it or use it for a production/Play Store release.

The game is an independent maze-chase fan project, not an official Bandai Namco or Payback game.
