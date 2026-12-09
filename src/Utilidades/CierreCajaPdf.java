package Utilidades;

import Negocio.NCierreCaja.Cierre;
import Negocio.NCierreCaja.Importe;
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.Image;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import java.nio.file.Path;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class CierreCajaPdf {
    private static final BaseColor AZUL = new BaseColor(27, 54, 80);
    private static final BaseColor FONDO_TOTAL = new BaseColor(233, 241, 248);
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter EMISION = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private CierreCajaPdf() {}

    public static void guardar(Path destino, Cierre cierre, String responsable, LocalDateTime emision)
            throws Exception {
        ComprobanteVentaPdf.guardar(destino, documento -> escribir(documento, cierre, responsable, emision));
    }

    private static void escribir(Document documento, Cierre cierre, String responsable, LocalDateTime emision)
            throws Exception {
        Font texto = new Font(Font.FontFamily.HELVETICA, 10);
        Font destacado = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, AZUL);
        Font encabezado = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, BaseColor.WHITE);
        NumberFormat moneda = NumberFormat.getCurrencyInstance(Locale.of("es", "AR"));

        documento.addTitle("Cierre de Caja");
        Image logo = Image.getInstance(CierreCajaPdf.class.getResource("/img/logo-empresa.jpg"));
        logo.scaleToFit(135, 55);
        logo.setSpacingAfter(10);
        documento.add(logo);
        documento.add(new Paragraph("AMPADMIN", destacado));
        Paragraph titulo = new Paragraph("Cierre de Caja", new Font(Font.FontFamily.HELVETICA, 23, Font.BOLD, AZUL));
        titulo.setSpacingAfter(12);
        documento.add(titulo);
        Paragraph fechas = new Paragraph("Fecha del cierre: " + FECHA.format(cierre.fecha())
                + "\nFecha y hora de emisión: " + EMISION.format(emision)
                + "\nResponsable de emisión: " + responsable, texto);
        fechas.setLeading(15);
        fechas.setSpacingAfter(16);
        documento.add(fechas);

        PdfPTable tabla = new PdfPTable(new float[]{60, 16, 24});
        tabla.setWidthPercentage(100);
        tabla.setHeaderRows(1);
        celda(tabla, "Concepto / Método", encabezado, Element.ALIGN_LEFT, AZUL);
        celda(tabla, "Operaciones", encabezado, Element.ALIGN_RIGHT, AZUL);
        celda(tabla, "Importe", encabezado, Element.ALIGN_RIGHT, AZUL);
        for (var metodo : cierre.metodos()) {
            fila(tabla, metodo.nombre(), metodo.importe(), moneda, texto, BaseColor.WHITE);
        }
        fila(tabla, "Total cobros", cierre.cobros(), moneda, destacado, FONDO_TOTAL);
        fila(tabla, "Ingresos manuales", cierre.ingresosManuales(), moneda, destacado, FONDO_TOTAL);
        fila(tabla, "Egresos de Caja", cierre.egresosManuales(), moneda, destacado, FONDO_TOTAL);
        boolean parcial = cierre.omitidos() > 0;
        if (parcial) {
            celda(tabla, "Registros sin importe o tipo válido", texto, Element.ALIGN_LEFT, FONDO_TOTAL);
            celda(tabla, Integer.toString(cierre.omitidos()), texto, Element.ALIGN_RIGHT, FONDO_TOTAL);
            celda(tabla, "", texto, Element.ALIGN_RIGHT, FONDO_TOTAL);
        }
        documento.add(tabla);

        PdfPTable neto = new PdfPTable(new float[]{60, 40});
        neto.setWidthPercentage(100);
        neto.setSpacingBefore(14);
        neto.setKeepTogether(true);
        celda(neto, parcial ? "Neto parcial de Caja" : "Neto de Caja", encabezado, Element.ALIGN_LEFT, AZUL);
        celda(neto, moneda.format(cierre.neto()), encabezado, Element.ALIGN_RIGHT, AZUL);
        documento.add(neto);

        Paragraph firma = new Paragraph("______________________________\nFirma del responsable", texto);
        firma.setSpacingBefore(34);
        firma.setKeepTogether(true);
        documento.add(firma);
    }

    private static void fila(PdfPTable tabla, String concepto, Importe importe, NumberFormat moneda,
            Font fuente, BaseColor fondo) {
        celda(tabla, concepto, fuente, Element.ALIGN_LEFT, fondo);
        celda(tabla, Integer.toString(importe.operaciones()), fuente, Element.ALIGN_RIGHT, fondo);
        celda(tabla, moneda.format(importe.total()), fuente, Element.ALIGN_RIGHT, fondo);
    }

    private static void celda(PdfPTable tabla, String valor, Font fuente, int alineacion, BaseColor fondo) {
        PdfPCell celda = new PdfPCell(new Phrase(valor, fuente));
        celda.setHorizontalAlignment(alineacion);
        celda.setPadding(8);
        celda.setBackgroundColor(fondo);
        celda.setBorderColor(new BaseColor(214, 224, 232));
        tabla.addCell(celda);
    }
}
