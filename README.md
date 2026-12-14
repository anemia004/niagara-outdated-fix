# niagara-outdated-fix

An Xposed Framework module designed primarily for **legacy devices running below Android 8.0 (Android 7.1 Nougat and older)** to keep compatible older builds of Niagara Launcher (`bitpit.launcher`) usable without the persistent "outdated version" banner appearing on your home screen—while also working on newer Android versions with backward-compatible Xposed implementations.

## Overview

Modern releases of Niagara Launcher require Android 8.0 (Oreo) or higher, leaving devices on Android 7.1 and below reliant on older compatible APKs. However, those legacy builds include an offline, hardcoded build-age check that displays a persistent outdated-version notice on the home screen and restricts certain online features once a fixed date threshold passes.

Common workarounds such as per-app time spoofing (`System.currentTimeMillis()`) break home screen clock, date, and calendar displays rendered inside the launcher process. This module solves the issue cleanly by resetting the launcher's internal expiration boolean state at runtime while leaving all system and application time providers unmodified.

## Compatibility & Technical Details

- **Primary Focus (Legacy Android):** Built for devices running **less than Android 8.0** (Android 5.0–7.1) with **Classic Xposed Framework (API v82+)** so older hardware can continue running compatible Niagara Launcher builds without update nagging.
- **Newer Android Devices:** Also works on **Android 8.0+** devices running backward-compatible Xposed frameworks (such as **LSPosed** or **EdXposed**) if you prefer using an older Niagara Launcher APK without the outdated banner.
- **Target Package:** `bitpit.launcher`
- **Hook Mechanism:** Post-constructor and expiration-check `XC_MethodHook` callbacks that clear the internal build-expiration boolean flag so the `LauncherOutdated` UI state is not entered.
- **Clock Isolation:** Does not hook `java.lang.System`, `android.os.SystemClock`, or `PackageManager` timestamps.

## Tested Devices

- **Samsung (`j2xlte`)** — Android 7.1.2 custom ROM (Classic Xposed)
- **Oppo (`OP4C7D`)** — Stock Android 9 (LSPosed / modern Xposed)

## Installation & Usage

1. Download the signed APK from the repository's **Releases** page (or **Actions** build artifacts).
2. Install the APK on a rooted Android device with Xposed Framework installed.
3. Enable the module in your Xposed manager:
   - **Classic Xposed (Android 7.1 and below):** Open **Xposed Installer** -> **Modules**, check **Niagara Outdated Fix**, and reboot the device.
   - **LSPosed / EdXposed (Android 8.0+):** Enable **Niagara Outdated Fix**, ensure **Niagara Launcher** (`bitpit.launcher`) is selected in the module scope, and force-stop Niagara Launcher or reboot.
4. Verify in your Xposed manager logs that `com.niagarafix.MainHook` loaded without errors.

## Disclaimer & Legal Notice

- **Independent Project:** This software is an independent, third-party interoperability modification created for personal, educational, and accessibility purposes on legacy hardware no longer supported by current upstream releases. It is not affiliated with, endorsed by, sponsored by, or connected to Niagara Launcher or its developers.
- **Trademarks:** "Niagara Launcher" and all related names, marks, and package identifiers (`bitpit.launcher`) are trademarks or property of their respective owners and are referenced solely for identification and compatibility purposes.
- **No Piracy / No Paid Feature Bypass:** This module solely suppresses the local client-side outdated-version prompt on legally obtained, unmodified builds of the free launcher. It does not unlock paid "Niagara Pro" features, bypass server-side entitlement checks, or redistribute proprietary application binaries or source code.
- **Use at Your Own Risk:** Modifying application runtime behavior on rooted devices carries inherent risks, including application instability or unexpected behavior. No warranty is provided.

## License

Copyright (C) 2026 anemia004

This program is free software: you can redistribute it and/or modify it under the terms of the **GNU General Public License as published by the Free Software Foundation, either version 3 of the License**, or (at your option) any later version.

This program is distributed in the hope that it will be useful, but **WITHOUT ANY WARRANTY**; without even the implied warranty of **MERCHANTABILITY** or **FITNESS FOR A PARTICULAR PURPOSE**. See the GNU General Public License for more details.

You should have received a copy of the GNU General Public License along with this program (see the `LICENSE` file in this repository). If not, see <https://www.gnu.org/licenses/>.
