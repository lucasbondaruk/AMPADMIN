/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Negocio;

/**
 *
 * @author Tomas Alvarez
 */
import Datos.DAccesosRol;
import Modelos.Modulos;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Reglas de negocio de los permisos guardados como String separado por comas.
 */
public class NAccesosRol {

    /**
     * Tamaño de AccesosRol.descripcion (varchar(100)).
     */
    public static final int MAX_LONGITUD = 100;

    public static final String MSG_SIN_PERMISOS
            = "Su usuario no tiene un rol o permisos asignados. Contacte al Gerente.";

    private final DAccesosRol dAccesos = new DAccesosRol();
    private final Datos.DAccesosUsuario dAccesosUsuario = new Datos.DAccesosUsuario();

    // ------------------------------------------------------------------ lectura
    public Set<String> obtenerPorRol(int idRol) throws SQLException {
        return normalizar(parsear(dAccesos.obtenerPorRol(idRol)));
    }

    Set<String> obtenerPorRol(Connection con, int idRol) throws SQLException {
        return normalizar(parsear(dAccesos.obtenerPorRol(con, idRol)));
    }

    /**
     * String crudo de accesos del usuario (vía su rol).
     */
    public String obtenerPorUsuario(int idUsuario) throws SQLException {
        String propios = dAccesosUsuario.obtenerPorUsuario(idUsuario);
        if (propios != null) {
            return propios;
        }
        return dAccesos.obtenerPorUsuario(idUsuario);
    }

    /**
     * Validación de ingreso (Login): el usuario debe tener rol y al menos un
     * permiso válido. Acepta int o Integer en 'idRol' (autoboxing), así que
     * sirve con cualquier Usuario.getIdRol().
     *
     * @return el String de accesos del usuario
     * @throws IllegalStateException con el mensaje listo para mostrar si no
     * puede ingresar
     */
    public String accesosParaIngreso(Integer idRol, int idUsuario) throws SQLException {
        if (idRol == null || idRol <= 0) {
            throw new IllegalStateException(MSG_SIN_PERMISOS);
        }
        String accesos = dAccesos.obtenerPorUsuario(idUsuario);
        if (normalizar(parsear(accesos)).isEmpty()) {
            throw new IllegalStateException(MSG_SIN_PERMISOS);
        }
        return accesos;
    }

    public boolean tienePermisosPersonalizados(int idUsuario) throws SQLException {
        return dAccesosUsuario.tienePersonalizados(idUsuario);
    }

    public int contarUsuariosPersonalizadosEnRol(int idRol) throws SQLException {
        return dAccesosUsuario.contarPersonalizadosPorRol(idRol);
    }

    public void guardarParaUsuario(int idUsuario, int idRolUsuario, Collection<String> codigosTildados) throws SQLException {
        Set<String> codigos = validarPermisosUsuario(codigosTildados);
        if (codigos.equals(obtenerPorRol(idRolUsuario))) {
            dAccesosUsuario.eliminarPorUsuario(idUsuario);
        } else {
            dAccesosUsuario.guardar(idUsuario, armar(codigos));
        }
    }

    Set<String> validarPermisosUsuario(Collection<String> codigosTildados) {
        Set<String> codigos = normalizar(codigosTildados);
        if (codigos.isEmpty()) {
            throw new IllegalArgumentException("El usuario debe tener al menos un permiso seleccionado.");
        }
        String accesos = armar(codigos);
        if (accesos.length() > MAX_LONGITUD) {
            throw new IllegalArgumentException("Los permisos superan el máximo de " + MAX_LONGITUD
                    + " caracteres de la base de datos (" + accesos.length() + ").");
        }

        return codigos;
    }

    void guardarParaUsuario(Connection con, int idUsuario, Set<String> codigos, Set<String> plantilla)
            throws SQLException {
        if (codigos.equals(plantilla)) {
            dAccesosUsuario.eliminarPorUsuario(con, idUsuario);
        } else {
            dAccesosUsuario.guardar(con, idUsuario, armar(codigos));
        }
    }

