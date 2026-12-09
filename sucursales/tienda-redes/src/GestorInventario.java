import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class GestorInventario {

    private final Map<String, Producto> catalogo = new HashMap<>();

    private int ventasConfirmadas = 0;
    private int ventasRechazadas = 0;

    public synchronized void agregar(String nombre, int cantidad) {
        Producto producto = catalogo.get(nombre);

        if (producto != null) {
            producto.setExistencia(cantidad);
        }
    }

    public synchronized boolean vender(String nombre, int cantidad) {

        Producto producto = catalogo.get(nombre);

        if (producto == null || cantidad <= 0) {
            ventasRechazadas++;
            return false;
        }

        if (producto.getExistencia() >= cantidad) {

            try {
                Thread.sleep(1);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                ventasRechazadas++;
                return false;
            }

            producto.setExistencia(producto.getExistencia() - cantidad);
            ventasConfirmadas++;
            return true;
        }

        ventasRechazadas++;
        return false;
    }

    public synchronized int existencia(String nombre) {
        Producto producto = catalogo.get(nombre);
        return producto == null ? 0 : producto.getExistencia();
    }

    public synchronized double precio(String nombre) {
        Producto producto = catalogo.get(nombre);
        return producto == null ? 0.0 : producto.getPrecio();
    }

    public synchronized int getVentasConfirmadas() {
        return ventasConfirmadas;
    }

    public synchronized int getVentasRechazadas() {
        return ventasRechazadas;
    }

    public synchronized void cargarDesde(String archivo) throws IOException {

        long inicio = System.nanoTime();

        catalogo.clear();

        for (String linea : Files.readAllLines(Path.of(archivo))) {

            if (linea.trim().isEmpty() || linea.trim().startsWith("#")) {
                continue;
            }

            String[] datos = linea.split(";");

            if (datos.length != 4) {
                continue;
            }

            int id = Integer.parseInt(datos[0].trim());
            String nombre = datos[1].trim();
            double precio = Double.parseDouble(datos[2].trim());
            int existencia = Integer.parseInt(datos[3].trim());

            Producto producto = new Producto(id, nombre, precio, existencia);
            catalogo.put(nombre, producto);
        }

        long fin = System.nanoTime();
        double tiempoMs = (fin - inicio) / 1_000_000.0;

        System.out.printf(
            "Catálogo cargado: %d productos en %.3f ms%n",
            catalogo.size(), tiempoMs
        );
    }

    public synchronized void mostrarInventario() {
        for (Producto producto : catalogo.values()) {
            System.out.println(
                producto.getNombre() + ": " + producto.getExistencia()
            );
        }
    }
}
