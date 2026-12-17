package Negocio;

import Conexiones.SqlConection;
import Datos.DRol;
import Datos.DUsuario;
import Modelos.Usuario;
import java.util.List;
import Modelos.Rol;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Set;
import java.sql.Connection;
import java.sql.SQLException;

public class NUsuario {

    private DUsuario datos = new DUsuario();

    private NAccesosRol nAccesos = new NAccesosRol();
    
    public static final String MSG_GERENTE_PROTEGIDO
            = "El rol Gerente es el de mayor jerarquía del sistema y quitárselo a un usuario "
            + "es una operación crítica.\n\n"
            + "Por seguridad no se puede hacer desde Configuración. Se recomienda conversarlo con el "
            + "equipo y gestionarlo como un cambio formal, con aprobación, antes de modificarlo.";

    /** Regla crítica rota: la pantalla la muestra con un cartel propio. */
    public static class OperacionCriticaException extends IllegalArgumentException {

        public OperacionCriticaException(String mensaje) {
            super(mensaje);
        }
    }

    public Usuario login(String usuario, String contrasenia) throws Exception {

        if (usuario == null || usuario.trim().isEmpty()) {
            throw new Exception("Debe ingresar el usuario");
        }

        if (contrasenia == null || contrasenia.trim().isEmpty()) {
            throw new Exception("Debe ingresar la contraseña");
        }

        Usuario u = datos.validarLogin(usuario.trim(), contrasenia.trim());

        if (u == null) {
            throw new Exception("Usuario o contraseña incorrectos");
        }

        return u;
    }

    public List<Usuario> listar(Usuario actor) throws Exception {
        exigirGerencia(actor);
        return datos.listar();
    }

    public Usuario buscarPorId(int id) throws Exception {
        return datos.buscarPorId(id);
    }

    public void registrar(Usuario u, Usuario actor) throws Exception {
        exigirGerencia(actor);
        validar(u, 0);

        if (u.getContrasenia() == null || u.getContrasenia().length() < 4) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 4 caracteres.");
        }

        if (u.getEstado() == null || u.getEstado().trim().isEmpty()) {
            u.setEstado("Activo");
        }

