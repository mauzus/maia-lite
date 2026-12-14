# Maia Lite

A humble fork of the amazing [Dash1971/maia-chess-android](https://github.com/Dash1971/maia-chess-android). The focus of this fork is to make it work better on older phones, with a few other small features I personally wanted.

<p align="center">
  <img src="docs/screenshots/maia-lite-1.png" width="360" alt="Beautiful game by a high-rated human player against Maia">
  <img src="docs/screenshots/maia-lite-2.png" width="360" alt="Version 0.0.1 Home with the added Rated option">
</p>

- Fixed a crash on older ARM32 devices.
- APK builds for all the different Maia 3 sizes and Android architectures:
  - Maia3-ablate-3M: [all architectures](https://github.com/mauzus/maia-lite/releases/download/v0.0.1/Maia-Lite-3M-v0.0.1.apk) (175MB), [armeabi-v7a only](https://github.com/mauzus/maia-lite/releases/download/v0.0.1/Maia-Lite-3M-v0.0.1-armeabi-v7a.apk) (64MB), [arm64-v8a only](https://github.com/mauzus/maia-lite/releases/download/v0.0.1/Maia-Lite-3M-v0.0.1-arm64-v8a.apk) (75MB), [x86_64 only](https://github.com/mauzus/maia-lite/releases/download/v0.0.1/Maia-Lite-3M-v0.0.1-x86_64.apk) (82MB)
  - Maia3-5M: [all architectures](https://github.com/mauzus/maia-lite/releases/download/v0.0.1/Maia-Lite-5M-v0.0.1.apk) (182MB), [armeabi-v7a only](https://github.com/mauzus/maia-lite/releases/download/v0.0.1/Maia-Lite-5M-v0.0.1-armeabi-v7a.apk) (71MB), [arm64-v8a only](https://github.com/mauzus/maia-lite/releases/download/v0.0.1/Maia-Lite-5M-v0.0.1-arm64-v8a.apk) (82MB), [x86_64 only](https://github.com/mauzus/maia-lite/releases/download/v0.0.1/Maia-Lite-5M-v0.0.1-x86_64.apk) (89MB)
  - Maia3-23M: [all architectures](https://github.com/mauzus/maia-lite/releases/download/v0.0.1/Maia-Lite-23M-v0.0.1.apk) (245MB), [armeabi-v7a only](https://github.com/mauzus/maia-lite/releases/download/v0.0.1/Maia-Lite-23M-v0.0.1-armeabi-v7a.apk) (134MB), [arm64-v8a only](https://github.com/mauzus/maia-lite/releases/download/v0.0.1/Maia-Lite-23M-v0.0.1-arm64-v8a.apk) (145MB), [x86_64 only](https://github.com/mauzus/maia-lite/releases/download/v0.0.1/Maia-Lite-23M-v0.0.1-x86_64.apk) (152MB)
  - Maia3-79M: [all architectures](https://github.com/mauzus/maia-lite/releases/download/v0.0.1/Maia-Lite-79M-v0.0.1.apk) (443MB), [armeabi-v7a only](https://github.com/mauzus/maia-lite/releases/download/v0.0.1/Maia-Lite-79M-v0.0.1-armeabi-v7a.apk) (332MB), [arm64-v8a only](https://github.com/mauzus/maia-lite/releases/download/v0.0.1/Maia-Lite-79M-v0.0.1-arm64-v8a.apk) (343MB), [x86_64 only](https://github.com/mauzus/maia-lite/releases/download/v0.0.1/Maia-Lite-79M-v0.0.1-x86_64.apk) (350MB)
- Ability to play rated games against Maia: takebacks disabled, automatic matchmaking against a similarly rated Maia, and your local Elo tracked as you win or lose games.
- Can be installed side-by-side with the original app (separate package IDs).
- Same AGPL-3.0 license as upstream.
- Current release (0.0.3) based on upstream Mobile Maia 2.8.0.

## Installing

Download an APK above, open it on your phone and allow "install from unknown sources" when asked. Android 7.0 or newer.

**Thanks to Dash1971 and the University of Toronto CSSLab team for Mobile Maia and Maia-3.**

Coded locally with love by Qwen4-35B-A3B-GSQ-RCO-IQ3_S on DeepSeek Harness. Tested on a *Samsung Galaxy J7 (2016), Android 8.1* and a *Samsung Galaxy S8, Android 9*.
