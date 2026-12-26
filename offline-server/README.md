# OfflineServer (test stub)

This Android app binds only to 127.0.0.1:18080 and exposes:
- GET /health
- GET /api/offline/profile
- GET /api/offline/config

This is a local diagnostic/mock service only. It does not implement the game's proprietary protocol, login, VIP entitlement, coin balances, recharge, payment verification, or online gameplay. Values are clearly marked local-test placeholders and must not be treated as official game data.

Build: `./gradlew :app:assembleDebug` (Gradle wrapper is supplied by CI).
