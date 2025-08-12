import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

class ConversorMonedas {

    private static final String API_KEY = "2584177fff9eb74f533a75ce";
    private static final String URL_API = "https://v6.exchangerate-api.com/v6/" + API_KEY + "/latest/USD";

    private static final Set<String> MONEDAS_INTERES = Set.of("USD", "EUR", "GBP", "ARS", "JPY", "CHF");

    public static void main(String[] args) {
        try {
            String jsonResponse = obtenerDatosApi(URL_API);
            if (jsonResponse == null) {
                System.out.println("No se obtuvo respuesta de la API.");
                return;
            }

            Map<String, Double> tasas = extraerTasas(jsonResponse);
            if (tasas == null) {
                System.out.println("No se pudieron extraer las tasas.");
                return;
            }

            mostrarTasas(tasas);

            Scanner scanner = new Scanner(System.in);

            while (true) {
                System.out.print("\nIngrese monto en USD (o 'salir' para terminar): ");
                String inputMonto = scanner.nextLine().trim();

                if (inputMonto.equalsIgnoreCase("salir")) {
                    System.out.println("Programa terminado. ¡Gracias por usar el conversor!");
                    break;
                }

                double montoUSD;
                try {
                    montoUSD = Double.parseDouble(inputMonto);
                    if (montoUSD <= 0) {
                        System.out.println("Por favor, ingrese un número positivo para el monto.");
                        continue;
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Entrada inválida. Ingrese un número válido para el monto.");
                    continue;
                }

                System.out.print("Ingrese moneda destino (USD, EUR, GBP, ARS, JPY, CHF) o 'salir' para terminar: ");
                String monedaDestino = scanner.nextLine().trim().toUpperCase();

                if (monedaDestino.equalsIgnoreCase("salir")) {
                    System.out.println("Programa terminado. ¡Gracias por usar el conversor!");
                    break;
                }

                if (!tasas.containsKey(monedaDestino)) {
                    System.out.println("Moneda destino no válida o no disponible. Intente nuevamente.");
                    continue;
                }

                double tasa = tasas.get(monedaDestino);
                double resultado = montoUSD * tasa;
                System.out.printf("Resultado: %.4f USD = %.4f %s\n", montoUSD, resultado, monedaDestino);
            }

            scanner.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static String obtenerDatosApi(String urlStr) throws Exception {
        URL url = new URL(urlStr);
        HttpURLConnection conexion = (HttpURLConnection) url.openConnection();
        conexion.setRequestMethod("GET");
        conexion.connect();

        int responseCode = conexion.getResponseCode();
        if (responseCode != 200) {
            System.out.println("Error al conectar con la API, código: " + responseCode);
            return null;
        }

        BufferedReader reader = new BufferedReader(new InputStreamReader(conexion.getInputStream()));
        StringBuilder response = new StringBuilder();
        String linea;
        while ((linea = reader.readLine()) != null) {
            response.append(linea);
        }
        reader.close();

        return response.toString();
    }

    private static Map<String, Double> extraerTasas(String json) {
        Gson gson = new Gson();
        JsonObject obj = gson.fromJson(json, JsonObject.class);

        String result = obj.get("result").getAsString();
        if (!"success".equalsIgnoreCase(result)) {
            System.out.println("API respondió con error: " + result);
            return null;
        }

        JsonObject rates = obj.getAsJsonObject("conversion_rates");
        return tasasFiltradas(rates);
    }

    private static Map<String, Double> tasasFiltradas(JsonObject rates) {
        return MONEDAS_INTERES.stream()
                .filter(rates::has)
                .collect(java.util.stream.Collectors.toMap(
                        moneda -> moneda,
                        moneda -> rates.get(moneda).getAsDouble()
                ));
    }

    private static void mostrarTasas(Map<String, Double> tasas) {
        System.out.println("Tasas de cambio respecto a USD:");
        tasas.forEach((moneda, valor) -> System.out.printf(" - %s : %.4f\n", moneda, valor));
    }
}
