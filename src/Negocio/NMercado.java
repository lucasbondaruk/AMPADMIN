package Negocio;

import Conexiones.ClienteMercadoLibre;
import Conexiones.ClienteMercadoLibre.Fallo;
import Conexiones.ClienteMercadoLibre.Problema;
import Conexiones.ConfigMercadoLibre;
import Datos.DMercadoLibre;
import Datos.DMercadoLibre.Actualizacion;
import Datos.DMercadoLibre.Categoria;
import Datos.DMercadoLibre.Cuenta;
import Datos.DMercadoLibre.MasVendido;
import Datos.DMercadoLibre.Tendencia;
import Modelos.Producto;
import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Información del mercado (MercadoLibre) para la pestaña "Mercado" de Informes.
 *
 * Una vez por día, en forma automática, consulta para cada categoría seguida las
 * búsquedas en tendencia y los más vendidos, y lo guarda en la base. La pantalla lee
 * siempre de la base, así que abre al instante. Los datos se cruzan con los productos
 * del negocio para mostrar qué se vende y con cuánto stock.
 */
public class NMercado {

    /** Aviso para la pantalla cuando no se puede seguir (sin configuración, sin cuenta, sin conexión). */
    public static final class Aviso extends Exception {

        public Aviso(String mensaje) {
            super(mensaje);
        }
    }

    public record EstadoCuenta(boolean configurada, String motivo, boolean vinculada, String nickname) {
    }

    /** Un producto del negocio que coincide con una búsqueda o un más vendido. */
    public record Coincidencia(int codigo, String descripcion, int stock, boolean stockBajo) {
    }

    public record FilaTendencia(Tendencia tendencia, List<Coincidencia> coincidencias) {
    }

    public record FilaMasVendido(MasVendido masVendido, List<Coincidencia> coincidencias) {
    }

    public record Seccion(Categoria categoria, Actualizacion actualizacion, List<FilaTendencia> tendencias,
            List<FilaMasVendido> masVendidos) {
    }

    /** Todo lo que muestra la pantalla para una fecha. */
    public record Resumen(LocalDate fecha, List<Seccion> secciones) {

        public boolean vacio() {
            return fecha == null;
        }
    }

    private static final int MINUTOS_MARGEN_TOKEN = 5;
    private static final int MAX_COINCIDENCIAS = 3;

    private final DMercadoLibre datos;
    private final Supplier<List<Producto>> productos;
    private final ConfigMercadoLibre.Carga carga;

    public NMercado() {
        this(new DMercadoLibre(), () -> new NProducto().listar(), ConfigMercadoLibre.cargar());
    }

    public NMercado(DMercadoLibre datos, Supplier<List<Producto>> productos, ConfigMercadoLibre.Carga carga) {
        this.datos = datos;
        this.productos = productos;
        this.carga = carga;
    }

    // ------------------------------------------------------------------ cuenta

    public EstadoCuenta estado() throws Exception {
        if (carga.config() == null) {
            return new EstadoCuenta(false, carga.motivo(), false, null);
        }
        Cuenta c = datos.leerCuenta();
        return new EstadoCuenta(true, null, c != null && c.vinculada(), c == null ? null : c.nickname());
    }

    public String urlAutorizacion() throws Aviso {
        return cliente().urlAutorizacion();
    }

