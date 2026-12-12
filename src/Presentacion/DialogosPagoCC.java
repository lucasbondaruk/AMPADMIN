package Presentacion;

import Negocio.NPagoCuentaCorriente.ClienteCC;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.ListCellRenderer;
import javax.swing.SwingUtilities;

/**
 * Ventanas emergentes de la gestión de pagos con el estilo de AMPADMIN
 * (encabezado azul, fondo blanco, Segoe UI y botones planos).
 */
final class DialogosPagoCC {

    static final Color AZUL = new Color(20, 52, 83);
    static final Color AZUL_TEXTO = new Color(11, 61, 86);
    static final Color AZUL_SELECCION = new Color(232, 239, 246);
    static final Color VERDE = new Color(33, 112, 69);
    static final Color ROJO = new Color(122, 32, 32);
    static final Color GRIS_TEXTO = new Color(110, 110, 110);
    static final Color LINEA = new Color(225, 225, 225);

    private DialogosPagoCC() {
    }

    // ------------------------------------------------------------------ elegir cliente

    /** Lista de cuentas corrientes encontradas. Devuelve la elegida o null si se canceló. */
    static ClienteCC elegirCliente(Component padre, List<ClienteCC> clientes) {
        return elegirCliente(padre, clientes, "Cuentas corrientes encontradas",
                "Se encontraron " + clientes.size() + " coincidencias. Eleg\u00ed la cuenta que va a pagar:");
    }

    /** Lista de clientes encontrados con título y aclaración propios. Devuelve el elegido o null. */
    static ClienteCC elegirCliente(Component padre, List<ClienteCC> clientes, String titulo, String aclaracion) {
        return elegir(padre, clientes, titulo, aclaracion, c -> c.cliente.getRazonSocial(), c -> {
            String dom = c.cliente.getDomicilio();
            return "CUIT/CUIL " + texto(c.cliente.getCuit()) + (dom == null || dom.isBlank() ? "" : "   \u00b7   " + dom);
        });
    }

