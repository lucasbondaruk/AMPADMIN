package Utilidades;

import Negocio.NPagoCuentaCorriente.Calculo;
import Negocio.NPagoCuentaCorriente.ClienteCC;
import Negocio.NPagoCuentaCorriente.LineaProducto;
import Negocio.NPagoCuentaCorriente.VentaPendiente;
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import java.io.ByteArrayOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * Resumen en PDF de un pago de cuenta corriente: todas las ventas pagadas con sus
 * productos y el total. Si el pago se hizo SIN aplicar descuento, no se muestra ningún
 * descuento: los productos aparecen a precio de lista.
 */
public final class GeneradorPDFPagoCC {

    private static final BaseColor AZUL = new BaseColor(20, 52, 83);
    private static final BaseColor AZUL_CLARO = new BaseColor(232, 239, 246);
    private static final BaseColor GRIS = new BaseColor(110, 110, 110);
    private static final BaseColor LINEA = new BaseColor(215, 215, 215);

    private static final Font TITULO = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD, BaseColor.WHITE);
    private static final Font SUBTITULO = new Font(Font.FontFamily.HELVETICA, 10, Font.NORMAL, BaseColor.WHITE);
    private static final Font SECCION = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD, AZUL);
    private static final Font ETIQUETA = new Font(Font.FontFamily.HELVETICA, 9, Font.NORMAL, GRIS);
    private static final Font VALOR = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, BaseColor.BLACK);
    private static final Font CABECERA = new Font(Font.FontFamily.HELVETICA, 9, Font.BOLD, BaseColor.WHITE);
    private static final Font CELDA = new Font(Font.FontFamily.HELVETICA, 9, Font.NORMAL, BaseColor.BLACK);
    private static final Font CELDA_B = new Font(Font.FontFamily.HELVETICA, 9, Font.BOLD, BaseColor.BLACK);
    private static final Font VENTA = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, AZUL);
    private static final Font TOTAL = new Font(Font.FontFamily.HELVETICA, 14, Font.BOLD, BaseColor.WHITE);

    private GeneradorPDFPagoCC() {
    }

    public static byte[] generar(ClienteCC cliente, String metodoPago, List<VentaPendiente> ventas,
            Calculo calculo, boolean aplicarDescuento, double descuentos, Date fechaPago, int numeroPago)
            throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4, 36, 36, 36, 40);
        PdfWriter.getInstance(doc, out);
        doc.open();
        SimpleDateFormat fFecha = new SimpleDateFormat("dd-MM-yyyy");
        SimpleDateFormat fFechaHora = new SimpleDateFormat("dd-MM-yyyy HH:mm");

        // ---- Encabezado
        PdfPTable cab = new PdfPTable(1);
        cab.setWidthPercentage(100);
        PdfPCell c = new PdfPCell();
        c.setBackgroundColor(AZUL);
        c.setBorder(Rectangle.NO_BORDER);
        c.setPadding(14);
        Paragraph t = new Paragraph("Resumen de pago - Cuenta corriente", TITULO);
        c.addElement(t);
        c.addElement(new Paragraph((numeroPago > 0 ? "Pago N° " + numeroPago + "   ·   " : "")
                + fFechaHora.format(fechaPago), SUBTITULO));
        cab.addCell(c);
        doc.add(cab);
        doc.add(espacio(10));

        // ---- Cliente y pago
        PdfPTable info = new PdfPTable(new float[]{1, 1});
        info.setWidthPercentage(100);
        info.addCell(bloque("Cliente", cliente.cliente.getRazonSocial(),
                "CUIT/CUIL", nulo(cliente.cliente.getCuit()),
                "Domicilio", nulo(cliente.cliente.getDomicilio()),
                "Condición frente al IVA", nulo(cliente.condicionIva)));
        info.addCell(bloque("Método de pago", metodoPago,
                "Cuotas", calculo.cuotas == 1 ? "1 (sin interés)" : String.valueOf(calculo.cuotas),
                "Ventas incluidas", String.valueOf(ventas.size()),
                "Descuentos", aplicarDescuento ? "Aplicados" : "No aplicados"));
        doc.add(info);
        doc.add(espacio(14));

        // ---- Ventas
        Paragraph tv = new Paragraph("Detalle de las ventas", SECCION);
        tv.setSpacingAfter(6);
        doc.add(tv);
        for (VentaPendiente v : ventas) {
            doc.add(tablaVenta(v, aplicarDescuento, fFecha));
        }

        // ---- Totales
        doc.add(espacio(6));
        PdfPTable tot = new PdfPTable(new float[]{2.2f, 1.8f});
        tot.setWidthPercentage(60);
        tot.setHorizontalAlignment(Element.ALIGN_RIGHT);
        if (aplicarDescuento && descuentos > 0) {
            filaTotal(tot, "Descuentos incluidos", "-" + pesos(descuentos));
        }
        filaTotal(tot, "Subtotal", pesos(calculo.base));
        if (calculo.cuotas > 1) {
            filaTotal(tot, "Intereses (" + calculo.cuotas + " cuotas)", pesos(calculo.intereses));
            filaTotal(tot, "Valor de cada cuota", calculo.cuotas + " x " + pesos(calculo.valorCuota));
        }
        PdfPCell e = new PdfPCell(new Phrase("TOTAL PAGADO", TOTAL));
        PdfPCell val = new PdfPCell(new Phrase(pesos(calculo.total), TOTAL));
        for (PdfPCell x : new PdfPCell[]{e, val}) {
            x.setBackgroundColor(AZUL);
            x.setBorder(Rectangle.NO_BORDER);
            x.setPadding(8);
        }
        val.setHorizontalAlignment(Element.ALIGN_RIGHT);
        tot.addCell(e);
        tot.addCell(val);
        doc.add(tot);

        doc.add(espacio(18));
        Paragraph pie = new Paragraph("Documento generado por AMPADMIN el " + fFechaHora.format(new Date()), ETIQUETA);
        pie.setAlignment(Element.ALIGN_CENTER);
        doc.add(pie);
        doc.close();
        return out.toByteArray();
    }

    private static PdfPTable tablaVenta(VentaPendiente v, boolean aplicarDescuento, SimpleDateFormat f) {
        boolean conDesc = aplicarDescuento && v.descuento > 0;
        PdfPTable t = conDesc ? new PdfPTable(new float[]{5, 1.1f, 1.8f, 1.6f, 1.9f})
                : new PdfPTable(new float[]{5, 1.1f, 1.8f, 1.9f});
        t.setWidthPercentage(100);
        t.setSpacingAfter(10);
        t.setHeaderRows(2);

        String titulo = "Venta #" + v.venta.getNumVenta() + "   ·   "
                + (v.venta.getFecha() == null ? "-" : f.format(v.venta.getFecha()))
                + (v.venta.getTipoComprobante() == null ? "" : "   ·   " + v.venta.getTipoComprobante());
        PdfPCell h = new PdfPCell(new Phrase(titulo, VENTA));
        h.setColspan(conDesc ? 5 : 4);
        h.setBackgroundColor(AZUL_CLARO);
        h.setBorder(Rectangle.NO_BORDER);
        h.setPadding(6);
        t.addCell(h);

        cabecera(t, "Producto", Element.ALIGN_LEFT);
        cabecera(t, "Cant.", Element.ALIGN_CENTER);
        cabecera(t, "P. unitario", Element.ALIGN_RIGHT);
        if (conDesc) {
            cabecera(t, "Descuento", Element.ALIGN_RIGHT);
        }
        cabecera(t, "Importe", Element.ALIGN_RIGHT);

        for (LineaProducto l : v.productos) {
            celda(t, l.producto, Element.ALIGN_LEFT, CELDA);
            celda(t, String.valueOf(l.cantidad), Element.ALIGN_CENTER, CELDA);
            celda(t, pesos(l.precioUnitario), Element.ALIGN_RIGHT, CELDA);
            if (conDesc) {
                celda(t, l.descuento > 0 ? "-" + pesos(l.descuento) : "-", Element.ALIGN_RIGHT, CELDA);
            }
            double importe = aplicarDescuento ? l.importe : l.importe + l.descuento;
            celda(t, pesos(importe), Element.ALIGN_RIGHT, CELDA);
        }
        double totalVenta = v.venta.getTotal() + (aplicarDescuento ? 0 : v.descuento);
        PdfPCell lt = new PdfPCell(new Phrase("Total de la venta", CELDA_B));
        lt.setColspan(conDesc ? 4 : 3);
        lt.setHorizontalAlignment(Element.ALIGN_RIGHT);
        lt.setBorder(Rectangle.TOP);
        lt.setBorderColor(LINEA);
        lt.setPadding(5);
        t.addCell(lt);
        PdfPCell vt = new PdfPCell(new Phrase(pesos(totalVenta), CELDA_B));
        vt.setHorizontalAlignment(Element.ALIGN_RIGHT);
        vt.setBorder(Rectangle.TOP);
        vt.setBorderColor(LINEA);
        vt.setPadding(5);
        t.addCell(vt);
        return t;
    }

    private static PdfPCell bloque(String... pares) {
        PdfPCell c = new PdfPCell();
        c.setBorder(Rectangle.BOX);
        c.setBorderColor(LINEA);
        c.setPadding(8);
        for (int i = 0; i < pares.length; i += 2) {
            Paragraph p = new Paragraph();
            p.add(new Chunk(pares[i] + ": ", ETIQUETA));
            p.add(new Chunk(nulo(pares[i + 1]), VALOR));
            p.setSpacingAfter(3);
            c.addElement(p);
        }
        return c;
    }

    private static void cabecera(PdfPTable t, String texto, int alineacion) {
        PdfPCell c = new PdfPCell(new Phrase(texto, CABECERA));
        c.setBackgroundColor(AZUL);
        c.setBorder(Rectangle.NO_BORDER);
        c.setHorizontalAlignment(alineacion);
        c.setPadding(5);
        t.addCell(c);
    }

    private static void celda(PdfPTable t, String texto, int alineacion, Font f) {
        PdfPCell c = new PdfPCell(new Phrase(texto, f));
        c.setBorder(Rectangle.BOTTOM);
        c.setBorderColor(LINEA);
        c.setHorizontalAlignment(alineacion);
        c.setPadding(5);
        t.addCell(c);
    }

    private static void filaTotal(PdfPTable t, String etiqueta, String valor) {
        PdfPCell e = new PdfPCell(new Phrase(etiqueta, CELDA));
        PdfPCell v = new PdfPCell(new Phrase(valor, CELDA_B));
        for (PdfPCell x : new PdfPCell[]{e, v}) {
            x.setBorder(Rectangle.BOTTOM);
            x.setBorderColor(LINEA);
            x.setPadding(6);
        }
        v.setHorizontalAlignment(Element.ALIGN_RIGHT);
        t.addCell(e);
        t.addCell(v);
    }

    private static Paragraph espacio(float alto) {
        Paragraph p = new Paragraph(" ");
        p.setLeading(alto);
        return p;
    }

    /** $48.250,50 */
    public static String pesos(double v) {
        return "$" + String.format(java.util.Locale.US, "%,.2f", v).replace(",", "X").replace(".", ",").replace("X", ".");
    }

    private static String nulo(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }
}
