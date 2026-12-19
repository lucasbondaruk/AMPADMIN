package Negocio;

import Datos.DPromocion;
import Modelos.Promocion;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class NPromocion {

    private final DPromocion datos = new DPromocion();

    public List<Promocion> listarActivas() throws SQLException {
        return datos.listar(true, LocalDate.now());
    }

    public List<Promocion> listarTodas() throws SQLException {
        return datos.listar(false, LocalDate.now());
    }

    public int guardar(Promocion promocion) throws SQLException {
        validar(promocion, promocion.getIdPromocion() > 0 ? datos.fechaInicio(promocion.getIdPromocion()) : null, LocalDate.now());
        int id = datos.guardar(promocion);
        NOferta.invalidarCache();
        return id;
    }

    public boolean cambiarEstado(int idPromocion, boolean activa) throws SQLException {
        boolean ok = datos.cambiarEstado(idPromocion, activa);
        NOferta.invalidarCache();
        return ok;
    }

    public static void validar(Promocion p) {
        validar(p, null, LocalDate.now());
    }

    public static void validar(Promocion p, LocalDate desdeAnterior, LocalDate hoy) {
        if (p == null) {
            throw new IllegalArgumentException("Complete los datos de la promoción.");
        }
        String nombre = p.getNombre() == null ? "" : p.getNombre().trim();
        if (nombre.isEmpty()) {
            throw new IllegalArgumentException("Ingrese un nombre para la promoción.");
        }
        if (nombre.length() > 100) {
            throw new IllegalArgumentException("El nombre puede tener hasta 100 caracteres.");
        }
        p.setNombre(nombre);
        Map<Integer, Promocion.Item> items = new LinkedHashMap<>();
        for (Promocion.Item it : p.getItems()) {
            if (it.producto() == null || it.cantidad() <= 0) {
                throw new IllegalArgumentException("Cada producto de la promoción necesita una cantidad mayor a 0.");
            }
            items.merge(it.producto().getIdProducto(), it,
                    (a, b) -> new Promocion.Item(a.producto(), a.cantidad() + b.cantidad()));
        }
        p.setItems(new ArrayList<>(items.values()));
        if (p.unidades() < 2) {
            throw new IllegalArgumentException("La promoción tiene que tener 2 o más productos (pueden ser 2 del mismo).");
        }
        double precio = p.getPrecio();
        if (!Double.isFinite(precio) || precio <= 0) {
            throw new IllegalArgumentException("Ingrese el precio de la promoción.");
        }
        if (precio > 999_999_999) {
            throw new IllegalArgumentException("El precio de la promoción es demasiado alto.");
        }
        p.setPrecio(CalculadoraPrecios.redondear(precio));
        double normal = CalculadoraPrecios.redondear(p.precioNormal());
        if (p.getPrecio() >= normal) {
            throw new IllegalArgumentException("El precio de la promoción tiene que ser menor que comprar los productos por separado ("
                    + Utilidades.FormatoAR.pesos(normal) + ").");
        }
        NOferta.validarVigencia("la promoción", p.getFechaInicio(), p.getFechaFin(), desdeAnterior, hoy);
    }
}
