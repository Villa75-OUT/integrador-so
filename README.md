# Proyecto Integrador — Servidor Central Multi-Sucursal

## Equipo y dominios

| Integrante | Dominio | Carpeta |
|---|---|---|
| José Daniel Villa Elicea | Estacionamiento | `sucursales/estacionamiento/` |
| José Jafed Bautista García | Farmacia | `sucursales/farmacia/` |
| José Daniel Avalos Saldaña | Tienda de equipos de redes | `sucursales/tienda-redes/` |

Códigos en `equipo.csv`.

## Arquitectura

- `src/`: servidor central y clases compartidas.
- `sucursales/<dominio>/`: código y datos de cada proyecto individual.
- `datos/central.log`: registro consolidado generado por el Central.
- `recibos/<sucursal>/`: recibos individuales generados por el Central.
- `evidencias/`: resultados de pruebas integradas.
- `scripts/`: compilación y prueba básica del protocolo.

## Protocolo

TCP, UTF-8 y NDJSON: un objeto JSON por línea. Los identificadores válidos son `ESTACIONAMIENTO`, `FARMACIA` y `TIENDA_EQUIPOS_REDES`. El contrato completo está en `PROTOCOLO.md`.

## Compilar

Requisito: JDK 17 o superior.

```bash
chmod +x scripts/*.sh
./scripts/compilar.sh
```

El script compila el servidor central y el adaptador de cada sucursal, sin mezclar las clases históricas de los proyectos individuales que tienen nombres repetidos.

## Ejecutar el sistema completo

Desde la raíz del repositorio:

**Terminal 1 — servidor central**
```bash
java -cp build/central ServidorCentral 5050 50 20
```

Argumentos: puerto, capacidad máxima por cola de sucursal y demora simulada de atención en milisegundos. Valores predeterminados: 5050, 50 y 20.

**Terminal 2 — Estacionamiento**
```bash
printf 'E001;motocicleta;1\nE002;automovil;2\n' | java -cp build/estacionamiento ClienteSucursal 127.0.0.1 5050 ESTACIONAMIENTO
```

**Terminal 3 — Farmacia**
```bash
printf 'F001;paracetamol;2\nF002;ibuprofeno;1\n' | java -cp build/farmacia ClienteSucursal 127.0.0.1 5050 FARMACIA
```

**Terminal 4 — Tienda de redes**
```bash
printf 'R001;router;1\nR002;switch;2\n' | java -cp build/tienda-redes ClienteSucursal 127.0.0.1 5050 TIENDA_EQUIPOS_REDES
```

Para detener el Central, usar Ctrl+C en la terminal 1. Los clientes también pueden recibir datos desde los generadores existentes mediante tuberías, siempre que produzcan líneas `ID;PRODUCTO;CANTIDAD`.

## Prueba automatizada básica

```bash
./scripts/prueba-integracion.sh
```

La prueba levanta el Central, conecta los tres adaptadores, envía pedidos de ejemplo y muestra el log y los recibos. Los pedidos son datos sintéticos de prueba, no ventas reales.

## Archivos generados

- `datos/central.log`: una línea por pedido procesado.
- `recibos/estacionamiento/`, `recibos/farmacia/`, `recibos/tienda_equipos_redes/`: recibos de texto por pedido.
- `logs/central-salida.txt`: salida de la prueba automatizada (no se versiona).

## Alcance de este bloque

Se implementó comunicación TCP, validación de pedidos, colas acotadas independientes, respuesta inmediata y planificación Round Robin en un hilo central. La integración del inventario/venta de cada sucursal, comparación de algoritmos para semana 10, mediciones de memoria, saturación formal, descriptores y `strace` quedan para bloques siguientes.


## Ejecución del sistema

### 1. Compilar el proyecto

Desde la raíz del repositorio, ejecutar:

```bash
./scripts/compilar.sh
```

Este script compila el servidor central y los tres adaptadores de sucursal. Los archivos compilados se organizan dentro del directorio `build/`.

### 2. Iniciar el servidor central

El servidor central recibe pedidos mediante conexiones TCP y los distribuye según la política de planificación seleccionada.

Ejecutar:

```bash
java -cp build/central ServidorCentral [PUERTO] [CAPACIDAD] [DEMORA_MS] [POLITICA]
```

Los parámetros son:

| Parámetro | Descripción | Valor predeterminado |
|---|---|---|
| PUERTO | Puerto TCP de escucha | 5050 |
| CAPACIDAD | Capacidad máxima de cada cola de sucursal | 100 |
| DEMORA_MS | Tiempo de procesamiento simulado por pedido, en milisegundos | 20 |
| POLITICA | Algoritmo de planificación: `FIFO` o `RR` | RR |

Ejemplo con Round Robin:

```bash
java -cp build/central ServidorCentral 5050 100 20 RR
```

Ejemplo con FIFO:

```bash
java -cp build/central ServidorCentral 5050 100 20 FIFO
```

El servidor mostrará su PID, puerto, política de planificación y capacidad total de almacenamiento.

### 3. Conectar las sucursales

Con el servidor central en ejecución, abrir otras terminales y ejecutar el adaptador correspondiente a cada sucursal.

**Estacionamiento:**

```bash
java -cp build/estacionamiento ClienteSucursal 127.0.0.1 5050 ESTACIONAMIENTO
```

**Farmacia:**

```bash
java -cp build/farmacia ClienteSucursal 127.0.0.1 5050 FARMACIA
```

**Tienda de equipos de redes:**

```bash
java -cp build/tienda-redes ClienteSucursal 127.0.0.1 5050 TIENDA_EQUIPOS_REDES
```

Cada adaptador establece una conexión TCP con el servidor central y permite enviar pedidos mediante la entrada estándar.

### 4. Enviar pedidos

Los pedidos deben introducirse con el siguiente formato:

```text
ID;PRODUCTO;CANTIDAD
```

Ejemplos:

```text
E101;motocicleta;1
E102;automovil;2
```

El servidor responde a cada pedido indicando si fue aceptado o rechazado.

Las respuestas posibles incluyen:

- `ACEPTADO`: el pedido fue agregado a la cola correspondiente.
- `RECHAZADO`: la cola alcanzó su capacidad disponible.
- `ERROR`: el pedido presenta un problema de validación o duplicidad.

### 5. Ejecutar la prueba de integración

Para realizar una prueba básica de las tres sucursales, desde la raíz del repositorio ejecutar:

```bash
./scripts/prueba-integracion.sh
```

Este script compila el proyecto, inicia el servidor central, conecta los tres adaptadores y envía pedidos de prueba.

Al finalizar muestra la salida del servidor, el registro consolidado y los recibos generados.

### 6. Finalizar el servidor

Para apagar el servidor central, presionar:

```text
Ctrl + C
```

El servidor ejecuta su procedimiento de apagado ordenado, cierra las conexiones, espera a que termine el procesamiento pendiente y muestra las estadísticas finales.

### 7. Archivos generados

Durante la ejecución se generan o actualizan los siguientes archivos:

| Ruta | Contenido |
|---|---|
| `datos/central.log` | Registro consolidado de los pedidos procesados. |
| `recibos/estacionamiento/` | Recibos de los pedidos de estacionamiento. |
| `recibos/farmacia/` | Recibos de los pedidos de farmacia. |
| `recibos/tienda_equipos_redes/` | Recibos de los pedidos de tienda de redes. |
| `logs/central-salida.txt` | Salida del servidor durante la prueba de integración. |

**Nota:** Los registros y recibos se conservan entre ejecuciones. Los identificadores de pedidos deben ser únicos para evitar duplicidades o sobrescritura de recibos.