package Modelos;

import java.util.Date;
import java.util.Locale;

public class Devolucion {

    private int idDevolucion;
    private int idVenta;
    private String modalidadCompensacion;
    private String motivo;
    private boolean reponeStock;
    private Date fechaRegistro;
    private int idUsuarioRegistro;
    private String estado;
    private Integer idMovimientoCaja;

    public Devolucion() {
    }

    public Devolucion(int idDevolucion, int idVenta, String modalidadCompensacion,
            String motivo, boolean reponeStock, Date fechaRegistro, int idUsuarioRegistro,
            String estado, Integer idMovimientoCaja) {
        this.idDevolucion = idDevolucion;
        this.idVenta = idVenta;
        this.modalidadCompensacion = modalidadCompensacion;
        this.motivo = motivo;
        this.reponeStock = reponeStock;
        this.fechaRegistro = fechaRegistro;
        this.idUsuarioRegistro = idUsuarioRegistro;
        this.estado = estado;
        this.idMovimientoCaja = idMovimientoCaja;
    }

    public int getIdDevolucion() {
        return idDevolucion;
    }

    public void setIdDevolucion(int idDevolucion) {
        this.idDevolucion = idDevolucion;
    }

    public int getIdVenta() {
        return idVenta;
    }

    public void setIdVenta(int idVenta) {
        this.idVenta = idVenta;
    }

    public String getModalidadCompensacion() {
        return modalidadCompensacion;
    }

    public void setModalidadCompensacion(String modalidadCompensacion) {
        this.modalidadCompensacion = modalidadCompensacion;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public boolean isReponeStock() {
        return reponeStock;
    }

    public void setReponeStock(boolean reponeStock) {
        this.reponeStock = reponeStock;
    }

    public Date getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(Date fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public int getIdUsuarioRegistro() {
        return idUsuarioRegistro;
    }

    public void setIdUsuarioRegistro(int idUsuarioRegistro) {
        this.idUsuarioRegistro = idUsuarioRegistro;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Integer getIdMovimientoCaja() {
        return idMovimientoCaja;
    }

    public void setIdMovimientoCaja(Integer idMovimientoCaja) {
        this.idMovimientoCaja = idMovimientoCaja;
    }

    /** Devuelve null hasta que se cargue una identidad y modalidad válidas. */
    public String getNumeroComprobante() {
        if (idDevolucion <= 0) {
            return null;
        }
        if ("Dinero".equals(modalidadCompensacion)) {
            return String.format(Locale.ROOT, "DEV-%06d", idDevolucion);
        }
        if ("Vale".equals(modalidadCompensacion)) {
            return String.format(Locale.ROOT, "VAL-%06d", idDevolucion);
        }
        return null;
    }
}
