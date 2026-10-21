# integrador-so


# Proyecto Integrador - Servidor Central Multi-Sucursal

## Integrantes del Equipo
* **[Jose Daniel Villa Elicea]** - Dominio: Estacionamiento
* **[Jose Jafed Bautista Garcia ]** - Dominio: Pizzeria
* **[Jose Daniel Avalos Saldana]** - Dominio: Tienda de equipos de redes

## 1. Demostración de Procesos (Semanas 1 y 2)
Las tres sucursales están corriendo en paralelo en la misma máquina. La evidencia gráfica se encuentra en el archivo `procesos.png` (o `.jpg`) en este repositorio.
* **PID Sucursal 1 (Estacionamiento):** []
* **PID Sucursal 2 (Pizzeria):** []
* **PID Sucursal 3 (Tienda de equipos de redes):** []

## 2. Acuerdos del Equipo
Para que las tres sucursales puedan conectarse y comunicarse correctamente con el Servidor Central, establecimos los siguientes parámetros unificados:

### Formato de línea de pedido
Acordamos utilizar el formato `ID;PRODUCTO;CANTIDAD;SUCURSAL` separado por punto y coma (`;`).

### Modelo de concurrencia
Elegimos un **Pool de hilos con tamaño fijo (FixedThreadPool de 4 hilos)**. Se eligió este argumento porque limita el número máximo de cajeros (o conexiones por socket en la Unidad 6) procesados simultáneamente. Esto previene que un pico masivo de peticiones sature el CPU o agote la memoria RAM del servidor mediante la creación descontrolada de hilos (`nlwp`).

### Orden global de candados
Para evitar interbloqueos (deadlocks) en el Servidor Central, todos los hilos respetarán estrictamente el siguiente orden de adquisición de bloqueos:
1. Candado sobre `GestorInventario` (sincronización de existencias).
2. Candado sobre `ServidorPedidos.class` (sincronización de contadores globales y reportes).
*Regla: Ningún hilo puede solicitar el candado 1 si ya sostiene el candado 2.*

## 3. Discusión Teórica y Secciones Críticas

**A. ¿Qué ventaja tiene que cada sucursal sea un proceso independiente frente a hacer un solo programa gigante que atienda las tres?**
La principal ventaja es el **aislamiento y la tolerancia a fallos**. Al ser procesos independientes, cada sucursal tiene su propio espacio de direcciones en memoria. Si una sucursal sufre un error crítico (como un fallo de segmentación) o se cierra de golpe, el sistema operativo aísla el fallo; el Servidor Central y las demás sucursales seguirán operando sin interrupción. En un programa gigante, un error fatal en una sucursal tiraría todo el sistema.

**B. Si cada sucursal tiene su propio inventario en su propio proceso, ¿hay condición de carrera entre sucursales?**
**No hay condición de carrera entre ellas**. Al ser procesos distintos (concepto de la Semana 3), el sistema operativo le asigna a cada uno un espacio de direcciones de memoria virtual completamente separado. Al no compartir memoria física ni variables globales, es imposible que los hilos de la sucursal A modifiquen o corrompan simultáneamente los datos de la sucursal B.

**C. Cuando el Servidor Central reciba pedidos de las tres sucursales al mismo tiempo, ¿qué van a compartir esos hilos y qué no?**
* **SÍ comparten** los recursos ubicados en el *Heap* del proceso central: el objeto global del inventario, los contadores estadísticos (`piezasVendidas`, `ventasConfirmadas`) y los descriptores de archivos/sockets.
* **NO comparten** el *Stack* (pila): cada hilo mantiene sus propias variables locales de ejecución (como el ID del pedido actual, la cantidad solicitada o el nombre del hilo que está procesando la atención).

**D. Secciones críticas del Servidor Central**
Las secciones críticas identificadas que requieren protección mediante exclusión mutua (`synchronized`) en el Servidor Central son:
1. Las operaciones de consulta y descuento de stock en el inventario global (`GestorInventario`).
2. Las operaciones aritméticas sobre los contadores estadísticos globales (`piezasVendidas`, pedidos totales).
J
