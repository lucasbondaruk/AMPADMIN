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
    private final javax.swing.Timer demoraFiltros = new javax.swing.Timer(450, e -> generar(false));

    private JComboBox<Object> cmbVendedor;
    private JLabel lblTotalVendedor;
    private JPanel panelVendedorBarras;
    private JPanel panelVendedorTorta;
    private boolean cargandoVendedores;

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
        c.btnGenerar().addActionListener(e -> generar(c.chkIA().isSelected()));
        demoraFiltros.setRepeats(false);
        c.fechaDesde().addPropertyChangeListener("date", e -> demoraFiltros.restart());
        c.fechaHasta().addPropertyChangeListener("date", e -> demoraFiltros.restart());
        c.cmbAgrupar().addActionListener(e -> demoraFiltros.restart());
        c.spnPronosticar().addChangeListener(e -> demoraFiltros.restart());
        c.btnPDF().addActionListener(e -> exportarPDF());
        mostrarHtml("<html><body style='font-family:Segoe UI; font-size:12pt; color:#6b7280; padding:20px'>"
                + "Generando el informe...</body></html>");
        javax.swing.SwingUtilities.invokeLater(() -> generar(false));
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

    private void generar(boolean usarIA) {
        demoraFiltros.stop();
        if (c.fechaDesde().getDate() == null || c.fechaHasta().getDate() == null) {
            c.lblEstado().setText("Completá las dos fechas para generar el informe.");
            return;
        }
        LocalDate desde = aLocalDate(c.fechaDesde().getDate());
        LocalDate hasta = aLocalDate(c.fechaHasta().getDate());
        if (hasta.isBefore(desde)) {
            c.lblEstado().setText("La fecha 'hasta' es anterior a 'desde'.");
            return;
        }
        Granularidad g = (Granularidad) c.cmbAgrupar().getSelectedItem();
        int horizonte = (Integer) c.spnPronosticar().getValue();
        long solicitud = ++solicitudActual;

        c.btnPDF().setEnabled(false);
        c.ventana().setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        c.lblEstado().setText("Calculando estadísticas...");

        new SwingWorker<ResultadoInforme, Void>() {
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
                if (solicitud != solicitudActual) {
                    return;
                }
                c.ventana().setCursor(Cursor.getDefaultCursor());
                try {
                    ResultadoInforme resultado = get();
                    resultadoActual = resultado;
                    mostrar(resultado.informe(), resultado.devoluciones());
                    c.btnPDF().setEnabled(true);
                    if (usarIA) {
                        redactarConIA(solicitud, resultado);
                    } else {
                        c.lblEstado().setText("Informe actualizado · IA: no usada");
                    }
                } catch (Exception ex) {
                    Throwable causa = ex.getCause() != null ? ex.getCause() : ex;
                    c.lblEstado().setText("Error: " + causa.getMessage());
                    JOptionPane.showMessageDialog(c.ventana(),
                            "No se pudo generar el informe:\n" + causa.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void redactarConIA(long solicitud, ResultadoInforme base) {
        c.lblEstado().setText("Gráficos actualizados. Redactando el análisis con la IA "
                + "(con Ollama puede tardar un par de minutos)...");
        new SwingWorker<InformeIA, Void>() {
            @Override
            protected InformeIA doInBackground() {
                return negocio.conIA(base.informe());
            }

            @Override
            protected void done() {
                if (solicitud != solicitudActual) {
                    return;
                }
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
        }.execute();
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

        poner(c.panelProductos(), grafico(GraficosInformeIA.productos(inf.topProductos())));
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
        File archivo = fc.getSelectedFile();
        if (!archivo.getName().toLowerCase().endsWith(".pdf")) {
            archivo = new File(archivo.getParentFile(), archivo.getName() + ".pdf");
        }
        try {
            GeneradorPDFInformeIA.generar(archivo, informe, negocio.descripcionIA(), resultado.devoluciones());
            JOptionPane.showMessageDialog(c.ventana(), "PDF guardado en:\n" + archivo.getAbsolutePath());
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
        return d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }
}
