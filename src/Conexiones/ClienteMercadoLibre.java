package Conexiones;

import Utilidades.Json;
import java.io.IOException;
import java.net.URI;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Comunicación HTTP con la API de MercadoLibre: autorización (OAuth) y consultas de lectura.
 * No guarda nada: los tokens los administra Negocio.NMercado (en la base, compartidos).
 */
public final class ClienteMercadoLibre {

    /** Qué salió mal, para que la pantalla pueda explicarlo. */
    public enum Problema {
        /** El token venció o fue revocado: hay que renovarlo o volver a vincular la cuenta. */
        TOKEN_INVALIDO,
        /** MercadoLibre no habilitó ese recurso para esta aplicación (403). */
        SIN_PERMISO,
        /** El recurso no existe (404), por ejemplo una categoría sin ranking. */
        NO_ENCONTRADO,
        /** No hubo conexión, se agotó el tiempo o MercadoLibre falló (5xx). */
        RED,
        /** La respuesta no tiene el formato esperado. */
        RESPUESTA
    }

    public static final class Fallo extends Exception {

        private final Problema problema;
        private final int estado;

        public Fallo(Problema problema, int estado, String mensaje) {
            super(mensaje);
            this.problema = problema;
            this.estado = estado;
        }

        public Problema problema() {
            return problema;
        }

        public int estado() {
            return estado;
        }
    }

    /** Tokens recibidos al autorizar o renovar. */
    public record Tokens(String accessToken, String refreshToken, long venceEnSegundos, Long userId) {
    }

    private final ConfigMercadoLibre.Configuracion config;
    private final HttpClient http;

