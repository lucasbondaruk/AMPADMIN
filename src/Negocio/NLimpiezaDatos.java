package Negocio;

import Modelos.InformeIA.PuntoSerie;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class NLimpiezaDatos {

    static final double UMBRAL_Z = 3.5;
    static final double DESVIO_MINIMO = 0.25;
    private static final double K_MAD = 0.6745;

    private NLimpiezaDatos() {
    }

    public record SerieLimpia(List<PuntoSerie> serie, List<PuntoSerie> atipicos, boolean corregida) {}

    public static int contarTicketsAtipicos(List<Double> totales) {
        if (totales.size() < 10) {
            return 0;
        }
        double[] logs = totales.stream().filter(t -> t > 0).mapToDouble(Math::log).toArray();
        double[] z = puntajesZRobustos(logs);
        int cuenta = 0;
        for (double v : z) {
            if (Math.abs(v) > UMBRAL_Z) {
                cuenta++;
            }
        }
        return cuenta;
    }

    public static SerieLimpia limpiarSerie(List<PuntoSerie> serie, int periodoEstacional) {
        int n = serie.size();
        if (n < 6) {
            return new SerieLimpia(serie, List.of(), false);
        }
        double[] y = serie.stream().mapToDouble(PuntoSerie::valor).toArray();
        int k = periodoEstacional >= 52 ? 3 : 2;

        double[] tendencia = new double[n];
        for (int t = 0; t < n; t++) {
            tendencia[t] = mediana(Arrays.copyOfRange(y, Math.max(0, t - k), Math.min(n, t + k + 1)));
        }
        boolean conEstacionalidad = n >= 2 * periodoEstacional;
        double[] estacional = new double[n];
        if (conEstacionalidad) {
            for (int p = 0; p < periodoEstacional; p++) {
                List<Double> valores = new ArrayList<>();
                for (int t = p; t < n; t += periodoEstacional) {
                    valores.add(y[t] - tendencia[t]);
                }
                double med = mediana(valores.stream().mapToDouble(Double::doubleValue).toArray());
                for (int t = p; t < n; t += periodoEstacional) {
                    estacional[t] = med;
                }
            }
        }
        double[] residuo = new double[n];
        for (int t = 0; t < n; t++) {
            residuo[t] = y[t] - tendencia[t] - estacional[t];
        }
        double[] z = puntajesZRobustos(residuo);

        List<PuntoSerie> limpia = new ArrayList<>();
        List<PuntoSerie> atipicos = new ArrayList<>();
        for (int t = 0; t < n; t++) {
            PuntoSerie p = serie.get(t);
            double esperado = Math.max(1, Math.abs(tendencia[t] + estacional[t]));
            if (Math.abs(z[t]) > UMBRAL_Z && Math.abs(residuo[t]) > DESVIO_MINIMO * esperado) {
                atipicos.add(p);
                limpia.add(conEstacionalidad
                        ? new PuntoSerie(p.inicio(), Math.max(0, tendencia[t] + estacional[t]))
                        : p);
            } else {
                limpia.add(p);
            }
        }
        return new SerieLimpia(limpia, atipicos, conEstacionalidad && !atipicos.isEmpty());
    }

    static double[] puntajesZRobustos(double[] x) {
        double[] z = new double[x.length];
        if (x.length == 0) {
            return z;
        }
        double med = mediana(x);
        double[] desvios = new double[x.length];
        for (int i = 0; i < x.length; i++) {
            desvios[i] = Math.abs(x[i] - med);
        }
        double mad = mediana(desvios);
        if (mad == 0) {
            double meanAD = Arrays.stream(desvios).average().orElse(0);
            if (meanAD == 0) {
                return z;
            }
            mad = K_MAD * 1.253314 * meanAD;
        }
        for (int i = 0; i < x.length; i++) {
            z[i] = K_MAD * (x[i] - med) / mad;
        }
        return z;
    }

    static double mediana(double[] valores) {
        if (valores.length == 0) {
            return 0;
        }
        double[] v = valores.clone();
        Arrays.sort(v);
        int m = v.length / 2;
        return v.length % 2 == 1 ? v[m] : (v[m - 1] + v[m]) / 2.0;
    }
}
