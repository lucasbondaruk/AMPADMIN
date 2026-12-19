package Negocio;

import Modelos.MetodoPago;
import Modelos.Oferta;
import Modelos.Producto;
import Modelos.Promocion;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class CalculadoraPrecios {

    public record Grupo(int id, Promocion promocion, int veces) {
    }

    public record Linea(int idProducto, int cantidad, double precioUnitario, Grupo grupo) {

        public Linea(int idProducto, int cantidad, double precioUnitario) {
            this(idProducto, cantidad, precioUnitario, null);
        }
    }

    public record ResultadoLinea(double descuentoUnitario, double importe, String detalle) {

        public boolean tieneDescuento() {
            return descuentoUnitario > 0;
        }
    }

    public record Resultado(List<ResultadoLinea> lineas, double descuentoTotal) {
    }

    private CalculadoraPrecios() {
    }

    public static boolean aplica(Oferta oferta, int idProducto, Integer idMetodoPago) {
        boolean producto = oferta.paraTodosLosProductos()
                || oferta.getProductos().stream().anyMatch(p -> p.getIdProducto() == idProducto);
        boolean metodo = oferta.paraCualquierMetodo()
                || (idMetodoPago != null && oferta.getMetodosPago().stream()
                .anyMatch(m -> m.getIdMetodoPago() == idMetodoPago));
        return producto && metodo;
    }

    public static Oferta mejorOferta(int idProducto, Integer idMetodoPago, List<Oferta> ofertas) {
        Oferta mejor = null;
        for (Oferta o : ofertas) {
            if (aplica(o, idProducto, idMetodoPago)
                    && (mejor == null || o.getDescuentoPorcentaje() > mejor.getDescuentoPorcentaje())) {
                mejor = o;
            }
        }
        return mejor;
    }

    public static double precioConOferta(double precio, Oferta oferta) {
        return oferta == null ? precio : redondear(precio * (1 - oferta.getDescuentoPorcentaje() / 100.0));
    }

    public static Resultado calcular(List<Linea> lineas, Integer idMetodoPago, List<Oferta> ofertas) {
        double[] descuentos = new double[lineas.size()];
        String[] detalles = new String[lineas.size()];
        Map<Integer, List<Integer>> grupos = new LinkedHashMap<>();
        for (int i = 0; i < lineas.size(); i++) {
            Linea l = lineas.get(i);
            if (l.grupo() != null && l.grupo().promocion() != null) {
                grupos.computeIfAbsent(l.grupo().id(), k -> new ArrayList<>()).add(i);
            } else {
                Oferta o = mejorOferta(l.idProducto(), idMetodoPago, ofertas);
                if (o != null) {
                    descuentos[i] = (l.precioUnitario() - precioConOferta(l.precioUnitario(), o)) * l.cantidad();
                    detalles[i] = "Oferta: " + o.getNombre() + " (" + porcentaje(o.getDescuentoPorcentaje()) + ")";
                }
            }
        }
        for (List<Integer> indices : grupos.values()) {
            Grupo g = lineas.get(indices.get(0)).grupo();
            double lista = 0;
            for (int i : indices) {
                lista += lineas.get(i).precioUnitario() * lineas.get(i).cantidad();
            }
            double descuentoGrupo = Math.max(0, lista - g.promocion().getPrecio() * g.veces());
            for (int i : indices) {
                Linea l = lineas.get(i);
                descuentos[i] = lista <= 0 ? 0 : descuentoGrupo * (l.precioUnitario() * l.cantidad()) / lista;
                detalles[i] = "Promo: " + g.promocion().getNombre() + (g.veces() > 1 ? " \u00d7" + g.veces() : "");
            }
        }

        List<ResultadoLinea> salida = new ArrayList<>();
        double total = 0;
        for (int i = 0; i < lineas.size(); i++) {
            Linea l = lineas.get(i);
            double bruto = l.precioUnitario() * l.cantidad();
            double importe = Math.max(0, redondear(bruto - descuentos[i]));
            double unitario = l.cantidad() == 0 ? 0 : (bruto - importe) / l.cantidad();
            if (unitario < 0.00001) {
                unitario = 0;
            }
            total += bruto - importe;
            salida.add(new ResultadoLinea(unitario, importe, detalles[i] == null || unitario == 0 ? "" : detalles[i]));
        }
        return new Resultado(salida, redondear(total));
    }

    public static int vecesDisponibles(Promocion p, Map<Integer, Integer> disponibles) {
        int veces = Integer.MAX_VALUE;
        for (Promocion.Item it : p.getItems()) {
            veces = Math.min(veces, disponibles.getOrDefault(it.producto().getIdProducto(), 0) / it.cantidad());
        }
        return veces == Integer.MAX_VALUE ? 0 : Math.max(0, veces);
    }

    public static boolean comboValido(Promocion p) {
        return p != null && p.getPrecio() > 0 && p.unidades() >= 2
                && p.getItems().stream().allMatch(it -> it.producto() != null && it.cantidad() > 0);
    }

    public static String porcentaje(double valor) {
        return (valor == Math.rint(valor) ? String.valueOf((long) valor) : String.valueOf(valor).replace('.', ',')) + " %";
    }

    public static double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }

    public static String describirMetodos(List<MetodoPago> metodos) {
        if (metodos == null || metodos.isEmpty()) {
            return "Cualquier método";
        }
        return String.join(", ", metodos.stream().map(MetodoPago::getDescripcion).toList());
    }

    public static String describirProductos(List<Producto> productos) {
        if (productos == null || productos.isEmpty()) {
            return "Todos los productos";
        }
        if (productos.size() == 1) {
            return productos.get(0).getDescripcion();
        }
        return productos.size() + " productos";
    }
}
