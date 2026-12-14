package Conexiones;

import java.io.IOException;

public interface ServicioIA {

    /** Error con un mensaje controlado que se puede mostrar en el informe. */
    final class Fallo extends IOException {
        Fallo(String mensaje) {
            super(mensaje);
        }
    }

    String completar(String instrucciones, String mensaje) throws IOException, InterruptedException;

    default String completar(String instrucciones, String mensaje, java.util.Map<String, Object> esquemaJson)
            throws IOException, InterruptedException {
        return completar(instrucciones, mensaje);
    }

    /** Nombre legible para mostrar en pantalla y en el PDF. */
    String descripcion();
}
