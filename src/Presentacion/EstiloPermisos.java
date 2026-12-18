package Presentacion;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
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
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;

/**
 * Diseño de las pantallas Roles y Accesos con el mismo lenguaje visual que el resto
 * de Configuración (Personal, Mi Negocio): banda azul con el título centrado, fondo
 * celeste claro, secciones blancas con borde titulado, campos con etiqueta en el borde
 * y botones planos de color con ícono.
 */
final class EstiloPermisos {

    // Paleta tomada de PPanelAMP
    static final Color FONDO = new Color(236, 255, 253);
    static final Color AZUL = new Color(11, 55, 86);
    static final Color CELESTE = new Color(0, 102, 153);
    static final Color TEXTO = new Color(51, 51, 51);
    static final Color GRIS = new Color(153, 153, 153);
    static final Color GRIS_CLARO = new Color(204, 204, 204);
    static final Color CAMPO_SOLO_LECTURA = new Color(240, 240, 240);
    static final Color BTN_VOLVER = new Color(117, 41, 27);
    static final Color BTN_DESCARTAR = new Color(102, 153, 255);
    static final Color BTN_GUARDAR = new Color(32, 143, 61);
    static final String FUENTE = "Segoe UI";

    private static final int MARGEN = 60;
    private static final int ALTO_CAMPO = 60;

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

    // ------------------------------------------------------------------ ROLES

    private static void roles(Roles r) {
        JPanel pantalla = prepararPantalla(r.pantalla(), r.titulo(), "ROLES");

        JPanel seleccion = seccion("SELECCIONAR ROL");
        seleccion.setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, 0, 0, 14);
        estiloCombo(r.rol(), "Rol:");
        r.rol().setPreferredSize(new Dimension(280, ALTO_CAMPO));
        seleccion.add(r.rol(), c);
        c.weightx = 1;
        c.insets = new Insets(0, 0, 0, 0);
        estiloCampo(r.descripcion(), "Descripción:", false);
        seleccion.add(r.descripcion(), c);

        JPanel permisos = seccion("PERMISOS DEL ROL");
        permisos.setLayout(new BorderLayout(0, 8));
        permisos.add(ayuda("Tildá el módulo y elegí qué secciones puede usar el rol. "
                + "Los cambios se aplican a todos los usuarios con ese rol."), BorderLayout.NORTH);
        permisos.add(grillaModulos(r.modulos(), r.scroll(), 4), BorderLayout.CENTER);

