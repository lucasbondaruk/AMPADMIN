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
        String sql = "SELECT 1 FROM AccesosUsuario WHERE idUsuario = ?";
        try (Connection cn = conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {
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
                Integer idExistente = null;
                String sqlBuscar = "SELECT TOP 1 idAccesoUsuario FROM AccesosUsuario WITH (UPDLOCK, HOLDLOCK) "
                                 + "WHERE idUsuario = ?";
                try (PreparedStatement ps = cn.prepareStatement(sqlBuscar)) {
                    ps.setInt(1, idUsuario);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            idExistente = rs.getInt(1);
                        }
                    }
                }

                if (idExistente != null) {
                    try (PreparedStatement ps = cn.prepareStatement(
                            "UPDATE AccesosUsuario SET descripcion = ? WHERE idAccesoUsuario = ?")) {
                        ps.setString(1, accesos);
                        ps.setInt(2, idExistente);
                        ps.executeUpdate();
                    }
                } else {
                    try (PreparedStatement ps = cn.prepareStatement(
                            "INSERT INTO AccesosUsuario (descripcion, idUsuario) VALUES (?, ?)")) {
                        ps.setString(1, accesos);
                        ps.setInt(2, idUsuario);
                        ps.executeUpdate();
                    }
                }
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

    /** Elimina las excepciones del usuario para que vuelva a heredar su rol base. */
    public void eliminarPorUsuario(int idUsuario) throws SQLException {
        String sql = "DELETE FROM AccesosUsuario WHERE idUsuario = ?";
        try (Connection cn = conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.executeUpdate();
        }
    }
}