package Conexiones;

import Utilidades.Json;
import java.net.ConnectException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

final class TransporteIA {

    private TransporteIA() {
    }

    static HttpResponse<String> enviar(HttpClient cliente, HttpRequest pedido, String proveedor)
            throws ServicioIA.Fallo, InterruptedException {
        var respuesta = cliente.sendAsync(pedido, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        try {
            return respuesta.get(pedido.timeout().orElseThrow().toMillis(), TimeUnit.MILLISECONDS);
        } catch (TimeoutException e) {
            respuesta.cancel(true);
            throw new ServicioIA.Fallo("Se agotó el tiempo de espera de " + proveedor + ".");
        } catch (InterruptedException e) {
            respuesta.cancel(true);
            throw e;
        } catch (ExecutionException e) {
            Throwable causa = e.getCause();
            if (causa instanceof HttpTimeoutException) {
                throw new ServicioIA.Fallo("Se agotó el tiempo de espera de " + proveedor + ".");
            }
            if (causa instanceof ConnectException) {
                throw new ServicioIA.Fallo("No se pudo establecer la conexión con " + proveedor + ".");
            }
            throw new ServicioIA.Fallo("Error de comunicación con " + proveedor + ".");
        }
    }

    static Map<?, ?> objetoJson(String cuerpo, String proveedor) throws ServicioIA.Fallo {
        try {
            if (Json.leer(cuerpo) instanceof Map<?, ?> mapa) {
                return mapa;
            }
        } catch (IllegalArgumentException e) {
            // El parser puede incluir parte de la respuesta en la excepción.
        }
        throw respuestaInvalida(proveedor);
    }

    static ServicioIA.Fallo respuestaInvalida(String proveedor) {
        return new ServicioIA.Fallo(proveedor + " devolvió una respuesta inválida.");
    }

    static ServicioIA.Fallo estadoHttp(String proveedor, int estado) {
        String detalle = estado >= 300 && estado < 400 ? " (redirección no permitida)" : "";
        return new ServicioIA.Fallo(proveedor + " respondió HTTP " + estado + detalle + ".");
    }
}
