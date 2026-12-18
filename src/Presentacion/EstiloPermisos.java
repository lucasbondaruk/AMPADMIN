package Presentacion;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;

final class EstiloPermisos {

    static final Color FONDO = new Color(243, 246, 250);
    static final Color NAVY = new Color(20, 52, 83);
    static final Color CELESTE = new Color(0, 102, 153);
    static final Color BORDE = new Color(218, 225, 234);
    static final Color TEXTO = new Color(33, 41, 52);
    static final Color TEXTO_SUAVE = new Color(104, 115, 130);
    static final Color VERDE = new Color(46, 139, 87);
    static final Color CAMPO_SOLO_LECTURA = new Color(244, 247, 250);
    static final String FUENTE = "Segoe UI";

    record Roles(JPanel pantalla, JLabel titulo, JComboBox<?> rol, JTextField descripcion, JPanel modulos,
            JScrollPane scroll, JButton descartar, JButton guardar, JButton volver) {
    }

    record Accesos(JPanel pantalla, JLabel titulo, JTextField buscar, JComboBox<?> usuario, JTextField mail,
            JComboBox<?> rol, JTextField rolActual, JLabel nota, JPanel modulos, JScrollPane scroll,
            JButton descartar, JButton guardar, JButton volver) {
    }

    private EstiloPermisos() {
    }

    static void aplicar(Roles r, Accesos a) {
        roles(r);
        accesos(a);
    }

    private static void roles(Roles r) {
        JPanel pantalla = r.pantalla();
        pantalla.removeAll();
        pantalla.setLayout(new BorderLayout());
        pantalla.setBackground(FONDO);

        pantalla.add(encabezado(r.titulo(), "Roles y permisos",
                "Definí qué puede hacer cada rol. Los cambios se aplican a todos los usuarios que tengan ese rol.",
                CELESTE), BorderLayout.NORTH);

        Tarjeta seleccion = new Tarjeta(CELESTE);
        seleccion.setLayout(new GridBagLayout());
        seleccion.setBorder(BorderFactory.createEmptyBorder(14, 22, 14, 18));
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 0;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(0, 0, 0, 10);
        seleccion.add(etiqueta("Rol"), c);
        estiloCombo(r.rol());
        r.rol().setPreferredSize(new Dimension(220, 34));
        c.insets = new Insets(0, 0, 0, 28);
        seleccion.add(r.rol(), c);
        c.insets = new Insets(0, 0, 0, 10);
        seleccion.add(etiqueta("Descripción"), c);
        estiloCampo(r.descripcion(), false);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.insets = new Insets(0, 0, 0, 0);
        seleccion.add(r.descripcion(), c);

        JPanel cuerpo = new JPanel(new BorderLayout(0, 14));
        cuerpo.setOpaque(false);
        cuerpo.setBorder(BorderFactory.createEmptyBorder(16, 20, 12, 20));
        cuerpo.add(seleccion, BorderLayout.NORTH);

        JPanel zona = new JPanel(new BorderLayout(0, 8));
        zona.setOpaque(false);
        zona.add(tituloSeccion("Permisos por módulo",
                "Marcá el módulo y elegí qué secciones puede usar el rol."), BorderLayout.NORTH);
        zona.add(grillaModulos(r.modulos(), r.scroll(), 4, CELESTE), BorderLayout.CENTER);
        cuerpo.add(zona, BorderLayout.CENTER);
        pantalla.add(cuerpo, BorderLayout.CENTER);

        pantalla.add(pie(r.volver(), r.descartar(), r.guardar(), null), BorderLayout.SOUTH);
        pantalla.revalidate();
    }

