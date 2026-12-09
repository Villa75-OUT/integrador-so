# Bitácora del equipo — Semanas 10 a 14

> Registrar resultados medidos únicamente después de ejecutar las pruebas.

## Semana 10 — Planificación central
- Implementado en este bloque: colas independientes y planificador Round Robin.
- Pendiente: comparación experimental contra cola global con cargas 100, 20 y 5; medir esperas y documentar resultados.
- Evidencia prevista: `evidencias/planificacion_central.txt`.

## Semana 11 — Memoria
- Pendiente: ejecutar los cuatro procesos, obtener VmRSS y `free -h`, y justificar la ubicación de catálogos en una máquina de 8 GB.
- Evidencia prevista: `evidencias/memoria_sistema.txt`.

## Semana 12 — Contrapresión
- Implementado: colas acotadas por sucursal y rechazo no bloqueante cuando una cola está llena.
- Pendiente: ejecutar prueba de saturación de una sucursal, registrar ocupación/rechazos y demostrar continuidad de las otras.
- Evidencia prevista: `evidencias/contrapresion.txt`.

## Semana 13 — Recibos y registro consolidado
- Implementado: log consolidado `datos/central.log` y recibos individuales por sucursal en `recibos/`.
- Pendiente: validar persistencia y auditar apertura/cierre de descriptores con una ejecución.

## Semana 14 — Costo de entrada/salida
- Pendiente: medir con `strace -c` los cuatro procesos y guardar resultados.
- Evidencia pendiente.

## Decisiones
- Protocolo: TCP + NDJSON UTF-8.
- Colas independientes con capacidad configurable; valor predeterminado 50.
- Planificador Round Robin; FIFO dentro de cada sucursal.
- Pool de conexiones fijo de cuatro hilos con cola acotada de 64 conexiones en espera.
- No se registran cifras ni evidencias hasta obtenerlas en una ejecución real.
