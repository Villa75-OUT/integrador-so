import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.LongAdder;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.concurrent.atomic.AtomicLong;

public final class ServidorCentral {
    private static final String[] SUCURSALES = {
        "ESTACIONAMIENTO", "FARMACIA", "TIENDA_EQUIPOS_REDES"
    };
    private final Map<String, ArrayBlockingQueue<PedidoCentral>> colas =
            new LinkedHashMap<>();
    private final Set<String> idsRecibidos = ConcurrentHashMap.newKeySet();
    private final Object registroLock = new Object();
    private final int demoraMs;
    private final int capacidad;
    private final String politica;
private final ArrayBlockingQueue<PedidoCentral> colaGlobal;
private final LongAdder pedidosMedidos = new LongAdder();
private final LongAdder esperaTotalMs = new LongAdder();
private final AtomicLong esperaMaximaMs = new AtomicLong();
private final LongAdder pedidosProcesados = new LongAdder();
private long inicioPruebaNanos;
    private final Map<String, LongAdder> aceptados = new LinkedHashMap<>();
    private final Map<String, LongAdder> rechazados = new LinkedHashMap<>();
    private final Map<String, AtomicInteger> maximos = new LinkedHashMap<>();
    private volatile boolean ejecutando = true;
    private ServerSocket servidor;
    private ThreadPoolExecutor conexiones;
    private Thread planificador;
    private int cursor = 0;

   public ServidorCentral(int capacidad, int demoraMs, String politica) {
    if (capacidad < 1) {
        throw new IllegalArgumentException("La capacidad debe ser positiva");
    }

    if (demoraMs < 0) {
        throw new IllegalArgumentException("La demora no puede ser negativa");
    }

    if (politica == null) {
        throw new IllegalArgumentException("La política no puede ser nula");
    }

    this.demoraMs = demoraMs;
    this.capacidad = capacidad;
    this.politica = politica.toUpperCase();

    if (!this.politica.equals("FIFO") && !this.politica.equals("RR")) {
        throw new IllegalArgumentException("Política debe ser FIFO o RR");
    }

    this.colaGlobal = new ArrayBlockingQueue<>(
            capacidad * SUCURSALES.length
    );

    for (String sucursal : SUCURSALES) {
        colas.put(sucursal, new ArrayBlockingQueue<>(capacidad));
        aceptados.put(sucursal, new LongAdder());
        rechazados.put(sucursal, new LongAdder());
        maximos.put(sucursal, new AtomicInteger());
    }
}

    public void iniciar(int puerto) throws IOException {
    servidor = new ServerSocket(puerto);

    conexiones = new ThreadPoolExecutor(
            4, 4, 0L, TimeUnit.MILLISECONDS,
            new ArrayBlockingQueue<>(64),
            new ThreadPoolExecutor.AbortPolicy());

    inicioPruebaNanos = System.nanoTime();

    String nombrePlanificador = politica.equals("FIFO")
            ? "planificador-fifo"
            : "planificador-round-robin";

    Runnable tarea = politica.equals("FIFO")
            ? this::planificarFIFO
            : this::planificarRoundRobin;

    planificador = new Thread(tarea, nombrePlanificador);
    planificador.start();

    Runtime.getRuntime().addShutdownHook(
            new Thread(this::cerrar, "apagado-central"));

    System.out.println("ServidorCentral listo | PID="
            + ProcessHandle.current().pid()
            + " | puerto=" + puerto
            + " | politica=" + politica
            + " | capacidad_total=" + (capacidad * SUCURSALES.length));

    while (ejecutando) {
        try {
            Socket socket = servidor.accept();

            try {
                conexiones.execute(new ConexionSucursal(socket, this));
            } catch (RuntimeException ex) {
                socket.close();
                System.err.println(
                        "Conexiones ocupadas; se rechazó una conexión nueva.");
            }

        } catch (IOException ex) {
            if (ejecutando) throw ex;
        }
    }
}
      

    String encolar(PedidoCentral pedido) {
    ArrayBlockingQueue<PedidoCentral> cola;

    if (politica.equals("FIFO")) {
        cola = colaGlobal;
    } else {
        cola = colas.get(pedido.sucursal);
    }

    if (cola == null) return "ERROR";

    String clave = pedido.sucursal + ":" + pedido.id;

    if (!idsRecibidos.add(clave)) return "ERROR";

    if (!cola.offer(pedido)) {
        idsRecibidos.remove(clave);
        rechazados.get(pedido.sucursal).increment();
        imprimirEstadoCola(pedido.sucursal);
        return "RECHAZADO";
    }

    aceptados.get(pedido.sucursal).increment();
    maximos.get(pedido.sucursal).accumulateAndGet(
        contarPedidosSucursal(pedido.sucursal), Math::max);

    imprimirEstadoCola(pedido.sucursal);
    return "ACEPTADO";
}

private int contarPedidosSucursal(String sucursal) {
    int total = 0;

    if (politica.equals("FIFO")) {
        for (PedidoCentral pedido : colaGlobal) {
            if (pedido.sucursal.equals(sucursal)) total++;
        }
        return total;
    }

    return colas.get(sucursal).size();
}


