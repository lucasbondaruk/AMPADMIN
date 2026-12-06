package Modelos;

import java.math.BigDecimal;

public class DetalleDevolucion {

    private int idDevolucion;
    private int idDetalleVenta;
    private int cantidad;
    private BigDecimal importeNetoDevuelto;
    private BigDecimal importeDevuelto;

    public DetalleDevolucion() {
    }

    public DetalleDevolucion(int idDevolucion, int idDetalleVenta, int cantidad,
            BigDecimal importeNetoDevuelto, BigDecimal importeDevuelto) {
        this.idDevolucion = idDevolucion;
        this.idDetalleVenta = idDetalleVenta;
        this.cantidad = cantidad;
        this.importeNetoDevuelto = importeNetoDevuelto;
        this.importeDevuelto = importeDevuelto;
    }

    public int getIdDevolucion() {
        return idDevolucion;
    }

    public void setIdDevolucion(int idDevolucion) {
        this.idDevolucion = idDevolucion;
    }

    public int getIdDetalleVenta() {
        return idDetalleVenta;
    }

    public void setIdDetalleVenta(int idDetalleVenta) {
        this.idDetalleVenta = idDetalleVenta;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public BigDecimal getImporteNetoDevuelto() {
        return importeNetoDevuelto;
    }

    public void setImporteNetoDevuelto(BigDecimal importeNetoDevuelto) {
        this.importeNetoDevuelto = importeNetoDevuelto;
    }

    public BigDecimal getImporteDevuelto() {
        return importeDevuelto;
    }

    public void setImporteDevuelto(BigDecimal importeDevuelto) {
        this.importeDevuelto = importeDevuelto;
    }
}
