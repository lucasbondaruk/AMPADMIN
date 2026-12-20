package Datos;

import Conexiones.SqlConection;
import Modelos.MetodoPago;
import Modelos.Oferta;
import Modelos.Producto;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DOferta {

    public static final LocalDate SIN_FIN = LocalDate.of(2099, 12, 31);

    private final SqlConection conexion = new SqlConection();

    public static boolean migrada(Connection con) throws SQLException {
        try (Statement st = con.createStatement();
                ResultSet rs = st.executeQuery("SELECT CASE WHEN OBJECT_ID(N'dbo.OfertaProducto', N'U') IS NOT NULL "
                        + "AND OBJECT_ID(N'dbo.OfertaMetodoPago', N'U') IS NOT NULL "
                        + "AND OBJECT_ID(N'dbo.PromocionProducto', N'U') IS NOT NULL "
                        + "AND COL_LENGTH(N'dbo.Oferta', N'Nombre') IS NOT NULL "
                        + "AND COL_LENGTH(N'dbo.Promocion', N'Precio') IS NOT NULL THEN 1 ELSE 0 END")) {
            return rs.next() && rs.getInt(1) == 1;
        }
    }

    public boolean migrada() throws SQLException {
        try (Connection con = conexion.getConexion()) {
            return migrada(con);
        }
    }

    public List<Oferta> listar(boolean soloActivas, LocalDate hoy) throws SQLException {
        String sql = "SELECT o.IdOferta, o.Nombre, o.DescuentoPorcentaje, o.FechaInicio, o.FechaFin, o.Estado "
                + "FROM dbo.Oferta o "
                + (soloActivas ? "WHERE o.Estado = 1 AND CAST(o.FechaFin AS DATE) >= ? " : "")
                + "ORDER BY o.Estado DESC, o.FechaInicio DESC, o.IdOferta DESC";
        try (Connection con = conexion.getConexion()) {
            Map<Integer, Oferta> ofertas = new LinkedHashMap<>();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                if (soloActivas) {
                    ps.setDate(1, java.sql.Date.valueOf(hoy));
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Oferta o = new Oferta();
                        o.setIdOferta(rs.getInt("IdOferta"));
                        String nombre = rs.getString("Nombre");
                        o.setNombre(nombre == null ? "Oferta " + o.getIdOferta() : nombre);
                        o.setDescuentoPorcentaje(rs.getDouble("DescuentoPorcentaje"));
                        o.setFechaInicio(fecha(rs.getDate("FechaInicio")));
                        o.setFechaFin(fin(rs.getDate("FechaFin")));
                        o.setActiva(rs.getBoolean("Estado"));
                        ofertas.put(o.getIdOferta(), o);
                    }
                }
            }
            if (ofertas.isEmpty()) {
                return new ArrayList<>();
            }
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT op.IdOferta, p.idProducto, p.codigo, p.descripcion, p.precioUnitario "
                    + "FROM dbo.OfertaProducto op JOIN dbo.Producto p ON p.idProducto = op.IdProducto "
                    + "ORDER BY p.descripcion");
                    ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Oferta o = ofertas.get(rs.getInt("IdOferta"));
                    if (o != null) {
                        o.getProductos().add(producto(rs));
                    }
                }
            }
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT om.IdOferta, m.idMetodoPago, m.descripcion "
                    + "FROM dbo.OfertaMetodoPago om JOIN dbo.MetodoPago m ON m.idMetodoPago = om.IdMetodoPago "
                    + "ORDER BY m.descripcion");
                    ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Oferta o = ofertas.get(rs.getInt("IdOferta"));
                    if (o != null) {
                        o.getMetodosPago().add(new MetodoPago(rs.getInt("idMetodoPago"), rs.getString("descripcion"), true));
                    }
                }
            }
            return new ArrayList<>(ofertas.values());
        }
    }

    public int guardar(Oferta o) throws SQLException {
        try (Connection con = conexion.getConexion()) {
            boolean auto = con.getAutoCommit();
            con.setAutoCommit(false);
            try {
                int id = o.getIdOferta();
                if (id <= 0) {
                    try (PreparedStatement ps = con.prepareStatement(
                            "INSERT INTO dbo.Oferta (Nombre, IdProducto, DescuentoPorcentaje, PrecioPromocional, "
                            + "FechaInicio, FechaFin, Estado) VALUES (?, NULL, ?, 0, ?, ?, ?)",
                            Statement.RETURN_GENERATED_KEYS)) {
                        cargarCampos(ps, o);
                        ps.executeUpdate();
                        try (ResultSet rs = ps.getGeneratedKeys()) {
                            if (!rs.next()) {
                                throw new SQLException("No se obtuvo el número de la oferta.");
                            }
                            id = rs.getInt(1);
                        }
                    }
                } else {
                    try (PreparedStatement ps = con.prepareStatement(
                            "UPDATE dbo.Oferta SET Nombre = ?, IdProducto = NULL, DescuentoPorcentaje = ?, "
                            + "FechaInicio = ?, FechaFin = ?, Estado = ? WHERE IdOferta = ?")) {
                        cargarCampos(ps, o);
                        ps.setInt(6, id);
                        if (ps.executeUpdate() == 0) {
                            throw new SQLException("La oferta ya no existe.");
                        }
                    }
                    borrarRelaciones(con, "DELETE FROM dbo.OfertaProducto WHERE IdOferta = ?", id);
                    borrarRelaciones(con, "DELETE FROM dbo.OfertaMetodoPago WHERE IdOferta = ?", id);
                }
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO dbo.OfertaProducto (IdOferta, IdProducto) VALUES (?, ?)")) {
                    for (Producto p : o.getProductos()) {
                        ps.setInt(1, id);
                        ps.setInt(2, p.getIdProducto());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO dbo.OfertaMetodoPago (IdOferta, IdMetodoPago) VALUES (?, ?)")) {
                    for (MetodoPago m : o.getMetodosPago()) {
                        ps.setInt(1, id);
                        ps.setInt(2, m.getIdMetodoPago());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                con.commit();
                return id;
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(auto);
            }
        }
    }

    public LocalDate fechaInicio(int idOferta) throws SQLException {
        try (Connection con = conexion.getConexion();
                PreparedStatement ps = con.prepareStatement("SELECT FechaInicio FROM dbo.Oferta WHERE IdOferta = ?")) {
            ps.setInt(1, idOferta);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? fecha(rs.getDate(1)) : null;
            }
        }
    }

    public boolean cambiarEstado(int idOferta, boolean activa) throws SQLException {
        try (Connection con = conexion.getConexion();
                PreparedStatement ps = con.prepareStatement("UPDATE dbo.Oferta SET Estado = ? WHERE IdOferta = ?")) {
            ps.setBoolean(1, activa);
            ps.setInt(2, idOferta);
            return ps.executeUpdate() > 0;
        }
    }

    private static void cargarCampos(PreparedStatement ps, Oferta o) throws SQLException {
        ps.setString(1, o.getNombre());
        ps.setDouble(2, o.getDescuentoPorcentaje());
        ps.setDate(3, java.sql.Date.valueOf(o.getFechaInicio()));
        ps.setDate(4, java.sql.Date.valueOf(o.getFechaFin() == null ? SIN_FIN : o.getFechaFin()));
        ps.setBoolean(5, o.isActiva());
    }

    private static void borrarRelaciones(Connection con, String sql, int id) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    static Producto producto(ResultSet rs) throws SQLException {
        Producto p = new Producto();
        p.setIdProducto(rs.getInt("idProducto"));
        p.setCodigo(rs.getInt("codigo"));
        p.setDescripcion(rs.getString("descripcion"));
        p.setPrecioUnitario(rs.getDouble("precioUnitario"));
        return p;
    }

    static LocalDate fecha(java.sql.Date d) {
        return d == null ? null : d.toLocalDate();
    }

    static LocalDate fin(java.sql.Date d) {
        LocalDate f = fecha(d);
        return f == null || !f.isBefore(SIN_FIN) ? null : f;
    }
}
