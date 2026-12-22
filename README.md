# Matrix Unlock

Green Matrix letters burst from the fingerprint sensor when you unlock, then fade out to show your screen. An LSPosed module for rooted Android phones.

> [!WARNING]
> **Tested on only two phones.** See [What has been tested](#what-has-been-tested).
> It runs inside System UI, the app that draws your lock screen. On another phone or ROM it may do nothing, crash the lock screen, or stop the phone from starting.
> Back up first, and know how to turn modules off without the screen. Provided as is, with no warranty. You use it at your own risk, and the author is not responsible for data loss, boot loops or damaged devices.

![Matrix Unlock frames, left to right from start to end](preview.png)

(Test frames drawn by a phone's graphics chip over a sample background.)

It replaces the ROM's fingerprint ripple and takes about 0.45 seconds. It plays only where the ROM would show that ripple, not when you unlock with a PIN, pattern or password.

## What has been tested

| Phone | ROM | Root | Sensor | Result |
|---|---|---|---|---|
| Poco F3 | crDroid 13.2, Android 17 | KernelSU, Zygisk Next 1.5.2, LSPosed 2.2.3 | Side | **Works** (1.2) |
| Poco F1 | Infinity X, Android 17 | ReSukiSU, Zygisk Next 1.5.3, LSPosed 2.2.3 | Rear | **Works** (1.0 and 1.1 seen working) |

**Not tested at all:** Magisk, APatch, other ROMs, stock ROMs (MIUI, HyperOS, One UI, Pixel), other Android versions, under-display fingerprint sensors, face unlock, tablets, foldables, and long-term use. Testing so far covers a short period on one phone of each model.

## Risks

- **The phone may not start, or the lock screen may keep crashing.** Have a backup and a working recovery.
- **ROM updates can break it.** Turn it off before updating, and try it again afterwards.
- **Root itself has risks:** weaker security, possible loss of warranty, and apps that refuse to run.
- **Flashing:** the letters change quickly. Avoid it if you are sensitive to flashing lights.
- It runs inside System UI, the app that draws the lock screen, status bar and notifications. A serious bug there affects all of them.
- It is designed to return to the normal ripple after an error, and to stay off if System UI stops twice while drawing. **Neither has been tested with a real failure.**
- **Banking, payment and game apps may detect LSPosed** and stop working, even if they worked with root before.
- LSPosed is a separate project. Its installer printed "Sending telemetry" when we installed it. We do not know what it sends.
- Google Play Protect may ask you to confirm the install, because the app is not from the Play Store.
- Green letters can be hard to see on white or very bright screens.

**Battery:** expected to be small, because nothing runs between animations. This is an estimate and has not been measured.

## Install

1. Back up your data.
2. Install Zygisk Next and LSPosed from their official pages, then restart.
3. Install `matrix-unlock-1.2.apk`.
4. In LSPosed, turn on **Matrix Unlock** with only **System UI** ticked.
5. Make sure the ROM's fingerprint **ripple effect** is on, then restart.

## If something goes wrong

- **The phone does not start:** hold the power button to force a restart, then press volume down repeatedly while it starts. KernelSU's safe mode should turn all modules off.
- **The lock screen keeps crashing, but USB debugging works:** run `adb uninstall local.unlockfx`, then restart.
- **To remove it:** uninstall the app and restart.

## Speed

About 0.45 s, or shorter if *Developer options > Animator duration scale* is below about 0.56. With animations turned off, it does not play.

## How it works

The module draws its own shader in place of the ripple in System UI's `AuthRippleView`. No system file is modified. The source is in `src/`, built with `src/build.sh`.

## Credits

- The `hash` function is based on "Hash without Sine" by Dave Hoskins (MIT).
- The letter shapes are drawn from DejaVu Sans Mono.
- It needs [LSPosed](https://github.com/LSPosed/LSPosed) and [Zygisk Next](https://github.com/Dr-TSNG/ZygiskNext). Neither is included here.
