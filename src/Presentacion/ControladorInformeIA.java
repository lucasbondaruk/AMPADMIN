package Presentacion;

import Datos.DEstadistica;
import Datos.DEstadistica.ResumenDevoluciones;

import Modelos.InformeIA;
import Modelos.InformeIA.Granularidad;
import Modelos.InformeIA.ItemRanking;
import Modelos.InformeIA.VentasVendedor;
import Modelos.InformeIA.Kpis;
import Modelos.InformeIA.ProductoCritico;
import Negocio.NInformeIA;
import Negocio.NLecturasGraficos;
import Utilidades.FormatoAR;
import Utilidades.GeneradorPDFInformeIA;
import Utilidades.GraficosInformeIA;
import com.toedter.calendar.JDateChooser;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Window;
import java.io.File;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JEditorPane;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingWorker;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import org.jfree.chart.ChartPanel;

public class ControladorInformeIA {
    private static final Logger LOG = Logger.getLogger(ControladorInformeIA.class.getName());

    private record ResultadoInforme(InformeIA informe, ResumenDevoluciones devoluciones) {}

    public record Componentes(
            Window ventana,
            JDateChooser fechaDesde, JDateChooser fechaHasta,
            JComboBox<?> cmbAgrupar, JSpinner spnPronosticar, JCheckBox chkIA,
            JButton btnGenerar, JButton btnPDF, JLabel lblEstado,
            JLabel lblIngresos, JLabel lblIngresosVar,
            JLabel lblVentas, JLabel lblVentasVar,
            JLabel lblTicket, JLabel lblTicketVar,
            JEditorPane txtAnalisis,
            JPanel panelPronostico, JPanel panelProductos,
            JPanel panelDias, JPanel panelTortaRubros, JPanel panelTortaPagos,
            JTable tablaStock, JEditorPane txtCalidad) {}

    private final Componentes c;
    private final NInformeIA negocio = new NInformeIA();
    private final DefaultTableModel modeloStock = new DefaultTableModel(
            new Object[]{"Código", "Producto", "Stock", "Mínimo", "Venta por día hábil (30 d)", "Días hábiles de cobertura"}, 0) {
        @Override
        public boolean isCellEditable(int r, int col) {
            return false;
        }
    };
    private ResultadoInforme resultadoActual;
    private long solicitudActual;
    private boolean cerrado;
    private SwingWorker<ResultadoInforme, Void> consulta;
    private SwingWorker<InformeIA, Void> redaccion;

    void cerrar() {
        cerrado = true;
        solicitudActual++;
        resultadoActual = null;
        demoraFiltros.stop();
        if (demoraCarga != null) {
            demoraCarga.stop();
        }
        carga.ocultarYa();
        quitarCargaIA();
        if (consulta != null) {
            consulta.cancel(true);
        }
        if (redaccion != null) {
            redaccion.cancel(true);
        }
    }
    private final javax.swing.Timer demoraFiltros = new javax.swing.Timer(450, e -> generar(false, false));
    private final AnimacionCarga carga = new AnimacionCarga(true);
    private final AnimacionCarga cargaIA = new AnimacionCarga(false);
    private javax.swing.Timer demoraCarga;
    private boolean generadoAlgunaVez;
    private Runnable alGenerar;
    private JComboBox<String> cmbRankingProductos;
    private JLabel lblResumenProductos;
    private LienzoRanking lienzoProductos;
    private javax.swing.JScrollPane scrollProductos;
    private javax.swing.JScrollPane scrollAnalisis;

    private JComboBox<Object> cmbVendedor;
    private JLabel lblTotalVendedor;
    private JPanel panelVendedorBarras;
    private JPanel panelVendedorTorta;
    private boolean cargandoVendedores;
    private ValidadorRangoFechas validadorFechas;

