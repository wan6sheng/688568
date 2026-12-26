# Android Game TCP Probe (test build)

This Android app starts a foreground service with two listeners:

- HTTP diagnostics on `127.0.0.1:18080`: `/health`, `/api/offline/profile`, `/api/offline/config`.
- Game-protocol TCP probe on `0.0.0.0:18081`.

The TCP probe uses the recovered 6-byte frame and XOR key, handles message ID 3/4 heartbeat, accepts non-empty account name/token in local test mode, returns `GC_LOGIN_RET` with in-memory roles, and handles encrypted `CG_CREATE_ROLE`/`GC_CREATE_ROLE_RET` and `CG_SELECT_ROLE`/`GC_SELECT_ROLE_RET`. It does not validate official SDK tokens. Roles are kept in memory and are lost when the service stops. Scene entry, world bootstrap, NPC/player spawn, combat and multiplayer world synchronization are not implemented.

Port 18081 is an operator-selected test port, not a recovered production game port. The probe is useful for local/LAN transport tests only; it is not an original-client-compatible private server yet.

Build: `gradle --no-daemon :app:assembleDebug` (CI installs the Android SDK).
