package Negocio;

import Conexiones.ConfigIA;
import Conexiones.ServicioIA;
import Datos.DAnalisisVentas;
import Datos.DAnalisisVentas.VentaProducto;
import Datos.DMercadoLibre.MasVendido;
import Datos.DMercadoLibre.Tendencia;
import Modelos.InformeIA.AnalisisIA;
import Modelos.InformeIA.Hallazgo;
import Modelos.InformeIA.Recomendacion;
import Modelos.Producto;
import Negocio.NMercado.Coincidencia;
import Negocio.NMercado.FilaMasVendido;
import Negocio.NMercado.FilaTendencia;
import Negocio.NMercado.Resumen;
import Negocio.NMercado.Seccion;
import Utilidades.FormatoAR;
import Utilidades.Json;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Pestaña "Mi negocio y el mercado": cruza lo que busca y compra la gente en MercadoLibre
 * (en los rubros del negocio) con lo que el negocio vende y tiene en stock.
 *
 * Igual que el informe de ventas: AMPADMIN calcula todos los números (hallazgos H1, H2...) y
 * la IA solo redacta, prioriza y recomienda. Cada número que escribe la IA se verifica contra
 * los hallazgos; lo que no se puede verificar se descarta y se completa con el análisis automático.
 */
public class NNegocioMercado {

    /** Días de ventas del negocio que se comparan con el mercado. */
    public static final int DIAS_VENTAS = 90;
    /** Cuántos de los productos más vendidos del negocio se comparan. */
    public static final int TOP_PROPIOS = 10;
    private static final int INTENTOS_IA = 2;

    /** Situación del negocio frente a una búsqueda en tendencia del mercado. */
    public enum Estado {
        VENDES_BIEN("Lo vendés bien"),
        SE_VENDE_POCO("Lo tenés, se vende poco"),
        STOCK_BAJO("Stock bajo"),
        NO_LO_TENES("No lo tenés");

        public final String texto;

        Estado(String texto) {
            this.texto = texto;
        }
    }

    /** Un producto del negocio con sus ventas del período y su stock. */
    public record ProductoNegocio(int codigo, String descripcion, double unidades, double importe,
            int stock, boolean stockBajo, int puestoVentas, Float precio) {
    }

    /** Una búsqueda en tendencia del mercado y cómo está el negocio frente a ella. */
    public record FilaMercado(String categoria, int posicion, String busqueda, String url, Estado estado,
            List<ProductoNegocio> productos) {
    }

    /** Un producto top del negocio y si coincide con lo que busca el mercado. */
    public record FilaPropia(ProductoNegocio producto, List<String> busquedas) {

        public boolean enTendencia() {
            return !busquedas.isEmpty();
        }
    }

    /** Un más vendido de MercadoLibre comparado con el producto parecido del negocio (si hay). */
    public record PrecioComparado(String categoria, int posicion, String titulo, Double precioML,
            ProductoNegocio propio, Double diferenciaPct, String url) {
    }

    public record Indicadores(int busquedas, int cubiertas, int sinCatalogo, int stockBajo, int sePocoVende,
            int vendesBien, int propiosEnTendencia, boolean masVendidosDisponible) {

        public double coberturaPct() {
            return busquedas == 0 ? 0 : 100.0 * cubiertas / busquedas;
        }
    }

    public record Comparacion(LocalDate fechaMercado, LocalDate desde, LocalDate hasta, Indicadores indicadores,
            List<FilaMercado> mercado, List<FilaPropia> propios, List<PrecioComparado> precios,
            List<Hallazgo> hallazgos, AnalisisIA analisis, String avisoIA) {
    }

    private final Supplier<NMercado> mercado;
    private final Supplier<List<Producto>> productos;
    private final VentasPorProducto ventas;
    private final ServicioIA ia;
    private final String motivoSinIA;

    /** Fuente de las ventas por producto (inyectable para pruebas). */
    public interface VentasPorProducto {
        List<VentaProducto> leer(LocalDate desde, LocalDate hasta) throws Exception;
    }