    /**
     * Vincula la cuenta con lo que pegó el usuario después de autorizar (la URL a la que lo
     * llevó MercadoLibre o solo el código TG-…). Devuelve el nombre de usuario de MercadoLibre.
     */
    public String vincular(String urlOCodigo) throws Exception {
        String codigo = ClienteMercadoLibre.extraerCodigo(urlOCodigo);
        if (!codigo.startsWith("TG-")) {
            throw new Aviso("No se encontró el código de autorización. Pegá la dirección completa a la que te "
                    + "llevó MercadoLibre después de aceptar (tiene que incluir \"code=TG-...\").");
        }
        ClienteMercadoLibre cliente = cliente();
        ClienteMercadoLibre.Tokens t;
        try {
            t = cliente.canjearCodigo(codigo);
        } catch (Fallo f) {
            if (f.problema() == Problema.TOKEN_INVALIDO) {
                throw new Aviso("MercadoLibre rechazó el código: vence a los pocos minutos y sirve una sola vez. "
                        + "Volvé a autorizar y pegá la dirección enseguida.");
            }
            throw new Aviso(f.getMessage());
        }
        String nickname = null;
        try {
            if (cliente.get("/users/me", t.accessToken()) instanceof Map<?, ?> yo && yo.get("nickname") instanceof String n) {
                nickname = n;
            }
        } catch (Fallo ignorada) {
            // el nombre es solo para mostrar
        }
        datos.guardarCuenta(t.userId(), nickname, t.accessToken(), t.refreshToken(),
                LocalDateTime.now().plusSeconds(t.venceEnSegundos()));
        return nickname == null ? "tu cuenta" : nickname;
    }

    /** Mensaje para el personal cuando MercadoLibre no da acceso (lo resuelve el administrador). */
    static final String SIN_ACCESO = "La información de MercadoLibre todavía no está disponible: "
            + "falta habilitar el acceso (lo configura el administrador del sistema).";

    /**
     * Access token vigente, sin intervención del usuario:
     * <ol>
     *   <li>si el guardado sigue vigente, se usa;</li>
     *   <li>si hay una cuenta vinculada (la vincula una sola vez el administrador), se renueva con
     *       el refresh token;</li>
     *   <li>si no, se pide un token de la aplicación (client_credentials).</li>
     * </ol>
     * Todo con la fila bloqueada para que dos PCs no renueven a la vez (cada renovación invalida
     * el refresh token anterior).
     */
    String tokenValido(ClienteMercadoLibre cliente, boolean forzarRenovacion) throws Exception {
        String[] resultado = datos.conCuentaBloqueada((cuenta, cn) -> {
            boolean vigente = cuenta != null && cuenta.accessToken() != null && cuenta.venceAccess() != null
                    && cuenta.venceAccess().isAfter(LocalDateTime.now().plusMinutes(MINUTOS_MARGEN_TOKEN));
            if (vigente && !forzarRenovacion) {
                return new String[]{cuenta.accessToken(), null};
            }
            if (cuenta != null && cuenta.vinculada()) {
                try {
                    ClienteMercadoLibre.Tokens t = cliente.renovar(cuenta.refreshToken());
                    datos.guardarCuenta(cn, t.userId(), null, t.accessToken(), t.refreshToken(),
                            LocalDateTime.now().plusSeconds(t.venceEnSegundos()));
                    return new String[]{t.accessToken(), null};
                } catch (Fallo f) {
                    if (f.problema() != Problema.TOKEN_INVALIDO) {
                        return new String[]{null, f.getMessage()};
                    }
                    // autorización revocada o vencida: se intenta con el token de la aplicación
                    datos.desvincular(cn);
                }
            }
            try {
                ClienteMercadoLibre.Tokens t = cliente.tokenAplicacion();
                datos.guardarCuenta(cn, null, null, t.accessToken(), null,
                        LocalDateTime.now().plusSeconds(t.venceEnSegundos()));
                return new String[]{t.accessToken(), null};
            } catch (Fallo f) {
                return new String[]{null, f.problema() == Problema.RED ? f.getMessage() : SIN_ACCESO};
            }
        });
        if (resultado[0] == null) {
            throw new Aviso(resultado[1]);
        }
        return resultado[0];
    }

    private ClienteMercadoLibre cliente() throws Aviso {
        if (carga.config() == null) {
            throw new Aviso("La información de MercadoLibre todavía no está disponible: falta la configuración "
                    + "del sistema (" + carga.motivo() + ")");
        }
        return new ClienteMercadoLibre(carga.config());
    }

    // ------------------------------------------------------------------ actualización

