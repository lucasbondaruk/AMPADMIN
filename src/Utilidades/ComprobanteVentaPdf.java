package Utilidades;

import com.itextpdf.text.Document;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.pdf.PdfWriter;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;

public final class ComprobanteVentaPdf {

    @FunctionalInterface
    public interface Contenido {
        void escribir(Document documento) throws Exception;
    }

    private ComprobanteVentaPdf() {
    }

    public static void guardar(Path destino, Contenido contenido) throws Exception {
        Path finalPdf = destino.toAbsolutePath();
        if (Files.exists(finalPdf, LinkOption.NOFOLLOW_LINKS)) {
            throw new IOException("Ya existe un archivo con ese nombre. Elegí otro destino.");
        }
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        Document documento = new Document(PageSize.A4, 36, 36, 36, 36);
        PdfWriter.getInstance(documento, salida);
        documento.open();
        contenido.escribir(documento);
        documento.close();

        publicar(finalPdf, salida.toByteArray());
    }

    public static void publicar(Path destino, byte[] pdf) throws IOException {
        Path finalPdf = destino.toAbsolutePath();
        Path temporal = Files.createTempFile(finalPdf.getParent(), ".ampadmin-comprobante-", ".tmp");
        try {
            Files.write(temporal, pdf);
            Files.move(temporal, finalPdf);
        } catch (Exception | Error e) {
            try {
                Files.deleteIfExists(temporal);
            } catch (IOException falloLimpieza) {
                e.addSuppressed(falloLimpieza);
            }
            throw e;
        }
    }
}
