package Negocio;

import Datos.DProveedor;
import Modelos.Proveedor;
import java.util.ArrayList;

public class NProveedor {

    private DProveedor dp = new DProveedor();

    public void create(Proveedor proveedor) throws Exception {
        validar(proveedor);
        if (dp.existeCuit(proveedor.getCuit())) {
            throw new IllegalArgumentException("El CUIT/CUIL ya est\u00e1 registrado");
        }
        if (proveedor.getEstado() == null || proveedor.getEstado().trim().isEmpty()) {
            proveedor.setEstado("Activo");
        }
        dp.insert(proveedor);
    }

    public static void validar(Proveedor p) {
        if (p == null) {
            throw new IllegalArgumentException("No hay datos del proveedor.");
        }
        p.setNombre(Validaciones.nombre(p.getNombre(), "la raz\u00f3n social o nombre", 2, 100, true));
        p.setCuit(Validaciones.cuit(p.getCuit(), "el CUIT/CUIL"));
        p.setTelefono(Validaciones.telefono(p.getTelefono(), false));
        p.setMail(Validaciones.mail(p.getMail(), false));
        p.setDomicilio(Validaciones.texto(p.getDomicilio(), "la direcci\u00f3n", 3, 200, false));
        p.setRubro(Validaciones.nombre(p.getRubro(), "el rubro", 2, 100, false));
    }

    public ArrayList<Proveedor> listar() throws Exception {
        return dp.listar();
    }
    
    public ArrayList<Proveedor> buscarPorNombre(String nombre) throws Exception {

        if (nombre == null) {
            nombre = "";
        }

        return dp.buscarPorNombre(nombre.trim());
    }
    
    public ArrayList<Proveedor> buscar(String nombre, String rubro, String estado) throws Exception {

        if (nombre == null) {
            nombre = "";
        }

        if (rubro == null) {
            rubro = "";
        }

        if (estado == null || estado.trim().isEmpty()) {
            estado = "Todos";
        }

        return dp.buscar(
                nombre.trim(),
                rubro.trim(),
                estado.trim()
        );
    }
    
    public void update(Proveedor proveedor) throws Exception {
        if (proveedor == null || proveedor.getIdProveedor() <= 0) {
            throw new IllegalArgumentException("Proveedor inv\u00e1lido");
        }
        validar(proveedor);
        if (dp.existeCuitEnOtroProveedor(proveedor.getCuit(), proveedor.getIdProveedor())) {
            throw new IllegalArgumentException("El CUIT/CUIL ya pertenece a otro proveedor");
        }
        dp.update(proveedor);
    }

    public void desactivar(Proveedor proveedor) throws Exception {

        if (proveedor == null) {
            throw new Exception("Debe seleccionar un proveedor");
        }

        if (proveedor.getIdProveedor() <= 0) {
            throw new Exception("Proveedor inválido");
        }

        if ("Inactivo".equalsIgnoreCase(proveedor.getEstado())) {
            throw new Exception("El proveedor ya se encuentra inactivo");
        }

        dp.desactivar(proveedor.getIdProveedor());
    }

    public void reactivar(int id, Modelos.Usuario actor) throws java.sql.SQLException {
        if (actor == null || !"Activo".equalsIgnoreCase(actor.getEstado())
                || !new NAccesosRol().usuarioTienePermiso(actor.getId(), Modelos.Modulos.PROVEEDORES)) {
            throw new SecurityException("Tu usuario no tiene permiso para gestionar proveedores.");
        }
        if (id <= 0 || !dp.reactivar(id)) {
            throw new IllegalArgumentException("El proveedor ya está activo o no es un proveedor inactivo.");
        }
    }
    
}
