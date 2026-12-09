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

- Implementado: colas acotadas independientes por sucursal y rechazo no bloqueante cuando una cola está llena.
- Validación ejecutada el 09/12/2026 con capacidad de 3 pedidos por sucursal y demora de 1500 ms.
- Estacionamiento: 12 enviados, 4 aceptados y 8 rechazados.
- Farmacia: 2 enviados y 2 aceptados.
- Tienda de redes: 2 enviados y 2 aceptados.
- Se procesaron los 8 pedidos aceptados.
- Se comprobó que la saturación de Estacionamiento no impidió recibir pedidos de las otras sucursales.
- Se verificó el apagado ordenado del servidor.
- Evidencia: `evidencias/contrapresion.txt`.

## Semana 13 — Recibos y registro consolidado

- Implementado: registro consolidado `datos/central.log` y recibos individuales por sucursal.
- Validación ejecutada el 09/12/2026 con seis pedidos, dos por sucursal.
- Se generaron seis recibos y seis registros consolidados.
- Después del apagado y reinicio se conservaron los seis recibos y los seis registros.
- Descriptores iniciales: 6.
- Descriptores después de procesar los pedidos: 6.
- No se observó acumulación de descriptores durante la prueba.
- Se verificó el apagado ordenado del servidor.
- Evidencia: `evidencias/persistencia_descriptores.txt`.

## Semana 14 — Costo de entrada/salida

- Se utilizó `strace 6.19` con la opción `-f -c`.
- Se midieron el servidor central y los tres adaptadores.
- Se enviaron dos pedidos por sucursal.
- Los seis pedidos quedaron registrados como procesados.
- Se recopilaron cantidad de llamadas al sistema, tiempo acumulado y errores reportados.
- Se identificó que `futex` concentró la mayor parte del tiempo medido.
- Se elaboró el análisis comparativo de los cuatro procesos.
- Evidencia: `evidencias/costo_entrada_salida.txt`.

## Decisiones
- Protocolo: TCP + NDJSON UTF-8.
- Colas independientes con capacidad configurable; valor predeterminado 50.
- Planificador Round Robin; FIFO dentro de cada sucursal.
- Pool de conexiones fijo de cuatro hilos con cola acotada de 64 conexiones en espera.
- No se registran cifras ni evidencias hasta obtenerlas en una ejecución real.


## Validación de integración inicial — 09/12/2026

Se ejecutó `./scripts/prueba-integracion.sh` en Ubuntu.

Resultados observados:
- Compilación del servidor central y los tres adaptadores completada correctamente.
- Conexión TCP exitosa desde Estacionamiento, Farmacia y Tienda de equipos de redes.
- Se enviaron seis pedidos de prueba: dos por sucursal.
- Los seis pedidos recibieron respuesta `ACEPTADO`.
- El servidor procesó los seis pedidos y registró su estado como `PROCESADO`.
- Se generaron seis recibos individuales, organizados por sucursal.
- Se generó el registro consolidado `datos/central.log`.

Archivos generados:
- `recibos/estacionamiento/E001.txt`
- `recibos/estacionamiento/E002.txt`
- `recibos/farmacia/F001.txt`
- `recibos/farmacia/F002.txt`
- `recibos/tienda_equipos_redes/R001.txt`
- `recibos/tienda_equipos_redes/R002.txt`

Se inspeccionó un recibo de cada sucursal y se verificaron sus campos: sucursal, ID, producto, cantidad y estado.

Alcance de esta validación:
- Se comprobó la comunicación y el procesamiento básico.
- Todavía no se ha demostrado la planificación Round Robin bajo carga concurrente.
- Sigue pendiente probar la saturación de las colas y los rechazos.
- Sigue pendiente auditar la persistencia y los descriptores de archivos.