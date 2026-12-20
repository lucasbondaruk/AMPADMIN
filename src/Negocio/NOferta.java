package Negocio;

import Datos.DOferta;
import Datos.DPromocion;
import Modelos.MetodoPago;
import Modelos.Oferta;
import Modelos.Producto;
import Modelos.Promocion;
import Conexiones.SqlConection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class NOferta {

    public record ReglasVenta(List<Oferta> ofertas, List<Promocion> promociones, boolean migrada) {
    }

    private static final long VIGENCIA_CACHE_MS = 30_000;
    private static final java.time.format.DateTimeFormatter DIA = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static ReglasVenta cache;
    private static LocalDate cacheDia;
    private static long cacheHasta;

    private final DOferta datos = new DOferta();
    private final DPromocion datosPromocion = new DPromocion();

    public List<Oferta> listarActivas() throws SQLException {
        return datos.listar(true, LocalDate.now());
    }

    public List<Oferta> listarTodas() throws SQLException {
        return datos.listar(false, LocalDate.now());
    }

    public boolean migrada() throws SQLException {
        return datos.migrada();
    }

    public int guardar(Oferta oferta) throws SQLException {
        validar(oferta, oferta.getIdOferta() > 0 ? datos.fechaInicio(oferta.getIdOferta()) : null, LocalDate.now());
        int id = datos.guardar(oferta);
        invalidarCache();
        return id;
    }

    public boolean cambiarEstado(int idOferta, boolean activa) throws SQLException {
        boolean ok = datos.cambiarEstado(idOferta, activa);
        invalidarCache();
        return ok;
    }

    public static void validar(Oferta o) {
        validar(o, null, LocalDate.now());
    }

    public static void validarVigencia(String que, LocalDate desde, LocalDate hasta, LocalDate desdeAnterior, LocalDate hoy) {
        if (desde == null) {
            throw new IllegalArgumentException("Elija desde qué día vale " + que + ".");
        }
        LocalDate minimo = desdeAnterior != null && desdeAnterior.isBefore(hoy) ? desdeAnterior : hoy;
        if (desde.isBefore(minimo)) {
            throw new IllegalArgumentException(desdeAnterior == null
                    ? "La fecha de inicio no puede ser anterior a hoy (" + hoy.format(DIA) + ")."
                    : "La fecha de inicio no puede ser anterior a " + minimo.format(DIA) + ".");
        }
        if (desde.isAfter(hoy.plusYears(2))) {
            throw new IllegalArgumentException("La fecha de inicio no puede ser más de 2 años en el futuro.");
        }
        if (hasta != null) {
            if (hasta.isBefore(desde)) {
                throw new IllegalArgumentException("La fecha de fin no puede ser anterior a la de inicio.");
            }
            if (hasta.isBefore(hoy)) {
                throw new IllegalArgumentException("La fecha de fin ya pasó. Elija una fecha desde hoy en adelante.");
            }
            if (!hasta.isBefore(DOferta.SIN_FIN)) {
                throw new IllegalArgumentException("La fecha de fin no es válida. Si no tiene vencimiento, marque \"Sin fecha de fin\".");
            }
        }
    }

    public static void validar(Oferta o, LocalDate desdeAnterior, LocalDate hoy) {
        if (o == null) {
            throw new IllegalArgumentException("Complete los datos de la oferta.");
        }
        String nombre = o.getNombre() == null ? "" : o.getNombre().trim();
        if (nombre.isEmpty()) {
            throw new IllegalArgumentException("Ingrese un nombre para la oferta.");
        }
        if (nombre.length() > 100) {
            throw new IllegalArgumentException("El nombre puede tener hasta 100 caracteres.");
        }
        o.setNombre(nombre);
        double p = o.getDescuentoPorcentaje();
        if (!Double.isFinite(p) || p < 1 || p > 100 || p != Math.rint(p)) {
            throw new IllegalArgumentException("El descuento debe ser un número entero entre 1 y 100.");
        }
        validarVigencia("la oferta", o.getFechaInicio(), o.getFechaFin(), desdeAnterior, hoy);
        if (o.getProductos().isEmpty() && o.getMetodosPago().isEmpty()) {
            throw new IllegalArgumentException("Elija al menos un producto o un método de pago.");
        }
        Map<Integer, Producto> productos = new LinkedHashMap<>();
        o.getProductos().forEach(pr -> productos.putIfAbsent(pr.getIdProducto(), pr));
        o.setProductos(new ArrayList<>(productos.values()));
        Map<Integer, MetodoPago> metodos = new LinkedHashMap<>();
        o.getMetodosPago().forEach(m -> metodos.putIfAbsent(m.getIdMetodoPago(), m));
        o.setMetodosPago(new ArrayList<>(metodos.values()));
    }

    public List<Producto> productosActivos() throws SQLException {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT p.idProducto, p.codigo, p.descripcion, p.precioUnitario, r.idRubroProducto, "
                + "r.descripcion AS rubro FROM Producto p LEFT JOIN RubroProducto r ON r.idRubroProducto = p.idRubroProducto "
                + "WHERE @ACTIVOS ORDER BY p.descripcion";
        try (Connection con = new SqlConection().getConexion();
                PreparedStatement ps = con.prepareStatement(sql.replace("@ACTIVOS", Datos.DProducto.filtroActivos(con, "p")));
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Producto p = new Producto();
                p.setIdProducto(rs.getInt("idProducto"));
                p.setCodigo(rs.getInt("codigo"));
                p.setDescripcion(rs.getString("descripcion"));
                p.setPrecioUnitario(rs.getDouble("precioUnitario"));
                if (rs.getString("rubro") != null) {
                    p.setIdRubroProducto(new Modelos.RubroProducto(rs.getInt("idRubroProducto"), rs.getString("rubro")));
                }
                lista.add(p);
            }
        }
        return lista;
    }

    public List<MetodoPago> metodosPago() {
        return new NMetodoPago().GetListActivo();
    }

    public ReglasVenta reglasParaVenta() {
        LocalDate hoy = LocalDate.now();
        synchronized (NOferta.class) {
            if (cache != null && hoy.equals(cacheDia) && System.currentTimeMillis() < cacheHasta) {
                return cache;
            }
        }
        ReglasVenta reglas;
        try {
            if (datos.migrada()) {
                List<Oferta> ofertas = datos.listar(true, hoy).stream().filter(o -> o.vigenteEn(hoy)).toList();
                List<Promocion> promos = datosPromocion.listar(true, hoy).stream()
                        .filter(p -> p.vigenteEn(hoy) && CalculadoraPrecios.comboValido(p)).toList();
                reglas = new ReglasVenta(ofertas, promos, true);
            } else {
                reglas = new ReglasVenta(ofertaAnterior(metodosPago()), List.of(), false);
            }
        } catch (SQLException | RuntimeException e) {
            java.util.logging.Logger.getLogger(NOferta.class.getName())
                    .log(java.util.logging.Level.WARNING, "No se pudieron leer las ofertas", e);
            reglas = new ReglasVenta(List.of(), List.of(), false);
        }
        synchronized (NOferta.class) {
            cache = reglas;
            cacheDia = hoy;
            cacheHasta = System.currentTimeMillis() + VIGENCIA_CACHE_MS;
        }
        return reglas;
    }

    public static List<Oferta> ofertaAnterior(List<MetodoPago> metodos) {
        List<MetodoPago> elegidos = metodos.stream()
                .filter(m -> "Efectivo".equals(m.getDescripcion()) || "Transferencia".equals(m.getDescripcion()))
                .toList();
        if (elegidos.isEmpty()) {
            return List.of();
        }
        Oferta o = new Oferta();
        o.setNombre("Efectivo / Transferencia 10 %");
        o.setDescuentoPorcentaje(10);
        o.setFechaInicio(LocalDate.MIN);
        o.setMetodosPago(elegidos);
        return List.of(o);
    }

    public static void invalidarCache() {
        synchronized (NOferta.class) {
            cache = null;
        }
    }
}
