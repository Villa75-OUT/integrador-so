# Protocolo Central–Sucursales

## Transporte

- TCP, puerto predeterminado 5050 (configurable).
- UTF-8.
- NDJSON: un objeto JSON por línea terminado en LF.
- Una conexión persistente por proceso de sucursal y una respuesta por pedido.

NDJSON sobre TCP evita conflictos con separadores en nombres de productos, permite responder aceptación/rechazo y extender campos sin cambiar el transporte. No requiere bibliotecas externas para Java.

## Identificadores canónicos

`ESTACIONAMIENTO`, `PIZZERIA`, `TIENDA_EQUIPOS_REDES`.

## Solicitud

```json
{"tipo":"PEDIDO","sucursal":"ESTACIONAMIENTO","id":"001","producto":"moto","cantidad":2}
```

Todos los campos son obligatorios; `tipo` debe ser `PEDIDO`, la sucursal debe ser canónica, ID y producto no pueden estar vacíos y cantidad debe ser entero positivo.

## Respuesta aceptada

```json
{"tipo":"RESPUESTA","sucursal":"ESTACIONAMIENTO","id":"001","estado":"ACEPTADO","mensaje":"Pedido encolado"}
```

## Rechazo por saturación

```json
{"tipo":"RESPUESTA","sucursal":"ESTACIONAMIENTO","id":"001","estado":"RECHAZADO","mensaje":"Cola de sucursal llena"}
```

## Error de validación

```json
{"tipo":"RESPUESTA","sucursal":"ESTACIONAMIENTO","id":"001","estado":"ERROR","mensaje":"Campo cantidad inválido"}
```

## Reglas de contrapresión

- Cada sucursal tendrá una cola acotada independiente.
- La admisión será no bloqueante con `offer`.
- Una cola llena produce rechazo inmediato, sin consumir capacidad de las otras.
- El Central registra fecha/hora, sucursal, ID, producto, cantidad y resultado.

## Compatibilidad

Los generadores existentes producen `ID;PRODUCTO;CANTIDAD`. El adaptador agrega la sucursal y convierte el pedido a NDJSON. Los ejemplos de este documento describen el contrato; no son evidencia de ejecución.