    /**
     * Ventana para elegir una opción de una lista (clientes, productos...). Cada fila muestra
     * un texto principal en negrita y un detalle en gris. Devuelve la elegida o null si se canceló.
     */
    static <T> T elegir(Component padre, List<T> opciones, String titulo, String aclaracion,
            java.util.function.Function<T, String> principal, java.util.function.Function<T, String> detalle) {
        JDialog d = crearDialogo(padre, titulo);
        final java.util.List<T> elegido = new java.util.ArrayList<>();

        DefaultListModel<T> modelo = new DefaultListModel<>();
        opciones.forEach(modelo::addElement);
        JList<T> lista = new JList<>(modelo);
        lista.setCellRenderer(new RenderOpcion<>(principal, detalle));
        lista.setSelectedIndex(0);
        lista.setFixedCellHeight(62);
        lista.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JScrollPane scroll = new JScrollPane(lista);
        scroll.setBorder(BorderFactory.createLineBorder(LINEA));
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setPreferredSize(new Dimension(560, Math.min(5, opciones.size()) * 62 + 4));

        JLabel subtitulo = new JLabel(aclaracion);
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitulo.setForeground(GRIS_TEXTO);
        subtitulo.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        JPanel cuerpo = new JPanel(new BorderLayout());
        cuerpo.setBackground(Color.WHITE);
        cuerpo.setBorder(BorderFactory.createEmptyBorder(16, 20, 10, 20));
        cuerpo.add(subtitulo, BorderLayout.NORTH);
        cuerpo.add(scroll, BorderLayout.CENTER);

        Runnable aceptar = () -> {
            T valor = lista.getSelectedValue();
            if (valor != null) {
                elegido.add(valor);
                d.dispose();
            }
        };
        lista.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    aceptar.run();
                }
            }
        });
        lista.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "aceptar");
        lista.getActionMap().put("aceptar", accion(aceptar));

        JButton cancelar = boton("Cancelar", ROJO, "/img/btn-eliminar.png");
        cancelar.addActionListener(e -> d.dispose());
        JButton seleccionar = boton("Seleccionar", VERDE, "/img/tick.png");
        seleccionar.addActionListener(e -> aceptar.run());

        armar(d, cuerpo, cancelar, seleccionar);
        d.getRootPane().setDefaultButton(seleccionar);
        mostrar(d, padre);
        return elegido.isEmpty() ? null : elegido.get(0);
    }

    private static final class RenderOpcion<T> extends JPanel implements ListCellRenderer<T> {

        private final JLabel nombre = new JLabel();
        private final JLabel detalle = new JLabel();
        private final java.util.function.Function<T, String> textoPrincipal;
        private final java.util.function.Function<T, String> textoDetalle;

        RenderOpcion(java.util.function.Function<T, String> principal, java.util.function.Function<T, String> detalle) {
            this.textoPrincipal = principal;
            this.textoDetalle = detalle;
            setLayout(new BorderLayout(0, 2));
            nombre.setFont(new Font("Segoe UI", Font.BOLD, 16));
            this.detalle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            this.detalle.setForeground(GRIS_TEXTO);
            add(nombre, BorderLayout.CENTER);
            add(this.detalle, BorderLayout.SOUTH);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends T> list, T valor,
                int index, boolean seleccionado, boolean foco) {
            nombre.setText(textoPrincipal.apply(valor));
            detalle.setText(textoDetalle.apply(valor));
            setBackground(seleccionado ? AZUL_SELECCION : Color.WHITE);
            nombre.setForeground(seleccionado ? AZUL : new Color(40, 40, 40));
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, seleccionado ? 4 : 0, 1, 0, seleccionado ? AZUL : LINEA),
                    BorderFactory.createEmptyBorder(8, seleccionado ? 10 : 14, 8, 14)));
            return this;
        }
    }

    static boolean confirmarPago(Component padre, String cliente, int ventas, String metodo,
            String cuotas, String descuentos, boolean descuentoAplicado, String subtotal,
            String intereses, String total) {
        JDialog d = crearDialogo(padre, "Confirmar pago");
        final boolean[] ok = {false};

        JLabel lblCliente = new JLabel(cliente);
        lblCliente.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblCliente.setForeground(AZUL_TEXTO);
        lblCliente.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblVentas = new JLabel(ventas + (ventas == 1 ? " venta pendiente" : " ventas pendientes"));
        lblVentas.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblVentas.setForeground(GRIS_TEXTO);
        lblVentas.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblVentas.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));

        JPanel filas = new JPanel(new GridLayout(0, 1, 0, 0));
        filas.setBackground(Color.WHITE);
        filas.setAlignmentX(Component.LEFT_ALIGNMENT);
        filas.add(fila("Método de pago", metodo, null));
        filas.add(fila("Cuotas", cuotas, null));
        filas.add(fila("Descuentos", descuentos, descuentoAplicado ? VERDE : ROJO));
        filas.add(fila("Subtotal", subtotal, null));
        filas.add(fila("Intereses", intereses, null));

        JPanel caja = new JPanel(new BorderLayout());
        caja.setBackground(AZUL);
        caja.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        caja.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel t1 = new JLabel("TOTAL A PAGAR");
        t1.setFont(new Font("Segoe UI", Font.BOLD, 15));
        t1.setForeground(new Color(200, 215, 230));
        JLabel t2 = new JLabel(total);
        t2.setFont(new Font("Segoe UI", Font.BOLD, 24));
        t2.setForeground(Color.WHITE);
        caja.add(t1, BorderLayout.WEST);
        caja.add(t2, BorderLayout.EAST);

        JLabel aviso = new JLabel("Al confirmar se registra el pago y se descarga el resumen en PDF.");
        aviso.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        aviso.setForeground(GRIS_TEXTO);
        aviso.setAlignmentX(Component.LEFT_ALIGNMENT);
        aviso.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JPanel cuerpo = new JPanel();
        cuerpo.setLayout(new BoxLayout(cuerpo, BoxLayout.Y_AXIS));
        cuerpo.setBackground(Color.WHITE);
        cuerpo.setBorder(BorderFactory.createEmptyBorder(18, 22, 10, 22));
        cuerpo.add(lblCliente);
        cuerpo.add(lblVentas);
        cuerpo.add(filas);
        cuerpo.add(javax.swing.Box.createVerticalStrut(14));
        cuerpo.add(caja);
        cuerpo.add(aviso);

        JButton cancelar = boton("Cancelar", ROJO, "/img/btn-eliminar.png");
        cancelar.addActionListener(e -> d.dispose());
        JButton confirmar = boton("Confirmar pago", VERDE, "/img/tick.png");
        confirmar.addActionListener(e -> {
            ok[0] = true;
            d.dispose();
        });

        armar(d, cuerpo, cancelar, confirmar);
        mostrar(d, padre);
        return ok[0];
    }

    private static JPanel fila(String etiqueta, String valor, Color colorValor) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, LINEA),
                BorderFactory.createEmptyBorder(7, 0, 7, 0)));
        JLabel e = new JLabel(etiqueta);
        e.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        e.setForeground(GRIS_TEXTO);
        JLabel v = new JLabel(valor);
        v.setFont(new Font("Segoe UI", Font.BOLD, 15));
        v.setForeground(colorValor != null ? colorValor : new Color(40, 40, 40));
        p.add(e, BorderLayout.WEST);
        p.add(v, BorderLayout.EAST);
        return p;
    }

    // ------------------------------------------------------------------ comunes

    private static JDialog crearDialogo(Component padre, String titulo) {
        Window w = padre == null ? null : SwingUtilities.getWindowAncestor(padre);
        if (padre instanceof Window) {
            w = (Window) padre;
        }
        JDialog d = new JDialog(w, titulo, java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        d.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        d.setResizable(false);
        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(Color.WHITE);
        raiz.setBorder(BorderFactory.createLineBorder(AZUL, 1));
        JLabel encabezado = new JLabel("  " + titulo.toUpperCase());
        encabezado.setOpaque(true);
        encabezado.setBackground(AZUL);
        encabezado.setForeground(Color.WHITE);
        encabezado.setFont(new Font("Segoe UI", Font.BOLD | Font.ITALIC, 18));
        encabezado.setPreferredSize(new Dimension(10, 50));
        encabezado.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        raiz.add(encabezado, BorderLayout.NORTH);
        d.setContentPane(raiz);
        // Escape cierra
        raiz.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "cerrar");
        raiz.getActionMap().put("cerrar", accion(d::dispose));
        return d;
    }

    private static void armar(JDialog d, JComponent cuerpo, JButton... botones) {
        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pie.setBackground(Color.WHITE);
        pie.setBorder(BorderFactory.createEmptyBorder(8, 20, 18, 12));
        for (JButton b : botones) {
            pie.add(b);
        }
        d.getContentPane().add(cuerpo, BorderLayout.CENTER);
        d.getContentPane().add(pie, BorderLayout.SOUTH);
    }

    private static void mostrar(JDialog d, Component padre) {
        d.pack();
        d.setMinimumSize(new Dimension(Math.max(480, d.getWidth()), d.getHeight()));
        d.setLocationRelativeTo(padre);
        d.setVisible(true);
    }

    private static JButton boton(String texto, Color fondo, String icono) {
        JButton b = new JButton(" " + texto);
        try {
            b.setIcon(new ImageIcon(DialogosPagoCC.class.getResource(icono)));
        } catch (Exception ignorada) {
        }
        b.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        b.setBackground(fondo);
        b.setForeground(Color.WHITE);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(Math.max(170, b.getPreferredSize().width + 20), 40));
        return b;
    }

    private static javax.swing.Action accion(Runnable r) {
        return new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                r.run();
            }
        };
    }

    private static String texto(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }
}
