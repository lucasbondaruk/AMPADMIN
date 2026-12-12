package Negocio;

import Datos.DUsuario;
import Modelos.Usuario;
import java.util.List;
import Modelos.Rol;
import java.util.ArrayList;

public class NUsuario {

    private DUsuario datos = new DUsuario();

    private NAccesosRol nAccesos = new NAccesosRol();
    
    public static final String MSG_GERENTE_PROTEGIDO
            = "El rol Gerente es el de mayor jerarquía del sistema y quitárselo a un usuario "
            + "es una operación crítica.\n\n"
            + "Por seguridad no se puede hacer desde Accesos. Se recomienda conversarlo con el "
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

    public List<Usuario> listar() throws Exception {
        return datos.listar();
    }

    public Usuario buscarPorId(int id) throws Exception {
        return datos.buscarPorId(id);
    }

    public void registrar(Usuario u) throws Exception {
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

    public void modificar(Usuario u) throws Exception {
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

        if (!datos.actualizar(u)) {
            throw new Exception("No se encontró el usuario a modificar.");
        }
    }

    public void eliminar(int id, int idUsuarioLogueado) throws Exception {
        if (id <= 0) {
            throw new IllegalArgumentException("Seleccioná un usuario para eliminar.");
        }
        if (id == idUsuarioLogueado) {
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
    public void cambiarRol(int idUsuario, int idNuevoRol, int idUsuarioLogueado) throws Exception {
        if (idUsuario <= 0) {
            throw new IllegalArgumentException("Seleccioná un usuario.");
        }
        if (idNuevoRol <= 0) {
            throw new IllegalArgumentException("Seleccioná un rol.");
        }
        // Regla 2: el Gerente no puede cambiarse el rol a sí mismo.
        if (idUsuario == idUsuarioLogueado) {
            throw new IllegalArgumentException("No podés cambiar tu propio rol desde Accesos.");
        }
        Usuario actual = datos.buscarParaAccesos(idUsuario);
        if (actual == null) {
            throw new IllegalArgumentException("No se encontró el usuario seleccionado.");
        }
        Rol rolActual = actual.getIdRol();
        if (rolActual != null && rolActual.getIdRol() == idNuevoRol) {
            throw new IllegalArgumentException("El usuario ya tiene ese rol asignado.");
        }
        // Regla 3: no asignar un rol sin permisos cargados (el usuario quedaría bloqueado en el login).
        if (nAccesos.obtenerPorRol(idNuevoRol).isEmpty()) {
            throw new IllegalArgumentException("El rol seleccionado no tiene permisos cargados. "
                    + "Cargalos primero en la sección Roles.");
        }
        // Refuerzo: nunca dejar el sistema sin ningún Gerente activo.
        if (esGerente(actual)) {
            throw new OperacionCriticaException(MSG_GERENTE_PROTEGIDO);
        }
        if (!datos.actualizarRol(idUsuario, idNuevoRol)) {
            throw new Exception("No se pudo actualizar el rol del usuario.");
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
