package Presentacion;

import Datos.DMercadoLibre.Actualizacion;
import Datos.DMercadoLibre.MasVendido;
import Datos.DMercadoLibre.Tendencia;
import Negocio.NMercado;
import Negocio.NMercado.Coincidencia;
import Negocio.NMercado.FilaMasVendido;
import Negocio.NMercado.FilaTendencia;
import Negocio.NMercado.Resumen;
import Negocio.NMercado.Seccion;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.net.URI;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingWorker;

/**
 * Pestaña "Mercado" de Informes: búsquedas en tendencia y más vendidos de MercadoLibre en
 * las categorías del rubro, cruzados con los productos del negocio y su stock.
 * El diseño está en PanelMercado.form (editable en el diseñador); las filas de las listas
 * se arman por código porque dependen de los datos.
 */
public class PanelMercado extends javax.swing.JPanel {

    private static final Color NAVY = new Color(20, 52, 83);
    private static final Color TEXTO = new Color(51, 51, 51);
    private static final Color GRIS = new Color(120, 120, 120);
    private static final Color VERDE = new Color(38, 128, 68);
    private static final Color NARANJA = new Color(190, 110, 20);
    private static final Color LINEA = new Color(230, 230, 230);
    private static final Color FONDO_SECCION = new Color(228, 242, 248);
    /** Celeste más usado en AMPADMIN: acompaña al azul del encabezado. */
    private static final Color CELESTE = new Color(0, 102, 153);
    private static final String TODAS = "Todas las categorías";
    /** Textos de la barra superior (fondo azul): blanco normal, ámbar claro para avisos. */
    private static final Color BLANCO = Color.WHITE;
    private static final Color AVISO_CLARO = new Color(255, 205, 120);

    private final Supplier<NMercado> negocio;
    private boolean ocupado;
    private Resumen resumen;
    /** Mensaje para la lista cuando no hay datos que mostrar. */
    private String mensajeGeneral;

    public PanelMercado() {
        this(NMercado::new);
    }

    /** Para pruebas: permite usar un NMercado con datos simulados. */
    PanelMercado(Supplier<NMercado> negocio) {
        this.negocio = negocio;
        initComponents();
        configurar();
    }

    private void configurar() {
        ajustarAlAncho(scrollTendenciasMercado, panelListaTendencias);
        ajustarAlAncho(scrollMasVendidosMercado, panelListaMasVendidos);
        cbCategoriaMercado.addItem(TODAS);
        cbCategoriaMercado.addActionListener(e -> mostrarListas());
        // Precarga: se consulta apenas se crea la pantalla (al abrir Informes), no al tocar la pestaña
        cargar(false);
        // Si la pantalla queda abierta de un día para otro, al volver a mostrarla se actualiza sola
        addHierarchyListener(e -> {
            if (isShowing() && !ocupado && resumen != null && !resumen.vacio()
                    && !LocalDate.now().equals(resumen.fecha())) {
                cargar(false);
            }
        });
    }

    /**
     * La lista ocupa exactamente el ancho visible (sin scroll horizontal): los textos largos
     * se recortan con "..." y el botón Ver queda siempre a la vista.
     */
    private static void ajustarAlAncho(javax.swing.JScrollPane scroll, JPanel lista) {
        JPanel envoltorio = new ListaAjustada();
        envoltorio.add(lista, BorderLayout.CENTER);
        scroll.setViewportView(envoltorio);
        scroll.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.getViewport().setBackground(Color.WHITE);
    }

    private static final class ListaAjustada extends JPanel implements javax.swing.Scrollable {