    public NNegocioMercado() {
        this(NMercado::new, () -> new NProducto().listar(),
                (d, h) -> new DAnalisisVentas().ventasPorProducto(d, h), ConfigIA.cargar());
    }

    private NNegocioMercado(Supplier<NMercado> mercado, Supplier<List<Producto>> productos, VentasPorProducto ventas,
            ConfigIA.Configuracion ia) {
        this(mercado, productos, ventas, ia.servicio(), ia.motivo());
    }

    public NNegocioMercado(Supplier<NMercado> mercado, Supplier<List<Producto>> productos, VentasPorProducto ventas,
            ServicioIA ia, String motivoSinIA) {
        this.mercado = mercado;
        this.productos = productos;
        this.ventas = ventas;
        this.ia = ia;
        this.motivoSinIA = motivoSinIA == null ? "IA no configurada." : motivoSinIA;
    }

    public boolean iaDisponible() {
        return ia != null;
    }

    public String descripcionIA() {
        return ia == null ? motivoSinIA : ia.descripcion();
    }

    // ================================================================== cálculo

    public Comparacion generar() throws Exception {
        NMercado nm = mercado.get();
        Resumen resumen;
        try {
            resumen = nm.actualizar(false);
        } catch (NMercado.Aviso aviso) {
            resumen = nm.ultimoResumen();
            if (resumen.vacio()) {
                throw aviso;
            }
        }
        LocalDate hasta = LocalDate.now();
        LocalDate desde = hasta.minusDays(DIAS_VENTAS - 1L);
        return comparar(resumen, productos.get(), ventas.leer(desde, hasta), desde, hasta);
    }

    Comparacion comparar(Resumen resumen, List<Producto> catalogo, List<VentaProducto> vendidos,
            LocalDate desde, LocalDate hasta) throws Exception {
        if (resumen == null || resumen.vacio()) {
            throw new NMercado.Aviso("Todavía no hay información del mercado para comparar.");
        }
        // Productos del negocio: ventas del período + stock + precio
        Map<Integer, Producto> porCodigo = new HashMap<>();
        catalogo.forEach(p -> porCodigo.put(p.getCodigo(), p));
        Map<Integer, ProductoNegocio> propios = new LinkedHashMap<>();
        int puesto = 1;
        for (VentaProducto v : vendidos) {
            propios.put(v.codigo(), producto(v.codigo(), v.descripcion(), v.unidades(), v.importe(), puesto++,
                    porCodigo.get(v.codigo())));
        }
        double totalVendido = vendidos.stream().mapToDouble(VentaProducto::importe).sum();

        // 1) Cada búsqueda en tendencia frente al negocio
        List<FilaMercado> filas = new ArrayList<>();
        for (Seccion s : resumen.secciones()) {
            for (FilaTendencia f : s.tendencias()) {
                List<ProductoNegocio> coincidentes = new ArrayList<>();
                for (Coincidencia c : f.coincidencias()) {
                    ProductoNegocio pn = propios.get(c.codigo());
                    coincidentes.add(pn != null ? pn : producto(c.codigo(), c.descripcion(), 0, 0, 0,
                            porCodigo.get(c.codigo())));
                }
                Tendencia t = f.tendencia();
                filas.add(new FilaMercado(s.categoria().nombre(), t.posicion(), capitalizar(t.keyword()), t.url(),
                        estado(coincidentes, puestoBuenaVenta(vendidos.size())), coincidentes));
            }
        }

        // 2) Los más vendidos del negocio y si coinciden con lo que se busca
        List<FilaPropia> top = new ArrayList<>();
        for (ProductoNegocio pn : propios.values()) {
            if (top.size() >= TOP_PROPIOS) {
                break;
            }
            Producto prod = porCodigo.get(pn.codigo());
            List<String> busquedas = new ArrayList<>();
            if (prod != null) {
                NMercado.Buscador solo = new NMercado.Buscador(List.of(prod));
                for (FilaMercado f : filas) {
                    if (!solo.coincidencias(f.busqueda()).isEmpty() && !busquedas.contains(f.busqueda())) {
                        busquedas.add(f.busqueda());
                    }
                }
            }
            top.add(new FilaPropia(pn, busquedas));
        }

        // 3) Más vendidos de MercadoLibre contra el precio del negocio
        boolean masVendidosDisponible = false;
        List<PrecioComparado> precios = new ArrayList<>();
        for (Seccion s : resumen.secciones()) {
            if (s.actualizacion() == null || s.actualizacion().masVendidosOk()) {
                masVendidosDisponible |= !s.masVendidos().isEmpty() || s.actualizacion() != null;
            }
            for (FilaMasVendido f : s.masVendidos()) {
                MasVendido m = f.masVendido();
                ProductoNegocio propio = null;
                if (!f.coincidencias().isEmpty()) {
                    Coincidencia c = f.coincidencias().get(0);
                    propio = propios.getOrDefault(c.codigo(), producto(c.codigo(), c.descripcion(), 0, 0, 0,
                            porCodigo.get(c.codigo())));
                }
                Double precioML = m.precio() == null ? null : m.precio().doubleValue();
                Double dif = propio != null && propio.precio() != null && propio.precio() > 0 && precioML != null
                        && precioML > 0 ? 100.0 * (propio.precio() / precioML - 1) : null;
                precios.add(new PrecioComparado(s.categoria().nombre(), m.posicion(),
                        m.titulo() == null ? "Producto " + m.idML() : m.titulo(), precioML, propio, dif, m.url()));
            }
        }

        Indicadores ind = new Indicadores(filas.size(),
                (int) filas.stream().filter(f -> f.estado() != Estado.NO_LO_TENES).count(),
                contar(filas, Estado.NO_LO_TENES), contar(filas, Estado.STOCK_BAJO),
                contar(filas, Estado.SE_VENDE_POCO), contar(filas, Estado.VENDES_BIEN),
                (int) top.stream().filter(FilaPropia::enTendencia).count(), masVendidosDisponible);

        List<Hallazgo> hallazgos = new ArrayList<>();
        AnalisisIA automatico = hallazgosYAnalisis(resumen, ind, filas, top, precios, totalVendido, hallazgos);
        return new Comparacion(resumen.fecha(), desde, hasta, ind, filas, top, precios, hallazgos, automatico, null);
    }