    @SuppressWarnings({"unchecked", "rawtypes"})
    public ControladorInformeIA(Componentes componentes) {
        this.c = componentes;
        LocalDate hoy = LocalDate.now();
        c.fechaDesde().setDate(aDate(hoy.withDayOfMonth(1).minusMonths(2)));
        c.fechaHasta().setDate(aDate(hoy));
        c.fechaDesde().setDateFormatString("dd/MM/yyyy");
        c.fechaHasta().setDateFormatString("dd/MM/yyyy");
        ((JComboBox) c.cmbAgrupar()).setModel(new DefaultComboBoxModel(Granularidad.values()));
        c.spnPronosticar().setModel(new SpinnerNumberModel(3, 1, 12, 1));
        c.btnPDF().setEnabled(false);
        c.chkIA().setSelected(false);
        if (!negocio.iaDisponible()) {
            c.chkIA().setSelected(false);
            c.chkIA().setEnabled(false);
            c.chkIA().setToolTipText(negocio.descripcionIA());
        }

        for (JEditorPane t : new JEditorPane[]{c.txtAnalisis(), c.txtCalidad()}) {
            t.setContentType("text/html");
            t.setEditable(false);
        }
        for (JPanel p : new JPanel[]{c.panelPronostico(), c.panelProductos(), c.panelDias(),
                c.panelTortaRubros(), c.panelTortaPagos()}) {
            p.setLayout(new BorderLayout());
        }
        formatearTablaStock(c.tablaStock());

        c.lblEstado().setText("IA: " + negocio.descripcionIA());
        c.lblEstado().setText("Elegí el período y tocá Generar · IA: " + negocio.descripcionIA());
        c.btnGenerar().addActionListener(e -> {
            generar(c.chkIA().isSelected(), true);
            if (alGenerar != null) {
                alGenerar.run();
            }
        });
        demoraFiltros.setRepeats(false);
        validadorFechas = new ValidadorRangoFechas(c.fechaDesde(), c.fechaHasta(),
                mensaje -> c.lblEstado().setText(mensaje), this::programarRegeneracion).instalar();
        c.cmbAgrupar().addActionListener(e -> programarRegeneracion());
        c.spnPronosticar().addChangeListener(e -> programarRegeneracion());
        c.btnPDF().addActionListener(e -> exportarPDF());
        if (c.ventana() instanceof javax.swing.RootPaneContainer contenedor) {
            contenedor.setGlassPane(carga);
        }
        configurarPanelProductos();
        scrollAnalisis();
        estadoInicial();
    }

    public ControladorInformeIA alGenerar(Runnable accion) {
        this.alGenerar = accion;
        return this;
    }

    private void programarRegeneracion() {
        if (generadoAlgunaVez) {
            demoraFiltros.restart();
        }
    }

    private void estadoInicial() {
        for (JLabel l : new JLabel[]{c.lblIngresos(), c.lblIngresosVar(), c.lblVentas(), c.lblVentasVar(),
                c.lblTicket(), c.lblTicketVar()}) {
            l.setText("");
        }
        mostrarHtml("<html><body style='font-family:Segoe UI; font-size:12pt; color:#6b7280; padding:20px'>"
                + "Elegí el período y tocá <b>Generar</b>. Marcá <b>Analizar con IA</b> si querés que la IA "
                + "redacte el análisis.</body></html>");
        c.txtCalidad().setText("");
        for (JPanel p : new JPanel[]{c.panelPronostico(), c.panelDias(), c.panelTortaRubros(), c.panelTortaPagos()}) {
            p.removeAll();
            p.revalidate();
            p.repaint();
        }
        mostrarRankingProductos();
    }

