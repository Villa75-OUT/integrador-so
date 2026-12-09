# Bitácora del equipo — Semanas 10 a 14

> Registrar únicamente actividades realizadas y resultados observados. No incluir mediciones ni pruebas no ejecutadas.

## Semana 10 — Planificación central
Objetivo: comparar cola global contra colas por sucursal con Round Robin usando cargas 100, 20 y 5.
- Estado: pendiente de implementación y medición.
- Evidencia prevista: `evidencias/planificacion_central.txt`.
- Resultados: pendientes.

## Semana 11 — Memoria
Objetivo: medir VmRSS de los cuatro procesos, registrar `free -h` y justificar dónde vive el catálogo para una máquina de 8 GB.
- Estado: pendiente de ejecución.
- Evidencia prevista: `evidencias/memoria_sistema.txt`.
- Decisión sobre catálogos: pendiente.

## Semana 12 — Contrapresión
Objetivo: saturar una sucursal y comprobar que las otras continúan procesando.
- Estado: pendiente de implementación y prueba.
- Evidencia prevista: `evidencias/contrapresion.txt`.
- Capacidad, ocupación y rechazos: pendientes.

## Semana 13 — Recibos y registro consolidado
Objetivo: generar recibos por sucursal, mantener registro consolidado y revisar apertura/cierre de descriptores.
- Estado: pendiente de implementación.
- Evidencia: pendiente.

## Semana 14 — Costo de entrada/salida
Objetivo: medir E/S con `strace -c` sobre los cuatro procesos.
- Estado: pendiente de ejecución.
- Evidencia: pendiente.

## Acuerdos
- Protocolo: TCP + NDJSON UTF-8, descrito en `PROTOCOLO.md`.
- Fuentes separadas por carpeta de sucursal.
- Evidencias solo después de ejecutar pruebas reproducibles.
- Commits al terminar cada bloque completo.
