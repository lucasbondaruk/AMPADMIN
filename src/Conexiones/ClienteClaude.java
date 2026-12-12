package Conexiones;

import Utilidades.Json;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;

/** Cliente de la Messages API de Anthropic usando java.net.http (incluido en el JDK). */
public class ClienteClaude implements ServicioIA {

    private static final URI URL = URI.create("https://api.anthropic.com/v1/messages");

    private final String apiKey;
    private final String modelo;
    private final Duration timeout;
    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .followRedirects(HttpClient.Redirect.NEVER)
            .build();

    ClienteClaude(String apiKey, String modelo, Duration timeout) {
        this.apiKey = apiKey;
        this.modelo = modelo;
        this.timeout = timeout;
    }

    @Override
    public String completar(String instrucciones, String mensaje) throws IOException, InterruptedException {
        String cuerpo = Json.escribir(Map.of(
                "model", modelo,
                "max_tokens", 4000,
                "system", instrucciones,
                "messages", List.of(Map.of("role", "user", "content", mensaje))));

        HttpRequest pedido = HttpRequest.newBuilder(URL)
                .timeout(timeout)
                .header("x-api-key", apiKey)
                .header("anthropic-version", "2023-06-01")
                .header("content-type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(cuerpo, StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> respuesta = TransporteIA.enviar(http, pedido, "Claude");
        return interpretar(respuesta.statusCode(), respuesta.body());
    }

    static String interpretar(int estado, String cuerpo) throws ServicioIA.Fallo {
        if (estado != 200) {
            throw TransporteIA.estadoHttp("Claude", estado);
        }
        Map<?, ?> raiz = TransporteIA.objetoJson(cuerpo, "Claude");
        if ("max_tokens".equals(raiz.get("stop_reason"))) {
            throw new ServicioIA.Fallo("Claude devolvió una respuesta truncada por el límite de generación.");
        }
        if (!(raiz.get("content") instanceof List<?> bloques)) {
            throw TransporteIA.respuestaInvalida("Claude");
        }
        StringBuilder texto = new StringBuilder();
        for (Object bloque : bloques) {
            if (!(bloque instanceof Map<?, ?> b)) {
                throw TransporteIA.respuestaInvalida("Claude");
            }
            if ("text".equals(b.get("type"))) {
                if (!(b.get("text") instanceof String contenido)) {
                    throw TransporteIA.respuestaInvalida("Claude");
                }
                texto.append(contenido);
            }
        }
        if (texto.toString().isBlank()) {
            throw TransporteIA.respuestaInvalida("Claude");
        }
        return texto.toString();
    }

    @Override
    public String descripcion() {
        return "Claude (" + modelo + ")";
    }
}
