package Negocio;

import Modelos.Producto;
import Datos.DProducto;
import java.util.List;

public class NProducto {

    private DProducto dProducto = new DProducto();

    public boolean insertar(Producto p) {
        return dProducto.insertar(p);
    }

    public boolean modificar(Producto p) {
        return dProducto.modificar(p);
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

    /**
     * Búsqueda para la venta: con un código (solo números) busca ese producto; si no existe,
     * o si no hay código, busca por descripción (todas las palabras, en cualquier orden).
     */
    public List<Producto> buscarParaVenta(String codigo, String descripcion) throws Exception {
        String cod = codigo == null ? "" : codigo.trim();
        List<String> palabras = new java.util.ArrayList<>();
        if (descripcion != null) {
            for (String palabra : descripcion.trim().split("\\s+")) {
                if (!palabra.isBlank()) {
                    palabras.add(palabra);
                }
            }
        }
        if (!cod.isEmpty() && !cod.matches("[0-9]+")) {
            throw new IllegalArgumentException("El c\u00f3digo debe tener solo n\u00fameros.");
        }
        if (!cod.isEmpty()) {
            Producto exacto = dProducto.buscarPorCodigo(cod);
            if (exacto != null) {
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

    public boolean descontarStock(int idProducto, int cantidad) throws Exception {
        return dProducto.descontarStock(idProducto, cantidad);
    }

    public boolean eliminarPorCodigo(int codigo) {
        try {
            return dProducto.eliminar(codigo);
        } catch (Exception e) {
            System.out.println("Error al eliminar producto: " + e.getMessage());
            return false;
        }
    }
}
