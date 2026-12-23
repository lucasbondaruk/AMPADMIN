package Datos;

import Modelos.Producto;
import java.util.List;
import java.util.ArrayList;
import Conexiones.SqlConection;
import Modelos.IVA;
import Modelos.Proveedor;
import Modelos.RubroProducto;
import Modelos.StockProducto;
import Modelos.TipoProducto;
import java.sql.SQLException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import Utilidades.Busqueda;

public class DProducto {

    private SqlConection conexion = new SqlConection();

    private static final String CODIGO_DISPONIBLE = """
            NOT EXISTS (
                SELECT 1 FROM dbo.Producto WITH (UPDLOCK, HOLDLOCK)
                WHERE codigo = ? AND idProducto <> ?
            )
            """;

    public boolean insertar(Producto p) {
        String sql = """
                INSERT INTO dbo.Producto
                    (codigo, descripcion, precioUnitario, idRubroProducto, idIVA, idStockProducto, idTipoProducto, idProveedor)
                SELECT ?, ?, ?, ?, ?, ?, ?, ? WHERE
                """ + CODIGO_DISPONIBLE;
        try (Connection cn = conexion.getConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            parametrosProducto(ps, p);
            ps.setInt(9, p.getCodigo());
            ps.setInt(10, 0);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean modificar(Producto p) {
        try (Connection cn = conexion.getConexion()) {
            return modificar(cn, p);
        } catch (SQLException | IllegalArgumentException e) {
            return false;
        }
    }

    private boolean modificar(Connection cn, Producto p) throws SQLException {
        String sql = """
                UPDATE dbo.Producto
                   SET codigo = ?, descripcion = ?, precioUnitario = ?, idRubroProducto = ?, idIVA = ?,
                       idStockProducto = ?, idTipoProducto = ?, idProveedor = ?
                 WHERE idProducto = ? AND activo = 1 AND
                """ + CODIGO_DISPONIBLE;
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            parametrosProducto(ps, p);
            ps.setInt(9, p.getIdProducto());
            ps.setInt(10, p.getCodigo());
            ps.setInt(11, p.getIdProducto());
            return ps.executeUpdate() == 1;
        }
    }

    public void modificarInventario(Producto p, StockProducto stock) throws SQLException {
        try (Connection cn = conexion.getConexion()) {
            cn.setAutoCommit(false);
            try {
                modificarInventario(cn, p, stock);
                cn.commit();
            } catch (SQLException | RuntimeException ex) {
                try {
                    cn.rollback();
                } catch (SQLException rollback) {
                    ex.addSuppressed(rollback);
                }
                throw ex;
            }
        }
    }

    void modificarInventario(Connection cn, Producto p, StockProducto stock) throws SQLException {
        int idStock = obtenerIdStockParaVenta(cn, p.getIdProducto());
        if (p.getIdStockProducto().getIdStockProducto() != idStock
                || (stock != null && stock.getIdStockProducto() != idStock)) {
            throw new IllegalArgumentException("Cambió la referencia de stock. Volvé a seleccionar el producto.");
        }
        if (!modificar(cn, p)) {
            throw new IllegalArgumentException("El código ya pertenece a otro producto o el producto dejó de estar activo.");
        }
        if (stock != null && !new DStockProducto().modificar(cn, stock)) {
            throw new SQLException("No se pudo actualizar el stock del producto.");
        }
    }

    private static void parametrosProducto(PreparedStatement ps, Producto p) throws SQLException {
        ps.setInt(1, p.getCodigo());
        ps.setString(2, p.getDescripcion());
        ps.setBigDecimal(3, java.math.BigDecimal.valueOf(p.getPrecioUnitario()).setScale(2, java.math.RoundingMode.HALF_UP));
        ps.setInt(4, p.getIdRubroProducto().getIdRubroProducto());
        ps.setInt(5, p.getIdIVA().getIdIVA());
        ps.setInt(6, p.getIdStockProducto().getIdStockProducto());
        ps.setInt(7, p.getIdTipoProducto().getIdTipoProducto());
        ps.setInt(8, p.getIdProveedor().getIdProveedor());
    }

    private static final String COLUMNAS = """
            p.*,
                   rp.descripcion AS rubro,
                   i.descripcion AS iva,
                   i.porcentaje,
                   tp.descripcion AS tipo,
                   tp.unidad,
                   pr.nombre,
                   sp.stockAct,
                   sp.stockMin,
                   sp.stockMax
            FROM Producto p
            INNER JOIN RubroProducto rp ON p.idRubroProducto = rp.idRubroProducto
            INNER JOIN IVA i ON p.idIVA = i.idIVA
            INNER JOIN TipoProducto tp ON p.idTipoProducto = tp.idTipoProducto
            INNER JOIN Proveedor pr ON p.idProveedor = pr.idProveedor
            INNER JOIN StockProducto sp ON p.idStockProducto = sp.idStockProducto
            """;

    private static final String CONSULTA = "SELECT " + COLUMNAS;

    public static final String SIN_MIGRACION = "Para dar de baja productos falta ejecutar la migraci\u00f3n "
            + "sql/migraciones/007_producto_activo.sql en la base de datos.";

    private static volatile boolean estadoDisponible;

    public static boolean tieneEstado(Connection cn) throws SQLException {
        if (estadoDisponible) {
            return true;
        }
        try (PreparedStatement ps = cn.prepareStatement("SELECT COL_LENGTH('dbo.Producto', 'activo')");
                ResultSet rs = ps.executeQuery()) {
            estadoDisponible = rs.next() && rs.getObject(1) != null;
        }
        return estadoDisponible;
    }

    public static String filtroActivos(Connection cn, String alias) throws SQLException {
        return tieneEstado(cn) ? alias + ".activo = 1" : "1 = 1";
    }

    private Producto mapear(ResultSet rs) throws SQLException {
        Producto p = new Producto();
        p.setIdProducto(rs.getInt("idProducto"));
        p.setCodigo(rs.getInt("codigo"));
        p.setDescripcion(rs.getString("descripcion"));
        p.setPrecioUnitario(rs.getDouble("precioUnitario"));

        StockProducto stock = new StockProducto();
        stock.setIdStockProducto(rs.getInt("idStockProducto"));
        stock.setStockAct(rs.getInt("stockAct"));
        stock.setStockMin(rs.getInt("stockMin"));
        stock.setStockMax(rs.getInt("stockMax"));
        p.setIdStockProducto(stock);

        RubroProducto rp = new RubroProducto();
        rp.setIdRubroProducto(rs.getInt("idRubroProducto"));
        rp.setDescripcion(rs.getString("rubro"));
        p.setIdRubroProducto(rp);

        IVA iva = new IVA();
        iva.setIdIVA(rs.getInt("idIVA"));
        iva.setDescripcion(rs.getString("iva"));
        iva.setPorcentaje(rs.getFloat("porcentaje"));
        p.setIdIVA(iva);

        TipoProducto tp = new TipoProducto();
        tp.setIdTipoProducto(rs.getInt("idTipoProducto"));
        tp.setDescripcion(rs.getString("tipo"));
        tp.setUnidad(rs.getString("unidad"));
        p.setIdTipoProducto(tp);

        Proveedor prov = new Proveedor();
        prov.setIdProveedor(rs.getInt("idProveedor"));
        prov.setNombre(rs.getString("nombre"));
        p.setIdProveedor(prov);

        p.setActivo(leerActivo(rs));
        return p;
    }

    private static boolean leerActivo(ResultSet rs) {
        try {
            return rs.getBoolean("activo");
        } catch (SQLException sinColumna) {
            return true;
        }
    }

    private Producto buscarUno(String condicion, Object valor) throws Exception {
        try (Connection conn = conexion.getConexion();
                PreparedStatement ps = conn.prepareStatement(CONSULTA + " WHERE " + condicion)) {
            ps.setObject(1, valor);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public Producto buscarPorCodigo(String codigo) throws Exception {
        return buscarUno("p.codigo = ?", codigo);
    }

    public Producto buscarPorId(int idProducto) throws Exception {
        return buscarUno("p.idProducto = ?", idProducto);
    }

    public List<Producto> buscarPorDescripcion(List<String> palabras) throws Exception {
        List<Producto> lista = new ArrayList<>();
        if (palabras == null || palabras.isEmpty()) {
            return lista;
        }
        try (Connection con = conexion.getConexion()) {
            StringBuilder sql = new StringBuilder("SELECT TOP 50 ").append(COLUMNAS);
            sql.append(" WHERE ").append(filtroActivos(con, "p"));
            for (int i = 0; i < palabras.size(); i++) {
                sql.append(" AND ").append(Busqueda.columnaLike("p.descripcion"));
            }
            sql.append(" ORDER BY p.descripcion");
            try (PreparedStatement ps = con.prepareStatement(sql.toString())) {
                for (int i = 0; i < palabras.size(); i++) {
                    ps.setString(i + 1, Busqueda.patronLike(palabras.get(i)));
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        lista.add(mapear(rs));
                    }
                }
            }
        }
        return lista;
    }

    public List<Producto> listar() {
        try {
            return listarPorEstado(true);
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public List<Producto> listarEliminados() throws Exception {
        return listarPorEstado(false);
    }

    private List<Producto> listarPorEstado(boolean activos) throws Exception {
        List<Producto> lista = new ArrayList<>();
        try (Connection con = conexion.getConexion()) {
            String filtro;
            if (tieneEstado(con)) {
                filtro = activos ? "p.activo = 1" : "p.activo = 0";
            } else if (activos) {
                filtro = "1 = 1";
            } else {
                return lista;
            }
            try (PreparedStatement ps = con.prepareStatement(CONSULTA + " WHERE " + filtro + " ORDER BY p.descripcion");
                    ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    public int obtenerIdStockParaVenta(Connection conn, int idProducto) throws SQLException {
        boolean conEstado = tieneEstado(conn);
        String sql = "SELECT idStockProducto" + (conEstado ? ", activo" : "")
                + " FROM dbo.Producto WITH (HOLDLOCK) WHERE idProducto = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idProducto);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    if (conEstado && !rs.getBoolean("activo")) {
                        throw new SQLException("El producto " + idProducto
                                + " fue dado de baja y no se puede vender.");
                    }
                    int idStock = rs.getInt(1);
                    if (idStock > 0) {
                        return idStock;
                    }
                }
            }
        }
        throw new SQLException("El producto " + idProducto + " no tiene una fila de stock asignada.");
    }

    public void descontarStockPorFila(Connection conn, int idStock, int cantidad) throws SQLException {
        String sql = "UPDATE dbo.StockProducto SET stockAct = stockAct - ? "
                + "WHERE idStockProducto = ? AND stockAct >= ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cantidad);
            ps.setInt(2, idStock);
            ps.setInt(3, cantidad);
            if (ps.executeUpdate() != 1) {
                throw new SQLException("Stock insuficiente o inexistente para la fila " + idStock + ".");
            }
        }
    }

    public void reponerStockPorFila(Connection conn, int idStock, int cantidad) throws SQLException {
        if (idStock <= 0 || cantidad <= 0 || conn.getAutoCommit()) {
            throw new SQLException("La reposición requiere una fila, una cantidad positiva y una transacción.");
        }
        String sql = "UPDATE dbo.StockProducto SET stockAct = stockAct + ? "
                + "WHERE idStockProducto = ? AND stockAct <= ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cantidad);
            ps.setInt(2, idStock);
            ps.setInt(3, Integer.MAX_VALUE - cantidad);
            if (ps.executeUpdate() != 1) {
                throw new SQLException("Stock inexistente o fuera de rango para la fila " + idStock + ".");
            }
        }
    }

    public boolean descontarStock(int idProducto, int cantidad) throws Exception {

        String sql = "UPDATE StockProducto "
                + "SET stockAct = stockAct - ? "
                + "WHERE idStockProducto = ("
                + "SELECT idStockProducto "
                + "FROM Producto "
                + "WHERE idProducto = ?)";

        try (Connection conn = conexion.getConexion(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, cantidad);
            ps.setInt(2, idProducto);

            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(int codigo) throws Exception {
        return cambiarEstado(codigo, false);
    }

    public boolean restaurar(int codigo) throws Exception {
        return cambiarEstado(codigo, true);
    }

    private boolean cambiarEstado(int codigo, boolean activo) throws Exception {
        try (Connection conn = conexion.getConexion()) {
            if (!tieneEstado(conn)) {
                throw new Exception(SIN_MIGRACION);
            }
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE dbo.Producto SET activo = ? WHERE codigo = ? AND activo = ?")) {
                ps.setBoolean(1, activo);
                ps.setInt(2, codigo);
                ps.setBoolean(3, !activo);
                return ps.executeUpdate() > 0;
            }
        }
    }

    public boolean sumarStock(int idProducto, int cantidad) throws Exception {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad a agregar debe ser mayor que cero.");
        }
        try (Connection conn = conexion.getConexion()) {
            String sql = "UPDATE sp SET sp.stockAct = sp.stockAct + ? "
                    + "FROM dbo.StockProducto sp "
                    + "INNER JOIN dbo.Producto p ON p.idStockProducto = sp.idStockProducto "
                    + "WHERE p.idProducto = ? AND sp.stockAct <= ? AND " + filtroActivos(conn, "p");
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, cantidad);
                ps.setInt(2, idProducto);
                ps.setInt(3, Integer.MAX_VALUE - cantidad);
                return ps.executeUpdate() == 1;
            }
        }
    }
}
