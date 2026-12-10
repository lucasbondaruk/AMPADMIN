/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelos;

/**
 *
 * @author Tomas Alvarez
 */


import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Catálogo de módulos. El VALOR de cada constante es lo que se guarda en
 * AccesosRol.descripcion. Son cortos a propósito: la columna es varchar(100) y
 * los 21 códigos juntos, con comas, ocupan 97 caracteres.
 */

public class Modulos {
    private Modulos() {
    }

    // Informes
    public static final String INFORMES = "INF";
    public static final String INFORMES_OPERATIVOS = "INFO";
    public static final String INFORMES_GERENCIALES = "INFG";
    // Estadísticas
    public static final String ESTADISTICAS = "EST";
    public static final String ESTAD_VENDEDORES = "ESTV";
    public static final String ESTAD_VENTAS = "ESTS";
    // Ventas (sin hijos)
    public static final String VENTAS = "VEN";
    // Administración
    public static final String ADMINISTRACION = "ADM";
    public static final String ADMIN_PAGOS = "ADMP";
    public static final String ADMIN_CLIENTES = "ADMC";
    public static final String ADMIN_LISTAS = "ADML";
    // Productos
    public static final String PRODUCTOS = "PRD";
    public static final String PROD_LISTAS = "PRDL";
    public static final String PROD_GESTIONAR = "PRDG";
    public static final String PROD_ACTUALIZAR = "PRDA";
    // Proveedores (sin hijos)
    public static final String PROVEEDORES = "PRV";
    // Caja
    public static final String CAJA = "CAJ";
    public static final String CAJA_COBROS = "CAJC";
    public static final String CAJA_DEVOLUCIONES = "CAJD";
    public static final String CAJA_TRANSFERENCIAS = "CAJT";
    public static final String CAJA_HISTORIAL = "CAJH";

    /** Los 21 códigos en orden fijo (así el String guardado siempre sale igual). */
    public static final List<String> TODOS = Collections.unmodifiableList(Arrays.asList(
            INFORMES, INFORMES_OPERATIVOS, INFORMES_GERENCIALES,
            ESTADISTICAS, ESTAD_VENDEDORES, ESTAD_VENTAS,
            VENTAS,
            ADMINISTRACION, ADMIN_PAGOS, ADMIN_CLIENTES, ADMIN_LISTAS,
            PRODUCTOS, PROD_LISTAS, PROD_GESTIONAR, PROD_ACTUALIZAR,
            PROVEEDORES,
            CAJA, CAJA_COBROS, CAJA_DEVOLUCIONES, CAJA_TRANSFERENCIAS, CAJA_HISTORIAL));

    /** hijo -> padre. */
    public static final Map<String, String> PADRE_DE;

    static {
        Map<String, String> m = new LinkedHashMap<>();
        m.put(INFORMES_OPERATIVOS, INFORMES);
        m.put(INFORMES_GERENCIALES, INFORMES);
        m.put(ESTAD_VENDEDORES, ESTADISTICAS);
        m.put(ESTAD_VENTAS, ESTADISTICAS);
        m.put(ADMIN_PAGOS, ADMINISTRACION);
        m.put(ADMIN_CLIENTES, ADMINISTRACION);
        m.put(ADMIN_LISTAS, ADMINISTRACION);
        m.put(PROD_LISTAS, PRODUCTOS);
        m.put(PROD_GESTIONAR, PRODUCTOS);
        m.put(PROD_ACTUALIZAR, PRODUCTOS);
        m.put(CAJA_COBROS, CAJA);
        m.put(CAJA_DEVOLUCIONES, CAJA);
        m.put(CAJA_TRANSFERENCIAS, CAJA);
        m.put(CAJA_HISTORIAL, CAJA);
        PADRE_DE = Collections.unmodifiableMap(m);
    }
}
