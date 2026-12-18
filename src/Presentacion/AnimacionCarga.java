package Presentacion;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JComponent;
import javax.swing.Timer;

public final class AnimacionCarga extends JComponent {

    private static final Color NAVY = new Color(0x1f3a5f);
    private static final Color AZUL = new Color(0x2a78d6);
    private static final Color PISTA = new Color(0xe6ebf2);
    private static final Color TEXTO = new Color(0x1f2937);
    private static final Color TEXTO_SUAVE = new Color(0x6b7280);
    private static final int ANCHO_TARJETA = 420;
    private static final int ALTO_TARJETA = 132;
    private static final long DURACION_FUNDIDO = 220;

    private static final java.awt.Image ICONO = cargarIcono();

    private final boolean velo;
    private final Timer reloj = new Timer(16, e -> repaint());
    private final long inicio = System.currentTimeMillis();
    private String titulo = "";
    private String detalle = "";
    private long mostradaEn;
    private long ocultandoDesde = -1;
    private Runnable alOcultar;
    private long turno;

    public AnimacionCarga(boolean velo) {
        this.velo = velo;
        setOpaque(false);
        setVisible(false);
        if (velo) {
            MouseAdapter bloqueo = new MouseAdapter() {
            };
            addMouseListener(bloqueo);
            addMouseMotionListener(bloqueo);
            addMouseWheelListener(bloqueo);
        }
    }

    public void mostrar(String titulo, String detalle) {
        this.titulo = titulo == null ? "" : titulo;
        this.detalle = detalle == null ? "" : detalle;
        if (!isVisible() || ocultandoDesde >= 0) {
            mostradaEn = System.currentTimeMillis();
        }
        ocultandoDesde = -1;
        alOcultar = null;
        turno++;
        setVisible(true);
        if (!reloj.isRunning()) {
            reloj.start();
        }
        repaint();
    }

    public void ocultar(long minimoVisibleMs, Runnable despues) {
        if (!isVisible()) {
            if (despues != null) {
                despues.run();
            }
            return;
        }
        alOcultar = despues;
        long esteTurno = ++turno;
        long espera = Math.max(0, minimoVisibleMs - (System.currentTimeMillis() - mostradaEn));
        Timer t = new Timer((int) espera, e -> {
            if (ocultandoDesde < 0 && isVisible() && turno == esteTurno) {
                ocultandoDesde = System.currentTimeMillis();
                Timer fin = new Timer((int) DURACION_FUNDIDO + 60, f -> {
                    if (turno == esteTurno && ocultandoDesde >= 0) {
                        ocultarYa();
                    }
                });
                fin.setRepeats(false);
                fin.start();
            }
        });
        t.setRepeats(false);
        t.start();
    }

    public void ocultarYa() {
        reloj.stop();
        ocultandoDesde = -1;
        setVisible(false);
        Runnable r = alOcultar;
        alOcultar = null;
        if (r != null) {
            r.run();
        }
    }

    public boolean activa() {
        return isVisible() && ocultandoDesde < 0;
    }

    public String titulo() {
        return titulo;
    }

    public boolean animando() {
        return reloj.isRunning();
    }

    @Override
    protected void paintComponent(Graphics g) {
        float opacidad = 1f;
        if (ocultandoDesde >= 0) {
            long t = System.currentTimeMillis() - ocultandoDesde;
            if (t >= DURACION_FUNDIDO) {
                javax.swing.SwingUtilities.invokeLater(this::ocultarYa);
                return;
            }
            opacidad = 1f - (float) t / DURACION_FUNDIDO;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, opacidad));
        int w = getWidth();
        int h = getHeight();
        if (velo) {
            g2.setColor(new Color(255, 255, 255, 175));
            g2.fillRect(0, 0, w, h);
        }
        int cw = Math.min(ANCHO_TARJETA, Math.max(260, w - 40));
        int x = (w - cw) / 2;
        int y = Math.max(10, (h - ALTO_TARJETA) / 2);
        g2.setColor(new Color(0, 0, 0, 28));
        g2.fill(new RoundRectangle2D.Double(x + 2, y + 4, cw, ALTO_TARJETA, 18, 18));
        g2.setColor(Color.WHITE);
        g2.fill(new RoundRectangle2D.Double(x, y, cw, ALTO_TARJETA, 18, 18));
        g2.setColor(new Color(0xd7dde6));
        g2.draw(new RoundRectangle2D.Double(x, y, cw, ALTO_TARJETA, 18, 18));

        double t = (System.currentTimeMillis() - inicio) / 1000.0;
        int r = 24;
        int cx = x + 24;
        int cy = y + 22;
        g2.setColor(PISTA);
        g2.fill(new java.awt.geom.Ellipse2D.Double(cx, cy, r * 2, r * 2));
        if (ICONO != null) {
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            int lado = 36;
            g2.drawImage(ICONO, cx + r - lado / 2, cy + r - lado / 2, lado, lado, null);
        }

        int tx = cx + r * 2 + 18;
        int ancho = x + cw - 22 - tx;
        g2.setColor(TEXTO);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 15));
        g2.drawString(recortar(g2.getFontMetrics(), titulo + puntos(t), ancho), tx, cy + 20);
        g2.setColor(TEXTO_SUAVE);
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        g2.drawString(recortar(g2.getFontMetrics(), detalle, ancho), tx, cy + 41);

        int bx = x + 26;
        int by = y + ALTO_TARJETA - 34;
        int bw = cw - 52;
        int bh = 8;
        g2.setColor(PISTA);
        g2.fill(new RoundRectangle2D.Double(bx, by, bw, bh, bh, bh));
        double fase = (t * 0.75) % 1.0;
        int segmento = Math.max(60, bw / 3);
        int sx = (int) (bx - segmento + fase * (bw + segmento));
        java.awt.Shape previo = g2.getClip();
        g2.clip(new RoundRectangle2D.Double(bx, by, bw, bh, bh, bh));
        g2.setPaint(new java.awt.LinearGradientPaint(sx, 0, sx + segmento, 0,
                new float[]{0f, 0.5f, 1f}, new Color[]{new Color(95, 179, 240, 0), AZUL, NAVY}));
        g2.fill(new RoundRectangle2D.Double(sx, by, segmento, bh, bh, bh));
        g2.setClip(previo);
        g2.dispose();
    }

    private static java.awt.Image cargarIcono() {
        java.net.URL url = AnimacionCarga.class.getResource("/img/ollama_48.png");
        return url == null ? null : new javax.swing.ImageIcon(url).getImage();
    }

    private static String puntos(double t) {
        return ".".repeat(1 + (int) (t * 2.5) % 3);
    }

    private static String recortar(FontMetrics fm, String s, int ancho) {
        if (fm.stringWidth(s) <= ancho) {
            return s;
        }
        String r = s;
        while (r.length() > 1 && fm.stringWidth(r + "…") > ancho) {
            r = r.substring(0, r.length() - 1);
        }
        return r + "…";
    }
}
