package Datos;

import Conexiones.SqlConection;
import java.sql.SQLException;
import java.sql.Connection;
import java.util.List;
import java.util.ArrayList;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import Modelos.Cliente;

public class DCliente {

    private static final String CUIT_NORMALIZADO = "REPLACE(REPLACE(REPLACE(cuit, '-', ''), ' ', ''), '.', '')";

    public static final class CuitDuplicado extends SQLException {
        public CuitDuplicado() {
            super("El CUIT/CUIL ya est\u00e1 registrado.");
        }
    }

    private SqlConection conexion = new SqlConection();

    public void insert(Cliente c) throws Exception {
        try (Connection con = conexion.getConexion()) {
            insert(con, c);
        }
    }

    void insert(Connection con, Cliente c) throws SQLException {
        String sql = "INSERT INTO dbo.Cliente "
                + "(razonSocial, telefono, cuit, fchaIngreso, domicilio, mail, tipoCliente,estado,tipoPersona,idCondIva) "
                + "SELECT ?, ?, ?, ?, ?, ?, ?, ?, ?, ? WHERE NOT EXISTS ("
                + "SELECT 1 FROM dbo.Cliente WITH (UPDLOCK, HOLDLOCK) WHERE " + CUIT_NORMALIZADO + " = ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, c.getRazonSocial());
            ps.setString(2, c.getTelefono());
            ps.setString(3, c.getCuit());
            ps.setDate(4, new java.sql.Date(c.getfchaIngreso().getTime()));
            ps.setString(5, c.getDomicilio());
            ps.setString(6, c.getMail());
            ps.setString(7, c.getTipoCliente());
            ps.setString(8,c.getEstado());
            ps.setString(9,c.getTipoPersona());
            ps.setInt(10, c.getIdCondIva());
            ps.setString(11, c.getCuit());

            int filas = ps.executeUpdate();

            if (filas != 1) {
                throw new CuitDuplicado();
            }
        }
    }

    public void update(Cliente c) throws Exception {
        try (Connection con = conexion.getConexion()) {
            update(con, c);
        }
    }

    void update(Connection con, Cliente c) throws SQLException {
        String sql = "UPDATE dbo.Cliente SET "
                + "razonSocial=?, telefono=?, cuit=?, fchaIngreso=?, domicilio=?, mail=?, tipoCliente=?, estado=?, tipoPersona=?, idCondIva = ? "
                + "WHERE idCliente=? AND NOT EXISTS (SELECT 1 FROM dbo.Cliente WITH (UPDLOCK, HOLDLOCK) "
                + "WHERE " + CUIT_NORMALIZADO + " = ? AND idCliente <> ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, c.getRazonSocial());
            ps.setString(2, c.getTelefono());
            ps.setString(3, c.getCuit());
            ps.setDate(4, new java.sql.Date(c.getfchaIngreso().getTime()));
            ps.setString(5, c.getDomicilio());
            ps.setString(6, c.getMail());
            ps.setString(7, c.getTipoCliente());
            ps.setString(8, c.getEstado() == null || c.getEstado().isBlank() ? "Activo" : c.getEstado());
            ps.setString(9, c.getTipoPersona());
            ps.setInt(10, c.getIdCondIva());
            ps.setInt(11, c.getIdCliente());
            ps.setString(12, c.getCuit());
            ps.setInt(13, c.getIdCliente());
            if (ps.executeUpdate() != 1) {
                throw new SQLException("El cliente no existe o el CUIT/CUIL pertenece a otra cuenta.");
            }
        }
    }

    public void delete(int id) throws Exception {

    String sql = "UPDATE dbo.Cliente SET estado = 'INACTIVA' WHERE idCliente = ?";

    try (Connection con = conexion.getConexion();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, id);

        int filas = ps.executeUpdate();

        if (filas == 0) {
            throw new Exception("No existe una cuenta con ese ID");
        }

        } catch (Exception e) {
            throw new Exception("Error al desactivar la cuenta corriente", e);
        }
    }

    public Cliente select(String cuit) throws Exception {
        try (Connection con = conexion.getConexion()) {
            return select(con, cuit);
        }
    }

    Cliente select(Connection con, String cuit) throws SQLException {
        String sql = "SELECT * FROM dbo.Cliente WHERE " + CUIT_NORMALIZADO + " = ? AND estado = 'Activo'";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, cuit);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    Cliente c = new Cliente();
                    c.setIdCliente(rs.getInt("idCliente"));
                    c.setRazonSocial(rs.getString("razonSocial"));
                    c.setTelefono(rs.getString("telefono"));
                    c.setCuit(rs.getString("cuit"));
                    c.setfchaIngreso(rs.getDate("fchaIngreso"));
                    c.setDomicilio(rs.getString("domicilio"));
                    c.setMail(rs.getString("mail"));
                    c.setTipoCliente(rs.getString("tipoCliente"));
                    c.setEstado(rs.getString("estado"));
                    c.setTipoPersona(rs.getString("tipoPersona"));
                    c.setIdCondIva(rs.getInt("idCondIva"));

                    if (rs.next()) {
                        throw new SQLException("Hay varios clientes activos con ese CUIT/CUIL. Revise los registros.");
                    }
                    return c;
                }
                return null;
            }
        }
    }

    public List<Cliente> buscar(List<String> palabras, String digitosCuit) throws Exception {
        List<String> condiciones = new ArrayList<>();
        List<String> parametros = new ArrayList<>();
        if (palabras != null && !palabras.isEmpty()) {
            List<String> partes = new ArrayList<>();
            for (String palabra : palabras) {
                partes.add(Utilidades.Busqueda.columnaLike("razonSocial"));
                parametros.add(Utilidades.Busqueda.patronLike(palabra));
            }
            condiciones.add("(" + String.join(" AND ", partes) + ")");
        }
        if (digitosCuit != null && !digitosCuit.isEmpty()) {
            condiciones.add(CUIT_NORMALIZADO + " LIKE ?");
            parametros.add("%" + digitosCuit + "%");
        }
        List<Cliente> lista = new ArrayList<>();
        if (condiciones.isEmpty()) {
            return lista;
        }
        String sql = "SELECT TOP 50 * FROM dbo.Cliente WHERE estado = 'Activo' AND ("
                + String.join(" OR ", condiciones) + ") ORDER BY razonSocial";
        try (Connection con = conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < parametros.size(); i++) {
                ps.setString(i + 1, parametros.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Cliente c = new Cliente();
                    c.setIdCliente(rs.getInt("idCliente"));
                    c.setRazonSocial(rs.getString("razonSocial"));
                    c.setTelefono(rs.getString("telefono"));
                    c.setCuit(rs.getString("cuit"));
                    c.setfchaIngreso(rs.getDate("fchaIngreso"));
                    c.setDomicilio(rs.getString("domicilio"));
                    c.setMail(rs.getString("mail"));
                    c.setTipoCliente(rs.getString("tipoCliente"));
                    c.setEstado(rs.getString("estado"));
                    c.setTipoPersona(rs.getString("tipoPersona"));
                    c.setIdCondIva(rs.getInt("idCondIva"));
                    lista.add(c);
                }
            }
        }
        return lista;
    }

    public List<Cliente> listar() {
        try {
            return listar("SELECT * FROM Cliente WHERE estado = 'ACTIVO'");
        } catch (SQLException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public List<Cliente> listarCuentasCorrientes() throws SQLException {
        return listar("SELECT * FROM dbo.Cliente WHERE tipoCliente = 'Cuenta Corriente'");
    }

    public boolean reactivarCuentaCorriente(int id) throws SQLException {
        String sql = "UPDATE dbo.Cliente SET estado = 'Activo' WHERE idCliente = ? "
                + "AND tipoCliente = 'Cuenta Corriente' AND UPPER(LTRIM(RTRIM(estado))) IN ('INACTIVA', 'INACTIVO')";
        try (Connection con = conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        }
    }

    private List<Cliente> listar(String sql) throws SQLException {
        List<Cliente> lista = new ArrayList<>();
        try (Connection con = conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Cliente c = new Cliente();
                c.setIdCliente(rs.getInt("idCliente"));
                c.setRazonSocial(rs.getString("razonSocial"));
                c.setTelefono(rs.getString("telefono"));
                c.setCuit(rs.getString("cuit"));
                c.setfchaIngreso(rs.getDate("fchaIngreso"));
                c.setDomicilio(rs.getString("domicilio"));
                c.setMail(rs.getString("mail"));
                c.setTipoPersona(rs.getString("tipoPersona"));
                c.setTipoCliente(rs.getString("tipoCliente"));
                c.setEstado(rs.getString("estado"));

                lista.add(c);
            }

        }

        return lista;
    }

}
