/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelos;

/**
 *
 * @author Tomas Alvarez
 */
public class AccesoRol {
    private int idAccesoRol;
    private String descripcion;
    private int idRol;

    public AccesoRol() {
    }

    public AccesoRol(int idAccesoRol, String descripcion, int idRol) {
        this.idAccesoRol = idAccesoRol;
        this.descripcion = descripcion;
        this.idRol = idRol;
    }

    public int getIdAccesoRol() { return idAccesoRol; }
    public void setIdAccesoRol(int idAccesoRol) { this.idAccesoRol = idAccesoRol; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public int getIdRol() { return idRol; }
    public void setIdRol(int idRol) { this.idRol = idRol; }

    @Override
    public String toString() {
        return descripcion;
    }
}
