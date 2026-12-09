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
