package Datos;

import Conexiones.SqlConection;
import Modelos.Transferencia;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DTransferencia {

    private static final String COLUMNAS = "idTransferencia, numeroComprobante, tipo, monto, motivo, "
            + "referenciaBancaria, estado, fechaRegistro, idUsuarioRegistro, fechaModificacion, "
            + "idUsuarioModificacion, fechaCierre, idUsuarioCierre";
    private static final String CONSULTA = "SELECT " + COLUMNAS + " FROM dbo.Transferencia";
    private static final String ORDEN = " ORDER BY fechaRegistro DESC, idTransferencia DESC";
    private static final LocalDate FECHA_MINIMA = LocalDate.of(1753, 1, 1);
    private static final LocalDate FECHA_MAXIMA = LocalDate.of(9999, 12, 31);
    private final SqlConection conexion = new SqlConection();

    public Transferencia insertar(Transferencia transferencia) throws SQLException {
        try (Connection con = conexion.getConexion()) {
            return insertar(con, transferencia);
        }
    }

    Transferencia insertar(Connection con, Transferencia transferencia) throws SQLException {
        BigDecimal monto = validarMonto(transferencia.getMonto());
        configurarSesionEscritura(con);
        String sql = "INSERT INTO dbo.Transferencia (tipo, monto, motivo, referenciaBancaria, idUsuarioRegistro) "
                + "OUTPUT INSERTED." + COLUMNAS.replace(", ", ", INSERTED.")
                + " VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, transferencia.getTipo());
            ps.setBigDecimal(2, monto);
            ps.setString(3, transferencia.getMotivo());
            if (transferencia.getReferenciaBancaria() == null) {
                ps.setNull(4, Types.VARCHAR);
            } else {
                ps.setString(4, transferencia.getReferenciaBancaria());
            }
            ps.setInt(5, transferencia.getIdUsuarioRegistro());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("El alta de transferencia no devolvió el registro generado.");
                }
                return mapear(rs);
            }
        }
    }

    /** Devuelve false si no existe una transferencia Confirmada con ese ID. */
    public boolean modificar(int idTransferencia, BigDecimal monto, String motivo, int idUsuario)
            throws SQLException {
        try (Connection con = conexion.getConexion()) {
            return modificar(con, idTransferencia, monto, motivo, idUsuario);
        }
    }

    boolean modificar(Connection con, int idTransferencia, BigDecimal monto, String motivo, int idUsuario)
            throws SQLException {
        BigDecimal montoValidado = validarMonto(monto);
        configurarSesionEscritura(con);
        String sql = "UPDATE dbo.Transferencia SET monto = ?, motivo = ?, fechaModificacion = GETDATE(), "
                + "idUsuarioModificacion = ? WHERE idTransferencia = ? AND estado = 'Confirmada'";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBigDecimal(1, montoValidado);
            ps.setString(2, motivo);
            ps.setInt(3, idUsuario);
            ps.setInt(4, idTransferencia);
            return ps.executeUpdate() == 1;
        }
    }

    /** Devuelve false si no existe una transferencia Confirmada con ese ID. */
    public boolean cerrar(int idTransferencia, int idUsuario) throws SQLException {
        try (Connection con = conexion.getConexion()) {
            return cerrar(con, idTransferencia, idUsuario);
        }
    }

    boolean cerrar(Connection con, int idTransferencia, int idUsuario) throws SQLException {
        configurarSesionEscritura(con);
        String sql = "UPDATE dbo.Transferencia SET estado = 'Cerrada', fechaCierre = GETDATE(), "
                + "idUsuarioCierre = ? WHERE idTransferencia = ? AND estado = 'Confirmada'";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setInt(2, idTransferencia);
            return ps.executeUpdate() == 1;
        }
    }

    public Transferencia buscarPorId(int idTransferencia) throws SQLException {
        try (Connection con = conexion.getConexion()) {
            return buscarPorId(con, idTransferencia);
        }
    }

    Transferencia buscarPorId(Connection con, int idTransferencia) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(CONSULTA + " WHERE idTransferencia = ?")) {
            ps.setInt(1, idTransferencia);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public List<Transferencia> listar() throws SQLException {
        try (Connection con = conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(CONSULTA + ORDEN)) {
            return leerLista(ps);
        }
    }

    public List<Transferencia> listarPorFechas(LocalDate desde, LocalDate hasta, String tipo)
            throws SQLException {
        try (Connection con = conexion.getConexion()) {
            return listarPorFechas(con, desde, hasta, tipo);
        }
    }

    List<Transferencia> listarPorFechas(Connection con, LocalDate desde, LocalDate hasta, String tipo)
            throws SQLException {
        if (desde == null || hasta == null || desde.isAfter(hasta)
                || desde.isBefore(FECHA_MINIMA) || hasta.isAfter(FECHA_MAXIMA)) {
            throw new IllegalArgumentException("Debe indicar un rango de fechas válido.");
        }
        boolean todos = "Todos".equals(tipo);
        if (!todos && !"Ingreso".equals(tipo) && !"Egreso".equals(tipo)) {
            throw new IllegalArgumentException("El tipo debe ser Todos, Ingreso o Egreso.");
        }
        String sql = CONSULTA + " WHERE fechaRegistro >= ? AND fechaRegistro <= ?"
                + (todos ? "" : " AND tipo = ?") + ORDEN;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(desde.atStartOfDay()));
            // DATETIME de SQL Server termina el día en 23:59:59.997.
            ps.setTimestamp(2, Timestamp.valueOf(hasta.atTime(23, 59, 59, 997_000_000)));
            if (!todos) {
                ps.setString(3, tipo);
            }
            return leerLista(ps);
        }
    }

    private static List<Transferencia> leerLista(PreparedStatement ps) throws SQLException {
        List<Transferencia> transferencias = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                transferencias.add(mapear(rs));
            }
        }
        return transferencias;
    }

    private static Transferencia mapear(ResultSet rs) throws SQLException {
        return new Transferencia(rs.getInt("idTransferencia"), rs.getString("numeroComprobante"),
                rs.getString("tipo"), rs.getBigDecimal("monto"), rs.getString("motivo"),
                rs.getString("referenciaBancaria"), rs.getString("estado"),
                rs.getTimestamp("fechaRegistro"), rs.getInt("idUsuarioRegistro"),
                rs.getTimestamp("fechaModificacion"), rs.getObject("idUsuarioModificacion", Integer.class),
                rs.getTimestamp("fechaCierre"), rs.getObject("idUsuarioCierre", Integer.class));
    }

    private static BigDecimal validarMonto(BigDecimal monto) {
        if (monto == null || monto.signum() <= 0 || monto.stripTrailingZeros().scale() > 2
                || (long) monto.precision() - monto.scale() > 16) {
            throw new IllegalArgumentException("El monto debe ser positivo y representable como DECIMAL(18,2).");
        }
        return monto.setScale(2, RoundingMode.UNNECESSARY);
    }

    private static void configurarSesionEscritura(Connection con) throws SQLException {
        // La columna calculada indexada exige estas opciones en la sesión que ejecuta DML.
        try (Statement sentencia = con.createStatement()) {
            sentencia.execute("""
                    SET ANSI_NULLS ON;
                    SET ANSI_PADDING ON;
                    SET ANSI_WARNINGS ON;
                    SET ARITHABORT ON;
                    SET CONCAT_NULL_YIELDS_NULL ON;
                    SET QUOTED_IDENTIFIER ON;
                    SET NUMERIC_ROUNDABORT OFF;
                    """);
        }
    }
}