    /**
     * Devuelve la información del día. Si ya se consultó hoy (y no se pide forzar), la toma de
     * la base sin ir a MercadoLibre.
     */
    public Resumen actualizar(boolean forzar) throws Exception {
        LocalDate hoy = LocalDate.now();
        List<Categoria> categorias = datos.categorias();
        if (!forzar && LocalDate.now().equals(datos.ultimaFecha())) {
            Set<String> hechas = new HashSet<>();
            datos.actualizaciones(hoy).forEach(a -> hechas.add(a.idCategoria()));
            if (categorias.stream().allMatch(c -> hechas.contains(c.id()))) {
                return resumen(hoy);
            }
        }
        ClienteMercadoLibre cliente = cliente();
        Consulta consulta = new Consulta(cliente, tokenValido(cliente, false));
        String sitio = cliente.config().sitio();
        for (Categoria cat : categorias) {
            List<Tendencia> tendencias = new ArrayList<>();
            List<MasVendido> masVendidos = new ArrayList<>();
            List<String> detalle = new ArrayList<>();
            boolean tendenciasOk = true;
            boolean masVendidosOk = true;

            try {
                if (consulta.get("/trends/" + sitio + "/" + cat.id()) instanceof List<?> lista) {
                    int posicion = 1;
                    for (Object o : lista) {
                        if (o instanceof Map<?, ?> m && m.get("keyword") instanceof String k && !k.isBlank()) {
                            tendencias.add(new Tendencia(cat.id(), posicion++, k.strip(), texto(m.get("url"))));
                        }
                    }
                }
            } catch (Fallo f) {
                if (f.problema() == Problema.RED) {
                    throw new Aviso(f.getMessage());
                }
                tendenciasOk = f.problema() == Problema.NO_ENCONTRADO;
                if (!tendenciasOk) {
                    detalle.add("Tendencias: " + explicar(f));
                }
            }

            try {
                if (consulta.get("/highlights/" + sitio + "/category/" + cat.id()) instanceof Map<?, ?> m
                        && m.get("content") instanceof List<?> contenido) {
                    for (Object o : contenido) {
                        if (o instanceof Map<?, ?> item && item.get("id") instanceof String id) {
                            int posicion = item.get("position") instanceof Number n ? n.intValue() : masVendidos.size() + 1;
                            String tipo = texto(item.get("type"));
                            masVendidos.add(detalleMasVendido(consulta, cat.id(), posicion, id, tipo));
                        }
                    }
                    masVendidos.sort(Comparator.comparingInt(MasVendido::posicion));
                }
            } catch (Fallo f) {
                if (f.problema() == Problema.RED) {
                    throw new Aviso(f.getMessage());
                }
                masVendidosOk = f.problema() == Problema.NO_ENCONTRADO;
                if (!masVendidosOk) {
                    detalle.add("Más vendidos: " + explicar(f));
                }
            }
            datos.guardarResultado(hoy, cat.id(), tendencias, masVendidos, tendenciasOk, masVendidosOk,
                    detalle.isEmpty() ? null : String.join(" ", detalle));
        }
        return resumen(hoy);
    }

    /** Lo último guardado, sin consultar a MercadoLibre (por ejemplo, si no hay conexión). */
    public Resumen ultimoResumen() throws Exception {
        LocalDate fecha = datos.ultimaFecha();
        return fecha == null ? new Resumen(null, List.of()) : resumen(fecha);
    }

