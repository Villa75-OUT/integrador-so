import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public class GestorInventario {
    // El catalogo completo en memoria, indexado por nombre
    private final Map<String, Producto> catalogo = new HashMap<>();

    private final AtomicInteger ventasConfirmadas = new AtomicInteger(0);
    private final AtomicInteger ventasRechazadas = new AtomicInteger(0);

    // La carga ocurre UNA SOLA VEZ, al arrancar.
    public synchronized void cargarDesde(String ruta) throws IOException {
        long inicio = System.currentTimeMillis();

        for (String linea : Files.readAllLines(Path.of(ruta))) {
            if (linea.isBlank() || linea.startsWith("#")) continue;

            // Parte la linea en ID;NOMBRE;PRECIO;EXISTENCIA
            String[] partes = linea.split(";");
            if (partes.length >= 4) {
                try {
                    String id = partes[0].trim();
                    String nombre = partes[1].trim();
                    double precio = Double.parseDouble(partes[2].trim());
                    int existencia = Integer.parseInt(partes[3].trim());

                    Producto producto = new Producto(id, nombre, precio, existencia);
                    catalogo.put(nombre, producto);
                } catch (NumberFormatException e) {
                    // Ignorar linea con formato numerico invalido
                }
            }
        }

        long ms = System.currentTimeMillis() - inicio;
        System.out.println("Catalogo cargado: " + catalogo.size()
                + " productos en " + ms + " ms");



    }


    public synchronized void agregar(String producto, int cantidad) {
        catalogo.put(producto, new Producto("0", producto, 0.0, cantidad));
    }



    public synchronized boolean vender(String nombre, int cantidad) {
        if (cantidad <= 0) {
            ventasRechazadas.incrementAndGet();
            return false;
        }
        Producto p = catalogo.get(nombre); // O(1), sin tocar el disco
        if (p == null) {
            ventasRechazadas.incrementAndGet();
            return false;
        }

        if (p.getExistencia() >= cantidad) {
            p.setExistencia(p.getExistencia() - cantidad);
            ventasConfirmadas.incrementAndGet();
            return true;
        }
        ventasRechazadas.incrementAndGet();
        return false;
    }

    public synchronized int existencia(String nombre) {
        Producto p = catalogo.get(nombre);
        return p == null ? 0 : p.getExistencia();
    }

    public synchronized double precio(String nombre) {
        Producto p = catalogo.get(nombre);
        return p == null ? -1 : p.getPrecio();
    }

    public synchronized int getVentasConfirmadas() { return ventasConfirmadas.get(); }
    public synchronized int getVentasRechazadas() { return ventasRechazadas.get(); }

    static void memoria(String etiqueta) {
        Runtime rt = Runtime.getRuntime();
        long usadaMB = (rt.totalMemory() - rt.freeMemory()) / (1024 * 1024);
        System.out.println("[MEM] " + etiqueta + ": " + usadaMB + " MB en el heap");
    }

    // Main de medicion para comparar VmRSS antes y despues de cargar el catalogo
    public static void main(String[] args) throws Exception {
        String ruta = args.length > 0 ? args[0] : "datos/catalogo.txt";
        long pid = ProcessHandle.current().pid();
        System.out.println("PID: " + pid + " | Archivo: " + ruta);

        System.gc();
        Thread.sleep(200);
        memoria("Antes de cargar");
        System.out.println("VmRSS antes: " + leerVmRSS(pid));

        GestorInventario gestor = new GestorInventario();
        gestor.cargarDesde(ruta);

        System.gc();
        Thread.sleep(200);
        memoria("Despues de cargar");
        System.out.println("VmRSS despues: " + leerVmRSS(pid));

        // Si se pasa "esperar" como segundo argumento, queda vivo 10s para evidencias
        if (args.length > 1 && args[1].equals("esperar")) {
            Thread.sleep(10000);
        }
    }

    static String leerVmRSS(long pid) {
        try {
            for (String linea : Files.readAllLines(Path.of("/proc/" + pid + "/status"))) {
                if (linea.startsWith("VmRSS:")) {
                    return linea.replace("VmRSS:", "").trim();
                }
            }
        } catch (IOException ignored) {}
        return "N/A";
    }


}