    private static ProductoNegocio producto(int codigo, String descripcion, double unidades, double importe,
            int puesto, Producto p) {
        int stock = 0;
        boolean bajo = false;
        if (p != null && p.getIdStockProducto() != null) {
            stock = p.getIdStockProducto().getStockAct();
            bajo = stock <= p.getIdStockProducto().getStockMin();
        }
        Float precio = p == null || p.getPrecioUnitario() <= 0 ? null : p.getPrecioUnitario();
        return new ProductoNegocio(codigo, descripcion, unidades, importe, stock, bajo, puesto, precio);
    }

    /**
     * Hasta qué puesto de ventas un producto se considera "de los que más vende": el 30 % de los
     * productos vendidos, con un mínimo de 3 y un máximo de 20 puestos.
     */
    static int puestoBuenaVenta(int productosVendidos) {
        return Math.min(20, Math.max(3, (int) Math.ceil(productosVendidos * 0.3)));
    }

    private static Estado estado(List<ProductoNegocio> coincidentes, int puestoBuenaVenta) {
        if (coincidentes.isEmpty()) {
            return Estado.NO_LO_TENES;
        }
        if (coincidentes.stream().anyMatch(ProductoNegocio::stockBajo)) {
            return Estado.STOCK_BAJO;
        }
        boolean vendeBien = coincidentes.stream()
                .anyMatch(p -> p.puestoVentas() > 0 && p.puestoVentas() <= puestoBuenaVenta);
        return vendeBien ? Estado.VENDES_BIEN : Estado.SE_VENDE_POCO;
    }

    private static int contar(List<FilaMercado> filas, Estado e) {
        return (int) filas.stream().filter(f -> f.estado() == e).count();
    }

    // ================================================================== hallazgos y análisis automático

