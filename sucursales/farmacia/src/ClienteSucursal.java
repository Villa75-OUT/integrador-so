import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public final class ClienteSucursal {
    public static void main(String[] args) throws Exception {
        String host = args.length > 0 ? args[0] : "127.0.0.1";
        int puerto = args.length > 1 ? Integer.parseInt(args[1]) : 5050;
        String sucursal = args.length > 2 ? args[2] : "ESTACIONAMIENTO";
        try (Socket socket = new Socket(host, puerto);
             BufferedReader entrada = new BufferedReader(new InputStreamReader(
                     socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter salida = new PrintWriter(socket.getOutputStream(), true,
                     StandardCharsets.UTF_8);
             BufferedReader pedidos = new BufferedReader(new InputStreamReader(
                     System.in, StandardCharsets.UTF_8))) {
            System.out.println("Conectado al Central como " + sucursal);
            String linea;
            while ((linea = pedidos.readLine()) != null) {
                if (linea.isBlank()) continue;
                String[] p = linea.split(";", -1);
                if (p.length != 3) {
                    System.out.println("Línea ignorada; formato requerido ID;PRODUCTO;CANTIDAD");
                    continue;
                }
                int cantidad;
                try { cantidad = Integer.parseInt(p[2].trim()); }
                catch (NumberFormatException ex) {
                    System.out.println("Línea ignorada; cantidad inválida");
                    continue;
                }
                String json = "{\"tipo\":\"PEDIDO\",\"sucursal\":\"" + sucursal
                        + "\",\"id\":\"" + escapar(p[0].trim())
                        + "\",\"producto\":\"" + escapar(p[1].trim())
                        + "\",\"cantidad\":" + cantidad + "}";
                salida.println(json);
                String respuesta = entrada.readLine();
                if (respuesta == null) throw new IllegalStateException("Central cerró la conexión");
                System.out.println(respuesta);
            }
        }
    }
    private static String escapar(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r");
    }
}
