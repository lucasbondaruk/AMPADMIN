package Modelos;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Promocion {

    public record Item(Producto producto, int cantidad) {

        public double precioNormal() {
            return producto.getPrecioUnitario() * (double) cantidad;
        }
    }

    private int idPromocion;
    private String nombre;
    private double precio;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private boolean activa = true;
    private List<Item> items = new ArrayList<>();

    public Promocion() {
    }

    public int getIdPromocion() {
        return idPromocion;
    }

    public void setIdPromocion(int idPromocion) {
        this.idPromocion = idPromocion;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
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

    public List<Item> getItems() {
        return items;
    }

    public void setItems(List<Item> items) {
        this.items = items == null ? new ArrayList<>() : new ArrayList<>(items);
    }

    public double precioNormal() {
        return items.stream().mapToDouble(Item::precioNormal).sum();
    }

    public int unidades() {
        return items.stream().mapToInt(Item::cantidad).sum();
    }

    public boolean vigenteEn(LocalDate dia) {
        return activa && fechaInicio != null && !dia.isBefore(fechaInicio)
                && (fechaFin == null || !dia.isAfter(fechaFin));
    }
}