    private MasVendido detalleMasVendido(Consulta consulta, String idCategoria, int posicion, String id, String tipo)
            throws Fallo, Exception {
        String titulo = null;
        BigDecimal precio = null;
        String url = null;
        String ruta = switch (tipo == null ? "" : tipo) {
            case "PRODUCT" -> "/products/" + id;
            case "USER_PRODUCT" -> "/user-products/" + id;
            default -> "/items/" + id;
        };
        try {
            if (consulta.get(ruta) instanceof Map<?, ?> d) {
                titulo = texto(d.get("title") != null ? d.get("title") : d.get("name"));
                url = texto(d.get("permalink"));
                Object p = d.get("price");
                if (p == null && d.get("buy_box_winner") instanceof Map<?, ?> bbw) {
                    p = bbw.get("price");
                }
                if (p instanceof Number n) {
                    precio = new BigDecimal(n.toString());
                }
            }
        } catch (Fallo f) {
            if (f.problema() == Problema.RED) {
                throw f;
            }
            // sin detalle: se muestra el código de MercadoLibre
        }
        return new MasVendido(idCategoria, posicion, id, tipo, titulo, precio, url);
    }

    private static String explicar(Fallo f) {
        return switch (f.problema()) {
            case SIN_PERMISO -> "MercadoLibre todavía no habilitó este recurso para la aplicación.";
            case TOKEN_INVALIDO -> "la autorización no es válida.";
            default -> f.getMessage();
        };
    }

    private static String texto(Object o) {
        return o instanceof String s && !s.isBlank() ? s.strip() : null;
    }

    /** Hace los GET con el token; si MercadoLibre lo rechaza (401), lo renueva una vez y reintenta. */
    private final class Consulta {

        private final ClienteMercadoLibre cliente;
        private String token;
        private boolean renovado;

        Consulta(ClienteMercadoLibre cliente, String token) {
            this.cliente = cliente;
            this.token = token;
        }

        Object get(String ruta) throws Exception {
            try {
                return cliente.get(ruta, token);
            } catch (Fallo f) {
                if (f.problema() != Problema.TOKEN_INVALIDO || renovado) {
                    throw f;
                }
                renovado = true;
                token = tokenValido(cliente, true);
                return cliente.get(ruta, token);
            }
        }
    }

    // ------------------------------------------------------------------ armado y cruce con el stock

    private Resumen resumen(LocalDate fecha) throws Exception {
        List<Categoria> categorias = datos.categorias();
        Map<String, Actualizacion> acts = new HashMap<>();
        datos.actualizaciones(fecha).forEach(a -> acts.put(a.idCategoria(), a));
        List<Tendencia> tendencias = datos.tendencias(fecha);
        List<MasVendido> masVendidos = datos.masVendidos(fecha);
        Buscador buscador = new Buscador(productos.get());

        List<Seccion> secciones = new ArrayList<>();
        for (Categoria cat : categorias) {
            List<FilaTendencia> ft = new ArrayList<>();
            for (Tendencia t : tendencias) {
                if (t.idCategoria().equals(cat.id())) {
                    ft.add(new FilaTendencia(t, buscador.coincidencias(t.keyword())));
                }
            }
            List<FilaMasVendido> fm = new ArrayList<>();
            for (MasVendido m : masVendidos) {
                if (m.idCategoria().equals(cat.id())) {
                    fm.add(new FilaMasVendido(m, m.titulo() == null ? List.of() : buscador.coincidencias(m.titulo())));
                }
            }
            secciones.add(new Seccion(cat, acts.get(cat.id()), ft, fm));
        }
        return new Resumen(fecha, secciones);
    }

    /**
     * Cruce aproximado entre una búsqueda de MercadoLibre y la descripción de los productos:
     * compara palabras (sin tildes, mayúsculas ni plurales) e ignora palabras genéricas.
     * Coincide si aparece al menos el 60 % de las palabras importantes de la búsqueda.
     */
    static final class Buscador {

        /** Palabras que no distinguen un producto de otro (se comparan ya normalizadas). */
        private static final Set<String> GENERICAS = normalizar(
                "de del la las el los y o a en con sin para por x un una al precio metro metros mayor kit "
                + "electricidad electrico electrica electricos electricas material materiales original nuevo "
                + "oferta envio gratis");

        private final List<Producto> productos;
        private final List<Set<String>> palabras = new ArrayList<>();

