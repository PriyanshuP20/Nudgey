# Nudgey backend — colocated in this repo by design (R-10 override, 2026-10-31):
# the Render web service binds this repo with rootDir="" and dockerfilePath
# "./Dockerfile", so the backend Dockerfile lives at the repository root and
# builds only the `backend/` subtree. Spec: docs/tasks/task_8/architecture.md §12.
FROM eclipse-temurin:21-jdk AS build
WORKDIR /build
COPY backend/gradlew ./
COPY backend/gradle ./gradle
COPY backend/settings.gradle.kts backend/build.gradle.kts ./
COPY backend/src ./src
RUN chmod +x gradlew && ./gradlew --no-daemon installDist

FROM eclipse-temurin:21-jre AS runtime
WORKDIR /app
ENV PORT=8080
COPY --from=build /build/build/install/nudgey-backend/ ./
EXPOSE 8080
CMD ["./bin/nudgey-backend"]
