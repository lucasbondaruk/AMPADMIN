package Negocio;

import Conexiones.SqlConection;
import Datos.DCobroDirecto;
import Datos.DMovimientoCaja;
import Modelos.MetodoPago;
import Modelos.MovimientoCaja;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class NCobroDirecto {
    private static final System.Logger LOG = System.getLogger(NCobroDirecto.class.getName());
    private final SqlConection conexion = new SqlConection();
    private final DCobroDirecto datos = new DCobroDirecto();
    private final DMovimientoCaja movimientos = new DMovimientoCaja();

    public static final class ResultadoIncierto extends SQLException {
        ResultadoIncierto(Throwable causa) {
            super("No se pudo confirmar el resultado del cobro. Verificá la boleta antes de volver a intentar.", causa);
        }
    }

    public List<DCobroDirecto.Pendiente> listar() throws SQLException {
        try (Connection con = conexion.getConexion()) {
            return datos.listar(con);
        }
    }

    public List<MetodoPago> metodosActivos() throws SQLException {
        try (Connection con = conexion.getConexion()) {
            return datos.metodosActivos(con);
        }
    }

    /** Método de pago con el que se registró la venta. */
    public MetodoPago metodoDeVenta(int idVenta) throws SQLException {
        try (Connection con = conexion.getConexion()) {
            return datos.metodoDeVenta(con, idVenta);
        }
    }

    public void cobrar(int venta, int metodo, int cajero, BigDecimal totalMostrado, BigDecimal entregado)
            throws SQLException {
        cobrar(conexion.getConexion(), venta, metodo, cajero, totalMostrado, entregado);
    }

    void cobrar(Connection conexion, int venta, int metodo, int cajero, BigDecimal totalMostrado,
            BigDecimal entregado) throws SQLException {
        boolean confirmado = false;
        try (Connection con = conexion) {
            if (cajero <= 0) {
                throw new IllegalArgumentException("Se requiere un cajero autenticado.");
            }
            con.setAutoCommit(false);
            boolean commitIniciado = false;
            try {
                var pendiente = datos.bloquearPendiente(con, venta);
                validarImporte(pendiente);
                if (totalMostrado == null || pendiente.total().compareTo(totalMostrado) != 0) {
                    throw new IllegalArgumentException("El total cambió. Volvé a seleccionar la venta.");
                }
                String medio = datos.bloquearMetodoActivo(con, metodo);
                if (esEfectivo(medio)) {
                    calcularVuelto(pendiente.total(), entregado);
                }
                MovimientoCaja ingreso = new MovimientoCaja();
                ingreso.setTipoMovimiento("Ingreso");
                ingreso.setMotivo("Cobro directo de boleta " + pendiente.numero());
                ingreso.setMonto(pendiente.total());
                ingreso.setIdUsuarioRegistro(cajero);
                ingreso.setIdVenta(venta);
                ingreso.setIdMetodoPago(metodo);
                if (movimientos.insertar(con, ingreso) != 1) {
                    throw new SQLException("No se registró exactamente un ingreso.");
                }
                datos.marcarPagada(con, venta);
                commitIniciado = true;
                con.commit();
                confirmado = true;
            } catch (SQLException | RuntimeException e) {
                try {
                    con.rollback();
                } catch (SQLException | RuntimeException rollback) {
                    e.addSuppressed(rollback);
                    throw new ResultadoIncierto(e);
                }
                if (commitIniciado) {
                    throw new ResultadoIncierto(e);
                }
                throw e;
            }
        } catch (SQLException | RuntimeException e) {
            if (!confirmado) {
                throw e;
            }
            LOG.log(System.Logger.Level.WARNING, "Falló el cierre de la conexión después del cobro.", e);
        }
    }

    public boolean reconciliar(int idVenta) throws SQLException {
        try (Connection con = conexion.getConexion();
                var ps = con.prepareStatement("SELECT v.estado, v.modalidad, m.idMovimientoCaja "
                        + "FROM dbo.Venta v LEFT JOIN dbo.MovimientoCaja m "
                        + "ON m.idVenta=v.idVenta AND m.tipoMovimiento='Ingreso' WHERE v.idVenta=?")) {
            ps.setInt(1, idVenta);
            try (var rs = ps.executeQuery()) {
                if (rs.next() && "Directa".equals(rs.getString("modalidad"))) {
                    boolean ingreso = rs.getObject("idMovimientoCaja") != null;
                    if (ingreso && "Pagada".equals(rs.getString("estado"))) {
                        return true;
                    }
                    if (!ingreso && "Pendiente".equals(rs.getString("estado"))) {
                        return false;
                    }
                }
            }
        }
        throw new SQLException("El estado de la venta y su movimiento requieren revisión.");
    }

    public static void validarImporte(DCobroDirecto.Pendiente venta) {
        if (venta.total() == null || venta.total().signum() <= 0) {
            throw new IllegalArgumentException("La venta no tiene un importe válido.");
        }
        if (venta.cuotas() != 1 || venta.interes() == null || venta.interes().signum() != 0) {
            throw new IllegalArgumentException("Revisá la financiación de esta venta: el total pactado no se puede verificar.");
        }
    }

    public static boolean esEfectivo(String descripcion) {
        return "Efectivo".equalsIgnoreCase(descripcion.trim());
    }

    public static BigDecimal calcularVuelto(BigDecimal total, BigDecimal entregado) {
        if (entregado == null || entregado.scale() > 2 || entregado.compareTo(total) < 0) {
            throw new IllegalArgumentException("Ingresá un importe entregado válido y suficiente.");
        }
        return entregado.subtract(total);
    }
}
