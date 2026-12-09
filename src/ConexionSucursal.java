import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public final class ConexionSucursal implements Runnable {
    private final Socket socket;
    private final ServidorCentral central;

    public ConexionSucursal(Socket socket, ServidorCentral central) {
        this.socket = socket;
        this.central = central;
    }

    @Override
    public void run() {
        try (Socket cliente = socket;
             BufferedReader entrada = new BufferedReader(new InputStreamReader(
                     cliente.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter salida = new PrintWriter(cliente.getOutputStream(), true,
                     StandardCharsets.UTF_8)) {
            String linea;
            while ((linea = entrada.readLine()) != null) {
                PedidoCentral pedido;
                try {
                    pedido = ServidorCentral.parsearPedido(linea);
                } catch (IllegalArgumentException ex) {
                    salida.println(ServidorCentral.respuesta("", "", "ERROR", ex.getMessage()));
                    continue;
                }

                String estado = central.encolar(pedido);
                String mensaje;
                if (estado.equals("ACEPTADO")) mensaje = "Pedido encolado";
                else if (estado.equals("RECHAZADO")) mensaje = "Cola de sucursal llena";
                else mensaje = "ID duplicado para esta sucursal";
                salida.println(ServidorCentral.respuesta(
                        pedido.sucursal, pedido.id, estado, mensaje));
            }
        } catch (IOException ex) {
            System.err.println("Conexión de sucursal cerrada: " + ex.getMessage());
        }
    }
}
