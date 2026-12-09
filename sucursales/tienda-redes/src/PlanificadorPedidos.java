
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class PlanificadorPedidos {

    public enum Politica { FIFO, SJF }

    private final List<Pedido> cola = new ArrayList<>();
    private final Politica politica;

    private boolean cerrado = false;

    

    // Estadisticas para comparar ambas politicas
    private long esperaTotal = 0;
    private long esperaMaxima = 0;
    private int atendidos = 0;
    private Pedido masPerjudicado = null;

    public PlanificadorPedidos(Politica politica) {
        this.politica = politica;
    }

    // Agregar pedidos a la cola
    public synchronized void encolar(Pedido p) {
        cola.add(p);
        notifyAll();
    }

    // Obtener el siguiente pedido segun la politica
    public synchronized Pedido siguiente()
            throws InterruptedException {

        // Espera pasiva cuando la cola esta vacia
	while (cola.isEmpty() && !cerrado) {
	    wait();
	}

	if (cola.isEmpty() && cerrado) {
	    return null;
	}
		Pedido elegido;

	if (politica == Politica.FIFO) {
    	elegido = cola.get(0);
	} else {
    	elegido = cola.stream()
        	    .min(Comparator.comparingInt(Pedido::getCantidad))
        	    .get();
	}
        // Retirar el pedido seleccionado
        cola.remove(elegido);

        // Calcular el tiempo de espera
        long espera = System.currentTimeMillis()
                - elegido.getHoraLlegada();

        esperaTotal += espera;
        atendidos++;

        // Registrar el pedido que mas espero
        if (masPerjudicado == null
                || espera > esperaMaxima) {
            esperaMaxima = espera;
            masPerjudicado = elegido;
        }

        return elegido;
    }

    public synchronized int pendientes() {
        return cola.size();
    }
   public synchronized void cerrar() {
    cerrado = true;
    notifyAll();
	}

    public synchronized int getAtendidos() {
        return atendidos;
    }

    public synchronized long getEsperaMaxima() {
        return esperaMaxima;
    }

    public synchronized Pedido getMasPerjudicado() {
        return masPerjudicado;
    }

    public synchronized double esperaPromedio() {
        return atendidos == 0
                ? 0
                : (double) esperaTotal / atendidos;
    }
}
