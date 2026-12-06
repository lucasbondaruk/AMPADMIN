package Negocio;

import Datos.DCierreCaja;
import Modelos.RegistroHistorialCaja;
import Modelos.RegistroHistorialCaja.Origen;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class NCierreCaja {
    public record Importe(int operaciones, BigDecimal total) {
        private Importe sumar(BigDecimal monto) {
            return new Importe(operaciones + 1, total.add(monto));
        }
    }

    public record Metodo(String nombre, Importe importe) {}

    public record Cierre(LocalDate fecha, List<Metodo> metodos, Importe cobros,
            Importe ingresosManuales, Importe egresosManuales, int omitidos) {
        public BigDecimal neto() {
            return cobros.total().add(ingresosManuales.total()).subtract(egresosManuales.total());
        }
    }

    public Cierre consultarHoy() throws SQLException {
        return resumir(new DCierreCaja().consultarHoy());
    }

    public Cierre resumir(DCierreCaja.Jornada jornada) {
        Importe cero = new Importe(0, BigDecimal.ZERO);
        Importe cobros = cero;
        Importe ingresos = cero;
        Importe egresos = cero;
        int omitidos = 0;
        Map<Integer, Metodo> metodos = new LinkedHashMap<>();
        for (RegistroHistorialCaja registro : jornada.registros()) {
            BigDecimal monto = registro.getMonto();
            if (monto == null || monto.signum() < 0) {
                omitidos++;
                continue;
            }
            if (registro.getOrigen() != Origen.MOVIMIENTO) {
                cobros = cobros.sumar(monto);
                Integer id = registro.getIdMetodo();
                Metodo metodo = metodos.get(id);
                if (metodo == null) {
                    String nombre = registro.getMetodo();
                    if (nombre == null || nombre.isBlank()) {
                        nombre = id == null ? "Sin m\u00e9todo registrado" : "M\u00e9todo #" + id;
                    }
                    metodo = new Metodo(nombre, cero);
                }
                metodos.put(id, new Metodo(metodo.nombre(), metodo.importe().sumar(monto)));
            } else if ("Ingreso".equals(registro.getTipo())) {
                ingresos = ingresos.sumar(monto);
            } else if ("Egreso".equals(registro.getTipo())) {
                egresos = egresos.sumar(monto);
            } else {
                omitidos++;
            }
        }
        List<Metodo> ordenados = new ArrayList<>(metodos.values());
        ordenados.sort(Comparator.comparing(Metodo::nombre, String.CASE_INSENSITIVE_ORDER));
        return new Cierre(jornada.fecha(), List.copyOf(ordenados), cobros, ingresos, egresos, omitidos);
    }
}
