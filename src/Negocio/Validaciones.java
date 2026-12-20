package Negocio;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.regex.Pattern;

public final class Validaciones {

    public static final LocalDate FECHA_MINIMA = LocalDate.of(1900, 1, 1);
    public static final int TELEFONO_MIN = 6;
    public static final int TELEFONO_MAX = 15;
    public static final int MAIL_MAX = 100;

    private static final Pattern MAIL = Pattern.compile(
            "^[A-Za-z0-9](?:[A-Za-z0-9._%+-]{0,62}[A-Za-z0-9])?@"
            + "(?:[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?\\.)+[A-Za-z]{2,24}$");
    private static final int[] PESOS_CUIT = {5, 4, 3, 2, 7, 6, 5, 4, 3, 2};

    private Validaciones() {
    }

    public static String texto(String valor, String campo, int minimo, int maximo, boolean obligatorio) {
        String limpio = valor == null ? "" : valor.strip().replaceAll("\\s+", " ");
        if (limpio.isEmpty()) {
            if (obligatorio) {
                throw new IllegalArgumentException("Complet\u00e1 " + articulo(campo) + ".");
            }
            return "";
        }
        if (limpio.chars().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException(capital(campo) + " tiene caracteres no v\u00e1lidos.");
        }
        if (limpio.length() < minimo) {
            throw new IllegalArgumentException(capital(campo) + " debe tener al menos " + minimo + " caracteres.");
        }
        if (limpio.length() > maximo) {
            throw new IllegalArgumentException(capital(campo) + " no puede superar los " + maximo + " caracteres.");
        }
        return limpio;
    }

    public static String nombre(String valor, String campo, int minimo, int maximo, boolean obligatorio) {
        String limpio = texto(valor, campo, minimo, maximo, obligatorio);
        if (!limpio.isEmpty() && limpio.codePoints().noneMatch(Character::isLetter)) {
            throw new IllegalArgumentException(capital(campo) + " debe contener letras.");
        }
        return limpio;
    }

    public static String soloDigitos(String valor) {
        return valor == null ? "" : valor.replaceAll("[\\s.()+-]", "");
    }

    public static boolean cuitValido(String valor) {
        String d = soloDigitos(valor);
        if (!d.matches("[0-9]{11}") || !prefijoCuitValido(d.substring(0, 2))) {
            return false;
        }
        int suma = 0;
        for (int i = 0; i < 10; i++) {
            suma += (d.charAt(i) - '0') * PESOS_CUIT[i];
        }
        int verificador = 11 - suma % 11;
        if (verificador == 11) {
            verificador = 0;
        }
        return verificador != 10 && verificador == d.charAt(10) - '0';
    }

    private static boolean prefijoCuitValido(String prefijo) {
        return switch (prefijo) {
            case "20", "23", "24", "25", "26", "27", "30", "33", "34" -> true;
            default -> false;
        };
    }

    public static boolean cuitDeEmpresa(String cuit) {
        String d = soloDigitos(cuit);
        return d.startsWith("30") || d.startsWith("33") || d.startsWith("34");
    }

    public static String cuit(String valor, String campo) {
        String d = soloDigitos(valor);
        if (d.isEmpty()) {
            throw new IllegalArgumentException("Complet\u00e1 " + articulo(campo) + ".");
        }
        if (!d.matches("[0-9]{11}")) {
            throw new IllegalArgumentException(capital(campo) + " debe tener 11 n\u00fameros.");
        }
        if (!cuitValido(d)) {
            throw new IllegalArgumentException(capital(campo) + " no es v\u00e1lido: revis\u00e1 los n\u00fameros "
                    + "(el \u00faltimo d\u00edgito no coincide o el prefijo no existe).");
        }
        return d;
    }

    public static String cuitSegunTipo(String valor, String campo, String tipoPersona) {
        String d = cuit(valor, campo);
        if ("Empresa".equalsIgnoreCase(tipoPersona) && !cuitDeEmpresa(d)) {
            throw new IllegalArgumentException("El CUIT de una empresa empieza con 30, 33 o 34.");
        }
        if ("Persona".equalsIgnoreCase(tipoPersona) && cuitDeEmpresa(d)) {
            throw new IllegalArgumentException("El CUIL/CUIT de una persona empieza con 20, 23, 24, 25, 26 o 27.");
        }
        return d;
    }

    public static boolean mailValido(String valor) {
        if (valor == null) {
            return false;
        }
        String m = valor.strip();
        return m.length() <= MAIL_MAX && !m.contains("..") && MAIL.matcher(m).matches();
    }

