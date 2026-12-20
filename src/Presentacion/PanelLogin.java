package Presentacion;

import Modelos.Usuario;
import Negocio.NAccesosRol;
import Negocio.NUsuario;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.util.Arrays;
import java.util.Random;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.border.BevelBorder;
import javax.swing.border.SoftBevelBorder;

public final class PanelLogin extends JPanel {

    public static final int ANCHO = 980;
    public static final int ALTO = 740;
    private static final int ANCHO_IMAGEN = 550;
    private static final int ANCHO_FORMULARIO = 430;
    private static final Color AZUL_FONDO = new Color(2, 53, 73);
    private static final double ESCALA_MAXIMA = 1.8;

    private static final String[] FRASES = {
        "Cada pequeño paso que das hoy, te acercará a grandes resultados mañana.",
        "Las oportunidades no aparecen por casualidad, se crean con esfuerzo.",
        "El éxito comienza cuando decides intentarlo una vez más.",
        "Aprender algo nuevo cada día es invertir en tu mejor versión.",
        "La constancia vence al talento cuando el talento no es constante.",
        "No tengas miedo de empezar desde cero; es una nueva oportunidad para construir algo mejor.",
        "Los grandes cambios nacen de pequeñas decisiones tomadas con valentía.",
        "Cada desafío es una oportunidad para descubrir de lo que eres capaz.",
        "La disciplina transforma los sueños en metas alcanzables.",
        "El conocimiento crece cuando se comparte y se pone en práctica.",
        "No esperes el momento perfecto; convierte este momento en el perfecto para comenzar.",
        "El progreso es más importante que la perfección.",
        "Todo logro empieza con la decisión de no rendirse.",
        "Las mejores historias comienzan con alguien que se animó a dar el primer paso.",
        "Hoy es un buen día para avanzar, aprender y superarte a ti mismo."
    };

    private final Consumer<Usuario> alIngresar;
    private final JTextField txtUsuario = new JTextField();
    private final JPasswordField txtContrasenia = new JPasswordField();
    private final JButton btnIngresar = new JButton("Ingresar");
    private final JLabel txtFrase = new JLabel();
    private final JLabel logo = new JLabel();
    private final java.util.Map<JComponent, Font> fuentesBase = new java.util.HashMap<>();
    private final ImageIcon imagenLogo = new ImageIcon(getClass().getResource("/img/logo3d.png"));
    private final String frase = FRASES[new Random().nextInt(FRASES.length)];
    private JPanel panelImagen;
    private JPanel panelFormulario;
    private double escala = -1;
    private boolean verificando;

