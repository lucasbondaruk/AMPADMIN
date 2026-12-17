package Datos;

import Conexiones.SqlConection;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DMercadoLibre {

    public record Cuenta(Long userId, String nickname, String accessToken, String refreshToken,
            LocalDateTime venceAccess) {

        public boolean vinculada() {
            return refreshToken != null && !refreshToken.isBlank();
        }
    }

    public record Categoria(String id, String nombre) {
    }

    public record Tendencia(String idCategoria, int posicion, String keyword, String url) {
    }

    public record Actualizacion(String idCategoria, boolean tendenciasOk, String detalle, LocalDateTime cuando) {
    }

    public interface AccionConCuenta<T> {
        T ejecutar(Cuenta cuenta, Connection cn) throws Exception;
    }

    private final SqlConection conexion = new SqlConection();

    public Cuenta leerCuenta() throws SQLException {
        try (Connection cn = conexion.getConexion();
                PreparedStatement ps = cn.prepareStatement(
                        "SELECT userIdML, nickname, accessToken, refreshToken, venceAccess FROM dbo.MLCuenta WHERE idMLCuenta = 1");
                ResultSet rs = ps.executeQuery()) {
            return rs.next() ? cuenta(rs) : null;
        }
    }

    public <T> T conCuentaBloqueada(AccionConCuenta<T> accion) throws Exception {
        try (Connection cn = conexion.getConexion()) {
            cn.setAutoCommit(false);
            try {
                Cuenta c = null;
                try (PreparedStatement ps = cn.prepareStatement(
                        "SELECT userIdML, nickname, accessToken, refreshToken, venceAccess "
                        + "FROM dbo.MLCuenta WITH (UPDLOCK, HOLDLOCK) WHERE idMLCuenta = 1");
                        ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        c = cuenta(rs);
                    }
                }
                T resultado = accion.ejecutar(c, cn);
                cn.commit();
                return resultado;
            } catch (Exception e) {
                cn.rollback();
                throw e;
            }
        }
    }

    public void guardarCuenta(Connection cn, Long userId, String nickname, String accessToken,
            String refreshToken, LocalDateTime venceAccess) throws SQLException {
        int filas;
        try (PreparedStatement ps = cn.prepareStatement(
                "UPDATE dbo.MLCuenta SET userIdML = COALESCE(?, userIdML), nickname = COALESCE(?, nickname), "
                + "accessToken = ?, refreshToken = ?, venceAccess = ?, actualizado = SYSDATETIME() WHERE idMLCuenta = 1")) {
            parametrosCuenta(ps, userId, nickname, accessToken, refreshToken, venceAccess);
            filas = ps.executeUpdate();
        }
        if (filas == 0) {
            try (PreparedStatement ps = cn.prepareStatement(
                    "INSERT INTO dbo.MLCuenta (userIdML, nickname, accessToken, refreshToken, venceAccess, idMLCuenta) "
                    + "VALUES (?, ?, ?, ?, ?, 1)")) {
                parametrosCuenta(ps, userId, nickname, accessToken, refreshToken, venceAccess);
                ps.executeUpdate();
            }
        }
    }

    public void guardarCuenta(Long userId, String nickname, String accessToken, String refreshToken,
            LocalDateTime venceAccess) throws SQLException {
        try (Connection cn = conexion.getConexion()) {
            guardarCuenta(cn, userId, nickname, accessToken, refreshToken, venceAccess);
        }
    }

    public void desvincular(Connection cn) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(
                "UPDATE dbo.MLCuenta SET accessToken = NULL, refreshToken = NULL, venceAccess = NULL, "
                + "actualizado = SYSDATETIME() WHERE idMLCuenta = 1")) {
            ps.executeUpdate();
        }
    }

    private static void parametrosCuenta(PreparedStatement ps, Long userId, String nickname, String accessToken,
            String refreshToken, LocalDateTime venceAccess) throws SQLException {
        if (userId == null) {
            ps.setNull(1, Types.BIGINT);
        } else {
            ps.setLong(1, userId);
        }
        ps.setString(2, nickname);
        ps.setString(3, accessToken);
        ps.setString(4, refreshToken);
        ps.setTimestamp(5, venceAccess == null ? null : Timestamp.valueOf(venceAccess));
    }

    private static Cuenta cuenta(ResultSet rs) throws SQLException {
        long id = rs.getLong("userIdML");
        Long userId = rs.wasNull() ? null : id;
        Timestamp vence = rs.getTimestamp("venceAccess");
        return new Cuenta(userId, rs.getString("nickname"), rs.getString("accessToken"),
                rs.getString("refreshToken"), vence == null ? null : vence.toLocalDateTime());
    }

    public List<Categoria> categorias() throws SQLException {
        List<Categoria> lista = new ArrayList<>();
        try (Connection cn = conexion.getConexion();
                PreparedStatement ps = cn.prepareStatement(
                        "SELECT idCategoriaML, nombre FROM dbo.MLCategoria WHERE activa = 1 ORDER BY orden, nombre");
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Categoria(rs.getString("idCategoriaML"), rs.getString("nombre")));
            }
        }
        return lista;
    }

    public void guardarResultado(LocalDate fecha, String idCategoria, List<Tendencia> tendencias,
            boolean tendenciasOk, String detalle)
            throws SQLException {
        try (Connection cn = conexion.getConexion()) {
            cn.setAutoCommit(false);
            try {
                for (String tabla : List.of("MLTendencia", "MLActualizacion")) {
                    try (PreparedStatement ps = cn.prepareStatement(
                            "DELETE FROM dbo." + tabla + " WHERE fecha = ? AND idCategoriaML = ?")) {
                        ps.setDate(1, Date.valueOf(fecha));
                        ps.setString(2, idCategoria);
                        ps.executeUpdate();
                    }
                }
                try (PreparedStatement ps = cn.prepareStatement(
                        "INSERT INTO dbo.MLTendencia (fecha, idCategoriaML, posicion, keyword, url) VALUES (?, ?, ?, ?, ?)")) {
                    for (Tendencia t : tendencias) {
                        ps.setDate(1, Date.valueOf(fecha));
                        ps.setString(2, idCategoria);
                        ps.setInt(3, t.posicion());
                        ps.setString(4, recortar(t.keyword(), 200));
                        ps.setString(5, recortar(t.url(), 500));
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                try (PreparedStatement ps = cn.prepareStatement(
                        "INSERT INTO dbo.MLActualizacion (fecha, idCategoriaML, tendenciasOk, masVendidosOk, detalle) "
                        + "VALUES (?, ?, ?, 1, ?)")) {
                    ps.setDate(1, Date.valueOf(fecha));
                    ps.setString(2, idCategoria);
                    ps.setBoolean(3, tendenciasOk);
                    ps.setString(4, recortar(detalle, 400));
                    ps.executeUpdate();
                }
                cn.commit();
            } catch (SQLException e) {
                cn.rollback();
                throw e;
            }
        }
    }

    public LocalDate ultimaFecha() throws SQLException {
        try (Connection cn = conexion.getConexion();
                PreparedStatement ps = cn.prepareStatement("SELECT MAX(fecha) AS fecha FROM dbo.MLActualizacion");
                ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                Date d = rs.getDate("fecha");
                return d == null ? null : d.toLocalDate();
            }
            return null;
        }
    }

    public List<Actualizacion> actualizaciones(LocalDate fecha) throws SQLException {
        List<Actualizacion> lista = new ArrayList<>();
        try (Connection cn = conexion.getConexion();
                PreparedStatement ps = cn.prepareStatement(
                        "SELECT idCategoriaML, tendenciasOk, detalle, actualizado "
                        + "FROM dbo.MLActualizacion WHERE fecha = ?")) {
            ps.setDate(1, Date.valueOf(fecha));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp cuando = rs.getTimestamp("actualizado");
                    lista.add(new Actualizacion(rs.getString("idCategoriaML"), rs.getBoolean("tendenciasOk"),
                            rs.getString("detalle"),
                            cuando == null ? null : cuando.toLocalDateTime()));
                }
            }
        }
        return lista;
    }

    public List<Tendencia> tendencias(LocalDate fecha) throws SQLException {
        List<Tendencia> lista = new ArrayList<>();
        try (Connection cn = conexion.getConexion();
                PreparedStatement ps = cn.prepareStatement(
                        "SELECT idCategoriaML, posicion, keyword, url FROM dbo.MLTendencia "
                        + "WHERE fecha = ? ORDER BY idCategoriaML, posicion")) {
            ps.setDate(1, Date.valueOf(fecha));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Tendencia(rs.getString("idCategoriaML"), rs.getInt("posicion"),
                            rs.getString("keyword"), rs.getString("url")));
                }
            }
        }
        return lista;
    }

    private static String recortar(String texto, int maximo) {
        return texto == null || texto.length() <= maximo ? texto : texto.substring(0, maximo);
    }
}
