package Datos;

import Conexiones.SqlConection;
import Modelos.Cliente;
import Modelos.CobroCuentaCorriente;
import Modelos.Venta;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Datos de la pantalla "Gestión de pagos" de cuentas corrientes.
 *
 * Una venta está pendiente de pago mientras su estado no sea 'Pagada'. Al registrar un
 * cobro se marcan como 'Pagada' exactamente las ventas que se cobraron, así una venta
 * hecha el mismo día pero después del pago sigue apareciendo.
 * Si la tabla Venta no tuviera la columna estado, se usa la fecha del último cobro.
 */
public class DPagoCuentaCorriente {

    private final SqlConection sqlCon = new SqlConection();

    /** Busca cuentas corrientes activas por razón social o CUIT/CUIL (también sin guiones). */
    public List<Object[]> buscarClientes(String razonSocial, String cuit) throws Exception {
        String rs = razonSocial == null ? "" : razonSocial.trim();
        String cu = cuit == null ? "" : cuit.replaceAll("[^0-9]", "");
        StringBuilder sql = new StringBuilder(
                "SELECT c.*, ci.descripcion AS condIva FROM Cliente c "
                + "LEFT JOIN CondIva ci ON ci.idCondIva = c.idCondIva "
                + "WHERE UPPER(c.estado) = 'ACTIVO' AND c.tipoCliente = 'Cuenta Corriente' AND (1 = 0");
        if (!rs.isEmpty()) {
            sql.append(" OR c.razonSocial LIKE ?");
        }
        if (!cu.isEmpty()) {
            sql.append(" OR REPLACE(REPLACE(REPLACE(c.cuit, '-', ''), ' ', ''), '.', '') LIKE ?");
        }
        sql.append(") ORDER BY c.razonSocial");

        List<Object[]> lista = new ArrayList<>();
        try (Connection con = sqlCon.getConexion(); PreparedStatement ps = con.prepareStatement(sql.toString())) {
            int i = 1;
            if (!rs.isEmpty()) {
                ps.setString(i++, "%" + rs + "%");
            }
            if (!cu.isEmpty()) {
                ps.setString(i++, "%" + cu + "%");
            }
            try (ResultSet r = ps.executeQuery()) {
                while (r.next()) {
                    Cliente c = new Cliente();
                    c.setIdCliente(r.getInt("idCliente"));
                    c.setRazonSocial(r.getString("razonSocial"));
                    c.setTelefono(r.getString("telefono"));
                    c.setCuit(r.getString("cuit"));
                    c.setDomicilio(r.getString("domicilio"));
                    c.setMail(r.getString("mail"));
                    c.setTipoCliente(r.getString("tipoCliente"));
                    c.setEstado(r.getString("estado"));
                    c.setTipoPersona(r.getString("tipoPersona"));
                    c.setIdCondIva(r.getInt("idCondIva"));
                    lista.add(new Object[]{c, r.getString("condIva")});
                }
            }
        } catch (SQLException e) {
            throw new Exception("Error al buscar la cuenta corriente: " + e.getMessage());
        }
        return lista;
    }

