package Datos;

import Conexiones.SqlConection;
import Modelos.Venta;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.List;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DVenta {

    private SqlConection conexion = new SqlConection();

    public Venta.Modalidad obtenerModalidad(Connection conn, int idCliente) throws SQLException {
        String sql = "SELECT tipoCliente FROM dbo.Cliente WITH (HOLDLOCK) WHERE idCliente = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String tipo = rs.getString(1);
                    if (tipo != null && "Cuenta Corriente".equalsIgnoreCase(tipo.trim())) {
                        return Venta.Modalidad.CuentaCorriente;
                    }
                    if (tipo != null && "Cliente".equalsIgnoreCase(tipo.trim())) {
                        return Venta.Modalidad.Directa;
                    }
                }
            }
        }
        throw new SQLException("El cliente no existe o su tipo no permite determinar la modalidad de venta.");
    }

    public int insertarConId(Connection conn, Venta venta, int numero, Venta.Modalidad modalidad) throws SQLException {
        String sql = "INSERT INTO dbo.Venta "
                + "(numVenta, fecha, total, cuotas, interes, tipoComprobante, "
                + "idMetodoPago, idIVA, idCliente, idVendedor, estado, modalidad) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'Pendiente', ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, numero);
            ps.setDate(2, new java.sql.Date(venta.getFecha().getTime()));
            ps.setBigDecimal(3, java.math.BigDecimal.valueOf(venta.getTotal()).setScale(2, java.math.RoundingMode.HALF_UP));
            ps.setInt(4, venta.getCuotas());
            ps.setBigDecimal(5, java.math.BigDecimal.valueOf(venta.getInteres()).setScale(2, java.math.RoundingMode.HALF_UP));
            ps.setString(6, venta.getTipoComprobante());
            ps.setInt(7, venta.getIdMetodoPago());
            ps.setInt(8, venta.getIdIVA());
            ps.setInt(9, venta.getIdCliente());
            ps.setInt(10, venta.getIdVendedor());
            ps.setString(11, modalidad.name());

            if (ps.executeUpdate() != 1) {
                throw new SQLException("La cabecera de venta no afectó exactamente una fila.");
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    if (id > 0 && !rs.next()) {
                        return id;
                    }
                }
            }
        }

        throw new SQLException("No se obtuvo una clave válida para la venta.");
    }

    public List<Venta> listarVentasCliente(int idCliente) throws Exception {

        List<Venta> lista = new ArrayList<>();

        String sql = "SELECT * FROM Venta WHERE idCliente = ?";

        try (Connection con = conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idCliente);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Venta v = new Venta();

                    v.setIdVenta(rs.getInt("idVenta"));
                    v.setNumVenta(rs.getInt("numVenta"));
                    v.setFecha(rs.getDate("fecha"));
                    v.setTotal(rs.getDouble("total"));
                    v.setCuotas(rs.getInt("cuotas"));
                    v.setInteres(rs.getDouble("interes"));
                    v.setTipoComprobante(rs.getString("tipoComprobante"));
                    v.setIdMetodoPago(rs.getInt("idMetodoPago"));
                    v.setIdIVA(rs.getInt("idIVA"));
                    v.setIdCliente(rs.getInt("idCliente"));
                    v.setIdVendedor(rs.getInt("idVendedor"));
                    String modalidad = rs.getString("modalidad");
                    v.setModalidad(modalidad == null ? null : Venta.Modalidad.valueOf(modalidad));

                    lista.add(v);
                }
            }

        } catch (SQLException e) {
            throw new Exception("Error al listar ventas del cliente");
        }

        return lista;
    }

    public int obtenerCantidadVentasPendientes(int idCliente) throws Exception {
        int cantidadPendientes = 0;
        // Cuenta la cantidad de registros de venta que no han sido pagados
        String sql = "SELECT COUNT(*) AS Cantidad FROM Venta WHERE idCliente = ? AND estado <> 'Pagada'";

        try (Connection con = conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idCliente);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    cantidadPendientes = rs.getInt("Cantidad");
                }
            }
        } catch (SQLException e) {
            throw new Exception("Error al contar las ventas pendientes del cliente: " + e.getMessage());
        }

        return cantidadPendientes;
    }

    public double obtenerMontoVentasPendientes(int idCliente) throws Exception {
        double saldoPendiente = 0;
        // Suma el total de las ventas que no han sido pagadas aún
        String sql = "SELECT SUM(total) AS TotalPendiente FROM Venta WHERE idCliente = ? AND estado <> 'Pagada'";

        try (Connection con = conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idCliente);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    saldoPendiente = rs.getDouble("TotalPendiente");
                }
            }
        } catch (SQLException e) {
            throw new Exception("Error al obtener la suma de ventas pendientes del cliente: " + e.getMessage());
        }

        return saldoPendiente;
    }

    public int obtenerProximoNumVenta(Connection conn) throws SQLException {

        // Con autocommit desactivado, el bloqueo de actualización/rango dura hasta finalizar la transacción.
        String sql = "SELECT ISNULL(MAX(numVenta), 0) + 1 AS proximo FROM dbo.Venta WITH (UPDLOCK, HOLDLOCK)";

        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt("proximo");
            }
        }

        throw new SQLException("No se pudo determinar el próximo número de venta.");
    }
}
