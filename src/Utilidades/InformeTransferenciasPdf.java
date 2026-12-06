package Utilidades;

import Modelos.Transferencia;
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public final class InformeTransferenciasPdf {

    public record Resultado(LocalDate desde, LocalDate hasta, String tipo, List<Transferencia> filas,
            BigDecimal ingresos, BigDecimal egresos, BigDecimal neto) {
        public Resultado {
            filas = List.copyOf(filas);
        }

        public static Resultado de(LocalDate desde, LocalDate hasta, String tipo, List<Transferencia> filas) {
            BigDecimal ingresos = sumar(filas, "Ingreso");
            BigDecimal egresos = sumar(filas, "Egreso");
            return new Resultado(desde, hasta, tipo, filas, ingresos, egresos, ingresos.subtract(egresos));
        }

        private static BigDecimal sumar(List<Transferencia> filas, String tipo) {
            return filas.stream().filter(fila -> tipo.equals(fila.getTipo())).map(Transferencia::getMonto)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        }
    }

    private static final String TITULO = "Informe de Ingresos y Egresos de Transferencias";
    private static final Locale AR = Locale.forLanguageTag("es-AR");
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/uuuu", AR);
    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm", AR);
    private static final BaseColor AZUL = new BaseColor(38, 90, 142);

    private InformeTransferenciasPdf() {
    }

    public static void guardar(Path destino, Resultado resultado, String negocio, String emisor,
            LocalDateTime generacion) throws Exception {
        ComprobanteVentaPdf.guardar(destino, documento -> escribir(documento, resultado, negocio, emisor, generacion));
    }

    private static void escribir(Document documento, Resultado resultado, String negocio, String emisor,
            LocalDateTime generacion) throws Exception {
        Font titulo = new Font(Font.FontFamily.HELVETICA, 17, Font.BOLD, AZUL);
        Font normal = new Font(Font.FontFamily.HELVETICA, 11);
        Font negrita = new Font(Font.FontFamily.HELVETICA, 11, Font.BOLD);
        NumberFormat moneda = NumberFormat.getCurrencyInstance(AR);
        documento.addTitle(TITULO);
        documento.addAuthor("AMPADMIN");
        documento.add(new Paragraph(negocio == null || negocio.isBlank() ? "AMPADMIN" : "AMPADMIN · " + negocio,
                negrita));
        documento.add(new Paragraph(TITULO, titulo));

        String rango = resultado.desde() == null ? "Sin límite de fechas"
                : FECHA.format(resultado.desde()) + " al " + FECHA.format(resultado.hasta());
        Paragraph datos = new Paragraph("Generado: " + FECHA_HORA.format(generacion)
                + "\nEmitido por: " + emisor
                + "\nRango por fecha de registro: " + rango
                + "\nTipo: " + resultado.tipo()
                + "\nEstados incluidos: Confirmada y Cerrada", normal);
        datos.setSpacingBefore(10);
        datos.setSpacingAfter(12);
        documento.add(datos);

        Paragraph resumen = new Paragraph("Cantidad de operaciones: " + resultado.filas().size()
                + "\nTotal de ingresos: " + moneda.format(resultado.ingresos())
                + "\nTotal de egresos: " + moneda.format(resultado.egresos())
                + "\nNeto del período: " + moneda.format(resultado.neto()), negrita);
        resumen.setSpacingAfter(14);
        documento.add(resumen);
        if (resultado.filas().isEmpty()) {
            documento.add(new Paragraph("No se registraron transferencias para los filtros aplicados.", normal));
            return;
        }

        PdfPTable tabla = new PdfPTable(new float[]{76, 89, 46, 146, 99, 67});
        tabla.setWidthPercentage(100);
        tabla.setHeaderRows(1);
        Font encabezado = new Font(Font.FontFamily.HELVETICA, 9, Font.BOLD, BaseColor.WHITE);
        Font detalle = new Font(Font.FontFamily.HELVETICA, 9);
        String[] columnas = {"Comprobante", "Fecha de registro", "Tipo", "Motivo", "Importe", "Estado"};
        for (String columna : columnas) {
            celda(tabla, columna, encabezado, "Importe".equals(columna) ? Element.ALIGN_RIGHT : Element.ALIGN_LEFT, AZUL);
        }
        SimpleDateFormat fechaRegistro = new SimpleDateFormat("dd/MM/yyyy HH:mm", AR);
        for (Transferencia fila : resultado.filas()) {
            celda(tabla, fila.getNumeroComprobante(), detalle, Element.ALIGN_LEFT, null);
            celda(tabla, fechaRegistro.format(fila.getFechaRegistro()), detalle, Element.ALIGN_LEFT, null);
            celda(tabla, fila.getTipo(), detalle, Element.ALIGN_LEFT, null);
            celda(tabla, fila.getMotivo(), detalle, Element.ALIGN_LEFT, null);
            celda(tabla, moneda.format(fila.getMonto()), detalle, Element.ALIGN_RIGHT, null);
            celda(tabla, fila.getEstado(), detalle, Element.ALIGN_LEFT, null);
        }
        documento.add(tabla);
    }

    private static void celda(PdfPTable tabla, String texto, Font fuente, int alineacion, BaseColor fondo) {
        PdfPCell celda = new PdfPCell(new Phrase(texto, fuente));
        celda.setPadding(5);
        celda.setHorizontalAlignment(alineacion);
        if (fondo != null) {
            celda.setBackgroundColor(fondo);
        }
        tabla.addCell(celda);
    }
}
