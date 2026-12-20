package Negocio;

import Datos.DNegocio;
import Modelos.MNegocio;
import java.sql.SQLException;

public class NNegocio {

    private static MNegocio negocioActual;
    private final DNegocio datos = new DNegocio();

    public void guardar(MNegocio n, Modelos.Usuario actor) throws Exception {
        new NUsuario().exigirGerencia(actor);
        validar(n);
        n.setIdNegocio(1);
        datos.guardar(n);
        negocioActual = n;
    }

    public static MNegocio getNegocioActual() {
        if (negocioActual == null) {
            try {
                negocioActual = new DNegocio().obtener();
            } catch (SQLException e) {
                System.out.println("Error al cargar el negocio: " + e.getMessage());
            }
        }
        return negocioActual;
    }

    public static boolean hayNegocioCargado() {
        return negocioActual != null;
    }

    public MNegocio obtenerParaComprobante() throws SQLException {
        MNegocio negocio = datos.obtener();
        if (negocio == null || incompleto(negocio.getNombreNegocio()) || incompleto(negocio.getDomicilioNegocio())
                || incompleto(negocio.getProvinciaNegocio()) || incompleto(negocio.getTelefonoNegocio())) {
            throw new IllegalStateException("Completá los datos reales del comercio en Configuración > Mi negocio.");
        }
        return negocio;
    }

    private static boolean incompleto(String valor) {
        return valor == null || valor.isBlank();
    }

    private void validar(MNegocio n) {
        n.setNombreNegocio(Validaciones.nombre(n.getNombreNegocio(), "el nombre del negocio", 2, 100, true));
        n.setDomicilioNegocio(Validaciones.texto(n.getDomicilioNegocio(), "el domicilio", 3, 150, true));
        n.setProvinciaNegocio(Validaciones.nombre(n.getProvinciaNegocio(), "la provincia", 3, 50, true));
        n.setTelefonoNegocio(Validaciones.telefono(n.getTelefonoNegocio(), true));
    }

}
