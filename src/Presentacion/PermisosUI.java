package Presentacion;

import Negocio.NAccesosRol;
import javax.swing.AbstractButton;

public final class PermisosUI {

    private PermisosUI() {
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
