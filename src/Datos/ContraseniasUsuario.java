package Datos;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

final class ContraseniasUsuario {
    private static final String PREFIJO = "$ampadmin-pbkdf2-sha256-v1$";
    private static final int ITERACIONES = 600_000;
    private static final SecureRandom AZAR = new SecureRandom();

    private ContraseniasUsuario() {}

    static boolean esLegada(String valor) {
        return valor != null && !valor.startsWith("$") && !valor.startsWith("{");
    }

    static String proteger(String clave) throws GeneralSecurityException {
        byte[] sal = new byte[16];
        AZAR.nextBytes(sal);
        var codificador = Base64.getEncoder();
        return PREFIJO + codificador.encodeToString(sal) + "$"
                + codificador.encodeToString(derivar(clave, sal));
    }

    static boolean coincide(String clave, String valor) throws GeneralSecurityException {
        if (esLegada(valor)) {
            return MessageDigest.isEqual(clave.getBytes(StandardCharsets.UTF_8),
                    valor.getBytes(StandardCharsets.UTF_8));
        }
        if (valor == null || !valor.startsWith(PREFIJO) || valor.length() != 96) {
            return false;
        }
        String[] partes = valor.substring(PREFIJO.length()).split("\\$", -1);
        if (partes.length != 2) {
            return false;
        }
        try {
            var decodificador = Base64.getDecoder();
            byte[] sal = decodificador.decode(partes[0]);
            byte[] esperado = decodificador.decode(partes[1]);
            var codificador = Base64.getEncoder();
            return sal.length == 16 && esperado.length == 32
                    && codificador.encodeToString(sal).equals(partes[0])
                    && codificador.encodeToString(esperado).equals(partes[1])
                    && MessageDigest.isEqual(esperado, derivar(clave, sal));
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    private static byte[] derivar(String clave, byte[] sal) throws GeneralSecurityException {
        char[] caracteres = clave.toCharArray();
        PBEKeySpec especificacion = new PBEKeySpec(caracteres, sal, ITERACIONES, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(especificacion).getEncoded();
        } finally {
            especificacion.clearPassword();
            Arrays.fill(caracteres, '\0');
        }
    }
}
