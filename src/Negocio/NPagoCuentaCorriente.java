package Negocio;

import Datos.DPagoCuentaCorriente;
import Datos.DProducto;
import Modelos.Cliente;
import Modelos.CobroCuentaCorriente;
import Modelos.DetalleVenta;
import Modelos.Producto;
import Modelos.Venta;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Reglas de negocio del cobro de cuentas corrientes.
 *
 * Intereses (como se financia con tarjeta en Argentina): sistema francés, cuota fija.
 *   tasa mensual i = TNA / 12
 *   cuota = monto * i / (1 - (1 + i)^-n)
 *   intereses = cuota * n - monto
 * En 1 cuota no hay interés.
 */
public class NPagoCuentaCorriente {

    /** Tasa Nominal Anual usada para financiar en cuotas. Ajustala a la que cobre el negocio. */
    public static final double TNA_FINANCIACION = 0.60;
    public static final int CUOTAS_MAXIMAS = 12;

    private final DPagoCuentaCorriente datos = new DPagoCuentaCorriente();
    private final DProducto dProducto = new DProducto();
    private final NDetalleVenta nDetalle = new NDetalleVenta();

    /** Cliente encontrado + descripción de su condición frente al IVA. */
    public static final class ClienteCC {

        public final Cliente cliente;
        public final String condicionIva;

        public ClienteCC(Cliente cliente, String condicionIva) {
            this.cliente = cliente;
            this.condicionIva = condicionIva == null ? "" : condicionIva;
        }

        @Override
        public String toString() {
            return cliente.getRazonSocial() + "  —  " + cliente.getCuit();
        }
    }

    /** Una línea de producto de una venta, lista para mostrar. */
    public static final class LineaProducto {

        public final String producto;
        public final int cantidad;
        public final double precioUnitario;
        public final double descuento;   // descuento total de la línea
        public final double importe;     // con descuento

        LineaProducto(String producto, int cantidad, double precioUnitario, double descuento, double importe) {
            this.producto = producto;
            this.cantidad = cantidad;
            this.precioUnitario = precioUnitario;
            this.descuento = descuento;
            this.importe = importe;
        }
    }

    /** Una venta pendiente con sus productos. */
    public static final class VentaPendiente {

        public final Venta venta;
        public final List<LineaProducto> productos;
        public final double descuento;

        VentaPendiente(Venta venta, List<LineaProducto> productos, double descuento) {
            this.venta = venta;
            this.productos = productos;
            this.descuento = descuento;
        }

        public int cantidadProductos() {
            int n = 0;
            for (LineaProducto l : productos) {
                n += l.cantidad;
            }
            return n;
        }
    }

    /** Resultado del cálculo del pago. */
    public static final class Calculo {

        public final double base;        // subtotal (+ descuentos si no se aplican)
        public final int cuotas;
        public final double tasaMensual;
        public final double intereses;
        public final double valorCuota;
        public final double total;

        Calculo(double base, int cuotas, double tasaMensual, double intereses, double valorCuota, double total) {
            this.base = base;
            this.cuotas = cuotas;
            this.tasaMensual = tasaMensual;
            this.intereses = intereses;
            this.valorCuota = valorCuota;
            this.total = total;
        }

        /** Porcentaje de recargo total sobre el monto. */
        public double recargo() {
            return base <= 0 ? 0 : intereses / base;
        }
    }

    public List<ClienteCC> buscar(String razonSocial, String cuit) throws Exception {
        List<ClienteCC> out = new ArrayList<>();
        for (Object[] f : datos.buscarClientes(razonSocial, cuit)) {
            out.add(new ClienteCC((Cliente) f[0], (String) f[1]));
        }
        return out;
    }

    public String condicionIva(Cliente c) {
        return datos.condicionIva(c.getIdCondIva());
    }

