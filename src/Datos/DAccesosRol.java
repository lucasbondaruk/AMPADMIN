/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Datos;

/**
 *
 * @author Tomas Alvarez
 */
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Acceso a datos de AccesosRol (idAccesoRol, descripcion varchar(100), idRol).
 * Se usa UNA fila por rol: 'descripcion' contiene los códigos separados por coma.
 * Cada método abre y cierra su propia conexión.
 */
public class DAccesosRol {
    private Connection conectar() throws SQLException {
        return new Conexiones.SqlConection().getConexion();
    }

    /** String de accesos de un rol ("" si todavía no tiene fila). */
    public String obtenerPorRol(int idRol) throws SQLException {
        try (Connection cn = conectar()) {
            return obtenerPorRol(cn, idRol);
        }
    }

    public String obtenerPorRol(Connection cn, int idRol) throws SQLException {
        String sql = "SELECT TOP 1 descripcion FROM AccesosRol WHERE idRol = ? ORDER BY idAccesoRol";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idRol);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getString(1) != null ? rs.getString(1) : "";
            }
        }
    }

    /** String de accesos de un usuario, a través de su rol (para Login y PPanelAMP). */
    public String obtenerPorUsuario(int idUsuario) throws SQLException {
        String sql = "SELECT TOP 1 ar.descripcion "
                + "FROM Usuario u INNER JOIN AccesosRol ar ON ar.idRol = u.idRol "
                + "WHERE u.id = ? ORDER BY ar.idAccesoRol";
        try (Connection cn = conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getString(1) != null ? rs.getString(1) : "";
            }
        }
    }

    /** UPDATE si el rol ya tiene fila, INSERT si no. Una sola transacción. */
    public void guardar(int idRol, String accesos) throws SQLException {
        try (Connection cn = conectar()) {
            cn.setAutoCommit(false);
            try {
                Integer idExistente = null;
                String sqlBuscar = "SELECT TOP 1 idAccesoRol FROM AccesosRol WITH (UPDLOCK, HOLDLOCK) "
                        + "WHERE idRol = ? ORDER BY idAccesoRol";
                try (PreparedStatement ps = cn.prepareStatement(sqlBuscar)) {
                    ps.setInt(1, idRol);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            idExistente = rs.getInt(1);
                        }
                    }
                }

                if (idExistente != null) {
                    try (PreparedStatement ps = cn.prepareStatement(
                            "UPDATE AccesosRol SET descripcion = ? WHERE idAccesoRol = ?")) {
                        ps.setString(1, accesos);
                        ps.setInt(2, idExistente);
                        ps.executeUpdate();
                    }
                } else {
                    try (PreparedStatement ps = cn.prepareStatement(
                            "INSERT INTO AccesosRol (descripcion, idRol) VALUES (?, ?)")) {
                        ps.setString(1, accesos);
                        ps.setInt(2, idRol);
                        ps.executeUpdate();
                    }
                }
                cn.commit();
            } catch (SQLException | RuntimeException ex) {
                // Rollback ANTES de que try-with-resources cierre la conexión.
                try {
                    cn.rollback();
                } catch (SQLException exRollback) {
                    ex.addSuppressed(exRollback);
                }
                throw ex;
            }
        }
    }
}