        ListaAjustada() {
            super(new BorderLayout());
            setBackground(Color.WHITE);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(java.awt.Rectangle visible, int orientacion, int direccion) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(java.awt.Rectangle visible, int orientacion, int direccion) {
            return Math.max(16, visible.height - 32);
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

    // ------------------------------------------------------------------ carga

    private record Carga(Resumen resumen, String aviso) {
    }

    /**
     * Consulta en segundo plano. Primero muestra lo último guardado (abre al instante) y después,
     * si no es de hoy, trae la información del día. Si MercadoLibre no responde, queda lo guardado.
     */
    private void cargar(boolean forzar) {
        if (ocupado) {
            return;
        }
        ocupado = true;
        if (resumen == null || resumen.vacio()) {
            lblEstadoMercado.setText("Cargando la información de MercadoLibre...");
        }
        new SwingWorker<Carga, Resumen>() {
            @Override
            protected Carga doInBackground() throws Exception {
                NMercado n = negocio.get();
                Resumen guardado = n.ultimoResumen();
                if (!guardado.vacio() && !forzar) {
                    if (LocalDate.now().equals(guardado.fecha())) {
                        return new Carga(guardado, null);
                    }
                    publish(guardado);
                }
                try {
                    return new Carga(n.actualizar(forzar), null);
                } catch (NMercado.Aviso aviso) {
                    // Sin conexión o sin acceso: se muestra lo último guardado
                    return new Carga(n.ultimoResumen(), aviso.getMessage());
                }
            }

            @Override
            protected void process(List<Resumen> parciales) {
                resumen = parciales.get(parciales.size() - 1);
                mostrar(null);
                lblEstadoMercado.setForeground(BLANCO);
                lblEstadoMercado.setText("Datos de MercadoLibre del "
                        + resumen.fecha().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + "   ·   actualizando...");
            }

            @Override
            protected void done() {
                ocupado = false;
                try {
                    Carga c = get();
                    resumen = c.resumen();
                    mostrar(c.aviso());
                } catch (Exception ex) {
                    java.util.logging.Logger.getLogger(PanelMercado.class.getName())
                            .log(java.util.logging.Level.WARNING, "No se pudo cargar Mercado", ex);
                    resumen = null;
                    mensajeGeneral = "No se pudo cargar la información del mercado. "
                            + "Revisá que esté aplicada la migración 005_mercadolibre.sql.";
                    lblEstadoMercado.setForeground(AVISO_CLARO);
                    lblEstadoMercado.setText("Información de MercadoLibre no disponible.");
                    mostrarListas();
                }
            }
        }.execute();
    }

    private void mostrar(String aviso) {
        boolean hayDatos = resumen != null && !resumen.vacio();
        mensajeGeneral = hayDatos ? null : (aviso != null ? aviso : "Todavía no hay información del mercado.");
        String estadoTexto;
        if (hayDatos) {
            boolean deHoy = LocalDate.now().equals(resumen.fecha());
            estadoTexto = "Datos de MercadoLibre del " + resumen.fecha().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            String hora = horaActualizacion();
            if (hora != null) {
                estadoTexto += " a las " + hora;
            }
            estadoTexto += deHoy ? "   ·   se actualizan solos una vez por día" : "   ·   no se pudieron actualizar hoy";
        } else {
            estadoTexto = "Información de MercadoLibre no disponible por el momento.";
        }
        boolean advertencia = !hayDatos || !LocalDate.now().equals(resumen.fecha());
        lblEstadoMercado.setForeground(advertencia ? AVISO_CLARO : BLANCO);
        lblEstadoMercado.setText(estadoTexto);
        lblEstadoMercado.setToolTipText(aviso);

        Object elegida = cbCategoriaMercado.getSelectedItem();
        cbCategoriaMercado.removeAllItems();
        cbCategoriaMercado.addItem(TODAS);
        if (hayDatos) {
            for (Seccion s : resumen.secciones()) {
                cbCategoriaMercado.addItem(s.categoria().nombre());
            }
        }
        if (elegida != null) {
            cbCategoriaMercado.setSelectedItem(elegida);
        }
        mostrarListas();
    }

    private String horaActualizacion() {
        return resumen.secciones().stream()
                .map(Seccion::actualizacion)
                .filter(a -> a != null && a.cuando() != null)
                .map(a -> a.cuando().format(DateTimeFormatter.ofPattern("HH:mm")))
                .max(String::compareTo).orElse(null);
    }

    // ------------------------------------------------------------------ listas

    private void mostrarListas() {
        panelListaTendencias.removeAll();
        panelListaMasVendidos.removeAll();
        if (resumen == null || resumen.vacio()) {
            agregarMensaje(panelListaTendencias, ocupado ? "Cargando..." : mensajeGeneral);
        } else {
            String elegida = (String) cbCategoriaMercado.getSelectedItem();
            boolean todas = elegida == null || TODAS.equals(elegida);
            for (Seccion s : resumen.secciones()) {
                if (!todas && !s.categoria().nombre().equals(elegida)) {
                    continue;
                }
                llenarTendencias(s, todas);
                llenarMasVendidos(s, todas);
            }
        }
        for (JPanel lista : new JPanel[]{panelListaTendencias, panelListaMasVendidos}) {
            lista.add(javax.swing.Box.createVerticalGlue());
            lista.revalidate();
            lista.repaint();
        }
        scrollTendenciasMercado.getVerticalScrollBar().setValue(0);
        scrollMasVendidosMercado.getVerticalScrollBar().setValue(0);
    }

    private void llenarTendencias(Seccion s, boolean conTitulo) {
        if (conTitulo) {
            agregar(panelListaTendencias, tituloSeccion(s.categoria().nombre()));
        }
        Actualizacion a = s.actualizacion();
        if (a != null && !a.tendenciasOk()) {
            agregarMensaje(panelListaTendencias, "MercadoLibre no devolvió las tendencias de esta categoría: "
                    + (a.detalle() == null ? "sin detalle." : a.detalle()));
            return;
        }
        if (s.tendencias().isEmpty()) {
            agregarMensaje(panelListaTendencias, "Sin tendencias para esta categoría.");
            return;
        }
        for (FilaTendencia f : s.tendencias()) {
            Tendencia t = f.tendencia();
            agregar(panelListaTendencias, fila(t.posicion(), capitalizar(t.keyword()), null, f.coincidencias(), t.url()));
        }
    }

    private void llenarMasVendidos(Seccion s, boolean conTitulo) {
        if (conTitulo) {
            agregar(panelListaMasVendidos, tituloSeccion(s.categoria().nombre()));
        }
        Actualizacion a = s.actualizacion();
        if (a != null && !a.masVendidosOk()) {
            agregarMensaje(panelListaMasVendidos, "El ranking de más vendidos todavía no está disponible. "
                    + "Va a aparecer acá automáticamente cuando MercadoLibre lo habilite.");
            return;
        }
        if (s.masVendidos().isEmpty()) {
            agregarMensaje(panelListaMasVendidos, "MercadoLibre no tiene ranking de más vendidos para esta categoría.");
            return;
        }
        NumberFormat moneda = NumberFormat.getCurrencyInstance(new Locale("es", "AR"));
        for (FilaMasVendido f : s.masVendidos()) {
            MasVendido m = f.masVendido();
            String titulo = m.titulo() == null ? "Producto " + m.idML() : m.titulo();
            String precio = m.precio() == null ? null : moneda.format(m.precio());
            agregar(panelListaMasVendidos, fila(m.posicion(), titulo, precio, f.coincidencias(), m.url()));
        }
    }

    /** Una fila: posición, texto principal (y precio), coincidencias con el stock y botón Ver. */
    private JPanel fila(int posicion, String principal, String precio, List<Coincidencia> coincidencias, String url) {
        JPanel fila = new JPanel(new BorderLayout(10, 0));
        fila.setBackground(Color.WHITE);
        fila.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, LINEA),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));

