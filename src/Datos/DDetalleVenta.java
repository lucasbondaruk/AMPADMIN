package Datos;

import Modelos.DetalleVenta;
import java.util.List;
import java.util.ArrayList;
import Conexiones.SqlConection;
import java.sql.SQLException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Types;

public class DDetalleVenta {

    private SqlConection conexion = new SqlConection();

    public boolean insertar(DetalleVenta dv) throws Exception {
        try (Connection conn = conexion.getConexion()) {
            return insertar(conn, dv.getIdVenta(), dv) > 0;
        }
    }

    public int insertar(Connection conn, int idVenta, DetalleVenta dv) throws SQLException {
        String sql = "INSERT INTO dbo.DetalleVenta "
                + "(idVenta, idProducto, cantidad, precioUnitario, importe, descuento, importeConImpuestos) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idVenta);
            ps.setInt(2, dv.getIdProducto());
            ps.setInt(3, dv.getCantidad());
            ps.setBigDecimal(4, java.math.BigDecimal.valueOf(dv.getPrecioUnitario()).setScale(2, java.math.RoundingMode.HALF_UP));
            ps.setBigDecimal(5, java.math.BigDecimal.valueOf(dv.getImporte()).setScale(2, java.math.RoundingMode.HALF_UP));
            ps.setBigDecimal(6, java.math.BigDecimal.valueOf(dv.getDescuento()).setScale(2, java.math.RoundingMode.HALF_UP));
            if (dv.getImporteConImpuestos() == null) {
                ps.setNull(7, Types.DECIMAL);
            } else {
                ps.setBigDecimal(7, dv.getImporteConImpuestos());
            }

            return ps.executeUpdate();
        }
    }

    public List<DetalleVenta> listarPorVenta(int idVenta) throws Exception {

        List<DetalleVenta> lista = new ArrayList<>();

        String sql = "SELECT * FROM DetalleVenta WHERE idVenta = ?";

        try (Connection con = conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idVenta);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    DetalleVenta d = new DetalleVenta();

                    d.setIdDetalleVenta(rs.getInt("idDetalleVenta"));
                    d.setIdVenta(rs.getInt("idVenta"));
                    d.setIdProducto(rs.getInt("idProducto"));
                    d.setCantidad(rs.getInt("cantidad"));
                    d.setPrecioUnitario(rs.getDouble("precioUnitario"));
                    d.setImporte(rs.getDouble("importe"));
                    d.setDescuento(rs.getDouble("descuento"));
                    d.setImporteConImpuestos(rs.getBigDecimal("importeConImpuestos"));

                    lista.add(d);
                }
            }

        } catch (SQLException e) {
            throw new Exception("Error al listar detalles de la venta");
        }

        return lista;
    }

}
