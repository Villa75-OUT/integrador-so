# Servidor Central

Clases del servicio central:
- `ServidorCentral.java`: acepta conexiones TCP, crea colas independientes y ejecuta Round Robin.
- `ConexionSucursal.java`: recibe pedidos NDJSON y responde aceptación/rechazo.
- `PedidoCentral.java`: modelo común del pedido.

La compilación de este bloque está aislada de las clases de los proyectos individuales para evitar conflictos de nombres. Ejecutar `./scripts/compilar.sh` desde la raíz.
