# Android Game TCP Probe (test build)

This Android app starts a foreground service with two listeners:

- HTTP diagnostics on `127.0.0.1:18080`: `/health`, `/api/offline/profile`, `/api/offline/config`.
- Game-protocol TCP probe on `0.0.0.0:18081`.

The TCP probe implements the recovered 6-byte outer frame and message ID 3/4 heartbeat request/response. It deliberately closes a connection when it receives `CG_LOGIN` (message ID 1): account/token validation, role lists, character creation/selection, XOR keys for message IDs above 4, and scene/world gameplay are not implemented.

Port 18081 is an operator-selected test port, not a recovered production game port. The probe is useful for local/LAN transport tests only; it is not an original-client-compatible private server yet.

Build: `gradle --no-daemon :app:assembleDebug` (CI installs the Android SDK).
