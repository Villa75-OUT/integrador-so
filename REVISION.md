# Retroalimentacion

Esto lo llena el asesor despues de cada revision de avances (semanas 9, 14 y
17). Se ve haciendo un `git pull` normal del repositorio del equipo. No se
edita: crece con una seccion nueva en cada revision, las anteriores no se
borran.

Es retroalimentacion **del equipo completo**, sobre el sistema integrado. La
autoevaluacion entre pares es individual y anonima, y no vive aqui: cada
integrante la recibe por separado.

Los niveles son los de la rubrica de `evaluacion/proyecto_integrador`:
**Excelente**, **Bueno**, **Suficiente**, **Insuficiente**.

---

## Revision 1 (semana 9)

| Instrumento | Peso | Nivel |
|---|---|---|
| Evidencias | 45% | Insuficiente |
| BITACORA.md del equipo | 25% | Insuficiente |
| Preguntas | 20% | Excelente |
| Autoevaluacion entre pares | 10% | Insuficiente |

### Evidencias

Igual que el equipo 6: **no hay ninguna carpeta `src/`, ni código, ni
archivos de evidencia** más allá de un `datos/central.log`. El README trae
una discusión teórica completa y bien escrita (acuerdos de formato de
pedido, modelo de concurrencia, orden global de candados, análisis de
secciones críticas), pero nada de eso corre ni tiene un archivo de
evidencia detrás: no hay servidor, no hay prueba de carrera, no hay
`jstack`. Es la segunda situación de evidencia inexistente del grupo, al
mismo nivel que el equipo 6: no se trata del hueco de material sobre el
Servidor Central (ver incidencias comunes), sino de que no hay ningún
código ejecutándose en absoluto. Nota aparte: José Daniel Villa Elicea (el
representante) subió un archivo de autoevaluación de pares en su propio
`so-proyecto`, pero está vacío (0 líneas), así que cuenta como no
entregado.

### BITACORA.md del equipo

Existe un archivo `BITACORA.md`, pero sin código ni evidencia real que
respalde lo que describe, su contenido no se puede verificar como trabajo
real del equipo.

### Preguntas

Villa Elicea contestó Excelente. Los otros dos integrantes del equipo (José
Jafed Bautista García y José Daniel Avalos Saldaña) no tienen preguntas con
las que promediar directamente desde este bloque (ver sus bloques
individuales: Bautista obtuvo Suficiente). Con la información disponible, el
nivel del equipo en preguntas es Excelente por el desempeño individual de
quienes sí se evaluaron, aunque esto no compensa la ausencia total de
evidencia técnica.

### Para la siguiente revisión

Igual que el equipo 6: construir código real, aunque sea mínimo, y guardar
evidencia real de que corre. La discusión teórica del README está bien
pensada, pero sin un programa que la respalde no cuenta como evidencia del
proyecto integrador. El representante además debe volver a subir su archivo
de autoevaluación, que llegó vacío.

## Revision 2 (semana 14)

| Instrumento | Peso | Nivel |
|---|---|---|
| Evidencias | 45% | Bueno |
| BITACORA.md del equipo | 25% | Suficiente |
| Preguntas | 20% | Por integrante |
| Autoevaluacion entre pares | 10% | Por integrante |

### Evidencias

En `main` no hay Servidor Central, pero en la rama `integracion/base-unificada` sí, subido la
mañana del día de la revisión, y se evaluó esa rama. `./scripts/prueba-integracion.sh` compila
el Central y los tres adaptadores, conecta estacionamiento, farmacia y tienda de redes por
socket, procesa los seis pedidos, escribe `datos/central.log` y un recibo por pedido. Hay
evidencia medida de contrapresión (capacidad 3: estacionamiento con 8 rechazos sin frenar a
las otras dos), persistencia y descriptores, y costo de E/S con `strace -f -c`.

No llega a Excelente porque los "adaptadores" (`ClienteSucursal`) solo reenvían líneas al
Central, que procesa y emite los recibos él mismo: los servidores de cada integrante, copiados
en `sucursales/`, no se usan. Para la próxima vez que se trabaje así, el trabajo que se entrega
va en `main`.

### BITACORA.md del equipo

Semanas 12, 13 y 14 con resultados medidos; la 10 y la 11 dicen "pendiente" (no hay comparación
contra cola global ni medición de memoria).

### Preguntas

Cuenta por integrante: a cada quien le cuentan sus propias dos preguntas, las mismas de
su `REVISION.md` individual. No se promedian con las del equipo.

### Autoevaluacion entre pares

Cuenta por integrante: quien tiene su `<codigo>.csv` en su `so-proyecto` tiene el 10%
completo. Cada quien lo ve en el `REVISION.md` de su repositorio individual.
