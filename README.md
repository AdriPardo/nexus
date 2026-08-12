# NEXUS

NEXUS es un private social game mobile-first para personas que ya tienen una relacion entre ellas: pareja, amigos o participantes de una party temporal.

## Stack

- Backend: Java 21, Spring Boot 3, Spring Security 6, PostgreSQL, Flyway, Gradle
- Mobile iOS: Swift, SwiftUI, Swift Concurrency
- Infra local: Docker Compose
- Testing: JUnit 5, Mockito-ready, Testcontainers, XCTest

## Estructura

```text
backend/         API y base arquitectonica del modular monolith
ios/             app SwiftUI con estructura App/Core/Features/Shared
infrastructure/  reservado para evolucion de despliegue y operacion
docs/adr/        decisiones arquitectonicas
.github/         CI
```

## Arranque local

### PostgreSQL

```bash
docker compose up -d
```

### Backend

```bash
cd backend
./gradlew bootRun
```

Health:

```bash
curl http://localhost:8080/actuator/health
```

## Tests

### Backend

```bash
cd backend
./gradlew test
```

### iOS

Generar proyecto y compilar en macOS:

```bash
cd ios
xcodegen generate
xcodebuild \
  -scheme Nexus \
  -destination 'platform=iOS Simulator,name=iPhone 16' \
  test
```