    public ClienteMercadoLibre(ConfigMercadoLibre.Configuracion config) {
        this.config = config;
        this.http = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(config.timeoutSegundos()))
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();
    }

    public ConfigMercadoLibre.Configuracion config() {
        return config;
    }

    /** URL que el usuario abre en el navegador para autorizar a AMPADMIN. */
    public String urlAutorizacion() {
        return config.authBase() + "/authorization?response_type=code&client_id=" + config.clientId()
                + "&redirect_uri=" + config.redirectUri();
    }

    /**
     * Saca el código de autorización de lo que pegó el usuario: puede ser la URL completa
     * a la que lo llevó MercadoLibre (…?code=TG-…&…) o solo el código.
     */
    public static String extraerCodigo(String entrada) {
        if (entrada == null) {
            return "";
        }
        String texto = entrada.strip();
        int i = texto.indexOf("code=");
        if (i >= 0) {
            texto = texto.substring(i + 5);
            int fin = texto.indexOf('&');
            if (fin >= 0) {
                texto = texto.substring(0, fin);
            }
            int hash = texto.indexOf('#');
            if (hash >= 0) {
                texto = texto.substring(0, hash);
            }
            texto = URLDecoder.decode(texto, StandardCharsets.UTF_8);
        }
        return texto.strip();
    }

    /** Cambia el código de autorización (TG-…) por tokens. */
    public Tokens canjearCodigo(String codigo) throws Fallo, InterruptedException {
        Map<String, String> datos = new LinkedHashMap<>();
        datos.put("grant_type", "authorization_code");
        datos.put("client_id", config.clientId());
        datos.put("client_secret", config.clientSecret());
        datos.put("code", codigo);
        datos.put("redirect_uri", config.redirectUri());
        return pedirTokens(datos);
    }

    /** Pide un access token nuevo con el refresh token (devuelve también un refresh token nuevo). */
    public Tokens renovar(String refreshToken) throws Fallo, InterruptedException {
        Map<String, String> datos = new LinkedHashMap<>();
        datos.put("grant_type", "refresh_token");
        datos.put("client_id", config.clientId());
        datos.put("client_secret", config.clientSecret());
        datos.put("refresh_token", refreshToken);
        return pedirTokens(datos);
    }

    /**
     * Token de la aplicación (grant client_credentials): sirve para consultar información pública
     * del mercado sin que nadie tenga que vincular una cuenta. No trae refresh token; cuando vence
     * se pide otro.
     */
    public Tokens tokenAplicacion() throws Fallo, InterruptedException {
        Map<String, String> datos = new LinkedHashMap<>();
        datos.put("grant_type", "client_credentials");
        datos.put("client_id", config.clientId());
        datos.put("client_secret", config.clientSecret());
        return pedirTokens(datos);
    }

    private Tokens pedirTokens(Map<String, String> datos) throws Fallo, InterruptedException {
        boolean conRefresh = !"client_credentials".equals(datos.get("grant_type"));
        String cuerpo = datos.entrySet().stream()
                .map(e -> e.getKey() + "=" + URLEncoder.encode(e.getValue(), StandardCharsets.UTF_8))
                .collect(Collectors.joining("&"));
        HttpRequest pedido = HttpRequest.newBuilder(URI.create(config.apiBase() + "/oauth/token"))
                .timeout(Duration.ofSeconds(config.timeoutSegundos()))
                .header("accept", "application/json")
                .header("content-type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(cuerpo))
                .build();
        HttpResponse<String> r = enviar(pedido);
        if (r.statusCode() == 400 || r.statusCode() == 401) {
            // invalid_grant: código vencido o ya usado, o refresh token inválido/revocado
            throw new Fallo(Problema.TOKEN_INVALIDO, r.statusCode(),
                    "MercadoLibre rechazó la autorización (" + mensajeDe(r.body()) + ").");
        }
        verificarEstado(r);
        Map<?, ?> m = objeto(r.body());
        Object access = m.get("access_token");
        Object refresh = m.get("refresh_token");
        String rf = refresh instanceof String x && !x.isBlank() ? x : null;
        if (!(access instanceof String a) || a.isBlank() || (conRefresh && rf == null)) {
            throw new Fallo(Problema.RESPUESTA, r.statusCode(), "MercadoLibre no devolvió los tokens esperados.");
        }
        long vence = m.get("expires_in") instanceof Number n ? n.longValue() : 21600;
        Long userId = m.get("user_id") instanceof Number n ? n.longValue() : null;
        return new Tokens(a, rf, vence, userId);
    }

    /** GET a la API con el access token. Devuelve el JSON ya leído (Map o List). */
    public Object get(String ruta, String accessToken) throws Fallo, InterruptedException {
        HttpRequest pedido = HttpRequest.newBuilder(URI.create(config.apiBase() + ruta))
                .timeout(Duration.ofSeconds(config.timeoutSegundos()))
                .header("accept", "application/json")
                .header("Authorization", "Bearer " + accessToken)
                .GET()
                .build();
        HttpResponse<String> r = enviar(pedido);
        verificarEstado(r);
        try {
            return Json.leer(r.body());
        } catch (IllegalArgumentException e) {
            throw new Fallo(Problema.RESPUESTA, r.statusCode(), "MercadoLibre devolvió una respuesta inválida.");
        }
    }

    // ------------------------------------------------------------------ auxiliares

    private HttpResponse<String> enviar(HttpRequest pedido) throws Fallo, InterruptedException {
        try {
            return http.send(pedido, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new Fallo(Problema.RED, 0, "No se pudo conectar con MercadoLibre. Revisá la conexión a internet.");
        }
    }

    private static void verificarEstado(HttpResponse<String> r) throws Fallo {
        int s = r.statusCode();
        if (s >= 200 && s < 300) {
            return;
        }
        switch (s) {
            case 401 -> throw new Fallo(Problema.TOKEN_INVALIDO, s, "El acceso a MercadoLibre venció o fue revocado.");
            case 403 -> throw new Fallo(Problema.SIN_PERMISO, s,
                    "MercadoLibre no habilitó este recurso para la aplicación (" + mensajeDe(r.body()) + ").");
            case 404 -> throw new Fallo(Problema.NO_ENCONTRADO, s, "MercadoLibre no tiene datos para esta consulta.");
            default -> throw new Fallo(Problema.RED, s, "MercadoLibre respondió HTTP " + s + ".");
        }
    }

    private static Map<?, ?> objeto(String cuerpo) throws Fallo {
        try {
            if (Json.leer(cuerpo) instanceof Map<?, ?> m) {
                return m;
            }
        } catch (IllegalArgumentException ignorada) {
            // se informa abajo
        }
        throw new Fallo(Problema.RESPUESTA, 0, "MercadoLibre devolvió una respuesta inválida.");
    }

    /** Código o mensaje corto del error de MercadoLibre, sin repetir datos sensibles. */
    private static String mensajeDe(String cuerpo) {
        try {
            if (Json.leer(cuerpo) instanceof Map<?, ?> m) {
                for (String clave : List.of("code", "error", "message")) {
                    if (m.get(clave) instanceof String t && !t.isBlank()) {
                        return t.length() > 80 ? t.substring(0, 80) : t;
                    }
                }
            }
        } catch (IllegalArgumentException ignorada) {
            // cuerpo no JSON
        }
        return "sin detalle";
    }
}