        Buscador(List<Producto> productos) {
            this.productos = productos == null ? List.of() : productos;
            for (Producto p : this.productos) {
                palabras.add(normalizar(p.getDescripcion()));
            }
        }

        List<Coincidencia> coincidencias(String busqueda) {
            Set<String> buscadas = normalizar(busqueda);
            buscadas.removeAll(GENERICAS);
            if (buscadas.isEmpty() || buscadas.stream().noneMatch(Buscador::esImportante)) {
                return List.of();
            }
            int necesarias = Math.max(1, (int) Math.ceil(buscadas.size() * 0.6));
            // Si la búsqueda tiene medidas (2.5, 32, 125...), el producto tiene que tener alguna:
            // un cable de 1.5 no es lo mismo que uno de 2.5
            Set<String> medidas = new HashSet<>();
            for (String b : buscadas) {
                if (b.matches("[0-9.]+")) {
                    medidas.add(b);
                }
            }
            record Candidato(Producto p, int puntos) {
            }
            List<Candidato> candidatos = new ArrayList<>();
            for (int i = 0; i < productos.size(); i++) {
                Set<String> del = palabras.get(i);
                int puntos = 0;
                boolean importante = false;
                for (String b : buscadas) {
                    if (del.contains(b)) {
                        puntos++;
                        importante |= esImportante(b);
                    }
                }
                boolean medidaOk = medidas.isEmpty() || medidas.stream().anyMatch(del::contains);
                if (puntos >= necesarias && importante && medidaOk) {
                    candidatos.add(new Candidato(productos.get(i), puntos));
                }
            }
            candidatos.sort(Comparator.comparingInt(Candidato::puntos).reversed()
                    .thenComparing(c -> -stock(c.p())));
            List<Coincidencia> lista = new ArrayList<>();
            for (Candidato c : candidatos.subList(0, Math.min(MAX_COINCIDENCIAS, candidatos.size()))) {
                Producto p = c.p();
                int stock = stock(p);
                int minimo = p.getIdStockProducto() == null ? 0 : p.getIdStockProducto().getStockMin();
                lista.add(new Coincidencia(p.getCodigo(), p.getDescripcion(), stock, stock <= minimo));
            }
            return lista;
        }

        /** Una palabra "importante" es una palabra real (no solo un número o una unidad). */
        private static boolean esImportante(String palabra) {
            return palabra.length() >= 4 && !palabra.matches("[0-9.]+");
        }

        private static int stock(Producto p) {
            return p.getIdStockProducto() == null ? 0 : p.getIdStockProducto().getStockAct();
        }

        static Set<String> normalizar(String texto) {
            Set<String> set = new LinkedHashSet<>();
            if (texto == null) {
                return set;
            }
            String t = Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "")
                    .toLowerCase(Locale.ROOT)
                    .replaceAll("(\\d),(\\d)", "$1.$2") // 2,5 -> 2.5
                    .replaceAll("[^a-z0-9.]+", " ")
                    .replaceAll("(\\d)([a-z])", "$1 $2") // 2.5mm -> 2.5 mm, 32a -> 32 a
                    .replaceAll("([a-z])(\\d)", "$1 $2");
            for (String palabra : t.trim().split("\\s+")) {
                String p = palabra.replaceAll("^\\.+|\\.+$", "");
                if (p.length() < 2 && !p.matches("[0-9]")) {
                    continue; // letras sueltas (la "a" de 32a, la "x" de 2x40)
                }
                if (!p.matches(".*[0-9].*")) {
                    // Singular y plural quedan en la misma raíz:
                    // cable/cables -> cabl, interruptor/interruptores -> interruptor, termica/termicas -> termica
                    if (p.length() > 3 && p.endsWith("s")) {
                        p = p.substring(0, p.length() - 1);
                    }
                    if (p.length() > 4 && p.endsWith("e")) {
                        p = p.substring(0, p.length() - 1);
                    }
                }
                set.add(p);
            }
            return set;
        }
    }
}