    /** Descripción de la condición frente al IVA de un cliente. */
    public String condicionIva(int idCondIva) {
        String sql = "SELECT descripcion FROM CondIva WHERE idCondIva = ?";
        try (Connection con = sqlCon.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCondIva);
            try (ResultSet r = ps.executeQuery()) {
                if (r.next()) {
                    return r.getString(1);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al buscar la condición de IVA: " + e.getMessage());
        }
        return "";
    }

    /** Ventas del cliente que todavía no se pagaron, de la más vieja a la más nueva. */
    public List<Venta> ventasPendientes(int idCliente) throws Exception {
        try (Connection con = sqlCon.getConexion()) {
            String sql;
            if (tieneColumnaEstado(con)) {
                sql = "SELECT * FROM Venta WHERE idCliente = ? "
                        + "AND (estado IS NULL OR estado <> 'Pagada') ORDER BY fecha, numVenta";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, idCliente);
                    return leerVentas(ps);
                }
            }
            // Sin columna estado: ventas posteriores al último cobro
            Timestamp ultimo = ultimoPago(con, idCliente);
            sql = "SELECT * FROM Venta WHERE idCliente = ? AND (? IS NULL OR fecha > ?) ORDER BY fecha, numVenta";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, idCliente);
                ps.setTimestamp(2, ultimo);
                ps.setTimestamp(3, ultimo);
                return leerVentas(ps);
            }
        } catch (SQLException e) {
            throw new Exception("Error al listar las ventas pendientes: " + e.getMessage());
        }
    }

    /**
     * Registra el cobro y marca como pagadas las ventas cobradas, todo en una transacción.
     * Devuelve el id del cobro (o 0 si la tabla no lo devuelve).
     */
    public int registrarPago(CobroCuentaCorriente cobro, List<Integer> idsVentas) throws Exception {
        String sqlCobro = "INSERT INTO CobroCuentaCorriente (total, totalCompras, fechaPago, cuotas, interes, descuento, codMP, codCli) "
                + "VALUES (?, ?, GETDATE(), ?, ?, ?, ?, ?)";
        Connection con = null;
        try {
            con = sqlCon.getConexion();
            con.setAutoCommit(false);
            int id = 0;
            try (PreparedStatement ps = con.prepareStatement(sqlCobro, java.sql.Statement.RETURN_GENERATED_KEYS)) {
                ps.setDouble(1, cobro.getTotal());
                ps.setInt(2, cobro.getTotalCompras());
                ps.setInt(3, cobro.getCuotas());
                ps.setDouble(4, cobro.getInteres());
                ps.setBoolean(5, cobro.isDescuento());
                ps.setInt(6, cobro.getCodMp());
                ps.setInt(7, cobro.getCodCli());
                if (ps.executeUpdate() == 0) {
                    throw new SQLException("No se insertó el cobro");
                }
                try (ResultSet k = ps.getGeneratedKeys()) {
                    if (k != null && k.next()) {
                        id = k.getInt(1);
                    }
                }
            }
            if (tieneColumnaEstado(con) && idsVentas != null && !idsVentas.isEmpty()) {
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE Venta SET estado = 'Pagada' WHERE idVenta = ? AND idCliente = ?")) {
                    for (Integer idVenta : idsVentas) {
                        ps.setInt(1, idVenta);
                        ps.setInt(2, cobro.getCodCli());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
            }
            con.commit();
            return id;
        } catch (SQLException e) {
            if (con != null) {
                try {
                    con.rollback();
                } catch (SQLException ignorada) {
                }
            }
            throw new Exception("No se pudo registrar el pago: " + e.getMessage());
        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true);
                    con.close();
                } catch (SQLException ignorada) {
                }
            }
        }
    }

    private static Timestamp ultimoPago(Connection con, int idCliente) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT MAX(fechaPago) FROM CobroCuentaCorriente WHERE codCli = ?")) {
            ps.setInt(1, idCliente);
            try (ResultSet r = ps.executeQuery()) {
                return r.next() ? r.getTimestamp(1) : null;
            }
        }
    }

    private static boolean tieneColumnaEstado(Connection con) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("SELECT COL_LENGTH('Venta', 'estado')");
                ResultSet r = ps.executeQuery()) {
            return r.next() && r.getObject(1) != null;
        }
    }

    private static List<Venta> leerVentas(PreparedStatement ps) throws SQLException {
        List<Venta> lista = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Venta v = new Venta();
                v.setIdVenta(rs.getInt("idVenta"));
                v.setNumVenta(rs.getInt("numVenta"));
                Timestamp f = rs.getTimestamp("fecha");
                v.setFecha(f == null ? null : new java.util.Date(f.getTime()));
                v.setTotal(rs.getFloat("total"));
                v.setCuotas(rs.getInt("cuotas"));
                v.setInteres(rs.getFloat("interes"));
                v.setTipoComprobante(rs.getString("tipoComprobante"));
                v.setIdMetodoPago(rs.getInt("idMetodoPago"));
                v.setIdIVA(rs.getInt("idIVA"));
                v.setIdCliente(rs.getInt("idCliente"));
                v.setIdVendedor(rs.getInt("idVendedor"));
                lista.add(v);
            }
        }
        return lista;
    }
}
