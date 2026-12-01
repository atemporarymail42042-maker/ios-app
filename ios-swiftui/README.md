# Smart App (SwiftUI iOS Version)

This directory contains a complete, standalone **SwiftUI (iOS 17+)** port of **Smart App** designed for manual multi-browser usage on iPhone without needing a Mac to compile.

## Features Included
- **Multi-Browser Isolation**: Each browser (`Browser 1`, `Browser 2`, ...) runs in its own `WKWebsiteDataStore(forIdentifier:)` container (cookies, storage, and logins never leak between browsers).
- **Isolated Telegram Web Sheet (`TG`)**: Dedicated persistent container for `https://web.telegram.org/k/`.
- **Device & UA Switching (`New Device` / `Phones / UA`)**: Switch across modern iPhone (iOS 16–18), Samsung, Pixel, Xiaomi, OnePlus, OPPO, Vivo, Nothing, Motorola, Windows, and macOS profiles, or paste a custom User-Agent.
- **Privacy Fingerprint Shield**: Document-start script spoofing `navigator`, `Screen`, `WebGL`, `Canvas`, and `AudioBuffer` deterministically per browser seed.
- **Cookie Tools**: One-tap copy all cookies, copy configurable target cookie key (default `sessionid`), and share/save `.txt` export via iOS Share Sheet.

## Free 7-Day iPhone Install (No Mac Required)
1. Upload the **contents inside `ios-swiftui/`** (including `project.yml`, `Sources/`, and `.github/workflows/build-ios-ipa.yml`) to a new GitHub repository.
2. Open the **Actions** tab on GitHub and run **Build SmartApp iOS IPA** (`macos-latest`).
3. Download the **`SmartApp-iOS-Unsigned-IPA`** artifact and unzip **`SmartApp-iOS-Unsigned.ipa`**.
4. Install **Sideloadly** (or **AltStore**) on Windows/Mac, connect your iPhone, drag in the `.ipa`, and sign it with your free Apple ID (valid for 7 days, free to re-sign weekly).
5. On iPhone go to **Settings > General > VPN & Device Management** and **Trust** your Apple ID profile.