    private static void accesos(Accesos a) {
        JPanel pantalla = a.pantalla();
        pantalla.removeAll();
        pantalla.setLayout(new BorderLayout());
        pantalla.setBackground(FONDO);

        pantalla.add(encabezado(a.titulo(), "Accesos por usuario",
                "Ajustá los permisos de una persona en particular, partiendo de la plantilla de su rol.",
                NAVY), BorderLayout.NORTH);

        Tarjeta lateral = new Tarjeta(NAVY);
        lateral.setLayout(new BoxLayout(lateral, BoxLayout.Y_AXIS));
        lateral.setBorder(BorderFactory.createEmptyBorder(16, 22, 16, 18));
        lateral.setPreferredSize(new Dimension(300, 10));

        lateral.add(subtitulo("Usuario"));
        lateral.add(Box.createVerticalStrut(10));
        estiloCampo(a.buscar(), true);
        a.buscar().setToolTipText("Escribí parte del nombre de usuario o del mail");
        lateral.add(campoConEtiqueta("Buscar", a.buscar()));
        estiloCombo(a.usuario());
        lateral.add(campoConEtiqueta("Usuario", a.usuario()));
        estiloCampo(a.mail(), false);
        lateral.add(campoConEtiqueta("Mail", a.mail()));
        lateral.add(Box.createVerticalStrut(6));
        lateral.add(separador());
        lateral.add(Box.createVerticalStrut(12));
        lateral.add(subtitulo("Rol"));
        lateral.add(Box.createVerticalStrut(10));
        estiloCombo(a.rol());
        lateral.add(campoConEtiqueta("Rol asignado", a.rol()));
        estiloCampo(a.rolActual(), false);
        lateral.add(campoConEtiqueta("Rol actual", a.rolActual()));
        lateral.add(Box.createVerticalStrut(6));
        lateral.add(nota(a.nota()));
        lateral.add(Box.createVerticalGlue());

        JPanel zona = new JPanel(new BorderLayout(0, 8));
        zona.setOpaque(false);
        zona.add(tituloSeccion("Permisos del usuario",
                "Los cambios afectan solo a este usuario; el rol no se modifica."), BorderLayout.NORTH);
        zona.add(grillaModulos(a.modulos(), a.scroll(), 3, NAVY), BorderLayout.CENTER);

        JPanel cuerpo = new JPanel(new BorderLayout(16, 0));
        cuerpo.setOpaque(false);
        cuerpo.setBorder(BorderFactory.createEmptyBorder(16, 20, 12, 20));
        cuerpo.add(lateral, BorderLayout.WEST);
        cuerpo.add(zona, BorderLayout.CENTER);
        pantalla.add(cuerpo, BorderLayout.CENTER);

        pantalla.add(pie(a.volver(), a.descartar(), a.guardar(), "Los permisos personalizados reemplazan a los del rol."),
                BorderLayout.SOUTH);
        pantalla.revalidate();
    }

