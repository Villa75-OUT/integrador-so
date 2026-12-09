import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class PlanificadorPedidos {

    public enum Politica { FIFO, SJF }

    private final List<Pedido> cola = new ArrayList<>();
    private final Politica politica;

    // Estadisticas para poder comparar las dos politicas.
    private long esperaTotal = 0;
    private long esperaMaxima = 0;
    private Pedido pedidoMasPerjudicado = null;
    private int atendidos = 0;

    public PlanificadorPedidos(Politica politica) {
        this.politica = politica;
    }

    public synchronized void encolar(Pedido p) {
        cola.add(p);
        notifyAll(); // despierta a un hilo que este esperando trabajo
    }

    // Saca el siguiente pedido segun la politica. Se bloquea si no hay.
    public synchronized Pedido siguiente() throws InterruptedException {
        while (cola.isEmpty()) {
            wait(); // espera PASIVA: no gasta CPU
        }

        Pedido elegido;

        if (politica == Politica.FIFO) {
            elegido = cola.get(0);
        } else {
            elegido = cola.stream()
                    .min(Comparator.comparingInt(Pedido::getCantidad))
                    .orElse(cola.get(0));
        }

        cola.remove(elegido);

        long espera = System.currentTimeMillis() - elegido.getHoraLlegada();
        esperaTotal += espera;
        if (espera > esperaMaxima) {
            esperaMaxima = espera;
            pedidoMasPerjudicado = elegido;
        }
        atendidos++;
        return elegido;
    }

    public synchronized int pendientes() { return cola.size(); }
    public synchronized int getAtendidos() { return atendidos; }
    public synchronized double esperaPromedio() {
        return atendidos == 0 ? 0 : (double) esperaTotal / atendidos;
    }
    public synchronized long getEsperaMaxima() { return esperaMaxima; }
    public synchronized Pedido getPedidoMasPerjudicado() { return pedidoMasPerjudicado; }
}