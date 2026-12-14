package Utilidades;

import java.time.DayOfWeek;
import java.time.LocalDate;

public final class CalendarioNegocio {

    public static final String DESCRIPCION = "Lunes a viernes jornada completa, sábados hasta las 12 y domingos cerrado";

    private CalendarioNegocio() {
    }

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

    public static double diasHabiles(LocalDate desde, LocalDate hasta) {
        double total = 0;
        for (LocalDate d = desde; !d.isAfter(hasta); d = d.plusDays(1)) {
            total += jornada(d);
        }
        return total;
    }

    public static String texto(double diasHabiles) {
        return diasHabiles == Math.rint(diasHabiles)
                ? String.valueOf((long) diasHabiles)
                : String.format(FormatoAR.ES_AR, "%.1f", diasHabiles);
    }
}