    private static AnalisisIA hallazgosYAnalisis(Resumen resumen, Indicadores ind, List<FilaMercado> filas,
            List<FilaPropia> top, List<PrecioComparado> precios, double totalVendido, List<Hallazgo> h) {
        List<String> interpretacion = new ArrayList<>();
        List<Recomendacion> recs = new ArrayList<>();
        List<String> alertas = new ArrayList<>();
        List<String> categorias = resumen.secciones().stream().map(s -> s.categoria().nombre()).toList();

        String m1 = agregar(h, "cobertura", 3, "De las " + ind.busquedas() + " búsquedas en tendencia de MercadoLibre "
                + "en tus rubros (" + String.join(", ", categorias) + "), " + ind.cubiertas()
                + " tienen productos parecidos en tu catálogo (" + pct(ind.coberturaPct()) + ") y "
                + ind.sinCatalogo() + " no.");
        interpretacion.add(texto(h, m1));

        double totalTop = top.stream().mapToDouble(f -> f.producto().importe()).sum();
        if (totalVendido > 0) {
            String id = agregar(h, "ventas", 2, "En los últimos " + DIAS_VENTAS + " días vendiste "
                    + FormatoAR.pesos(totalVendido) + "; tus " + top.size() + " productos más vendidos suman "
                    + FormatoAR.pesos(totalTop) + " (" + pct(100 * totalTop / totalVendido) + " del total).");
            interpretacion.add(texto(h, id));
        }

        List<FilaMercado> bajos = filtrar(filas, Estado.STOCK_BAJO);
        if (!bajos.isEmpty()) {
            StringBuilder sb = new StringBuilder("Búsquedas en tendencia que coinciden con productos con stock bajo: ");
            unir(sb, bajos, 4, f -> "\"" + f.busqueda() + "\" (puesto " + f.posicion() + " en " + f.categoria()
                    + ") → \"" + f.productos().get(0).descripcion() + "\" con stock " + f.productos().get(0).stock());
            String id = agregar(h, "stock", 3, sb.append(".").toString());
            alertas.add(texto(h, id));
            recs.add(new Recomendacion("Reponer lo que el mercado está buscando",
                    "Hay demanda en MercadoLibre de productos que tenés con stock bajo. Priorizá la compra de \""
                    + bajos.get(0).productos().get(0).descripcion() + "\" para no perder ventas.", "Alta", List.of(id)));
        }

        List<FilaMercado> sin = filtrar(filas, Estado.NO_LO_TENES);
        if (!sin.isEmpty()) {
            StringBuilder sb = new StringBuilder("Búsquedas en tendencia sin un producto parecido en tu catálogo "
                    + "(las mejor ubicadas): ");
            unir(sb, sin, 5, f -> "\"" + f.busqueda() + "\" (puesto " + f.posicion() + " en " + f.categoria() + ")");
            String id = agregar(h, "faltantes", 2, sb.append(".").toString());
            interpretacion.add(texto(h, id));
            recs.add(new Recomendacion("Evaluar incorporar productos que el mercado busca",
                    "Consultá a tus proveedores por \"" + sin.get(0).busqueda() + "\" y las otras búsquedas "
                    + "que no tenés: son productos que la gente está pidiendo en tus rubros.", "Media", List.of(id)));
        }

        List<FilaMercado> poco = filtrar(filas, Estado.SE_VENDE_POCO);
        if (!poco.isEmpty()) {
            StringBuilder sb = new StringBuilder("Búsquedas en tendencia con producto en tu catálogo pero pocas ventas "
                    + "en los últimos " + DIAS_VENTAS + " días: ");
            unir(sb, poco, 4, f -> {
                ProductoNegocio p = f.productos().get(0);
                return "\"" + f.busqueda() + "\" → \"" + p.descripcion() + "\" ("
                        + unidades(p.unidades()) + " unidades vendidas, stock " + p.stock() + ")";
            });
            String id = agregar(h, "oportunidad", 2, sb.append(".").toString());
            interpretacion.add(texto(h, id));
            recs.add(new Recomendacion("Mostrar más lo que ya tenés y el mercado pide",
                    "Tenés stock de productos que se buscan mucho pero se venden poco en tu local: ponelos a la "
                    + "vista, ofrecelos en el mostrador o armá una promoción, empezando por \""
                    + poco.get(0).productos().get(0).descripcion() + "\".", "Media", List.of(id)));
        }

        List<FilaMercado> bien = filtrar(filas, Estado.VENDES_BIEN);
        if (!bien.isEmpty()) {
            StringBuilder sb = new StringBuilder("Búsquedas en tendencia que coinciden con tus productos más vendidos: ");
            unir(sb, bien, 4, f -> {
                ProductoNegocio p = f.productos().stream().filter(x -> x.puestoVentas() > 0)
                        .min(java.util.Comparator.comparingInt(ProductoNegocio::puestoVentas)).orElse(f.productos().get(0));
                return "\"" + f.busqueda() + "\" → \"" + p.descripcion() + "\" (puesto " + p.puestoVentas()
                        + " de tus ventas, " + FormatoAR.pesos(p.importe()) + ")";
            });
            String id = agregar(h, "alineado", 2, sb.append(".").toString());
            interpretacion.add(texto(h, id));
            recs.add(new Recomendacion("Asegurar stock de tus productos en tendencia",
                    "Lo que más vendés coincide con lo que se busca en el mercado: mantené stock holgado de esos "
                    + "productos y negociá mejores condiciones de compra por volumen.", "Baja", List.of(id)));
        }

        List<FilaPropia> fuera = top.stream().filter(f -> !f.enTendencia()).toList();
        if (!fuera.isEmpty()) {
            StringBuilder sb = new StringBuilder("Productos entre tus más vendidos que no aparecen en las búsquedas "
                    + "en tendencia: ");
            for (int i = 0; i < Math.min(4, fuera.size()); i++) {
                ProductoNegocio p = fuera.get(i).producto();
                sb.append(i > 0 ? "; " : "").append("\"").append(p.descripcion()).append("\" (puesto ")
                        .append(p.puestoVentas()).append(", ").append(FormatoAR.pesos(p.importe())).append(")");
            }
            String id = agregar(h, "propios", 1, sb.append(".").toString());
            interpretacion.add(texto(h, id));
            recs.add(new Recomendacion("Cuidar tus fuertes propios",
                    "Algunos de tus productos que más venden no están entre las búsquedas en tendencia: son "
                    + "clientes que vienen por vos, no por la tendencia. Mantené su disponibilidad y atención.",
                    "Baja", List.of(id)));
        }

        if (!ind.masVendidosDisponible()) {
            agregar(h, "masvendidos", 1, "El ranking de más vendidos de MercadoLibre todavía no está disponible: "
                    + "la comparación usa las búsquedas en tendencia.");
        } else {
            List<PrecioComparado> conPrecio = precios.stream().filter(p -> p.diferenciaPct() != null).toList();
            if (!conPrecio.isEmpty()) {
                StringBuilder sb = new StringBuilder("Precios frente a los más vendidos de MercadoLibre: ");
                for (int i = 0; i < Math.min(4, conPrecio.size()); i++) {
                    PrecioComparado p = conPrecio.get(i);
                    sb.append(i > 0 ? "; " : "").append("\"").append(p.propio().descripcion()).append("\" ")
                            .append(FormatoAR.pesos(p.propio().precio())).append(" contra ")
                            .append(FormatoAR.pesos(p.precioML())).append(" (puesto ").append(p.posicion())
                            .append(" en ").append(p.categoria()).append(", ").append(signo(p.diferenciaPct()))
                            .append(")");
                }
                String id = agregar(h, "precios", 2, sb.append(".").toString());
                interpretacion.add(texto(h, id));
                boolean masCaro = conPrecio.stream().anyMatch(p -> p.diferenciaPct() > 10);
                if (masCaro) {
                    recs.add(new Recomendacion("Revisar precios frente a MercadoLibre",
                            "Algunos productos parecidos a los más vendidos de MercadoLibre están más caros en tu "
                            + "negocio. Revisá costos y márgenes, o destacá lo que ofrecés y MercadoLibre no "
                            + "(asesoramiento, entrega inmediata).", "Media", List.of(id)));
                }
            }
        }

        String resumenTexto = "Comparado con MercadoLibre, tu catálogo cubre " + ind.cubiertas() + " de las "
                + ind.busquedas() + " búsquedas en tendencia de tus rubros (" + pct(ind.coberturaPct()) + ")."
                + (ind.stockBajo() == 1 ? " Hay 1 búsqueda en tendencia que coincide con un producto con stock bajo."
                        : ind.stockBajo() > 1 ? " Hay " + ind.stockBajo() + " búsquedas en tendencia que coinciden con "
                        + "productos con stock bajo." : "")
                + (ind.sinCatalogo() == 1 ? " Hay 1 búsqueda sin un producto parecido en tu catálogo."
                        : ind.sinCatalogo() > 1 ? " Hay " + ind.sinCatalogo() + " búsquedas sin un producto parecido "
                        + "en tu catálogo." : "");
        String conclusion = "Las búsquedas en tendencia reflejan lo que la gente pide hoy en MercadoLibre; tus ventas "
                + "reflejan a tus clientes. Usalas juntas para decidir qué comprar y qué mostrar.";
        if (recs.isEmpty()) {
            recs.add(new Recomendacion("Seguir de cerca el mercado",
                    "No hay diferencias importantes entre lo que se busca y lo que vendés. Revisá esta pestaña "
                    + "cada semana para detectar cambios.", "Baja", List.of(m1)));
        }
        return new AnalisisIA(resumenTexto, interpretacion, recs, alertas, conclusion, "Automático (sin IA)");
    }

