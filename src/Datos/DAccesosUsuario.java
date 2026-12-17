package Datos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DAccesosUsuario {

    private Connection conectar() throws SQLException {
        return new Conexiones.SqlConection().getConexion();
    }

    /** Devuelve los permisos propios del usuario, o null si no tiene personalización. */
    public String obtenerPorUsuario(int idUsuario) throws SQLException {
        String sql = "SELECT TOP 1 descripcion FROM AccesosUsuario WHERE idUsuario = ?";
        try (Connection cn = conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }

    /** Indica si el usuario tiene permisos personalizados cargados. */
    public boolean tienePersonalizados(int idUsuario) throws SQLException {
        try (Connection cn = conectar()) {
            return tienePersonalizados(cn, idUsuario);
        }
    }

    public boolean tienePersonalizados(Connection cn, int idUsuario) throws SQLException {
        String sql = "SELECT 1 FROM AccesosUsuario WHERE idUsuario = ?";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** Cuenta cuántos usuarios de un rol tienen permisos personalizados propios. */
    public int contarPersonalizadosPorRol(int idRol) throws SQLException {
        String sql = "SELECT COUNT(*) FROM AccesosUsuario au "
                   + "INNER JOIN Usuario u ON u.id = au.idUsuario "
                   + "WHERE u.idRol = ?";
        try (Connection cn = conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idRol);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    /** Guarda o actualiza los permisos personalizados de un usuario. */
    public void guardar(int idUsuario, String accesos) throws SQLException {
        try (Connection cn = conectar()) {
            cn.setAutoCommit(false);
            try {
                guardar(cn, idUsuario, accesos);
                cn.commit();
            } catch (SQLException | RuntimeException ex) {
                try {
                    cn.rollback();
                } catch (SQLException exRollback) {
                    ex.addSuppressed(exRollback);
                }
                throw ex;
            }
        }
    }

    public void guardar(Connection cn, int idUsuario, String accesos) throws SQLException {
        String actualizar = "UPDATE dbo.AccesosUsuario WITH (UPDLOCK, HOLDLOCK) SET descripcion = ? WHERE idUsuario = ?";
        try (PreparedStatement ps = cn.prepareStatement(actualizar)) {
            ps.setString(1, accesos);
            ps.setInt(2, idUsuario);
            if (ps.executeUpdate() == 1) {
                return;
            }
        }
        String insertar = "INSERT INTO dbo.AccesosUsuario (descripcion, idUsuario) VALUES (?, ?)";
        try (PreparedStatement ps = cn.prepareStatement(insertar)) {
            ps.setString(1, accesos);
            ps.setInt(2, idUsuario);
            if (ps.executeUpdate() != 1) {
                throw new SQLException("No se pudo guardar la personalización del usuario.");
            }
        }
    }

    /** Elimina las excepciones del usuario para que vuelva a heredar su rol base. */
    public void eliminarPorUsuario(int idUsuario) throws SQLException {
        try (Connection cn = conectar()) {
            eliminarPorUsuario(cn, idUsuario);
        }
    }

    public void eliminarPorUsuario(Connection cn, int idUsuario) throws SQLException {
        String sql = "DELETE FROM dbo.AccesosUsuario WHERE idUsuario = ?";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.executeUpdate();
        }
    }
}
