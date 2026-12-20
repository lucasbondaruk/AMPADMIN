package Presentacion;

import com.toedter.calendar.JDateChooser;
import java.beans.PropertyChangeEvent;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Valida el rango Desde / Hasta de dos JDateChooser:
 * <ul>
 *   <li>Desde: no antes del 01/01/2015, no después de hoy ni de Hasta.</li>
 *   <li>Hasta: no después de hoy ni antes de Desde.</li>
 * </ul>
 * En el calendario desplegable los días fuera de rango quedan deshabilitados.
 * Si la fecha se escribe a mano y no es válida, se vuelve al valor anterior
 * y se avisa el motivo.
 */
final class ValidadorRangoFechas {

    static final LocalDate MINIMO_DESDE = LocalDate.of(2015, 1, 1);
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final JDateChooser desde;
    private final JDateChooser hasta;
    private final Consumer<String> avisar;
    private final Runnable alCambiarValido;
    private final Supplier<LocalDate> hoy;
    private boolean ajustando;

    ValidadorRangoFechas(JDateChooser desde, JDateChooser hasta,
            Consumer<String> avisar, Runnable alCambiarValido) {
        this(desde, hasta, avisar, alCambiarValido, LocalDate::now);
    }

    ValidadorRangoFechas(JDateChooser desde, JDateChooser hasta,
            Consumer<String> avisar, Runnable alCambiarValido, Supplier<LocalDate> hoy) {
        this.desde = desde;
        this.hasta = hasta;
        this.avisar = avisar;
        this.alCambiarValido = alCambiarValido;
        this.hoy = hoy;
    }

    /** Engancha los listeners y aplica los límites. Llamar después de cargar las fechas iniciales. */
    ValidadorRangoFechas instalar() {
        corregirValoresActuales();
        actualizarRangos();
        desde.addPropertyChangeListener("date", e -> alCambiar(desde, e));
        hasta.addPropertyChangeListener("date", e -> alCambiar(hasta, e));
        return this;
    }

    /** Devuelve el motivo por el que el rango actual no es válido, o null si está bien. */
    String errorActual() {
        LocalDate d = valor(desde);
        LocalDate h = valor(hasta);
        String error = d == null ? null : errorDesde(d, h);
        if (error == null && h != null) {
            error = errorHasta(h, d);
        }
        return error;
    }

    private void alCambiar(JDateChooser origen, PropertyChangeEvent e) {
        if (ajustando) {
            return;
        }
        Date nueva = (Date) e.getNewValue();
        if (nueva == null) {
            actualizarRangos();
            alCambiarValido.run();
            return;
        }
        boolean esDesde = origen == desde;
        LocalDate valor = aLocalDate(nueva);
        String error = esDesde ? errorDesde(valor, valor(hasta)) : errorHasta(valor, valor(desde));
        if (error == null) {
            actualizarRangos();
            alCambiarValido.run();
            return;
        }
        Date anterior = (Date) e.getOldValue();
        LocalDate restaurar = anterior != null && esValido(esDesde, aLocalDate(anterior))
                ? aLocalDate(anterior)
                : acotar(esDesde, valor);
        fijar(origen, restaurar);
        actualizarRangos();
        avisar.accept(error);
    }

    private String errorDesde(LocalDate d, LocalDate h) {
        if (d.isBefore(MINIMO_DESDE)) {
            return "La fecha Desde no puede ser anterior al " + MINIMO_DESDE.format(FORMATO) + ".";
        }
        if (d.isAfter(hoy.get())) {
            return "La fecha Desde no puede ser posterior a hoy (" + hoy.get().format(FORMATO) + ").";
        }
        if (h != null && d.isAfter(h)) {
            return "La fecha Desde no puede ser posterior a la fecha Hasta.";
        }
        return null;
    }

    private String errorHasta(LocalDate h, LocalDate d) {
        if (h.isAfter(hoy.get())) {
            return "La fecha Hasta no puede ser posterior a hoy (" + hoy.get().format(FORMATO) + ").";
        }
        if (d != null && h.isBefore(d)) {
            return "La fecha Hasta no puede ser anterior a la fecha Desde.";
        }
        if (h.isBefore(MINIMO_DESDE)) {
            return "La fecha Hasta no puede ser anterior al " + MINIMO_DESDE.format(FORMATO) + ".";
        }
        return null;
    }

    private boolean esValido(boolean esDesde, LocalDate v) {
        return esDesde ? errorDesde(v, valor(hasta)) == null : errorHasta(v, valor(desde)) == null;
    }

    /** Lleva la fecha al valor permitido más cercano. */
    private LocalDate acotar(boolean esDesde, LocalDate v) {
        LocalDate min = minimo(esDesde);
        LocalDate max = maximo(esDesde);
        if (max.isBefore(min)) {
            max = min;
        }
        return v.isBefore(min) ? min : v.isAfter(max) ? max : v;
    }

    private LocalDate minimo(boolean esDesde) {
        LocalDate d = valor(desde);
        if (esDesde || d == null || d.isBefore(MINIMO_DESDE)) {
            return MINIMO_DESDE;
        }
        return d;
    }

    private LocalDate maximo(boolean esDesde) {
        LocalDate h = valor(hasta);
        LocalDate hoyActual = hoy.get();
        if (esDesde && h != null && h.isBefore(hoyActual)) {
            return h;
        }
        return hoyActual;
    }

    /** Corrige valores iniciales fuera de rango (por ejemplo, si se cargaron por código). */
    private void corregirValoresActuales() {
        LocalDate d = valor(desde);
        if (d != null && (d.isBefore(MINIMO_DESDE) || d.isAfter(hoy.get()))) {
            fijar(desde, acotar(true, d));
        }
        LocalDate h = valor(hasta);
        if (h != null && !esValido(false, h)) {
            fijar(hasta, acotar(false, h));
        }
    }

    /** Deshabilita en el calendario los días que no se pueden elegir. */
    private void actualizarRangos() {
        desde.setSelectableDateRange(aDate(minimo(true)), finDelDia(maximo(true)));
        hasta.setSelectableDateRange(aDate(minimo(false)), finDelDia(maximo(false)));
    }

    private void fijar(JDateChooser chooser, LocalDate fecha) {
        ajustando = true;
        try {
            chooser.setDate(aDate(fecha));
        } finally {
            ajustando = false;
        }
    }

    private static LocalDate valor(JDateChooser chooser) {
        Date d = chooser.getDate();
        return d == null ? null : aLocalDate(d);
    }

    private static Date aDate(LocalDate d) {
        return Date.from(d.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    private static Date finDelDia(LocalDate d) {
        return Date.from(d.plusDays(1).atStartOfDay(ZoneId.systemDefault()).minusNanos(1_000_000).toInstant());
    }

    private static LocalDate aLocalDate(Date d) {
        return java.time.Instant.ofEpochMilli(d.getTime()).atZone(ZoneId.systemDefault()).toLocalDate();
    }
}
