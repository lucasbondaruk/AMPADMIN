package Datos;

import Conexiones.SqlConection;
import Modelos.Cliente;
import Modelos.CobroCuentaCorriente;
import Modelos.Venta;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.HashSet;
import java.util.Set;
import java.util.ArrayList;
import java.util.List;

/** Datos de los cobros de ventas de cuenta corriente. */
public class DPagoCuentaCorriente {

    private static final String DEUDA_CC = "idCliente = ? AND estado = 'Pendiente' "
            + "AND modalidad = 'CuentaCorriente'";
    private static final java.util.logging.Logger LOGGER =
            java.util.logging.Logger.getLogger(DPagoCuentaCorriente.class.getName());

    private final SqlConection sqlCon = new SqlConection();

    public List<Object[]> buscarClientes(String razonSocial, String cuit) throws Exception {
        List<String> palabras = Utilidades.Busqueda.palabras(razonSocial);
        String cu = cuit == null ? "" : cuit.replaceAll("[^0-9]", "");
        StringBuilder sql = new StringBuilder(
                "SELECT c.*, ci.descripcion AS condIva FROM Cliente c "
                + "LEFT JOIN CondIva ci ON ci.idCondIva = c.idCondIva "
                + "WHERE UPPER(c.estado) = 'ACTIVO' AND (c.tipoCliente = 'Cuenta Corriente' "
                + "OR EXISTS (SELECT 1 FROM dbo.Venta v WHERE v.idCliente = c.idCliente "
                + "AND v.estado = 'Pendiente' AND v.modalidad = 'CuentaCorriente')) AND (1 = 0");
        if (!palabras.isEmpty()) {
            sql.append(" OR (");
            for (int k = 0; k < palabras.size(); k++) {
                sql.append(k == 0 ? "" : " AND ").append(Utilidades.Busqueda.columnaLike("c.razonSocial"));
            }
            sql.append(")");
        }
        if (!cu.isEmpty()) {
            sql.append(" OR REPLACE(REPLACE(REPLACE(c.cuit, '-', ''), ' ', ''), '.', '') LIKE ?");
        }
        sql.append(") ORDER BY c.razonSocial");

        List<Object[]> lista = new ArrayList<>();
        try (Connection con = sqlCon.getConexion(); PreparedStatement ps = con.prepareStatement(sql.toString())) {
            int i = 1;
            for (String palabra : palabras) {
                ps.setString(i++, Utilidades.Busqueda.patronLike(palabra));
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

    /** Deuda identificada por la modalidad registrada al momento de la venta. */
    public List<Venta> ventasPendientes(int idCliente) throws SQLException {
        String sql = "SELECT * FROM dbo.Venta WHERE " + DEUDA_CC + " ORDER BY fecha, numVenta";
        try (Connection con = sqlCon.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            return leerVentas(ps);
        }
    }

    public int registrarPago(CobroCuentaCorriente cobro, List<Integer> idsVentas) throws SQLException {
        int idConfirmado = 0;
        try (Connection con = sqlCon.getConexion()) {
            con.setAutoCommit(false);
            boolean commitIniciado = false;
            try {
                int id = aplicarPago(con, cobro, idsVentas);
                commitIniciado = true;
                con.commit();
                idConfirmado = id;
            } catch (SQLException | RuntimeException ex) {
                try {
                    con.rollback();
                } catch (SQLException rollback) {
                    ex.addSuppressed(rollback);
                    throw resultadoIncierto(ex);
                }
                if (commitIniciado) {
                    throw resultadoIncierto(ex);
                }
                throw ex;
            }
        } catch (SQLException ex) {
            if (idConfirmado == 0) {
                throw ex;
            }
            LOGGER.log(java.util.logging.Level.WARNING, "El cobro se confirm\u00f3, pero fall\u00f3 el cierre de la conexi\u00f3n.", ex);
        }
        return idConfirmado;
    }

    private static SQLException resultadoIncierto(Exception causa) {
        return new SQLException("No se pudo confirmar el resultado del cobro. Verifique el Historial "
                + "y la deuda antes de volver a cobrar.", causa);
    }

    /** Integra la comprobaci\u00f3n de deuda, sus cambios de estado y el cobro en la transacci\u00f3n recibida. */
    int aplicarPago(Connection con, CobroCuentaCorriente cobro, List<Integer> idsVentas) throws SQLException {
        Set<Integer> esperadas = new HashSet<>(idsVentas);
        if (con.getAutoCommit() || esperadas.isEmpty() || esperadas.size() != idsVentas.size()) {
            throw new SQLException("El cobro requiere una transacci\u00f3n y un conjunto v\u00e1lido de ventas.");
        }
        // Bloquea la deuda hasta el commit, incluidas nuevas ventas que entrar\u00edan en el mismo conjunto.
        Set<Integer> actuales = new HashSet<>();
        String consultar = "SELECT idVenta FROM dbo.Venta WITH (UPDLOCK, HOLDLOCK) WHERE " + DEUDA_CC;
        try (PreparedStatement ps = con.prepareStatement(consultar)) {
            ps.setInt(1, cobro.getCodCli());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    actuales.add(rs.getInt(1));
                }
            }
        }
        if (!actuales.equals(esperadas)) {
            throw new SQLException("La deuda pendiente cambi\u00f3. Vuelva a abrir la cuenta y revise el total.");
        }
        String metodoActivo = "SELECT 1 FROM dbo.MetodoPago WITH (HOLDLOCK) WHERE idMetodoPago = ? AND activo = 1";
        try (PreparedStatement ps = con.prepareStatement(metodoActivo)) {
            ps.setInt(1, cobro.getCodMp());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("El m\u00e9todo de pago ya no est\u00e1 disponible.");
                }
            }
        }
        String actualizar = "UPDATE dbo.Venta SET estado = 'Pagada' WHERE " + DEUDA_CC;
        try (PreparedStatement ps = con.prepareStatement(actualizar)) {
            ps.setInt(1, cobro.getCodCli());
            if (ps.executeUpdate() != esperadas.size()) {
                throw new SQLException("No se pudieron liquidar todas las ventas pendientes.");
            }
        }
        String insertar = "INSERT INTO dbo.CobroCuentaCorriente "
                + "(total, totalCompras, fechaPago, cuotas, interes, descuento, codMP, codCli) "
                + "VALUES (?, ?, GETDATE(), ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(insertar, Statement.RETURN_GENERATED_KEYS)) {
            ps.setBigDecimal(1, BigDecimal.valueOf(cobro.getTotal()));
            ps.setBigDecimal(2, BigDecimal.valueOf(cobro.getTotalCompras()));
            ps.setInt(3, cobro.getCuotas());
            ps.setBigDecimal(4, BigDecimal.valueOf(cobro.getInteres()));
            ps.setBoolean(5, cobro.isDescuento());
            ps.setInt(6, cobro.getCodMp());
            ps.setInt(7, cobro.getCodCli());
            if (ps.executeUpdate() != 1) {
                throw new SQLException("No se insert\u00f3 el cobro.");
            }
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    int id = claves.getInt(1);
                    if (id > 0) {
                        return id;
                    }
                }
                throw new SQLException("No se obtuvo el identificador del cobro.");
            }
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
                v.setTotal(rs.getDouble("total"));
                v.setCuotas(rs.getInt("cuotas"));
                v.setInteres(rs.getDouble("interes"));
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
