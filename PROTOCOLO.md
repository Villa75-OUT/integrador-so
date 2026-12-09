# Protocolo Central–Sucursales

## Transporte y formato

- TCP, puerto predeterminado 5050.
- Codificación UTF-8.
- NDJSON: un objeto JSON por línea terminado en LF.
- Una conexión persistente por proceso de sucursal y una respuesta por pedido.

## Sucursales válidas

- `ESTACIONAMIENTO`
- `FARMACIA`
- `TIENDA_EQUIPOS_REDES`

## Solicitud

```json
{"tipo":"PEDIDO","sucursal":"ESTACIONAMIENTO","id":"E001","producto":"motocicleta","cantidad":1}
```

Campos obligatorios: `tipo` = `PEDIDO`, sucursal canónica, ID y producto no vacíos, cantidad entero positivo.

## Respuesta

```json
{"tipo":"RESPUESTA","sucursal":"ESTACIONAMIENTO","id":"E001","estado":"ACEPTADO","mensaje":"Pedido encolado"}
```

Estados: `ACEPTADO`, `RECHAZADO` (cola llena) y `ERROR` (datos inválidos o sucursal no válida).

La aceptación significa que el Central admitió el pedido en la cola, no que el inventario ya haya confirmado la venta.

## Contrapresión

Cada sucursal tiene una cola `ArrayBlockingQueue` independiente con capacidad configurable. La admisión usa `offer` no bloqueante. Una cola llena se rechaza sin ocupar la capacidad de las otras.

## Planificación

El hilo planificador recorre las sucursales en orden circular y toma como máximo un pedido por turno de cada cola no vacía (Round Robin). Cada sucursal mantiene FIFO dentro de su cola.

## Compatibilidad

Los clientes adaptadores leen `ID;PRODUCTO;CANTIDAD`, agregan el identificador de sucursal y envían NDJSON. Los ejemplos de este documento son mensajes de prueba, no evidencia de ejecución.
