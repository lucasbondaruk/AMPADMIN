package Utilidades;

import java.time.DayOfWeek;
import java.time.LocalDate;

/**
 * Días y horarios de atención del negocio, para que las estadísticas no comparen días
 * cerrados con días abiertos:
 * <ul>
 *   <li>lunes a viernes: jornada completa (vale 1 día hábil);</li>
 *   <li>sábados: hasta las 12 del mediodía (vale medio día hábil);</li>
 *   <li>domingos: cerrado (no cuenta).</li>
 * </ul>
 */
public final class CalendarioNegocio {

    public static final String DESCRIPCION = "Lunes a viernes jornada completa, sábados hasta las 12 y domingos cerrado";

    private CalendarioNegocio() {
    }

    /** Cuánto vale el día en días hábiles: 1, 0,5 (sábado) o 0 (domingo). */
    public static double jornada(LocalDate dia) {
        DayOfWeek d = dia.getDayOfWeek();
        if (d == DayOfWeek.SUNDAY) {
            return 0;
        }
        return d == DayOfWeek.SATURDAY ? 0.5 : 1;
    }

    public static boolean abierto(LocalDate dia) {
        return jornada(dia) > 0;
    }

    /** Días hábiles entre dos fechas, ambas incluidas (los sábados valen medio día). */
    public static double diasHabiles(LocalDate desde, LocalDate hasta) {
        double total = 0;
        for (LocalDate d = desde; !d.isAfter(hasta); d = d.plusDays(1)) {
            total += jornada(d);
        }
        return total;
    }

    /** "24" o "24,5" */
    public static String texto(double diasHabiles) {
        return diasHabiles == Math.rint(diasHabiles)
                ? String.valueOf((long) diasHabiles)
                : String.format(FormatoAR.ES_AR, "%.1f", diasHabiles);
    }
}
