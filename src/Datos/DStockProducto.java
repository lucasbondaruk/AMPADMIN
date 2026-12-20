package Datos;

import Modelos.StockProducto;
import Conexiones.SqlConection;
import java.sql.Statement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class DStockProducto {

    private SqlConection conexion = new SqlConection();

    public StockProducto select(int id) {
        StockProducto sp = null;

        try {
            Connection cn = conexion.getConexion();

            String sql = "SELECT * FROM StockProducto WHERE idStockProducto = ?";

            PreparedStatement ps = cn.prepareStatement(sql);
            ps.setInt(1, id);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                sp = new StockProducto();
                sp.setIdStockProducto(rs.getInt("idStockProducto"));
                sp.setStockMin(rs.getInt("stockMin"));
                sp.setStockMax(rs.getInt("stockMax"));
                sp.setStockAct(rs.getInt("stockAct"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return sp;
    }
    //dataset para grafico de torta Stock por rubro

    //DataSet para Grafico de barras (STOCK CRITCO >:V

    public int insert(StockProducto sp) throws Exception {
        String sql = "INSERT INTO StockProducto(stockMin,stockMax,stockAct) VALUES(?,?,?)";
        try (Connection conn = conexion.getConexion(); PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, sp.getStockMin());
            ps.setInt(2, sp.getStockMax());
            ps.setInt(3, sp.getStockAct());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return -1;
    }

    public boolean modificar(StockProducto sp) {
        String sql = "UPDATE StockProducto SET "
                + "stockMin = ?, "
                + "stockMax = ?, "
                + "stockAct = ? "
                + "WHERE idStockProducto = ?";
        try (Connection conn = conexion.getConexion(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, sp.getStockMin());
            ps.setInt(2, sp.getStockMax());
            ps.setInt(3, sp.getStockAct());
            ps.setInt(4, sp.getIdStockProducto());
            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
