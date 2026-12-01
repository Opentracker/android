# RJ VPN Android

Android WebView shell for the supplied RJ VPN HTML interface.

## Build
Run the GitHub Actions workflow **Build RJ VPN APK** manually, or push to `rjvpn-android-rebuild`. Download the `RJ-VPN-debug-apk` artifact from the workflow run.

## Important
This first build implements Android's explicit VPN consent flow and an ongoing foreground status notification. It does **not** create a functioning VPN tunnel. The server cards/protocol names in the supplied HTML are UI selections only until real, authorized VPN server endpoints and a tunnel implementation are configured. No carrier-bypass or free-data capability is provided.

Build trigger: 2026-12-01
