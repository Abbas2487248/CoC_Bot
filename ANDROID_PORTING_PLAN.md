# Android Port of the Original CoC Bot

## Scope

This branch ports the existing project to run on a physical Android phone. It is not a rewrite of the bot logic and it does not use the separate `android-native-prototype` branch as its base.

The original `src/attacker.py`, `src/upgrader.py`, and the decision loop in `src/coc_bot.py` are the behavior to preserve. The desktop device-control layer must be replaced with Android-native services.

## Findings from the original `main` branch

- `src/attacker.py` contains troop detection, attack flow, and deployment decisions.
- `src/upgrader.py` contains the building, laboratory, pet, and assistant upgrade flows.
- `src/coc_bot.py` coordinates the existing attack and upgrade classes.
- `src/utils.py` contains the platform boundary that must be isolated:
  - `ADB_Manager` creates adbutils, uiautomator2, and pyminitouch connections.
  - `Input_Handler` sends taps, swipes, and multi-touch commands through pyminitouch.
  - `Frame_Handler` captures frames through ADB and processes them with OpenCV.
  - `Emulator_Manager` starts, wakes, sleeps, and manages desktop emulator instances.
  - `start_coc()`, `stop_coc()`, and `update_coc()` use ADB shell commands.
- `src/launch.py` and `src/gui.py` use desktop process and GUI behavior that is not an Android app lifecycle.
- The current dependency list includes desktop/ADB packages and heavyweight image/OCR packages. Android compatibility must be tested package by package; the desktop requirements file cannot be installed unchanged in an APK.

## Target Android architecture

1. **Android app (Kotlin):** owns the app lifecycle, permissions, foreground execution, and user-facing controls.
2. **Screen capture adapter:** uses Android MediaProjection with explicit user consent and delivers frames in the RGB format expected by the Python image pipeline.
3. **Input adapter:** uses an enabled Android AccessibilityService to dispatch taps and gestures. It must not rely on an ADB server or pyminitouch.
4. **Python runtime:** embeds the original Python bot modules. The Android adapters provide the same small set of operations consumed by the existing bot logic.
5. **Game lifecycle adapter:** launches or checks the installed Clash of Clans package through Android APIs; no BlueStacks/MuMu manager is used on a physical phone.

## Porting phases

### Phase 1 — isolate the platform boundary
- Added `src/android_bridge.py`, a typed contract for RGB frame capture, normalized touch gestures, and game lifecycle operations. It intentionally fails if no real Android host is registered; it does not simulate successful control.
- Inventory every reference to ADB, pyminitouch, uiautomator2, emulator managers, desktop process control, and OS-specific sleep handling.
- Define stable capture/input/game-lifecycle interfaces.
- Keep attack and upgrade algorithms unchanged while replacing only calls behind those interfaces.

### Phase 2 — prove Android runtime compatibility
- Select and configure an Android-compatible Python embedding runtime.
- Verify the exact versions/builds of Python, NumPy, OpenCV, SciPy, Pillow, and RapidFuzz.
- Treat EasyOCR/PyTorch as a separate compatibility and size risk; do not make it a mandatory APK dependency until it is proven to build and run.
- Bundle the existing image/font assets and verify that asset loading works from Android app storage.

### Phase 3 — connect Android services
- Implement MediaProjection capture and AccessibilityService gestures.
- Add explicit permission/setup screens and clear status/error reporting.
- Keep the service lifecycle compliant with Android foreground-service and accessibility rules.

### Phase 4 — integrate and test the original bot
- Run import/startup checks first, then screenshot matching tests, then controlled input tests.
- Test attack and upgrade flows independently before enabling the continuous `CoC_Bot.run()` loop.
- Build a debug APK in CI and publish it only after the build and runtime checks pass.

## Important constraints

- A physical Android phone cannot run the original BlueStacks/MuMu desktop emulator manager against itself. The game is already installed on the phone; the bot must interact with that running app through Android APIs.
- MediaProjection requires user approval and may need to be re-authorized after service/process restarts.
- Accessibility interaction requires the user to explicitly enable the service in Android Settings.
- OpenCV/NumPy/SciPy and OCR native dependencies are the largest technical build risks. No APK or feature is considered working until verified on a real device.
- Automated gameplay may be restricted by Supercell's terms and can put the game account at risk.

## Safety of repository changes

All porting work is isolated on `android-port-original`. The original `main` branch is left unchanged. No pull request is merged automatically.
