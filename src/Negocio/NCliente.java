package Negocio;

import Modelos.Cliente;
import Datos.DCliente;
import java.util.List;


public class NCliente {

    private DCliente dcc = new DCliente();

    public void create(Cliente cuenta) throws Exception {

        String cuit = cuenta.getCuit().replaceAll("[^0-9]", "");

        if (dcc.existeCuit(cuit)) {
            throw new Exception("El CUIT/CUIL ya está registrado");
        }

        dcc.insert(cuenta);

    }

    public void update(Cliente cuenta) throws Exception {

        if (cuenta.getIdCliente() <= 0) {
            throw new Exception("ID inválido");
        }

        if (cuenta.getfchaIngreso() == null) {
            throw new Exception("La fecha de ingreso es obligatoria");
        }

        if (dcc.existeCuitEnOtroCliente(cuenta.getCuit(), cuenta.getIdCliente())) {
            throw new Exception("El CUIT/CUIL ya está registrado en otra cuenta");
        }

        dcc.update(cuenta);
    }

    public void delete(int id) throws Exception {

        if (id <= 0) {
            throw new Exception("ID inválido");
        }

        dcc.delete(id);
    }

    public Cliente select(String cuit) throws Exception {

        if (!cuit.matches("\\d+")) {
            throw new IllegalArgumentException("CUIT/CUIL inválido");
        }

        return dcc.select(cuit);
    }

    public List<Cliente> listar() {
        return dcc.listar();
    }

}
