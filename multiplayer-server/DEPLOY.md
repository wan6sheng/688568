# Deployment notes

This prototype can be run on a Linux VPS with Java 17 or Docker.

## Build distribution
`gradle --no-daemon clean installDist`

## Run directly
`PORT=8080 ./build/install/Project666MultiplayerServer/bin/Project666MultiplayerServer`

## Docker
After building the distribution:
`docker compose up --build -d`

Check:
`curl http://127.0.0.1:8080/health`

For internet deployment, put it behind a TLS reverse proxy and use `wss://`. Before real users: implement account authentication, abuse protection/rate limits, persistent storage, backups, structured logs, metrics, and server-authoritative game rules. The current prototype is for trusted test devices only.
