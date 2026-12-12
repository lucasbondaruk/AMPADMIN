package Utilidades;

import Datos.DDevolucion.DatosComprobante;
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
import java.text.SimpleDateFormat;
import java.util.Locale;

public final class ComprobanteDevolucionPdf {

    private static final Locale AR = Locale.forLanguageTag("es-AR");

    private ComprobanteDevolucionPdf() {
    }

    public static void guardar(Path destino, DatosComprobante datos) throws Exception {
        if (datos.renglones().isEmpty() || datos.devolucion().getNumeroComprobante() == null) {
            throw new IllegalArgumentException("La devolución no tiene los datos necesarios para el comprobante.");
        }
        ComprobanteVentaPdf.guardar(destino, documento -> escribir(documento, datos));
    }

    private static void escribir(Document documento, DatosComprobante datos) throws Exception {
        var devolucion = datos.devolucion();
        String titulo = "Vale".equals(devolucion.getModalidadCompensacion())
                ? "Vale de crédito" : "Comprobante de devolución";
        var normal = new Font(Font.FontFamily.HELVETICA, 11);
        var negrita = new Font(Font.FontFamily.HELVETICA, 11, Font.BOLD);
        var destacado = new Font(Font.FontFamily.HELVETICA, 17, Font.BOLD);
        NumberFormat moneda = NumberFormat.getCurrencyInstance(AR);
        documento.addTitle(titulo + " " + devolucion.getNumeroComprobante());
        documento.addAuthor("AMPADMIN · Formoelectric");

        Image logo = Image.getInstance(ComprobanteDevolucionPdf.class.getResource("/img/logo-empresa.jpg"));
        logo.scaleToFit(110, 44);
        logo.setSpacingAfter(6);
        documento.add(logo);
        documento.add(new Paragraph("AMPADMIN · Formoelectric", negrita));
        documento.add(new Paragraph(titulo, destacado));
        documento.add(new Paragraph("Comprobante " + devolucion.getNumeroComprobante(), negrita));

        SimpleDateFormat fechaHora = new SimpleDateFormat("dd/MM/yyyy HH:mm", AR);
        Paragraph registro = new Paragraph("Boleta original: " + datos.numVenta()
                + "\nFecha y hora: " + fechaHora.format(devolucion.getFechaRegistro())
                + "\nResponsable: " + datos.responsable(), normal);
        if (datos.cliente() != null && !datos.cliente().isBlank()) {
            registro.add("\nCliente: " + datos.cliente());
        }
        registro.add("\nCompensación: " + devolucion.getModalidadCompensacion()
                + "\nReposición de stock: " + (devolucion.isReponeStock() ? "Sí" : "No")
                + "\nEstado: " + devolucion.getEstado());
        registro.setSpacingBefore(10);
        registro.setSpacingAfter(12);
        documento.add(registro);

        PdfPTable tabla = new PdfPTable(new float[]{1.2f, 4.1f, 1.15f, 1.8f});
        tabla.setWidthPercentage(100);
        tabla.setHeaderRows(1);
        celda(tabla, "Código", negrita, Element.ALIGN_LEFT);
        celda(tabla, "Producto", negrita, Element.ALIGN_LEFT);
        celda(tabla, "Cantidad", negrita, Element.ALIGN_RIGHT);
        celda(tabla, "Importe", negrita, Element.ALIGN_RIGHT);
        for (var renglon : datos.renglones()) {
            celda(tabla, Integer.toString(renglon.codigo()), normal, Element.ALIGN_LEFT);
            celda(tabla, renglon.producto(), normal, Element.ALIGN_LEFT);
            celda(tabla, Integer.toString(renglon.cantidad()), normal, Element.ALIGN_RIGHT);
            celda(tabla, moneda.format(renglon.importe()), normal, Element.ALIGN_RIGHT);
        }
        documento.add(tabla);

        Paragraph total = new Paragraph("Importe total: " + moneda.format(datos.total()), negrita);
        total.setSpacingBefore(10);
        total.setAlignment(Element.ALIGN_RIGHT);
        documento.add(total);
        if (devolucion.getMotivo() != null && !devolucion.getMotivo().isBlank()) {
            Paragraph motivo = new Paragraph("Motivo: " + devolucion.getMotivo(), normal);
            motivo.setSpacingBefore(8);
            documento.add(motivo);
        }

        Paragraph firma = new Paragraph("______________________________\nFirma del responsable\n\n"
                + "Comprobante interno no fiscal", normal);
        firma.setSpacingBefore(24);
        firma.setKeepTogether(true);
        documento.add(firma);
    }

    private static void celda(PdfPTable tabla, String texto, Font fuente, int alineacion) {
        PdfPCell celda = new PdfPCell(new Phrase(texto, fuente));
        celda.setPadding(6);
        celda.setHorizontalAlignment(alineacion);
        tabla.addCell(celda);
    }
}
