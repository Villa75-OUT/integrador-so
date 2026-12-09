import java.time.Instant;

public final class PedidoCentral {
    public final String sucursal;
    public final String id;
    public final String producto;
    public final int cantidad;
    public final long recibidoMs;

    public PedidoCentral(String sucursal, String id, String producto, int cantidad) {
        this.sucursal = sucursal;
        this.id = id;
        this.producto = producto;
        this.cantidad = cantidad;
        this.recibidoMs = System.currentTimeMillis();
    }

    public String toLog(String estado) {
        return Instant.ofEpochMilli(recibidoMs) + ";" + sucursal + ";" + id
                + ";" + producto + ";" + cantidad + ";" + estado;
    }
}
