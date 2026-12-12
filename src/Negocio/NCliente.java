package Negocio;

import Modelos.Cliente;
import Datos.DCliente;
import java.util.List;


public class NCliente {

    private DCliente dcc = new DCliente();

    public void create(Cliente cuenta) throws Exception {

        cuenta.setCuit(normalizarCuit(cuenta.getCuit()));
        dcc.insert(cuenta);

    }

    public Cliente crearDesdeVenta(String cuit, String razonSocial, String domicilio,
            Modelos.CondIVA condicion) throws Exception {
        Cliente cliente = prepararAltaVenta(cuit, razonSocial, domicilio, condicion);
        create(cliente);
        return cliente;
    }

    private static Cliente prepararAltaVenta(String cuit, String razonSocial, String domicilio,
            Modelos.CondIVA condicion) {
        if (cuit == null || cuit.isBlank()) {
            throw new IllegalArgumentException("El CUIT/CUIL es obligatorio.");
        }
        String cuitNormalizado = normalizarCuit(cuit);
        if (razonSocial == null || razonSocial.isBlank()) {
            throw new IllegalArgumentException("La raz\u00f3n social es obligatoria.");
        }
        if (domicilio == null || domicilio.isBlank()) {
            throw new IllegalArgumentException("El domicilio es obligatorio.");
        }
        if (condicion == null || condicion.getIdCondIva() <= 0) {
            throw new IllegalArgumentException("Seleccion\u00e1 la condici\u00f3n IVA.");
        }
        return new Cliente(razonSocial.strip(), "", cuitNormalizado, new java.util.Date(),
                domicilio.strip(), "", "Cliente", "Activo", "", condicion.getIdCondIva());
    }

    public void update(Cliente cuenta) throws Exception {

        if (cuenta.getIdCliente() <= 0) {
            throw new Exception("ID inválido");
        }

        if (cuenta.getfchaIngreso() == null) {
            throw new Exception("La fecha de ingreso es obligatoria");
        }

        cuenta.setCuit(normalizarCuit(cuenta.getCuit()));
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

    /**
     * Busca clientes activos para una venta. Con un CUIT/CUIL completo (11 dígitos) busca ese
     * cliente; si no aparece, o si el CUIT está incompleto, busca por nombre/razón social
     * (todas las palabras, en cualquier orden) y por los dígitos del CUIT que se hayan escrito.
     */
    public List<Cliente> buscar(String cuit, String nombre) throws Exception {
        String digitos = cuit == null ? "" : cuit.replaceAll("[^0-9]", "");
        List<String> palabras = new java.util.ArrayList<>();
        if (nombre != null) {
            for (String palabra : nombre.trim().split("\\s+")) {
                if (!palabra.isBlank()) {
                    palabras.add(palabra);
                }
            }
        }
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

}
