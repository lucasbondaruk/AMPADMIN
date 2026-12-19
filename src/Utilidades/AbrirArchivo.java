package Utilidades;

import java.awt.Component;
import java.awt.Desktop;
import java.io.File;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public final class AbrirArchivo {

    private static final Logger LOG = Logger.getLogger(AbrirArchivo.class.getName());

    private AbrirArchivo() {
    }

    public static boolean abrir(File archivo) {
        if (archivo == null || !archivo.isFile()) {
            return false;
        }
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
                Desktop.getDesktop().open(archivo);
                return true;
            }
        } catch (Exception e) {
            LOG.log(Level.INFO, "Desktop no pudo abrir " + archivo, e);
        }
        String so = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        String[] comando = so.contains("win")
                ? new String[]{"rundll32", "url.dll,FileProtocolHandler", archivo.getAbsolutePath()}
                : so.contains("mac") ? new String[]{"open", archivo.getAbsolutePath()}
                : new String[]{"xdg-open", archivo.getAbsolutePath()};
        try {
            new ProcessBuilder(comando).start();
            return true;
        } catch (Exception e) {
            LOG.log(Level.WARNING, "No se pudo abrir " + archivo, e);
            return false;
        }
    }

    public static void abrirOAvisar(Component padre, File archivo) {
        if (!abrir(archivo)) {
            Runnable aviso = () -> JOptionPane.showMessageDialog(padre,
                    "El archivo se guardó en:\n" + (archivo == null ? "" : archivo.getAbsolutePath())
                    + "\nNo se pudo abrir automáticamente. Abrilo desde esa carpeta.",
                    "Archivo guardado", JOptionPane.INFORMATION_MESSAGE);
            if (SwingUtilities.isEventDispatchThread()) {
                aviso.run();
            } else {
                SwingUtilities.invokeLater(aviso);
            }
        }
    }
}
