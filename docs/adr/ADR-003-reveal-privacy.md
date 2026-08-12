# ADR-003: Reveal y privacidad como responsabilidad del servidor

## Status
Accepted

## Decision
El servidor sera authoritative para resolution y reveal. Las respuestas privadas no se expondran al cliente antes de que una ronda este resuelta y autorizada para reveal.

## Rationale
- protege invariants criticos del producto;
- evita leaks por errores de UI o clientes modificados;
- simplifica auditoria y pruebas de seguridad.

## Consequences
- el Game API trabajara preferentemente con RevealResult tras la resolucion;
- RevealEngine y ResolutionEngine seran componentes separados;
- las pruebas de seguridad y privacidad seran obligatorias en fases posteriores.
