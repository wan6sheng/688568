# Android Game TCP Probe (test build)

This Android app starts a foreground service with two listeners:

- HTTP diagnostics on `127.0.0.1:18080`: `/health`, `/api/offline/profile`, `/api/offline/config`.
- Game-protocol TCP probe on `0.0.0.0:18081`.

The TCP probe implements the recovered 6-byte outer frame, message ID 3/4 heartbeat, and an opt-in-style local test login response for message ID 1. It accepts non-empty account name/token without official SDK validation and returns `GC_LOGIN_RET(result=0)` with an empty role list. Role creation/selection, scene/world gameplay and later encrypted message handlers are not implemented.

Port 18081 is an operator-selected test port, not a recovered production game port. The probe is useful for local/LAN transport tests only; it is not an original-client-compatible private server yet.

Build: `gradle --no-daemon :app:assembleDebug` (CI installs the Android SDK).