    /** Ventas sin pagar del cliente, con sus productos y descuentos. */
    public List<VentaPendiente> ventasPendientes(int idCliente) throws Exception {
        Map<Integer, String> nombres = new LinkedHashMap<>();
        List<VentaPendiente> out = new ArrayList<>();
        for (Venta v : datos.ventasPendientes(idCliente)) {
            List<LineaProducto> lineas = new ArrayList<>();
            double descVenta = 0;
            for (DetalleVenta d : nDetalle.listarPorVenta(v.getIdVenta())) {
                String nombre = nombres.computeIfAbsent(d.getIdProducto(), this::nombreProducto);
                double desc = (double) d.getDescuento() * d.getCantidad(); // descuento guardado por unidad
                double importe = d.getImporte() > 0 ? d.getImporte()
                        : (double) d.getPrecioUnitario() * d.getCantidad() - desc;
                lineas.add(new LineaProducto(nombre, d.getCantidad(), d.getPrecioUnitario(), desc, importe));
                descVenta += desc;
            }
            out.add(new VentaPendiente(v, lineas, descVenta));
        }
        return out;
    }

    private String nombreProducto(int idProducto) {
        try {
            Producto p = dProducto.buscarPorId(idProducto);
            if (p != null && p.getDescripcion() != null) {
                return p.getDescripcion();
            }
        } catch (Exception ignorada) {
        }
        return "Producto #" + idProducto;
    }

    public static double subtotal(List<VentaPendiente> ventas) {
        double s = 0;
        for (VentaPendiente v : ventas) {
            s += v.venta.getTotal();
        }
        return s;
    }

    public static double descuentos(List<VentaPendiente> ventas) {
        double s = 0;
        for (VentaPendiente v : ventas) {
            s += v.descuento;
        }
        return s;
    }

    /** Solo crédito y QR se pueden pagar en cuotas. */
    public static boolean permiteCuotas(String metodoPago) {
        if (metodoPago == null) {
            return false;
        }
        String m = Normalizer.normalize(metodoPago, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
        return m.contains("credito") || m.matches(".*\\bqr\\b.*");
    }

    /**
     * Calcula el pago.
     *
     * @param aplicarDescuento si es false, al subtotal se le suman los descuentos de las ventas
     */
    public static Calculo calcular(double subtotal, double descuentos, boolean aplicarDescuento,
            boolean enCuotas, int cuotas) {
        double base = redondear(aplicarDescuento ? subtotal : subtotal + descuentos);
        int n = enCuotas ? Math.max(1, Math.min(CUOTAS_MAXIMAS, cuotas)) : 1;
        if (n == 1 || base <= 0) {
            return new Calculo(base, n, 0, 0, redondear(base / n), base);
        }
        double i = TNA_FINANCIACION / 12.0;
        double cuota = redondear(base * i / (1 - Math.pow(1 + i, -n)));
        double total = redondear(cuota * n);
        return new Calculo(base, n, i, redondear(total - base), cuota, total);
    }

    /** Registra el pago y marca las ventas como pagadas. */
    public int registrar(Cliente cliente, int idMetodoPago, List<VentaPendiente> ventas,
            Calculo calculo, boolean aplicarDescuento) throws Exception {
        if (cliente == null || cliente.getIdCliente() <= 0) {
            throw new Exception("Seleccioná una cuenta corriente.");
        }
        if (ventas == null || ventas.isEmpty()) {
            throw new Exception("El cliente no tiene ventas pendientes de pago.");
        }
        if (idMetodoPago <= 0) {
            throw new Exception("Seleccioná un método de pago.");
        }
        if (calculo.total <= 0) {
            throw new Exception("El total a pagar debe ser mayor a cero.");
        }
        CobroCuentaCorriente c = new CobroCuentaCorriente();
        c.setCodCli(cliente.getIdCliente());
        c.setCodMp(idMetodoPago);
        c.setTotalCompras((int) Math.round(calculo.base));
        c.setCuotas(calculo.cuotas);
        c.setInteres(calculo.intereses);
        c.setDescuento(aplicarDescuento);
        c.setTotal(calculo.total);
        List<Integer> ids = new ArrayList<>();
        for (VentaPendiente v : ventas) {
            ids.add(v.venta.getIdVenta());
        }
        return datos.registrarPago(c, ids);
    }

    private static double redondear(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
