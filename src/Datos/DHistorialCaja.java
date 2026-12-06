package Datos;

import Conexiones.SqlConection;
import Modelos.MetodoPago;
import Modelos.RegistroHistorialCaja;
import Modelos.RegistroHistorialCaja.Origen;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Consultas exclusivamente de lectura para AFG-7. */
public class DHistorialCaja {
    private final SqlConection conexion = new SqlConection();

    public List<RegistroHistorialCaja> listarPorFechas(LocalDate desde, LocalDate hasta)
            throws SQLException {
        try (Connection con = conexion.getConexion()) {
            return listarPorFechas(con, desde, hasta);
        }
    }

    List<RegistroHistorialCaja> listarPorFechas(Connection con, LocalDate desde, LocalDate hasta)
            throws SQLException {
        if (desde == null || hasta == null || desde.isAfter(hasta)
                || hasta.equals(LocalDate.MAX)) {
            throw new IllegalArgumentException("Debe indicar un rango de fechas valido.");
        }
        String sql = """
                SELECT 'COBRO_DIRECTO' AS origen, m.idMovimientoCaja AS idOrigen, m.fecha, v.numVenta,
                       c.razonSocial AS cliente, 'Cobro directo' AS tipo, m.idMetodoPago,
                       mp.descripcion AS metodo, m.monto, u.usuario AS responsable, v.estado, m.motivo,
                       CAST(NULL AS int) AS idDevolucion
                FROM dbo.MovimientoCaja m
                JOIN dbo.Venta v ON v.idVenta = m.idVenta AND v.modalidad = 'Directa'
                LEFT JOIN dbo.Cliente c ON c.idCliente = v.idCliente
                LEFT JOIN dbo.MetodoPago mp ON mp.idMetodoPago = m.idMetodoPago
                LEFT JOIN dbo.Usuario u ON u.id = m.idUsuarioRegistro
                WHERE m.tipoMovimiento = 'Ingreso' AND m.fecha >= ? AND m.fecha < ?
                UNION ALL
                SELECT 'COBRO_CC', p.idCobroCuentaCorriente, p.fechaPago, NULL,
                       c.razonSocial, 'Cobro CC', p.codMP, mp.descripcion, p.total, NULL, NULL, NULL, NULL
                FROM dbo.CobroCuentaCorriente p
                LEFT JOIN dbo.Cliente c ON c.idCliente = p.codCli
                LEFT JOIN dbo.MetodoPago mp ON mp.idMetodoPago = p.codMP
                WHERE p.fechaPago >= ? AND p.fechaPago < ?
                UNION ALL
                SELECT 'MOVIMIENTO', m.idMovimientoCaja, m.fecha, v.numVenta,
                       NULL, m.tipoMovimiento, NULL, NULL, m.monto, u.usuario, NULL, m.motivo, d.idDevolucion
                FROM dbo.MovimientoCaja m
                LEFT JOIN dbo.Usuario u ON u.id = m.idUsuarioRegistro
                LEFT JOIN dbo.Devolucion d ON d.idMovimientoCaja = m.idMovimientoCaja
                    AND d.modalidadCompensacion = 'Dinero' AND m.tipoMovimiento = 'Egreso'
                LEFT JOIN dbo.Venta v ON v.idVenta = d.idVenta
                WHERE m.idVenta IS NULL AND m.idMetodoPago IS NULL AND m.fecha >= ? AND m.fecha < ?
                """;
        List<RegistroHistorialCaja> resultado = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            Timestamp inicio = Timestamp.valueOf(desde.atStartOfDay());
            Timestamp fin = Timestamp.valueOf(hasta.plusDays(1).atStartOfDay());
            for (int indice = 1; indice <= 5; indice += 2) {
                ps.setTimestamp(indice, inicio);
                ps.setTimestamp(indice + 1, fin);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Origen origen = Origen.valueOf(rs.getString("origen"));
                    resultado.add(new RegistroHistorialCaja(origen, rs.getInt("idOrigen"),
                            origen == Origen.COBRO_CC ? rs.getDate("fecha") : rs.getTimestamp("fecha"),
                            rs.getObject("numVenta", Integer.class), rs.getString("cliente"), rs.getString("tipo"),
                            rs.getObject("idMetodoPago", Integer.class), rs.getString("metodo"),
                            rs.getBigDecimal("monto"), rs.getString("responsable"), rs.getString("estado"),
                            rs.getString("motivo"), rs.getObject("idDevolucion", Integer.class)));
                }
            }
        }
        return resultado;
    }

    public List<MetodoPago> listarMetodos() throws SQLException {
        List<MetodoPago> resultado = new ArrayList<>();
        String sql = "SELECT idMetodoPago, descripcion, activo FROM dbo.MetodoPago ORDER BY descripcion";
        try (Connection con = conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                resultado.add(new MetodoPago(rs.getInt("idMetodoPago"),
                        rs.getString("descripcion"), rs.getBoolean("activo")));
            }
        }
        return resultado;
    }

    public List<String> listarEstadosCobrosDirectos() throws SQLException {
        List<String> resultado = new ArrayList<>();
        String sql = "SELECT DISTINCT v.estado FROM dbo.Venta v "
                + "JOIN dbo.MovimientoCaja m ON m.idVenta = v.idVenta AND m.tipoMovimiento = 'Ingreso' "
                + "WHERE v.modalidad = 'Directa' ORDER BY v.estado";
        try (Connection con = conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                resultado.add(rs.getString("estado"));
            }
        }
        return resultado;
    }
}