        JPanel cuerpo = cuerpo();
        cuerpo.add(seleccion, BorderLayout.NORTH);
        cuerpo.add(permisos, BorderLayout.CENTER);
        pantalla.add(cuerpo, BorderLayout.CENTER);
        pantalla.add(pie(r.volver(), r.descartar(), r.guardar(), null), BorderLayout.SOUTH);
        pantalla.revalidate();
    }

    // ---------------------------------------------------------------- ACCESOS

    private static void accesos(Accesos a) {
        JPanel pantalla = prepararPantalla(a.pantalla(), a.titulo(), "ACCESOS");

        JPanel datos = seccion("DATOS DEL USUARIO");
        datos.setLayout(new BoxLayout(datos, BoxLayout.Y_AXIS));
        datos.setPreferredSize(new Dimension(330, 10));
        estiloCampo(a.buscar(), "Buscar usuario:", true);
        a.buscar().setToolTipText("Escribí parte del nombre de usuario o del mail");
        datos.add(fila(a.buscar()));
        estiloCombo(a.usuario(), "Usuario:");
        datos.add(fila(a.usuario()));
        estiloCampo(a.mail(), "Mail:", false);
        datos.add(fila(a.mail()));
        estiloCombo(a.rol(), "Rol asignado:");
        datos.add(fila(a.rol()));
        estiloCampo(a.rolActual(), "Rol actual:", false);
        datos.add(fila(a.rolActual()));
        datos.add(Box.createVerticalStrut(4));
        datos.add(nota(a.nota()));
        datos.add(Box.createVerticalGlue());

        JPanel permisos = seccion("PERMISOS DEL USUARIO");
        permisos.setLayout(new BorderLayout(0, 8));
        permisos.add(ayuda("Los cambios afectan solo a este usuario; el rol no se modifica."), BorderLayout.NORTH);
        permisos.add(grillaModulos(a.modulos(), a.scroll(), 3), BorderLayout.CENTER);

        JPanel cuerpo = cuerpo();
        ((BorderLayout) cuerpo.getLayout()).setHgap(14);
        cuerpo.add(datos, BorderLayout.WEST);
        cuerpo.add(permisos, BorderLayout.CENTER);
        pantalla.add(cuerpo, BorderLayout.CENTER);
        pantalla.add(pie(a.volver(), a.descartar(), a.guardar(),
                "Los permisos personalizados reemplazan a los del rol."), BorderLayout.SOUTH);
        pantalla.revalidate();
    }

    // ------------------------------------------------------- estructura común

    private static JPanel prepararPantalla(JPanel pantalla, JLabel titulo, String texto) {
        pantalla.removeAll();
        pantalla.setLayout(new BorderLayout());
        pantalla.setBackground(FONDO);
        titulo.setText(texto);
        titulo.setToolTipText(null);
        titulo.setOpaque(true);
        titulo.setBackground(AZUL);
        titulo.setForeground(Color.WHITE);
        titulo.setFont(new Font(FUENTE, Font.BOLD, 24));
        titulo.setHorizontalAlignment(SwingConstants.CENTER);
        titulo.setBorder(null);
        titulo.setPreferredSize(new Dimension(10, 50));
        pantalla.add(titulo, BorderLayout.NORTH);
        return pantalla;
    }

    private static JPanel cuerpo() {
        JPanel cuerpo = new JPanel(new BorderLayout(0, 14));
        cuerpo.setOpaque(false);
        cuerpo.setBorder(BorderFactory.createEmptyBorder(24, MARGEN, 0, MARGEN));
        return cuerpo;
    }

    /** Recuadro blanco con título centrado, igual a "DATOS DE LA PERSONA" en Personal. */
    private static JPanel seccion(String titulo) {
        JPanel p = new JPanel();
        p.setBackground(Color.WHITE);
        TitledBorder borde = BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(Color.darkGray, Color.darkGray), titulo,
                TitledBorder.CENTER, TitledBorder.TOP, new Font(FUENTE, Font.BOLD, 14), TEXTO);
        p.setBorder(BorderFactory.createCompoundBorder(borde, BorderFactory.createEmptyBorder(6, 14, 12, 14)));
        return p;
    }

    private static JComponent ayuda(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(new Font(FUENTE, Font.ITALIC, 14));
        l.setForeground(new Color(102, 102, 102));
        l.setBorder(BorderFactory.createEmptyBorder(0, 2, 2, 0));
        return l;
    }

    private static JComponent fila(JComponent campo) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(campo, BorderLayout.CENTER);
        p.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, ALTO_CAMPO + 8));
        return p;
    }

    private static Border bordeCampo(String etiqueta, int estilo) {
        return BorderFactory.createTitledBorder(BorderFactory.createEtchedBorder(Color.gray, Color.darkGray),
                etiqueta, TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION,
                new Font(FUENTE, estilo, 16), TEXTO);
    }

    private static void estiloCampo(JTextField campo, String etiqueta, boolean editable) {
        campo.setFont(new Font(FUENTE, Font.PLAIN, 18));
        campo.setForeground(CELESTE);
        campo.setHorizontalAlignment(JTextField.CENTER);
        campo.setBackground(editable ? Color.WHITE : CAMPO_SOLO_LECTURA);
        campo.setBorder(bordeCampo(etiqueta, Font.ITALIC));
        campo.setPreferredSize(new Dimension(campo.getPreferredSize().width, ALTO_CAMPO));
        campo.setMaximumSize(new Dimension(Integer.MAX_VALUE, ALTO_CAMPO));
    }

    private static void estiloCombo(JComboBox<?> combo, String etiqueta) {
        combo.setFont(new Font(FUENTE, Font.PLAIN, 18));
        combo.setForeground(CELESTE);
        combo.setBackground(Color.WHITE);
        combo.setBorder(bordeCampo(etiqueta, Font.PLAIN));
        combo.setPreferredSize(new Dimension(combo.getPreferredSize().width, ALTO_CAMPO));
        combo.setMaximumSize(new Dimension(Integer.MAX_VALUE, ALTO_CAMPO));
        combo.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private static JComponent nota(JLabel nota) {
        nota.setFont(new Font(FUENTE, Font.ITALIC, 14));
        nota.setVerticalAlignment(SwingConstants.TOP);
        ajustarNota(nota);
        nota.addPropertyChangeListener("text", e -> ajustarNota(nota));
        JPanel caja = new JPanel(new BorderLayout());
        caja.setBackground(FONDO);
        caja.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEtchedBorder(Color.gray, Color.darkGray),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        caja.setAlignmentX(Component.LEFT_ALIGNMENT);
        caja.add(nota, BorderLayout.CENTER);
        caja.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        return caja;
    }

    private static void ajustarNota(JLabel nota) {
        String texto = nota.getText();
        if (texto == null || texto.isEmpty() || texto.startsWith("<html>")) {
            return;
        }
        String seguro = texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        nota.setText("<html><div style='width:200px'>" + seguro + "</div></html>");
    }

    // ------------------------------------------------------------------- pie

    private static JComponent pie(JButton volver, JButton descartar, JButton guardar, String aclaracion) {
        JPanel pie = new JPanel(new BorderLayout());
        pie.setOpaque(false);
        pie.setBorder(BorderFactory.createEmptyBorder(14, MARGEN, 18, MARGEN));
        boton(volver, "Volver", "/img/btn-eliminar.png", BTN_VOLVER, 130);
        JPanel izquierda = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        izquierda.setOpaque(false);
        izquierda.add(volver);
        if (aclaracion != null) {
            JLabel a = new JLabel(aclaracion);
            a.setFont(new Font(FUENTE, Font.ITALIC, 14));
            a.setForeground(new Color(102, 102, 102));
            a.setBorder(BorderFactory.createEmptyBorder(15, 18, 0, 0));
            izquierda.add(a);
        }
        boton(descartar, "Descartar", "/img/rehacer_1.png", BTN_DESCARTAR, 150);
        descartar.setToolTipText("Vuelve a cargar los permisos guardados");
        boton(guardar, "Guardar", "/img/tick.png", BTN_GUARDAR, 150);
        JPanel botones = new JPanel(new GridLayout(1, 2, 14, 0));
        botones.setOpaque(false);
        botones.add(descartar);
        botones.add(guardar);
        pie.add(izquierda, BorderLayout.WEST);
        pie.add(botones, BorderLayout.EAST);
        return pie;
    }

    /** Botón plano de color con ícono blanco, como Agregar / Modificar / Volver del sistema. */
    private static void boton(JButton b, String texto, String icono, Color fondo, int ancho) {
        b.setText(texto);
        java.net.URL url = EstiloPermisos.class.getResource(icono);
        b.setIcon(url == null ? null : new ImageIcon(url));
        b.setFont(new Font(FUENTE, Font.PLAIN, 16));
        b.setForeground(Color.WHITE);
        b.setBackground(fondo);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder());
        b.setPreferredSize(new Dimension(ancho, 50));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        Color hover = oscurecer(fondo);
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

    private static Color oscurecer(Color c) {
        return new Color((int) (c.getRed() * 0.85), (int) (c.getGreen() * 0.85), (int) (c.getBlue() * 0.85));
    }

    // --------------------------------------------------------- tarjetas módulo

    private static JScrollPane grillaModulos(JPanel modulos, JScrollPane scroll, int columnas) {
        List<Component> tarjetas = new ArrayList<>();
        for (Component modulo : modulos.getComponents()) {
            if (modulo instanceof JPanel panel) {
                tarjetas.add(tarjetaModulo(panel));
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

    /**
     * Tarjeta de un módulo: cabecera azul (gris si el módulo está desactivado) con el
     * check principal y un contador, y debajo las secciones del módulo.
     */
    private static Component tarjetaModulo(JPanel modulo) {
        List<JCheckBox> checks = new ArrayList<>();
        for (Component c : modulo.getComponents()) {
            if (c instanceof JCheckBox chk) {
                checks.add(chk);
            }
        }
        modulo.removeAll();
        JPanel tarjeta = new JPanel(new BorderLayout());
        tarjeta.setBackground(Color.WHITE);
        if (checks.isEmpty()) {
            return tarjeta;
        }
        JCheckBox principal = checks.get(0);
        principal.setOpaque(false);
        principal.setFocusPainted(false);
        principal.setFont(new Font(FUENTE, Font.BOLD, 16));
        principal.setForeground(Color.WHITE);
        principal.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        principal.setIconTextGap(8);
        List<JCheckBox> secciones = checks.subList(1, checks.size());

        JLabel contador = new JLabel();
        contador.setFont(new Font(FUENTE, Font.BOLD, 13));
        contador.setForeground(Color.WHITE);
        contador.setHorizontalAlignment(SwingConstants.RIGHT);
        JPanel cabecera = new JPanel(new BorderLayout(8, 0));
        cabecera.setBackground(AZUL);
        cabecera.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 12));
        cabecera.add(principal, BorderLayout.CENTER);
        cabecera.add(contador, BorderLayout.EAST);
        tarjeta.add(cabecera, BorderLayout.NORTH);

        JPanel lista = new JPanel();
        lista.setOpaque(false);
        lista.setLayout(new BoxLayout(lista, BoxLayout.Y_AXIS));
        lista.setBorder(BorderFactory.createEmptyBorder(6, 12, 8, 10));
        if (secciones.isEmpty()) {
            JLabel completo = new JLabel("Acceso a todo el módulo");
            completo.setFont(new Font(FUENTE, Font.ITALIC, 15));
            completo.setForeground(new Color(102, 102, 102));
            completo.setBorder(BorderFactory.createEmptyBorder(4, 4, 0, 0));
            lista.add(completo);
        } else {
            for (JCheckBox chk : secciones) {
                chk.setOpaque(false);
                chk.setFocusPainted(false);
                chk.setFont(new Font(FUENTE, Font.PLAIN, 15));
                chk.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                chk.setIconTextGap(8);
                chk.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 0));
                lista.add(chk);
            }
        }
        tarjeta.add(lista, BorderLayout.CENTER);

        Runnable actualizar = () -> {
            boolean activo = principal.isSelected();
            long marcadas = secciones.stream().filter(AbstractButton::isSelected).count();
            contador.setText(secciones.isEmpty()
                    ? (activo ? "Habilitado" : "Sin acceso")
                    : marcadas + " de " + secciones.size());
            cabecera.setBackground(activo ? AZUL : GRIS);
            tarjeta.setBorder(BorderFactory.createLineBorder(activo ? AZUL : GRIS_CLARO, 1));
            for (JCheckBox chk : secciones) {
                chk.setForeground(chk.isEnabled() ? (chk.isSelected() ? CELESTE : TEXTO) : GRIS);
            }
        };
        for (JCheckBox chk : checks) {
            chk.addItemListener(e -> actualizar.run());
            chk.addPropertyChangeListener("enabled", e -> actualizar.run());
        }
        actualizar.run();
        return tarjeta;
    }

    static final class Grilla extends JPanel implements Scrollable {

        private static final int ANCHO_MINIMO_TARJETA = 230;
        private static final int SEPARACION = 12;
        private final int maximoColumnas;

        Grilla(int columnas) {
            super(new GridLayout(0, columnas, SEPARACION, SEPARACION));
            this.maximoColumnas = columnas;
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
        }

        @Override
        public void doLayout() {
            GridLayout grilla = (GridLayout) getLayout();
            int columnas = Math.max(1, Math.min(maximoColumnas,
                    (getWidth() + SEPARACION) / (ANCHO_MINIMO_TARJETA + SEPARACION)));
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