    private static JComponent encabezado(JLabel titulo, String texto, String descripcion, Color acento) {
        JPanel banda = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(acento);
                g.fillRect(0, getHeight() - 4, getWidth(), 4);
            }
        };
        banda.setBackground(NAVY);
        banda.setBorder(BorderFactory.createEmptyBorder(12, 24, 16, 24));
        titulo.setText(texto);
        titulo.setOpaque(false);
        titulo.setHorizontalAlignment(SwingConstants.LEFT);
        titulo.setFont(new Font(FUENTE, Font.BOLD, 22));
        titulo.setForeground(Color.WHITE);
        JLabel bajada = new JLabel(descripcion);
        bajada.setFont(new Font(FUENTE, Font.PLAIN, 13));
        bajada.setForeground(new Color(196, 214, 232));
        banda.add(titulo, BorderLayout.NORTH);
        banda.add(bajada, BorderLayout.SOUTH);
        return banda;
    }

    private static JComponent tituloSeccion(String titulo, String ayuda) {
        JPanel p = new JPanel(new BorderLayout(10, 0));
        p.setOpaque(false);
        JLabel t = new JLabel(titulo);
        t.setFont(new Font(FUENTE, Font.BOLD, 16));
        t.setForeground(TEXTO);
        JLabel h = new JLabel(ayuda);
        h.setFont(new Font(FUENTE, Font.PLAIN, 13));
        h.setForeground(TEXTO_SUAVE);
        p.add(t, BorderLayout.WEST);
        p.add(h, BorderLayout.CENTER);
        return p;
    }

    private static JScrollPane grillaModulos(JPanel modulos, JScrollPane scroll, int columnas, Color acento) {
        List<Component> tarjetas = new ArrayList<>();
        for (Component modulo : modulos.getComponents()) {
            if (modulo instanceof JPanel panel) {
                tarjetas.add(tarjetaModulo(panel, acento));
            }
        }
        Grilla grilla = new Grilla(columnas);
        for (Component t : tarjetas) {
            grilla.add(t);
        }
        scroll.setViewportView(grilla);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        return scroll;
    }

    private static Component tarjetaModulo(JPanel modulo, Color acento) {
        List<JCheckBox> checks = new ArrayList<>();
        for (Component c : modulo.getComponents()) {
            if (c instanceof JCheckBox chk) {
                checks.add(chk);
            }
        }
        modulo.removeAll();
        Tarjeta tarjeta = new Tarjeta(acento);
        tarjeta.setLayout(new BorderLayout(0, 8));
        tarjeta.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 14));
        if (checks.isEmpty()) {
            return tarjeta;
        }
        JCheckBox principal = checks.get(0);
        estiloCheck(principal, true);
        List<JCheckBox> secciones = checks.subList(1, checks.size());

        JLabel contador = new JLabel();
        contador.setFont(new Font(FUENTE, Font.BOLD, 12));
        contador.setHorizontalAlignment(SwingConstants.RIGHT);
        JPanel cabecera = new JPanel(new BorderLayout(8, 0));
        cabecera.setOpaque(false);
        cabecera.add(principal, BorderLayout.CENTER);
        cabecera.add(contador, BorderLayout.EAST);
        cabecera.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDE), BorderFactory.createEmptyBorder(0, 0, 8, 0)));
        tarjeta.add(cabecera, BorderLayout.NORTH);

        JPanel lista = new JPanel();
        lista.setOpaque(false);
        lista.setLayout(new BoxLayout(lista, BoxLayout.Y_AXIS));
        if (secciones.isEmpty()) {
            JLabel completo = new JLabel("Acceso a todo el módulo");
            completo.setFont(new Font(FUENTE, Font.ITALIC, 13));
            completo.setForeground(TEXTO_SUAVE);
            completo.setBorder(BorderFactory.createEmptyBorder(2, 4, 0, 0));
            lista.add(completo);
        } else {
            for (JCheckBox chk : secciones) {
                estiloCheck(chk, false);
                chk.setBorder(BorderFactory.createEmptyBorder(2, 14, 2, 0));
                lista.add(chk);
            }
        }
        tarjeta.add(lista, BorderLayout.CENTER);

        Runnable actualizar = () -> {
            long marcadas = secciones.stream().filter(AbstractButton::isSelected).count();
            if (secciones.isEmpty()) {
                contador.setText(principal.isSelected() ? "Habilitado" : "Sin acceso");
            } else {
                contador.setText(marcadas + " de " + secciones.size());
            }
            contador.setForeground(principal.isSelected() ? acento : TEXTO_SUAVE);
            tarjeta.setActivo(principal.isSelected());
        };
        for (JCheckBox chk : checks) {
            chk.addItemListener(e -> actualizar.run());
            chk.addPropertyChangeListener("enabled", e -> actualizar.run());
        }
        actualizar.run();
        return tarjeta;
    }

    private static JComponent pie(JButton volver, JButton descartar, JButton guardar, String aclaracion) {
        JPanel pie = new JPanel(new BorderLayout());
        pie.setBackground(Color.WHITE);
        pie.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDE),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)));
        boton(volver, "←  Volver", Color.WHITE, TEXTO_SUAVE, BORDE);
        JPanel izquierda = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        izquierda.setOpaque(false);
        izquierda.add(volver);
        if (aclaracion != null) {
            JLabel a = new JLabel(aclaracion);
            a.setFont(new Font(FUENTE, Font.PLAIN, 12));
            a.setForeground(TEXTO_SUAVE);
            a.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 0));
            izquierda.add(a);
        }
        boton(descartar, "Descartar cambios", Color.WHITE, NAVY, new Color(170, 184, 200));
        boton(guardar, "Guardar cambios", VERDE, Color.WHITE, VERDE);
        guardar.setFont(new Font(FUENTE, Font.BOLD, 14));
        JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        derecha.setOpaque(false);
        derecha.add(descartar);
        derecha.add(guardar);
        pie.add(izquierda, BorderLayout.WEST);
        pie.add(derecha, BorderLayout.EAST);
        return pie;
    }

    private static void boton(JButton b, String texto, Color fondo, Color letra, Color borde) {
        b.setText(texto);
        b.setFont(new Font(FUENTE, Font.PLAIN, 14));
        b.setForeground(letra);
        b.setBackground(fondo);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setBorderPainted(true);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(borde, 1, true),
                BorderFactory.createEmptyBorder(7, 18, 7, 18)));
        b.setPreferredSize(null);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        Color hover = fondo.equals(Color.WHITE) ? new Color(236, 241, 247) : fondo.darker();
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                if (b.isEnabled()) {
                    b.setBackground(hover);
                }
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                b.setBackground(fondo);
            }
        });
    }

    private static void estiloCheck(JCheckBox chk, boolean principal) {
        chk.setOpaque(false);
        chk.setFocusPainted(false);
        chk.setFont(new Font(FUENTE, principal ? Font.BOLD : Font.PLAIN, principal ? 15 : 14));
        chk.setForeground(principal ? TEXTO : new Color(55, 65, 78));
        chk.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        chk.setIconTextGap(8);
    }

    private static void estiloCombo(JComboBox<?> combo) {
        combo.setFont(new Font(FUENTE, Font.PLAIN, 14));
        combo.setBackground(Color.WHITE);
        combo.setPreferredSize(new Dimension(combo.getPreferredSize().width, 34));
        combo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        combo.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private static void estiloCampo(JTextField campo, boolean editable) {
        campo.setFont(new Font(FUENTE, Font.PLAIN, 14));
        campo.setBackground(editable ? Color.WHITE : CAMPO_SOLO_LECTURA);
        campo.setForeground(TEXTO);
        campo.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDE, 1, true),
                BorderFactory.createEmptyBorder(5, 9, 5, 9)));
        campo.setPreferredSize(new Dimension(campo.getPreferredSize().width, 34));
        campo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
    }

    private static JLabel etiqueta(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(new Font(FUENTE, Font.BOLD, 13));
        l.setForeground(TEXTO_SUAVE);
        return l;
    }

    private static JLabel subtitulo(String texto) {
        JLabel l = new JLabel(texto.toUpperCase());
        l.setFont(new Font(FUENTE, Font.BOLD, 12));
        l.setForeground(NAVY);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private static JComponent campoConEtiqueta(String texto, JComponent campo) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(etiqueta(texto), BorderLayout.NORTH);
        p.add(campo, BorderLayout.CENTER);
        p.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 66));
        return p;
    }

    private static JComponent separador() {
        JPanel s = new JPanel();
        s.setBackground(BORDE);
        s.setAlignmentX(Component.LEFT_ALIGNMENT);
        s.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        s.setPreferredSize(new Dimension(10, 1));
        return s;
    }

    private static JComponent nota(JLabel nota) {
        nota.setFont(new Font(FUENTE, Font.ITALIC, 13));
        nota.setAlignmentX(Component.LEFT_ALIGNMENT);
        nota.setVerticalAlignment(SwingConstants.TOP);
        ajustarNota(nota);
        nota.addPropertyChangeListener("text", e -> ajustarNota(nota));
        JPanel caja = new JPanel(new BorderLayout());
        caja.setBackground(new Color(238, 244, 250));
        caja.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 3, 0, 0, CELESTE),
                BorderFactory.createEmptyBorder(8, 10, 8, 8)));
        caja.setAlignmentX(Component.LEFT_ALIGNMENT);
        caja.add(nota, BorderLayout.CENTER);
        caja.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));
        return caja;
    }

    private static void ajustarNota(JLabel nota) {
        String texto = nota.getText();
        if (texto == null || texto.isEmpty() || texto.startsWith("<html>")) {
            return;
        }
        String seguro = texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        nota.setText("<html><div style='width:220px'>" + seguro + "</div></html>");
    }

    static final class Tarjeta extends JPanel {

        private final Color acento;
        private boolean activo = true;

        Tarjeta(Color acento) {
            this.acento = acento;
            setOpaque(false);
        }

        void setActivo(boolean activo) {
            this.activo = activo;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth() - 1;
                int h = getHeight() - 1;
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, w, h, 14, 14);
                g2.setColor(activo ? acento : new Color(200, 208, 218));
                g2.fillRoundRect(0, 0, 8, h, 8, 8);
                g2.setColor(Color.WHITE);
                g2.fillRect(5, 0, 6, h + 1);
                g2.setColor(BORDE);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, w, h, 14, 14);
            } finally {
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }

    static final class Grilla extends JPanel implements Scrollable {

        private static final int ANCHO_MINIMO_TARJETA = 250;
        private final int maximoColumnas;

        Grilla(int columnas) {
            super(new GridLayout(0, columnas, 14, 14));
            this.maximoColumnas = columnas;
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
        }

        @Override
        public void doLayout() {
            GridLayout grilla = (GridLayout) getLayout();
            int columnas = Math.max(1, Math.min(maximoColumnas, (getWidth() + 14) / (ANCHO_MINIMO_TARJETA + 14)));
            if (getWidth() > 0 && grilla.getColumns() != columnas) {
                grilla.setColumns(columnas);
                javax.swing.SwingUtilities.invokeLater(this::revalidate);
            }
            super.doLayout();
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visible, int orientacion, int direccion) {
            return 18;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visible, int orientacion, int direccion) {
            return visible.height - 36;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
}
