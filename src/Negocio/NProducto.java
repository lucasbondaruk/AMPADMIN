package Negocio;

import Modelos.Producto;
import Modelos.StockProducto;
import Datos.DProducto;
import Utilidades.Busqueda;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class NProducto {

    public static final int ORDEN_NINGUNO = 0;
    public static final int ORDEN_STOCK_ASC = 1;
    public static final int ORDEN_STOCK_DESC = 2;
    public static final int MAXIMO_A_AGREGAR = 1_000_000;

    private DProducto dProducto = new DProducto();

    public boolean insertar(Producto p) {
        return dProducto.insertar(p);
    }

    public boolean modificar(Producto p) {
        return dProducto.modificar(p);
    }

    public Producto buscarPorId(int id) throws Exception {
        Producto producto = dProducto.buscarPorId(id);
        if (producto == null || !producto.isActivo()) {
            throw new IllegalArgumentException("El producto seleccionado ya no está activo.");
        }
        return producto;
    }

    public void modificarInventario(Producto producto, StockProducto stock) throws java.sql.SQLException {
        dProducto.modificarInventario(producto, stock);
    }

    public Producto buscarPorCodigo(String codigo) throws Exception {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new Exception("Ingrese un código de producto.");
        }

        Producto p = dProducto.buscarPorCodigo(codigo.trim());

        if (p == null) {
            throw new Exception("No se encontró un producto con el código: " + codigo);
        }

        return p;
    }

    public Producto buscarActivoPorCodigo(String codigo) throws Exception {
        Producto p = buscarPorCodigo(codigo);
        if (!p.isActivo()) {
            throw new Exception("El producto " + p.getCodigo() + " - " + p.getDescripcion()
                    + " está dado de baja. Podés recuperarlo desde Productos > Eliminados.");
        }
        return p;
    }

    public List<Producto> buscarParaVenta(String codigo, String descripcion) throws Exception {
        String cod = codigo == null ? "" : codigo.trim();
        List<String> palabras = Busqueda.palabras(descripcion);
        if (!cod.isEmpty() && !cod.matches("[0-9]+")) {
            throw new IllegalArgumentException("El c\u00f3digo debe tener solo n\u00fameros.");
        }
        if (!cod.isEmpty()) {
            Producto exacto = dProducto.buscarPorCodigo(cod);
            if (exacto != null && exacto.isActivo()) {
                return List.of(exacto);
            }
            if (palabras.isEmpty()) {
                return List.of();
            }
        }
        return dProducto.buscarPorDescripcion(palabras);
    }

    public Producto select(int idProducto) {

        DProducto dProducto = new DProducto();

        try {
            return dProducto.buscarPorId(idProducto);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<Producto> listar() {
        return dProducto.listar();
    }

    public List<Producto> listarEliminados() throws Exception {
        return dProducto.listarEliminados();
    }

    public boolean descontarStock(int idProducto, int cantidad) throws Exception {
        return dProducto.descontarStock(idProducto, cantidad);
    }

    public boolean eliminarPorCodigo(int codigo) throws Exception {
        return dProducto.eliminar(codigo);
    }

    public boolean restaurarPorCodigo(int codigo) throws Exception {
        return dProducto.restaurar(codigo);
    }

    public void agregarStock(Producto p, int cantidad) throws Exception {
        if (p == null) {
            throw new IllegalArgumentException("Seleccioná un producto.");
        }
        if (!p.isActivo()) {
            throw new IllegalArgumentException("No se puede agregar stock a un producto dado de baja.");
        }
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad a agregar debe ser mayor que cero.");
        }
        if (cantidad > MAXIMO_A_AGREGAR) {
            throw new IllegalArgumentException("La cantidad a agregar no puede superar " + MAXIMO_A_AGREGAR + ".");
        }
        if (!dProducto.sumarStock(p.getIdProducto(), cantidad)) {
            throw new Exception("No se pudo actualizar el stock del producto " + p.getCodigo() + ".");
        }
    }

    public static int stockActual(Producto p) {
        return p == null || p.getIdStockProducto() == null ? 0 : p.getIdStockProducto().getStockAct();
    }

    public static boolean sinStock(Producto p) {
        return stockActual(p) <= 0;
    }

    public static boolean bajoStock(Producto p) {
        return p != null && p.getIdStockProducto() != null && stockActual(p) > 0
                && stockActual(p) < p.getIdStockProducto().getStockMin();
    }

    public static List<Producto> filtrar(List<Producto> productos, String codigo, String texto,
            int idRubro, int orden) {
        String digitos = Busqueda.soloDigitos(codigo);
        List<Producto> resultado = new ArrayList<>();
        for (Producto p : productos) {
            if (!digitos.isEmpty() && !String.valueOf(p.getCodigo()).contains(digitos)) {
                continue;
            }
            if (idRubro > 0 && (p.getIdRubroProducto() == null
                    || p.getIdRubroProducto().getIdRubroProducto() != idRubro)) {
                continue;
            }
            if (!Busqueda.coincide(texto, p.getDescripcion(), p.getCodigo(),
                    p.getIdRubroProducto() == null ? null : p.getIdRubroProducto().getDescripcion(),
                    p.getIdTipoProducto() == null ? null : p.getIdTipoProducto().getDescripcion(),
                    p.getIdProveedor() == null ? null : p.getIdProveedor().getNombre())) {
                continue;
            }
            resultado.add(p);
        }
        if (orden == ORDEN_STOCK_ASC) {
            resultado.sort(Comparator.comparingInt(NProducto::stockActual));
        } else if (orden == ORDEN_STOCK_DESC) {
            resultado.sort(Comparator.comparingInt(NProducto::stockActual).reversed());
        } else if (!Busqueda.palabras(texto).isEmpty()) {
            List<String> palabras = Busqueda.palabras(texto);
            resultado.sort(Comparator.comparingInt((Producto p) -> -relevancia(p, palabras)));
        }
        return resultado;
    }

    private static int relevancia(Producto p, List<String> palabras) {
        String descripcion = Busqueda.normalizar(p.getDescripcion());
        int puntos = 0;
        for (String palabra : palabras) {
            if (descripcion.startsWith(palabra)) {
                puntos += 3;
            } else if (descripcion.contains(" " + palabra)) {
                puntos += 2;
            } else if (descripcion.contains(palabra)) {
                puntos += 1;
            }
        }
        return puntos;
    }
}
