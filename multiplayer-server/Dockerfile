FROM eclipse-temurin:17-jre
WORKDIR /app
COPY build/install/Project666MultiplayerServer/ ./
ENV PORT=8080
EXPOSE 8080
ENTRYPOINT ["/app/bin/Project666MultiplayerServer"]
