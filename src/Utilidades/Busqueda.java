package Utilidades;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class Busqueda {

    public static final String COLACION = "Latin1_General_CI_AI";

    private Busqueda() {
    }

    public static String normalizar(String texto) {
        if (texto == null || texto.isBlank()) {
            return "";
        }
        String sinMarcas = Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
        return sinMarcas.toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{Nd}]+", " ").trim();
    }

    public static List<String> palabras(String consulta) {
        List<String> lista = new ArrayList<>();
        for (String palabra : normalizar(consulta).split(" ")) {
            if (!palabra.isEmpty() && !lista.contains(palabra)) {
                lista.add(palabra);
            }
        }
        return lista;
    }

    public static boolean coincide(String consulta, Object... campos) {
        List<String> buscadas = palabras(consulta);
        if (buscadas.isEmpty()) {
            return true;
        }
        StringBuilder texto = new StringBuilder();
        for (Object campo : campos) {
            if (campo != null) {
                texto.append(' ').append(normalizar(campo.toString()));
            }
        }
        String donde = texto.toString();
        for (String palabra : buscadas) {
            if (!donde.contains(palabra)) {
                return false;
            }
        }
        return true;
    }

    public static String soloDigitos(String texto) {
        return texto == null ? "" : texto.replaceAll("[^0-9]", "");
    }

    public static boolean coincideDigitos(String consulta, String valor) {
        String buscados = soloDigitos(consulta);
        return buscados.isEmpty() || soloDigitos(valor).contains(buscados);
    }

    public static String patronLike(String palabra) {
        String escapada = palabra.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_").replace("[", "\\[");
        return "%" + escapada + "%";
    }

    public static String columnaLike(String columna) {
        return columna + " COLLATE " + COLACION + " LIKE ? ESCAPE '\\'";
    }
}
