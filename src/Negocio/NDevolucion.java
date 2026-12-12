package Negocio;

import Conexiones.SqlConection;
import Datos.DDevolucion;
import Datos.DDevolucion.DatosComprobante;
import Datos.DDevolucion.EntradaHistorial;
import Datos.DDevolucion.RenglonVendido;
import Datos.DDevolucion.VentaPorBoleta;
import Datos.DMovimientoCaja;
import Datos.DProducto;
import Modelos.DetalleDevolucion;
import Modelos.Devolucion;
import Modelos.MovimientoCaja;
import Modelos.Usuario;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

public class NDevolucion {

    private static final System.Logger LOG = System.getLogger(NDevolucion.class.getName());
    private static final BigDecimal MAXIMO = new BigDecimal("9999999999999999.99");
    private final SqlConection conexion = new SqlConection();
    private final DDevolucion datos = new DDevolucion();
    private final DProducto productos = new DProducto();
    private final DMovimientoCaja caja = new DMovimientoCaja();

    public enum Compensacion {
        Vale, Dinero
    }

    public record RenglonSolicitado(int idDetalleVenta, int cantidad) {
    }

    public record RenglonDisponible(RenglonVendido venta, long cantidadDisponible) {
    }

    public record ImporteRenglon(int idDetalleVenta, int idProducto, int cantidad,
            BigDecimal importeNeto, BigDecimal importeFinal) {
    }

    public record Estimacion(int numVenta, List<ImporteRenglon> renglones, BigDecimal total) {
    }

    public static final class ResultadoIncierto extends SQLException {
        private final Integer idDevolucion;

        private ResultadoIncierto(Integer idDevolucion, Throwable causa) {
            super("No se pudo confirmar el resultado de la devolución. Verificá el historial antes de volver a intentar.",
                    causa);
            this.idDevolucion = idDevolucion;
        }

        public Integer getIdDevolucion() {
            return idDevolucion;
        }
    }

    public Optional<VentaPorBoleta> buscarPorBoleta(int numVenta) throws SQLException {
        validarId(numVenta);
        try (Connection con = conexion.getConexion()) {
            return datos.buscarPorBoleta(con, numVenta);
        }
    }

    public List<RenglonDisponible> listarRenglones(int idVenta) throws SQLException {
        validarId(idVenta);
        try (Connection con = conexion.getConexion()) {
            return datos.listarRenglonesVenta(con, idVenta).stream()
                    .map(r -> new RenglonDisponible(r, disponible(r)))
                    .toList();
        }
    }

    public Estimacion estimar(int numVenta, List<RenglonSolicitado> solicitud) throws SQLException {
        validarId(numVenta);
        Map<Integer, Integer> cantidades = validarSolicitud(solicitud);
        try (Connection con = conexion.getConexion()) {
            VentaPorBoleta venta = datos.buscarPorBoleta(con, numVenta).orElseThrow(NDevolucion::ventaInexistente);
            return calcular(venta, datos.listarRenglonesVenta(con, venta.idVenta()), cantidades);
        }
    }

    public Devolucion registrar(Usuario autenticado, int idVenta, List<RenglonSolicitado> solicitud,
            String motivo, Compensacion compensacion, boolean reponeStock) throws SQLException {
        Devolucion confirmada = null;
        try (Connection con = conexion.getConexion()) {
            datos.configurarSesionEscritura(con);
            con.setAutoCommit(false);
            boolean commitIniciado = false;
            Devolucion registrada = null;
            try {
                registrada = registrarEnTransaccion(con, autenticado, idVenta, solicitud, motivo, compensacion,
                        reponeStock);
                commitIniciado = true;
                con.commit();
                confirmada = registrada;
            } catch (SQLException | RuntimeException e) {
                Integer id = registrada == null ? null : registrada.getIdDevolucion();
                try {
                    con.rollback();
                } catch (SQLException | RuntimeException rollback) {
                    e.addSuppressed(rollback);
                    throw new ResultadoIncierto(id, e);
                }
                if (commitIniciado) {
                    throw new ResultadoIncierto(id, e);
                }
                throw e;
            }
        } catch (SQLException | RuntimeException e) {
            if (confirmada == null) {
                throw e;
            }
            LOG.log(System.Logger.Level.WARNING, "Falló el cierre de la conexión después de confirmar la devolución.", e);
        }
        return confirmada;
    }

