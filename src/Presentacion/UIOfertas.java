package Presentacion;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.Insets;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

final class UIOfertas {

    static final Color NAVY = new Color(20, 52, 83);
    static final Color TITULAR = new Color(13, 48, 66);
    static final Color CELESTE = new Color(34, 153, 200);
    static final Color VERDE = new Color(33, 112, 69);
    static final Color ROJO = new Color(122, 32, 32);
    static final Color CLARO = new Color(158, 192, 202);
    static final Color GRIS = new Color(110, 117, 128);
    static final Color BORDE = new Color(214, 221, 230);
    static final Color FONDO = new Color(246, 248, 251);
    static final Color DESHABILITADO = new Color(196, 202, 210);
    static final Color TEXTO = new Color(51, 51, 51);
    static final Font TITULO = new Font("Microsoft JhengHei", Font.BOLD, 18);
    static final Font ETIQUETA = new Font("Microsoft JhengHei", Font.BOLD, 14);
    static final Font NORMAL = new Font("Segoe UI", Font.PLAIN, 14);
    static final Font CHICA = new Font("Segoe UI", Font.PLAIN, 12);
    static final Locale AR = Locale.forLanguageTag("es-AR");
    static final DateTimeFormatter DIA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private UIOfertas() {
    }

    static JPanel tarjeta() {
        JPanel p = new Tarjeta();
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE), BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        return p;
    }

    private static final class Tarjeta extends JPanel implements javax.swing.Scrollable {

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(java.awt.Rectangle r, int o, int d) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(java.awt.Rectangle r, int o, int d) {
            return Math.max(16, r.height - 32);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return getParent() instanceof javax.swing.JViewport v && v.getHeight() > getPreferredSize().height;
        }
    }

    static JLabel titulo(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(TITULO);
        l.setForeground(TITULAR);
        return l;
    }

    static JLabel etiqueta(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(ETIQUETA);
        l.setForeground(TEXTO);
        return l;
    }

    static JLabel ayuda(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(CHICA);
        l.setForeground(GRIS);
        return l;
    }

    static JTextField campo() {
        JTextField t = new JTextField();
        t.setFont(NORMAL);
        t.setPreferredSize(new Dimension(10, 30));
        return t;
    }

    static JButton boton(String texto, Color fondo) {
        return boton(texto, fondo, null);
    }

    static JButton boton(String texto, Color fondo, String icono) {
        JButton b = new JButton(texto);
        b.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        b.setBackground(fondo);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        b.setContentAreaFilled(true);
        b.setOpaque(true);
        b.setIconTextGap(8);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        if (icono != null) {
            b.setIcon(icono(icono, 20));
        }
        return b;
    }

    static JButton botonSecundario(String texto) {
        return botonSecundario(texto, null);
    }

    static JButton botonSecundario(String texto, String icono) {
        JButton b = boton(texto, CLARO, icono);
        b.setForeground(TEXTO);
        return b;
    }

    static javax.swing.Icon icono(String recurso, int alto) {
        java.net.URL url = UIOfertas.class.getResource(recurso);
        if (url == null) {
            return null;
        }
        javax.swing.ImageIcon original = new javax.swing.ImageIcon(url);
        if (original.getIconHeight() <= alto) {
            return original;
        }
        int ancho = Math.max(1, original.getIconWidth() * alto / original.getIconHeight());
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(ancho, alto, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        java.awt.Graphics2D g = img.createGraphics();
        g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION, java.awt.RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(java.awt.RenderingHints.KEY_RENDERING, java.awt.RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(original.getImage(), 0, 0, ancho, alto, null);
        g.dispose();
        return new javax.swing.ImageIcon(img);
    }

    static JPanel fila(int alineacion, Component... componentes) {
        JPanel p = new JPanel(new FlowLayout(alineacion, 8, 0));
        p.setOpaque(false);
        for (Component c : componentes) {
            p.add(c);
        }
        return p;
    }

    static GridBagConstraints renglon(int y, Insets margen) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = y;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.NORTHWEST;
        g.insets = margen;
        return g;
    }

    static void estilizar(JTable t) {
        t.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        t.setRowHeight(34);
        DefaultTableCellRenderer centrado = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tabla, Object v, boolean s, boolean f, int fila, int col) {
                super.getTableCellRendererComponent(tabla, v, s, f, fila, col);
                setHorizontalAlignment(SwingConstants.CENTER);
                setToolTipText(tabla.getToolTipText() == null && v != null && !String.valueOf(v).isEmpty() ? String.valueOf(v) : null);
                return this;
            }
        };
        t.setDefaultRenderer(Object.class, centrado);
        t.setDefaultRenderer(String.class, centrado);
        t.setDefaultRenderer(Integer.class, centrado);
        t.setShowVerticalLines(false);
        t.setGridColor(new Color(232, 236, 241));
        t.setSelectionBackground(new Color(216, 234, 248));
        t.setSelectionForeground(TEXTO);
        t.setFillsViewportHeight(true);
        t.setAutoCreateRowSorter(false);
        JTableHeader h = t.getTableHeader();
        h.setReorderingAllowed(false);
        h.setFont(new Font("Segoe UI", Font.BOLD, 15));
        h.setBackground(NAVY);
        h.setForeground(Color.WHITE);
        h.setPreferredSize(new Dimension(10, 38));
        DefaultTableCellRenderer encabezado = new DefaultTableCellRenderer();
        encabezado.setBackground(NAVY);
        encabezado.setForeground(Color.WHITE);
        encabezado.setFont(new Font("Segoe UI", Font.BOLD, 15));
        encabezado.setHorizontalAlignment(SwingConstants.CENTER);
        h.setDefaultRenderer(encabezado);
    }

    static JComponent conBorde(JComponent c) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(c);
        return p;
    }

    static String pesos(double v) {
        return NumberFormat.getCurrencyInstance(AR).format(v);
    }

    static String dia(LocalDate d) {
        return d == null ? "" : d.format(DIA);
    }

    static String vigencia(LocalDate desde, LocalDate hasta) {
        if (hasta == null) {
            return dia(desde) + " · sin fin";
        }
        return dia(desde) + " al " + dia(hasta);
    }

    static String estado(boolean activa, LocalDate desde, LocalDate hasta) {
        LocalDate hoy = LocalDate.now();
        if (!activa) {
            return "Inactiva";
        }
        if (desde != null && desde.isAfter(hoy)) {
            return "Programada";
        }
        if (hasta != null && hasta.isBefore(hoy)) {
            return "Vencida";
        }
        return "Vigente";
    }

    static Color colorEstado(String estado) {
        return switch (estado) {
            case "Vigente" -> VERDE;
            case "Programada" -> CELESTE;
            default -> GRIS;
        };
    }

    static LocalDate aLocal(Date d) {
        return d == null ? null : d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    static Date aDate(LocalDate d) {
        return d == null ? null : Date.from(d.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    static Double leerImporte(String texto) {
        if (texto == null) {
            return null;
        }
        String t = texto.replace("$", "").replace(" ", "").replace("\u00a0", "").trim();
        if (t.isEmpty()) {
            return null;
        }
        if (t.contains(",")) {
            t = t.replace(".", "").replace(",", ".");
        } else if (t.matches("\\d{1,3}(\\.\\d{3})+")) {
            t = t.replace(".", "");
        }
        if (!t.matches("\\d+(\\.\\d{1,2})?")) {
            return null;
        }
        return new BigDecimal(t).doubleValue();
    }

    static void error(Component padre, Exception e) {
        String msg = e instanceof IllegalArgumentException ? e.getMessage()
                : "No se pudo guardar en la base de datos. Intente nuevamente.";
        JOptionPane.showMessageDialog(padre, msg, "Ofertas y promociones",
                e instanceof IllegalArgumentException ? JOptionPane.WARNING_MESSAGE : JOptionPane.ERROR_MESSAGE);
    }

    static void mostrarCartel(Component padre, String titulo, String destacado, String detalle) {
        javax.swing.JDialog dialogo = new javax.swing.JDialog(javax.swing.SwingUtilities.getWindowAncestor(padre),
                "Cartel - " + titulo, java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        JPanel cartel = new JPanel();
        cartel.setLayout(new javax.swing.BoxLayout(cartel, javax.swing.BoxLayout.Y_AXIS));
        cartel.setBackground(Color.WHITE);
        cartel.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        JLabel encabezado = centrado("¡OFERTA IMPERDIBLE!", new Font("Segoe UI", Font.BOLD, 24), new Color(220, 38, 38));
        JLabel nombre = centrado("<html><div style='text-align:center;width:360px'>" + escapar(titulo.toUpperCase(AR))
                + "</div></html>", new Font("Segoe UI", Font.BOLD, 18), TEXTO);
        JLabel grande = centrado(destacado, new Font("Segoe UI", Font.BOLD, 44), new Color(37, 99, 235));
        JLabel chico = centrado("<html><div style='text-align:center;width:360px'>" + escapar(detalle)
                + "</div></html>", NORMAL, GRIS);
        for (JComponent c : new JComponent[]{encabezado, nombre, grande, chico}) {
            cartel.add(c);
            cartel.add(javax.swing.Box.createVerticalStrut(12));
        }
        JButton imprimir = boton("Imprimir cartel", NAVY);
        imprimir.addActionListener(e -> {
            java.awt.print.PrinterJob job = java.awt.print.PrinterJob.getPrinterJob();
            job.setJobName("Cartel " + titulo);
            job.setPrintable((g, formato, pagina) -> {
                if (pagina > 0) {
                    return java.awt.print.Printable.NO_SUCH_PAGE;
                }
                java.awt.Graphics2D g2 = (java.awt.Graphics2D) g;
                g2.translate(formato.getImageableX(), formato.getImageableY());
                double escala = Math.min(1, formato.getImageableWidth() / Math.max(1, cartel.getWidth()));
                g2.scale(escala, escala);
                cartel.printAll(g2);
                return java.awt.print.Printable.PAGE_EXISTS;
            });
            if (job.printDialog()) {
                try {
                    job.print();
                } catch (java.awt.print.PrinterException ex) {
                    JOptionPane.showMessageDialog(dialogo, "No se pudo imprimir: " + ex.getMessage(),
                            "Imprimir", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        JPanel contenido = new JPanel(new BorderLayout());
        contenido.setBackground(Color.WHITE);
        contenido.add(cartel, BorderLayout.CENTER);
        JPanel pie = fila(FlowLayout.CENTER, imprimir);
        pie.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));
        contenido.add(pie, BorderLayout.SOUTH);
        dialogo.setContentPane(contenido);
        dialogo.pack();
        dialogo.setLocationRelativeTo(padre);
        dialogo.setVisible(true);
    }

    static boolean confirmarResumen(Component padre, String titulo, String encabezado, String[] columnas,
            java.util.List<Object[]> filas, int[] anchos, int primeraNumerica, int destacada, String pie, String textoConfirmar) {
        javax.swing.JDialog dialogo = new javax.swing.JDialog(javax.swing.SwingUtilities.getWindowAncestor(padre),
                titulo, java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        boolean[] confirmado = {false};
        javax.swing.table.DefaultTableModel modelo = new javax.swing.table.DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int f, int c) {
                return false;
            }
        };
        filas.forEach(modelo::addRow);
        JTable tabla = new JTable(modelo);
        estilizar(tabla);
        tabla.setRowSelectionAllowed(false);
        DefaultTableCellRenderer derecha = new DefaultTableCellRenderer();
        derecha.setHorizontalAlignment(SwingConstants.CENTER);
        DefaultTableCellRenderer destacado = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int fila, int col) {
                super.getTableCellRendererComponent(t, v, s, f, fila, col);
                setHorizontalAlignment(SwingConstants.CENTER);
                setForeground(VERDE);
                setFont(new Font("Segoe UI", Font.BOLD, 15));
                return this;
            }
        };
        for (int i = 0; i < columnas.length; i++) {
            if (anchos != null && i < anchos.length) {
                tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
            }
            if (i >= primeraNumerica) {
                tabla.getColumnModel().getColumn(i).setCellRenderer(i == destacada ? destacado : derecha);
            }
        }
        JLabel cabecera = new JLabel("<html>" + encabezado + "</html>");
        cabecera.setFont(NORMAL);
        cabecera.setForeground(TEXTO);
        JLabel nombre = titulo(titulo);
        JPanel arriba = new JPanel(new BorderLayout(0, 6));
        arriba.setOpaque(false);
        arriba.add(nombre, BorderLayout.NORTH);
        arriba.add(cabecera, BorderLayout.CENTER);
        javax.swing.JScrollPane sp = new javax.swing.JScrollPane(tabla);
        sp.setBorder(BorderFactory.createLineBorder(BORDE));
        sp.getViewport().setBackground(Color.WHITE);
        JLabel resumen = new JLabel("<html>" + pie + "</html>");
        resumen.setFont(new Font("Segoe UI", Font.BOLD, 14));
        resumen.setForeground(TITULAR);
        JButton volver = botonSecundario("Volver a editar", "/img/rehacer.png");
        JButton confirmar = boton(textoConfirmar, VERDE, "/img/tick.png");
        volver.addActionListener(e -> dialogo.dispose());
        confirmar.addActionListener(e -> {
            confirmado[0] = true;
            dialogo.dispose();
        });
        JPanel abajo = new JPanel(new BorderLayout(0, 10));
        abajo.setOpaque(false);
        abajo.add(resumen, BorderLayout.NORTH);
        abajo.add(fila(FlowLayout.RIGHT, volver, confirmar), BorderLayout.SOUTH);
        JPanel contenido = new JPanel(new BorderLayout(0, 12));
        contenido.setBackground(Color.WHITE);
        contenido.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        contenido.add(arriba, BorderLayout.NORTH);
        contenido.add(sp, BorderLayout.CENTER);
        contenido.add(abajo, BorderLayout.SOUTH);
        dialogo.setContentPane(contenido);
        dialogo.getRootPane().setDefaultButton(confirmar);
        dialogo.setSize(820, Math.min(660, 280 + Math.max(3, Math.min(filas.size(), 12)) * 34));
        dialogo.setLocationRelativeTo(padre);
        dialogo.setVisible(true);
        return confirmado[0];
    }

    private static JLabel centrado(String texto, Font f, Color c) {
        JLabel l = new JLabel(texto, SwingConstants.CENTER);
        l.setFont(f);
        l.setForeground(c);
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        return l;
    }

    static String escapar(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