    private interface Texto {
        String de(FilaMercado f);
    }

    private static void unir(StringBuilder sb, List<FilaMercado> filas, int max, Texto t) {
        for (int i = 0; i < Math.min(max, filas.size()); i++) {
            sb.append(i > 0 ? "; " : "").append(t.de(filas.get(i)));
        }
        if (filas.size() > max) {
            sb.append(" y ").append(filas.size() - max).append(" más");
        }
    }

    private static List<FilaMercado> filtrar(List<FilaMercado> filas, Estado e) {
        return filas.stream().filter(f -> f.estado() == e).toList();
    }

    private static String agregar(List<Hallazgo> h, String categoria, int importancia, String texto) {
        String id = "H" + (h.size() + 1); // mismo formato que el informe: lo exige el verificador
        h.add(new Hallazgo(id, categoria, texto, importancia));
        return id;
    }

    private static String texto(List<Hallazgo> h, String id) {
        return h.stream().filter(x -> x.id().equals(id)).findFirst().map(Hallazgo::texto).orElse("");
    }

    // ================================================================== IA

    private static final String INSTRUCCIONES = """
            Sos un asesor comercial de un comercio de materiales eléctricos de Argentina.
            Vas a recibir HALLAZGOS que comparan el negocio con MercadoLibre (búsquedas en tendencia de la
            última semana en sus rubros y, si están, los más vendidos), calculados por el sistema AMPADMIN.
            Cada hallazgo tiene un id (H1, H2...). Tu trabajo: explicar al dueño cómo está su negocio frente
            al mercado y decirle qué hacer (qué comprar, qué mostrar, qué precios revisar, qué incorporar).

            Reglas obligatorias:
            1. Usá SOLO números que aparezcan textualmente en los hallazgos. No hagas cuentas nuevas.
            2. Cada interpretación, alerta y recomendación debe indicar en "basadoEn" los ids que la justifican.
            3. Las búsquedas en tendencia muestran interés, no ventas: no digas que algo "se vende" en
               MercadoLibre si el hallazgo habla de búsquedas. No atribuyas causas que no estén en los datos.
            4. Recomendaciones concretas y accionables. Prioridad "Alta" solo para productos buscados con stock bajo.
            5. Español rioplatense, claro, sin tecnicismos.
            6. Montos con el formato de los hallazgos: $ 1.234.567. Porcentajes: 12,5 %.

            Respondé solo con JSON:
            {"resumen": "2 o 3 oraciones sobre la posición del negocio frente al mercado",
             "interpretacion": [{"texto": "...", "basadoEn": ["H1"]}],
             "recomendaciones": [{"titulo": "...", "detalle": "...", "prioridad": "Alta|Media|Baja", "basadoEn": ["H3"]}],
             "alertas": [{"texto": "...", "basadoEn": ["H3"]}],
             "comentarioPronostico": "una conclusión de 1 o 2 oraciones con el próximo paso más importante"}
            Entre 3 y 6 interpretaciones y entre 2 y 5 recomendaciones. "alertas" puede estar vacío.
            """;

