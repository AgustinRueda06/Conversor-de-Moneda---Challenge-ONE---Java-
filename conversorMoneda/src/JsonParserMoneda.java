import com.google.gson.Gson;
import com.google.gson.JsonObject;

public class JsonParserMoneda {

    public static void analizar(String json) {
        // Crear objeto Gson para parsear JSON
        Gson gson = new Gson();

        // Convertir el JSON completo a un objeto JsonObject
        JsonObject jsonObject = gson.fromJson(json, JsonObject.class);

        // Obtener el objeto "conversion_rates" que tiene las monedas y tasas
        JsonObject rates = jsonObject.getAsJsonObject("conversion_rates");

        // Monedas que queremos mostrar
        String[] monedasInteres = {"USD", "EUR", "ARS"};

        System.out.println("Tasas de cambio respecto a USD:");

        // Mostrar las tasas para las monedas que nos interesan
        for (String moneda : monedasInteres) {
            if (rates.has(moneda)) {
                double tasa = rates.get(moneda).getAsDouble();
                System.out.println(moneda + ": " + tasa);
            } else {
                System.out.println(moneda + ": No disponible");
            }
        }
    }
}