   private void imprimirEstadoCola(String sucursal) {
    int ocupacion = contarPedidosSucursal(sucursal);

    int ocupacionTotal = politica.equals("FIFO")
            ? colaGlobal.size()
            : colas.values().stream()
                    .mapToInt(ArrayBlockingQueue::size).sum();

    System.out.println("COLA " + sucursal
            + " ocupacion_sucursal=" + ocupacion
            + " ocupacion_total=" + ocupacionTotal
            + "/" + (capacidad * SUCURSALES.length)
            + " aceptados=" + aceptados.get(sucursal).sum()
            + " rechazados=" + rechazados.get(sucursal).sum());
}

private void imprimirResumenColas() {
    for (String sucursal : SUCURSALES) {
        System.out.println("RESUMEN_COLA " + sucursal
                + " aceptados=" + aceptados.get(sucursal).sum()
                + " rechazados=" + rechazados.get(sucursal).sum()
                + " ocupacion_maxima=" + maximos.get(sucursal).get());
    }
}

private void imprimirResumenPlanificacion() {
    long medidos = pedidosMedidos.sum();

    double esperaPromedio = medidos == 0
            ? 0.0
            : (double) esperaTotalMs.sum() / medidos;

    double tiempoTotal = inicioPruebaNanos == 0
            ? 0.0
            : (System.nanoTime() - inicioPruebaNanos) / 1_000_000_000.0;

    System.out.println("RESUMEN_PLANIFICACION"
            + " politica=" + politica
            + " pedidos_procesados=" + pedidosProcesados.sum()
            + " pedidos_medidos=" + medidos
            + " espera_promedio_ms=" + String.format("%.2f", esperaPromedio)
            + " espera_maxima_ms=" + esperaMaximaMs.get()
            + " tiempo_total_s=" + String.format("%.3f", tiempoTotal));
}

    private void planificarFIFO() {
    while (ejecutando || hayPendientes()) {
        PedidoCentral pedido = colaGlobal.poll();

        if (pedido == null) {
            try {
                Thread.sleep(5);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                return;
            }
            continue;
        }

        procesar(pedido);
    }
}

private void planificarRoundRobin() {
    while (ejecutando || hayPendientes()) {
        PedidoCentral pedido = siguienteRoundRobin();

        if (pedido == null) {
            try {
                Thread.sleep(5);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                return;
            }
            continue;
        }

        procesar(pedido);
    }
}

private synchronized PedidoCentral siguienteRoundRobin() {
    ArrayList<String> nombres = new ArrayList<>(colas.keySet());

    for (int i = 0; i < nombres.size(); i++) {
        String nombre = nombres.get(cursor);
        cursor = (cursor + 1) % nombres.size();

        PedidoCentral pedido = colas.get(nombre).poll();

        if (pedido != null) return pedido;
    }

    return null;
}

private boolean hayPendientes() {
    if (politica.equals("FIFO")) {
        return !colaGlobal.isEmpty();
    }

    for (ArrayBlockingQueue<PedidoCentral> cola : colas.values()) {
        if (!cola.isEmpty()) return true;
    }

    return false;
}


   private void procesar(PedidoCentral pedido) {
    long inicioProcesamiento = System.currentTimeMillis();
    long espera = Math.max(0, inicioProcesamiento - pedido.recibidoMs);

    esperaTotalMs.add(espera);
    esperaMaximaMs.accumulateAndGet(espera, Math::max);
    pedidosMedidos.increment();

    String estado = "PROCESADO";

    try {
        if (demoraMs > 0) Thread.sleep(demoraMs);

        guardarRegistro(pedido, estado);
        guardarRecibo(pedido);

        pedidosProcesados.increment();

        System.out.println("ATENDIDO " + pedido.sucursal + " #" + pedido.id
                + " espera_ms=" + espera
                + " producto=" + pedido.producto
                + " cantidad=" + pedido.cantidad);

    } catch (InterruptedException ex) {
        Thread.currentThread().interrupt();
        estado = "INTERRUMPIDO";
        guardarRegistro(pedido, estado);

    } catch (IOException ex) {
        System.err.println("No se pudo guardar pedido "
                + pedido.id + ": " + ex.getMessage());
        guardarRegistro(pedido, "ERROR_E_S");
    }
}

