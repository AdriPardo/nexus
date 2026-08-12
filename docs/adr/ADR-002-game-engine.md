# ADR-002: Game Engine comun para Couple, Group y Party

## Status
Accepted

## Decision
Couple, Group y Party no tendran motores separados. Se construira un Game Engine comun configurado por contexto y modo.

## Rationale
- evita duplicacion de reglas;
- permite reutilizar rounds, prompts, answers, resolution y reveal;
- preserva coherencia de producto y privacidad.

## Consequences
- las experiencias son configuraciones del motor;
- las reglas de reveal y resolution seran componentes separados;
- no se implementa el motor en Phase 0, solo se documenta la direccion.
