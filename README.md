# niagara-outdated-fix

A standalone Classic Xposed Framework module for Android 7 (Nougat) that suppresses the local build-expiration flag inside Niagara Launcher (`bitpit.launcher`) without altering system time APIs or affecting home screen clock and calendar widgets.

## Overview

Older builds of Niagara Launcher include an offline, hardcoded build-age check that displays an outdated-version notice and restricts certain online features once a fixed time threshold passes. Globally spoofing `System.currentTimeMillis()` per app breaks home screen date, clock, and calendar displays rendered within the same launcher process.

This module uses runtime method hooking via the Xposed Bridge API to reset the internal expiration boolean state during object initialization while leaving all system and application time providers unmodified.

## Technical Details

- **Target Package:** `bitpit.launcher`
- **Framework Requirement:** Classic Xposed Framework (API v82+) on Android 7.0–7.1.2 (SDK 24–25)
- **Hook Mechanism:** Post-constructor field reset (`XC_MethodHook`) targeting the launcher's internal version-state flag so the `LauncherOutdated` UI state is not entered.
- **Clock Isolation:** Does not hook `java.lang.System`, `android.os.SystemClock`, or `PackageManager` timestamps.

## Installation & Usage

1. Download the compiled APK from the repository's **Actions** artifacts or **Releases** page.
2. Install the APK on a rooted Android 7 device with Classic Xposed Framework installed.
3. Open **Xposed Installer** -> **Modules** and enable **Niagara Outdated Fix**.
4. Reboot the device and verify under **Xposed Installer** -> **Logs** that the hook initialized cleanly.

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
