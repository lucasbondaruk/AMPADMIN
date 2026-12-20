package Datos;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import Modelos.MetodoPago;

public class DCobroDirecto {

    public record Pendiente(int id, int numero, LocalDate fecha, String cliente, String vendedor,
            BigDecimal total, BigDecimal interes, int cuotas) {
        public BigDecimal totalACobrar() {
            return interes == null ? total : total.add(interes);
        }

        @Override
        public String toString() {
            return "Boleta " + numero + " · " + fecha + " · " + cliente + " · " + total;
        }
    }

    private static final String DIRECTAS_PENDIENTES = " v.modalidad = 'Directa' AND v.estado = 'Pendiente'";

    public List<Pendiente> listar(Connection con) throws SQLException {
        String sql = "SELECT v.idVenta, v.numVenta, v.fecha, c.razonSocial, u.usuario, v.total, v.interes, v.cuotas "
                + "FROM dbo.Venta v JOIN dbo.Cliente c ON c.idCliente=v.idCliente "
                + "JOIN dbo.Usuario u ON u.id=v.idVendedor WHERE" + DIRECTAS_PENDIENTES
                + " ORDER BY v.fecha, v.numVenta";
        List<Pendiente> pendientes = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                pendientes.add(new Pendiente(rs.getInt(1), rs.getInt(2), rs.getDate(3).toLocalDate(),
                        rs.getString(4), rs.getString(5), rs.getBigDecimal(6), rs.getBigDecimal(7), rs.getInt(8)));
            }
        }
        return pendientes;
    }

    public List<MetodoPago> metodosActivos(Connection con) throws SQLException {
        List<MetodoPago> metodos = new ArrayList<>();
        String sql = "SELECT idMetodoPago, descripcion FROM dbo.MetodoPago WHERE activo=1 ORDER BY descripcion";
        try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                metodos.add(new MetodoPago(rs.getInt(1), rs.getString(2), true));
            }
        }
        return metodos;
    }

    public MetodoPago metodoDeVenta(Connection con, int idVenta) throws SQLException {
        String sql = "SELECT m.idMetodoPago, m.descripcion FROM dbo.Venta v "
                + "JOIN dbo.MetodoPago m ON m.idMetodoPago=v.idMetodoPago WHERE v.idVenta=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idVenta);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new MetodoPago(rs.getInt(1), rs.getString(2), true);
                }
            }
        }
        throw new IllegalArgumentException("La venta no tiene un método de pago registrado.");
    }

    public Pendiente bloquearPendiente(Connection con, int id) throws SQLException {
        String sql = "SELECT numVenta, total, interes, cuotas FROM dbo.Venta v WITH (UPDLOCK, HOLDLOCK) "
                + "WHERE idVenta=? AND" + DIRECTAS_PENDIENTES;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Pendiente(id, rs.getInt(1), null, null, null,
                            rs.getBigDecimal(2), rs.getBigDecimal(3), rs.getInt(4));
                }
            }
        }
        throw new IllegalArgumentException("La venta ya no está pendiente o no es directa.");
    }

    public String bloquearMetodoActivo(Connection con, int id) throws SQLException {
        String sql = "SELECT descripcion FROM dbo.MetodoPago WITH (HOLDLOCK) WHERE idMetodoPago=? AND activo=1";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString(1);
                }
            }
        }
        throw new IllegalArgumentException("Elegí un método de pago activo.");
    }

    public void marcarPagada(Connection con, int id) throws SQLException {
        String sql = "UPDATE v SET estado='Pagada' FROM dbo.Venta v WHERE idVenta=? AND" + DIRECTAS_PENDIENTES;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() != 1) {
                throw new SQLException("No se pudo confirmar el estado de la venta.");
            }
        }
    }
}
