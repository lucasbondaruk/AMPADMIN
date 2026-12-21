package Negocio;

import Modelos.Cliente;
import Datos.DCliente;
import java.util.List;

public class NCliente {

    private DCliente dcc = new DCliente();

    public void create(Cliente cuenta) throws Exception {
        validar(cuenta, true);
        dcc.insert(cuenta);
    }

    public static void validar(Cliente c, boolean completo) {
        if (c == null) {
            throw new IllegalArgumentException("No hay datos del cliente.");
        }
        c.setRazonSocial(Validaciones.nombre(c.getRazonSocial(), "la raz\u00f3n social", 2, 150, true));
        String tipo = c.getTipoPersona();
        if (tipo == null || tipo.isBlank()) {
            c.setCuit(Validaciones.cuit(c.getCuit(), "el CUIT/CUIL"));
            c.setTipoPersona(Validaciones.cuitDeEmpresa(c.getCuit()) ? "Empresa" : "Persona");
        } else {
            c.setCuit(Validaciones.cuitSegunTipo(c.getCuit(), "el CUIT/CUIL", tipo));
        }
        c.setDomicilio(Validaciones.texto(c.getDomicilio(), "el domicilio", 3, 200, true));
        c.setTelefono(Validaciones.telefono(c.getTelefono(), completo));
        c.setMail(Validaciones.mail(c.getMail(), completo));
        if (c.getfchaIngreso() == null && !completo) {
            c.setfchaIngreso(new java.util.Date());
        }
        Validaciones.fechaPasada(c.getfchaIngreso(), "la fecha de ingreso");
        if (c.getIdCondIva() <= 0) {
            throw new IllegalArgumentException("Seleccion\u00e1 la condici\u00f3n IVA.");
        }
    }

    public Cliente crearDesdeVenta(String cuit, String razonSocial, String domicilio,
            Modelos.CondIVA condicion) throws Exception {
        Cliente cliente = prepararAltaVenta(cuit, razonSocial, domicilio, condicion);
        validar(cliente, false);
        dcc.insert(cliente);
        return cliente;
    }

    private static Cliente prepararAltaVenta(String cuit, String razonSocial, String domicilio,
            Modelos.CondIVA condicion) {
        if (condicion == null || condicion.getIdCondIva() <= 0) {
            throw new IllegalArgumentException("Seleccion\u00e1 la condici\u00f3n IVA.");
        }
        return new Cliente(razonSocial, "", cuit, new java.util.Date(),
                domicilio, "", "Cliente", "Activo", "", condicion.getIdCondIva());
    }

    public void update(Cliente cuenta) throws Exception {

        if (cuenta.getIdCliente() <= 0) {
            throw new Exception("ID inválido");
        }

        validar(cuenta, true);
        dcc.update(cuenta);
    }

    public void delete(int id) throws Exception {

        if (id <= 0) {
            throw new Exception("ID inválido");
        }

        dcc.delete(id);
    }

    public Cliente select(String cuit) throws Exception {

        return dcc.select(normalizarCuit(cuit));
    }

    public List<Cliente> buscar(String cuit, String nombre) throws Exception {
        String digitos = cuit == null ? "" : cuit.replaceAll("[^0-9]", "");
        List<String> palabras = Utilidades.Busqueda.palabras(nombre);
        if (digitos.isEmpty() && palabras.isEmpty()) {
            throw new IllegalArgumentException("Ingres\u00e1 el CUIT/CUIL o el nombre / raz\u00f3n social del cliente.");
        }
        if (digitos.length() == 11) {
            Cliente exacto = dcc.select(digitos);
            if (exacto != null) {
                return List.of(exacto);
            }
            if (palabras.isEmpty()) {
                return List.of();
            }
            digitos = "";
        }
        return dcc.buscar(palabras, digitos);
    }

    public static boolean coincideCuit(Cliente cliente, String cuit) {
        try {
            return cliente != null && normalizarCuit(cliente.getCuit()).equals(normalizarCuit(cuit));
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    static String normalizarCuit(String cuit) {
        if (cuit != null) {
            String digitos = cuit.replaceAll("[ .-]", "");
            if (digitos.matches("[0-9]{11}")) {
                return digitos;
            }
        }
        throw new IllegalArgumentException("CUIT/CUIL inv\u00e1lido. Ingrese 11 d\u00edgitos.");
    }

    public List<Cliente> listar() {
        return dcc.listar();
    }

    public List<Cliente> listarCuentasCorrientes() throws java.sql.SQLException {
        return dcc.listarCuentasCorrientes();
    }

    public void reactivarCuentaCorriente(int id, Modelos.Usuario actor) throws java.sql.SQLException {
        if (actor == null || !"Activo".equalsIgnoreCase(actor.getEstado())
                || !new NAccesosRol().usuarioTienePermiso(actor.getId(), Modelos.Modulos.ADMIN_CLIENTES)) {
            throw new SecurityException("Tu usuario no tiene permiso para gestionar clientes.");
        }
        if (id <= 0 || !dcc.reactivarCuentaCorriente(id)) {
            throw new IllegalArgumentException("La cuenta ya está activa o no es una cuenta corriente inactiva.");
        }
    }

}