        if (!datos.insertar(u)) {
            throw new Exception("No se pudo registrar el usuario.");
        }
    }

    public void modificar(Usuario u, Usuario actor) throws Exception {
        exigirGerencia(actor);
        if (u.getId() <= 0) {
            throw new IllegalArgumentException("Seleccioná un usuario para modificar.");
        }

        validar(u, u.getId());

        if (u.getContrasenia() != null && u.getContrasenia().length() < 4) {
            throw new IllegalArgumentException("La nueva contraseña debe tener al menos 4 caracteres.");
        }

        if (u.getEstado() == null || u.getEstado().trim().isEmpty()) {
            u.setEstado("Activo");
        }

        Usuario actual = datos.buscarParaAccesos(u.getId());
        if (actual == null) {
            throw new IllegalArgumentException("No se encontró el usuario a modificar.");
        }
        if (actual.getIdRol() == null || actual.getIdRol().getIdRol() != u.getIdRol().getIdRol()) {
            validarCambioRol(actual, u.getIdRol().getIdRol(), actor);
        }
        if (!datos.actualizar(u)) {
            throw new Exception("No se encontró el usuario a modificar.");
        }
    }

    public void eliminar(int id, Usuario actor) throws Exception {
        exigirGerencia(actor);
        if (id <= 0) {
            throw new IllegalArgumentException("Seleccioná un usuario para eliminar.");
        }
        if (id == actor.getId()) {
            throw new IllegalArgumentException("No podés eliminar tu propio usuario.");
        }

        if (!datos.eliminar(id)) {
            throw new Exception("No se encontró el usuario a eliminar.");
        }
    }

    public List<Usuario> buscarUsuariosAccesos(String texto) throws Exception {
        List<Usuario> todos = datos.listarParaAccesos();
        if (texto == null || texto.trim().isEmpty()) {
            return todos;
        }
        String t = texto.trim().toLowerCase();
        List<Usuario> filtrados = new ArrayList<>();
        for (Usuario u : todos) {
            String nombre = (u.getUsuario() == null) ? "" : u.getUsuario().toLowerCase();
            String mail = (u.getMail() == null) ? "" : u.getMail().toLowerCase();
            if (nombre.contains(t) || mail.contains(t)) {
                filtrados.add(u);
            }
        }
        return filtrados;
    }

    /**
     * Usuario con su rol actual (idRol null si no tiene).
     */
    public Usuario buscarParaAccesos(int id) throws Exception {
        return datos.buscarParaAccesos(id);
    }

    /**
     * Cambia el rol de un usuario desde la pantalla Accesos.
     *
     * @throws IllegalArgumentException si se rompe una regla (mensaje listo
     * para JOptionPane)
     */
    public void cambiarRol(int idUsuario, int idNuevoRol, Usuario actor) throws Exception {
        exigirGerencia(actor);
        if (idUsuario <= 0) {
            throw new IllegalArgumentException("Seleccioná un usuario.");
        }
        if (idNuevoRol <= 0) {
            throw new IllegalArgumentException("Seleccioná un rol.");
        }
        Usuario actual = datos.buscarParaAccesos(idUsuario);
        if (actual == null) {
            throw new IllegalArgumentException("No se encontró el usuario seleccionado.");
        }
        Rol rolActual = actual.getIdRol();
        if (rolActual != null && rolActual.getIdRol() == idNuevoRol) {
            throw new IllegalArgumentException("El usuario ya tiene ese rol asignado.");
        }
        validarCambioRol(actual, idNuevoRol, actor);
        if (!datos.actualizarRol(idUsuario, idNuevoRol)) {
            throw new Exception("No se pudo actualizar el rol del usuario.");
        }
    }

    public void guardarRolYAccesos(int idUsuario, int idNuevoRol, Collection<String> permisos,
            boolean reemplazoConfirmado, Usuario actor) throws Exception {
        try (Connection con = new SqlConection().getConexion()) {
            guardarRolYAccesos(con, idUsuario, idNuevoRol, permisos, reemplazoConfirmado, actor);
        }
    }

    void guardarRolYAccesos(Connection con, int idUsuario, int idNuevoRol, Collection<String> permisos,
            boolean reemplazoConfirmado, Usuario actor) throws Exception {
        if (idUsuario <= 0) {
            throw new IllegalArgumentException("Seleccioná un usuario.");
        }
        if (idNuevoRol <= 0) {
            throw new IllegalArgumentException("Seleccioná un rol.");
        }
        exigirActorGerente(actor);
        // Conserva las lecturas de autorización, rol, plantilla y personalización hasta el commit.
        con.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
        con.setAutoCommit(false);
        try {
            exigirGerenciaVigente(actor, datos.buscarParaAccesos(con, actor.getId()));
            Usuario actual = datos.buscarParaAccesos(con, idUsuario);
            if (actual == null || !"Activo".equalsIgnoreCase(actual.getEstado())) {
                throw new IllegalArgumentException("Seleccioná un usuario activo.");
            }
            if (esGerente(actual)) {
                throw new OperacionCriticaException(MSG_GERENTE_PROTEGIDO);
            }
            Rol destino = new DRol().buscarPorId(con, idNuevoRol);
            if (destino == null) {
                throw new IllegalArgumentException("El rol seleccionado ya no existe.");
            }
            boolean cambiaRol = actual.getIdRol() == null || actual.getIdRol().getIdRol() != idNuevoRol;
            boolean destinoGerente = NRol.NOMBRE_GERENTE.equalsIgnoreCase(destino.getNomRol().trim());
            Set<String> seleccion = destinoGerente ? Set.of() : nAccesos.validarPermisosUsuario(permisos);
            Set<String> plantilla = nAccesos.obtenerPorRol(con, idNuevoRol);
            if (cambiaRol) {
                validarCambioRol(actual, actor, plantilla);
                if (!reemplazoConfirmado && nAccesos.tienePermisosPersonalizados(con, idUsuario)) {
                    throw new IllegalArgumentException("Los permisos personalizados requieren confirmación para cambiar de rol.");
                }
            }

            if (cambiaRol && !datos.actualizarRol(con, idUsuario, idNuevoRol)) {
                throw new SQLException("No se pudo actualizar el rol del usuario.");
            }
            if (destinoGerente) {
                nAccesos.restablecerPermisosUsuario(con, idUsuario);
            } else {
                nAccesos.guardarParaUsuario(con, idUsuario, seleccion, plantilla);
            }
            con.commit();
        } catch (Exception ex) {
            try {
                con.rollback();
            } catch (SQLException exRollback) {
                ex.addSuppressed(exRollback);
            }
            throw ex;
        }
    }

    private void validarCambioRol(Usuario actual, int idNuevoRol, Usuario actor) throws Exception {
        validarCambioRol(actual, actor, nAccesos.obtenerPorRol(idNuevoRol));
    }

    private void validarCambioRol(Usuario actual, Usuario actor, Set<String> plantilla) {
        if (actual.getId() == actor.getId()) {
            throw new IllegalArgumentException("No podés cambiar tu propio rol.");
        }
        // Regla 3: no asignar un rol sin permisos cargados (el usuario quedaría bloqueado en el login).
        if (plantilla.isEmpty()) {
            throw new IllegalArgumentException("El rol seleccionado no tiene permisos cargados. "
                    + "Cargalos primero en la sección Roles.");
        }
        // Refuerzo: nunca dejar el sistema sin ningún Gerente activo.
        if (esGerente(actual)) {
            throw new OperacionCriticaException(MSG_GERENTE_PROTEGIDO);
        }
    }

    public void exigirGerencia(Usuario actor) throws Exception {
        exigirActorGerente(actor);
        exigirGerenciaVigente(actor, datos.buscarPorId(actor.getId()));
    }

    private void exigirActorGerente(Usuario actor) {
        if (actor == null || actor.getId() <= 0 || !esGerente(actor)) {
            throw new SecurityException("Esta operación es exclusiva de Gerencia.");
        }
    }

    private void exigirGerenciaVigente(Usuario actor, Usuario vigente) {
        if (!esGerente(vigente) || !"Activo".equalsIgnoreCase(vigente.getEstado())
                || vigente.getIdRol().getIdRol() != actor.getIdRol().getIdRol()) {
            throw new SecurityException("Esta operación es exclusiva de Gerencia.");
        }
    }

    public boolean esGerente(Usuario u) {
        return u != null
                && u.getIdRol() != null
                && u.getIdRol().getNomRol() != null
                && NRol.NOMBRE_GERENTE.equalsIgnoreCase(u.getIdRol().getNomRol().trim());
    }

    private void validar(Usuario u, int idExcluir) throws Exception {
        if (u.getUsuario() == null || u.getUsuario().trim().isEmpty()) {
            throw new IllegalArgumentException("El usuario es obligatorio.");
        }
        if (u.getIdRol() == null) {
            throw new IllegalArgumentException("Seleccioná un rol.");
        }

        u.setUsuario(u.getUsuario().trim());
        if (u.getUsuario().length() > 50) {
            throw new IllegalArgumentException("El usuario no puede superar los 50 caracteres.");
        }

        u.setContrasenia(vacioANull(u.getContrasenia()));
        u.setTelefono(vacioANull(u.getTelefono()));
        u.setDomicilio(vacioANull(u.getDomicilio()));
        u.setMail(vacioANull(u.getMail()));

        if (u.getTelefono() != null && !u.getTelefono().matches("\\+?[0-9 ()-]+")) {
            throw new IllegalArgumentException("El teléfono solo puede contener números, espacios, guiones y paréntesis.");
        }
        if (u.getMail() != null && !u.getMail().matches("^[\\w.+-]+@[\\w-]+\\.[\\w.]+$")) {
            throw new IllegalArgumentException("El mail no tiene un formato válido.");
        }

        if (datos.existeUsuario(u.getUsuario(), idExcluir)) {
            throw new IllegalArgumentException("Ya existe un usuario con ese nombre.");
        }
    }

    private String vacioANull(String s) {
        return (s == null || s.trim().isEmpty()) ? null : s.trim();
    }
}
