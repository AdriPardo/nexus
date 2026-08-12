# ADR-001: Modular Monolith

## Status
Accepted

## Decision
El backend se construye como modular monolith con orientacion hexagonal por modulo.

## Rationale
- evita complejidad operacional prematura;
- mantiene separacion de dominio, aplicacion, infraestructura y API;
- permite evolucionar a modulos mas ricos sin reescritura.

## Consequences
- una sola aplicacion Spring Boot inicialmente;
- limites modulares protegidos por convencion y futuras pruebas de arquitectura;
- integraciones async futuras se mantienen in-process al inicio.
