package Presentacion;

public class PruebaInformeIA {

    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            PInformeIA d = new PInformeIA(null);
            d.setVisible(true);
            System.exit(0);
        });
    }

}