    Devolucion registrarEnTransaccion(Connection con, Usuario autenticado, int idVenta,
            List<RenglonSolicitado> solicitud, String motivo, Compensacion compensacion, boolean reponeStock)
            throws SQLException {
        validarId(idVenta);
        if (compensacion == null) {
            throw new IllegalArgumentException("Seleccioná Vale o Dinero.");
        }
        String motivoValidado = normalizarMotivo(motivo);
        Map<Integer, Integer> cantidades = validarSolicitud(solicitud);
        VentaPorBoleta venta = datos.bloquearVenta(con, idVenta).orElseThrow(NDevolucion::ventaInexistente);
        int responsable = autorizar(con, autenticado);
        Estimacion estimacion = calcular(venta, datos.listarRenglonesVenta(con, idVenta), cantidades);
        if (estimacion.total().signum() <= 0) {
            throw new IllegalArgumentException("El importe total de la devolución debe ser mayor que cero.");
        }

        Integer idEgreso = null;
        if (compensacion == Compensacion.Dinero) {
            MovimientoCaja egreso = new MovimientoCaja(0, "Egreso", estimacion.total(),
                    "Devolución de boleta " + venta.numVenta(), null, responsable, null, null);
            idEgreso = caja.insertarConId(con, egreso);
        }
        Devolucion devolucion = new Devolucion(0, idVenta, compensacion.name(), motivoValidado,
                reponeStock, null, responsable, null, idEgreso);
        int id = datos.insertar(con, devolucion);
        for (ImporteRenglon renglon : estimacion.renglones()) {
            datos.insertarDetalle(con, new DetalleDevolucion(id, renglon.idDetalleVenta(), renglon.cantidad(),
                    renglon.importeNeto(), renglon.importeFinal()));
        }
        if (reponeStock) {
            reponer(con, estimacion.renglones());
        }
        return datos.buscarPorId(con, id).orElseThrow(() -> new SQLException("No se recuperó la devolución registrada."));
    }

    public Optional<Devolucion> buscarPorId(int idDevolucion) throws SQLException {
        validarId(idDevolucion);
        try (Connection con = conexion.getConexion()) {
            return datos.buscarPorId(con, idDevolucion);
        }
    }

    public List<DetalleDevolucion> listarDetalles(int idDevolucion) throws SQLException {
        validarId(idDevolucion);
        try (Connection con = conexion.getConexion()) {
            return datos.listarDetalles(con, idDevolucion);
        }
    }

    public List<EntradaHistorial> listarHistorial() throws SQLException {
        try (Connection con = conexion.getConexion()) {
            return datos.listarHistorial(con);
        }
    }

    public List<EntradaHistorial> listarHistorial(java.time.LocalDate desde, java.time.LocalDate hasta)
            throws SQLException {
        if (desde == null || hasta == null || desde.isAfter(hasta) || hasta.equals(java.time.LocalDate.MAX)) {
            throw new IllegalArgumentException("Indique un rango de fechas válido.");
        }
        try (Connection con = conexion.getConexion()) {
            return datos.listarHistorial(con, desde, hasta);
        }
    }

