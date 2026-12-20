package Datos;

import Conexiones.SqlConection;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;

public class DEstadistica {

    private final SqlConection conexion = new SqlConection();

    public record ResumenDevoluciones(long cantidad, BigDecimal importeDevuelto, BigDecimal importeVentas) {
        public BigDecimal importeComercialNeto() {
            return importeVentas.subtract(importeDevuelto);
        }
    }

    public ResumenDevoluciones resumirDevoluciones(LocalDate desde, LocalDate hasta) throws SQLException {
        try (Connection con = conexion.getConexion()) {
            return resumirDevoluciones(con, desde, hasta);
        }
    }

    ResumenDevoluciones resumirDevoluciones(Connection con, LocalDate desde, LocalDate hasta) throws SQLException {
        if (desde == null || hasta == null || desde.isAfter(hasta) || hasta.equals(LocalDate.MAX)) {
            throw new IllegalArgumentException("Indique un rango de fechas válido.");
        }
        String sql = """
                WITH devoluciones AS (
                    SELECT idDevolucion FROM dbo.Devolucion
                    WHERE estado = 'Confirmada' AND fechaRegistro >= ? AND fechaRegistro < ?
                )
                SELECT (SELECT COUNT_BIG(*) FROM devoluciones) AS cantidad,
                       (SELECT COALESCE(SUM(dd.importeDevuelto), 0)
                          FROM dbo.DetalleDevolucion dd
                          JOIN devoluciones d ON d.idDevolucion = dd.idDevolucion) AS importeDevuelto,
                       (SELECT COALESCE(SUM(v.total), 0) FROM dbo.Venta v
                         WHERE v.fecha >= ? AND v.fecha < ? AND
                """ + DAnalisisVentas.VENTA_VALIDA + ") AS importeVentas";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            Timestamp inicio = Timestamp.valueOf(desde.atStartOfDay());
            Timestamp fin = Timestamp.valueOf(hasta.plusDays(1).atStartOfDay());
            ps.setTimestamp(1, inicio);
            ps.setTimestamp(2, fin);
            ps.setTimestamp(3, inicio);
            ps.setTimestamp(4, fin);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("No se pudo consultar el resumen de devoluciones.");
                }
                return new ResumenDevoluciones(rs.getLong("cantidad"), rs.getBigDecimal("importeDevuelto"),
                        rs.getBigDecimal("importeVentas"));
            }
        }
    }

    
    
    
    
    
    
    
}
