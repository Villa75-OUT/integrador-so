# Proyecto Integrador — Servidor Central Multi-Sucursal

## Equipo y dominios acordados

| Integrante | Dominio | Carpeta |
|---|---|---|
| José Daniel Villa Elicea | Estacionamiento | `sucursales/estacionamiento/` |
| José Jafed Bautista García | Pizzería (catálogo pendiente de validar) | `sucursales/pizzeria/` |
| José Daniel Avalos Saldaña | Tienda de equipos de redes | `sucursales/tienda-redes/` |

Los códigos de equipo se conservan en `equipo.csv`.

## Estructura

- `src/`: servidor central y componentes compartidos.
- `sucursales/estacionamiento/`: fuentes principales y catálogo de Villa.
- `sucursales/pizzeria/`: fuentes principales, datos y scripts tomados de la **raíz** del repositorio de Bautista; no se tomó la subcarpeta `so-proyecto/`.
- `sucursales/tienda-redes/`: fuentes principales y catálogo de Avalos.
- `datos/central.log`: registro consolidado del Central.
- `evidencias/`: pruebas integradas.
- `BITACORA.md`: bitácora conjunta de semanas 10 a 14.

Las fuentes de cada sucursal se mantienen separadas para evitar colisiones entre clases Java con nombres iguales. Se copiaron las clases principales y catálogos necesarios; las pruebas auxiliares permanecen en sus repositorios de origen.

## Procedencia

- Villa: `Villa75-OUT/so-proyecto`, commit `f850b35a99b9f60606a39c39c29021f18d2c4c6f`.
- Avalos: `avalossaldanajosedaniel-hub/so-proyecto`, commit `5ac6cccb20124bf5aa00adbf82f3633fd7a98bb5`.
- Bautista: `elcafecitoconmokaautista/so-proyecto`, commit `aca28d2c9435c2775c0003925c393b27b3a8bfd1`.

## Observación pendiente sobre Bautista

Se incorporó la versión ubicada primero en la raíz del repositorio. Esa versión todavía identifica el negocio como **FarmaciaYa** y su catálogo contiene medicamentos, aunque el dominio acordado es **Pizzería**. No se inventó ni sustituyó el catálogo. Debe adaptarse antes de validar esa sucursal.

## Protocolo

Las sucursales se comunicarán con el Central mediante TCP usando NDJSON (un objeto JSON UTF-8 por línea). El contrato está en `PROTOCOLO.md`. Los generadores conservan el formato interno `ID;PRODUCTO;CANTIDAD`; cada adaptador agrega la identidad de sucursal y serializa NDJSON.

## Estado y ejecución

Este primer bloque incorpora las clases principales, catálogos y contrato de comunicación. El servidor central, adaptadores, colas por sucursal y pruebas integradas aún están pendientes. La compilación y ejecución integral se documentarán con comandos exactos después de implementar y probar los cuatro procesos; no se presentan comandos no verificados como funcionales.

## Acuerdos técnicos

- Todo el sistema se ejecutará desde un solo clon.
- Cada sucursal será un proceso independiente.
- El Central tendrá una cola acotada por sucursal y responderá con rechazo inmediato si está llena.
- El pool de conexiones tendrá cuatro hilos y una cola acotada.
- Se comparará cola global contra Round Robin con cargas 100, 20 y 5.
- Las evidencias se generarán con pruebas reproducibles, no con resultados estimados.
- Los commits se agruparán por bloques completos.
