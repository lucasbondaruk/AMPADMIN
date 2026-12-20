package Presentacion;

import Negocio.NAccesosRol;
import javax.swing.AbstractButton;

public final class PermisosUI {

    private PermisosUI() {
    }

    public static boolean usuarioPuede(Modelos.Usuario usuario, String codigoModulo) {
        if (usuario == null || usuario.getId() <= 0 || !"Activo".equalsIgnoreCase(usuario.getEstado())) {
            return false;
        }
        try {
            return new NAccesosRol().usuarioTienePermiso(usuario.getId(), codigoModulo);
        } catch (java.sql.SQLException ex) {
            return false;
        }
    }

    public static void aplicar(String accesos, AbstractButton boton, String codigoModulo) {
        aplicarAlguno(accesos, boton, codigoModulo);
    }

    public static void aplicarAlguno(String accesos, AbstractButton boton, String... codigosModulo) {
        if (!NAccesosRol.tienePermisoAlguno(accesos, codigosModulo)) {
            boton.setVisible(false);
            boton.setEnabled(false);
        }
    }
}
