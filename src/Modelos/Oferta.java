package Modelos;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Oferta {

    private int idOferta;
    private String nombre;
    private double descuentoPorcentaje;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private boolean activa = true;
    private List<Producto> productos = new ArrayList<>();
    private List<MetodoPago> metodosPago = new ArrayList<>();

    public Oferta() {
    }

    public int getIdOferta() {
        return idOferta;
    }

    public void setIdOferta(int idOferta) {
        this.idOferta = idOferta;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public double getDescuentoPorcentaje() {
        return descuentoPorcentaje;
    }

    public void setDescuentoPorcentaje(double descuentoPorcentaje) {
        this.descuentoPorcentaje = descuentoPorcentaje;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(LocalDate fechaFin) {
        this.fechaFin = fechaFin;
    }

    public boolean isActiva() {
        return activa;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }

    public List<Producto> getProductos() {
        return productos;
    }

    public void setProductos(List<Producto> productos) {
        this.productos = productos == null ? new ArrayList<>() : new ArrayList<>(productos);
    }

    public List<MetodoPago> getMetodosPago() {
        return metodosPago;
    }

    public void setMetodosPago(List<MetodoPago> metodosPago) {
        this.metodosPago = metodosPago == null ? new ArrayList<>() : new ArrayList<>(metodosPago);
    }

    public boolean vigenteEn(LocalDate dia) {
        return activa && fechaInicio != null && !dia.isBefore(fechaInicio)
                && (fechaFin == null || !dia.isAfter(fechaFin));
    }

    public boolean paraTodosLosProductos() {
        return productos.isEmpty();
    }

    public boolean paraCualquierMetodo() {
        return metodosPago.isEmpty();
    }
}