    private void guardarRegistro(PedidoCentral pedido, String estado) {
        String linea = pedido.toLog(estado) + System.lineSeparator();
        synchronized (registroLock) {
            try {
                Path archivo = Path.of("datos", "central.log");
                Files.createDirectories(archivo.getParent());
                Files.writeString(archivo, linea, StandardCharsets.UTF_8,
                        StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            } catch (IOException ex) {
                System.err.println("Error escribiendo central.log: " + ex.getMessage());
            }
        }
    }

    private void guardarRecibo(PedidoCentral pedido) throws IOException {
        Path carpeta = Path.of("recibos", pedido.sucursal.toLowerCase());
        Files.createDirectories(carpeta);
        String idSeguro = pedido.id.replaceAll("[^a-zA-Z0-9_-]", "_");
        String contenido = "RECIBO DE PEDIDO" + System.lineSeparator()
                + "Sucursal: " + pedido.sucursal + System.lineSeparator()
                + "ID: " + pedido.id + System.lineSeparator()
                + "Producto: " + pedido.producto + System.lineSeparator()
                + "Cantidad: " + pedido.cantidad + System.lineSeparator()
                + "Estado: PROCESADO" + System.lineSeparator()
                + "Recibido: " + pedido.recibidoMs + System.lineSeparator();
        Files.writeString(carpeta.resolve(idSeguro + ".txt"), contenido,
                StandardCharsets.UTF_8, StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING);
    }

    void cerrar() {
        if (!ejecutando) return;
        ejecutando = false;
        try { if (servidor != null) servidor.close(); } catch (IOException ignored) {}
        if (conexiones != null) {
            conexiones.shutdown();
            try {
                if (!conexiones.awaitTermination(5, TimeUnit.SECONDS)) conexiones.shutdownNow();
            } catch (InterruptedException ex) {
                conexiones.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
        if (planificador != null) {
            try { planificador.join(10000); }
            catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
        }
       imprimirResumenColas();
imprimirResumenPlanificacion();
System.out.println("ServidorCentral detenido.");
    }

    static PedidoCentral parsearPedido(String json) {
        String tipo = campoTexto(json, "tipo");
        String sucursal = campoTexto(json, "sucursal");
        String id = campoTexto(json, "id");
        String producto = campoTexto(json, "producto");
        String cantidadTexto = campoNumero(json, "cantidad");
        if (!"PEDIDO".equals(tipo)) throw new IllegalArgumentException("tipo debe ser PEDIDO");
        if (sucursal == null || id == null || producto == null || cantidadTexto == null)
            throw new IllegalArgumentException("Faltan campos obligatorios");
        int cantidad;
        try { cantidad = Integer.parseInt(cantidadTexto); }
        catch (NumberFormatException ex) { throw new IllegalArgumentException("cantidad debe ser entero"); }
        if (id.isBlank()) throw new IllegalArgumentException("id vacío");
        if (producto.isBlank()) throw new IllegalArgumentException("producto vacío");
        if (cantidad <= 0) throw new IllegalArgumentException("cantidad debe ser positiva");
        if (!java.util.Arrays.asList(SUCURSALES).contains(sucursal))
            throw new IllegalArgumentException("sucursal desconocida");
        return new PedidoCentral(sucursal, id, producto, cantidad);
    }

    private static String campoTexto(String json, String nombre) {
        Pattern p = Pattern.compile("\"" + Pattern.quote(nombre)
                + "\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"");
        Matcher m = p.matcher(json);
        if (!m.find()) return null;
        return m.group(1).replace("\\\"", "\"").replace("\\\\", "\\");
    }

    private static String campoNumero(String json, String nombre) {
        Pattern p = Pattern.compile("\"" + Pattern.quote(nombre) + "\"\\s*:\\s*(-?\\d+)");
        Matcher m = p.matcher(json);
        return m.find() ? m.group(1) : null;
    }

    static String respuesta(String sucursal, String id, String estado, String mensaje) {
        return "{\"tipo\":\"RESPUESTA\",\"sucursal\":\"" + escapar(sucursal)
                + "\",\"id\":\"" + escapar(id) + "\",\"estado\":\"" + estado
                + "\",\"mensaje\":\"" + escapar(mensaje) + "\"}";
    }

    private static String escapar(String valor) {
        return valor.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r");
    }

   public static void main(String[] args) throws Exception {
    int puerto = args.length > 0 ? Integer.parseInt(args[0]) : 5050;
    int capacidad = args.length > 1 ? Integer.parseInt(args[1]) : 100;
    int demora = args.length > 2 ? Integer.parseInt(args[2]) : 20;
    String politica = args.length > 3 ? args[3] : "RR";

    new ServidorCentral(capacidad, demora, politica).iniciar(puerto);
}
}
