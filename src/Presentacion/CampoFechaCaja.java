package Presentacion;

import com.toedter.calendar.JDateChooser;
import com.toedter.calendar.JTextFieldDateEditor;
import javax.swing.JFormattedTextField;

final class CampoFechaCaja {
    private CampoFechaCaja() {
    }

    static void conservarTexto(JDateChooser selector) {
        JTextFieldDateEditor editor = editor(selector);
        // JCalendar confirma prefijos válidos al perder el foco o pulsar Enter.
        // Buscar debe validar el texto completo, incluso si es inválido.
        editor.setFocusLostBehavior(JFormattedTextField.PERSIST);
        editor.removeFocusListener(editor);
        editor.removeActionListener(editor);
    }

    static String texto(JDateChooser selector) {
        return editor(selector).getText();
    }

    private static JTextFieldDateEditor editor(JDateChooser selector) {
        return (JTextFieldDateEditor) selector.getDateEditor();
    }
}
