import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class ServidorPedidos {
    static final String NEGOCIO = "Estacionamiento TamuyCaro";
    static final AtomicInteger piezasVendidas = new AtomicInteger(0);
    static final AtomicInteger enProceso = new AtomicInteger(0);
    static final Object bloqueoEnvio = new Object();
    static volatile boolean apagando = false;
    static boolean resumenImpreso = false;
    static int contador = 0;

    static BufferPedidos buffer;
    static List<Thread> trabajadores = new ArrayList<>();
    static long inicioServidor;

    public static void main(String[] args) {
        inicioServidor = System.currentTimeMillis();

        BufferPedidos.Politica politica = BufferPedidos.Politica.RECHAZAR;
        int numTrabajadores = 2;
        int capacidad = 50;

        if (args.length >= 1) {
            if (args[0].equalsIgnoreCase("SIN_LIMITE")) {
                politica = BufferPedidos.Politica.BLOQUEAR;
                capacidad = Integer.MAX_VALUE;
            } else {
                politica = BufferPedidos.Politica.valueOf(args[0].toUpperCase());
            }
        }
        if (args.length >= 2) {
            numTrabajadores = Integer.parseInt(args[1]);
        }
        if (args.length >= 3) {
            capacidad = Integer.parseInt(args[2]);
        }

        buffer = new BufferPedidos(capacidad, politica);
        iniciarTrabajadores(numTrabajadores);

        Runtime.getRuntime().addShutdownHook(new Thread(
            ServidorPedidos::apagar, "apagado"));

        registrar("Servidor de " + NEGOCIO + " listo. PID "
                + ProcessHandle.current().pid()
                + " | Politica: " + politica
                + " | Trabajadores: " + numTrabajadores
                + " | Capacidad: " + (capacidad == Integer.MAX_VALUE ? "SIN_LIMITE" : capacidad));

        try {
            recibirDeEntradaEstandar();
        } catch (IOException e) {
            if (!apagando) {
                registrar("Error al leer la tubería: " + e.getMessage());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            registrar("El hilo principal fue interrumpido.");
        } finally {
            finalizarNormalmente();
        }
    }

    static void iniciarTrabajadores(int cantidad) {
        for (int i = 0; i < cantidad; i++) {
            final int id = i + 1;
            Thread t = new Thread(() -> {
                while (true) {
                    try {
                        Pedido p = buffer.tomar(); // se bloquea si esta vacio
                        enProceso.incrementAndGet();
                        try {
                            atender(p, id);
                        } finally {
                            enProceso.decrementAndGet();
                        }
                    } catch (InterruptedException e) {
                        return;
                    }
                }
            }, "trabajador-" + id);
            t.start();
            trabajadores.add(t);
        }
    }

    static void recibirDeEntradaEstandar() throws IOException, InterruptedException {
        try (BufferedReader tuberia = new BufferedReader(
                new InputStreamReader(System.in))) {
            String linea;
            while (!apagando && (linea = tuberia.readLine()) != null) {
                if (!linea.trim().isEmpty()) {
                    enviarPedido(linea.trim());
                }
            }
        }
    }

    static void enviarPedido(String linea) throws InterruptedException {
        synchronized (bloqueoEnvio) {
            if (apagando) return;

            String[] partes = linea.split(";", -1);
            if (partes.length != 3 || partes[0].trim().isEmpty()
                    || partes[1].trim().isEmpty()) {
                return;
            }
            int cantidad;
            try {
                cantidad = Integer.parseInt(partes[2].trim());
            } catch (NumberFormatException e) {
                return;
            }

            contador++;
            Pedido p = new Pedido(partes[0].trim(), partes[1].trim(), cantidad);

            if (!buffer.ofrecer(p)) {
                p.setEstado("rechazado");
                registrar("RECHAZADO por saturacion en " + NEGOCIO + ": " + p);
            }
        }
    }

    static void apagar() {
        synchronized (bloqueoEnvio) {
            if (apagando) return;
            apagando = true;
        }
        esperarTrabajos();
        imprimirResumen();
    }

    static void finalizarNormalmente() {
        synchronized (bloqueoEnvio) {
            apagando = true;
        }
        esperarTrabajos();
        imprimirResumen();
    }

    static void esperarTrabajos() {
        while (buffer != null && (buffer.tamano() > 0 || enProceso.get() > 0)) {
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        for (Thread t : trabajadores) {
            t.interrupt();
        }
        for (Thread t : trabajadores) {
            try {
                t.join(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    static synchronized void imprimirResumen() {
        if (resumenImpreso) return;
        resumenImpreso = true;
        long tiempoTotalMs = System.currentTimeMillis() - inicioServidor;
        registrar("Resumen final:");
        registrar("  Pedidos recibidos: " + contador);
        registrar("  Piezas vendidas: " + piezasVendidas.get());
        registrar("  Tiempo total: " + tiempoTotalMs + " ms");
        registrar("  Buffer: " + buffer.resumen());
        registrar("Servidor apagado.");
    }

    static void atender(Pedido pedido, int idTrabajador) {
        try {
            // 20 ms por unidad para que 2000 pedidos terminen en un tiempo razonable y saturen el buffer
            Thread.sleep(20L * pedido.getCantidad());
            pedido.setEstado("atendido");
            piezasVendidas.addAndGet(pedido.getCantidad());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    static void registrar(String mensaje) {
        String hora = LocalTime.now().format(
                DateTimeFormatter.ofPattern("HH:mm:ss.SSS"));
        System.out.println("[" + hora + "] " + mensaje);
    }
}