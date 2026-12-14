package Utilidades;

import java.text.NumberFormat;
import java.util.Locale;

public final class FormatoAR {

    public static final Locale ES_AR = Locale.forLanguageTag("es-AR");

    private FormatoAR() {
    }

    public static String pesos(double v) {
        NumberFormat f = NumberFormat.getNumberInstance(ES_AR);
        f.setMaximumFractionDigits(0);
        return "$ " + f.format(Math.round(v));
    }

    public static String pct(double v) {
        return String.format(ES_AR, "%.1f %%", v);
    }

    public static String num(double v) {
        return String.format(ES_AR, "%.1f", v);
    }

    public static String p(double v) {
        return v < 0.001 ? "p < 0,001" : String.format(ES_AR, "p = %.3f", v);
    }
}