    private void configurarPanelProductos() {
        JPanel p = c.panelProductos();
        p.removeAll();
        p.setLayout(new BorderLayout());
        cmbRankingProductos = new JComboBox<>(new String[]{"Productos que más facturan", "Productos que más se venden"});
        cmbRankingProductos.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13));
        cmbRankingProductos.addActionListener(e -> mostrarRankingProductos());
        JLabel ver = new JLabel("Ver:");
        ver.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 13));
        lblResumenProductos = new JLabel(" ");
        lblResumenProductos.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13));
        lblResumenProductos.setForeground(GRIS_NEUTRO);
        JPanel barra = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 6));
        barra.setBackground(java.awt.Color.WHITE);
        barra.add(ver);
        barra.add(cmbRankingProductos);
        barra.add(lblResumenProductos);
        lienzoProductos = new LienzoRanking();
        scrollProductos = new javax.swing.JScrollPane(lienzoProductos,
                javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollProductos.setBorder(javax.swing.BorderFactory.createEmptyBorder());
        scrollProductos.getViewport().setBackground(java.awt.Color.WHITE);
        scrollProductos.getVerticalScrollBar().setUnitIncrement(24);
        scrollProductos.getViewport().addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                lienzoProductos.revalidate();
            }
        });
        p.add(barra, BorderLayout.NORTH);
        p.add(scrollProductos, BorderLayout.CENTER);
    }

    private void mostrarRankingProductos() {
        lienzoProductos.removeAll();
        InformeIA inf = resultadoActual == null ? null : resultadoActual.informe();
        boolean porUnidades = cmbRankingProductos.getSelectedIndex() == 1;
        if (inf == null) {
            lienzoProductos.filas = 0;
            lblResumenProductos.setText(" ");
        } else {
            List<ItemRanking> lista = porUnidades ? inf.masVendidos() : inf.topProductos();
            lienzoProductos.filas = lista.size();
            lblResumenProductos.setText(resumenRanking(lista, porUnidades));
            if (!lista.isEmpty()) {
                lienzoProductos.add(grafico(GraficosInformeIA.rankingProductos(lista, porUnidades, null)),
                        BorderLayout.CENTER);
            }
        }
        lienzoProductos.revalidate();
        lienzoProductos.repaint();
        javax.swing.SwingUtilities.invokeLater(() -> scrollProductos.getVerticalScrollBar().setValue(0));
    }

    private static String resumenRanking(List<ItemRanking> lista, boolean porUnidades) {
        if (lista.isEmpty()) {
            return "No hubo ventas de productos en el período.";
        }
        java.text.NumberFormat entero = java.text.NumberFormat.getIntegerInstance(FormatoAR.ES_AR);
        double unidades = lista.stream().mapToDouble(ItemRanking::cantidad).sum();
        double importe = lista.stream().mapToDouble(ItemRanking::importe).sum();
        String cuantos = lista.size() == 1 ? "el producto" : "los " + lista.size() + " productos";
        return porUnidades
                ? "Total vendido por " + cuantos + ": " + entero.format(unidades) + " unidades (" + FormatoAR.pesos(importe) + ")"
                : "Total facturado por " + cuantos + ": " + FormatoAR.pesos(importe) + " (" + entero.format(unidades) + " unidades)";
    }

    private static final class LienzoRanking extends JPanel implements javax.swing.Scrollable {
        private static final int FILAS_VISIBLES = 10;
        private int filas;

        LienzoRanking() {
            super(new BorderLayout());
            setBackground(java.awt.Color.WHITE);
        }

        @Override
        public java.awt.Dimension getPreferredSize() {
            int visible = getParent() instanceof javax.swing.JViewport v && v.getHeight() > 0 ? v.getHeight() : 400;
            int alto = filas <= FILAS_VISIBLES ? visible : (int) Math.round(visible * (double) filas / FILAS_VISIBLES);
            return new java.awt.Dimension(10, alto);
        }

        @Override
        public java.awt.Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(java.awt.Rectangle r, int orientacion, int direccion) {
            return 24;
        }

        @Override
        public int getScrollableBlockIncrement(java.awt.Rectangle r, int orientacion, int direccion) {
            return Math.max(24, r.height - 40);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return filas <= FILAS_VISIBLES;
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public ControladorInformeIA agregarVendedores(JComboBox<?> cmbVendedor, JLabel lblTotalVendedor,
                                                  JPanel panelVendedorBarras, JPanel panelVendedorTorta) {
        this.cmbVendedor = (JComboBox) cmbVendedor;
        this.lblTotalVendedor = lblTotalVendedor;
        this.panelVendedorBarras = panelVendedorBarras;
        this.panelVendedorTorta = panelVendedorTorta;
        this.cmbVendedor.setModel(new DefaultComboBoxModel<>());
        this.lblTotalVendedor.setText("Generá el informe para ver las ventas por usuario.");
        panelVendedorBarras.setLayout(new BorderLayout());
        panelVendedorTorta.setLayout(new BorderLayout());
        this.cmbVendedor.addActionListener(e -> {
            if (!cargandoVendedores) {
                mostrarVendedorSeleccionado();
            }
        });
        if (resultadoActual != null) {
            mostrarVendedores(resultadoActual.informe());
        }
        return this;
    }

    private void mostrarVendedores(InformeIA inf) {
        if (cmbVendedor == null) {
            return;
        }
        cargandoVendedores = true;
        DefaultComboBoxModel<Object> modelo = new DefaultComboBoxModel<>();
        VentasVendedor mejor = null;
        for (VentasVendedor v : inf.vendedores()) {
            modelo.addElement(v);
            if (mejor == null || v.ingresos() > mejor.ingresos()) {
                mejor = v;
            }
        }
        cmbVendedor.setModel(modelo);
        if (mejor != null) {
            cmbVendedor.setSelectedItem(mejor);
        }
        cargandoVendedores = false;

        List<ItemRanking> cantidades = inf.vendedores().stream()
                .filter(v -> v.cantidad() > 0)
                .map(v -> new ItemRanking(v.usuario(), v.cantidad(), v.cantidad()))
                .toList();
        poner(panelVendedorTorta, grafico(
                GraficosInformeIA.tortaCantidades("Total de ventas por usuario", cantidades, "ventas")));
        mostrarVendedorSeleccionado();
    }

    private void mostrarVendedorSeleccionado() {
        if (resultadoActual == null || !(cmbVendedor.getSelectedItem() instanceof VentasVendedor v)) {
            return;
        }
        lblTotalVendedor.setText("<html>Ingreso total de ventas de <b>" + esc(v.usuario()) + "</b>: <b>"
                + FormatoAR.pesos(v.ingresos()) + "</b> &nbsp;·&nbsp; " + v.cantidad() + " ventas"
                + " &nbsp;·&nbsp; Ticket promedio: " + FormatoAR.pesos(v.ticketPromedio())
                + (v.cantidad() == 0 ? " &nbsp;<i>(sin ventas en el período)</i>" : "") + "</html>");
        poner(panelVendedorBarras, grafico(GraficosInformeIA.ventasVendedor(v, resultadoActual.informe().granularidad())));
    }

    private void generar(boolean usarIA, boolean desdeBoton) {
        if (cerrado) {
            return;
        }
        demoraFiltros.stop();
        if (c.fechaDesde().getDate() == null || c.fechaHasta().getDate() == null) {
            c.lblEstado().setText("Completá las dos fechas para generar el informe.");
            return;
        }
        LocalDate desde = aLocalDate(c.fechaDesde().getDate());
        LocalDate hasta = aLocalDate(c.fechaHasta().getDate());
        String errorFechas = validadorFechas.errorActual();
        if (errorFechas != null) {
            c.lblEstado().setText(errorFechas);
            return;
        }
        Granularidad g = (Granularidad) c.cmbAgrupar().getSelectedItem();
        int horizonte = (Integer) c.spnPronosticar().getValue();
        long solicitud = ++solicitudActual;
        generadoAlgunaVez = true;

        c.btnPDF().setEnabled(false);
        c.btnGenerar().setEnabled(false);
        c.ventana().setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        c.lblEstado().setText("Calculando estadísticas...");
        quitarCargaIA();
        mostrarCarga(solicitud, desdeBoton, usarIA);

        consulta = new SwingWorker<ResultadoInforme, Void>() {
            @Override
            protected ResultadoInforme doInBackground() throws Exception {
                InformeIA informe = negocio.generar(desde, hasta, g, horizonte, false);
                ResumenDevoluciones devoluciones = null;
                try {
                    devoluciones = new DEstadistica().resumirDevoluciones(desde, hasta);
                } catch (SQLException ex) {
                    LOG.log(Level.WARNING, "No se pudieron consultar los indicadores de devoluciones.", ex);
                }
                return new ResultadoInforme(informe, devoluciones);
            }

            @Override
            protected void done() {
                if (cerrado || solicitud != solicitudActual) {
                    return;
                }
                c.ventana().setCursor(Cursor.getDefaultCursor());
                c.btnGenerar().setEnabled(true);
                try {
                    ResultadoInforme resultado = get();
                    resultadoActual = resultado;
                    mostrar(resultado.informe(), resultado.devoluciones());
                    c.btnPDF().setEnabled(true);
                    ocultarCarga(desdeBoton ? 700 : 0);
                    if (usarIA) {
                        redactarConIA(solicitud, resultado);
                    } else {
                        c.lblEstado().setText("Informe actualizado · IA: no usada");
                    }
                } catch (Exception ex) {
                    ocultarCarga(-1);
                    Throwable causa = ex.getCause() != null ? ex.getCause() : ex;
                    c.lblEstado().setText("Error: " + causa.getMessage());
                    JOptionPane.showMessageDialog(c.ventana(),
                            "No se pudo generar el informe:\n" + causa.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        consulta.execute();
    }

    private void mostrarCarga(long solicitud, boolean inmediata, boolean usarIA) {
        if (demoraCarga != null) {
            demoraCarga.stop();
        }
        String detalle = usarIA ? "Gráficos y pronóstico primero, después la IA"
                : "Calculando estadísticas, gráficos y pronóstico";
        if (inmediata) {
            carga.mostrar("Generando el informe", detalle);
            return;
        }
        demoraCarga = new javax.swing.Timer(250, e -> {
            if (solicitud == solicitudActual && !c.btnGenerar().isEnabled()) {
                carga.mostrar("Actualizando el informe", detalle);
            }
        });
        demoraCarga.setRepeats(false);
        demoraCarga.start();
    }

    private void ocultarCarga(long minimoMs) {
        if (demoraCarga != null) {
            demoraCarga.stop();
        }
        if (minimoMs < 0) {
            carga.ocultarYa();
        } else {
            carga.ocultar(minimoMs, null);
        }
    }

    private javax.swing.JScrollPane scrollAnalisis() {
        if (scrollAnalisis == null) {
            scrollAnalisis = (javax.swing.JScrollPane) javax.swing.SwingUtilities.getAncestorOfClass(
                    javax.swing.JScrollPane.class, c.txtAnalisis());
        }
        return scrollAnalisis;
    }

    private void ponerCargaIA() {
        javax.swing.JScrollPane sp = scrollAnalisis();
        if (sp == null) {
            return;
        }
        cargaIA.mostrar("La IA está redactando el análisis",
                "Puede tardar un par de minutos con Ollama");
        javax.swing.JPanel fondo = new javax.swing.JPanel(new BorderLayout());
        fondo.setBackground(java.awt.Color.WHITE);
        fondo.add(cargaIA, BorderLayout.CENTER);
        sp.setViewportView(fondo);
    }

    private void quitarCargaIA() {
        if (cargaIA.isVisible()) {
            cargaIA.ocultarYa();
        }
        javax.swing.JScrollPane sp = scrollAnalisis();
        if (sp != null && sp.getViewport().getView() != c.txtAnalisis()) {
            sp.setViewportView(c.txtAnalisis());
        }
    }

    private void redactarConIA(long solicitud, ResultadoInforme base) {
        c.lblEstado().setText("Gráficos actualizados. Redactando el análisis con la IA "
                + "(con Ollama puede tardar un par de minutos)...");
        ponerCargaIA();
        redaccion = new SwingWorker<InformeIA, Void>() {
            @Override
            protected InformeIA doInBackground() {
                return negocio.conIA(base.informe());
            }

            @Override
            protected void done() {
                if (cerrado || solicitud != solicitudActual) {
                    return;
                }
                quitarCargaIA();
                try {
                    InformeIA informe = get();
                    resultadoActual = new ResultadoInforme(informe, base.devoluciones());
                    mostrarAnalisis(informe, base.devoluciones());
                    c.lblEstado().setText(informe.errorIA() != null ? informe.errorIA()
                            : "Informe generado · IA: " + negocio.descripcionIA());
                } catch (Exception ex) {
                    Throwable causa = ex.getCause() != null ? ex.getCause() : ex;
                    c.lblEstado().setText("No se pudo redactar con la IA: " + causa.getMessage());
                }
            }
        };
        redaccion.execute();
    }

    private void mostrarAnalisis(InformeIA inf, ResumenDevoluciones devoluciones) {
        java.time.LocalDateTime generado = java.time.LocalDateTime.now();
        mostrarHtml(DocumentoInformeHtml.analisis(inf, devoluciones, generado,
                inf.analisis() != null && !inf.analisis().fuente().startsWith("Automático") ? negocio.descripcionIA() : null));
        c.txtCalidad().setText(DocumentoInformeHtml.calidad(inf, generado));
        c.txtCalidad().setCaretPosition(0);
    }

    private void mostrar(InformeIA inf, ResumenDevoluciones devoluciones) {
        Kpis k = inf.kpis();
        c.lblIngresos().setText(FormatoAR.pesos(k.ingresos()));
        c.lblIngresosVar().setText(variacion(k.variacionIngresos(), FormatoAR.pesos(k.ingresosAnterior())));
        c.lblVentas().setText(String.format(FormatoAR.ES_AR, "%,d", k.cantidadVentas()));
        c.lblVentasVar().setText(variacion(k.variacionCantidad(),
                String.format(FormatoAR.ES_AR, "%,d", k.cantidadVentasAnterior())));
        c.lblTicket().setText(FormatoAR.pesos(k.ticketPromedio()));
        c.lblTicketVar().setText(variacion(k.variacionTicket(), FormatoAR.pesos(k.ticketPromedioAnterior())));
        colorear(c.lblIngresosVar(), k.variacionIngresos());
        colorear(c.lblVentasVar(), k.variacionCantidad());
        colorear(c.lblTicketVar(), k.variacionTicket());

        mostrarAnalisis(inf, devoluciones);

        JPanel pron = c.panelPronostico();
        pron.removeAll();
        pron.add(grafico(GraficosInformeIA.ventasYPronostico(inf)), BorderLayout.CENTER);
        pron.add(new JLabel(textoPronostico(inf)), BorderLayout.SOUTH);
        pron.revalidate();
        pron.repaint();

        mostrarRankingProductos();
        poner(c.panelDias(), grafico(GraficosInformeIA.promedioPorDia(inf.promedioPorDiaSemana())));
        poner(c.panelTortaRubros(), grafico(GraficosInformeIA.torta(
                NLecturasGraficos.TITULO_RUBROS, inf.ventasPorRubro())));
        poner(c.panelTortaPagos(), grafico(GraficosInformeIA.torta(
                NLecturasGraficos.TITULO_MEDIOS, inf.ventasPorMetodoPago())));

        mostrarVendedores(inf);

        modeloStock.setRowCount(0);
        for (ProductoCritico p : inf.stockCritico()) {
            modeloStock.addRow(new Object[]{p.codigo(), p.descripcion(), p.stockActual(), p.stockMinimo(),
                String.format("%.2f", p.ventaDiariaPromedio()),
                Double.isInfinite(p.diasCobertura()) ? "Sin ventas" : String.format("%.0f", p.diasCobertura())});
        }
    }

    private void formatearTablaStock(JTable tabla) {
        tabla.setModel(modeloStock);
        tabla.setDefaultEditor(Object.class, null);
        tabla.setRowSorter(null);
        int[] anchos = {100, 405, 100, 100, 150, 150};
        DefaultTableCellRenderer centro = new DefaultTableCellRenderer();
        centro.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < anchos.length; i++) {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
            tabla.getColumnModel().getColumn(i).setCellRenderer(centro);
        }
        tabla.setRowHeight(30);
    }

    static ChartPanel grafico(org.jfree.chart.JFreeChart chart) {
        ChartPanel panel = new ChartPanel(chart, true);
        panel.setMinimumDrawWidth(0);
        panel.setMinimumDrawHeight(0);
        panel.setMaximumDrawWidth(4000);
        panel.setMaximumDrawHeight(3000);
        panel.setMouseWheelEnabled(false);
        panel.setDomainZoomable(false);
        panel.setRangeZoomable(false);
        panel.setInitialDelay(80);
        panel.setReshowDelay(0);
        panel.setDismissDelay(60000);
        return panel;
    }

    private static void poner(JPanel panel, ChartPanel grafico) {
        panel.removeAll();
        panel.add(grafico, BorderLayout.CENTER);
        panel.revalidate();
        panel.repaint();
    }

    private static final java.awt.Color VERDE_SUBA = new java.awt.Color(0x1f8a3b);
    private static final java.awt.Color ROJO_BAJA = new java.awt.Color(0xc62828);
    private static final java.awt.Color GRIS_NEUTRO = new java.awt.Color(0x52514e);

    private static void colorear(JLabel etiqueta, double variacion) {
        if (Double.isNaN(variacion) || variacion == 0) {
            etiqueta.setForeground(GRIS_NEUTRO);
        } else {
            etiqueta.setForeground(variacion > 0 ? VERDE_SUBA : ROJO_BAJA);
        }
    }

    private static String variacion(double v, String valorAnterior) {
        return GeneradorPDFInformeIA.textoVariacion(v) + " vs. período anterior (" + valorAnterior + ")";
    }

    private void mostrarHtml(String html) {
        c.txtAnalisis().setText(html);
        c.txtAnalisis().setCaretPosition(0);
    }

    private void exportarPDF() {
        ResultadoInforme resultado = resultadoActual;
        if (resultado == null) {
            return;
        }
        InformeIA informe = resultado.informe();
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new FileNameExtensionFilter("PDF", "pdf"));
        fc.setSelectedFile(new File("Informe_IA_" + informe.desde() + "_" + informe.hasta() + ".pdf"));
        if (fc.showSaveDialog(c.ventana()) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            Utilidades.DestinoPdf destino = Utilidades.DestinoPdf.elegir(c.ventana(), fc.getSelectedFile().toPath());
            if (destino == null) {
                return;
            }
            File archivo = destino.guardar(temporal -> GeneradorPDFInformeIA.generar(temporal.toFile(),
                    informe, negocio.descripcionIA(), resultado.devoluciones())).toFile();
            Utilidades.AbrirArchivo.abrirOAvisar(c.ventana(), archivo);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(c.ventana(), "No se pudo generar el PDF:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static String textoPronostico(InformeIA inf) {
        String alcance = NLecturasGraficos.historialPronostico(inf.historico(), inf.granularidad());
        if (inf.pronostico() == null) {
            return "<html>Sin pronóstico: se necesitan al menos 4 períodos completos de ventas.<br>" + esc(alcance) + "</html>";
        }
        var p = inf.pronostico();
        String s = "  Modelo elegido por validación cruzada: " + p.metodo() + " · Total esperado: "
                + FormatoAR.pesos(p.totalEsperado());
        if (!Double.isNaN(p.errorMedio())) {
            s += " · Error medio: " + FormatoAR.pesos(p.errorMedio()) + " por período";
            if (!Double.isNaN(p.mape())) {
                s += " (" + FormatoAR.pct(p.mape()) + ")";
            }
        }
        return "<html>" + esc(alcance) + "<br>" + esc(s) + (p.advertencia() == null ? "" : "<br>&nbsp;&nbsp;<i>" + esc(p.advertencia()) + "</i>")
                + "</html>";
    }

    private static String esc(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static Date aDate(LocalDate d) {
        return Date.from(d.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    private static LocalDate aLocalDate(Date d) {
        return java.time.Instant.ofEpochMilli(d.getTime()).atZone(ZoneId.systemDefault()).toLocalDate();
    }
}
