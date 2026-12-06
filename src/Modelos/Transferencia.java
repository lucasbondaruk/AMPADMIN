package Modelos;

import java.math.BigDecimal;
import java.util.Date;

public class Transferencia {

    private int idTransferencia;
    private String numeroComprobante;
    private String tipo;
    private BigDecimal monto;
    private String motivo;
    private String referenciaBancaria;
    private String estado;
    private Date fechaRegistro;
    private int idUsuarioRegistro;
    private Date fechaModificacion;
    private Integer idUsuarioModificacion;
    private Date fechaCierre;
    private Integer idUsuarioCierre;

    public Transferencia() {
    }

    public Transferencia(int idTransferencia, String numeroComprobante, String tipo,
            BigDecimal monto, String motivo, String referenciaBancaria, String estado,
            Date fechaRegistro, int idUsuarioRegistro, Date fechaModificacion,
            Integer idUsuarioModificacion, Date fechaCierre, Integer idUsuarioCierre) {
        this.idTransferencia = idTransferencia;
        this.numeroComprobante = numeroComprobante;
        this.tipo = tipo;
        this.monto = monto;
        this.motivo = motivo;
        this.referenciaBancaria = referenciaBancaria;
        this.estado = estado;
        this.fechaRegistro = fechaRegistro;
        this.idUsuarioRegistro = idUsuarioRegistro;
        this.fechaModificacion = fechaModificacion;
        this.idUsuarioModificacion = idUsuarioModificacion;
        this.fechaCierre = fechaCierre;
        this.idUsuarioCierre = idUsuarioCierre;
    }

    public int getIdTransferencia() {
        return idTransferencia;
    }

    public void setIdTransferencia(int idTransferencia) {
        this.idTransferencia = idTransferencia;
    }

    public String getNumeroComprobante() {
        return numeroComprobante;
    }

    /** Carga en memoria el comprobante generado por SQL Server. */
    public void setNumeroComprobante(String numeroComprobante) {
        this.numeroComprobante = numeroComprobante;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public String getReferenciaBancaria() {
        return referenciaBancaria;
    }

    public void setReferenciaBancaria(String referenciaBancaria) {
        this.referenciaBancaria = referenciaBancaria;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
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

    public Date getFechaModificacion() {
        return fechaModificacion;
    }

    public void setFechaModificacion(Date fechaModificacion) {
        this.fechaModificacion = fechaModificacion;
    }

    public Integer getIdUsuarioModificacion() {
        return idUsuarioModificacion;
    }

    public void setIdUsuarioModificacion(Integer idUsuarioModificacion) {
        this.idUsuarioModificacion = idUsuarioModificacion;
    }

    public Date getFechaCierre() {
        return fechaCierre;
    }

    public void setFechaCierre(Date fechaCierre) {
        this.fechaCierre = fechaCierre;
    }

    public Integer getIdUsuarioCierre() {
        return idUsuarioCierre;
    }

    public void setIdUsuarioCierre(Integer idUsuarioCierre) {
        this.idUsuarioCierre = idUsuarioCierre;
    }
}