    public static String mail(String valor, boolean obligatorio) {
        String m = valor == null ? "" : valor.strip();
        if (m.isEmpty()) {
            if (obligatorio) {
                throw new IllegalArgumentException("El mail es obligatorio.");
            }
            return "";
        }
        if (m.length() > MAIL_MAX) {
            throw new IllegalArgumentException("El mail no puede superar los " + MAIL_MAX + " caracteres.");
        }
        if (!mailValido(m)) {
            throw new IllegalArgumentException("El mail no es v\u00e1lido. Ejemplo: nombre@dominio.com");
        }
        return m.toLowerCase(java.util.Locale.ROOT);
    }

    public static String telefono(String valor, boolean obligatorio) {
        String original = valor == null ? "" : valor.strip();
        if (original.isEmpty()) {
            if (obligatorio) {
                throw new IllegalArgumentException("El tel\u00e9fono es obligatorio.");
            }
            return "";
        }
        String d = soloDigitos(original);
        if (!d.matches("[0-9]+")) {
            throw new IllegalArgumentException("El tel\u00e9fono solo puede tener n\u00fameros.");
        }
        if (d.length() < TELEFONO_MIN || d.length() > TELEFONO_MAX) {
            throw new IllegalArgumentException("El tel\u00e9fono debe tener entre " + TELEFONO_MIN + " y "
                    + TELEFONO_MAX + " n\u00fameros.");
        }
        return d;
    }

    public static LocalDate fechaPasada(Date fecha, String campo) {
        if (fecha == null) {
            throw new IllegalArgumentException(capital(campo) + " es obligatoria o no es una fecha v\u00e1lida.");
        }
        LocalDate dia = java.time.Instant.ofEpochMilli(fecha.getTime()).atZone(ZoneId.systemDefault()).toLocalDate();
        if (dia.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(capital(campo) + " no puede ser posterior a hoy.");
        }
        if (dia.isBefore(FECHA_MINIMA)) {
            throw new IllegalArgumentException(capital(campo) + " no puede ser anterior a 1900.");
        }
        return dia;
    }

    public static final LocalDate FECHA_MINIMA_REGISTROS = LocalDate.of(2000, 1, 1);

    public static LocalDate fechaDeConsulta(LocalDate dia, String campo) {
        if (dia == null) {
            throw new IllegalArgumentException("Complet\u00e1 " + articulo(campo) + " con formato dd/MM/aaaa.");
        }
        if (dia.isBefore(FECHA_MINIMA_REGISTROS)) {
            throw new IllegalArgumentException(capital(campo) + " no puede ser anterior al 01/01/2000.");
        }
        if (dia.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(capital(campo) + " no puede ser posterior a hoy.");
        }
        return dia;
    }

    public static int entero(String valor, String campo, int minimo, int maximo) {
        String t = valor == null ? "" : valor.strip();
        if (t.isEmpty()) {
            throw new IllegalArgumentException("Complet\u00e1 " + articulo(campo) + ".");
        }
        if (!t.matches("[0-9]{1,10}")) {
            throw new IllegalArgumentException(capital(campo) + " debe ser un n\u00famero entero sin letras ni signos.");
        }
        long n = Long.parseLong(t);
        if (n < minimo || n > maximo) {
            throw new IllegalArgumentException(capital(campo) + " debe estar entre " + minimo + " y " + maximo + ".");
        }
        return (int) n;
    }

    public static BigDecimal importe(String valor, String campo, BigDecimal minimoExclusivo, BigDecimal maximo) {
        String t = valor == null ? "" : valor.strip();
        if (t.isEmpty()) {
            throw new IllegalArgumentException("Complet\u00e1 " + articulo(campo) + ".");
        }
        if (!t.matches("[0-9]{1,13}([.,][0-9]{1,2})?")) {
            throw new IllegalArgumentException(capital(campo)
                    + " debe ser un n\u00famero sin letras, sin separador de miles y con hasta 2 decimales.");
        }
        BigDecimal n = new BigDecimal(t.replace(',', '.'));
        if (n.compareTo(minimoExclusivo) <= 0) {
            throw new IllegalArgumentException(capital(campo) + " debe ser mayor a " + minimoExclusivo.toPlainString() + ".");
        }
        if (n.compareTo(maximo) > 0) {
            throw new IllegalArgumentException(capital(campo) + " no puede superar " + maximo.toPlainString() + ".");
        }
        return n;
    }

    private static String articulo(String campo) {
        return campo == null || campo.isBlank() ? "el campo" : campo.strip();
    }

    private static String capital(String campo) {
        String c = campo == null || campo.isBlank() ? "el campo" : campo.strip();
        return Character.toUpperCase(c.charAt(0)) + c.substring(1);
    }
}
