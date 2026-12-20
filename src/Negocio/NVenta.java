package Negocio;

import Conexiones.SqlConection;
import Datos.DDetalleVenta;
import Datos.DProducto;
import Datos.DVenta;
import Modelos.DetalleVenta;
import Modelos.Venta;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class NVenta {

    private static final System.Logger LOG = System.getLogger(NVenta.class.getName());
    private static final BigDecimal CENTAVO = new BigDecimal("0.01");
    private static final BigDecimal MEDIO_CENTAVO = new BigDecimal("0.005");

    private record ImporteHistorico(DetalleVenta detalle, BigDecimal neto, BigDecimal bruto,
            BigDecimal redondeado, BigDecimal tasa) {
        BigDecimal residuo() {
            return bruto.subtract(redondeado);
        }
    }

    /** Si las bases y el total no se pueden conciliar, deja el histórico sin informar. */
    public static boolean capturarImportesHistoricos(double totalComercial, List<DetalleVenta> detalles,
            Map<DetalleVenta, BigDecimal> tasasAplicadas) {
        detalles.forEach(d -> d.setImporteConImpuestos(null));
        if (!Double.isFinite(totalComercial) || totalComercial < 0) {
            return false;
        }
        List<ImporteHistorico> importes = new ArrayList<>();
        BigDecimal sumaBruta = BigDecimal.ZERO;
        BigDecimal sumaRedondeada = BigDecimal.ZERO;
        for (DetalleVenta detalle : detalles) {
            BigDecimal tasa = tasasAplicadas.get(detalle);
            if (tasa == null || tasa.signum() < 0 || !Double.isFinite(detalle.getImporte())
                    || detalle.getImporte() < 0) {
                return false;
            }
            // Conserva el mismo valor real que se envía a SQL al insertar DetalleVenta.importe.
            BigDecimal neto = BigDecimal.valueOf((double) detalle.getImporte());
            BigDecimal bruto = neto.add(neto.multiply(tasa).movePointLeft(2));
            BigDecimal redondeado = moneda(bruto);
            importes.add(new ImporteHistorico(detalle, moneda(neto), bruto, redondeado, tasa));
            sumaBruta = sumaBruta.add(bruto);
            sumaRedondeada = sumaRedondeada.add(redondeado);
        }
        BigDecimal total = moneda(BigDecimal.valueOf((double) totalComercial));
        BigDecimal diferencia = total.subtract(sumaRedondeada);
        BigDecimal tolerancia = MEDIO_CENTAVO.multiply(BigDecimal.valueOf(detalles.size() + 1L));
        if (total.subtract(sumaBruta).abs().compareTo(tolerancia) > 0 || total.precision() > 18) {
            return false;
        }
        if (diferencia.signum() != 0) {
            boolean sumar = diferencia.signum() > 0;
            BigDecimal paso = sumar ? CENTAVO : CENTAVO.negate();
            Comparator<ImporteHistorico> porResiduo = Comparator.comparing(ImporteHistorico::residuo);
            importes.sort(sumar ? porResiduo.reversed() : porResiduo);
            for (int i = 0; i < importes.size() && diferencia.signum() != 0; i++) {
                ImporteHistorico importe = importes.get(i);
                BigDecimal ajustado = importe.redondeado().add(paso);
                if (importe.tasa().signum() > 0 && importe.bruto().signum() > 0
                        && ajustado.compareTo(importe.neto()) >= 0) {
                    importes.set(i, new ImporteHistorico(importe.detalle(), importe.neto(),
                            importe.bruto(), ajustado, importe.tasa()));
                    diferencia = diferencia.subtract(paso);
                }
            }
            if (diferencia.signum() != 0) {
                return false;
            }
        }
        importes.forEach(i -> i.detalle().setImporteConImpuestos(i.redondeado()));
        return true;
    }

    private static BigDecimal moneda(BigDecimal importe) {
        return importe.setScale(2, RoundingMode.HALF_UP);
    }

    public static final class ResultadoIncierto extends SQLException {
        ResultadoIncierto(int idVenta, int numero, Throwable causa) {
            super("No se pudo confirmar el resultado de la operación."
                    + (idVenta > 0 ? " Verificá el ID " + idVenta + " (número " + numero + ")." : "")
                    + " Revisá el registro y el stock antes de volver a cargar la venta.", causa);
        }
    }

    public static int registrar(Venta venta, List<DetalleVenta> carrito) throws SQLException {
        if (venta == null || carrito == null || carrito.isEmpty()) {
            throw new IllegalArgumentException("La venta debe tener una cabecera y al menos un detalle.");
        }
        List<DetalleVenta> detalles = List.copyOf(carrito);
        return registrar(new SqlConection().getConexion(), venta, detalles);
    }

    static int registrar(Connection conexion, Venta venta, List<DetalleVenta> detalles) throws SQLException {
        int idVenta = 0;
        int numero = 0;
        Venta.Modalidad modalidad = null;
        boolean confirmado = false;
        try (Connection con = conexion) {
            con.setAutoCommit(false);
            boolean commitIniciado = false;
            try {
                DVenta ventas = new DVenta();
                DProducto productos = new DProducto();
                DDetalleVenta lineas = new DDetalleVenta();
                modalidad = ventas.obtenerModalidad(con, venta.getIdCliente());
                numero = ventas.obtenerProximoNumVenta(con);
                idVenta = ventas.insertarConId(con, venta, numero, modalidad);
                descontarStock(con, productos, detalles);
                for (DetalleVenta detalle : detalles) {
                    if (lineas.insertar(con, idVenta, detalle) != 1) {
                        throw new SQLException("El detalle de venta no afectó exactamente una fila.");
                    }
                }
                commitIniciado = true;
                con.commit();
                confirmado = true;
            } catch (SQLException | RuntimeException e) {
                boolean rollbackConfirmado = false;
                try {
                    con.rollback();
                    rollbackConfirmado = true;
                } catch (SQLException | RuntimeException falloRollback) {
                    e.addSuppressed(falloRollback);
                }
                if (commitIniciado || !rollbackConfirmado) {
                    throw new ResultadoIncierto(idVenta, numero, e);
                }
                throw e;
            }
        } catch (SQLException | RuntimeException e) {
            if (!confirmado) {
                throw e;
            }
            // Un error al cerrar la conexión no cambia un commit que ya retornó con éxito.
            LOG.log(System.Logger.Level.WARNING, "Falló el cierre de la conexión de una venta confirmada.", e);
        }
        venta.setIdVenta(idVenta);
        venta.setNumVenta(numero);
        venta.setModalidad(modalidad);
        return idVenta;
    }

    private static void descontarStock(Connection con, DProducto productos, List<DetalleVenta> detalles)
            throws SQLException {
        Map<Integer, Integer> porProducto = new TreeMap<>();
        for (DetalleVenta detalle : detalles) {
            if (detalle.getCantidad() <= 0) {
                throw new IllegalArgumentException("La cantidad de cada detalle debe ser mayor que cero.");
            }
            porProducto.merge(detalle.getIdProducto(), detalle.getCantidad(), Math::addExact);
        }

        Map<Integer, Integer> porStock = new TreeMap<>();
        for (var producto : porProducto.entrySet()) {
            int idStock = productos.obtenerIdStockParaVenta(con, producto.getKey());
            porStock.merge(idStock, producto.getValue(), Math::addExact);
        }
        for (var stock : porStock.entrySet()) {
            productos.descontarStockPorFila(con, stock.getKey(), stock.getValue());
        }
    }

    public List<Venta> listarVentasCliente(int idCliente) {
        DVenta dVenta = new DVenta();

        try {
            return dVenta.listarVentasCliente(idCliente);
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public int obtenerCantidadVentasPendientes(int idCliente) {
        DVenta dVenta = new DVenta();
        try {
            return dVenta.obtenerCantidadVentasPendientes(idCliente);
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    public double obtenerMontoVentasPendientes(int idCliente) {
        DVenta dVenta = new DVenta();
        try {
            return dVenta.obtenerMontoVentasPendientes(idCliente);
        } catch (Exception e) {
            e.printStackTrace();
            return 0.0;
        }
    }
}
