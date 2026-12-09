import java.util.Random;

public class GeneradorPedidos {
    public static void main(String[] args) throws InterruptedException {
        if (args.length < 1) {
            System.err.println("Uso: java GeneradorPedidos <cantidad_de_pedidos>");
            return;
        }

        int cuantos = Integer.parseInt(args[0]);
        if (cuantos < 1) {
            System.err.println("La cantidad debe ser mayor que cero.");
            return;
        }

        String[] servicios = {"auto", "moto", "camioneta", "bus", "valet"};
        Random random = new Random();

        for (int i = 1; i <= cuantos; i++) {
            String servicio = servicios[random.nextInt(servicios.length)];
            int cantidad = random.nextInt(3) + 1;
            System.out.println(i + ";" + servicio + ";" + cantidad);
            System.out.flush();
            Thread.sleep(2);
        }
    }
}