    public PanelLogin(Consumer<Usuario> alIngresar) {
        this.alIngresar = alIngresar;
        setLayout(new Division());
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(ANCHO, ALTO));
        panelImagen = armarImagen();
        panelFormulario = armarFormulario();
        add(panelImagen);
        add(panelFormulario);
        txtUsuario.addActionListener(e -> txtContrasenia.requestFocusInWindow());
        txtContrasenia.addActionListener(e -> ingresar());
        btnIngresar.addActionListener(e -> ingresar());
    }

    public void enfocar() {
        txtUsuario.requestFocusInWindow();
    }

    private JPanel armarImagen() {
        JPanel panel = new JPanel(new Centrado(ANCHO_IMAGEN, ALTO, false));
        panel.setBackground(Color.WHITE);
        logo.setHorizontalAlignment(SwingConstants.LEFT);
        logo.setBackground(Color.WHITE);
        logo.setOpaque(true);
        logo.setFocusable(false);
        fuente(txtFrase, new Font("Garamond", Font.PLAIN, 27));
        txtFrase.setForeground(Color.BLACK);
        txtFrase.setHorizontalAlignment(SwingConstants.CENTER);
        txtFrase.setHorizontalTextPosition(SwingConstants.CENTER);
        Centrado lugar = (Centrado) panel.getLayout();
        lugar.poner(panel, logo, 0, -20, 550, 490);
        lugar.poner(panel, txtFrase, 10, 460, 520, 220);
        return panel;
    }

    private JPanel armarFormulario() {
        JPanel panel = new JPanel(new Centrado(ANCHO_FORMULARIO, ALTO, true));
        panel.setBackground(AZUL_FONDO);
        Centrado lugar = (Centrado) panel.getLayout();

        JLabel bienvenido = etiqueta("¡ Bienvenido !", new Font("Sylfaen", Font.BOLD, 36), Color.WHITE);
        JLabel titulo = etiqueta("INICIAR SESIÓN", new Font("Segoe UI", Font.BOLD, 14), new Color(11, 132, 172));
        JLabel usuario = etiqueta("Usuario", new Font("Segoe UI", Font.PLAIN, 14), Color.WHITE);
        JLabel contrasenia = etiqueta("Contraseña", new Font("Segoe UI", Font.PLAIN, 14), Color.WHITE);

        for (JTextField campo : new JTextField[]{txtUsuario, txtContrasenia}) {
            campo.setBackground(Color.WHITE);
            campo.setForeground(Color.BLACK);
            fuente(campo, new Font("Segoe UI", Font.PLAIN, 18));
            campo.setBorder(BorderFactory.createEtchedBorder());
        }
        Utilidades.FiltroCampo.texto(txtUsuario, 50);
        Utilidades.FiltroCampo.texto(txtContrasenia, 64);

        btnIngresar.setBackground(new Color(217, 235, 251));
        btnIngresar.setForeground(new Color(13, 49, 82));
        fuente(btnIngresar, new Font("Microsoft YaHei UI", Font.BOLD, 18));
        btnIngresar.setBorder(new SoftBevelBorder(BevelBorder.RAISED));
        btnIngresar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        lugar.poner(panel, bienvenido, 100, 120, -1, -1);
        lugar.poner(panel, titulo, 160, 250, 110, 26);
        lugar.poner(panel, usuario, 100, 310, -1, -1);
        lugar.poner(panel, txtUsuario, 100, 340, 223, 40);
        lugar.poner(panel, contrasenia, 100, 410, -1, -1);
        lugar.poner(panel, txtContrasenia, 100, 440, 223, 40);
        lugar.poner(panel, btnIngresar, 140, 550, 140, 40);
        return panel;
    }

    private JLabel etiqueta(String texto, Font f, Color color) {
        JLabel l = new JLabel(texto);
        fuente(l, f);
        l.setForeground(color);
        return l;
    }

    private void fuente(JComponent c, Font f) {
        fuentesBase.put(c, f);
        c.setFont(f);
    }

    private void escalar(double nueva) {
        if (Math.abs(nueva - escala) < 0.001) {
            return;
        }
        escala = nueva;
        for (java.util.Map.Entry<JComponent, Font> e : fuentesBase.entrySet()) {
            e.getKey().setFont(e.getValue().deriveFont((float) (e.getValue().getSize2D() * nueva)));
        }
        int ancho = (int) Math.round(imagenLogo.getIconWidth() * nueva);
        int alto = (int) Math.round(imagenLogo.getIconHeight() * nueva);
        logo.setIcon(nueva == 1.0 ? imagenLogo
                : new ImageIcon(imagenLogo.getImage().getScaledInstance(ancho, alto, java.awt.Image.SCALE_SMOOTH)));
        txtFrase.setText("<html><div style='width:" + Math.round(250 * nueva) + "px; text-align:center;'>"
                + frase + "</div></html>");
        ((Centrado) panelImagen.getLayout()).escala = nueva;
        ((Centrado) panelFormulario.getLayout()).escala = nueva;
    }

    private final class Division implements LayoutManager {

        @Override
        public void addLayoutComponent(String nombre, Component c) {
        }

        @Override
        public void removeLayoutComponent(Component c) {
        }

        @Override
        public Dimension preferredLayoutSize(Container padre) {
            return new Dimension(ANCHO, ALTO);
        }

        @Override
        public Dimension minimumLayoutSize(Container padre) {
            return new Dimension(ANCHO, ALTO);
        }

        @Override
        public void layoutContainer(Container padre) {
            int w = padre.getWidth();
            int h = padre.getHeight();
            double s = Math.max(1.0, Math.min(ESCALA_MAXIMA, Math.min((double) w / ANCHO, (double) h / ALTO)));
            escalar(s);
            int anchoImagen = Math.min(w, (int) Math.round(ANCHO_IMAGEN * s));
            panelImagen.setBounds(0, 0, anchoImagen, h);
            panelFormulario.setBounds(anchoImagen, 0, w - anchoImagen, h);
        }
    }

    private void ingresar() {
        if (verificando || !btnIngresar.isEnabled()) {
            return;
        }
        verificando = true;
        btnIngresar.setEnabled(false);
        txtUsuario.setEnabled(false);
        txtContrasenia.setEnabled(false);
        String usuario = txtUsuario.getText().trim();
        char[] clave = txtContrasenia.getPassword();
        txtContrasenia.setText("");
        new SwingWorker<Usuario, Void>() {
            @Override
            protected Usuario doInBackground() throws Exception {
                try {
                    Usuario autenticado = new NUsuario().login(usuario, new String(clave));
                    Integer idRol = autenticado.getIdRol() == null ? null : autenticado.getIdRol().getIdRol();
                    new NAccesosRol().accesosParaIngreso(idRol, autenticado.getId());
                    return autenticado;
                } finally {
                    Arrays.fill(clave, '\0');
                }
            }

            @Override
            protected void done() {
                try {
                    Usuario autenticado = get();
                    alIngresar.accept(autenticado);
                } catch (ExecutionException ex) {
                    Throwable causa = ex.getCause();
                    String mensaje = causa instanceof java.sql.SQLException
                            ? "No se pudieron verificar los permisos. Intente nuevamente."
                            : causa.getMessage();
                    JOptionPane.showMessageDialog(PanelLogin.this, mensaje, "Acceso denegado",
                            JOptionPane.WARNING_MESSAGE);
                    txtContrasenia.requestFocusInWindow();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } finally {
                    verificando = false;
                    btnIngresar.setEnabled(true);
                    txtUsuario.setEnabled(true);
                    txtContrasenia.setEnabled(true);
                }
            }
        }.execute();
    }

    private static final class Centrado implements LayoutManager {

        private final int ancho;
        private final int alto;
        private final boolean centrar;
        private double escala = 1;
        private final java.util.Map<Component, int[]> lugares = new java.util.HashMap<>();

        Centrado(int ancho, int alto, boolean centrar) {
            this.ancho = ancho;
            this.alto = alto;
            this.centrar = centrar;
        }

        void poner(Container padre, Component c, int x, int y, int w, int h) {
            lugares.put(c, new int[]{x, y, w, h});
            padre.add(c);
        }

        @Override
        public void addLayoutComponent(String nombre, Component c) {
        }

        @Override
        public void removeLayoutComponent(Component c) {
            lugares.remove(c);
        }

        @Override
        public Dimension preferredLayoutSize(Container padre) {
            return new Dimension(ancho, alto);
        }

        @Override
        public Dimension minimumLayoutSize(Container padre) {
            return new Dimension(ancho, alto);
        }

        @Override
        public void layoutContainer(Container padre) {
            Insets in = padre.getInsets();
            int dx = in.left;
            int dy = in.top;
            if (centrar) {
                dx += Math.max(0, (int) Math.round((padre.getWidth() - in.left - in.right - ancho * escala) / 2));
                dy += Math.max(0, (int) Math.round((padre.getHeight() - in.top - in.bottom - alto * escala) / 2));
            }
            for (Component c : padre.getComponents()) {
                int[] l = lugares.get(c);
                if (l == null) {
                    continue;
                }
                Dimension p = c.getPreferredSize();
                c.setBounds(dx + (int) Math.round(l[0] * escala), dy + (int) Math.round(l[1] * escala),
                        l[2] < 0 ? p.width : (int) Math.round(l[2] * escala),
                        l[3] < 0 ? p.height : (int) Math.round(l[3] * escala));
            }
        }
    }
}
