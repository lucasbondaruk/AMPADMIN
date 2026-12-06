package Conexiones;

import Utilidades.Json;
import java.io.IOException;
import java.net.ProxySelector;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Cliente para Ollama (https://ollama.com): corre un modelo en la propia PC, gratis y sin
 * internet. Instalar Ollama y ejecutar una vez, por ejemplo: {@code ollama pull qwen3:8b}
 *
 * Configuración pensada para que un modelo chico no se equivoque:
 * <ul>
 *   <li>{@code format} = esquema JSON: Ollama restringe la generación para que la respuesta
 *       siempre tenga la estructura pedida (decodificación restringida).</li>
 *   <li>{@code temperature} baja: respuestas estables, sin "creatividad" con los números.</li>
 *   <li>{@code num_ctx} amplio: si el contexto es chico, Ollama corta el prompt sin avisar y
 *       el modelo no ve parte de los datos.</li>
 * </ul>
 */
public class ClienteOllama implements ServicioIA {

    private final URI url;
    private final String modelo;
    private final double temperatura;
    private final int contexto;
    private final Boolean pensar;
    private final Duration timeout;
    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .proxy(ProxySelector.of(null))
            .followRedirects(HttpClient.Redirect.NEVER)
            .build();

    /**
     * @param pensar para modelos con razonamiento (qwen3, etc.): false lo desactiva y responde más
     *               rápido; null no envía el parámetro (para modelos que no lo soportan)
     */
    ClienteOllama(URI urlBase, String modelo, double temperatura, int contexto, Boolean pensar, Duration timeout) {
        this.url = endpointLocal(urlBase);
        this.modelo = modelo;
        this.temperatura = temperatura;
        this.contexto = contexto;
        this.pensar = pensar;
        this.timeout = timeout;
    }

    private static URI endpointLocal(URI base) {
        String esquema = base.getScheme() == null ? "" : base.getScheme().toLowerCase(Locale.ROOT);
        String host = base.getHost() == null ? "" : base.getHost().toLowerCase(Locale.ROOT);
        String ruta = base.getRawPath();
        int puerto = base.getPort();
        if (!(esquema.equals("http") || esquema.equals("https"))
                || !(host.equals("localhost") || host.equals("127.0.0.1") || host.equals("[::1]"))
                || base.getRawUserInfo() != null || base.getRawQuery() != null || base.getRawFragment() != null
                || ruta == null || !(ruta.isEmpty() || ruta.equals("/")) || puerto == 0 || puerto > 65535) {
            throw new IllegalArgumentException();
        }
        // Usar direcciones literales evita que un cambio de resolución salga de loopback.
        String destino = host.equals("localhost") ? "127.0.0.1" : host;
        return URI.create(esquema + "://" + destino + (puerto < 0 ? "" : ":" + puerto) + "/api/chat");
    }

    @Override
    public String completar(String instrucciones, String mensaje) throws IOException, InterruptedException {
        return completar(instrucciones, mensaje, null);
    }

    @Override
    public String completar(String instrucciones, String mensaje, Map<String, Object> esquemaJson)
            throws IOException, InterruptedException {
        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("model", modelo);
        cuerpo.put("stream", false);
        cuerpo.put("format", esquemaJson != null ? esquemaJson : "json");
        if (pensar != null) {
            cuerpo.put("think", pensar);
        }
        cuerpo.put("options", Map.of(
                "temperature", temperatura,
                "num_ctx", contexto,
                "num_predict", 2500,
                "seed", 42)); // misma entrada → misma respuesta, útil para probar
        cuerpo.put("messages", List.of(
                Map.of("role", "system", "content", instrucciones),
                Map.of("role", "user", "content", mensaje)));

        HttpRequest pedido = HttpRequest.newBuilder(url)
                .timeout(timeout)
                .header("content-type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(Json.escribir(cuerpo), StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> respuesta = TransporteIA.enviar(http, pedido, "Ollama");
        return interpretar(respuesta.statusCode(), respuesta.body());
    }

    private String interpretar(int estado, String cuerpo) throws ServicioIA.Fallo {
        if (estado == 404 && modeloAusente(cuerpo)) {
            throw new ServicioIA.Fallo("Ollama indicó que el modelo configurado no está disponible.");
        }
        if (estado != 200) {
            throw TransporteIA.estadoHttp("Ollama", estado);
        }
        Map<?, ?> raiz = TransporteIA.objetoJson(cuerpo, "Ollama");
        if ("length".equals(raiz.get("done_reason"))) {
            throw new ServicioIA.Fallo("Ollama devolvió una respuesta truncada por el límite de generación.");
        }
        if (!(raiz.get("message") instanceof Map<?, ?> mensaje)
                || !(mensaje.get("content") instanceof String contenido) || contenido.isBlank()) {
            throw TransporteIA.respuestaInvalida("Ollama");
        }
        return contenido;
    }

    private boolean modeloAusente(String cuerpo) {
        try {
            Object error = TransporteIA.objetoJson(cuerpo, "Ollama").get("error");
            return error instanceof String texto && (texto.equalsIgnoreCase("model '" + modelo + "' not found")
                    || texto.equalsIgnoreCase("model \"" + modelo + "\" not found")
                    || texto.equalsIgnoreCase("model '" + modelo + "' not found, try pulling it first"));
        } catch (ServicioIA.Fallo e) {
            return false;
        }
    }

    @Override
    public String descripcion() {
        return "Ollama local (" + modelo + ")";
    }
}
