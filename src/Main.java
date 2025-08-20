import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;

public class Main {

    private static final Map<Integer, String[]> MENU_OPCIONES = Map.of(
            1, new String[]{"USD", "ARS"},
            2, new String[]{"ARS", "USD"},
            3, new String[]{"USD", "BRL"},
            4, new String[]{"BRL", "USD"},
            5, new String[]{"USD", "PEN"},
            6, new String[]{"PEN", "USD"}
    );

    private static final String API_BASE = "https://v6.exchangerate-api.com/v6";
    private static final HttpClient HTTP = HttpClient.newHttpClient();

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        String apiKey = System.getenv("EXCHANGE_API_KEY");
        if (apiKey == null || apiKey.isBlank()) {
            System.out.print("Ingresa tu API Key de ExchangeRate: ");
            apiKey = sc.nextLine().trim();
        }

        if (apiKey.isBlank()) {
            System.out.println("No se proporcionó API Key. Saliendo...");
            return;
        }

        while (true) {
            imprimirBienvenida();
            imprimirMenu();

            int opcion = leerEntero(sc, "Elige una opción (1-7): ");
            if (opcion == 7) {
                System.out.println("¡Gracias por usar el conversor!");
                break;
            }

            if (!MENU_OPCIONES.containsKey(opcion)) {
                System.out.println("Opción inválida. Intenta nuevamente.\n");
                continue;
            }

            BigDecimal monto = leerDecimal(sc, "Ingresa el valor que deseas convertir: ");
            if (monto.compareTo(BigDecimal.ZERO) < 0) {
                System.out.println("El monto no puede ser negativo.\n");
                continue;
            }

            String from = MENU_OPCIONES.get(opcion)[0];
            String to = MENU_OPCIONES.get(opcion)[1];

            try {
                BigDecimal resultado = convertir(apiKey, from, to, monto);
                mostrarResultado(from, to, monto, resultado);
            } catch (Exception e) {
                System.out.println("⚠️ Error: " + e.getMessage() + "\n");
            }

            esperarEnter(sc);
        }

        sc.close();
    }

    private static BigDecimal convertir(String apiKey, String base, String target, BigDecimal amount)
            throws IOException, InterruptedException {

        String url = String.format("%s/%s/pair/%s/%s/%s",
                API_BASE, apiKey, base, target, amount.stripTrailingZeros().toPlainString());

        HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                .GET()
                .header("Accept", "application/json")
                .build();

        HttpResponse<String> res = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() != 200) {
            throw new IOException("HTTP " + res.statusCode());
        }

        String body = res.body();

        String key = "\"conversion_result\"";
        int i = body.indexOf(key);
        if (i < 0) throw new IOException("Respuesta inválida de API.");
        int colon = body.indexOf(":", i + key.length());
        int end = body.indexOf("}", colon);
        String num = body.substring(colon + 1, end).trim();

        return new BigDecimal(num);
    }

    private static void imprimirBienvenida() {
        System.out.println("===============================================");
        System.out.println("   👋 ¡Bienvenida/o al Conversor de Monedas!");
        System.out.println("   " + LocalDateTime.now());
        System.out.println("===============================================\n");
    }

    private static void imprimirMenu() {
        System.out.println("Selecciona una conversión:");
        System.out.println(" 1) USD  → ARS");
        System.out.println(" 2) ARS  → USD");
        System.out.println(" 3) USD  → BRL");
        System.out.println(" 4) BRL  → USD");
        System.out.println(" 5) USD  → PEN");
        System.out.println(" 6) PEN  → USD");
        System.out.println(" 7) Salir");
        System.out.println();
    }

    private static void mostrarResultado(String from, String to, BigDecimal monto, BigDecimal convertido) {
        Locale localeDestino = switch (to) {
            case "ARS" -> new Locale("es", "AR");
            case "BRL" -> new Locale("pt", "BR");
            case "PEN" -> new Locale("es", "PE");
            case "USD" -> Locale.US;
            default -> Locale.getDefault();
        };

        NumberFormat nfDestino = NumberFormat.getCurrencyInstance(localeDestino);
        BigDecimal redondeado = convertido.setScale(2, RoundingMode.HALF_UP);

        System.out.printf(" %s %s equivalen a %s%n",
                monto.toPlainString(), from, nfDestino.format(redondeado));
        System.out.println();
    }

    private static void esperarEnter(Scanner sc) {
        System.out.print("Presiona ENTER para continuar...");
        sc.nextLine();
        System.out.println();
    }

    private static int leerEntero(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine().trim();
            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException e) {
                System.out.println("Ingresa un número válido.");
            }
        }
    }

    private static BigDecimal leerDecimal(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine().trim().replace(",", ".");
            try {
                return new BigDecimal(s);
            } catch (NumberFormatException e) {
                System.out.println("Ingresa un valor válido (ej: 25.5).");
            }
        }
    }
}
