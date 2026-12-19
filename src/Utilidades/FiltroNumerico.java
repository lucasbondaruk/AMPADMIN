package Utilidades;

import java.awt.Toolkit;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import javax.swing.text.JTextComponent;

public final class FiltroNumerico extends DocumentFilter {

    private final boolean decimales;
    private final int largoMaximo;
    private final String separadores;

    private FiltroNumerico(boolean decimales, int largoMaximo, String separadores) {
        this.decimales = decimales;
        this.largoMaximo = largoMaximo;
        this.separadores = separadores;
    }

    public static void enteros(JTextComponent campo, int largoMaximo) {
        ((AbstractDocument) campo.getDocument()).setDocumentFilter(new FiltroNumerico(false, largoMaximo, ""));
    }

    public static void importes(JTextComponent campo, int largoMaximo) {
        ((AbstractDocument) campo.getDocument()).setDocumentFilter(new FiltroNumerico(true, largoMaximo, ".,"));
    }

    public static void importesConPunto(JTextComponent campo, int largoMaximo) {
        ((AbstractDocument) campo.getDocument()).setDocumentFilter(new FiltroNumerico(true, largoMaximo, "."));
    }

    public static boolean valido(String texto, boolean decimales, int largoMaximo) {
        return valido(texto, decimales, largoMaximo, ".,");
    }

    public static boolean valido(String texto, boolean decimales, int largoMaximo, String permitidos) {
        if (texto.length() > largoMaximo) {
            return false;
        }
        if (!decimales) {
            return texto.chars().allMatch(c -> c >= '0' && c <= '9');
        }
        int separadores = 0;
        int decimalesTrasComa = 0;
        for (char c : texto.toCharArray()) {
            if (c >= '0' && c <= '9') {
                if (separadores > 0) {
                    decimalesTrasComa++;
                }
            } else if (permitidos.indexOf(c) >= 0) {
                separadores++;
            } else {
                return false;
            }
        }
        return separadores <= 1 && decimalesTrasComa <= 2;
    }

    private void aplicar(FilterBypass fb, int offset, int largo, String texto, AttributeSet attrs)
            throws BadLocationException {
        String actual = fb.getDocument().getText(0, fb.getDocument().getLength());
        String nuevo = actual.substring(0, offset) + (texto == null ? "" : texto) + actual.substring(offset + largo);
        if (valido(nuevo, decimales, largoMaximo, separadores)) {
            fb.replace(offset, largo, texto, attrs);
        } else {
            Toolkit.getDefaultToolkit().beep();
        }
    }

    @Override
    public void insertString(FilterBypass fb, int offset, String texto, AttributeSet attrs) throws BadLocationException {
        aplicar(fb, offset, 0, texto, attrs);
    }

    @Override
    public void replace(FilterBypass fb, int offset, int largo, String texto, AttributeSet attrs) throws BadLocationException {
        aplicar(fb, offset, largo, texto, attrs);
    }
}
