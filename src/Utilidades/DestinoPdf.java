package Utilidades;

import java.awt.Component;
import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Locale;
import java.util.Objects;
import javax.swing.JOptionPane;

/** Selecciona el destino en Swing y publica el PDF completo desde un archivo temporal. */
public final class DestinoPdf {

    @FunctionalInterface
    public interface Generador {
        void generar(Path temporal) throws Exception;
    }

    private final Path ruta;
    private final BasicFileAttributes original;
    private final boolean conservarAmbos;

    private DestinoPdf(Path ruta, BasicFileAttributes original, boolean conservarAmbos) {
        this.ruta = ruta;
        this.original = original;
        this.conservarAmbos = conservarAmbos;
    }

    public static DestinoPdf elegir(Component ventana, Path elegida) throws IOException {
        Path ruta = elegida.toAbsolutePath().normalize();
        if (ruta.getFileName() == null) {
            throw new IOException("Elegí un nombre de archivo dentro de la carpeta.");
        }
        String nombre = ruta.getFileName().toString();
        if (!nombre.toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            ruta = ruta.resolveSibling(nombre + ".pdf");
        }
        BasicFileAttributes existente = atributos(ruta);
        if (existente == null) {
            return new DestinoPdf(ruta, null, false);
        }
        Object[] opciones = {"Reemplazar", "Conservar ambos", "Cancelar"};
        int opcion = JOptionPane.showOptionDialog(ventana,
                "Ya existe " + ruta.getFileName() + ". ¿Cómo querés guardar el PDF?",
                "Guardar PDF", JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE,
                null, opciones, opciones[2]);
        if (opcion == 0) {
            if (!existente.isRegularFile()) {
                throw new IOException("El destino no es un archivo PDF regular. Elegí otro nombre.");
            }
            return new DestinoPdf(ruta, existente, false);
        }
        return opcion == 1 ? new DestinoPdf(ruta, null, true) : null;
    }

    public static DestinoPdf elegirOAvisar(Component ventana, Path elegida) {
        try {
            return elegir(ventana, elegida);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(ventana, "No se pudo usar el destino del PDF. " + ex.getMessage(),
                    "Guardar PDF", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    public Path guardar(Generador generador) throws Exception {
        Path carpeta = Files.createTempDirectory(ruta.getParent(), ".ampadmin-pdf-");
        Path temporal = carpeta.resolve("documento.pdf");
        try {
            generador.generar(temporal);
            if (original != null) {
                BasicFileAttributes actual = atributos(ruta);
                if (actual == null || !actual.isRegularFile() || actual.size() != original.size()
                        || !actual.lastModifiedTime().equals(original.lastModifiedTime())
                        || !Objects.equals(actual.fileKey(), original.fileKey())) {
                    throw new IOException("El archivo cambió desde la confirmación. Volvé a elegir el destino.");
                }
                return Files.move(temporal, ruta, StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            }
            if (!conservarAmbos) {
                return Files.move(temporal, ruta);
            }
            String nombre = ruta.getFileName().toString();
            String base = nombre.substring(0, nombre.length() - 4);
            for (int indice = 1; ; indice++) {
                Path alternativa = ruta.resolveSibling(base + " (" + indice + ")" + nombre.substring(nombre.length() - 4));
                try {
                    return Files.move(temporal, alternativa);
                } catch (FileAlreadyExistsException ex) {
                    // Otro PDF ocupa este sufijo. Se prueba el siguiente sin reemplazarlo.
                }
            }
        } catch (IOException ex) {
            throw new IOException("No se pudo guardar el PDF. Verificá los permisos y cerrá el archivo si está abierto. "
                    + ex.getMessage(), ex);
        } finally {
            Files.deleteIfExists(temporal);
            Files.deleteIfExists(carpeta);
        }
    }

    private static BasicFileAttributes atributos(Path archivo) throws IOException {
        try {
            return Files.readAttributes(archivo, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
        } catch (NoSuchFileException ex) {
            return null;
        }
    }
}
