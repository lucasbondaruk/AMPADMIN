package Conexiones;

import java.io.IOException;
import java.io.Reader;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Locale;
import java.util.Properties;

/** Configuración local de la redacción de informes. */
public final class ConfigIA {

    private static final String PROPIEDAD_RUTA = "ampadmin.ia.config";

    public record Configuracion(ServicioIA servicio, String motivo) {}

    private ConfigIA() {
    }

    public static Configuracion cargar() {
        Properties propiedades = new Properties();
        try {
            String ruta = System.getProperty(PROPIEDAD_RUTA);
            boolean explicita = ruta != null;
            Path archivo = Path.of(explicita ? ruta : "ia.properties");
            try (Reader entrada = Files.newBufferedReader(archivo)) {
                propiedades.load(entrada);
            } catch (NoSuchFileException e) {
                if (explicita) {
                    return sinIA("No se encontró el archivo indicado por " + PROPIEDAD_RUTA + ".");
                }
            }
            return configurar(propiedades);
        } catch (IOException | SecurityException e) {
            return sinIA("No se pudo leer la configuración de IA.");
        } catch (IllegalArgumentException e) {
            return sinIA("Configuración de IA inválida. Revisá ia.properties y la guía de instalación.");
        }
    }

    private static Configuracion configurar(Properties p) {
        String proveedor = p.getProperty("proveedor", "ollama").trim().toLowerCase(Locale.ROOT);
        return switch (proveedor) {
            case "ninguno" -> sinIA("IA desactivada por configuración.");
            case "ollama" -> new Configuracion(crearOllama(p), null);
            case "claude" -> {
                String clave = p.getProperty("claude.apiKey", "").strip();
                if (clave.isEmpty()) {
                    String entorno = System.getenv("ANTHROPIC_API_KEY");
                    clave = entorno == null ? "" : entorno.strip();
                }
                if (!clave.matches("[!-~]+")) {
                    yield sinIA("Claude requiere una clave de API válida en la configuración local o el entorno.");
                }
                yield new Configuracion(new ClienteClaude(clave,
                        modelo(p, "claude.modelo", "claude-sonnet-5-5"), timeout(p, 120)), null);
            }
            default -> sinIA("Proveedor de IA inválido. Usá ollama, claude o ninguno.");
        };
    }

    private static ClienteOllama crearOllama(Properties p) {
        URI url = URI.create(p.getProperty("ollama.url", "http://localhost:11434").trim());
        String modelo = modelo(p, "ollama.modelo", "qwen3:8b");
        String etiqueta = modelo.toLowerCase(Locale.ROOT);
        double temperatura = Double.parseDouble(p.getProperty("ollama.temperatura", "0.2").trim());
        int contexto = Integer.parseInt(p.getProperty("ollama.contexto", "8192").trim());
        String pensar = p.getProperty("ollama.pensar", "").trim();
        if (!(temperatura >= 0 && temperatura <= 1) || contexto <= 0
                || etiqueta.endsWith(":cloud") || etiqueta.endsWith("-cloud")
                || !(pensar.isEmpty() || pensar.equalsIgnoreCase("true") || pensar.equalsIgnoreCase("false"))) {
            throw new IllegalArgumentException();
        }
        return new ClienteOllama(url, modelo, temperatura, contexto,
                pensar.isEmpty() ? null : Boolean.valueOf(pensar), timeout(p, 600));
    }

    private static String modelo(Properties p, String propiedad, String predeterminado) {
        String modelo = p.getProperty(propiedad, predeterminado).trim();
        if (!modelo.matches("[A-Za-z0-9][A-Za-z0-9._:/-]{0,127}")) {
            throw new IllegalArgumentException();
        }
        return modelo;
    }

    private static Duration timeout(Properties p, int predeterminado) {
        int segundos = Integer.parseInt(p.getProperty("ia.timeout.segundos", Integer.toString(predeterminado)).trim());
        if (segundos < 1 || segundos > 600) {
            throw new IllegalArgumentException();
        }
        return Duration.ofSeconds(segundos);
    }

    private static Configuracion sinIA(String motivo) {
        return new Configuracion(null, motivo);
    }
}