    /**
     * Redacta el análisis con la IA y lo verifica. Si la IA no está o falla, devuelve la
     * comparación con el análisis automático y un aviso.
     */
    public Comparacion conIA(Comparacion c) {
        return conIA(c, etapa -> { });
    }

    /** Etapas de la consulta a la IA, para mostrar el avance en pantalla. */
    public enum EtapaIA {
        /** Se envió la consulta y se espera la respuesta. */
        CONSULTANDO,
        /** Llegó la respuesta y se verifican los números contra los hallazgos. */
        VERIFICANDO,
        /** La respuesta tenía errores: se le pide a la IA que los corrija. */
        CORRIGIENDO
    }

    public Comparacion conIA(Comparacion c, java.util.function.Consumer<EtapaIA> avance) {
        if (ia == null) {
            return conAnalisis(c, c.analisis(), "La IA no está disponible (" + motivoSinIA
                    + "). Se muestra el análisis automático.");
        }
        try {
            List<Map<String, Object>> lista = new ArrayList<>();
            for (Hallazgo h : c.hallazgos()) {
                Map<String, Object> x = new LinkedHashMap<>();
                x.put("id", h.id());
                x.put("tema", h.categoria());
                x.put("importancia", h.importancia() == 3 ? "alta" : h.importancia() == 2 ? "media" : "baja");
                x.put("texto", h.texto());
                lista.add(x);
            }
            String mensaje = "HALLAZGOS:\n" + Json.escribir(lista);
            NVerificadorIA.Verificacion v = null;
            for (int intento = 1; intento <= INTENTOS_IA; intento++) {
                avance.accept(intento == 1 ? EtapaIA.CONSULTANDO : EtapaIA.CORRIGIENDO);
                String respuesta = ia.completar(INSTRUCCIONES, mensaje, NVerificadorIA.esquema());
                avance.accept(EtapaIA.VERIFICANDO);
                v = NVerificadorIA.verificar(respuesta, c.hallazgos(), c.analisis());
                if (v.problemas().isEmpty() || intento == INTENTOS_IA) {
                    break;
                }
                mensaje = "HALLAZGOS:\n" + Json.escribir(lista) + "\n\nTu respuesta anterior fue:\n" + respuesta
                        + "\n\nTenía estos problemas, corregilos respetando las reglas:\n- "
                        + String.join("\n- ", v.problemas());
            }
            return conAnalisis(c, NVerificadorIA.completar(v.analisis(), c.analisis()), null);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return conAnalisis(c, c.analisis(), "Se interrumpió la consulta a la IA. Se muestra el análisis automático.");
        } catch (Exception e) {
            String motivo = e instanceof ServicioIA.Fallo ? e.getMessage() : "No se pudo usar la IA.";
            return conAnalisis(c, c.analisis(), motivo + " Se muestra el análisis automático.");
        }
    }

    private static Comparacion conAnalisis(Comparacion c, AnalisisIA a, String aviso) {
        return new Comparacion(c.fechaMercado(), c.desde(), c.hasta(), c.indicadores(), c.mercado(), c.propios(),
                c.precios(), c.hallazgos(), a, aviso);
    }

    // ================================================================== formato

    private static String unidades(double v) {
        return v == Math.rint(v) ? String.format(FormatoAR.ES_AR, "%,d", (long) v) : FormatoAR.num(v);
    }

    private static String pct(double v) {
        return FormatoAR.pct(v);
    }

    private static String signo(double v) {
        return (v > 0 ? "+" : "") + FormatoAR.pct(v);
    }

    static String capitalizar(String t) {
        if (t == null || t.isBlank()) {
            return t;
        }
        String x = t.strip();
        return x.substring(0, 1).toUpperCase(new Locale("es", "AR")) + x.substring(1);
    }
}
