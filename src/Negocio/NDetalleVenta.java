package Negocio;

import Datos.DDetalleVenta;
import Modelos.DetalleVenta;
import java.util.ArrayList;
import java.util.List;

public class NDetalleVenta {

    private DDetalleVenta dDetalleVenta = new DDetalleVenta();

    public boolean insertar(DetalleVenta dv) throws Exception {
        
        dv.setImporte(dv.getCantidad() * dv.getPrecioUnitario());
        return dDetalleVenta.insertar(dv);
    }

    /**
     * Igual que listarPorVenta, pero si falla la consulta lanza la excepción
     * en vez de devolver una lista vacía (para no generar comprobantes incompletos).
     */
    public List<DetalleVenta> listarPorVentaOFallar(int idVenta) throws Exception {
        return new DDetalleVenta().listarPorVenta(idVenta);
    }

    public List<DetalleVenta> listarPorVenta(int idVenta) {

        DDetalleVenta dDetalle = new DDetalleVenta();

        try {
            return dDetalle.listarPorVenta(idVenta);
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
}