    public DatosComprobante consultarComprobante(int idDevolucion) throws SQLException {
        validarId(idDevolucion);
        try (Connection con = conexion.getConexion()) {
            return datos.buscarComprobante(con, idDevolucion)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "No se encontró una devolución con renglones para emitir el comprobante."));
        }
    }

    private void reponer(Connection con, List<ImporteRenglon> renglones) throws SQLException {
        Map<Integer, Integer> porStock = new TreeMap<>();
        for (ImporteRenglon renglon : renglones) {
            int idStock = productos.obtenerIdStockParaVenta(con, renglon.idProducto());
            porStock.merge(idStock, renglon.cantidad(), Math::addExact);
        }
        for (var fila : porStock.entrySet()) {
            productos.reponerStockPorFila(con, fila.getKey(), fila.getValue());
        }
    }

    private int autorizar(Connection con, Usuario autenticado) throws SQLException {
        if (autenticado == null || autenticado.getId() <= 0 || autenticado.getIdRol() == null) {
            throw new SecurityException("Se requiere una sesión autenticada.");
        }
        Usuario actual = datos.buscarUsuarioResponsable(con, autenticado.getId())
                .orElseThrow(() -> new SecurityException("No se encontró al usuario de la sesión."));
        var rol = actual.getIdRol();
        if (!"Activo".equalsIgnoreCase(actual.getEstado()) || rol.getIdRol() <= 0
                || rol.getIdRol() != autenticado.getIdRol().getIdRol()) {
            throw new SecurityException("La sesión no corresponde a un usuario activo con el mismo rol. Volvé a ingresar.");
        }
        if (!"Cajero".equalsIgnoreCase(rol.getNomRol()) && !"Gerente".equalsIgnoreCase(rol.getNomRol())) {
            throw new SecurityException("Solo Cajero o Gerente pueden registrar devoluciones.");
        }
        return actual.getId();
    }

    private static Estimacion calcular(VentaPorBoleta venta, List<RenglonVendido> vendidos,
            Map<Integer, Integer> cantidades) {
        if (!"Pagada".equals(venta.estado())) {
            throw new IllegalArgumentException("Solo se pueden devolver ventas pagadas.");
        }
        List<ImporteRenglon> resultado = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO.setScale(2);
        for (RenglonVendido vendido : vendidos) {
            Integer cantidad = cantidades.get(vendido.idDetalleVenta());
            if (cantidad == null) {
                continue;
            }
            if (cantidad > disponible(vendido) || vendido.cantidadDevuelta() < 0) {
                throw new IllegalArgumentException("La cantidad supera lo disponible para devolver del renglón "
                        + vendido.idDetalleVenta() + ".");
            }
            BigDecimal bruto = importeHistorico(venta, vendido, vendidos.size());
            if (!esImporteHistorico(vendido.importeNeto()) || bruto.compareTo(vendido.importeNeto()) < 0) {
                throw new IllegalArgumentException("Los importes históricos del renglón no son consistentes.");
            }
            long acumulado = vendido.cantidadDevuelta() + cantidad;
            BigDecimal neto = diferenciaAcumulada(vendido.importeNeto(), vendido.importeNetoDevuelto(),
                    acumulado, vendido.cantidadVendida());
            BigDecimal finalRenglon = diferenciaAcumulada(bruto, vendido.importeDevuelto(),
                    acumulado, vendido.cantidadVendida());
            resultado.add(new ImporteRenglon(vendido.idDetalleVenta(), vendido.idProducto(), cantidad,
                    neto, finalRenglon));
            total = total.add(finalRenglon);
        }
        if (resultado.size() != cantidades.size()) {
            throw new IllegalArgumentException("Uno o más renglones no pertenecen a la venta.");
        }
        if (!esImporteHistorico(venta.total()) || total.compareTo(venta.total()) > 0) {
            throw new IllegalArgumentException("El importe a devolver supera el total verificable de la venta.");
        }
        return new Estimacion(venta.numVenta(), List.copyOf(resultado), total);
    }

    private static BigDecimal importeHistorico(VentaPorBoleta venta, RenglonVendido renglon, int cantidadRenglones) {
        BigDecimal bruto = renglon.importeConImpuestos();
        // Sin captura por renglón, un cobro individual permite reconstruir solo el caso simple sin financiación.
        if (bruto == null && cantidadRenglones == 1
                && (venta.modalidad() == null || "Directa".equals(venta.modalidad()))
                && venta.cuotas() == 1 && venta.interes() != null && venta.interes().signum() == 0
                && venta.cobroVinculado() != null
                && esImporteHistorico(venta.total()) && venta.cobroVinculado().monto().compareTo(venta.total()) == 0) {
            bruto = venta.total();
        }
        if (!esImporteHistorico(bruto)) {
            throw new IllegalArgumentException("No se puede comprobar el importe histórico con impuestos del renglón "
                    + renglon.idDetalleVenta() + ".");
        }
        return bruto;
    }

    private static BigDecimal diferenciaAcumulada(BigDecimal base, BigDecimal previo, long acumulado, int vendido) {
        BigDecimal objetivo = base.multiply(BigDecimal.valueOf(acumulado))
                .divide(BigDecimal.valueOf(vendido), 2, RoundingMode.HALF_UP);
        if (!esImporteHistorico(previo) || previo.compareTo(objetivo) > 0) {
            throw new IllegalArgumentException("Los importes de devoluciones anteriores no son consistentes.");
        }
        return objetivo.subtract(previo);
    }

    private static boolean esImporteHistorico(BigDecimal importe) {
        return importe != null && importe.signum() >= 0 && importe.compareTo(MAXIMO) <= 0
                && importe.stripTrailingZeros().scale() <= 2;
    }

    private static long disponible(RenglonVendido renglon) {
        return Math.max(0, (long) renglon.cantidadVendida() - renglon.cantidadDevuelta());
    }

    private static Map<Integer, Integer> validarSolicitud(List<RenglonSolicitado> solicitud) {
        if (solicitud == null || solicitud.isEmpty()) {
            throw new IllegalArgumentException("Seleccioná al menos un renglón para devolver.");
        }
        Map<Integer, Integer> cantidades = new HashMap<>();
        for (RenglonSolicitado renglon : solicitud) {
            if (renglon == null || renglon.idDetalleVenta() <= 0 || renglon.cantidad() <= 0) {
                throw new IllegalArgumentException("La cantidad a devolver debe ser mayor que cero.");
            }
            if (cantidades.putIfAbsent(renglon.idDetalleVenta(), renglon.cantidad()) != null) {
                throw new IllegalArgumentException("El mismo renglón no puede seleccionarse dos veces.");
            }
        }
        return cantidades;
    }

    private static String normalizarMotivo(String motivo) {
        String valor = motivo == null ? "" : motivo.strip();
        if (valor.length() > 250) {
            throw new IllegalArgumentException("El motivo admite hasta 250 caracteres.");
        }
        return valor.isEmpty() ? null : valor;
    }

    private static void validarId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("El número o identificador debe ser mayor que cero.");
        }
    }

    private static IllegalArgumentException ventaInexistente() {
        return new IllegalArgumentException("No se encontró la venta indicada.");
    }
}
