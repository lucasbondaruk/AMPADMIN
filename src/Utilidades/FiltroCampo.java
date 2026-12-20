package Utilidades;

import java.awt.Toolkit;
import java.util.function.IntPredicate;
import javax.swing.JFormattedTextField;
import javax.swing.SwingUtilities;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import javax.swing.text.JTextComponent;

public final class FiltroCampo extends DocumentFilter {

    private final IntPredicate permitido;
    private final String descartar;
    private final int largoMaximo;

    private FiltroCampo(IntPredicate permitido, String descartar, int largoMaximo) {
        this.permitido = permitido;
        this.descartar = descartar;
        this.largoMaximo = largoMaximo;
    }

    public static void texto(JTextComponent campo, int largoMaximo) {
        instalar(campo, new FiltroCampo(c -> c == '\n' || c == '\t' || !Character.isISOControl(c), "", largoMaximo));
    }

    public static void sinEspacios(JTextComponent campo, int largoMaximo) {
        instalar(campo, new FiltroCampo(c -> !Character.isWhitespace(c) && !Character.isISOControl(c), "", largoMaximo));
    }

    public static void mail(JTextComponent campo) {
        instalar(campo, new FiltroCampo(c -> c < 128 && (Character.isLetterOrDigit(c) || "@._%+-".indexOf(c) >= 0),
                " ", Negocio.Validaciones.MAIL_MAX));
    }

    public static void cuit(JTextComponent campo) {
        instalar(campo, new FiltroCampo(FiltroCampo::digito, " -.", 11));
    }

    public static void telefono(JTextComponent campo) {
        instalar(campo, new FiltroCampo(FiltroCampo::digito, " -.()+", Negocio.Validaciones.TELEFONO_MAX));
    }

    public static void digitos(JTextComponent campo, int largoMaximo) {
        instalar(campo, new FiltroCampo(FiltroCampo::digito, "", largoMaximo));
    }

    public static void fecha(JTextComponent campo) {
        instalar(campo, new FiltroCampo(c -> digito(c) || c == '/', " ", 10));
    }

    public static void fecha(com.toedter.calendar.JDateChooser selector) {
        selector.setDateFormatString("dd/MM/yyyy");
        if (selector.getDateEditor().getUiComponent() instanceof JTextComponent editor) {
            fecha(editor);
        }
    }

    private static boolean digito(int c) {
        return c >= '0' && c <= '9';
    }

    private static void instalar(JTextComponent campo, DocumentFilter filtro) {
        ((AbstractDocument) campo.getDocument()).setDocumentFilter(filtro);
        if (campo instanceof JFormattedTextField formateado) {
            formateado.addPropertyChangeListener("textFormatter", e -> SwingUtilities.invokeLater(
                    () -> ((AbstractDocument) formateado.getDocument()).setDocumentFilter(filtro)));
        }
        campo.addPropertyChangeListener("document", e -> {
            if (e.getNewValue() instanceof AbstractDocument doc) {
                doc.setDocumentFilter(filtro);
            }
        });
    }

    private String limpiar(String texto) {
        if (texto == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        texto.codePoints().forEach(c -> {
            if (descartar.indexOf(c) < 0) {
                sb.appendCodePoint(c);
            }
        });
        return sb.toString();
    }

    private void aplicar(FilterBypass fb, int offset, int largo, String texto, AttributeSet attrs)
            throws BadLocationException {
        String entrada = limpiar(texto);
        boolean rechazado = texto != null && !texto.isEmpty() && entrada.isEmpty();
        StringBuilder aceptado = new StringBuilder();
        for (int i = 0; i < entrada.length(); ) {
            int c = entrada.codePointAt(i);
            if (permitido.test(c)) {
                aceptado.appendCodePoint(c);
            } else {
                rechazado = true;
            }
            i += Character.charCount(c);
        }
        int disponible = largoMaximo - (fb.getDocument().getLength() - largo);
        if (aceptado.length() > disponible) {
            aceptado.setLength(Math.max(0, disponible));
            rechazado = true;
        }
        if (rechazado) {
            Toolkit.getDefaultToolkit().beep();
        }
        if (aceptado.length() > 0 || largo > 0) {
            fb.replace(offset, largo, aceptado.toString(), attrs);
        }
    }

    @Override
    public void insertString(FilterBypass fb, int offset, String texto, AttributeSet attrs) throws BadLocationException {
        aplicar(fb, offset, 0, texto, attrs);
    }

    @Override
    public void replace(FilterBypass fb, int offset, int largo, String texto, AttributeSet attrs)
            throws BadLocationException {
        aplicar(fb, offset, largo, texto, attrs);
    }
}