        JLabel pos = new JLabel(String.valueOf(posicion), JLabel.CENTER);
        pos.setFont(new Font("Segoe UI", Font.BOLD, 16));
        pos.setForeground(CELESTE);
        pos.setPreferredSize(new Dimension(34, 34));
        fila.add(pos, BorderLayout.WEST);

        JPanel centro = new JPanel(new GridLayout(2, 1, 0, 2));
        centro.setOpaque(false);
        JLabel texto = new JLabel(precio == null ? principal : principal + "   ·   " + precio);
        texto.setFont(new Font("Segoe UI", Font.BOLD, 15));
        texto.setForeground(TEXTO);
        texto.setToolTipText(principal);
        centro.add(texto);
        centro.add(lineaStock(coincidencias));
        fila.add(centro, BorderLayout.CENTER);

        if (url != null) {
            JButton ver = new JButton("Ver");
            ver.setFont(new Font("Segoe UI", Font.BOLD, 13));
            ver.setForeground(CELESTE);
            ver.setContentAreaFilled(false);
            ver.setBorderPainted(false);
            ver.setFocusPainted(false);
            ver.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            ver.setToolTipText("Abrir en MercadoLibre");
            ver.addActionListener(e -> abrir(url));
            fila.add(ver, BorderLayout.EAST);
        }
        texto.setMinimumSize(new Dimension(0, texto.getPreferredSize().height));
        fila.setMinimumSize(new Dimension(0, fila.getPreferredSize().height));
        fila.setPreferredSize(new Dimension(10, fila.getPreferredSize().height));
        fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, fila.getPreferredSize().height));
        fila.setAlignmentX(Component.LEFT_ALIGNMENT);
        return fila;
    }

    private JLabel lineaStock(List<Coincidencia> coincidencias) {
        JLabel linea = new JLabel();
        linea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        if (coincidencias.isEmpty()) {
            linea.setText("Sin coincidencias en tu catálogo");
            linea.setForeground(GRIS);
            return linea;
        }
        Coincidencia c = coincidencias.get(0);
        String extra = coincidencias.size() > 1 ? "  (+" + (coincidencias.size() - 1) + " más)" : "";
        linea.setText((c.stockBajo() ? "Stock bajo: " : "En tu stock: ") + c.descripcion() + "  ·  "
                + c.stock() + " u." + extra);
        linea.setForeground(c.stockBajo() ? NARANJA : VERDE);
        StringBuilder detalle = new StringBuilder("<html>");
        for (Coincidencia x : coincidencias) {
            detalle.append(x.codigo()).append(" · ").append(escapar(x.descripcion()))
                    .append(" · ").append(x.stock()).append(" u.<br>");
        }
        linea.setToolTipText(detalle.append("</html>").toString());
        return linea;
    }

    private JLabel tituloSeccion(String nombre) {
        JLabel l = new JLabel(nombre);
        l.setFont(new Font("Segoe UI", Font.BOLD, 14));
        l.setForeground(CELESTE);
        l.setOpaque(true);
        l.setBackground(FONDO_SECCION);
        l.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        l.setMaximumSize(new Dimension(Integer.MAX_VALUE, l.getPreferredSize().height));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private void agregarMensaje(JPanel lista, String mensaje) {
        JLabel l = new JLabel("<html><div style='width:360px'>" + escapar(mensaje) + "</div></html>");
        l.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        l.setForeground(GRIS);
        l.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        l.setMaximumSize(new Dimension(Integer.MAX_VALUE, l.getPreferredSize().height));
        agregar(lista, l);
    }

    private static void agregar(JPanel lista, javax.swing.JComponent c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        lista.add(c);
    }

    /** "cable unipolar 2.5" → "Cable unipolar 2.5" */
    static String capitalizar(String t) {
        if (t == null || t.isBlank()) {
            return t;
        }
        String x = t.strip();
        return x.substring(0, 1).toUpperCase(new Locale("es", "AR")) + x.substring(1);
    }

    private static String escapar(String t) {
        return t == null ? "" : t.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    /** Abre la dirección en el navegador; si no se puede, la muestra para copiarla. */
    private void abrir(String url) {
        try {
            if (java.awt.Desktop.isDesktopSupported()
                    && java.awt.Desktop.getDesktop().isSupported(java.awt.Desktop.Action.BROWSE)) {
                java.awt.Desktop.getDesktop().browse(URI.create(url));
                return;
            }
        } catch (Exception ignorada) {
            // se muestra la dirección
        }
        JTextField copiar = new JTextField(url);
        copiar.setEditable(false);
        JOptionPane.showMessageDialog(this, copiar, "Abrí esta dirección en el navegador",
                JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        panelBarraMercado = new javax.swing.JPanel();
        panelTitulosMercado = new javax.swing.JPanel();
        lblTituloMercado = new javax.swing.JLabel();
        lblEstadoMercado = new javax.swing.JLabel();
        lblInfoMercado = new javax.swing.JLabel();
        panelAccionesMercado = new javax.swing.JPanel();
        cbCategoriaMercado = new javax.swing.JComboBox<>();
        panelListasMercado = new javax.swing.JPanel();
        panelTendenciasMercado = new javax.swing.JPanel();
        scrollTendenciasMercado = new javax.swing.JScrollPane();
        panelListaTendencias = new javax.swing.JPanel();
        panelMasVendidosMercado = new javax.swing.JPanel();
        scrollMasVendidosMercado = new javax.swing.JScrollPane();
        panelListaMasVendidos = new javax.swing.JPanel();

        setBackground(new java.awt.Color(255, 255, 255));
        setLayout(new java.awt.BorderLayout());

        panelBarraMercado.setBackground(new java.awt.Color(20, 52, 83));
        panelBarraMercado.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 18, 12, 18));
        panelBarraMercado.setLayout(new java.awt.BorderLayout());

        panelTitulosMercado.setBackground(new java.awt.Color(20, 52, 83));
        panelTitulosMercado.setLayout(new java.awt.GridLayout(3, 1));

        lblTituloMercado.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblTituloMercado.setForeground(new java.awt.Color(255, 255, 255));
        lblTituloMercado.setText("Tendencias del mercado");
        panelTitulosMercado.add(lblTituloMercado);

        lblEstadoMercado.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblEstadoMercado.setForeground(new java.awt.Color(255, 255, 255));
        lblEstadoMercado.setText("Cargando la información de MercadoLibre...");
        panelTitulosMercado.add(lblEstadoMercado);

        lblInfoMercado.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblInfoMercado.setForeground(new java.awt.Color(200, 215, 230));
        lblInfoMercado.setText("Qué se busca y qué se vende en MercadoLibre en nuestros rubros, comparado con nuestro stock (coincidencia aproximada).");
        panelTitulosMercado.add(lblInfoMercado);

        panelBarraMercado.add(panelTitulosMercado, java.awt.BorderLayout.CENTER);

        panelAccionesMercado.setBackground(new java.awt.Color(20, 52, 83));
        panelAccionesMercado.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 5));

        cbCategoriaMercado.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cbCategoriaMercado.setPreferredSize(new java.awt.Dimension(230, 34));
        panelAccionesMercado.add(cbCategoriaMercado);


        panelBarraMercado.add(panelAccionesMercado, java.awt.BorderLayout.EAST);

        add(panelBarraMercado, java.awt.BorderLayout.NORTH);

        panelListasMercado.setBackground(new java.awt.Color(255, 255, 255));
        panelListasMercado.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 15, 15, 15));
        panelListasMercado.setLayout(new java.awt.GridLayout(1, 2, 12, 0));

        panelTendenciasMercado.setBackground(new java.awt.Color(255, 255, 255));
        panelTendenciasMercado.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 102, 153)), "Búsquedas en tendencia (última semana)", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 15), new java.awt.Color(0, 102, 153))); // NOI18N
        panelTendenciasMercado.setLayout(new java.awt.BorderLayout());

        scrollTendenciasMercado.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));

        panelListaTendencias.setBackground(new java.awt.Color(255, 255, 255));
        panelListaTendencias.setLayout(new javax.swing.BoxLayout(panelListaTendencias, javax.swing.BoxLayout.PAGE_AXIS));
        scrollTendenciasMercado.setViewportView(panelListaTendencias);

        panelTendenciasMercado.add(scrollTendenciasMercado, java.awt.BorderLayout.CENTER);

        panelListasMercado.add(panelTendenciasMercado);

        panelMasVendidosMercado.setBackground(new java.awt.Color(255, 255, 255));
        panelMasVendidosMercado.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 102, 153)), "Más vendidos", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 15), new java.awt.Color(0, 102, 153))); // NOI18N
        panelMasVendidosMercado.setLayout(new java.awt.BorderLayout());

        scrollMasVendidosMercado.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));

        panelListaMasVendidos.setBackground(new java.awt.Color(255, 255, 255));
        panelListaMasVendidos.setLayout(new javax.swing.BoxLayout(panelListaMasVendidos, javax.swing.BoxLayout.PAGE_AXIS));
        scrollMasVendidosMercado.setViewportView(panelListaMasVendidos);

        panelMasVendidosMercado.add(scrollMasVendidosMercado, java.awt.BorderLayout.CENTER);

        panelListasMercado.add(panelMasVendidosMercado);

        add(panelListasMercado, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JComboBox<String> cbCategoriaMercado;
    private javax.swing.JLabel lblEstadoMercado;
    private javax.swing.JLabel lblInfoMercado;
    private javax.swing.JLabel lblTituloMercado;
    private javax.swing.JPanel panelAccionesMercado;
    private javax.swing.JPanel panelBarraMercado;
    private javax.swing.JPanel panelListaMasVendidos;
    private javax.swing.JPanel panelListaTendencias;
    private javax.swing.JPanel panelListasMercado;
    private javax.swing.JPanel panelMasVendidosMercado;
    private javax.swing.JPanel panelTendenciasMercado;
    private javax.swing.JPanel panelTitulosMercado;
    private javax.swing.JScrollPane scrollMasVendidosMercado;
    private javax.swing.JScrollPane scrollTendenciasMercado;
    // End of variables declaration//GEN-END:variables
}
