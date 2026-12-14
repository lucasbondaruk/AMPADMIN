package Utilidades;

import Negocio.NMercado;
import java.awt.Desktop;
import java.net.URI;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

/**
 * Herramienta de instalación (NO es parte de la interfaz): vincula UNA sola vez la cuenta de
 * MercadoLibre del negocio y guarda el acceso en la base. Después AMPADMIN renueva el acceso
 * solo y la pestaña Informes > Mercado funciona sin intervención.
 *
 * Uso: en NetBeans, clic derecho sobre este archivo > Run File (Shift+F6), y seguir los pasos
 * en la ventana Output. Requiere ml.properties y la migración 005_mercadolibre.sql aplicada.
 */
public final class VincularMercadoLibre {

    private VincularMercadoLibre() {
    }

    public static void main(String[] args) {
        System.out.println("=== Vincular la cuenta de MercadoLibre con AMPADMIN ===\n");
        NMercado mercado = new NMercado();
        String url;
        try {
            url = mercado.urlAutorizacion();
        } catch (NMercado.Aviso e) {
            System.out.println("No se puede seguir: " + e.getMessage());
            return;
        }
        System.out.println("1) Abrí esta dirección, iniciá sesión con la cuenta del negocio y aceptá los permisos:");
        System.out.println("   " + url + "\n");
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(URI.create(url));
                System.out.println("   (se abrió en el navegador)\n");
            }
        } catch (Exception ignorada) {
            // se copia a mano
        }
        System.out.println("2) MercadoLibre te lleva a otra página. Copiá la dirección completa de la barra");
        System.out.println("   del navegador (tiene code=TG-...), pegala acá abajo y apretá Enter.");
        System.out.println("   Hacelo enseguida: el código vence en pocos minutos y sirve una sola vez.\n");
        System.out.print("Dirección: ");
        String entrada = new Scanner(System.in, java.nio.charset.StandardCharsets.UTF_8).nextLine();

        try {
            String cuenta = mercado.vincular(entrada);
            System.out.println("\nListo: cuenta vinculada (" + cuenta + "). El acceso quedó guardado en la base.");
        } catch (NMercado.Aviso e) {
            System.out.println("\nNo se pudo vincular: " + e.getMessage());
            return;
        } catch (Exception e) {
            System.out.println("\nNo se pudo vincular: " + e.getMessage()
                    + "\n¿Está aplicada la migración 005_mercadolibre.sql?");
            return;
        }

        System.out.println("\n3) Probando con datos reales...");
        try {
            NMercado.Resumen r = mercado.actualizar(true);
            System.out.println("   Datos del " + r.fecha().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + ":");
            for (NMercado.Seccion s : r.secciones()) {
                String mv = s.actualizacion() != null && !s.actualizacion().masVendidosOk()
                        ? "todavía no habilitados por MercadoLibre"
                        : s.masVendidos().size() + " productos";
                System.out.println("   - " + s.categoria().nombre() + ": " + s.tendencias().size()
                        + " búsquedas en tendencia, más vendidos: " + mv);
            }
            System.out.println("\nTodo listo. Ya podés abrir Informes > Mercado.");
        } catch (Exception e) {
            System.out.println("   La cuenta quedó vinculada, pero la prueba falló: " + e.getMessage());
        }
    }
}
