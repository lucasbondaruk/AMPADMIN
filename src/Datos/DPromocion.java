package Datos;

import Conexiones.SqlConection;
import Modelos.Promocion;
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

public class DPromocion {

    private final SqlConection conexion = new SqlConection();

    public List<Promocion> listar(boolean soloActivas, LocalDate hoy) throws SQLException {
        String sql = "SELECT pr.IdPromocion, pr.Nombre, pr.Precio, pr.FechaInicio, pr.FechaFin, pr.Estado "
                + "FROM dbo.Promocion pr WHERE pr.Precio IS NOT NULL "
                + (soloActivas ? "AND pr.Estado = 1 AND (pr.FechaFin IS NULL OR pr.FechaFin >= ?) " : "")
                + "ORDER BY pr.Estado DESC, pr.FechaInicio DESC, pr.IdPromocion DESC";
        try (Connection con = conexion.getConexion()) {
            Map<Integer, Promocion> promos = new LinkedHashMap<>();
            Map<Integer, List<Promocion.Item>> items = new LinkedHashMap<>();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                if (soloActivas) {
                    ps.setDate(1, java.sql.Date.valueOf(hoy));
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Promocion p = new Promocion();
                        p.setIdPromocion(rs.getInt("IdPromocion"));
                        p.setNombre(rs.getString("Nombre"));
                        p.setPrecio(rs.getDouble("Precio"));
                        p.setFechaInicio(DOferta.fecha(rs.getDate("FechaInicio")));
                        p.setFechaFin(DOferta.fin(rs.getDate("FechaFin")));
                        p.setActiva(rs.getBoolean("Estado"));
                        promos.put(p.getIdPromocion(), p);
                        items.put(p.getIdPromocion(), new ArrayList<>());
                    }
                }
            }
            if (promos.isEmpty()) {
                return new ArrayList<>();
            }
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT pp.IdPromocion, pp.Cantidad, p.idProducto, p.codigo, p.descripcion, p.precioUnitario "
                    + "FROM dbo.PromocionProducto pp JOIN dbo.Producto p ON p.idProducto = pp.IdProducto "
                    + "ORDER BY p.descripcion");
                    ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    List<Promocion.Item> lista = items.get(rs.getInt("IdPromocion"));
                    if (lista != null) {
                        lista.add(new Promocion.Item(DOferta.producto(rs), rs.getInt("Cantidad")));
                    }
                }
            }
            for (Promocion p : promos.values()) {
                p.setItems(items.get(p.getIdPromocion()));
            }
            return new ArrayList<>(promos.values());
        }
    }

    public int guardar(Promocion p) throws SQLException {
        try (Connection con = conexion.getConexion()) {
            boolean auto = con.getAutoCommit();
            con.setAutoCommit(false);
            try {
                int id = p.getIdPromocion();
                if (id <= 0) {
                    try (PreparedStatement ps = con.prepareStatement(
                            "INSERT INTO dbo.Promocion (Nombre, TipoCondicion, Descuento, Estado, Precio, FechaInicio, FechaFin) "
                            + "VALUES (?, N'Combo', 0, ?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
                        cargarCampos(ps, p);
                        ps.executeUpdate();
                        try (ResultSet rs = ps.getGeneratedKeys()) {
                            if (!rs.next()) {
                                throw new SQLException("No se obtuvo el número de la promoción.");
                            }
                            id = rs.getInt(1);
                        }
                    }
                } else {
                    try (PreparedStatement ps = con.prepareStatement(
                            "UPDATE dbo.Promocion SET Nombre = ?, Estado = ?, Precio = ?, FechaInicio = ?, FechaFin = ? "
                            + "WHERE IdPromocion = ?")) {
                        cargarCampos(ps, p);
                        ps.setInt(6, id);
                        if (ps.executeUpdate() == 0) {
                            throw new SQLException("La promoción ya no existe.");
                        }
                    }
                    try (PreparedStatement ps = con.prepareStatement("DELETE FROM dbo.PromocionProducto WHERE IdPromocion = ?")) {
                        ps.setInt(1, id);
                        ps.executeUpdate();
                    }
                }
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO dbo.PromocionProducto (IdPromocion, IdProducto, Cantidad) VALUES (?, ?, ?)")) {
                    for (Promocion.Item it : p.getItems()) {
                        ps.setInt(1, id);
                        ps.setInt(2, it.producto().getIdProducto());
                        ps.setInt(3, it.cantidad());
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

    public LocalDate fechaInicio(int idPromocion) throws SQLException {
        try (Connection con = conexion.getConexion();
                PreparedStatement ps = con.prepareStatement("SELECT FechaInicio FROM dbo.Promocion WHERE IdPromocion = ?")) {
            ps.setInt(1, idPromocion);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? DOferta.fecha(rs.getDate(1)) : null;
            }
        }
    }

    public boolean cambiarEstado(int idPromocion, boolean activa) throws SQLException {
        try (Connection con = conexion.getConexion();
                PreparedStatement ps = con.prepareStatement("UPDATE dbo.Promocion SET Estado = ? WHERE IdPromocion = ?")) {
            ps.setBoolean(1, activa);
            ps.setInt(2, idPromocion);
            return ps.executeUpdate() > 0;
        }
    }

    private static void cargarCampos(PreparedStatement ps, Promocion p) throws SQLException {
        ps.setString(1, p.getNombre());
        ps.setBoolean(2, p.isActiva());
        ps.setBigDecimal(3, java.math.BigDecimal.valueOf(p.getPrecio()).setScale(2, java.math.RoundingMode.HALF_UP));
        ps.setDate(4, java.sql.Date.valueOf(p.getFechaInicio()));
        if (p.getFechaFin() == null) {
            ps.setNull(5, java.sql.Types.DATE);
        } else {
            ps.setDate(5, java.sql.Date.valueOf(p.getFechaFin()));
        }
    }
}
