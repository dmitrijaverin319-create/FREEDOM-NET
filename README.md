# FREEDOM NET

Android network diagnostics app with a black-and-red interface.

## Features
- Detects the active network type (Wi-Fi, mobile data, Ethernet).
- Checks HTTPS reachability and approximate response time for selected public endpoints.
- Opens Android's Private DNS settings.
- No root access, VPN service, traffic interception, or tracking.

## Important limitations
FREEDOM NET does not bypass all internet blocks or carrier restrictions. Private DNS may help with some DNS-level issues, but it cannot restore access when a service, IP address, protocol, or network route is blocked. Availability depends on Android version, device manufacturer, and network policy.

## Build
Open this repository in Android Studio or use the included GitHub Actions workflow to build a debug APK.

## Requirements
Android SDK 35; minimum Android API 23.
