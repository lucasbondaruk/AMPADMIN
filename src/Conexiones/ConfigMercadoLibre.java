package Conexiones;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.Properties;

public final class ConfigMercadoLibre {

    private static final String PROPIEDAD_RUTA = "ampadmin.ml.config";

    public record Configuracion(String clientId, String clientSecret, String redirectUri,
            String sitio, String apiBase, String authBase, int timeoutSegundos) {
    }

    public record Carga(Configuracion config, String motivo) {
    }

    private ConfigMercadoLibre() {
    }

    public static Carga cargar() {
        String ruta = System.getProperty(PROPIEDAD_RUTA);
        Path archivo = Path.of(ruta != null ? ruta : "ml.properties");
        Properties p = new Properties();
        try (Reader entrada = Files.newBufferedReader(archivo)) {
            p.load(entrada);
        } catch (NoSuchFileException e) {
            return new Carga(null, "Falta el archivo ml.properties. Copiá ml.properties.ejemplo como "
                    + "ml.properties y completá el Client Secret de tu aplicación de MercadoLibre.");
        } catch (IOException | SecurityException e) {
            return new Carga(null, "No se pudo leer ml.properties.");
        }
        String clientId = p.getProperty("clientId", "").strip();
        String secret = p.getProperty("clientSecret", "").strip();
        String redirect = p.getProperty("redirectUri", "").strip();
        if (!clientId.matches("[0-9]+")) {
            return new Carga(null, "En ml.properties, clientId tiene que ser el número de tu aplicación.");
        }
        if (secret.isEmpty() || secret.startsWith("PEGAR")) {
            return new Carga(null, "En ml.properties falta el clientSecret de tu aplicación de MercadoLibre.");
        }
        if (!redirect.startsWith("https://")) {
            return new Carga(null, "En ml.properties, redirectUri tiene que ser la Redirect URI (https://...) "
                    + "configurada en tu aplicación.");
        }
        int timeout = 20;
        try {
            timeout = Math.max(5, Math.min(120, Integer.parseInt(p.getProperty("timeout.segundos", "20").strip())));
        } catch (NumberFormatException ignorada) {
        }
        return new Carga(new Configuracion(clientId, secret, redirect,
                p.getProperty("sitio", "MLA").strip(),
                sinBarraFinal(p.getProperty("apiBase", "https://api.mercadolibre.com")),
                sinBarraFinal(p.getProperty("authBase", "https://auth.mercadolibre.com.ar")),
                timeout), null);
    }

    private static String sinBarraFinal(String url) {
        String u = url.strip();
        return u.endsWith("/") ? u.substring(0, u.length() - 1) : u;
    }
}
