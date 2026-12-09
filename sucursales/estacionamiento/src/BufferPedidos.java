// BufferPedidos.java - la cola de pedidos, ACOTADA
import java.util.ArrayDeque;
import java.util.Deque;

public class BufferPedidos {

    public enum Politica { BLOQUEAR, RECHAZAR, DESCARTAR_VIEJO }

    private final Deque<Pedido> cola = new ArrayDeque<>();
    private final int capacidad;
    private final Politica politica;

    // Contadores: sin esto no se puede diagnosticar nada.
    private int aceptados = 0;
    private int rechazados = 0;
    private int descartados = 0;
    private int maximoAlcanzado = 0;

    public BufferPedidos(int capacidad, Politica politica) {
        this.capacidad = capacidad;
        this.politica = politica;
    }

    // Devuelve true si el pedido entro, false si se rechazo.
    public synchronized boolean ofrecer(Pedido p) throws InterruptedException {

        while (cola.size() >= capacidad) {

            if (politica == Politica.RECHAZAR) {
                rechazados++;
                return false;
            }

            if (politica == Politica.DESCARTAR_VIEJO) {
                Pedido viejo = cola.removeFirst(); // sale el mas antiguo
                viejo.setEstado("descartado");
                descartados++;
                break;
            }

            // BLOQUEAR: el productor espera a que haya lugar.
            wait();
        }

        cola.addLast(p);
        aceptados++;
        maximoAlcanzado = Math.max(maximoAlcanzado, cola.size());
        notifyAll();
        return true;
    }

    public synchronized Pedido tomar() throws InterruptedException {
        while (cola.isEmpty()) {
            wait();
        }
        Pedido p = cola.removeFirst();
        notifyAll(); // avisa al productor que ya hay lugar
        return p;
    }

    public synchronized int tamano() { return cola.size(); }

    public synchronized String resumen() {
        long pct = (capacidad == Integer.MAX_VALUE) ? 0 : ((long) maximoAlcanzado * 100 / capacidad);
        return "capacidad=" + (capacidad == Integer.MAX_VALUE ? "SIN_LIMITE" : capacidad)
             + " politica=" + politica
             + " aceptados=" + aceptados
             + " rechazados=" + rechazados
             + " descartados=" + descartados
             + " ocupacion_maxima=" + maximoAlcanzado
             + " (" + pct + "%)";
    }
}