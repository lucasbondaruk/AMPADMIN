package Datos;

import Conexiones.SqlConection;
import Modelos.Rol;
import Modelos.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class DUsuario {

    private SqlConection conexion = new SqlConection();

    public Usuario validarLogin(String usuario, String contrasenia) throws Exception {
        try (Connection con = conexion.getConexion()) {
            return validarLogin(con, usuario, contrasenia);
        } catch (Exception ex) {
            throw new Exception("No se pudo verificar el acceso. Intente nuevamente.", ex);
        }
    }

    Usuario validarLogin(Connection con, String usuario, String contrasenia) throws Exception {
        String sql = "SELECT u.id, u.usuario, u.estado, u.contrasenia, "
                + "CONVERT(varbinary(255), u.contrasenia) AS contraseniaOriginal, r.idRol, r.nomRol "
                + "FROM dbo.Usuario u INNER JOIN dbo.Rol r ON u.idRol = r.idRol "
                + "WHERE u.usuario = ? AND u.estado = 'Activo'";
        Usuario candidato;
        String valor;
        byte[] original;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, usuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Rol rol = new Rol();
                rol.setIdRol(rs.getInt("idRol"));
                rol.setNomRol(rs.getString("nomRol"));
                candidato = new Usuario();
                candidato.setId(rs.getInt("id"));
                candidato.setUsuario(rs.getString("usuario"));
                candidato.setEstado(rs.getString("estado"));
                candidato.setIdRol(rol);
                valor = rs.getString("contrasenia");
                original = rs.getBytes("contraseniaOriginal");
                if (rs.next()) {
                    return null;
                }
            }
        }
        if (!ContraseniasUsuario.coincide(contrasenia, valor)) {
            return null;
        }
        if (ContraseniasUsuario.esLegada(valor)) {
            String actualizar = "UPDATE dbo.Usuario SET contrasenia = ? WHERE id = ? AND estado = 'Activo' "
                    + "AND DATALENGTH(contrasenia) = ? AND CONVERT(varbinary(255), contrasenia) = ?";
            try (PreparedStatement ps = con.prepareStatement(actualizar)) {
                ps.setString(1, ContraseniasUsuario.proteger(contrasenia));
                ps.setInt(2, candidato.getId());
                ps.setInt(3, original.length);
                ps.setBytes(4, original);
                if (ps.executeUpdate() != 1) {
                    return null;
                }
            }
        }
        return candidato;
    }

    public boolean insertar(Usuario u) throws Exception {
        try (Connection con = conexion.getConexion()) {
            return insertar(con, u);
        }
    }

    boolean insertar(Connection con, Usuario u) throws Exception {
        String sql = "INSERT INTO dbo.Usuario (usuario, contrasenia, estado, telefono, domicilio, mail, idRol) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, u.getUsuario());
            ps.setString(2, ContraseniasUsuario.proteger(u.getContrasenia()));
            ps.setString(3, u.getEstado());
            ps.setString(4, u.getTelefono());
            ps.setString(5, u.getDomicilio());
            ps.setString(6, u.getMail());
            ps.setInt(7, u.getIdRol().getIdRol());
            return ps.executeUpdate() > 0;
        }
    }

    public List<Usuario> listar() throws Exception {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT u.id, u.usuario, u.estado, u.telefono, u.domicilio, u.mail, r.idRol, r.nomRol "
                + "FROM dbo.Usuario u "
                + "INNER JOIN dbo.Rol r ON u.idRol = r.idRol "
                + "WHERE u.estado = 'Activo' "
                + "ORDER BY u.usuario";

        try (Connection con = conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Rol rol = new Rol();
                rol.setIdRol(rs.getInt("idRol"));
                rol.setNomRol(rs.getString("nomRol"));

                Usuario u = new Usuario();
                u.setId(rs.getInt("id"));
                u.setUsuario(rs.getString("usuario"));
                u.setEstado(rs.getString("estado"));
                u.setTelefono(rs.getString("telefono"));
                u.setDomicilio(rs.getString("domicilio"));
                u.setMail(rs.getString("mail"));
                u.setIdRol(rol);
                lista.add(u);
            }
        }
        return lista;
    }

    public Usuario buscarPorId(int id) throws Exception {
        String sql = "SELECT u.id, u.usuario, u.estado, u.telefono, u.domicilio, u.mail, r.idRol, r.nomRol "
                + "FROM dbo.Usuario u "
                + "INNER JOIN dbo.Rol r ON u.idRol = r.idRol "
                + "WHERE u.id = ?";

        try (Connection con = conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Rol rol = new Rol();
                    rol.setIdRol(rs.getInt("idRol"));
                    rol.setNomRol(rs.getString("nomRol"));

                    Usuario u = new Usuario();
                    u.setId(rs.getInt("id"));
                    u.setUsuario(rs.getString("usuario"));
                    u.setEstado(rs.getString("estado"));
                    u.setTelefono(rs.getString("telefono"));
                    u.setDomicilio(rs.getString("domicilio"));
                    u.setMail(rs.getString("mail"));
                    u.setIdRol(rol);
                    return u;
                }
                return null;
            }
        }
    }

    public boolean actualizar(Usuario u) throws Exception {
        try (Connection con = conexion.getConexion()) {
            return actualizar(con, u);
        }
    }

    boolean actualizar(Connection con, Usuario u) throws Exception {
        boolean cambiaContrasenia = u.getContrasenia() != null;

        String sql = "UPDATE dbo.Usuario SET usuario = ?, estado = ?, telefono = ?, domicilio = ?, mail = ?, idRol = ?"
                + (cambiaContrasenia ? ", contrasenia = ?" : "")
                + " WHERE id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, u.getUsuario());
            ps.setString(2, u.getEstado());
            ps.setString(3, u.getTelefono());
            ps.setString(4, u.getDomicilio());
            ps.setString(5, u.getMail());
            ps.setInt(6, u.getIdRol().getIdRol());

            if (cambiaContrasenia) {
                ps.setString(7, ContraseniasUsuario.proteger(u.getContrasenia()));
                ps.setInt(8, u.getId());
            } else {
                ps.setInt(7, u.getId());
            }
            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(int id) throws Exception {
        String sql = "UPDATE dbo.Usuario SET estado = 'Inactivo' WHERE id = ?";

        try (Connection con = conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean existeUsuario(String usuario, int idExcluir) throws Exception {
        String sql = "SELECT COUNT(*) FROM dbo.Usuario WHERE usuario = ? AND id <> ?";

        try (Connection con = conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, usuario);
            ps.setInt(2, idExcluir);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public boolean existeUsuario(String usuario) throws Exception {
        String sql = "SELECT COUNT(*) FROM dbo.Usuario WHERE usuario = ?";

        try (Connection con = conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, usuario);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public List<Usuario> listarParaAccesos() throws Exception {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT u.id, u.usuario, u.estado, u.telefono, u.domicilio, u.mail, r.idRol, r.nomRol "
                + "FROM dbo.Usuario u "
                + "LEFT JOIN dbo.Rol r ON u.idRol = r.idRol "
                + "WHERE u.estado = 'Activo' "
                + "ORDER BY u.usuario";
        try (Connection con = conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearConRolOpcional(rs));
            }
        }
        return lista;
    }

    /**
     * Igual que buscarPorId, pero con LEFT JOIN: devuelve el usuario aunque no
     * tenga rol.
     */
    public Usuario buscarParaAccesos(int id) throws Exception {
        try (Connection con = conexion.getConexion()) {
            return buscarParaAccesos(con, id);
        }
    }

    public Usuario buscarParaAccesos(Connection con, int id) throws Exception {
        String sql = "SELECT u.id, u.usuario, u.estado, u.telefono, u.domicilio, u.mail, r.idRol, r.nomRol "
                + "FROM dbo.Usuario u "
                + "LEFT JOIN dbo.Rol r ON u.idRol = r.idRol "
                + "WHERE u.id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapearConRolOpcional(rs) : null;
            }
        }
    }

    /**
     * Cambia SOLO el rol del usuario (no toca ningún otro campo).
     */
    public boolean actualizarRol(int idUsuario, int idRol) throws Exception {
        try (Connection con = conexion.getConexion()) {
            return actualizarRol(con, idUsuario, idRol);
        }
    }

    public boolean actualizarRol(Connection con, int idUsuario, int idRol) throws Exception {
        String sql = "UPDATE dbo.Usuario SET idRol = ? WHERE id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idRol);
            ps.setInt(2, idUsuario);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Cantidad de usuarios ACTIVOS que tienen el rol con ese nombre (ej.
     * "Gerente").
     */
    public int contarActivosPorRol(String nomRol) throws Exception {
        String sql = "SELECT COUNT(*) FROM dbo.Usuario u "
                + "INNER JOIN dbo.Rol r ON u.idRol = r.idRol "
                + "WHERE r.nomRol = ? AND u.estado = 'Activo'";
        try (Connection con = conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nomRol);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    /**
     * Arma el Usuario; si no tiene rol (LEFT JOIN sin match) deja idRol en
     * null.
     */
    private Usuario mapearConRolOpcional(ResultSet rs) throws Exception {
        Usuario u = new Usuario();
        u.setId(rs.getInt("id"));
        u.setUsuario(rs.getString("usuario"));
        u.setEstado(rs.getString("estado"));
        u.setTelefono(rs.getString("telefono"));
        u.setDomicilio(rs.getString("domicilio"));
        u.setMail(rs.getString("mail"));
        int idRol = rs.getInt("idRol");
        if (!rs.wasNull()) {
            Rol rol = new Rol();
            rol.setIdRol(idRol);
            rol.setNomRol(rs.getString("nomRol"));
            u.setIdRol(rol);
        }
        return u;
    }
}