    boolean tienePermisosPersonalizados(Connection con, int idUsuario) throws SQLException {
        return dAccesosUsuario.tienePersonalizados(con, idUsuario);
    }

    void restablecerPermisosUsuario(Connection con, int idUsuario) throws SQLException {
        dAccesosUsuario.eliminarPorUsuario(con, idUsuario);
    }

    public void restablecerPermisosUsuario(int idUsuario) throws SQLException {
        dAccesosUsuario.eliminarPorUsuario(idUsuario);
    }

    // ---------------------------------------------------------------- escritura
    /**
     * Valida y guarda los permisos de un rol.
     *
     * @throws IllegalArgumentException si se rompe una regla (mensaje listo
     * para mostrar)
     */
    public void guardar(int idRol, Collection<String> codigosTildados, int idRolLogueado) throws SQLException {
        Set<String> codigos = normalizar(codigosTildados);

        if (codigos.isEmpty()) {
            throw new IllegalArgumentException("El rol debe tener al menos un permiso seleccionado.");
        }
        if (idRol == idRolLogueado && !codigos.contains(Modulos.ADMINISTRACION)) {
            throw new IllegalArgumentException("No podés quitarte el acceso a Administración "
                    + "(Roles y Accesos) de tu propio rol: el sistema quedaría bloqueado.");
        }
        String accesos = armar(codigos);
        if (accesos.length() > MAX_LONGITUD) {
            throw new IllegalArgumentException("Los permisos superan el máximo de " + MAX_LONGITUD
                    + " caracteres de la base de datos (" + accesos.length() + ").");
        }
        dAccesos.guardar(idRol, accesos);
    }

    // ----------------------------------------------------------------- utilidades
    /**
     * Deja solo códigos válidos, agrega el padre de cada hijo y ordena como
     * Modulos.TODOS.
     */
    public static Set<String> normalizar(Collection<String> codigos) {
        Set<String> ordenado = new LinkedHashSet<>();
        if (codigos == null) {
            return ordenado;
        }
        Set<String> conPadres = new HashSet<>();
        for (String c : codigos) {
            if (c != null && Modulos.TODOS.contains(c)) {
                conPadres.add(c);
                String padre = Modulos.PADRE_DE.get(c);
                if (padre != null) {
                    conPadres.add(padre);
                }
            }
        }
        for (String c : Modulos.TODOS) {
            if (conPadres.contains(c)) {
                ordenado.add(c);
            }
        }
        return ordenado;
    }

    /**
     * ["INF","VEN"] -> "INF,VEN"
     */
    public static String armar(Collection<String> codigos) {
        return String.join(",", codigos);
    }

    /**
     * "INF, VEN" -> {"INF","VEN"} (tolera espacios, vacíos y null).
     */
    public static Set<String> parsear(String accesos) {
        Set<String> set = new LinkedHashSet<>();
        if (accesos != null) {
            for (String parte : accesos.split(",")) {
                String codigo = parte.trim();
                if (!codigo.isEmpty()) {
                    set.add(codigo);
                }
            }
        }
        return set;
    }

    /**
     * Compara por código COMPLETO (no con String.contains): "CAJ" no debe dar
     * verdadero porque exista "CAJC".
     */
    public boolean usuarioTienePermiso(int idUsuario, String codigo) throws SQLException {
        return idUsuario > 0 && tienePermiso(obtenerPorUsuario(idUsuario), codigo);
    }

    public static boolean tienePermiso(String accesos, String codigo) {
        return parsear(accesos).contains(codigo);
    }

    /**
     * Verdadero si tiene AL MENOS UNO de los códigos (para botones que agrupan
     * módulos).
     */
    public static boolean tienePermisoAlguno(String accesos, String... codigos) {
        Set<String> permisos = parsear(accesos);
        for (String codigo : codigos) {
            if (permisos.contains(codigo)) {
                return true;
            }
        }
        return false;
    }
}
