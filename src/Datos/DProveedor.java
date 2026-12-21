package Datos;

import Conexiones.SqlConection;
import Modelos.Proveedor;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class DProveedor {

    private SqlConection conexion = new SqlConection();

    public void insert(Proveedor p) throws Exception {

        String sql = "INSERT INTO dbo.Proveedor "
                + "(nombre, telefono, domicilio, mail, cuit, rubro, estado) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, p.getNombre());
            ps.setString(2, p.getTelefono());
            ps.setString(3, p.getDomicilio());
            ps.setString(4, p.getMail());
            ps.setString(5, p.getCuit());
            ps.setString(6, p.getRubro());
            ps.setString(7, p.getEstado());

            int filas = ps.executeUpdate();

            if (filas == 0) {
                throw new Exception("No se insertó ningún proveedor");
            }
        }
    }

    public boolean existeCuit(String cuit) throws Exception {

        String sql = "SELECT COUNT(*) "
                + "FROM dbo.Proveedor "
                + "WHERE cuit = ?";

        try (Connection con = conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, cuit);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }

                return false;
            }
        }
    }
    
    public boolean existeCuitEnOtroProveedor(String cuit, int idProveedor) throws Exception {

        String sql = "SELECT COUNT(*) "
                + "FROM dbo.Proveedor "
                + "WHERE cuit = ? "
                + "AND idProveedor <> ?";

        try (Connection con = conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, cuit);
            ps.setInt(2, idProveedor);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }

                return false;
            }
        }
    }
    
    public ArrayList<Proveedor> listar() throws Exception {

        ArrayList<Proveedor> proveedores = new ArrayList<>();

        String sql = "SELECT idProveedor, nombre, telefono, domicilio, mail, "
                + "cuit, rubro, estado, fechaModificacion "
                + "FROM dbo.Proveedor";

        try (Connection con = conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Proveedor proveedor = new Proveedor();

                proveedor.setIdProveedor(rs.getInt("idProveedor"));
                proveedor.setNombre(rs.getString("nombre"));
                proveedor.setTelefono(rs.getString("telefono"));
                proveedor.setDomicilio(rs.getString("domicilio"));
                proveedor.setMail(rs.getString("mail"));
                proveedor.setCuit(rs.getString("cuit"));
                proveedor.setRubro(rs.getString("rubro"));
                proveedor.setEstado(rs.getString("estado"));
                proveedor.setFechaModificacion(rs.getTimestamp("fechaModificacion"));

                proveedores.add(proveedor);
            }
        }

        return proveedores;
    }
    
    public ArrayList<Proveedor> buscarPorNombre(String nombre) throws Exception {

        ArrayList<Proveedor> proveedores = new ArrayList<>();

        String sql = "SELECT idProveedor, nombre, telefono, domicilio, mail, "
                + "cuit, rubro, estado, fechaModificacion "
                + "FROM dbo.Proveedor "
                + "WHERE nombre LIKE ?";

        try (Connection con = conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + nombre + "%");

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Proveedor proveedor = new Proveedor();

                    proveedor.setIdProveedor(rs.getInt("idProveedor"));
                    proveedor.setNombre(rs.getString("nombre"));
                    proveedor.setTelefono(rs.getString("telefono"));
                    proveedor.setDomicilio(rs.getString("domicilio"));
                    proveedor.setMail(rs.getString("mail"));
                    proveedor.setCuit(rs.getString("cuit"));
                    proveedor.setRubro(rs.getString("rubro"));
                    proveedor.setEstado(rs.getString("estado"));
                    proveedor.setFechaModificacion(
                            rs.getTimestamp("fechaModificacion")
                    );

                    proveedores.add(proveedor);
                }
            }
        }

        return proveedores;
    }
    
    public ArrayList<Proveedor> buscar(String nombre, String rubro, String estado) throws Exception {

        ArrayList<Proveedor> proveedores = new ArrayList<>();

        java.util.List<String> palabras = Utilidades.Busqueda.palabras(nombre);
        String digitos = Utilidades.Busqueda.soloDigitos(nombre);
        java.util.List<String> palabrasRubro = Utilidades.Busqueda.palabras(rubro);
        java.util.List<String> parametros = new java.util.ArrayList<>();

        StringBuilder sql = new StringBuilder("SELECT idProveedor, nombre, telefono, domicilio, mail, "
                + "cuit, rubro, estado, fechaModificacion "
                + "FROM dbo.Proveedor WHERE 1 = 1");

        if (!palabras.isEmpty()) {
            sql.append(" AND ((");
            for (int i = 0; i < palabras.size(); i++) {
                sql.append(i == 0 ? "" : " AND ").append(Utilidades.Busqueda.columnaLike("nombre"));
                parametros.add(Utilidades.Busqueda.patronLike(palabras.get(i)));
            }
            sql.append(")");
            if (!digitos.isEmpty()) {
                sql.append(" OR REPLACE(REPLACE(REPLACE(ISNULL(cuit, ''), '-', ''), ' ', ''), '.', '') LIKE ?");
                parametros.add("%" + digitos + "%");
            }
            sql.append(")");
        }

        for (String palabra : palabrasRubro) {
            sql.append(" AND ").append(Utilidades.Busqueda.columnaLike("rubro"));
            parametros.add(Utilidades.Busqueda.patronLike(palabra));
        }

        if (!estado.equalsIgnoreCase("Todos")) {
            sql.append(" AND estado = ?");
            parametros.add(estado);
        }

        sql.append(" ORDER BY nombre");

        try (Connection con = conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {

            for (int i = 0; i < parametros.size(); i++) {
                ps.setString(i + 1, parametros.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Proveedor proveedor = new Proveedor();

                    proveedor.setIdProveedor(rs.getInt("idProveedor"));
                    proveedor.setNombre(rs.getString("nombre"));
                    proveedor.setTelefono(rs.getString("telefono"));
                    proveedor.setDomicilio(rs.getString("domicilio"));
                    proveedor.setMail(rs.getString("mail"));
                    proveedor.setCuit(rs.getString("cuit"));
                    proveedor.setRubro(rs.getString("rubro"));
                    proveedor.setEstado(rs.getString("estado"));
                    proveedor.setFechaModificacion(
                            rs.getTimestamp("fechaModificacion")
                    );

                    proveedores.add(proveedor);
                }
            }
        }

        return proveedores;
    }
    
    public void update(Proveedor p) throws Exception {

        String sql = "UPDATE dbo.Proveedor SET "
                + "nombre = ?, "
                + "telefono = ?, "
                + "domicilio = ?, "
                + "mail = ?, "
                + "cuit = ?, "
                + "rubro = ?, "
                + "fechaModificacion = SYSDATETIME() "
                + "WHERE idProveedor = ?";

        try (Connection con = conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, p.getNombre());
            ps.setString(2, p.getTelefono());
            ps.setString(3, p.getDomicilio());
            ps.setString(4, p.getMail());
            ps.setString(5, p.getCuit());
            ps.setString(6, p.getRubro());
            ps.setInt(7, p.getIdProveedor());

            int filas = ps.executeUpdate();

            if (filas == 0) {
                throw new Exception("No se encontró el proveedor a modificar");
            }
        }
    }
    
    public void desactivar(int idProveedor) throws Exception {

        String sql = "UPDATE dbo.Proveedor "
                + "SET estado = 'Inactivo', "
                + "fechaModificacion = SYSDATETIME() "
                + "WHERE idProveedor = ?";

        try (Connection con = conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idProveedor);

            int filas = ps.executeUpdate();

            if (filas == 0) {
                throw new Exception("No se encontró el proveedor a desactivar");
            }
        }
    }

    public boolean reactivar(int idProveedor) throws SQLException {
        String sql = "UPDATE dbo.Proveedor SET estado = 'Activo' WHERE idProveedor = ? "
                + "AND UPPER(LTRIM(RTRIM(estado))) = 'INACTIVO'";
        try (Connection con = conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idProveedor);
            return ps.executeUpdate() == 1;
        }
    }
    
}
