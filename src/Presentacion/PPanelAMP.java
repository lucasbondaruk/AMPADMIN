package Presentacion;

import Datos.DProducto;
import java.util.Date;
import java.awt.Color;
import Modelos.Cliente;
import Modelos.DetalleVenta;
import Modelos.Producto;
import Negocio.NProducto;
import Negocio.NDetalleVenta;
import Negocio.NCliente;
import Negocio.NCondIVA;
import Modelos.CondIVA;
import Modelos.IVA;
import Modelos.MetodoPago;
import Modelos.MovimientoCaja;
import Modelos.RubroProducto;
import Modelos.TipoProducto;
import Modelos.Usuario;
import Modelos.Venta;
import Negocio.NIVA;
import Negocio.NMetodoPago;
import Negocio.NMovimientoCaja;
import java.math.BigDecimal;
import java.sql.SQLException;
import Negocio.NRubroProducto;
import Negocio.NTipoProducto;
import Negocio.NVenta;
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.Image;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.text.pdf.draw.LineSeparator;
import java.io.File;
import java.text.SimpleDateFormat;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.File;
import java.io.FileOutputStream;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.HashMap;
import javax.swing.table.DefaultTableModel;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JSeparator;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import Datos.DEstadistica;
import Datos.DStockProducto;
import Modelos.MNegocio;
import Modelos.Proveedor;
import Modelos.StockProducto;
import Negocio.NOferta;
import Negocio.NProveedor;
import Negocio.NStockProducto;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.Timer;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;
import org.jfree.chart.labels.StandardCategoryItemLabelGenerator; // Para gráficos de categorías (ej. Barras)
import org.jfree.chart.labels.StandardXYItemLabelGenerator;       // Para gráficos XY (ej. Dispersión)
import java.util.Map;
import java.awt.Dimension;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.labels.StandardCategoryToolTipGenerator;
import org.jfree.chart.axis.NumberAxis;
import java.text.NumberFormat;
import org.jfree.data.general.DefaultPieDataset;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.labels.StandardPieSectionLabelGenerator;
import Utilidades.GeneradorPDF;
import com.itextpdf.text.DocumentException;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.File;
import java.io.IOException;
import java.util.Comparator;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;
import javax.swing.ImageIcon;
import Modelos.Rol;
import Negocio.NNegocio;
import Negocio.NRol;
import Negocio.NUsuario;
import javax.swing.ListSelectionModel;
import Modelos.RegistroHistorialCaja;
import Negocio.NHistorialCaja;
import javax.swing.SwingWorker;
import Negocio.NCierreCaja;
import Negocio.NCierreCaja.Cierre;
import Negocio.NPagoCuentaCorriente;
import javax.swing.UIManager;
import javax.swing.border.EtchedBorder;
import Modelos.Modulos;
import Modelos.Rol;
import Negocio.NAccesosRol;
import Negocio.NRol;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JCheckBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JCheckBox;
import javax.swing.JOptionPane;

public class PPanelAMP extends javax.swing.JFrame {

    private Cliente actual = null;
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(PPanelAMP.class.getName());
    private boolean ventaPendienteDeVerificacion;
    private NProducto nProducto = new NProducto();
    DecimalFormat df = new DecimalFormat("#,##0.00");
    private Usuario usuarioLogueado;
    private Cliente clienteVenta;
    private List<Usuario> listaUsuarios = new ArrayList<>();
    private int idSeleccionadoUsuario = 0;
    private float totalVenta = 0;
    private float descuentoTotal = 0;
    private float subtotalVenta = 0;
    private float interesCalculado = 0;
    private float totalConInteres = 0;
    private float ivaCalculado = 0;
    private boolean esCuota = false;
    private List<DetalleVenta> ListaVentas = new ArrayList<>();
    private final Map<DetalleVenta, BigDecimal> tasasIvaVenta = new HashMap<>();
    private final DEstadistica dEstadistica = new DEstadistica();
    private Timer timerEstadisticas;
    private JFreeChart graficoVentas;
    private JFreeChart graficoMetodosPago;
    private JFreeChart graficoClientesTipo;
    private JFreeChart graficoClientesIVA;

    private final Negocio.NCliente nCliente = new Negocio.NCliente();
    private final Negocio.NMetodoPago nMetodoPago = new Negocio.NMetodoPago();
    private final Negocio.NCobros nCobros = new Negocio.NCobros();
    private java.util.List<Modelos.Cliente> listaClientesGlobal;
    private java.util.List<Modelos.MetodoPago> listaMetodosPagoGlobal;
    private java.util.Date fechaVentaOriginal;
    private Proveedor proveedorSeleccionado;
    private MNegocio n;
    private final NHistorialCaja nHistorialCaja = new NHistorialCaja();
    private Cierre cierreCajaActual;
    private boolean cierreCajaOcupado;
    private boolean cierreCajaImprimiendo;

    public PPanelAMP() {
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("AMPADMIN");
        setIconImage(new ImageIcon(getClass().getResource("/img/ampadmin_icon_64.png")).getImage());
        mostrarInicioSesion();
    }

    public PPanelAMP(Usuario usuarioLogueado) {
        iniciar(usuarioLogueado);
    }

    private void mostrarInicioSesion() {
        PanelLogin login = new PanelLogin(this::ingresar);
        int estado = getExtendedState();
        setContentPane(login);
        setResizable(true);
        if ((estado & MAXIMIZED_BOTH) == 0) {
            pack();
            setMinimumSize(getSize());
            setLocationRelativeTo(null);
        } else {
            revalidate();
            repaint();
        }
        setExtendedState(MAXIMIZED_BOTH);
        javax.swing.SwingUtilities.invokeLater(login::enfocar);
    }

    private void ingresar(Usuario autenticado) {
        java.awt.Component login = getContentPane();
        java.awt.image.BufferedImage foto = new java.awt.image.BufferedImage(
                Math.max(1, login.getWidth()), Math.max(1, login.getHeight()), java.awt.image.BufferedImage.TYPE_INT_RGB);
        java.awt.Graphics2D g = foto.createGraphics();
        login.paint(g);
        g.dispose();
        javax.swing.JComponent tapa = new javax.swing.JComponent() {
            @Override
            protected void paintComponent(java.awt.Graphics gr) {
                gr.setColor(java.awt.Color.WHITE);
                gr.fillRect(0, 0, getWidth(), getHeight());
                gr.drawImage(foto, 0, 0, null);
            }
        };
        java.awt.event.MouseAdapter bloqueo = new java.awt.event.MouseAdapter() {
        };
        tapa.addMouseListener(bloqueo);
        tapa.addMouseMotionListener(bloqueo);
        tapa.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));
        java.awt.Component vidrio = getGlassPane();
        setGlassPane(tapa);
        tapa.setVisible(true);
        conservarTamano = (getExtendedState() & MAXIMIZED_BOTH) == MAXIMIZED_BOTH;
        try {
            iniciar(autenticado);
        } catch (RuntimeException ex) {
            conservarTamano = false;
            logger.log(java.util.logging.Level.SEVERE, "No se pudo abrir el sistema", ex);
            this.usuarioLogueado = null;
            tapa.setVisible(false);
            setGlassPane(vidrio);
            mostrarInicioSesion();
            JOptionPane.showMessageDialog(this, "No se pudo abrir el sistema. Intente nuevamente.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        conservarTamano = false;
        tapa.setCursor(java.awt.Cursor.getDefaultCursor());
        JOptionPane.showMessageDialog(this, "Bienvenido " + autenticado.getUsuario());
        tapa.setVisible(false);
        setGlassPane(vidrio);
        revalidate();
        repaint();
    }

    @Override
    public void pack() {
        if (conservarTamano) {
            validate();
            return;
        }
        super.pack();
    }

    @Override
    public void setResizable(boolean redimensionable) {
        if (conservarTamano && !redimensionable) {
            return;
        }
        super.setResizable(redimensionable);
    }

    private void iniciar(Usuario usuarioLogueado) {
        setContentPane(new javax.swing.JPanel() {
            @Override
            public boolean isOptimizedDrawingEnabled() {
                return false;
            }
        });
        initComponents();
        configurarListaCobros();
        configurarInicioResponsive();
        configurarBusquedaClienteVenta();
        configurarBusquedaProductoVenta();
        atenuarDeshabilitados(DatosCobroVenta);
        actualizarBotonesVenta();
        jLabel46.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel56.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        InicioAdmPanel.setLayout(new BienvenidaCentrada(jLabel43, 500, true, jLabel45, jLabel46, jLabel56));
        InicioProdPanel.setLayout(new BienvenidaCentrada(jLabel30, 420, false, jLabel28, jLabel34, jLabel33));
        configurarNavbar();
        Utilidades.LayoutProporcional.aplicar(getContentPane());
        acomodarBotonesInicio();
        configurarVistasCaja();
        configurarSubNavBars();
        formatearTablaVenta();
        configurarTablasResponsive();
        setResizable(true);
        if (!conservarTamano) {
            setMinimumSize(getSize());
        }
        setIconImage(new ImageIcon(getClass().getResource("/img/ampadmin_icon_64.png")).getImage());
        this.usuarioLogueado = usuarioLogueado;
        panelListaCobros.remove(panelTarjetaCobro);
        lblSinCobros.setVisible(false);
        scrollCobros.getViewport().addChangeListener(e -> ajustarListaAlViewport(scrollCobros, panelListaCobros));
        btnRegistrarMovimientoCaja.addActionListener(this::btnRegistrarMovimientoCajaActionPerformed);
        configurarHistorialCaja();
        estiloTablaHistorial(tablaHistMovM);
        anchosColumnas(tablaHistMovM, 150, 90, 500, 150);
        configurarCierreCaja();
        configurarTransferenciasCaja();
        configurarDevolucionesCaja();
        if (!conservarTamano) {
            setLocationRelativeTo(null);
        }
        iniciarPaneles();
        opc = false;
        cargarCbCondIva();
        cargarMetodosPago();
        configurarPagosCC();
        configurarFiltrosListaCC();
        configurarInventario();
        configurarBusquedasEnVivo();
        configurarCamposNumericos();
        revalidate();
        repaint();
        inicializarPaneles();
        aplicarPermisos();
        iniciarPanelRoles();
        iniciarPanelAccesos();
        EstiloPermisos.aplicar(
                new EstiloPermisos.Roles(PanelConfigRoles, jLabel8, cmbRolesRol, txtRolesDescripcion,
                        pnlRolesModulos, scrollRoles, btnRolesDescartar, btnRolesGuardar, btnRolesVolver),
                new EstiloPermisos.Accesos(PanelConfigAccesos, jLabel11, txtAccBuscar, cmbAccUsuario, txtAccMail,
                        cmbAccRol, txtAccRolActual, lblAccNota, pnlRolesModulos1, scrollAccModulos,
                        btnAccDescartar, btnAccGuardar, btnAccVolver));
    }
    private boolean opc;
    private boolean conservarTamano;

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        PBuscarProductoV = new javax.swing.JFrame();
        jPanel2 = new javax.swing.JPanel();
        jScrollPane3 = new javax.swing.JScrollPane();
        tablaProductosV = new javax.swing.JTable();
        txtDescBP = new javax.swing.JTextField();
        cbTipoV = new javax.swing.JComboBox<>();
        cbRubroV = new javax.swing.JComboBox<>();
        BuscarProdBP = new javax.swing.JButton();
        AgregarProdBP = new javax.swing.JButton();
        LimpiarFiltroBP = new javax.swing.JButton();
        jPanel6 = new javax.swing.JPanel();
        jLabel27 = new javax.swing.JLabel();
        jPanel7 = new javax.swing.JPanel();
        BuscarProdBPDesc = new javax.swing.JButton();
        jPanel10 = new javax.swing.JPanel();
        DetalleCCVenta = new javax.swing.JFrame();
        PanelDetalleCCVenta = new javax.swing.JPanel();
        lblNumVentaDCC = new javax.swing.JLabel();
        txtCliDCC = new javax.swing.JLabel();
        txtDetalleDCC = new javax.swing.JLabel();
        txtFechaDCC = new javax.swing.JLabel();
        lblFechaDCC = new javax.swing.JLabel();
        lblClienteDCC = new javax.swing.JLabel();
        jScrollPane7 = new javax.swing.JScrollPane();
        btnImprimirVentaDCC = new javax.swing.JButton();
        txtMPDCC = new javax.swing.JLabel();
        txtVendedorDCC = new javax.swing.JLabel();
        txtTotalDCC = new javax.swing.JLabel();
        lblMPDCC = new javax.swing.JLabel();
        lblTotalDCC = new javax.swing.JLabel();
        lblVendedorDCC = new javax.swing.JLabel();
        btnCerrarDCC = new javax.swing.JButton();
        txtTotalDCC1 = new javax.swing.JLabel();
        txtDetalleDCC1 = new javax.swing.JLabel();
        txtDetalleDCC2 = new javax.swing.JLabel();
        txtDetalleDCC3 = new javax.swing.JLabel();
        navbarADMInicio = new javax.swing.JPanel();
        lblimg4 = new javax.swing.JLabel();
        btnInicio4 = new javax.swing.JButton();
        btnInformes = new javax.swing.JButton();
        btnCaja4 = new javax.swing.JButton();
        btnProveedores4 = new javax.swing.JButton();
        btnAdministracion4 = new javax.swing.JButton();
        btnVentas4 = new javax.swing.JButton();
        btnProductos4 = new javax.swing.JButton();
        InicioPanel = new javax.swing.JPanel();
        barritaEncabezado = new javax.swing.JPanel();
        PanelInicioPresentacion = new javax.swing.JPanel();
        btnConfiguracion = new javax.swing.JButton();
        btnCerrarSesionAMP = new javax.swing.JButton();
        imgAmp1 = new javax.swing.JLabel();
        PanelConfiguracion = new javax.swing.JPanel();
        PanelConfigSeleccion = new javax.swing.JPanel();
        btnAccesos = new javax.swing.JButton();
        btnMiNegocio = new javax.swing.JButton();
        btnPersonal = new javax.swing.JButton();
        btnRoles = new javax.swing.JButton();
        btnVolverAInicio = new javax.swing.JButton();
        jLabel10 = new javax.swing.JLabel();
        PanelConfigMiNegocio = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        txtTelEmpresa = new javax.swing.JTextField();
        txtNomEmpresa = new javax.swing.JTextField();
        txtDomEmpresa = new javax.swing.JTextField();
        txtProvEmpresa = new javax.swing.JTextField();
        btnGuardarEmpresa = new javax.swing.JButton();
        btnVolverASeleccionC = new javax.swing.JButton();
        PanelConfigPersonal = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        btnVolverASeleccionC1 = new javax.swing.JButton();
        DatosEmpleado = new javax.swing.JPanel();
        txtNomUsuario = new javax.swing.JTextField();
        txtTelUsuario = new javax.swing.JTextField();
        txtDomUsuario = new javax.swing.JTextField();
        txtMailUsuario = new javax.swing.JTextField();
        cbRolesPersonal = new javax.swing.JComboBox<>();
        btnGuardarUsuario = new javax.swing.JButton();
        btnModificarUsuario = new javax.swing.JButton();
        txtClaveUsuario = new javax.swing.JPasswordField();
        btnLimpiarCamposP = new javax.swing.JButton();
        HistorialEmpleados = new javax.swing.JPanel();
        jScrollPane6 = new javax.swing.JScrollPane();
        tablaMiPersonal = new javax.swing.JTable();
        btnEliminarPersonal = new javax.swing.JButton();
        PanelConfigRoles = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        btnRolesVolver = new javax.swing.JButton();
        pnlRolesContenido = new javax.swing.JPanel();
        pnlRolesSelector = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        cmbRolesRol = new javax.swing.JComboBox<>();
        jLabel3 = new javax.swing.JLabel();
        txtRolesDescripcion = new javax.swing.JTextField();
        scrollRoles = new javax.swing.JScrollPane();
        pnlRolesModulos = new javax.swing.JPanel();
        pnlRolInformes = new javax.swing.JPanel();
        chkRolInformes = new javax.swing.JCheckBox();
        chkRolInfOperativos = new javax.swing.JCheckBox();
        chkRolInfGerenciales = new javax.swing.JCheckBox();
        PnlRolEstadisticas = new javax.swing.JPanel();
        chkRolEstadisticas = new javax.swing.JCheckBox();
        chkRolEstVendedores = new javax.swing.JCheckBox();
        chkRolEstVentas = new javax.swing.JCheckBox();
        pnlRolVentas = new javax.swing.JPanel();
        chkRolVentas = new javax.swing.JCheckBox();
        pnlRolAdministracion = new javax.swing.JPanel();
        chkRolAdministracion = new javax.swing.JCheckBox();
        chkRolAdmPagos = new javax.swing.JCheckBox();
        chkRolAdmClientes = new javax.swing.JCheckBox();
        chkRolAdmListas = new javax.swing.JCheckBox();
        pnlRolProductos = new javax.swing.JPanel();
        chkRolProductos = new javax.swing.JCheckBox();
        chkRolProdListas = new javax.swing.JCheckBox();
        chkRolProdGestionar = new javax.swing.JCheckBox();
        chkRolProdActualizar = new javax.swing.JCheckBox();
        pnlRolProveedores = new javax.swing.JPanel();
        chkRolProveedores = new javax.swing.JCheckBox();
        pnlRolCaja = new javax.swing.JPanel();
        chkRolCaja = new javax.swing.JCheckBox();
        chkRolCajaCobros = new javax.swing.JCheckBox();
        chkRolCajaDevoluciones = new javax.swing.JCheckBox();
        chkRolCajaTransferencias = new javax.swing.JCheckBox();
        chkRolCajaHistorial = new javax.swing.JCheckBox();
        pnlRolesBotones = new javax.swing.JPanel();
        btnRolesDescartar = new javax.swing.JButton();
        btnRolesGuardar = new javax.swing.JButton();
        PanelConfigAccesos = new javax.swing.JPanel();
        jLabel11 = new javax.swing.JLabel();
        btnAccVolver = new javax.swing.JButton();
        pnlAccContenido = new javax.swing.JPanel();
        pnlAccSelector = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        cmbAccRol = new javax.swing.JComboBox<>();
        jLabel5 = new javax.swing.JLabel();
        txtAccRolActual = new javax.swing.JTextField();
        txtAccBuscar = new javax.swing.JTextField();
        jLabel13 = new javax.swing.JLabel();
        cmbAccUsuario = new javax.swing.JComboBox<>();
        jLabel14 = new javax.swing.JLabel();
        txtAccMail = new javax.swing.JTextField();
        jLabel15 = new javax.swing.JLabel();
        lblAccNota = new javax.swing.JLabel();
        scrollAccModulos = new javax.swing.JScrollPane();
        pnlRolesModulos1 = new javax.swing.JPanel();
        pnlRolInformes1 = new javax.swing.JPanel();
        chkAccInformes = new javax.swing.JCheckBox();
        chkAccInfOperativos = new javax.swing.JCheckBox();
        chkAccInfGerenciales = new javax.swing.JCheckBox();
        PnlAccEstadisticas = new javax.swing.JPanel();
        chkAccEstadisticas = new javax.swing.JCheckBox();
        chkAccEstVendedores = new javax.swing.JCheckBox();
        chkAccEstVentas = new javax.swing.JCheckBox();
        pnlAccVentas = new javax.swing.JPanel();
        chkAccVentas = new javax.swing.JCheckBox();
        pnlAccAdministracion = new javax.swing.JPanel();
        chkAccAdministracion = new javax.swing.JCheckBox();
        chkAccAdmPagos = new javax.swing.JCheckBox();
        chkAccAdmClientes = new javax.swing.JCheckBox();
        chkAccAdmListas = new javax.swing.JCheckBox();
        pnlAccProductos = new javax.swing.JPanel();
        chkAccProductos = new javax.swing.JCheckBox();
        chkAccProdListas = new javax.swing.JCheckBox();
        chkAccProdGestionar = new javax.swing.JCheckBox();
        chkAccProdActualizar = new javax.swing.JCheckBox();
        pnlAccProveedores = new javax.swing.JPanel();
        chkAccProveedores = new javax.swing.JCheckBox();
        pnlAccCaja = new javax.swing.JPanel();
        chkAccCaja = new javax.swing.JCheckBox();
        chkAccCajaCobros = new javax.swing.JCheckBox();
        chkAccCajaDevoluciones = new javax.swing.JCheckBox();
        chkAccCajaTransferencias = new javax.swing.JCheckBox();
        chkAccCajaHistorial = new javax.swing.JCheckBox();
        pnlAccBotones = new javax.swing.JPanel();
        btnAccDescartar = new javax.swing.JButton();
        btnAccGuardar = new javax.swing.JButton();
        administracionPanel = new javax.swing.JPanel();
        SubNavBarAdministracion = new javax.swing.JPanel();
        btnAClientes = new javax.swing.JButton();
        btnAPagos = new javax.swing.JButton();
        btnAListas = new javax.swing.JButton();
        InicioAdmPanel = new javax.swing.JPanel();
        jLabel43 = new javax.swing.JLabel();
        jLabel45 = new javax.swing.JLabel();
        jLabel46 = new javax.swing.JLabel();
        jLabel56 = new javax.swing.JLabel();
        GestionAdmPanel = new javax.swing.JPanel();
        regEmp = new javax.swing.JPanel();
        txtCuit = new javax.swing.JTextField();
        txtMail = new javax.swing.JTextField();
        txtTel = new javax.swing.JTextField();
        txtDom = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        txtDate = new com.toedter.calendar.JDateChooser();
        txtRS = new javax.swing.JTextField();
        cbCondIva = new javax.swing.JComboBox<>();
        btnAEmpresa = new javax.swing.JButton();
        btnAPersona = new javax.swing.JButton();
        lblSeleccioneOPCGCC = new javax.swing.JLabel();
        btnAContinuar = new javax.swing.JButton();
        btnABuscar = new javax.swing.JButton();
        btnAModificar = new javax.swing.JButton();
        btnABorrar = new javax.swing.JButton();
        ListaPanel = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tablaListaCC = new javax.swing.JTable();
        PanelFiltroListasAdm = new javax.swing.JPanel();
        txtFiltroRS = new javax.swing.JTextField();
        txtFiltroCuit = new javax.swing.JTextField();
        cbTipo = new javax.swing.JComboBox<>();
        btnLimpiar = new javax.swing.JButton();
        btnFiltrar = new javax.swing.JButton();
        btnAGestionarCC = new javax.swing.JButton();
        btnADetalleCC = new javax.swing.JButton();
        btnAContinuar3 = new javax.swing.JButton();
        lblListaCC = new javax.swing.JLabel();
        PagosPanel = new javax.swing.JPanel();
        CCPagosPanel = new javax.swing.JPanel();
        jLabel44 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        lblCondIVAPCC = new javax.swing.JTextField();
        btnBuscarPCC = new javax.swing.JButton();
        lblDomicilioPCC = new javax.swing.JTextField();
        txtRazonSocialPCC = new javax.swing.JTextField();
        jLabel47 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        txtCuitPCC = new javax.swing.JTextField();
        PanelCalculo = new javax.swing.JPanel();
        txtTotalPCC = new javax.swing.JTextField();
        cbMetodosPagos = new javax.swing.JComboBox<>();
        cbDescuento = new javax.swing.JCheckBox();
        lblValorCuotaPCC = new javax.swing.JLabel();
        lblInteresesPCC = new javax.swing.JLabel();
        txtCuotasPCC = new javax.swing.JTextField();
        CCPagosInfoPanel = new javax.swing.JPanel();
        lblComprasTotalesPCC = new javax.swing.JLabel();
        lblVentasTotalesValorPCC = new javax.swing.JLabel();
        lblDescuentoTotalPCC = new javax.swing.JLabel();
        lblDescuentoValorPCC = new javax.swing.JLabel();
        txtSubTotalPCC = new javax.swing.JLabel();
        lblSubTotalValorPCC = new javax.swing.JLabel();
        verDetallePCC = new javax.swing.JButton();
        btnCancelarPCC = new javax.swing.JButton();
        btnConfirmarPagoPCC = new javax.swing.JButton();
        lblPCC = new javax.swing.JLabel();
        verDetallePanel = new javax.swing.JPanel();
        txtSaldoT = new javax.swing.JLabel();
        txtNomCC = new javax.swing.JLabel();
        ScrollDetalle = new javax.swing.JScrollPane();
        tarjetaDetalle = new javax.swing.JPanel();
        btnAVolver = new javax.swing.JButton();
        btnACobrar = new javax.swing.JButton();
        btnAExportar = new javax.swing.JButton();
        lblCCD = new javax.swing.JLabel();
        lblSCCD = new javax.swing.JLabel();
        lblCCD1 = new javax.swing.JLabel();
        ventasPanel = new javax.swing.JPanel();
        detPanel = new javax.swing.JPanel();
        txtStock = new javax.swing.JTextField();
        txtPre1 = new javax.swing.JTextField();
        txtPre2 = new javax.swing.JTextField();
        jLabel31 = new javax.swing.JLabel();
        txtIVA = new javax.swing.JTextField();
        jLabel57 = new javax.swing.JLabel();
        jLabel59 = new javax.swing.JLabel();
        jLabel60 = new javax.swing.JLabel();
        listaPanel = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tablaVenta = new javax.swing.JTable();
        jLabel32 = new javax.swing.JLabel();
        jLabel37 = new javax.swing.JLabel();
        lblTotal = new javax.swing.JLabel();
        buscarPanel = new javax.swing.JPanel();
        txtDescV = new javax.swing.JTextField();
        BuscarDescV = new javax.swing.JButton();
        RehacerV = new javax.swing.JButton();
        BuscarV = new javax.swing.JButton();
        AgregarV = new javax.swing.JButton();
        txtCantV = new javax.swing.JTextField();
        txtCodV = new javax.swing.JTextField();
        lblFact = new javax.swing.JLabel();
        lblBuscarProd = new javax.swing.JLabel();
        resumenPanel = new javax.swing.JPanel();
        TotalV = new javax.swing.JLabel();
        SubtotalV = new javax.swing.JLabel();
        DescuentoV = new javax.swing.JLabel();
        IvaV = new javax.swing.JLabel();
        RehacerVenta = new javax.swing.JButton();
        DatosCobroVenta = new javax.swing.JButton();
        EliminarItemV = new javax.swing.JButton();
        ConfirmarVenta = new javax.swing.JButton();
        metodoPago = new javax.swing.JPanel();
        panelFact = new javax.swing.JPanel();
        cbMpVentas = new javax.swing.JComboBox<>();
        factB = new javax.swing.JButton();
        factA = new javax.swing.JButton();
        jLabel42 = new javax.swing.JLabel();
        jLabel40 = new javax.swing.JLabel();
        jLabel38 = new javax.swing.JLabel();
        labelFact = new javax.swing.JLabel();
        txtCuotas = new javax.swing.JTextField();
        factX = new javax.swing.JButton();
        lblNotaCuotasMP = new javax.swing.JLabel();
        panelCli = new javax.swing.JPanel();
        cbCondIvaMp = new javax.swing.JComboBox<>();
        AgregarCliMP = new javax.swing.JButton();
        BuscarCliMP = new javax.swing.JButton();
        txtDomCliente = new javax.swing.JTextField();
        txtNombreCliente = new javax.swing.JTextField();
        txtCuitCliente = new javax.swing.JTextField();
        jLabel41 = new javax.swing.JLabel();
        lblAyudaCliMP = new javax.swing.JLabel();
        LimpiarMp = new javax.swing.JButton();
        jButton7 = new javax.swing.JButton();
        cancelarMP1 = new javax.swing.JButton();
        jLabel26 = new javax.swing.JLabel();
        lblInfoMetodoPago = new javax.swing.JLabel();
        productosPanel = new javax.swing.JPanel();
        SubNavBarProductos = new javax.swing.JPanel();
        btnListasP = new javax.swing.JButton();
        btnGestionarP = new javax.swing.JButton();
        InicioProdPanel = new javax.swing.JPanel();
        jLabel30 = new javax.swing.JLabel();
        jLabel28 = new javax.swing.JLabel();
        jLabel33 = new javax.swing.JLabel();
        jLabel34 = new javax.swing.JLabel();
        GestionProdPanel = new javax.swing.JPanel();
        globGestion = new javax.swing.JPanel();
        lblTotalProveedoresP = new javax.swing.JLabel();
        lblTotalProductosP = new javax.swing.JLabel();
        lblStockTotalP = new javax.swing.JLabel();
        btnBajoStockP = new javax.swing.JButton();
        btnEliminadosP = new javax.swing.JButton();
        btnSinStockP = new javax.swing.JButton();
        listaGestion = new javax.swing.JPanel();
        jScrollPane4 = new javax.swing.JScrollPane();
        tablaProductosP = new javax.swing.JTable();
        txtDescripcionPP = new javax.swing.JTextField();
        txtCodigoPP = new javax.swing.JTextField();
        cbRubroP1 = new javax.swing.JComboBox<>();
        cbStockP = new javax.swing.JComboBox<>();
        btnLimpiarFiltroProducto = new javax.swing.JButton();
        btnFiltrarProducto = new javax.swing.JButton();
        NuevoP = new javax.swing.JButton();
        ModificarP = new javax.swing.JButton();
        EliminarP = new javax.swing.JButton();
        AgregarStockP = new javax.swing.JButton();
        AccionGestion = new javax.swing.JPanel();
        lblHeaderAgregar = new javax.swing.JLabel();
        lblHeaderAgregar1 = new javax.swing.JLabel();
        DatosProdAPanel = new javax.swing.JPanel();
        txtPrecioP = new javax.swing.JTextField();
        txtCodP = new javax.swing.JTextField();
        cbProveedorP = new javax.swing.JComboBox<>();
        cbIVAP = new javax.swing.JComboBox<>();
        cbRubroP = new javax.swing.JComboBox<>();
        cbTipoP = new javax.swing.JComboBox<>();
        jScrollPane5 = new javax.swing.JScrollPane();
        txtDescP = new javax.swing.JTextArea();
        jPanel11 = new javax.swing.JPanel();
        txtStockMinP = new javax.swing.JTextField();
        txtStockMaxP = new javax.swing.JTextField();
        txtStockActP = new javax.swing.JTextField();
        GVolver = new javax.swing.JButton();
        AGAceptar = new javax.swing.JButton();
        lblHeaderModificar1 = new javax.swing.JLabel();
        lblHeaderModificar = new javax.swing.JLabel();
        MGAceptar = new javax.swing.JButton();
        ListasPPanel = new javax.swing.JPanel();
        NAVPAGOS = new javax.swing.JPanel();
        btnAOfertas = new javax.swing.JButton();
        btnAPromociones = new javax.swing.JButton();
        PanelPromociones = new javax.swing.JPanel();
        PanelNuevaPromo = new javax.swing.JPanel();
        jLabel77 = new javax.swing.JLabel();
        jLabel78 = new javax.swing.JLabel();
        jLabel79 = new javax.swing.JLabel();
        jLabel80 = new javax.swing.JLabel();
        jLabel81 = new javax.swing.JLabel();
        EstadodePromo = new javax.swing.JToggleButton();
        txtPromocion = new javax.swing.JTextField();
        txtDescuento = new javax.swing.JTextField();
        btGuardarPromo = new javax.swing.JButton();
        txtTipoCondicion = new javax.swing.JTextField();
        btActivarPromo = new javax.swing.JButton();
        btDesactivarPromo1 = new javax.swing.JButton();
        PanelPromoExistente = new javax.swing.JPanel();
        jLabel82 = new javax.swing.JLabel();
        tablePromo = new javax.swing.JScrollPane();
        tblPromo = new javax.swing.JTable();
        PanelOfertas = new javax.swing.JPanel();
        PanelNuevaOferta = new javax.swing.JPanel();
        cbProductoOferta = new javax.swing.JComboBox<>();
        jLabel83 = new javax.swing.JLabel();
        jLabel84 = new javax.swing.JLabel();
        jLabel64 = new javax.swing.JLabel();
        PrecioNuevo = new javax.swing.JLabel();
        jTextField11 = new javax.swing.JTextField();
        FechaInicioOferta = new com.toedter.calendar.JDateChooser();
        jLabel66 = new javax.swing.JLabel();
        FechaFinOferta = new com.toedter.calendar.JDateChooser();
        jLabel67 = new javax.swing.JLabel();
        btGuardarOferta = new javax.swing.JButton();
        btPrevisualizarPrecio = new javax.swing.JButton();
        btLimpiarOferta = new javax.swing.JButton();
        PanelOfertaExistente = new javax.swing.JPanel();
        jLabel68 = new javax.swing.JLabel();
        tableOferta = new javax.swing.JScrollPane();
        tblOferta = new javax.swing.JTable();
        txtPrecioOferta = new javax.swing.JLabel();
        btImprimirOferta = new javax.swing.JButton();
        informesPanel = new javax.swing.JPanel();
        proveedoresPanel = new javax.swing.JPanel();
        panelListaProveedores = new javax.swing.JPanel();
        scrollTablaProveedores = new javax.swing.JScrollPane();
        tablaProveedores = new javax.swing.JTable();
        filtrosBusquedaPanelProveedores = new javax.swing.JPanel();
        txtBuscarRazonSocial = new javax.swing.JTextField();
        txtBuscarRubro = new javax.swing.JTextField();
        cbBuscarEstado = new javax.swing.JComboBox<>();
        btnBuscarProveedor = new javax.swing.JButton();
        btnLimpiarFiltrosProveedor = new javax.swing.JButton();
        separadorPanelProveedores = new javax.swing.JPanel();
        btnModificarProveedor = new javax.swing.JButton();
        btnRegistrarProveedor = new javax.swing.JButton();
        btnEliminarProveedor = new javax.swing.JButton();
        btnExportarProveedores = new javax.swing.JButton();
        panelRegistrarProveedor = new javax.swing.JPanel();
        lblNuevoProveedorR = new javax.swing.JLabel();
        jPanel15 = new javax.swing.JPanel();
        panelDatosProveedorRegistro = new javax.swing.JPanel();
        txtNombreProveedor = new javax.swing.JTextField();
        txtCuitProveedor = new javax.swing.JTextField();
        txtTelefonoProveedor = new javax.swing.JTextField();
        txtEmailProveedor = new javax.swing.JTextField();
        txtDireccionProveedor = new javax.swing.JTextField();
        txtRubroProveedor = new javax.swing.JTextField();
        jLabel69 = new javax.swing.JLabel();
        btnCancelarRegistroProveedor = new javax.swing.JButton();
        btnConfirmarRegistroProveedor = new javax.swing.JButton();
        lblNP2 = new javax.swing.JLabel();
        panelModificarProveedor = new javax.swing.JPanel();
        lblTituloModificarProveedor = new javax.swing.JLabel();
        jPanel16 = new javax.swing.JPanel();
        jLabel65 = new javax.swing.JLabel();
        panelDatosProveedorModificar = new javax.swing.JPanel();
        txtNombreModificarProveedor = new javax.swing.JTextField();
        txtCuitModificarProveedor = new javax.swing.JTextField();
        txtTelefonoModificarProveedor = new javax.swing.JTextField();
        btnGuardarModificacionProveedor = new javax.swing.JButton();
        btnCancelarModificacionProveedor = new javax.swing.JButton();
        txtEmailModificarProveedor = new javax.swing.JTextField();
        txtDireccionModificarProveedor = new javax.swing.JTextField();
        txtRubroModificarProveedor = new javax.swing.JTextField();
        iconmp324 = new javax.swing.JLabel();
        cajaPanel = new javax.swing.JPanel();
        panelInicioCaja = new javax.swing.JPanel();
        SubNavBarCaja = new javax.swing.JPanel();
        btnCajaCobros = new javax.swing.JButton();
        btnCajaHistorial = new javax.swing.JButton();
        btnCajaMovimientos = new javax.swing.JButton();
        btnCajaCierre = new javax.swing.JButton();
        panelContenidoInicioCaja = new javax.swing.JPanel();
        panelBienvenidaCaja = new javax.swing.JPanel();
        imgCajaInicio = new javax.swing.JLabel();
        lblTituloCajaInicio = new javax.swing.JLabel();
        lblSubTituloCajaInicio = new javax.swing.JLabel();
        panelCobrosCaja = new javax.swing.JPanel();
        lblTituloCobros = new javax.swing.JLabel();
        scrollCobros = new javax.swing.JScrollPane();
        panelListaCobros = new javax.swing.JPanel();
        panelTarjetaCobro = new javax.swing.JPanel();
        lblBoletaTitulo = new javax.swing.JLabel();
        lblClienteTitulo = new javax.swing.JLabel();
        lblMontoTitulo = new javax.swing.JLabel();
        lblVendedorTitulo = new javax.swing.JLabel();
        lblBoletaCobro = new javax.swing.JLabel();
        lblClienteCobro = new javax.swing.JLabel();
        lblMontoCobro = new javax.swing.JLabel();
        lblVendedorCobro = new javax.swing.JLabel();
        btnCobrarVenta = new javax.swing.JButton();
        lblSinCobros = new javax.swing.JLabel();
        jLabel17 = new javax.swing.JLabel();
        panelHistorialCaja = new javax.swing.JPanel();
        lblTituloHistorialCaja = new javax.swing.JLabel();
        panelFiltrosHistorialCaja = new javax.swing.JPanel();
        lblDesdeHistorialCaja = new javax.swing.JLabel();
        txtFechaDesdeHistorialCaja = new com.toedter.calendar.JDateChooser();
        lblHastaHistorialCaja = new javax.swing.JLabel();
        txtFechaHastaHistorialCaja = new com.toedter.calendar.JDateChooser();
        panelCobrosHistorial = new javax.swing.JPanel();
        scrollCobrosHistorial = new javax.swing.JScrollPane();
        tablaCobrosHistorial = new javax.swing.JTable();
        lblTotalCobrosHistorial = new javax.swing.JLabel();
        jLabel18 = new javax.swing.JLabel();
        panelMovimientosHistorial = new javax.swing.JPanel();
        scrollMovimientosHistorial = new javax.swing.JScrollPane();
        tablaMovimientosHistorial = new javax.swing.JTable();
        lblTotalMovimientosHistorial = new javax.swing.JLabel();
        jLabel19 = new javax.swing.JLabel();
        panelDevolucionesHistorial = new javax.swing.JPanel();
        scrollDevolucionesHistorial = new javax.swing.JScrollPane();
        tablaDevolucionesHistorial = new javax.swing.JTable();
        lblTotalDevolucionesHistorial = new javax.swing.JLabel();
        jLabel20 = new javax.swing.JLabel();
        panelTransferenciasHistorial = new javax.swing.JPanel();
        scrollTransferenciasHistorial = new javax.swing.JScrollPane();
        tablaTransferenciasHistorial = new javax.swing.JTable();
        lblTotalTransferenciasHistorial = new javax.swing.JLabel();
        jLabel21 = new javax.swing.JLabel();
        panelInformeVentasCaja = new javax.swing.JPanel();
        lblTituloInformeVentasCaja = new javax.swing.JLabel();
        panelResumenInformeCaja = new javax.swing.JPanel();
        lblTotalVentasTituloCaja = new javax.swing.JLabel();
        lblTotalVentasInformeCaja = new javax.swing.JLabel();
        lblFechaCierreTitulo = new javax.swing.JLabel();
        lblFechaCierreCaja = new javax.swing.JLabel();
        lblCobrosCierreTitulo = new javax.swing.JLabel();
        lblCobrosCierreCaja = new javax.swing.JLabel();
        lblIngresosCierreTitulo = new javax.swing.JLabel();
        lblIngresosCierreCaja = new javax.swing.JLabel();
        lblEgresosCierreTitulo = new javax.swing.JLabel();
        lblEgresosCierreCaja = new javax.swing.JLabel();
        panelMetodosPagoInformeCaja = new javax.swing.JPanel();
        scrollMetodosPagoInformeCaja = new javax.swing.JScrollPane();
        tablaMetodosPagoInformeCaja = new javax.swing.JTable();
        btnImprimirInformeCaja = new javax.swing.JButton();
        lblInfoCierreCaja = new javax.swing.JLabel();
        lblEstadoCierreCaja = new javax.swing.JLabel();
        panelDevolucionesCaja = new javax.swing.JPanel();
        lblTituloDevoluciones = new javax.swing.JLabel();
        panelBuscarVentaDevolucion = new javax.swing.JPanel();
        txtBoletaDevolucion = new javax.swing.JTextField();
        btnBuscarVentaDevolucion = new javax.swing.JButton();
        btnLimpiarDevolucion = new javax.swing.JButton();
        lblClienteDevolucion = new javax.swing.JLabel();
        lblFechaVentaDevolucion = new javax.swing.JLabel();
        lblEstadoVentaDevolucion = new javax.swing.JLabel();
        lblTotalVentaDevolucion = new javax.swing.JLabel();
        lblModalidadVentaDevolucion = new javax.swing.JLabel();
        panelProductosDevolucion = new javax.swing.JPanel();
        scrollProductosDevolucion = new javax.swing.JScrollPane();
        tablaProductosDevolucion = new javax.swing.JTable();
        panelDetalleDevolucion = new javax.swing.JPanel();
        scrollMotivoDevolucion = new javax.swing.JScrollPane();
        txtMotivoDevolucion = new javax.swing.JTextArea();
        txtCantidadDevolucion = new javax.swing.JTextField();
        lblTituloImporteDevolucion = new javax.swing.JLabel();
        lblImporteTotalDevolucion = new javax.swing.JLabel();
        btnRealizarVale = new javax.swing.JButton();
        btnDevolverDinero = new javax.swing.JButton();
        btnHistorialDevoluciones = new javax.swing.JButton();
        btnLimpiarDevolucion1 = new javax.swing.JButton();
        panelTransferenciasCaja = new javax.swing.JPanel();
        lblTituloTransferenciasCaja = new javax.swing.JLabel();
        panelRegistrarTransferencia = new javax.swing.JPanel();
        lblRegistrarTransferencia = new javax.swing.JLabel();
        lblTipoTransferencia = new javax.swing.JLabel();
        cbTipoTransferencia = new javax.swing.JComboBox<>();
        lblMontoTransferencia = new javax.swing.JLabel();
        txtMontoTransferencia = new javax.swing.JTextField();
        lblMotivoTransferencia = new javax.swing.JLabel();
        scrollMotivoTransferencia = new javax.swing.JScrollPane();
        txtMotivoTransferencia = new javax.swing.JTextArea();
        lblReferenciaTransferencia = new javax.swing.JLabel();
        txtReferenciaTransferencia = new javax.swing.JTextField();
        btnRegistrarTransferencia = new javax.swing.JButton();
        panelFiltrosTransferencias = new javax.swing.JPanel();
        lblFiltrosTransferencias = new javax.swing.JLabel();
        lblDesdeTransferencias = new javax.swing.JLabel();
        txtDesdeTransferencias = new com.toedter.calendar.JDateChooser();
        lblHastaTransferencias = new javax.swing.JLabel();
        txtHastaTransferencias = new com.toedter.calendar.JDateChooser();
        lblTipoFiltroTransferencias = new javax.swing.JLabel();
        cbTipoFiltroTransferencias = new javax.swing.JComboBox<>();
        btnBuscarTransferencias = new javax.swing.JButton();
        btnLimpiarFiltrosTransferencias = new javax.swing.JButton();
        panelResumenTransferencias = new javax.swing.JPanel();
        lblResumenTransferencias = new javax.swing.JLabel();
        lblTotalIngresosTransferencias = new javax.swing.JLabel();
        lblValorIngresosTransferencias = new javax.swing.JLabel();
        lblTotalEgresosTransferencias = new javax.swing.JLabel();
        lblValorEgresosTransferencias = new javax.swing.JLabel();
        lblBalanceNetoTransferencias = new javax.swing.JLabel();
        lblValorBalanceTransferencias = new javax.swing.JLabel();
        lblHistorialTransferencias = new javax.swing.JLabel();
        scrollHistorialTransferencias = new javax.swing.JScrollPane();
        tablaTransferencias = new javax.swing.JTable();
        btnEditarTransferencia = new javax.swing.JButton();
        btnCerrarTransferencia = new javax.swing.JButton();
        btnEmitirInformeTransferencias = new javax.swing.JButton();
        btnVolverAMovimientosT = new javax.swing.JButton();
        panelMovimientoCaja = new javax.swing.JPanel();
        lblTituloMovimientoCaja = new javax.swing.JLabel();
        btnIrDevolucionCaja = new javax.swing.JButton();
        btnIrTransferenciaCaja = new javax.swing.JButton();
        panelGestionIngresos = new javax.swing.JPanel();
        cbTipoMovimientoCaja = new javax.swing.JComboBox<>();
        lblTipoMovimientoCaja = new javax.swing.JLabel();
        lblMontoMovimientoCaja = new javax.swing.JLabel();
        txtMontoMovimientoCaja = new javax.swing.JTextField();
        scrollMotivoMovimientoCaja = new javax.swing.JScrollPane();
        jTextArea1 = new javax.swing.JTextArea();
        lblMotivoMovimientoCaja = new javax.swing.JLabel();
        btnRegistrarMovimientoCaja = new javax.swing.JButton();
        panelHistorialMovimientosM = new javax.swing.JPanel();
        lblHistorialMov = new javax.swing.JLabel();
        jScrollPane8 = new javax.swing.JScrollPane();
        tablaHistMovM = new javax.swing.JTable();

        PBuscarProductoV.setMinimumSize(new java.awt.Dimension(870, 464));
        PBuscarProductoV.setResizable(false);

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tablaProductosV.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        tablaProductosV.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Código", "Descripción", "Precio U.", "Rubro", "Tipo"
            }
        ));
        jScrollPane3.setViewportView(tablaProductosV);

        jPanel2.add(jScrollPane3, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 110, 870, 300));

        txtDescBP.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtDescBP.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(), "Ingrese una descripción", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 14))); // NOI18N
        jPanel2.add(txtDescBP, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 60, 230, 50));

        cbTipoV.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cbTipoV.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Tipo", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.ABOVE_TOP, new java.awt.Font("Segoe UI", 1, 14))); // NOI18N
        jPanel2.add(cbTipoV, new org.netbeans.lib.awtextra.AbsoluteConstraints(520, 60, 170, 50));

        cbRubroV.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cbRubroV.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Rubro", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.ABOVE_TOP, new java.awt.Font("Segoe UI", 1, 14))); // NOI18N
        cbRubroV.addActionListener(this::cbRubroVActionPerformed);
        jPanel2.add(cbRubroV, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 60, 210, 50));

        BuscarProdBP.setBackground(new java.awt.Color(219, 229, 253));
        BuscarProdBP.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        BuscarProdBP.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/buscar.png"))); // NOI18N
        BuscarProdBP.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        BuscarProdBP.addActionListener(this::BuscarProdBPActionPerformed);
        jPanel2.add(BuscarProdBP, new org.netbeans.lib.awtextra.AbsoluteConstraints(690, 70, 50, 40));

        AgregarProdBP.setBackground(new java.awt.Color(98, 189, 98));
        AgregarProdBP.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        AgregarProdBP.setForeground(new java.awt.Color(255, 255, 255));
        AgregarProdBP.setText("+");
        AgregarProdBP.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        AgregarProdBP.addActionListener(this::AgregarProdBPActionPerformed);
        jPanel2.add(AgregarProdBP, new org.netbeans.lib.awtextra.AbsoluteConstraints(745, 70, 50, 40));

        LimpiarFiltroBP.setBackground(new java.awt.Color(142, 6, 6));
        LimpiarFiltroBP.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        LimpiarFiltroBP.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/rehacer-blanco.png"))); // NOI18N
        LimpiarFiltroBP.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        LimpiarFiltroBP.addActionListener(this::LimpiarFiltroBPActionPerformed);
        jPanel2.add(LimpiarFiltroBP, new org.netbeans.lib.awtextra.AbsoluteConstraints(800, 70, 50, 40));

        jPanel6.setBackground(new java.awt.Color(38, 90, 142));
        jPanel6.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel27.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel27.setForeground(new java.awt.Color(255, 255, 255));
        jLabel27.setText("Búsqueda de productos");
        jPanel6.add(jLabel27, new org.netbeans.lib.awtextra.AbsoluteConstraints(340, 0, -1, -1));

        jPanel2.add(jPanel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 870, 30));

        jPanel7.setBackground(new java.awt.Color(0, 0, 0));
        jPanel7.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        jPanel2.add(jPanel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 410, 870, 50));

        BuscarProdBPDesc.setBackground(new java.awt.Color(219, 229, 253));
        BuscarProdBPDesc.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        BuscarProdBPDesc.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/buscar.png"))); // NOI18N
        BuscarProdBPDesc.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        BuscarProdBPDesc.addActionListener(this::BuscarProdBPDescActionPerformed);
        jPanel2.add(BuscarProdBPDesc, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 70, 50, 40));

        javax.swing.GroupLayout PBuscarProductoVLayout = new javax.swing.GroupLayout(PBuscarProductoV.getContentPane());
        PBuscarProductoV.getContentPane().setLayout(PBuscarProductoVLayout);
        PBuscarProductoVLayout.setHorizontalGroup(
            PBuscarProductoVLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        PBuscarProductoVLayout.setVerticalGroup(
            PBuscarProductoVLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 464, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout jPanel10Layout = new javax.swing.GroupLayout(jPanel10);
        jPanel10.setLayout(jPanel10Layout);
        jPanel10Layout.setHorizontalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );
        jPanel10Layout.setVerticalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );

        DetalleCCVenta.setTitle("AMPADMIN");
        DetalleCCVenta.setLocationByPlatform(true);
        DetalleCCVenta.setMinimumSize(new java.awt.Dimension(507, 664));
        DetalleCCVenta.setResizable(false);
        DetalleCCVenta.getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        PanelDetalleCCVenta.setBackground(new java.awt.Color(255, 255, 255));
        PanelDetalleCCVenta.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblNumVentaDCC.setBackground(new java.awt.Color(40, 80, 108));
        lblNumVentaDCC.setFont(new java.awt.Font("Microsoft JhengHei", 1, 18)); // NOI18N
        lblNumVentaDCC.setForeground(new java.awt.Color(255, 255, 255));
        lblNumVentaDCC.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblNumVentaDCC.setText("Venta #3423");
        lblNumVentaDCC.setOpaque(true);
        PanelDetalleCCVenta.add(lblNumVentaDCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, -5, 510, 60));

        txtCliDCC.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtCliDCC.setForeground(new java.awt.Color(51, 51, 51));
        txtCliDCC.setText("Cliente: ");
        PanelDetalleCCVenta.add(txtCliDCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 60, 70, 30));

        txtDetalleDCC.setFont(new java.awt.Font("Microsoft JhengHei", 3, 14)); // NOI18N
        txtDetalleDCC.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        txtDetalleDCC.setText("Subtotal");
        txtDetalleDCC.setBorder(javax.swing.BorderFactory.createEtchedBorder(java.awt.Color.lightGray, java.awt.Color.darkGray));
        PanelDetalleCCVenta.add(txtDetalleDCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(405, 160, 100, -1));

        txtFechaDCC.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtFechaDCC.setForeground(new java.awt.Color(51, 51, 51));
        txtFechaDCC.setText("Fecha:");
        PanelDetalleCCVenta.add(txtFechaDCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(340, 60, 60, 30));

        lblFechaDCC.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        lblFechaDCC.setForeground(new java.awt.Color(19, 41, 129));
        lblFechaDCC.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblFechaDCC.setText("12-06-26");
        lblFechaDCC.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(0, 0, 0)));
        PanelDetalleCCVenta.add(lblFechaDCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(390, 60, 120, 30));

        lblClienteDCC.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        lblClienteDCC.setForeground(new java.awt.Color(19, 41, 129));
        lblClienteDCC.setText("Distribuidora Centro SRL");
        lblClienteDCC.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(0, 0, 0)));
        PanelDetalleCCVenta.add(lblClienteDCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 60, 260, 30));

        jScrollPane7.setBackground(new java.awt.Color(255, 255, 255));
        jScrollPane7.setBorder(javax.swing.BorderFactory.createEtchedBorder(java.awt.Color.gray, java.awt.Color.gray));
        jScrollPane7.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        PanelDetalleCCVenta.add(jScrollPane7, new org.netbeans.lib.awtextra.AbsoluteConstraints(5, 190, 500, 310));

        btnImprimirVentaDCC.setBackground(new java.awt.Color(255, 255, 153));
        btnImprimirVentaDCC.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnImprimirVentaDCC.setForeground(new java.awt.Color(51, 51, 51));
        btnImprimirVentaDCC.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/descargar.png"))); // NOI18N
        btnImprimirVentaDCC.setText("Imprimir");
        btnImprimirVentaDCC.setBorderPainted(false);
        btnImprimirVentaDCC.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnImprimirVentaDCC.setFocusPainted(false);
        btnImprimirVentaDCC.setFocusable(false);
        PanelDetalleCCVenta.add(btnImprimirVentaDCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(270, 620, 230, 40));

        txtMPDCC.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtMPDCC.setForeground(new java.awt.Color(51, 51, 51));
        txtMPDCC.setText("Método de pago:");
        PanelDetalleCCVenta.add(txtMPDCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 510, 150, 40));

        txtVendedorDCC.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtVendedorDCC.setForeground(new java.awt.Color(51, 51, 51));
        txtVendedorDCC.setText("Vendedor:");
        PanelDetalleCCVenta.add(txtVendedorDCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 90, 90, 30));

        txtTotalDCC.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtTotalDCC.setForeground(new java.awt.Color(51, 51, 51));
        txtTotalDCC.setText("Total: ");
        PanelDetalleCCVenta.add(txtTotalDCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 510, 50, 40));

        lblMPDCC.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblMPDCC.setForeground(new java.awt.Color(19, 41, 129));
        lblMPDCC.setText("Efectivo");
        PanelDetalleCCVenta.add(lblMPDCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(155, 510, 150, 40));

        lblTotalDCC.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblTotalDCC.setForeground(new java.awt.Color(19, 41, 129));
        lblTotalDCC.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblTotalDCC.setText("$0,00");
        PanelDetalleCCVenta.add(lblTotalDCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(360, 510, 140, 40));

        lblVendedorDCC.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        lblVendedorDCC.setForeground(new java.awt.Color(19, 41, 129));
        lblVendedorDCC.setText("Lucas Bondaruk");
        lblVendedorDCC.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(0, 0, 0)));
        PanelDetalleCCVenta.add(lblVendedorDCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(95, 90, 235, 30));

        btnCerrarDCC.setBackground(new java.awt.Color(122, 59, 59));
        btnCerrarDCC.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnCerrarDCC.setForeground(new java.awt.Color(255, 255, 255));
        btnCerrarDCC.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/btn-eliminar.png"))); // NOI18N
        btnCerrarDCC.setText("Cerrar");
        btnCerrarDCC.setBorderPainted(false);
        btnCerrarDCC.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnCerrarDCC.setFocusPainted(false);
        btnCerrarDCC.setFocusable(false);
        btnCerrarDCC.addActionListener(this::btnCerrarDCCActionPerformed);
        PanelDetalleCCVenta.add(btnCerrarDCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 620, 230, 40));

        txtTotalDCC1.setForeground(new java.awt.Color(51, 51, 51));
        txtTotalDCC1.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        txtTotalDCC1.setText("(IVA incluido)");
        PanelDetalleCCVenta.add(txtTotalDCC1, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 550, 190, 20));

        txtDetalleDCC1.setFont(new java.awt.Font("Microsoft JhengHei", 3, 14)); // NOI18N
        txtDetalleDCC1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        txtDetalleDCC1.setText("   DETALLE");
        txtDetalleDCC1.setBorder(javax.swing.BorderFactory.createEtchedBorder(java.awt.Color.lightGray, java.awt.Color.darkGray));
        PanelDetalleCCVenta.add(txtDetalleDCC1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 130, 510, -1));

        txtDetalleDCC2.setFont(new java.awt.Font("Microsoft JhengHei", 3, 14)); // NOI18N
        txtDetalleDCC2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        txtDetalleDCC2.setText("Producto");
        txtDetalleDCC2.setBorder(javax.swing.BorderFactory.createEtchedBorder(java.awt.Color.lightGray, java.awt.Color.darkGray));
        PanelDetalleCCVenta.add(txtDetalleDCC2, new org.netbeans.lib.awtextra.AbsoluteConstraints(5, 160, 290, -1));

        txtDetalleDCC3.setFont(new java.awt.Font("Microsoft JhengHei", 3, 14)); // NOI18N
        txtDetalleDCC3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        txtDetalleDCC3.setText("Cantidad");
        txtDetalleDCC3.setBorder(javax.swing.BorderFactory.createEtchedBorder(java.awt.Color.lightGray, java.awt.Color.darkGray));
        PanelDetalleCCVenta.add(txtDetalleDCC3, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 160, 100, -1));

        DetalleCCVenta.getContentPane().add(PanelDetalleCCVenta, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 510, 670));

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("AMPADMIN");
        setMinimumSize(new java.awt.Dimension(991, 777));
        setResizable(false);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        navbarADMInicio.setBackground(new java.awt.Color(225, 250, 255));
        navbarADMInicio.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblimg4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/NAVBAR.png"))); // NOI18N
        lblimg4.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        lblimg4.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lblimg4MouseClicked(evt);
            }
        });
        navbarADMInicio.add(lblimg4, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 200, 50));

        btnInicio4.setBackground(new java.awt.Color(204, 255, 255));
        btnInicio4.setForeground(new java.awt.Color(0, 51, 102));
        btnInicio4.setText("Inicio");
        btnInicio4.setBorderPainted(false);
        btnInicio4.setContentAreaFilled(false);
        btnInicio4.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnInicio4.addActionListener(this::btnInicio4ActionPerformed);
        navbarADMInicio.add(btnInicio4, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 0, 110, 50));

        btnInformes.setBackground(new java.awt.Color(204, 255, 255));
        btnInformes.setForeground(new java.awt.Color(0, 51, 102));
        btnInformes.setText("<html><center>Informes y<br>Estadísticas</center></html>");
        btnInformes.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        btnInformes.setBorderPainted(false);
        btnInformes.setContentAreaFilled(false);
        btnInformes.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnInformes.addActionListener(this::btnInformes4ActionPerformed);
        navbarADMInicio.add(btnInformes, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 0, 110, 50));

        btnCaja4.setBackground(new java.awt.Color(204, 255, 255));
        btnCaja4.setForeground(new java.awt.Color(0, 51, 102));
        btnCaja4.setText("Caja");
        btnCaja4.setBorderPainted(false);
        btnCaja4.setContentAreaFilled(false);
        btnCaja4.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnCaja4.addActionListener(this::btnCaja4ActionPerformed);
        navbarADMInicio.add(btnCaja4, new org.netbeans.lib.awtextra.AbsoluteConstraints(870, 0, 110, 50));

        btnProveedores4.setBackground(new java.awt.Color(204, 255, 255));
        btnProveedores4.setForeground(new java.awt.Color(0, 51, 102));
        btnProveedores4.setText("Proveedores");
        btnProveedores4.setBorderPainted(false);
        btnProveedores4.setContentAreaFilled(false);
        btnProveedores4.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnProveedores4.addActionListener(this::btnProveedores4ActionPerformed);
        navbarADMInicio.add(btnProveedores4, new org.netbeans.lib.awtextra.AbsoluteConstraints(760, 0, 110, 50));

        btnAdministracion4.setBackground(new java.awt.Color(204, 255, 255));
        btnAdministracion4.setForeground(new java.awt.Color(0, 51, 102));
        btnAdministracion4.setText("Administración");
        btnAdministracion4.setBorderPainted(false);
        btnAdministracion4.setContentAreaFilled(false);
        btnAdministracion4.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnAdministracion4.addActionListener(this::btnAdministracion4ActionPerformed);
        navbarADMInicio.add(btnAdministracion4, new org.netbeans.lib.awtextra.AbsoluteConstraints(540, 0, 110, 50));

        btnVentas4.setBackground(new java.awt.Color(204, 255, 255));
        btnVentas4.setForeground(new java.awt.Color(0, 51, 102));
        btnVentas4.setText("Ventas");
        btnVentas4.setBorderPainted(false);
        btnVentas4.setContentAreaFilled(false);
        btnVentas4.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnVentas4.addActionListener(this::btnVentas4ActionPerformed);
        navbarADMInicio.add(btnVentas4, new org.netbeans.lib.awtextra.AbsoluteConstraints(430, 0, 110, 50));

        btnProductos4.setBackground(new java.awt.Color(204, 255, 255));
        btnProductos4.setForeground(new java.awt.Color(0, 51, 102));
        btnProductos4.setText("Productos");
        btnProductos4.setBorderPainted(false);
        btnProductos4.setContentAreaFilled(false);
        btnProductos4.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnProductos4.addActionListener(this::btnProductos4ActionPerformed);
        navbarADMInicio.add(btnProductos4, new org.netbeans.lib.awtextra.AbsoluteConstraints(650, 0, 110, 50));

        getContentPane().add(navbarADMInicio, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 980, 50));

        InicioPanel.setBackground(new java.awt.Color(255, 255, 255));
        InicioPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        barritaEncabezado.setBackground(new java.awt.Color(11, 55, 86));

        javax.swing.GroupLayout barritaEncabezadoLayout = new javax.swing.GroupLayout(barritaEncabezado);
        barritaEncabezado.setLayout(barritaEncabezadoLayout);
        barritaEncabezadoLayout.setHorizontalGroup(
            barritaEncabezadoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 980, Short.MAX_VALUE)
        );
        barritaEncabezadoLayout.setVerticalGroup(
            barritaEncabezadoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 10, Short.MAX_VALUE)
        );

        InicioPanel.add(barritaEncabezado, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 50, 980, 10));

        PanelInicioPresentacion.setBackground(new java.awt.Color(255, 255, 255));
        PanelInicioPresentacion.setMaximumSize(new java.awt.Dimension(980, 680));
        PanelInicioPresentacion.setMinimumSize(new java.awt.Dimension(980, 680));
        PanelInicioPresentacion.setPreferredSize(new java.awt.Dimension(980, 680));
        PanelInicioPresentacion.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        btnConfiguracion.setBackground(new java.awt.Color(204, 204, 204));
        btnConfiguracion.setFont(new java.awt.Font("Segoe UI", 0, 20)); // NOI18N
        btnConfiguracion.setForeground(new java.awt.Color(51, 51, 51));
        btnConfiguracion.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/modificar.png"))); // NOI18N
        btnConfiguracion.setText("Configuración");
        btnConfiguracion.setBorder(null);
        btnConfiguracion.setBorderPainted(false);
        btnConfiguracion.setContentAreaFilled(false);
        btnConfiguracion.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnConfiguracion.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnConfiguracion.setIconTextGap(8);
        btnConfiguracion.addActionListener(this::btnConfiguracionActionPerformed);
        PanelInicioPresentacion.add(btnConfiguracion, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 630, 170, 40));

        btnCerrarSesionAMP.setBackground(new java.awt.Color(253, 202, 202));
        btnCerrarSesionAMP.setFont(new java.awt.Font("Segoe UI", 0, 20)); // NOI18N
        btnCerrarSesionAMP.setForeground(new java.awt.Color(80, 0, 0));
        btnCerrarSesionAMP.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/icono-cerrar-sesion.png"))); // NOI18N
        btnCerrarSesionAMP.setText("Cerrar sesión");
        btnCerrarSesionAMP.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(102, 0, 0)));
        btnCerrarSesionAMP.setBorderPainted(false);
        btnCerrarSesionAMP.setContentAreaFilled(false);
        btnCerrarSesionAMP.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnCerrarSesionAMP.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnCerrarSesionAMP.setIconTextGap(8);
        btnCerrarSesionAMP.addActionListener(this::btnCerrarSesionAMPActionPerformed);
        PanelInicioPresentacion.add(btnCerrarSesionAMP, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 630, 160, 40));

        imgAmp1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/imgPanelInicio.jpeg"))); // NOI18N
        PanelInicioPresentacion.add(imgAmp1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 980, 680));

        InicioPanel.add(PanelInicioPresentacion, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 60, 980, 680));

        PanelConfiguracion.setBackground(new java.awt.Color(255, 255, 255));
        PanelConfiguracion.setForeground(new java.awt.Color(255, 255, 255));
        PanelConfiguracion.setMaximumSize(new java.awt.Dimension(980, 690));
        PanelConfiguracion.setMinimumSize(new java.awt.Dimension(980, 690));
        PanelConfiguracion.setPreferredSize(new java.awt.Dimension(980, 690));
        PanelConfiguracion.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        PanelConfigSeleccion.setBackground(new java.awt.Color(255, 255, 255));
        PanelConfigSeleccion.setMaximumSize(new java.awt.Dimension(980, 690));
        PanelConfigSeleccion.setMinimumSize(new java.awt.Dimension(980, 690));
        PanelConfigSeleccion.setPreferredSize(new java.awt.Dimension(980, 690));
        PanelConfigSeleccion.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        btnAccesos.setBackground(new java.awt.Color(255, 255, 255));
        btnAccesos.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btnAccesos.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/accesos.png"))); // NOI18N
        btnAccesos.setText("ACCESOS");
        btnAccesos.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 0, 0, 1, new java.awt.Color(0, 0, 0)));
        btnAccesos.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnAccesos.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnAccesos.setOpaque(true);
        btnAccesos.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        btnAccesos.addActionListener(this::btnAccesosActionPerformed);
        PanelConfigSeleccion.add(btnAccesos, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 330, 400, 250));

        btnMiNegocio.setBackground(new java.awt.Color(255, 255, 255));
        btnMiNegocio.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btnMiNegocio.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/empresa.png"))); // NOI18N
        btnMiNegocio.setText("MI NEGOCIO");
        btnMiNegocio.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 1, new java.awt.Color(0, 0, 0)));
        btnMiNegocio.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnMiNegocio.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnMiNegocio.setOpaque(true);
        btnMiNegocio.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        btnMiNegocio.addActionListener(this::btnMiNegocioActionPerformed);
        PanelConfigSeleccion.add(btnMiNegocio, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 70, 410, 250));

        btnPersonal.setBackground(new java.awt.Color(255, 255, 255));
        btnPersonal.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btnPersonal.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/personas.png"))); // NOI18N
        btnPersonal.setText("PERSONAL");
        btnPersonal.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 1, 1, 0, new java.awt.Color(0, 0, 0)));
        btnPersonal.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnPersonal.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnPersonal.setOpaque(true);
        btnPersonal.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        btnPersonal.addActionListener(this::btnPersonalActionPerformed);
        PanelConfigSeleccion.add(btnPersonal, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 70, 400, 250));

        btnRoles.setBackground(new java.awt.Color(255, 255, 255));
        btnRoles.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btnRoles.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/roles.png"))); // NOI18N
        btnRoles.setText("ROLES");
        btnRoles.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 1, 0, 0, new java.awt.Color(0, 0, 0)));
        btnRoles.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnRoles.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnRoles.setOpaque(true);
        btnRoles.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        btnRoles.addActionListener(this::btnRolesActionPerformed);
        PanelConfigSeleccion.add(btnRoles, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 330, 400, 250));

        btnVolverAInicio.setBackground(new java.awt.Color(117, 41, 27));
        btnVolverAInicio.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        btnVolverAInicio.setForeground(new java.awt.Color(255, 255, 255));
        btnVolverAInicio.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/btn-eliminar.png"))); // NOI18N
        btnVolverAInicio.setText("Volver");
        btnVolverAInicio.setBorderPainted(false);
        btnVolverAInicio.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnVolverAInicio.setFocusPainted(false);
        btnVolverAInicio.addActionListener(this::btnVolverAInicioActionPerformed);
        PanelConfigSeleccion.add(btnVolverAInicio, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 610, 120, 40));

        jLabel10.setBackground(new java.awt.Color(11, 55, 86));
        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(255, 255, 255));
        jLabel10.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel10.setText("SELECCIONE UNA OPCIÓN");
        jLabel10.setToolTipText("");
        jLabel10.setOpaque(true);
        PanelConfigSeleccion.add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 980, 50));

        PanelConfiguracion.add(PanelConfigSeleccion, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 980, 690));

        PanelConfigMiNegocio.setBackground(new java.awt.Color(236, 255, 253));
        PanelConfigMiNegocio.setMaximumSize(new java.awt.Dimension(980, 690));
        PanelConfigMiNegocio.setMinimumSize(new java.awt.Dimension(980, 690));
        PanelConfigMiNegocio.setPreferredSize(new java.awt.Dimension(980, 690));
        PanelConfigMiNegocio.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setBackground(new java.awt.Color(11, 55, 86));
        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("MI NEGOCIO");
        jLabel1.setToolTipText("");
        jLabel1.setOpaque(true);
        PanelConfigMiNegocio.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 980, 50));

        txtTelEmpresa.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        txtTelEmpresa.setForeground(new java.awt.Color(0, 102, 153));
        txtTelEmpresa.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtTelEmpresa.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(java.awt.Color.gray, java.awt.Color.darkGray), "Teléfono:", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 2, 24))); // NOI18N
        PanelConfigMiNegocio.add(txtTelEmpresa, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 450, 860, 80));

        txtNomEmpresa.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        txtNomEmpresa.setForeground(new java.awt.Color(0, 102, 153));
        txtNomEmpresa.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtNomEmpresa.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(java.awt.Color.gray, java.awt.Color.darkGray), "Nombre/Razón Social: ", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 2, 24))); // NOI18N
        PanelConfigMiNegocio.add(txtNomEmpresa, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 120, 860, 80));

        txtDomEmpresa.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        txtDomEmpresa.setForeground(new java.awt.Color(0, 102, 153));
        txtDomEmpresa.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtDomEmpresa.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(java.awt.Color.gray, java.awt.Color.darkGray), "Domicilio: ", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 2, 24))); // NOI18N
        PanelConfigMiNegocio.add(txtDomEmpresa, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 230, 860, 80));

        txtProvEmpresa.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        txtProvEmpresa.setForeground(new java.awt.Color(0, 102, 153));
        txtProvEmpresa.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtProvEmpresa.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(java.awt.Color.gray, java.awt.Color.darkGray), "Provincia:", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 2, 24))); // NOI18N
        PanelConfigMiNegocio.add(txtProvEmpresa, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 340, 860, 80));

        btnGuardarEmpresa.setBackground(new java.awt.Color(32, 143, 61));
        btnGuardarEmpresa.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        btnGuardarEmpresa.setForeground(new java.awt.Color(255, 255, 255));
        btnGuardarEmpresa.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/tick.png"))); // NOI18N
        btnGuardarEmpresa.setText("Guardar");
        btnGuardarEmpresa.setBorderPainted(false);
        btnGuardarEmpresa.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnGuardarEmpresa.setFocusPainted(false);
        btnGuardarEmpresa.addActionListener(this::btnGuardarEmpresaActionPerformed);
        PanelConfigMiNegocio.add(btnGuardarEmpresa, new org.netbeans.lib.awtextra.AbsoluteConstraints(790, 590, 130, 50));

        btnVolverASeleccionC.setBackground(new java.awt.Color(117, 41, 27));
        btnVolverASeleccionC.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        btnVolverASeleccionC.setForeground(new java.awt.Color(255, 255, 255));
        btnVolverASeleccionC.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/btn-eliminar.png"))); // NOI18N
        btnVolverASeleccionC.setText("Volver");
        btnVolverASeleccionC.setBorderPainted(false);
        btnVolverASeleccionC.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnVolverASeleccionC.setFocusPainted(false);
        btnVolverASeleccionC.addActionListener(this::btnVolverASeleccionCActionPerformed);
        PanelConfigMiNegocio.add(btnVolverASeleccionC, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 590, 130, 50));

        PanelConfiguracion.add(PanelConfigMiNegocio, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 980, 690));

        PanelConfigPersonal.setBackground(new java.awt.Color(236, 255, 253));
        PanelConfigPersonal.setMaximumSize(new java.awt.Dimension(980, 690));
        PanelConfigPersonal.setMinimumSize(new java.awt.Dimension(980, 690));
        PanelConfigPersonal.setPreferredSize(new java.awt.Dimension(980, 690));
        PanelConfigPersonal.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel6.setBackground(new java.awt.Color(11, 55, 86));
        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(255, 255, 255));
        jLabel6.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel6.setText("PERSONAL");
        jLabel6.setToolTipText("");
        jLabel6.setOpaque(true);
        PanelConfigPersonal.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 980, 50));

        btnVolverASeleccionC1.setBackground(new java.awt.Color(117, 41, 27));
        btnVolverASeleccionC1.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        btnVolverASeleccionC1.setForeground(new java.awt.Color(255, 255, 255));
        btnVolverASeleccionC1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/btn-eliminar.png"))); // NOI18N
        btnVolverASeleccionC1.setText("Volver");
        btnVolverASeleccionC1.setBorderPainted(false);
        btnVolverASeleccionC1.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnVolverASeleccionC1.setFocusPainted(false);
        btnVolverASeleccionC1.addActionListener(this::btnVolverASeleccionC1ActionPerformed);
        PanelConfigPersonal.add(btnVolverASeleccionC1, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 613, 130, 50));

        DatosEmpleado.setBackground(new java.awt.Color(255, 255, 255));
        DatosEmpleado.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(java.awt.Color.darkGray, java.awt.Color.darkGray), "DATOS DE LA PERSONA", javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.TOP, new java.awt.Font("Segoe UI", 1, 14))); // NOI18N
        DatosEmpleado.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        txtNomUsuario.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtNomUsuario.setForeground(new java.awt.Color(0, 102, 153));
        txtNomUsuario.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtNomUsuario.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(java.awt.Color.gray, java.awt.Color.darkGray), "Nombre:", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 2, 16))); // NOI18N
        DatosEmpleado.add(txtNomUsuario, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 40, 500, 60));

        txtTelUsuario.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtTelUsuario.setForeground(new java.awt.Color(0, 102, 153));
        txtTelUsuario.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtTelUsuario.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(java.awt.Color.gray, java.awt.Color.darkGray), "Teléfono:", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 2, 16))); // NOI18N
        DatosEmpleado.add(txtTelUsuario, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 110, 500, 60));

        txtDomUsuario.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtDomUsuario.setForeground(new java.awt.Color(0, 102, 153));
        txtDomUsuario.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtDomUsuario.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(java.awt.Color.gray, java.awt.Color.darkGray), "Domicilio:", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 2, 16))); // NOI18N
        DatosEmpleado.add(txtDomUsuario, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 180, 500, 60));

        txtMailUsuario.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtMailUsuario.setForeground(new java.awt.Color(0, 102, 153));
        txtMailUsuario.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtMailUsuario.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(java.awt.Color.gray, java.awt.Color.darkGray), "Mail:", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 2, 16))); // NOI18N
        DatosEmpleado.add(txtMailUsuario, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 250, 500, 60));

        cbRolesPersonal.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        cbRolesPersonal.setForeground(new java.awt.Color(0, 102, 153));
        cbRolesPersonal.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(java.awt.Color.gray, java.awt.Color.darkGray), "Rol: ", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 16))); // NOI18N
        DatosEmpleado.add(cbRolesPersonal, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 390, 500, 60));

        btnGuardarUsuario.setBackground(new java.awt.Color(32, 143, 61));
        btnGuardarUsuario.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        btnGuardarUsuario.setForeground(new java.awt.Color(255, 255, 255));
        btnGuardarUsuario.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/btn-agregar.png"))); // NOI18N
        btnGuardarUsuario.setText("Agregar");
        btnGuardarUsuario.setBorderPainted(false);
        btnGuardarUsuario.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnGuardarUsuario.setFocusPainted(false);
        btnGuardarUsuario.addActionListener(this::btnGuardarUsuarioActionPerformed);
        DatosEmpleado.add(btnGuardarUsuario, new org.netbeans.lib.awtextra.AbsoluteConstraints(390, 465, 130, 40));

        btnModificarUsuario.setBackground(new java.awt.Color(153, 153, 153));
        btnModificarUsuario.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        btnModificarUsuario.setForeground(new java.awt.Color(255, 255, 255));
        btnModificarUsuario.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/btn-modificar.png"))); // NOI18N
        btnModificarUsuario.setText("Modificar");
        btnModificarUsuario.setBorderPainted(false);
        btnModificarUsuario.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnModificarUsuario.setFocusPainted(false);
        btnModificarUsuario.addActionListener(this::btnModificarUsuarioActionPerformed);
        DatosEmpleado.add(btnModificarUsuario, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 465, 130, 40));

        txtClaveUsuario.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtClaveUsuario.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtClaveUsuario.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(java.awt.Color.gray, java.awt.Color.darkGray), "Clave de acceso: ", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 2, 16))); // NOI18N
        DatosEmpleado.add(txtClaveUsuario, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 320, 500, 60));

        btnLimpiarCamposP.setBackground(new java.awt.Color(102, 153, 255));
        btnLimpiarCamposP.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        btnLimpiarCamposP.setForeground(new java.awt.Color(255, 255, 255));
        btnLimpiarCamposP.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/rehacer_1.png"))); // NOI18N
        btnLimpiarCamposP.setText("Limpiar");
        btnLimpiarCamposP.setBorderPainted(false);
        btnLimpiarCamposP.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnLimpiarCamposP.setFocusPainted(false);
        btnLimpiarCamposP.addActionListener(this::btnLimpiarCamposPActionPerformed);
        DatosEmpleado.add(btnLimpiarCamposP, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 465, 130, 40));

        PanelConfigPersonal.add(DatosEmpleado, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 80, 540, 520));

        HistorialEmpleados.setBackground(new java.awt.Color(255, 255, 255));
        HistorialEmpleados.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(java.awt.Color.darkGray, java.awt.Color.darkGray), "MI PERSONAL", javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.TOP, new java.awt.Font("Segoe UI", 1, 14))); // NOI18N
        HistorialEmpleados.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tablaMiPersonal.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null},
                {null, null},
                {null, null},
                {null, null}
            },
            new String [] {
                "Nombre", "Rol"
            }
        ));
        tablaMiPersonal.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        tablaMiPersonal.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tablaMiPersonalMouseClicked(evt);
            }
        });
        jScrollPane6.setViewportView(tablaMiPersonal);

        HistorialEmpleados.add(jScrollPane6, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 37, 280, 410));

        btnEliminarPersonal.setBackground(new java.awt.Color(255, 102, 102));
        btnEliminarPersonal.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        btnEliminarPersonal.setForeground(new java.awt.Color(255, 255, 255));
        btnEliminarPersonal.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/basura.png"))); // NOI18N
        btnEliminarPersonal.setText("Borrar");
        btnEliminarPersonal.setBorderPainted(false);
        btnEliminarPersonal.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnEliminarPersonal.setFocusPainted(false);
        btnEliminarPersonal.addActionListener(this::btnEliminarPersonalActionPerformed);
        HistorialEmpleados.add(btnEliminarPersonal, new org.netbeans.lib.awtextra.AbsoluteConstraints(166, 465, 130, 40));

        PanelConfigPersonal.add(HistorialEmpleados, new org.netbeans.lib.awtextra.AbsoluteConstraints(610, 80, 310, 520));

        PanelConfiguracion.add(PanelConfigPersonal, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 980, 690));

        PanelConfigRoles.setBackground(new java.awt.Color(236, 255, 253));
        PanelConfigRoles.setMaximumSize(new java.awt.Dimension(980, 690));
        PanelConfigRoles.setMinimumSize(new java.awt.Dimension(980, 690));
        PanelConfigRoles.setPreferredSize(new java.awt.Dimension(980, 690));
        PanelConfigRoles.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel8.setBackground(new java.awt.Color(11, 55, 86));
        jLabel8.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(255, 255, 255));
        jLabel8.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel8.setText("ROLES");
        jLabel8.setToolTipText("");
        jLabel8.setOpaque(true);
        PanelConfigRoles.add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 980, 50));

        btnRolesVolver.setBackground(new java.awt.Color(117, 41, 27));
        btnRolesVolver.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        btnRolesVolver.setForeground(new java.awt.Color(255, 255, 255));
        btnRolesVolver.setText("Volver");
        btnRolesVolver.setBorderPainted(false);
        btnRolesVolver.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnRolesVolver.setFocusPainted(false);
        btnRolesVolver.addActionListener(this::btnRolesVolverActionPerformed);
        PanelConfigRoles.add(btnRolesVolver, new org.netbeans.lib.awtextra.AbsoluteConstraints(810, 640, 120, 30));

        pnlRolesContenido.setBackground(new java.awt.Color(255, 255, 255));
        pnlRolesContenido.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        pnlRolesContenido.setLayout(new java.awt.BorderLayout());

        pnlRolesSelector.setBorder(javax.swing.BorderFactory.createTitledBorder("Seleccionar Rol"));

        jLabel2.setText("Rol:");

        jLabel3.setText("Descripción:");

        txtRolesDescripcion.setEditable(false);

        javax.swing.GroupLayout pnlRolesSelectorLayout = new javax.swing.GroupLayout(pnlRolesSelector);
        pnlRolesSelector.setLayout(pnlRolesSelectorLayout);
        pnlRolesSelectorLayout.setHorizontalGroup(
            pnlRolesSelectorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlRolesSelectorLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlRolesSelectorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlRolesSelectorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtRolesDescripcion)
                    .addGroup(pnlRolesSelectorLayout.createSequentialGroup()
                        .addComponent(cmbRolesRol, javax.swing.GroupLayout.PREFERRED_SIZE, 122, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 701, Short.MAX_VALUE)))
                .addContainerGap())
        );
        pnlRolesSelectorLayout.setVerticalGroup(
            pnlRolesSelectorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlRolesSelectorLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlRolesSelectorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(cmbRolesRol, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlRolesSelectorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(txtRolesDescripcion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pnlRolesContenido.add(pnlRolesSelector, java.awt.BorderLayout.LINE_START);

        PanelConfigRoles.add(pnlRolesContenido, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 60, 930, 100));
        pnlRolesContenido.getAccessibleContext().setAccessibleName("");

        scrollRoles.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));

        pnlRolesModulos.setBackground(new java.awt.Color(236, 255, 253));
        pnlRolesModulos.setLayout(new java.awt.GridLayout(0, 3, 12, 12));

        pnlRolInformes.setBackground(new java.awt.Color(255, 255, 255));
        pnlRolInformes.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        pnlRolInformes.setMaximumSize(new java.awt.Dimension(327, 368));
        pnlRolInformes.setPreferredSize(new java.awt.Dimension(36, 46));
        pnlRolInformes.setLayout(new java.awt.GridLayout(0, 1));

        chkRolInformes.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        chkRolInformes.setText("Informes");
        pnlRolInformes.add(chkRolInformes);

        chkRolInfOperativos.setText("Informes operativos");
        chkRolInfOperativos.addActionListener(this::chkRolInfOperativosActionPerformed);
        pnlRolInformes.add(chkRolInfOperativos);

        chkRolInfGerenciales.setText("Informes Gerenciales");
        pnlRolInformes.add(chkRolInfGerenciales);

        pnlRolesModulos.add(pnlRolInformes);

        PnlRolEstadisticas.setBackground(new java.awt.Color(255, 255, 255));
        PnlRolEstadisticas.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        PnlRolEstadisticas.setMaximumSize(new java.awt.Dimension(328, 368));
        PnlRolEstadisticas.setLayout(new java.awt.GridLayout(0, 1));

        chkRolEstadisticas.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        chkRolEstadisticas.setText("Estadísticas");
        PnlRolEstadisticas.add(chkRolEstadisticas);

        chkRolEstVendedores.setText("Estadísticas de vendedores");
        PnlRolEstadisticas.add(chkRolEstVendedores);

        chkRolEstVentas.setText("Estadísticas de ventas");
        PnlRolEstadisticas.add(chkRolEstVentas);

        pnlRolesModulos.add(PnlRolEstadisticas);

        pnlRolVentas.setBackground(new java.awt.Color(255, 255, 255));
        pnlRolVentas.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        pnlRolVentas.setLayout(new java.awt.GridLayout(0, 1));

        chkRolVentas.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        chkRolVentas.setText("Ventas");
        chkRolVentas.addActionListener(this::chkRolVentasActionPerformed);
        pnlRolVentas.add(chkRolVentas);

        pnlRolesModulos.add(pnlRolVentas);

        pnlRolAdministracion.setBackground(new java.awt.Color(255, 255, 255));
        pnlRolAdministracion.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        pnlRolAdministracion.setLayout(new java.awt.GridLayout(0, 1));

        chkRolAdministracion.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        chkRolAdministracion.setText("Administración");
        pnlRolAdministracion.add(chkRolAdministracion);

        chkRolAdmPagos.setText("Pagos");
        pnlRolAdministracion.add(chkRolAdmPagos);

        chkRolAdmClientes.setText("Clientes");
        pnlRolAdministracion.add(chkRolAdmClientes);

        chkRolAdmListas.setText("Actualizar");
        pnlRolAdministracion.add(chkRolAdmListas);

        pnlRolesModulos.add(pnlRolAdministracion);

        pnlRolProductos.setBackground(new java.awt.Color(255, 255, 255));
        pnlRolProductos.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        pnlRolProductos.setLayout(new java.awt.GridLayout(0, 1));

        chkRolProductos.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        chkRolProductos.setText("Productos");
        pnlRolProductos.add(chkRolProductos);

        chkRolProdListas.setText("Listas de Productos");
        pnlRolProductos.add(chkRolProdListas);

        chkRolProdGestionar.setText("Gestionar Productos");
        pnlRolProductos.add(chkRolProdGestionar);

        chkRolProdActualizar.setText("Actualizar Productos");
        pnlRolProductos.add(chkRolProdActualizar);

        pnlRolesModulos.add(pnlRolProductos);

        pnlRolProveedores.setBackground(new java.awt.Color(255, 255, 255));
        pnlRolProveedores.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        pnlRolProveedores.setLayout(new java.awt.GridLayout(0, 1));

        chkRolProveedores.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        chkRolProveedores.setText("Proveedores");
        pnlRolProveedores.add(chkRolProveedores);

        pnlRolesModulos.add(pnlRolProveedores);

        pnlRolCaja.setBackground(new java.awt.Color(255, 255, 255));
        pnlRolCaja.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        pnlRolCaja.setLayout(new java.awt.GridLayout(0, 1));

        chkRolCaja.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        chkRolCaja.setText("Caja");
        pnlRolCaja.add(chkRolCaja);

        chkRolCajaCobros.setText("Cobros");
        pnlRolCaja.add(chkRolCajaCobros);

        chkRolCajaDevoluciones.setText("Devoluciones");
        pnlRolCaja.add(chkRolCajaDevoluciones);

        chkRolCajaTransferencias.setText("Transferencias");
        pnlRolCaja.add(chkRolCajaTransferencias);

        chkRolCajaHistorial.setText("Historial");
        pnlRolCaja.add(chkRolCajaHistorial);

        pnlRolesModulos.add(pnlRolCaja);

        scrollRoles.setViewportView(pnlRolesModulos);

        PanelConfigRoles.add(scrollRoles, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 160, 930, 450));

        pnlRolesBotones.setBackground(new java.awt.Color(236, 255, 253));
        pnlRolesBotones.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));

        btnRolesDescartar.setText("Descartar cambios");
        btnRolesDescartar.setPreferredSize(new java.awt.Dimension(150, 23));
        pnlRolesBotones.add(btnRolesDescartar);

        btnRolesGuardar.setBackground(new java.awt.Color(0, 204, 0));
        btnRolesGuardar.setForeground(new java.awt.Color(255, 255, 255));
        btnRolesGuardar.setText(" Guardar cambios");
        btnRolesGuardar.setPreferredSize(new java.awt.Dimension(150, 23));
        pnlRolesBotones.add(btnRolesGuardar);

        PanelConfigRoles.add(pnlRolesBotones, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 640, 380, 40));

        PanelConfiguracion.add(PanelConfigRoles, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 980, 690));

        PanelConfigAccesos.setBackground(new java.awt.Color(236, 255, 253));
        PanelConfigAccesos.setMaximumSize(new java.awt.Dimension(980, 690));
        PanelConfigAccesos.setMinimumSize(new java.awt.Dimension(980, 690));
        PanelConfigAccesos.setPreferredSize(new java.awt.Dimension(980, 690));
        PanelConfigAccesos.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel11.setBackground(new java.awt.Color(11, 55, 86));
        jLabel11.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(255, 255, 255));
        jLabel11.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel11.setText("ACCESOS");
        jLabel11.setToolTipText("");
        jLabel11.setOpaque(true);
        PanelConfigAccesos.add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 980, 50));

        btnAccVolver.setBackground(new java.awt.Color(117, 41, 27));
        btnAccVolver.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        btnAccVolver.setForeground(new java.awt.Color(255, 255, 255));
        btnAccVolver.setText("Volver");
        btnAccVolver.setBorderPainted(false);
        btnAccVolver.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnAccVolver.setFocusPainted(false);
        btnAccVolver.addActionListener(this::btnAccVolverActionPerformed);
        PanelConfigAccesos.add(btnAccVolver, new org.netbeans.lib.awtextra.AbsoluteConstraints(810, 640, 120, 30));

        pnlAccContenido.setBackground(new java.awt.Color(255, 255, 255));
        pnlAccContenido.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        pnlAccContenido.setLayout(new java.awt.BorderLayout());

        pnlAccSelector.setBorder(javax.swing.BorderFactory.createTitledBorder("Seleccionar Rol"));

        jLabel4.setText("Rol:");

        jLabel5.setText("Rol Actual:");

        txtAccRolActual.setEditable(false);

        jLabel13.setText("Buscar:");

        jLabel14.setText("Usuario:");

        txtAccMail.setEditable(false);
        txtAccMail.setBackground(new java.awt.Color(204, 204, 204));

        jLabel15.setText("Mail:");

        lblAccNota.setFont(new java.awt.Font("Corbel Light", 3, 12)); // NOI18N
        lblAccNota.setForeground(new java.awt.Color(102, 102, 102));
        lblAccNota.setText("Los permisos mostrados son los de la plantilla del rol seleccionado. Para modificarlos, usá la sección Roles.");

        javax.swing.GroupLayout pnlAccSelectorLayout = new javax.swing.GroupLayout(pnlAccSelector);
        pnlAccSelector.setLayout(pnlAccSelectorLayout);
        pnlAccSelectorLayout.setHorizontalGroup(
            pnlAccSelectorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlAccSelectorLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlAccSelectorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlAccSelectorLayout.createSequentialGroup()
                        .addGroup(pnlAccSelectorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel13, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel15, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(38, 38, 38)
                        .addGroup(pnlAccSelectorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(pnlAccSelectorLayout.createSequentialGroup()
                                .addComponent(cmbAccRol, javax.swing.GroupLayout.PREFERRED_SIZE, 122, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 0, Short.MAX_VALUE))
                            .addGroup(pnlAccSelectorLayout.createSequentialGroup()
                                .addGroup(pnlAccSelectorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(pnlAccSelectorLayout.createSequentialGroup()
                                        .addComponent(txtAccMail, javax.swing.GroupLayout.PREFERRED_SIZE, 227, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(0, 0, Short.MAX_VALUE))
                                    .addGroup(pnlAccSelectorLayout.createSequentialGroup()
                                        .addGroup(pnlAccSelectorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                            .addComponent(cmbAccUsuario, 0, 122, Short.MAX_VALUE)
                                            .addComponent(txtAccBuscar))
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(lblAccNota)))
                                .addContainerGap())))
                    .addGroup(pnlAccSelectorLayout.createSequentialGroup()
                        .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtAccRolActual, javax.swing.GroupLayout.DEFAULT_SIZE, 815, Short.MAX_VALUE)
                        .addGap(14, 14, 14))))
        );
        pnlAccSelectorLayout.setVerticalGroup(
            pnlAccSelectorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlAccSelectorLayout.createSequentialGroup()
                .addGroup(pnlAccSelectorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(pnlAccSelectorLayout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(pnlAccSelectorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtAccBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel13))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED))
                    .addGroup(pnlAccSelectorLayout.createSequentialGroup()
                        .addComponent(lblAccNota, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(25, 25, 25)))
                .addGroup(pnlAccSelectorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cmbAccUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel14))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlAccSelectorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtAccMail, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel15))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlAccSelectorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(cmbAccRol, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlAccSelectorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtAccRolActual, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel5))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pnlAccContenido.add(pnlAccSelector, java.awt.BorderLayout.LINE_START);

        PanelConfigAccesos.add(pnlAccContenido, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 60, 930, 190));

        scrollAccModulos.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));

        pnlRolesModulos1.setBackground(new java.awt.Color(236, 255, 253));
        pnlRolesModulos1.setLayout(new java.awt.GridLayout(0, 3, 12, 12));

        pnlRolInformes1.setBackground(new java.awt.Color(255, 255, 255));
        pnlRolInformes1.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        pnlRolInformes1.setMaximumSize(new java.awt.Dimension(327, 368));
        pnlRolInformes1.setPreferredSize(new java.awt.Dimension(36, 46));
        pnlRolInformes1.setLayout(new java.awt.GridLayout(0, 1));

        chkAccInformes.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        chkAccInformes.setText("Informes");
        pnlRolInformes1.add(chkAccInformes);

        chkAccInfOperativos.setText("Informes operativos");
        pnlRolInformes1.add(chkAccInfOperativos);

        chkAccInfGerenciales.setText("Informes Gerenciales");
        pnlRolInformes1.add(chkAccInfGerenciales);

        pnlRolesModulos1.add(pnlRolInformes1);

        PnlAccEstadisticas.setBackground(new java.awt.Color(255, 255, 255));
        PnlAccEstadisticas.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        PnlAccEstadisticas.setMaximumSize(new java.awt.Dimension(328, 368));
        PnlAccEstadisticas.setLayout(new java.awt.GridLayout(0, 1));

        chkAccEstadisticas.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        chkAccEstadisticas.setText("Estadísticas");
        PnlAccEstadisticas.add(chkAccEstadisticas);

        chkAccEstVendedores.setText("Estadísticas de vendedores");
        PnlAccEstadisticas.add(chkAccEstVendedores);

        chkAccEstVentas.setText("Estadísticas de ventas");
        PnlAccEstadisticas.add(chkAccEstVentas);

        pnlRolesModulos1.add(PnlAccEstadisticas);

        pnlAccVentas.setBackground(new java.awt.Color(255, 255, 255));
        pnlAccVentas.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        pnlAccVentas.setLayout(new java.awt.GridLayout(0, 1));

        chkAccVentas.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        chkAccVentas.setText("Ventas");
        chkAccVentas.addActionListener(this::chkAccVentasActionPerformed);
        pnlAccVentas.add(chkAccVentas);

        pnlRolesModulos1.add(pnlAccVentas);

        pnlAccAdministracion.setBackground(new java.awt.Color(255, 255, 255));
        pnlAccAdministracion.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        pnlAccAdministracion.setLayout(new java.awt.GridLayout(0, 1));

        chkAccAdministracion.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        chkAccAdministracion.setText("Administración");
        pnlAccAdministracion.add(chkAccAdministracion);

        chkAccAdmPagos.setText("Pagos");
        pnlAccAdministracion.add(chkAccAdmPagos);

        chkAccAdmClientes.setText("Clientes");
        pnlAccAdministracion.add(chkAccAdmClientes);

        chkAccAdmListas.setText("Actualizar");
        pnlAccAdministracion.add(chkAccAdmListas);

        pnlRolesModulos1.add(pnlAccAdministracion);

        pnlAccProductos.setBackground(new java.awt.Color(255, 255, 255));
        pnlAccProductos.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        pnlAccProductos.setLayout(new java.awt.GridLayout(0, 1));

        chkAccProductos.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        chkAccProductos.setText("Productos");
        pnlAccProductos.add(chkAccProductos);

        chkAccProdListas.setText("Listas de Productos");
        pnlAccProductos.add(chkAccProdListas);

        chkAccProdGestionar.setText("Gestionar Productos");
        pnlAccProductos.add(chkAccProdGestionar);

        chkAccProdActualizar.setText("Actualizar Productos");
        pnlAccProductos.add(chkAccProdActualizar);

        pnlRolesModulos1.add(pnlAccProductos);

        pnlAccProveedores.setBackground(new java.awt.Color(255, 255, 255));
        pnlAccProveedores.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        pnlAccProveedores.setLayout(new java.awt.GridLayout(0, 1));

        chkAccProveedores.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        chkAccProveedores.setText("Proveedores");
        pnlAccProveedores.add(chkAccProveedores);

        pnlRolesModulos1.add(pnlAccProveedores);

        pnlAccCaja.setBackground(new java.awt.Color(255, 255, 255));
        pnlAccCaja.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        pnlAccCaja.setLayout(new java.awt.GridLayout(0, 1));

        chkAccCaja.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        chkAccCaja.setText("Caja");
        pnlAccCaja.add(chkAccCaja);

        chkAccCajaCobros.setText("Cobros");
        pnlAccCaja.add(chkAccCajaCobros);

        chkAccCajaDevoluciones.setText("Devoluciones");
        pnlAccCaja.add(chkAccCajaDevoluciones);

        chkAccCajaTransferencias.setText("Transferencias");
        pnlAccCaja.add(chkAccCajaTransferencias);

        chkAccCajaHistorial.setText("Historial");
        pnlAccCaja.add(chkAccCajaHistorial);

        pnlRolesModulos1.add(pnlAccCaja);

        scrollAccModulos.setViewportView(pnlRolesModulos1);

        PanelConfigAccesos.add(scrollAccModulos, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 260, 930, 330));

        pnlAccBotones.setBackground(new java.awt.Color(236, 255, 253));
        pnlAccBotones.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));

        btnAccDescartar.setText("Descartar cambios");
        btnAccDescartar.setPreferredSize(new java.awt.Dimension(150, 23));
        pnlAccBotones.add(btnAccDescartar);

        btnAccGuardar.setBackground(new java.awt.Color(0, 204, 0));
        btnAccGuardar.setForeground(new java.awt.Color(255, 255, 255));
        btnAccGuardar.setText(" Guardar cambios");
        btnAccGuardar.setPreferredSize(new java.awt.Dimension(150, 23));
        pnlAccBotones.add(btnAccGuardar);

        PanelConfigAccesos.add(pnlAccBotones, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 640, 380, 40));

        PanelConfiguracion.add(PanelConfigAccesos, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 980, 690));

        InicioPanel.add(PanelConfiguracion, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 50, 980, 690));

        getContentPane().add(InicioPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 980, 740));

        administracionPanel.setBackground(new java.awt.Color(255, 255, 255));
        administracionPanel.setMaximumSize(new java.awt.Dimension(980, 740));
        administracionPanel.setMinimumSize(new java.awt.Dimension(980, 740));
        administracionPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        SubNavBarAdministracion.setBackground(new java.awt.Color(0, 0, 0));
        SubNavBarAdministracion.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        btnAClientes.setBackground(new java.awt.Color(38, 90, 142));
        btnAClientes.setForeground(new java.awt.Color(255, 255, 255));
        btnAClientes.setText("Clientes");
        btnAClientes.setBorderPainted(false);
        btnAClientes.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnAClientes.addActionListener(this::btnAClientesActionPerformed);
        SubNavBarAdministracion.add(btnAClientes, new org.netbeans.lib.awtextra.AbsoluteConstraints(547, 0, 100, 50));

        btnAPagos.setBackground(new java.awt.Color(20, 52, 83));
        btnAPagos.setForeground(new java.awt.Color(255, 255, 255));
        btnAPagos.setText("Cobros");
        btnAPagos.setBorderPainted(false);
        btnAPagos.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnAPagos.addActionListener(this::btnAPagosActionPerformed);
        SubNavBarAdministracion.add(btnAPagos, new org.netbeans.lib.awtextra.AbsoluteConstraints(441, 0, 100, 50));

        btnAListas.setBackground(new java.awt.Color(20, 52, 83));
        btnAListas.setForeground(new java.awt.Color(255, 255, 255));
        btnAListas.setText("Listas");
        btnAListas.setBorderPainted(false);
        btnAListas.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnAListas.addActionListener(this::btnAListasActionPerformed);
        SubNavBarAdministracion.add(btnAListas, new org.netbeans.lib.awtextra.AbsoluteConstraints(653, 0, 100, 50));

        administracionPanel.add(SubNavBarAdministracion, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 50, 980, 50));

        InicioAdmPanel.setBackground(new java.awt.Color(255, 255, 255));

        jLabel43.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/administracion-img.png"))); // NOI18N

        jLabel45.setFont(new java.awt.Font("Times New Roman", 0, 48)); // NOI18N
        jLabel45.setForeground(new java.awt.Color(20, 52, 83));
        jLabel45.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel45.setText("ADMINISTRACIÓN");

        jLabel46.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        jLabel46.setText("En esta sección podrás gestionar las ventas y cobros");

        jLabel56.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        jLabel56.setText("de las cuentas corrientes de la empresa.");

        javax.swing.GroupLayout InicioAdmPanelLayout = new javax.swing.GroupLayout(InicioAdmPanel);
        InicioAdmPanel.setLayout(InicioAdmPanelLayout);
        InicioAdmPanelLayout.setHorizontalGroup(
            InicioAdmPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(InicioAdmPanelLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel43, javax.swing.GroupLayout.PREFERRED_SIZE, 500, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(InicioAdmPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(InicioAdmPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(jLabel45, javax.swing.GroupLayout.PREFERRED_SIZE, 430, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel46, javax.swing.GroupLayout.PREFERRED_SIZE, 430, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jLabel56, javax.swing.GroupLayout.PREFERRED_SIZE, 330, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(5, 5, 5))
        );
        InicioAdmPanelLayout.setVerticalGroup(
            InicioAdmPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(InicioAdmPanelLayout.createSequentialGroup()
                .addGroup(InicioAdmPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(InicioAdmPanelLayout.createSequentialGroup()
                        .addGap(219, 219, 219)
                        .addComponent(jLabel45, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(31, 31, 31)
                        .addComponent(jLabel46, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel56, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(InicioAdmPanelLayout.createSequentialGroup()
                        .addGap(121, 121, 121)
                        .addComponent(jLabel43)))
                .addGap(159, 159, 159))
        );

        administracionPanel.add(InicioAdmPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 100, 980, 640));

        GestionAdmPanel.setBackground(new java.awt.Color(255, 255, 255));
        GestionAdmPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        regEmp.setBackground(new java.awt.Color(255, 255, 255));
        regEmp.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        txtCuit.setFont(new java.awt.Font("Microsoft JhengHei", 1, 18)); // NOI18N
        txtCuit.setForeground(new java.awt.Color(11, 61, 86));
        txtCuit.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtCuit.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(), "CUIT/CUIL:", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 18))); // NOI18N
        regEmp.add(txtCuit, new org.netbeans.lib.awtextra.AbsoluteConstraints(580, 220, 370, 60));

        txtMail.setFont(new java.awt.Font("Microsoft JhengHei", 1, 18)); // NOI18N
        txtMail.setForeground(new java.awt.Color(11, 61, 86));
        txtMail.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtMail.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(), "Mail: ", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 18))); // NOI18N
        regEmp.add(txtMail, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 390, 650, 60));

        txtTel.setFont(new java.awt.Font("Microsoft JhengHei", 1, 18)); // NOI18N
        txtTel.setForeground(new java.awt.Color(11, 61, 86));
        txtTel.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtTel.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(), "Teléfono: ", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 18))); // NOI18N
        regEmp.add(txtTel, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 470, 430, 60));

        txtDom.setFont(new java.awt.Font("Microsoft JhengHei", 1, 18)); // NOI18N
        txtDom.setForeground(new java.awt.Color(11, 61, 86));
        txtDom.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtDom.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(), "Domicilio: ", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 18))); // NOI18N
        regEmp.add(txtDom, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 310, 650, 60));

        jLabel9.setBackground(new java.awt.Color(13, 48, 66));
        jLabel9.setFont(new java.awt.Font("Microsoft JhengHei", 3, 18)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(255, 255, 255));
        jLabel9.setText("    GESTIÓN DE CUENTAS CORRIENTES");
        jLabel9.setOpaque(true);
        regEmp.add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 990, 50));

        jLabel16.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel16.setText("Fecha de ingreso:");
        regEmp.add(jLabel16, new org.netbeans.lib.awtextra.AbsoluteConstraints(710, 295, -1, -1));

        txtDate.setBackground(new java.awt.Color(255, 255, 255));
        txtDate.setForeground(new java.awt.Color(11, 61, 86));
        txtDate.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        regEmp.add(txtDate, new org.netbeans.lib.awtextra.AbsoluteConstraints(710, 320, 240, 50));

        txtRS.setFont(new java.awt.Font("Microsoft JhengHei", 1, 18)); // NOI18N
        txtRS.setForeground(new java.awt.Color(11, 61, 86));
        txtRS.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtRS.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(), "Razón Social/Nombre: ", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 18))); // NOI18N
        regEmp.add(txtRS, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 220, 530, 60));

        cbCondIva.setFont(new java.awt.Font("Microsoft JhengHei", 1, 18)); // NOI18N
        cbCondIva.setForeground(new java.awt.Color(11, 61, 86));
        cbCondIva.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(), "Condición frente al iva: ", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 18))); // NOI18N
        cbCondIva.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        regEmp.add(cbCondIva, new org.netbeans.lib.awtextra.AbsoluteConstraints(480, 470, 470, 60));

        btnAEmpresa.setBackground(new java.awt.Color(153, 153, 153));
        btnAEmpresa.setFont(new java.awt.Font("Yu Gothic UI Semibold", 0, 18)); // NOI18N
        btnAEmpresa.setForeground(new java.awt.Color(255, 255, 255));
        btnAEmpresa.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/edificio.png"))); // NOI18N
        btnAEmpresa.setText("EMPRESA");
        btnAEmpresa.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        btnAEmpresa.setBorderPainted(false);
        btnAEmpresa.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnAEmpresa.setFocusPainted(false);
        btnAEmpresa.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        btnAEmpresa.addActionListener(this::btnAEmpresaActionPerformed);
        regEmp.add(btnAEmpresa, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 110, 450, 80));

        btnAPersona.setBackground(new java.awt.Color(153, 153, 153));
        btnAPersona.setFont(new java.awt.Font("Yu Gothic UI Semibold", 0, 18)); // NOI18N
        btnAPersona.setForeground(new java.awt.Color(255, 255, 255));
        btnAPersona.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/personita.png"))); // NOI18N
        btnAPersona.setText("PERSONA");
        btnAPersona.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        btnAPersona.setBorderPainted(false);
        btnAPersona.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnAPersona.setFocusPainted(false);
        btnAPersona.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        btnAPersona.addActionListener(this::btnAPersonaActionPerformed);
        regEmp.add(btnAPersona, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 110, 450, 80));

        lblSeleccioneOPCGCC.setFont(new java.awt.Font("Microsoft JhengHei", 3, 18)); // NOI18N
        lblSeleccioneOPCGCC.setForeground(new java.awt.Color(51, 51, 51));
        lblSeleccioneOPCGCC.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblSeleccioneOPCGCC.setText("Seleccione un tipo de cliente");
        lblSeleccioneOPCGCC.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(0, 0, 0)));
        regEmp.add(lblSeleccioneOPCGCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 70, 920, 30));

        GestionAdmPanel.add(regEmp, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 990, 540));

        btnAContinuar.setBackground(new java.awt.Color(22, 84, 122));
        btnAContinuar.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btnAContinuar.setForeground(new java.awt.Color(255, 255, 255));
        btnAContinuar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/btn-agregar.png"))); // NOI18N
        btnAContinuar.setText("Agregar");
        btnAContinuar.setBorderPainted(false);
        btnAContinuar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnAContinuar.addActionListener(this::btnAContinuarActionPerformed);
        GestionAdmPanel.add(btnAContinuar, new org.netbeans.lib.awtextra.AbsoluteConstraints(780, 570, 170, 40));

        btnABuscar.setBackground(new java.awt.Color(175, 175, 175));
        btnABuscar.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btnABuscar.setForeground(new java.awt.Color(255, 255, 255));
        btnABuscar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/buscar.png"))); // NOI18N
        btnABuscar.setText("Buscar ");
        btnABuscar.setBorderPainted(false);
        btnABuscar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnABuscar.addActionListener(this::btnABuscarActionPerformed);
        GestionAdmPanel.add(btnABuscar, new org.netbeans.lib.awtextra.AbsoluteConstraints(380, 570, 170, 40));

        btnAModificar.setBackground(new java.awt.Color(116, 165, 163));
        btnAModificar.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btnAModificar.setForeground(new java.awt.Color(255, 255, 255));
        btnAModificar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/btn-modificar.png"))); // NOI18N
        btnAModificar.setText("Modificar");
        btnAModificar.setBorderPainted(false);
        btnAModificar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnAModificar.addActionListener(this::btnAModificarActionPerformed);
        GestionAdmPanel.add(btnAModificar, new org.netbeans.lib.awtextra.AbsoluteConstraints(580, 570, 170, 40));

        btnABorrar.setBackground(new java.awt.Color(114, 67, 67));
        btnABorrar.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btnABorrar.setForeground(new java.awt.Color(255, 255, 255));
        btnABorrar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/btn-eliminar.png"))); // NOI18N
        btnABorrar.setText("Borrar");
        btnABorrar.setBorderPainted(false);
        btnABorrar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnABorrar.addActionListener(this::btnABorrarActionPerformed);
        GestionAdmPanel.add(btnABorrar, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 570, 170, 40));

        administracionPanel.add(GestionAdmPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 100, 980, 640));

        ListaPanel.setBackground(new java.awt.Color(255, 255, 255));
        ListaPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tablaListaCC.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(tablaListaCC);

        ListaPanel.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 160, 960, 380));

        PanelFiltroListasAdm.setBackground(new java.awt.Color(255, 255, 255));
        PanelFiltroListasAdm.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Filtros de Búsqueda: ", javax.swing.border.TitledBorder.LEADING, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 18))); // NOI18N
        PanelFiltroListasAdm.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        txtFiltroRS.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtFiltroRS.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(), "Nombre/Razón Social: ", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 14))); // NOI18N
        txtFiltroRS.addActionListener(this::txtFiltroRSActionPerformed);
        PanelFiltroListasAdm.add(txtFiltroRS, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 30, 290, 50));

        txtFiltroCuit.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtFiltroCuit.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(), "CUIT/CUIL: ", javax.swing.border.TitledBorder.LEADING, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 14))); // NOI18N
        PanelFiltroListasAdm.add(txtFiltroCuit, new org.netbeans.lib.awtextra.AbsoluteConstraints(315, 30, 210, 50));

        cbTipo.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cbTipo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Todos", "Empresa", "Persona" }));
        cbTipo.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(), "Tipo de cuenta: ", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 14))); // NOI18N
        PanelFiltroListasAdm.add(cbTipo, new org.netbeans.lib.awtextra.AbsoluteConstraints(530, 30, 170, 50));

        btnLimpiar.setBackground(new java.awt.Color(153, 153, 153));
        btnLimpiar.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnLimpiar.setForeground(new java.awt.Color(255, 255, 255));
        btnLimpiar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/rehacer_1.png"))); // NOI18N
        btnLimpiar.setText("Limpiar");
        btnLimpiar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnLimpiar.addActionListener(this::btnLimpiarActionPerformed);
        PanelFiltroListasAdm.add(btnLimpiar, new org.netbeans.lib.awtextra.AbsoluteConstraints(840, 40, 110, 40));

        btnFiltrar.setBackground(new java.awt.Color(48, 114, 14));
        btnFiltrar.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnFiltrar.setForeground(new java.awt.Color(255, 255, 255));
        btnFiltrar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/tick.png"))); // NOI18N
        btnFiltrar.setText("Filtrar");
        btnFiltrar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnFiltrar.addActionListener(this::btnFiltrarActionPerformed);
        PanelFiltroListasAdm.add(btnFiltrar, new org.netbeans.lib.awtextra.AbsoluteConstraints(720, 40, 110, 40));

        ListaPanel.add(PanelFiltroListasAdm, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 60, 960, 90));

        btnAGestionarCC.setBackground(new java.awt.Color(84, 120, 133));
        btnAGestionarCC.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btnAGestionarCC.setForeground(new java.awt.Color(255, 255, 255));
        btnAGestionarCC.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/btn-modificar.png"))); // NOI18N
        btnAGestionarCC.setText("Gestionar");
        btnAGestionarCC.setActionCommand("<Volver>");
        btnAGestionarCC.setBorderPainted(false);
        btnAGestionarCC.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnAGestionarCC.addActionListener(this::btnAGestionarCCActionPerformed);
        ListaPanel.add(btnAGestionarCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 560, 170, 50));

        btnADetalleCC.setBackground(new java.awt.Color(22, 84, 122));
        btnADetalleCC.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btnADetalleCC.setForeground(new java.awt.Color(255, 255, 255));
        btnADetalleCC.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/documento.png"))); // NOI18N
        btnADetalleCC.setText("Ver detalle");
        btnADetalleCC.setToolTipText("");
        btnADetalleCC.setActionCommand("<Volver>");
        btnADetalleCC.setBorderPainted(false);
        btnADetalleCC.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnADetalleCC.addActionListener(this::btnADetalleCCActionPerformed);
        ListaPanel.add(btnADetalleCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(800, 560, 170, 50));

        btnAContinuar3.setBackground(new java.awt.Color(255, 255, 153));
        btnAContinuar3.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btnAContinuar3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/descargar.png"))); // NOI18N
        btnAContinuar3.setText("Exportar");
        btnAContinuar3.setToolTipText("");
        btnAContinuar3.setActionCommand("<Volver>");
        btnAContinuar3.setBorder(javax.swing.BorderFactory.createEtchedBorder(java.awt.Color.lightGray, java.awt.Color.lightGray));
        btnAContinuar3.setBorderPainted(false);
        btnAContinuar3.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnAContinuar3.addActionListener(this::btnExportarCliente);
        ListaPanel.add(btnAContinuar3, new org.netbeans.lib.awtextra.AbsoluteConstraints(620, 560, 170, 50));

        lblListaCC.setBackground(new java.awt.Color(13, 48, 66));
        lblListaCC.setFont(new java.awt.Font("Microsoft JhengHei", 3, 18)); // NOI18N
        lblListaCC.setForeground(new java.awt.Color(255, 255, 255));
        lblListaCC.setText("    LISTA DE CUENTAS CORRIENTES");
        lblListaCC.setOpaque(true);
        ListaPanel.add(lblListaCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 980, 50));

        administracionPanel.add(ListaPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 100, 980, 640));

        PagosPanel.setBackground(new java.awt.Color(255, 255, 255));
        PagosPanel.setMaximumSize(new java.awt.Dimension(978, 643));
        PagosPanel.setMinimumSize(new java.awt.Dimension(978, 643));
        PagosPanel.setPreferredSize(new java.awt.Dimension(978, 643));
        PagosPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        CCPagosPanel.setBackground(new java.awt.Color(255, 255, 255));
        CCPagosPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(java.awt.Color.gray, java.awt.Color.gray), "Datos de la cuenta", javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 18))); // NOI18N
        CCPagosPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel44.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel44.setText("Domicilio:");
        CCPagosPanel.add(jLabel44, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 100, -1, -1));

        jLabel7.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel7.setText("Condición frente al IVA:");
        CCPagosPanel.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(360, 100, 160, -1));

        lblCondIVAPCC.setFont(new java.awt.Font("Microsoft JhengHei", 1, 18)); // NOI18N
        lblCondIVAPCC.setForeground(new java.awt.Color(11, 61, 86));
        lblCondIVAPCC.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        CCPagosPanel.add(lblCondIVAPCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(360, 120, 370, 40));

        btnBuscarPCC.setBackground(new java.awt.Color(204, 204, 204));
        btnBuscarPCC.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btnBuscarPCC.setForeground(new java.awt.Color(51, 51, 51));
        btnBuscarPCC.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/buscar.png"))); // NOI18N
        btnBuscarPCC.setText("Buscar");
        btnBuscarPCC.setBorderPainted(false);
        btnBuscarPCC.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnBuscarPCC.addActionListener(this::btnBuscarPCCActionPerformed);
        CCPagosPanel.add(btnBuscarPCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(760, 120, 180, 40));

        lblDomicilioPCC.setFont(new java.awt.Font("Microsoft JhengHei", 1, 18)); // NOI18N
        lblDomicilioPCC.setForeground(new java.awt.Color(11, 61, 86));
        lblDomicilioPCC.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        CCPagosPanel.add(lblDomicilioPCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 120, 320, 40));

        txtRazonSocialPCC.setFont(new java.awt.Font("Microsoft JhengHei", 1, 18)); // NOI18N
        txtRazonSocialPCC.setForeground(new java.awt.Color(11, 61, 86));
        txtRazonSocialPCC.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        CCPagosPanel.add(txtRazonSocialPCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 50, 530, 40));

        jLabel47.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel47.setText("Razón Social/Nombre:");
        CCPagosPanel.add(jLabel47, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 30, -1, -1));

        jLabel12.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel12.setText("Cuit-Cuil:");
        CCPagosPanel.add(jLabel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(570, 30, 80, -1));

        txtCuitPCC.setFont(new java.awt.Font("Microsoft JhengHei", 1, 18)); // NOI18N
        txtCuitPCC.setForeground(new java.awt.Color(11, 61, 86));
        txtCuitPCC.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        CCPagosPanel.add(txtCuitPCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(570, 50, 370, 40));

        PagosPanel.add(CCPagosPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 60, 960, 190));

        PanelCalculo.setBackground(new java.awt.Color(255, 255, 255));
        PanelCalculo.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(java.awt.Color.gray, java.awt.Color.darkGray), "Información del cobro", javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 18))); // NOI18N
        PanelCalculo.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        txtTotalPCC.setFont(new java.awt.Font("Microsoft JhengHei", 1, 18)); // NOI18N
        txtTotalPCC.setForeground(new java.awt.Color(11, 61, 86));
        txtTotalPCC.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtTotalPCC.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(), "Total", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Microsoft JhengHei", 0, 14), new java.awt.Color(51, 51, 51))); // NOI18N
        PanelCalculo.add(txtTotalPCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 185, 180, 60));

        cbMetodosPagos.setFont(new java.awt.Font("Microsoft JhengHei", 1, 18)); // NOI18N
        cbMetodosPagos.setForeground(new java.awt.Color(11, 61, 86));
        cbMetodosPagos.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cbMetodosPagos.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(), "Método de Pago ", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Microsoft JhengHei", 0, 14), new java.awt.Color(51, 51, 51))); // NOI18N
        cbMetodosPagos.setOpaque(true);
        cbMetodosPagos.addActionListener(this::cbMetodosPagosActionPerformed);
        PanelCalculo.add(cbMetodosPagos, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 30, 560, 60));

        cbDescuento.setBackground(new java.awt.Color(255, 255, 255));
        cbDescuento.setFont(new java.awt.Font("Microsoft JhengHei", 0, 14)); // NOI18N
        cbDescuento.setSelected(true);
        cbDescuento.setText("Aplicar Descuento");
        cbDescuento.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        cbDescuento.addActionListener(this::cbDescuentoActionPerformed);
        PanelCalculo.add(cbDescuento, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 200, 190, 40));

        lblValorCuotaPCC.setBackground(new java.awt.Color(255, 255, 255));
        lblValorCuotaPCC.setFont(new java.awt.Font("Microsoft JhengHei", 1, 18)); // NOI18N
        lblValorCuotaPCC.setForeground(new java.awt.Color(11, 61, 86));
        lblValorCuotaPCC.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblValorCuotaPCC.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(), "Valor de cada cuota", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Microsoft JhengHei", 0, 14), new java.awt.Color(51, 51, 51))); // NOI18N
        PanelCalculo.add(lblValorCuotaPCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 185, 190, 60));

        lblInteresesPCC.setBackground(new java.awt.Color(255, 255, 255));
        lblInteresesPCC.setFont(new java.awt.Font("Microsoft JhengHei", 1, 18)); // NOI18N
        lblInteresesPCC.setForeground(new java.awt.Color(11, 61, 86));
        lblInteresesPCC.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblInteresesPCC.setText("$0,00");
        lblInteresesPCC.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(), "Intereses", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Microsoft JhengHei", 0, 14), new java.awt.Color(51, 51, 51))); // NOI18N
        PanelCalculo.add(lblInteresesPCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(290, 110, 290, 60));

        txtCuotasPCC.setFont(new java.awt.Font("Microsoft JhengHei", 1, 18)); // NOI18N
        txtCuotasPCC.setForeground(new java.awt.Color(11, 61, 86));
        txtCuotasPCC.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtCuotasPCC.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(), "Cantidad de Cuotas ", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Microsoft JhengHei", 0, 14), new java.awt.Color(51, 51, 51))); // NOI18N
        PanelCalculo.add(txtCuotasPCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 110, 260, 60));

        PagosPanel.add(PanelCalculo, new org.netbeans.lib.awtextra.AbsoluteConstraints(370, 260, 600, 260));

        CCPagosInfoPanel.setBackground(new java.awt.Color(255, 255, 255));
        CCPagosInfoPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(java.awt.Color.gray, java.awt.Color.darkGray), "Información de ventas", javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 18))); // NOI18N
        CCPagosInfoPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblComprasTotalesPCC.setFont(new java.awt.Font("Microsoft JhengHei", 0, 18)); // NOI18N
        lblComprasTotalesPCC.setForeground(new java.awt.Color(51, 51, 51));
        lblComprasTotalesPCC.setText("Ventas totales:");
        lblComprasTotalesPCC.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(0, 0, 0)));
        CCPagosInfoPanel.add(lblComprasTotalesPCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 50, 300, -1));

        lblVentasTotalesValorPCC.setFont(new java.awt.Font("Microsoft JhengHei", 1, 18)); // NOI18N
        lblVentasTotalesValorPCC.setForeground(new java.awt.Color(11, 61, 86));
        lblVentasTotalesValorPCC.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblVentasTotalesValorPCC.setText("6");
        lblVentasTotalesValorPCC.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM);
        CCPagosInfoPanel.add(lblVentasTotalesValorPCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 50, 180, -1));

        lblDescuentoTotalPCC.setFont(new java.awt.Font("Microsoft JhengHei", 0, 18)); // NOI18N
        lblDescuentoTotalPCC.setForeground(new java.awt.Color(51, 51, 51));
        lblDescuentoTotalPCC.setText("Descuentos:");
        lblDescuentoTotalPCC.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(0, 0, 0)));
        CCPagosInfoPanel.add(lblDescuentoTotalPCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 115, 300, 30));

        lblDescuentoValorPCC.setFont(new java.awt.Font("Microsoft JhengHei", 1, 18)); // NOI18N
        lblDescuentoValorPCC.setForeground(new java.awt.Color(11, 61, 86));
        lblDescuentoValorPCC.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblDescuentoValorPCC.setText("6");
        lblDescuentoValorPCC.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM);
        CCPagosInfoPanel.add(lblDescuentoValorPCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 115, 180, 30));

        txtSubTotalPCC.setFont(new java.awt.Font("Microsoft JhengHei", 0, 18)); // NOI18N
        txtSubTotalPCC.setForeground(new java.awt.Color(51, 51, 51));
        txtSubTotalPCC.setText("Subtotal:");
        txtSubTotalPCC.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(0, 0, 0)));
        CCPagosInfoPanel.add(txtSubTotalPCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 180, 300, 30));

        lblSubTotalValorPCC.setFont(new java.awt.Font("Microsoft JhengHei", 1, 18)); // NOI18N
        lblSubTotalValorPCC.setForeground(new java.awt.Color(11, 61, 86));
        lblSubTotalValorPCC.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblSubTotalValorPCC.setText("6");
        lblSubTotalValorPCC.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM);
        CCPagosInfoPanel.add(lblSubTotalValorPCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 180, 260, 30));

        verDetallePCC.setBackground(new java.awt.Color(92, 115, 209));
        verDetallePCC.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        verDetallePCC.setForeground(new java.awt.Color(255, 255, 255));
        verDetallePCC.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/documento.png"))); // NOI18N
        verDetallePCC.setText("Ver detalle");
        verDetallePCC.setBorderPainted(false);
        verDetallePCC.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        verDetallePCC.setFocusPainted(false);
        verDetallePCC.setFocusable(false);
        verDetallePCC.addActionListener(this::verDetallePCCActionPerformed);
        CCPagosInfoPanel.add(verDetallePCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 280, 300, 40));

        PagosPanel.add(CCPagosInfoPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 260, 340, 340));

        btnCancelarPCC.setBackground(new java.awt.Color(122, 32, 32));
        btnCancelarPCC.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btnCancelarPCC.setForeground(new java.awt.Color(255, 255, 255));
        btnCancelarPCC.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/btn-eliminar.png"))); // NOI18N
        btnCancelarPCC.setText(" Cancelar");
        btnCancelarPCC.setBorderPainted(false);
        btnCancelarPCC.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnCancelarPCC.addActionListener(this::btnCancelarPCCActionPerformed);
        PagosPanel.add(btnCancelarPCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(570, 550, 190, 40));

        btnConfirmarPagoPCC.setBackground(new java.awt.Color(33, 112, 69));
        btnConfirmarPagoPCC.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btnConfirmarPagoPCC.setForeground(new java.awt.Color(255, 255, 255));
        btnConfirmarPagoPCC.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/tick.png"))); // NOI18N
        btnConfirmarPagoPCC.setText("Confirmar cobro");
        btnConfirmarPagoPCC.setBorderPainted(false);
        btnConfirmarPagoPCC.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnConfirmarPagoPCC.addActionListener(this::btnConfirmarPagoPCCActionPerformed);
        PagosPanel.add(btnConfirmarPagoPCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(775, 550, 190, 40));

        lblPCC.setBackground(new java.awt.Color(13, 48, 66));
        lblPCC.setFont(new java.awt.Font("Microsoft JhengHei", 3, 18)); // NOI18N
        lblPCC.setForeground(new java.awt.Color(255, 255, 255));
        lblPCC.setText("    GESTIÓN DE COBROS");
        lblPCC.setOpaque(true);
        PagosPanel.add(lblPCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 990, 50));

        administracionPanel.add(PagosPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 100, 980, 640));

        verDetallePanel.setBackground(new java.awt.Color(255, 255, 255));
        verDetallePanel.setMaximumSize(new java.awt.Dimension(990, 610));
        verDetallePanel.setMinimumSize(new java.awt.Dimension(990, 610));
        verDetallePanel.setPreferredSize(new java.awt.Dimension(990, 610));
        verDetallePanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        txtSaldoT.setBackground(new java.awt.Color(255, 255, 255));
        txtSaldoT.setFont(new java.awt.Font("Yu Gothic UI Semibold", 1, 24)); // NOI18N
        txtSaldoT.setForeground(new java.awt.Color(51, 51, 51));
        txtSaldoT.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        txtSaldoT.setBorder(javax.swing.BorderFactory.createEtchedBorder(java.awt.Color.lightGray, java.awt.Color.gray));
        txtSaldoT.setOpaque(true);
        verDetallePanel.add(txtSaldoT, new org.netbeans.lib.awtextra.AbsoluteConstraints(650, 50, 310, 50));

        txtNomCC.setBackground(new java.awt.Color(255, 255, 255));
        txtNomCC.setFont(new java.awt.Font("Yu Gothic UI Semibold", 1, 24)); // NOI18N
        txtNomCC.setForeground(new java.awt.Color(51, 51, 51));
        txtNomCC.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        txtNomCC.setBorder(javax.swing.BorderFactory.createEtchedBorder(java.awt.Color.gray, java.awt.Color.gray));
        txtNomCC.setOpaque(true);
        verDetallePanel.add(txtNomCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 50, 610, 50));

        tarjetaDetalle.setBackground(new java.awt.Color(49, 83, 119));
        tarjetaDetalle.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        tarjetaDetalle.setMaximumSize(new java.awt.Dimension(100, 100));
        tarjetaDetalle.setMinimumSize(new java.awt.Dimension(100, 100));
        tarjetaDetalle.setName(""); // NOI18N
        tarjetaDetalle.setPreferredSize(new java.awt.Dimension(100, 100));
        tarjetaDetalle.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        ScrollDetalle.setViewportView(tarjetaDetalle);

        verDetallePanel.add(ScrollDetalle, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 150, 930, 400));

        btnAVolver.setBackground(new java.awt.Color(107, 47, 47));
        btnAVolver.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btnAVolver.setForeground(new java.awt.Color(255, 255, 255));
        btnAVolver.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/btn-eliminar.png"))); // NOI18N
        btnAVolver.setText("Volver");
        btnAVolver.setBorder(null);
        btnAVolver.setBorderPainted(false);
        btnAVolver.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnAVolver.setFocusPainted(false);
        btnAVolver.setOpaque(true);
        btnAVolver.addActionListener(this::btnAVolverActionPerformed);
        verDetallePanel.add(btnAVolver, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 570, 170, 50));

        btnACobrar.setBackground(new java.awt.Color(63, 91, 146));
        btnACobrar.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btnACobrar.setForeground(new java.awt.Color(255, 255, 255));
        btnACobrar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/tarjeta.png"))); // NOI18N
        btnACobrar.setText("Cobrar");
        btnACobrar.setToolTipText("");
        btnACobrar.setActionCommand("<Volver>");
        btnACobrar.setBorderPainted(false);
        btnACobrar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnACobrar.addActionListener(this::btnACobrarActionPerformed);
        verDetallePanel.add(btnACobrar, new org.netbeans.lib.awtextra.AbsoluteConstraints(590, 570, 170, 50));

        btnAExportar.setBackground(new java.awt.Color(255, 255, 153));
        btnAExportar.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btnAExportar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/descargar.png"))); // NOI18N
        btnAExportar.setText("Descargar");
        btnAExportar.setToolTipText("");
        btnAExportar.setActionCommand("<Volver>");
        btnAExportar.setBorderPainted(false);
        btnAExportar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnAExportar.addActionListener(this::btnAExportarbtnExportarCliente);
        verDetallePanel.add(btnAExportar, new org.netbeans.lib.awtextra.AbsoluteConstraints(790, 570, 170, 50));

        lblCCD.setBackground(new java.awt.Color(89, 61, 122));
        lblCCD.setFont(new java.awt.Font("Microsoft Tai Le", 1, 18)); // NOI18N
        lblCCD.setForeground(new java.awt.Color(255, 255, 255));
        lblCCD.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblCCD.setText("Cuenta Corriente");
        lblCCD.setOpaque(true);
        verDetallePanel.add(lblCCD, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 25, 610, 30));

        lblSCCD.setBackground(new java.awt.Color(66, 118, 84));
        lblSCCD.setFont(new java.awt.Font("Microsoft Tai Le", 1, 18)); // NOI18N
        lblSCCD.setForeground(new java.awt.Color(255, 255, 255));
        lblSCCD.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblSCCD.setText("Saldo");
        lblSCCD.setOpaque(true);
        verDetallePanel.add(lblSCCD, new org.netbeans.lib.awtextra.AbsoluteConstraints(650, 25, 310, 30));

        lblCCD1.setBackground(new java.awt.Color(24, 53, 83));
        lblCCD1.setFont(new java.awt.Font("Microsoft Tai Le", 1, 18)); // NOI18N
        lblCCD1.setForeground(new java.awt.Color(255, 255, 255));
        lblCCD1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblCCD1.setText("Ventas del Cliente");
        lblCCD1.setToolTipText("");
        lblCCD1.setBorder(javax.swing.BorderFactory.createEtchedBorder(new java.awt.Color(24, 53, 83), new java.awt.Color(24, 53, 83)));
        lblCCD1.setOpaque(true);
        verDetallePanel.add(lblCCD1, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 125, 930, 30));

        administracionPanel.add(verDetallePanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 98, 980, 650));

        getContentPane().add(administracionPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 980, 740));

        ventasPanel.setBackground(new java.awt.Color(20, 52, 83));
        ventasPanel.setMaximumSize(new java.awt.Dimension(980, 740));
        ventasPanel.setMinimumSize(new java.awt.Dimension(980, 740));
        ventasPanel.setPreferredSize(new java.awt.Dimension(980, 740));
        ventasPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        detPanel.setBackground(new java.awt.Color(255, 255, 255));
        detPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "DATOS DEL PRODUCTO", javax.swing.border.TitledBorder.LEADING, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 14), new java.awt.Color(102, 102, 102))); // NOI18N
        detPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        txtStock.setEditable(false);
        txtStock.setBackground(new java.awt.Color(255, 255, 255));
        txtStock.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtStock.setForeground(new java.awt.Color(102, 102, 102));
        txtStock.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtStock.setText("Stock ");
        txtStock.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        detPanel.add(txtStock, new org.netbeans.lib.awtextra.AbsoluteConstraints(730, 50, 210, 40));

        txtPre1.setEditable(false);
        txtPre1.setBackground(new java.awt.Color(255, 255, 255));
        txtPre1.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtPre1.setForeground(new java.awt.Color(102, 102, 102));
        txtPre1.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtPre1.setText("Precio Unitario");
        txtPre1.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        detPanel.add(txtPre1, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 50, 210, 40));

        txtPre2.setEditable(false);
        txtPre2.setBackground(new java.awt.Color(255, 255, 255));
        txtPre2.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtPre2.setForeground(new java.awt.Color(102, 102, 102));
        txtPre2.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtPre2.setText("Precio Oferta");
        txtPre2.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        txtPre2.addActionListener(this::txtPre2ActionPerformed);
        detPanel.add(txtPre2, new org.netbeans.lib.awtextra.AbsoluteConstraints(260, 50, 210, 40));

        jLabel31.setBackground(new java.awt.Color(51, 147, 102));
        jLabel31.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        jLabel31.setForeground(new java.awt.Color(255, 255, 255));
        jLabel31.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel31.setText("Stock Actual");
        jLabel31.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(255, 255, 255), 1, true));
        jLabel31.setOpaque(true);
        detPanel.add(jLabel31, new org.netbeans.lib.awtextra.AbsoluteConstraints(730, 20, 210, 30));

        txtIVA.setEditable(false);
        txtIVA.setBackground(new java.awt.Color(255, 255, 255));
        txtIVA.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtIVA.setForeground(new java.awt.Color(102, 102, 102));
        txtIVA.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtIVA.setText("IVA");
        txtIVA.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        detPanel.add(txtIVA, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 50, 210, 40));

        jLabel57.setBackground(new java.awt.Color(34, 153, 200));
        jLabel57.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        jLabel57.setForeground(new java.awt.Color(255, 255, 255));
        jLabel57.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel57.setText("IVA");
        jLabel57.setOpaque(true);
        detPanel.add(jLabel57, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 20, 210, 30));

        jLabel59.setBackground(new java.awt.Color(20, 52, 83));
        jLabel59.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        jLabel59.setForeground(new java.awt.Color(255, 255, 255));
        jLabel59.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel59.setText("Precio Unitario");
        jLabel59.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(255, 255, 255), 1, true));
        jLabel59.setOpaque(true);
        detPanel.add(jLabel59, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, 210, 30));

        jLabel60.setBackground(new java.awt.Color(34, 153, 200));
        jLabel60.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        jLabel60.setForeground(new java.awt.Color(255, 255, 255));
        jLabel60.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel60.setText("Precio Oferta");
        jLabel60.setOpaque(true);
        detPanel.add(jLabel60, new org.netbeans.lib.awtextra.AbsoluteConstraints(260, 20, 210, 30));

        ventasPanel.add(detPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 170, 960, 100));

        listaPanel.setBackground(new java.awt.Color(255, 255, 255));
        listaPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(""));
        listaPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tablaVenta.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Código", "Descripción", "Cantidad", "P.Unitario", "Importe"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.String.class, java.lang.Float.class, java.lang.Float.class, java.lang.Float.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tablaVenta.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
        tablaVenta.setEnabled(false);
        tablaVenta.setRowHeight(25);
        tablaVenta.setShowHorizontalLines(true);
        jScrollPane2.setViewportView(tablaVenta);

        listaPanel.add(jScrollPane2, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 940, 300));

        jLabel32.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel32.setText("Total:");
        listaPanel.add(jLabel32, new org.netbeans.lib.awtextra.AbsoluteConstraints(760, 510, -1, -1));

        jLabel37.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel37.setText("Descuento:");
        listaPanel.add(jLabel37, new org.netbeans.lib.awtextra.AbsoluteConstraints(710, 480, -1, -1));

        lblTotal.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        lblTotal.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        listaPanel.add(lblTotal, new org.netbeans.lib.awtextra.AbsoluteConstraints(810, 510, 170, 20));

        ventasPanel.add(listaPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 280, 960, 320));

        buscarPanel.setBackground(new java.awt.Color(255, 255, 255));
        buscarPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(""));
        buscarPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        txtDescV.setEditable(false);
        txtDescV.setBackground(new java.awt.Color(255, 255, 255));
        txtDescV.setFont(new java.awt.Font("Microsoft JhengHei", 0, 18)); // NOI18N
        txtDescV.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtDescV.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(), "Descripción", javax.swing.border.TitledBorder.LEFT, javax.swing.border.TitledBorder.TOP, new java.awt.Font("Segoe UI", 0, 16), new java.awt.Color(25, 35, 51))); // NOI18N
        buscarPanel.add(txtDescV, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 40, 380, 50));

        BuscarDescV.setBackground(new java.awt.Color(175, 175, 175));
        BuscarDescV.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/buscar.png"))); // NOI18N
        BuscarDescV.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        BuscarDescV.addActionListener(this::BuscarDescVActionPerformed);
        buscarPanel.add(BuscarDescV, new org.netbeans.lib.awtextra.AbsoluteConstraints(580, 50, 45, 40));

        RehacerV.setBackground(new java.awt.Color(175, 112, 18));
        RehacerV.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        RehacerV.setForeground(new java.awt.Color(255, 255, 255));
        RehacerV.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/rehacer-blanco.png"))); // NOI18N
        RehacerV.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        RehacerV.addActionListener(this::RehacerVActionPerformed);
        buscarPanel.add(RehacerV, new org.netbeans.lib.awtextra.AbsoluteConstraints(860, 50, 90, 40));

        BuscarV.setBackground(new java.awt.Color(175, 175, 175));
        BuscarV.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        BuscarV.setForeground(new java.awt.Color(255, 255, 255));
        BuscarV.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/buscar.png"))); // NOI18N
        BuscarV.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        BuscarV.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        BuscarV.addActionListener(this::BuscarVActionPerformed);
        buscarPanel.add(BuscarV, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 50, 45, 40));

        AgregarV.setBackground(new java.awt.Color(70, 105, 243));
        AgregarV.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        AgregarV.setForeground(new java.awt.Color(255, 255, 255));
        AgregarV.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/btn-agregar.png"))); // NOI18N
        AgregarV.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        AgregarV.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        AgregarV.addActionListener(this::AgregarVActionPerformed);
        buscarPanel.add(AgregarV, new org.netbeans.lib.awtextra.AbsoluteConstraints(760, 50, 90, 40));

        txtCantV.setFont(new java.awt.Font("Microsoft JhengHei", 0, 18)); // NOI18N
        txtCantV.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtCantV.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(), "Cantidad", javax.swing.border.TitledBorder.LEFT, javax.swing.border.TitledBorder.TOP, new java.awt.Font("Segoe UI", 0, 16), new java.awt.Color(25, 35, 51))); // NOI18N
        buscarPanel.add(txtCantV, new org.netbeans.lib.awtextra.AbsoluteConstraints(630, 40, 120, 50));

        txtCodV.setFont(new java.awt.Font("Microsoft JhengHei", 0, 18)); // NOI18N
        txtCodV.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtCodV.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(), "Código", javax.swing.border.TitledBorder.LEFT, javax.swing.border.TitledBorder.TOP, new java.awt.Font("Segoe UI", 0, 16), new java.awt.Color(25, 35, 51))); // NOI18N
        buscarPanel.add(txtCodV, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 40, 130, 50));

        lblFact.setBackground(new java.awt.Color(20, 52, 83));
        lblFact.setFont(new java.awt.Font("Serif", 0, 36)); // NOI18N
        lblFact.setForeground(new java.awt.Color(255, 255, 255));
        lblFact.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblFact.setText("X");
        lblFact.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM);
        lblFact.setOpaque(true);
        buscarPanel.add(lblFact, new org.netbeans.lib.awtextra.AbsoluteConstraints(860, 0, 100, 40));

        lblBuscarProd.setFont(new java.awt.Font("Microsoft JhengHei", 3, 18)); // NOI18N
        lblBuscarProd.setForeground(new java.awt.Color(60, 63, 65));
        lblBuscarProd.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/buscar.png"))); // NOI18N
        lblBuscarProd.setText("BUSCAR UN PRODUCTO");
        buscarPanel.add(lblBuscarProd, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 10, 260, -1));

        ventasPanel.add(buscarPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 60, 960, 100));

        resumenPanel.setBackground(new java.awt.Color(255, 255, 255));
        resumenPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "RESUMEN DE LA VENTA", javax.swing.border.TitledBorder.LEADING, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 14), new java.awt.Color(102, 102, 102))); // NOI18N
        resumenPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        TotalV.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        TotalV.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        TotalV.setText("$");
        TotalV.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(153, 153, 153)), "TOTAL", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 16), new java.awt.Color(20, 52, 83))); // NOI18N
        resumenPanel.add(TotalV, new org.netbeans.lib.awtextra.AbsoluteConstraints(730, 20, 220, 50));

        SubtotalV.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        SubtotalV.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        SubtotalV.setText("$");
        SubtotalV.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(153, 153, 153)), "SUBTOTAL", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 16), new java.awt.Color(20, 52, 83))); // NOI18N
        resumenPanel.add(SubtotalV, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 20, 220, 50));

        DescuentoV.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        DescuentoV.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        DescuentoV.setText("$");
        DescuentoV.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(153, 153, 153)), "DESCUENTO", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 16), new java.awt.Color(20, 52, 83))); // NOI18N
        resumenPanel.add(DescuentoV, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 20, 220, 50));

        IvaV.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        IvaV.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        IvaV.setText("$");
        IvaV.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(153, 153, 153)), "IVA", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 16), new java.awt.Color(20, 52, 83))); // NOI18N
        resumenPanel.add(IvaV, new org.netbeans.lib.awtextra.AbsoluteConstraints(490, 20, 220, 50));

        ventasPanel.add(resumenPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 610, 960, 80));

        RehacerVenta.setBackground(new java.awt.Color(175, 112, 18));
        RehacerVenta.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        RehacerVenta.setForeground(new java.awt.Color(255, 255, 255));
        RehacerVenta.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/rehacer_1.png"))); // NOI18N
        RehacerVenta.setText("Rehacer");
        RehacerVenta.setBorderPainted(false);
        RehacerVenta.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        RehacerVenta.addActionListener(this::RehacerVentaActionPerformed);
        ventasPanel.add(RehacerVenta, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 700, 230, 35));

        DatosCobroVenta.setBackground(new java.awt.Color(35, 42, 55));
        DatosCobroVenta.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        DatosCobroVenta.setForeground(new java.awt.Color(255, 255, 255));
        DatosCobroVenta.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/tarjeta.png"))); // NOI18N
        DatosCobroVenta.setText("Datos del cobro");
        DatosCobroVenta.setBorderPainted(false);
        DatosCobroVenta.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        DatosCobroVenta.addActionListener(this::DatosCobroVentaActionPerformed);
        ventasPanel.add(DatosCobroVenta, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 700, 230, 35));

        EliminarItemV.setBackground(new java.awt.Color(126, 22, 2));
        EliminarItemV.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        EliminarItemV.setForeground(new java.awt.Color(255, 255, 255));
        EliminarItemV.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/basura.png"))); // NOI18N
        EliminarItemV.setText("Eliminar item");
        EliminarItemV.setBorderPainted(false);
        EliminarItemV.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        EliminarItemV.addActionListener(this::EliminarItemVActionPerformed);
        ventasPanel.add(EliminarItemV, new org.netbeans.lib.awtextra.AbsoluteConstraints(255, 700, 230, 35));

        ConfirmarVenta.setBackground(new java.awt.Color(51, 147, 102));
        ConfirmarVenta.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        ConfirmarVenta.setForeground(new java.awt.Color(255, 255, 255));
        ConfirmarVenta.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/tick.png"))); // NOI18N
        ConfirmarVenta.setText("Confirmar venta");
        ConfirmarVenta.setBorderPainted(false);
        ConfirmarVenta.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        ConfirmarVenta.addActionListener(this::ConfirmarVentaActionPerformed);
        ventasPanel.add(ConfirmarVenta, new org.netbeans.lib.awtextra.AbsoluteConstraints(745, 700, 224, 35));

        getContentPane().add(ventasPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 980, 740));

        metodoPago.setBackground(new java.awt.Color(255, 255, 255));
        metodoPago.setMaximumSize(new java.awt.Dimension(980, 740));
        metodoPago.setMinimumSize(new java.awt.Dimension(980, 740));
        metodoPago.setName(""); // NOI18N
        metodoPago.setPreferredSize(new java.awt.Dimension(980, 740));
        metodoPago.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        panelFact.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(java.awt.Color.gray, java.awt.Color.gray), "Comprobante y pago", javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 18))); // NOI18N
        panelFact.setBackground(new java.awt.Color(255, 255, 255));
        panelFact.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        cbMpVentas.setFont(new java.awt.Font("Segoe UI Semilight", 0, 18)); // NOI18N
        cbMpVentas.setForeground(new java.awt.Color(1, 25, 48));
        cbMpVentas.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        cbMpVentas.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        cbMpVentas.addActionListener(this::cbMpVentasActionPerformed);
        panelFact.add(cbMpVentas, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 275, 290, 40));

        factB.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        factB.setText("B");
        factB.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(20, 52, 83)));
        factB.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        factB.setFocusPainted(false);
        factB.addActionListener(this::factBActionPerformed);
        panelFact.add(factB, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 180, 90, 40));

        factA.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        factA.setText("A");
        factA.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(20, 52, 83)));
        factA.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        factA.setFocusPainted(false);
        factA.addActionListener(this::factAActionPerformed);
        panelFact.add(factA, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 180, 90, 40));

        jLabel42.setText("Tipo de factura");
        jLabel42.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        jLabel42.setForeground(new java.awt.Color(51, 51, 51));
        jLabel42.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelFact.add(jLabel42, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 35, 290, 25));

        jLabel40.setBackground(new java.awt.Color(1, 25, 48));
        jLabel40.setText("Método de pago");
        jLabel40.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        jLabel40.setForeground(new java.awt.Color(51, 51, 51));
        jLabel40.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelFact.add(jLabel40, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 245, 290, 25));

        jLabel38.setText("Cuotas");
        jLabel38.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        jLabel38.setForeground(new java.awt.Color(51, 51, 51));
        jLabel38.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelFact.add(jLabel38, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 335, 290, 25));

        labelFact.setFont(new java.awt.Font("Serif", 0, 90)); // NOI18N
        labelFact.setForeground(new java.awt.Color(20, 52, 83));
        labelFact.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelFact.setText("X");
        labelFact.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(20, 52, 83), 2));
        panelFact.add(labelFact, new org.netbeans.lib.awtextra.AbsoluteConstraints(115, 65, 100, 100));

        txtCuotas.setFont(new java.awt.Font("Segoe UI Semilight", 0, 18)); // NOI18N
        txtCuotas.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        txtCuotas.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        panelFact.add(txtCuotas, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 365, 290, 40));

        factX.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        factX.setText("X");
        factX.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(20, 52, 83)));
        factX.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        factX.setFocusPainted(false);
        factX.addActionListener(this::factXActionPerformed);
        panelFact.add(factX, new org.netbeans.lib.awtextra.AbsoluteConstraints(220, 180, 90, 40));

        lblNotaCuotasMP.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblNotaCuotasMP.setForeground(new java.awt.Color(153, 153, 153));
        lblNotaCuotasMP.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblNotaCuotasMP.setText("Se habilitan según el método de pago.");
        panelFact.add(lblNotaCuotasMP, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 410, 290, 25));

        metodoPago.add(panelFact, new org.netbeans.lib.awtextra.AbsoluteConstraints(615, 100, 330, 500));

        panelCli.setForeground(new java.awt.Color(255, 255, 255));
        panelCli.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(java.awt.Color.gray, java.awt.Color.gray), "Cliente", javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 18))); // NOI18N
        panelCli.setBackground(new java.awt.Color(255, 255, 255));
        panelCli.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        cbCondIvaMp.setFont(new java.awt.Font("Segoe UI Semilight", 0, 18)); // NOI18N
        cbCondIvaMp.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(), "Condición frente al IVA", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 18), new java.awt.Color(20, 52, 83))); // NOI18N
        cbCondIvaMp.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        cbCondIvaMp.addActionListener(this::cbCondIvaMpActionPerformed);
        panelCli.add(cbCondIvaMp, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 285, 520, 60));

        AgregarCliMP.setBackground(new java.awt.Color(51, 147, 102));
        AgregarCliMP.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        AgregarCliMP.setForeground(new java.awt.Color(255, 255, 255));
        AgregarCliMP.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/btn-agregar.png"))); // NOI18N
        AgregarCliMP.setText("Agregar");
        AgregarCliMP.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        AgregarCliMP.setBorderPainted(false);
        AgregarCliMP.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        AgregarCliMP.setFocusPainted(false);
        AgregarCliMP.addActionListener(this::AgregarCliMPActionPerformed);
        panelCli.add(AgregarCliMP, new org.netbeans.lib.awtextra.AbsoluteConstraints(290, 375, 250, 45));

        BuscarCliMP.setBackground(new java.awt.Color(20, 52, 83));
        BuscarCliMP.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        BuscarCliMP.setForeground(new java.awt.Color(255, 255, 255));
        BuscarCliMP.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/buscar.png"))); // NOI18N
        BuscarCliMP.setText("Buscar");
        BuscarCliMP.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        BuscarCliMP.setBorderPainted(false);
        BuscarCliMP.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        BuscarCliMP.setFocusPainted(false);
        BuscarCliMP.addActionListener(this::BuscarCliMPActionPerformed);
        panelCli.add(BuscarCliMP, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 375, 250, 45));

        txtDomCliente.setFont(new java.awt.Font("Segoe UI Semilight", 0, 18)); // NOI18N
        txtDomCliente.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(), "Domicilio", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 18), new java.awt.Color(20, 52, 83))); // NOI18N
        panelCli.add(txtDomCliente, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 205, 520, 60));

        txtNombreCliente.setFont(new java.awt.Font("Segoe UI Semilight", 0, 18)); // NOI18N
        txtNombreCliente.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(), "Nombre/Razón Social", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 18), new java.awt.Color(20, 52, 83))); // NOI18N
        panelCli.add(txtNombreCliente, new org.netbeans.lib.awtextra.AbsoluteConstraints(175, 120, 365, 60));

        txtCuitCliente.setFont(new java.awt.Font("Segoe UI Semilight", 0, 18)); // NOI18N
        txtCuitCliente.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(), "CUIT/CUIL", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 18), new java.awt.Color(20, 52, 83))); // NOI18N
        panelCli.add(txtCuitCliente, new org.netbeans.lib.awtextra.AbsoluteConstraints(175, 45, 365, 60));

        jLabel41.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel41.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/icon-mp-blue.png"))); // NOI18N
        panelCli.add(jLabel41, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 40, 140, 140));

        lblAyudaCliMP.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblAyudaCliMP.setForeground(new java.awt.Color(153, 153, 153));
        lblAyudaCliMP.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblAyudaCliMP.setText("Si el cliente no existe, completá sus datos y tocá Agregar.");
        panelCli.add(lblAyudaCliMP, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 430, 520, 30));

        metodoPago.add(panelCli, new org.netbeans.lib.awtextra.AbsoluteConstraints(35, 100, 560, 500));

        LimpiarMp.setBackground(new java.awt.Color(175, 112, 18));
        LimpiarMp.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        LimpiarMp.setForeground(new java.awt.Color(255, 255, 255));
        LimpiarMp.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/rehacer_1.png"))); // NOI18N
        LimpiarMp.setText("Rehacer");
        LimpiarMp.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        LimpiarMp.setBorderPainted(false);
        LimpiarMp.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        LimpiarMp.setFocusPainted(false);
        LimpiarMp.addActionListener(this::LimpiarMpActionPerformed);
        metodoPago.add(LimpiarMp, new org.netbeans.lib.awtextra.AbsoluteConstraints(575, 625, 170, 50));

        jButton7.setBackground(new java.awt.Color(51, 147, 102));
        jButton7.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jButton7.setForeground(new java.awt.Color(255, 255, 255));
        jButton7.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/tick.png"))); // NOI18N
        jButton7.setText("Continuar");
        jButton7.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        jButton7.setBorderPainted(false);
        jButton7.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        jButton7.setFocusPainted(false);
        jButton7.addActionListener(this::jButton7ActionPerformed);
        metodoPago.add(jButton7, new org.netbeans.lib.awtextra.AbsoluteConstraints(765, 625, 180, 50));

        cancelarMP1.setBackground(new java.awt.Color(126, 22, 2));
        cancelarMP1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        cancelarMP1.setForeground(new java.awt.Color(255, 255, 255));
        cancelarMP1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/btn-eliminar.png"))); // NOI18N
        cancelarMP1.setText("Volver");
        cancelarMP1.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        cancelarMP1.setBorderPainted(false);
        cancelarMP1.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        cancelarMP1.setFocusPainted(false);
        cancelarMP1.addActionListener(this::cancelarMP1ActionPerformed);
        metodoPago.add(cancelarMP1, new org.netbeans.lib.awtextra.AbsoluteConstraints(35, 625, 180, 50));

        jLabel26.setText("    DATOS DEL COBRO");
        jLabel26.setBackground(new java.awt.Color(13, 48, 66));
        jLabel26.setForeground(new java.awt.Color(255, 255, 255));
        jLabel26.setFont(new java.awt.Font("Microsoft JhengHei", 3, 18)); // NOI18N
        jLabel26.setOpaque(true);
        jLabel26.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        metodoPago.add(jLabel26, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 980, 60));

        lblInfoMetodoPago.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblInfoMetodoPago.setForeground(new java.awt.Color(153, 153, 153));
        lblInfoMetodoPago.setText("Buscá el cliente por CUIT/CUIL o por nombre. El tipo de factura se habilita según su condición frente al IVA.");
        metodoPago.add(lblInfoMetodoPago, new org.netbeans.lib.awtextra.AbsoluteConstraints(35, 60, 910, 30));

        getContentPane().add(metodoPago, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 980, 740));

        productosPanel.setBackground(new java.awt.Color(204, 255, 255));
        productosPanel.setMaximumSize(new java.awt.Dimension(980, 740));
        productosPanel.setMinimumSize(new java.awt.Dimension(980, 740));
        productosPanel.setPreferredSize(new java.awt.Dimension(980, 740));
        productosPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        SubNavBarProductos.setBackground(new java.awt.Color(0, 0, 0));
        SubNavBarProductos.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        btnListasP.setBackground(new java.awt.Color(20, 52, 83));
        btnListasP.setForeground(new java.awt.Color(255, 255, 255));
        btnListasP.setText("Descuentos");
        btnListasP.setBorderPainted(false);
        btnListasP.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnListasP.addActionListener(this::btnListasPActionPerformed);
        SubNavBarProductos.add(btnListasP, new org.netbeans.lib.awtextra.AbsoluteConstraints(555, 0, 100, 50));

        btnGestionarP.setBackground(new java.awt.Color(20, 52, 83));
        btnGestionarP.setForeground(new java.awt.Color(255, 255, 255));
        btnGestionarP.setText("Gestionar");
        btnGestionarP.setBorderPainted(false);
        btnGestionarP.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnGestionarP.addActionListener(this::btnGestionarPActionPerformed);
        SubNavBarProductos.add(btnGestionarP, new org.netbeans.lib.awtextra.AbsoluteConstraints(660, 0, 100, 50));

        productosPanel.add(SubNavBarProductos, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 50, 980, 50));

        InicioProdPanel.setBackground(new java.awt.Color(255, 255, 255));
        InicioProdPanel.setMaximumSize(new java.awt.Dimension(980, 640));
        InicioProdPanel.setMinimumSize(new java.awt.Dimension(980, 640));
        InicioProdPanel.setPreferredSize(new java.awt.Dimension(980, 640));

        jLabel30.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/productos-logo.jpg"))); // NOI18N

        jLabel28.setFont(new java.awt.Font("Times New Roman", 0, 48)); // NOI18N
        jLabel28.setForeground(new java.awt.Color(20, 52, 83));
        jLabel28.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel28.setText("PRODUCTOS");

        jLabel33.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        jLabel33.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel33.setText("los productos de tu negocio");

        jLabel34.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        jLabel34.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel34.setText("Gestiona, consulta y actualiza las características de");

        javax.swing.GroupLayout InicioProdPanelLayout = new javax.swing.GroupLayout(InicioProdPanel);
        InicioProdPanel.setLayout(InicioProdPanelLayout);
        InicioProdPanelLayout.setHorizontalGroup(
            InicioProdPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(InicioProdPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(InicioProdPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(InicioProdPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(jLabel33, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel34, javax.swing.GroupLayout.DEFAULT_SIZE, 448, Short.MAX_VALUE))
                    .addComponent(jLabel28, javax.swing.GroupLayout.PREFERRED_SIZE, 456, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel30, javax.swing.GroupLayout.PREFERRED_SIZE, 420, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(100, 100, 100))
        );
        InicioProdPanelLayout.setVerticalGroup(
            InicioProdPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(InicioProdPanelLayout.createSequentialGroup()
                .addGap(222, 222, 222)
                .addComponent(jLabel28, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel34, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel33, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(304, Short.MAX_VALUE))
            .addComponent(jLabel30, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        productosPanel.add(InicioProdPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 100, 980, 640));

        GestionProdPanel.setBackground(new java.awt.Color(255, 255, 255));
        GestionProdPanel.setMaximumSize(new java.awt.Dimension(980, 640));
        GestionProdPanel.setMinimumSize(new java.awt.Dimension(980, 640));
        GestionProdPanel.setPreferredSize(new java.awt.Dimension(980, 640));
        GestionProdPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        globGestion.setBackground(new java.awt.Color(255, 255, 255));
        globGestion.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(), "Datos del inventario", javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 18))); // NOI18N
        globGestion.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTotalProveedoresP.setBackground(new java.awt.Color(237, 255, 255));
        lblTotalProveedoresP.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        lblTotalProveedoresP.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTotalProveedoresP.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED, new java.awt.Color(93, 157, 255), new java.awt.Color(93, 157, 255), null, null), "Proveedores", javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.BELOW_TOP, new java.awt.Font("Segoe UI", 0, 14))); // NOI18N
        lblTotalProveedoresP.setOpaque(true);
        globGestion.add(lblTotalProveedoresP, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 30, 140, 70));

        lblTotalProductosP.setBackground(new java.awt.Color(237, 255, 255));
        lblTotalProductosP.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        lblTotalProductosP.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTotalProductosP.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED, new java.awt.Color(93, 157, 255), new java.awt.Color(93, 157, 255), null, null), "Total de Productos", javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.BELOW_TOP, new java.awt.Font("Segoe UI", 0, 14))); // NOI18N
        lblTotalProductosP.setOpaque(true);
        globGestion.add(lblTotalProductosP, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 30, 140, 70));

        lblStockTotalP.setBackground(new java.awt.Color(237, 255, 255));
        lblStockTotalP.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        lblStockTotalP.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblStockTotalP.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED, new java.awt.Color(93, 157, 255), new java.awt.Color(93, 157, 255), null, null), "Stock total", javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.BELOW_TOP, new java.awt.Font("Segoe UI", 0, 14))); // NOI18N
        lblStockTotalP.setOpaque(true);
        globGestion.add(lblStockTotalP, new org.netbeans.lib.awtextra.AbsoluteConstraints(170, 30, 140, 70));

        btnBajoStockP.setBackground(new java.awt.Color(255, 255, 204));
        btnBajoStockP.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        btnBajoStockP.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED, new java.awt.Color(255, 255, 0), new java.awt.Color(204, 204, 0), new java.awt.Color(204, 204, 0), new java.awt.Color(255, 255, 0)), "Bajo stock", javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.BELOW_TOP, new java.awt.Font("Segoe UI", 0, 14))); // NOI18N
        btnBajoStockP.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnBajoStockP.setFocusPainted(false);
        globGestion.add(btnBajoStockP, new org.netbeans.lib.awtextra.AbsoluteConstraints(630, 30, 140, 70));

        btnEliminadosP.setBackground(new java.awt.Color(51, 51, 51));
        btnEliminadosP.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        btnEliminadosP.setForeground(new java.awt.Color(255, 255, 255));
        btnEliminadosP.setText("2");
        btnEliminadosP.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED, new java.awt.Color(202, 202, 202), new java.awt.Color(2, 2, 25), new java.awt.Color(2, 2, 25), new java.awt.Color(202, 202, 202)), "Eliminados", javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.BELOW_TOP, new java.awt.Font("Segoe UI", 0, 14), new java.awt.Color(255, 255, 255))); // NOI18N
        btnEliminadosP.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnEliminadosP.setFocusPainted(false);
        globGestion.add(btnEliminadosP, new org.netbeans.lib.awtextra.AbsoluteConstraints(785, 30, 140, 70));

        btnSinStockP.setBackground(new java.awt.Color(255, 230, 230));
        btnSinStockP.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        btnSinStockP.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED, new java.awt.Color(255, 204, 204), new java.awt.Color(153, 0, 0), new java.awt.Color(153, 0, 0), new java.awt.Color(255, 204, 204)), "Sin stock", javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.BELOW_TOP, new java.awt.Font("Segoe UI", 0, 14))); // NOI18N
        btnSinStockP.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnSinStockP.setFocusPainted(false);
        globGestion.add(btnSinStockP, new org.netbeans.lib.awtextra.AbsoluteConstraints(480, 30, 140, 70));

        GestionProdPanel.add(globGestion, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, 950, 120));

        listaGestion.setBackground(new java.awt.Color(255, 255, 255));
        listaGestion.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(), "Inventario", javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 18))); // NOI18N
        listaGestion.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tablaProductosP.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        tablaProductosP.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "Codigo", "Descripción", "Rubro", "Tipo", "Stock actual", "Precio", "Proveedor"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, true, true, true
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane4.setViewportView(tablaProductosP);

        listaGestion.add(jScrollPane4, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 90, 930, 320));

        txtDescripcionPP.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        txtDescripcionPP.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)), "Descripción", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 14))); // NOI18N
        listaGestion.add(txtDescripcionPP, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 30, 320, 50));

        txtCodigoPP.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        txtCodigoPP.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)), "Código", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 14))); // NOI18N
        listaGestion.add(txtCodigoPP, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 30, 100, 50));

        cbRubroP1.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        cbRubroP1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cbRubroP1.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)), "Rurbo", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.ABOVE_TOP, new java.awt.Font("Segoe UI", 0, 14))); // NOI18N
        cbRubroP1.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        listaGestion.add(cbRubroP1, new org.netbeans.lib.awtextra.AbsoluteConstraints(430, 20, 210, 60));

        cbStockP.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        cbStockP.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Todo", "Ascendente", "Descendente" }));
        cbStockP.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)), "Stock", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.ABOVE_TOP, new java.awt.Font("Segoe UI", 0, 14))); // NOI18N
        cbStockP.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        listaGestion.add(cbStockP, new org.netbeans.lib.awtextra.AbsoluteConstraints(650, 20, 170, 60));

        btnLimpiarFiltroProducto.setBackground(new java.awt.Color(42, 67, 117));
        btnLimpiarFiltroProducto.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/rehacer-blanco.png"))); // NOI18N
        btnLimpiarFiltroProducto.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnLimpiarFiltroProducto.addActionListener(this::btnLimpiarFiltroProductoActionPerformed);
        listaGestion.add(btnLimpiarFiltroProducto, new org.netbeans.lib.awtextra.AbsoluteConstraints(890, 40, 50, 40));

        btnFiltrarProducto.setBackground(new java.awt.Color(204, 204, 204));
        btnFiltrarProducto.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/buscar.png"))); // NOI18N
        btnFiltrarProducto.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnFiltrarProducto.addActionListener(this::btnFiltrarProductoActionPerformed);
        listaGestion.add(btnFiltrarProducto, new org.netbeans.lib.awtextra.AbsoluteConstraints(830, 40, 50, 40));

        GestionProdPanel.add(listaGestion, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 140, 950, 420));

        NuevoP.setBackground(new java.awt.Color(112, 175, 112));
        NuevoP.setFont(new java.awt.Font("Microsoft JhengHei", 0, 14)); // NOI18N
        NuevoP.setForeground(new java.awt.Color(255, 255, 255));
        NuevoP.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/btn-agregar.png"))); // NOI18N
        NuevoP.setText("Agregar");
        NuevoP.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        NuevoP.setFocusPainted(false);
        NuevoP.addActionListener(this::NuevoPActionPerformed);
        GestionProdPanel.add(NuevoP, new org.netbeans.lib.awtextra.AbsoluteConstraints(810, 580, 150, 40));

        ModificarP.setBackground(new java.awt.Color(179, 175, 175));
        ModificarP.setFont(new java.awt.Font("Microsoft JhengHei", 0, 14)); // NOI18N
        ModificarP.setForeground(new java.awt.Color(255, 255, 255));
        ModificarP.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/btn-modificar.png"))); // NOI18N
        ModificarP.setText("Modificar ");
        ModificarP.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        ModificarP.setFocusPainted(false);
        ModificarP.addActionListener(this::ModificarPActionPerformed);
        GestionProdPanel.add(ModificarP, new org.netbeans.lib.awtextra.AbsoluteConstraints(650, 580, 150, 40));

        EliminarP.setBackground(new java.awt.Color(167, 51, 51));
        EliminarP.setFont(new java.awt.Font("Microsoft JhengHei", 0, 14)); // NOI18N
        EliminarP.setForeground(new java.awt.Color(255, 255, 255));
        EliminarP.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/basura.png"))); // NOI18N
        EliminarP.setText("Eliminar ");
        EliminarP.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        EliminarP.setFocusPainted(false);
        EliminarP.addActionListener(this::EliminarPActionPerformed);
        GestionProdPanel.add(EliminarP, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 580, 150, 40));

        AgregarStockP.setBackground(new java.awt.Color(255, 255, 204));
        AgregarStockP.setFont(new java.awt.Font("Microsoft JhengHei", 0, 14)); // NOI18N
        AgregarStockP.setForeground(new java.awt.Color(51, 51, 51));
        AgregarStockP.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/agregar-stock.png"))); // NOI18N
        AgregarStockP.setText("Stock");
        AgregarStockP.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        AgregarStockP.setFocusPainted(false);
        AgregarStockP.addActionListener(this::AgregarStockPActionPerformed);
        GestionProdPanel.add(AgregarStockP, new org.netbeans.lib.awtextra.AbsoluteConstraints(490, 580, 150, 40));

        productosPanel.add(GestionProdPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 100, -1, -1));

        AccionGestion.setBackground(new java.awt.Color(255, 255, 255));
        AccionGestion.setMaximumSize(new java.awt.Dimension(980, 640));
        AccionGestion.setMinimumSize(new java.awt.Dimension(980, 640));
        AccionGestion.setPreferredSize(new java.awt.Dimension(980, 640));
        AccionGestion.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblHeaderAgregar.setBackground(new java.awt.Color(226, 255, 226));
        lblHeaderAgregar.setFont(new java.awt.Font("Segoe UI", 2, 20)); // NOI18N
        lblHeaderAgregar.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblHeaderAgregar.setToolTipText("");
        lblHeaderAgregar.setOpaque(true);
        AccionGestion.add(lblHeaderAgregar, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 50, 60));

        lblHeaderAgregar1.setBackground(new java.awt.Color(226, 255, 226));
        lblHeaderAgregar1.setFont(new java.awt.Font("Segoe UI", 2, 20)); // NOI18N
        lblHeaderAgregar1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblHeaderAgregar1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/agregar.png"))); // NOI18N
        lblHeaderAgregar1.setText(" Agregar nuevo producto");
        lblHeaderAgregar1.setToolTipText("");
        lblHeaderAgregar1.setOpaque(true);
        AccionGestion.add(lblHeaderAgregar1, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 0, 930, 60));

        DatosProdAPanel.setBackground(new java.awt.Color(255, 255, 255));
        DatosProdAPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(new java.awt.Color(98, 135, 165), new java.awt.Color(0, 59, 108)), "DATOS DEL PRODUCTO", javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.TOP, new java.awt.Font("Segoe UI", 1, 18), new java.awt.Color(0, 59, 108))); // NOI18N
        DatosProdAPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        txtPrecioP.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtPrecioP.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtPrecioP.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(), "Precio Unitario", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 16))); // NOI18N
        DatosProdAPanel.add(txtPrecioP, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 250, 450, 60));

        txtCodP.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtCodP.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtCodP.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(), "Código", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 16))); // NOI18N
        DatosProdAPanel.add(txtCodP, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 30, 450, 60));

        cbProveedorP.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        cbProveedorP.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(), "Proveedor", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 16))); // NOI18N
        cbProveedorP.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        DatosProdAPanel.add(cbProveedorP, new org.netbeans.lib.awtextra.AbsoluteConstraints(490, 250, 450, 60));

        cbIVAP.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        cbIVAP.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(), "IVA", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 16))); // NOI18N
        cbIVAP.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        DatosProdAPanel.add(cbIVAP, new org.netbeans.lib.awtextra.AbsoluteConstraints(490, 30, 450, 60));

        cbRubroP.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        cbRubroP.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(), "Rubro del producto", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 16))); // NOI18N
        cbRubroP.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        cbRubroP.addActionListener(this::cbRubroPActionPerformed);
        DatosProdAPanel.add(cbRubroP, new org.netbeans.lib.awtextra.AbsoluteConstraints(490, 105, 450, 60));

        cbTipoP.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        cbTipoP.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(), "Tipo de producto", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 16))); // NOI18N
        cbTipoP.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        cbTipoP.addActionListener(this::cbTipoPActionPerformed);
        DatosProdAPanel.add(cbTipoP, new org.netbeans.lib.awtextra.AbsoluteConstraints(490, 180, 450, 60));

        txtDescP.setColumns(20);
        txtDescP.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtDescP.setRows(5);
        txtDescP.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(), "Descripción", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 16))); // NOI18N
        jScrollPane5.setViewportView(txtDescP);

        DatosProdAPanel.add(jScrollPane5, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 100, 450, 140));

        AccionGestion.add(DatosProdAPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 70, 960, 340));

        jPanel11.setBackground(new java.awt.Color(255, 255, 255));
        jPanel11.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(new java.awt.Color(0, 59, 108), new java.awt.Color(98, 135, 165)), "DATOS DE STOCK", javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.TOP, new java.awt.Font("Segoe UI", 1, 18), new java.awt.Color(0, 59, 108))); // NOI18N
        jPanel11.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        txtStockMinP.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtStockMinP.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtStockMinP.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(), "Stock Mínimo", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 16))); // NOI18N
        jPanel11.add(txtStockMinP, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 40, 300, 60));

        txtStockMaxP.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtStockMaxP.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtStockMaxP.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(), "Stock Máximo", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 16))); // NOI18N
        jPanel11.add(txtStockMaxP, new org.netbeans.lib.awtextra.AbsoluteConstraints(650, 40, 300, 60));

        txtStockActP.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtStockActP.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtStockActP.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(), "Stock Actual", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 16))); // NOI18N
        jPanel11.add(txtStockActP, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 40, 300, 60));

        AccionGestion.add(jPanel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 430, 960, 130));

        GVolver.setBackground(new java.awt.Color(167, 51, 51));
        GVolver.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        GVolver.setForeground(new java.awt.Color(255, 255, 255));
        GVolver.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/btn-eliminar.png"))); // NOI18N
        GVolver.setText("Volver");
        GVolver.setBorderPainted(false);
        GVolver.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        GVolver.addActionListener(this::GVolverActionPerformed);
        AccionGestion.add(GVolver, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 570, 140, 40));

        AGAceptar.setBackground(new java.awt.Color(10, 72, 100));
        AGAceptar.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        AGAceptar.setForeground(new java.awt.Color(255, 255, 255));
        AGAceptar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/btn-agregar.png"))); // NOI18N
        AGAceptar.setText("Aceptar");
        AGAceptar.setBorderPainted(false);
        AGAceptar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        AGAceptar.addActionListener(this::AGAceptarActionPerformed);
        AccionGestion.add(AGAceptar, new org.netbeans.lib.awtextra.AbsoluteConstraints(825, 570, 140, 40));

        lblHeaderModificar1.setBackground(new java.awt.Color(203, 203, 203));
        lblHeaderModificar1.setFont(new java.awt.Font("Segoe UI", 2, 20)); // NOI18N
        lblHeaderModificar1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblHeaderModificar1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/modificar.png"))); // NOI18N
        lblHeaderModificar1.setText(" Modificar producto");
        lblHeaderModificar1.setToolTipText("");
        lblHeaderModificar1.setOpaque(true);
        AccionGestion.add(lblHeaderModificar1, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 0, 930, 60));

        lblHeaderModificar.setBackground(new java.awt.Color(203, 203, 203));
        lblHeaderModificar.setFont(new java.awt.Font("Segoe UI", 2, 20)); // NOI18N
        lblHeaderModificar.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblHeaderModificar.setToolTipText("");
        lblHeaderModificar.setOpaque(true);
        AccionGestion.add(lblHeaderModificar, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 50, 60));

        MGAceptar.setBackground(new java.awt.Color(33, 112, 105));
        MGAceptar.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        MGAceptar.setForeground(new java.awt.Color(255, 255, 255));
        MGAceptar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/btn-modificar.png"))); // NOI18N
        MGAceptar.setText("Modificar");
        MGAceptar.setBorderPainted(false);
        MGAceptar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        MGAceptar.addActionListener(this::MGAceptarActionPerformed);
        AccionGestion.add(MGAceptar, new org.netbeans.lib.awtextra.AbsoluteConstraints(825, 570, 140, 40));

        productosPanel.add(AccionGestion, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 100, -1, -1));

        ListasPPanel.setBackground(new java.awt.Color(255, 255, 255));
        ListasPPanel.setMaximumSize(new java.awt.Dimension(980, 640));
        ListasPPanel.setMinimumSize(new java.awt.Dimension(980, 640));
        ListasPPanel.setPreferredSize(new java.awt.Dimension(980, 640));
        ListasPPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        NAVPAGOS.setBackground(new java.awt.Color(255, 255, 255));
        NAVPAGOS.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        NAVPAGOS.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        btnAOfertas.setBackground(new java.awt.Color(204, 204, 204));
        btnAOfertas.setFont(new java.awt.Font("Segoe UI", 0, 36)); // NOI18N
        btnAOfertas.setForeground(new java.awt.Color(51, 51, 51));
        btnAOfertas.setText("Ofertas");
        btnAOfertas.setBorderPainted(false);
        btnAOfertas.addActionListener(this::btnAOfertasActionPerformed);
        NAVPAGOS.add(btnAOfertas, new org.netbeans.lib.awtextra.AbsoluteConstraints(410, 0, 450, 80));

        btnAPromociones.setBackground(new java.awt.Color(204, 204, 204));
        btnAPromociones.setFont(new java.awt.Font("Segoe UI", 0, 36)); // NOI18N
        btnAPromociones.setForeground(new java.awt.Color(51, 51, 51));
        btnAPromociones.setText("Promociones");
        btnAPromociones.setBorderPainted(false);
        btnAPromociones.addActionListener(this::btnAPromocionesActionPerformed);
        NAVPAGOS.add(btnAPromociones, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 420, 80));

        ListasPPanel.add(NAVPAGOS, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 50, 860, 80));

        PanelPromociones.setBackground(new java.awt.Color(255, 255, 255));
        PanelPromociones.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        PanelNuevaPromo.setBackground(new java.awt.Color(247, 247, 247));
        PanelNuevaPromo.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel77.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        jLabel77.setText("Nueva Promoción");
        PanelNuevaPromo.add(jLabel77, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 20, -1, -1));

        jLabel78.setText("Nombre de promoción:");
        PanelNuevaPromo.add(jLabel78, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 80, -1, -1));

        jLabel79.setText("Tipo de Condición:");
        PanelNuevaPromo.add(jLabel79, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 140, 120, -1));

        jLabel80.setText("Descuento:");
        PanelNuevaPromo.add(jLabel80, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 190, -1, -1));

        jLabel81.setText("Estado");
        PanelNuevaPromo.add(jLabel81, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 250, -1, -1));

        EstadodePromo.setText("Activa");
        EstadodePromo.addActionListener(this::EstadodePromoActionPerformed);
        PanelNuevaPromo.add(EstadodePromo, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 270, 140, -1));

        txtPromocion.addActionListener(this::txtPromocionActionPerformed);
        PanelNuevaPromo.add(txtPromocion, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 110, 230, -1));
        PanelNuevaPromo.add(txtDescuento, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 210, 230, -1));

        btGuardarPromo.setBackground(new java.awt.Color(0, 102, 255));
        btGuardarPromo.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btGuardarPromo.setText("Guardar");
        btGuardarPromo.addActionListener(this::btGuardarPromoActionPerformed);
        PanelNuevaPromo.add(btGuardarPromo, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 330, 310, 40));
        PanelNuevaPromo.add(txtTipoCondicion, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 160, 230, -1));

        btActivarPromo.setBackground(new java.awt.Color(51, 255, 0));
        btActivarPromo.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btActivarPromo.setText("Activar");
        btActivarPromo.addActionListener(this::btActivarPromoActionPerformed);
        PanelNuevaPromo.add(btActivarPromo, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 380, 150, 40));

        btDesactivarPromo1.setBackground(new java.awt.Color(255, 0, 0));
        btDesactivarPromo1.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btDesactivarPromo1.setText("Desactivar");
        btDesactivarPromo1.addActionListener(this::btDesactivarPromo1ActionPerformed);
        PanelNuevaPromo.add(btDesactivarPromo1, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 380, 150, 40));

        PanelPromociones.add(PanelNuevaPromo, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 10, 360, 440));

        PanelPromoExistente.setBackground(new java.awt.Color(247, 247, 247));
        PanelPromoExistente.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel82.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        jLabel82.setText("Promociones Existentes");
        PanelPromoExistente.add(jLabel82, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 20, -1, -1));

        tblPromo.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        tablePromo.setViewportView(tblPromo);

        PanelPromoExistente.add(tablePromo, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 60, 480, 390));

        PanelPromociones.add(PanelPromoExistente, new org.netbeans.lib.awtextra.AbsoluteConstraints(430, 10, 510, 460));

        ListasPPanel.add(PanelPromociones, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 130, 960, 500));

        PanelOfertas.setBackground(new java.awt.Color(255, 255, 255));
        PanelOfertas.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        PanelNuevaOferta.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        cbProductoOferta.addItemListener(this::cbProductoOfertaItemStateChanged);
        PanelNuevaOferta.add(cbProductoOferta, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 110, 300, -1));

        jLabel83.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        jLabel83.setText("Nueva Oferta");
        PanelNuevaOferta.add(jLabel83, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 30, -1, -1));

        jLabel84.setText("Buscar Producto:");
        PanelNuevaOferta.add(jLabel84, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 80, -1, -1));

        jLabel64.setText("Porcentaje de Descuento: ");
        PanelNuevaOferta.add(jLabel64, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 160, -1, -1));

        PrecioNuevo.setText("Precio del producto en ofeta:");
        PrecioNuevo.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                PrecioNuevoKeyReleased(evt);
            }
        });
        PanelNuevaOferta.add(PrecioNuevo, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 240, 160, -1));

        jTextField11.addActionListener(this::jTextField11ActionPerformed);
        PanelNuevaOferta.add(jTextField11, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 190, 40, -1));

        FechaInicioOferta.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        PanelNuevaOferta.add(FechaInicioOferta, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 280, 280, 30));

        jLabel66.setText("Fecha Inicio");
        PanelNuevaOferta.add(jLabel66, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 260, -1, -1));

        FechaFinOferta.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        PanelNuevaOferta.add(FechaFinOferta, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 340, 280, 30));

        jLabel67.setText("Fecha Fin");
        PanelNuevaOferta.add(jLabel67, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 320, -1, -1));

        btGuardarOferta.setBackground(new java.awt.Color(0, 102, 255));
        btGuardarOferta.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btGuardarOferta.setText("Guardar");
        btGuardarOferta.addActionListener(this::btGuardarOfertaActionPerformed);
        PanelNuevaOferta.add(btGuardarOferta, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 390, 310, 40));

        btPrevisualizarPrecio.setText("Previsualizar Precio");
        btPrevisualizarPrecio.addActionListener(this::btPrevisualizarPrecioActionPerformed);
        PanelNuevaOferta.add(btPrevisualizarPrecio, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 190, 140, -1));

        btLimpiarOferta.setText("Limpiar");
        btLimpiarOferta.addActionListener(this::btLimpiarOfertaActionPerformed);
        PanelNuevaOferta.add(btLimpiarOferta, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 190, -1, -1));

        PanelOfertas.add(PanelNuevaOferta, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 10, 330, 450));

        PanelOfertaExistente.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel68.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        jLabel68.setText("Ofertas Existentes");
        PanelOfertaExistente.add(jLabel68, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 20, -1, -1));

        tblOferta.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        tableOferta.setViewportView(tblOferta);

        PanelOfertaExistente.add(tableOferta, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 60, 540, 360));

        PanelOfertas.add(PanelOfertaExistente, new org.netbeans.lib.awtextra.AbsoluteConstraints(380, 10, 560, 430));

        txtPrecioOferta.setText("Seleccione la oferta que desea imprimir:");
        PanelOfertas.add(txtPrecioOferta, new org.netbeans.lib.awtextra.AbsoluteConstraints(530, 450, -1, -1));

        btImprimirOferta.setText("Imprimir");
        btImprimirOferta.addActionListener(this::btImprimirOfertaActionPerformed);
        PanelOfertas.add(btImprimirOferta, new org.netbeans.lib.awtextra.AbsoluteConstraints(760, 450, -1, -1));

        ListasPPanel.add(PanelOfertas, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 130, 950, 480));

        productosPanel.add(ListasPPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 100, -1, -1));

        getContentPane().add(productosPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 980, 740));

        informesPanel.setBackground(new java.awt.Color(255, 255, 255));
        informesPanel.setMaximumSize(new java.awt.Dimension(980, 690));
        informesPanel.setMinimumSize(new java.awt.Dimension(980, 690));
        informesPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        getContentPane().add(informesPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 50, 980, 690));

        proveedoresPanel.setBackground(new java.awt.Color(255, 255, 255));
        proveedoresPanel.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        proveedoresPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        panelListaProveedores.setBackground(new java.awt.Color(255, 255, 255));
        panelListaProveedores.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tablaProveedores.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "Razón Social", "CUIT", "Teléfono", "Email", "Dirección", "Rubro", "Estado"
            }
        ));
        scrollTablaProveedores.setViewportView(tablaProveedores);

        panelListaProveedores.add(scrollTablaProveedores, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 130, 950, 460));

        filtrosBusquedaPanelProveedores.setBackground(new java.awt.Color(255, 255, 255));
        filtrosBusquedaPanelProveedores.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(java.awt.Color.gray, java.awt.Color.gray), "Filtros de Búsqueda", javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.TOP, new java.awt.Font("Segoe UI", 1, 20))); // NOI18N
        filtrosBusquedaPanelProveedores.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        txtBuscarRazonSocial.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtBuscarRazonSocial.setActionCommand("<Not Set>");
        txtBuscarRazonSocial.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(java.awt.Color.gray, java.awt.Color.gray), "Razón Social:/CUIT: ", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 14))); // NOI18N
        txtBuscarRazonSocial.setPreferredSize(new java.awt.Dimension(76, 28));
        filtrosBusquedaPanelProveedores.add(txtBuscarRazonSocial, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 30, 250, 50));

        txtBuscarRubro.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtBuscarRubro.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(java.awt.Color.gray, java.awt.Color.gray), "Rubro:", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 14))); // NOI18N
        txtBuscarRubro.setPreferredSize(new java.awt.Dimension(76, 28));
        filtrosBusquedaPanelProveedores.add(txtBuscarRubro, new org.netbeans.lib.awtextra.AbsoluteConstraints(270, 30, 240, 50));

        cbBuscarEstado.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cbBuscarEstado.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Todos", "Activo", "Inactivo" }));
        cbBuscarEstado.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(java.awt.Color.gray, java.awt.Color.gray), "Estado:", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 14))); // NOI18N
        filtrosBusquedaPanelProveedores.add(cbBuscarEstado, new org.netbeans.lib.awtextra.AbsoluteConstraints(520, 30, 160, 50));

        btnBuscarProveedor.setBackground(new java.awt.Color(0, 66, 115));
        btnBuscarProveedor.setFont(new java.awt.Font("Yu Gothic UI Semibold", 0, 14)); // NOI18N
        btnBuscarProveedor.setForeground(new java.awt.Color(255, 255, 255));
        btnBuscarProveedor.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/buscar.png"))); // NOI18N
        btnBuscarProveedor.setText("Buscar");
        btnBuscarProveedor.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnBuscarProveedor.setPreferredSize(new java.awt.Dimension(76, 28));
        btnBuscarProveedor.addActionListener(this::btnBuscarProveedorActionPerformed);
        filtrosBusquedaPanelProveedores.add(btnBuscarProveedor, new org.netbeans.lib.awtextra.AbsoluteConstraints(690, 40, 115, 40));

        btnLimpiarFiltrosProveedor.setBackground(new java.awt.Color(102, 102, 102));
        btnLimpiarFiltrosProveedor.setFont(new java.awt.Font("Yu Gothic UI Semibold", 0, 14)); // NOI18N
        btnLimpiarFiltrosProveedor.setForeground(new java.awt.Color(255, 255, 255));
        btnLimpiarFiltrosProveedor.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/rehacer-blanco.png"))); // NOI18N
        btnLimpiarFiltrosProveedor.setText("Limpiar");
        btnLimpiarFiltrosProveedor.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnLimpiarFiltrosProveedor.setPreferredSize(new java.awt.Dimension(76, 28));
        btnLimpiarFiltrosProveedor.addActionListener(this::btnLimpiarFiltrosProveedorActionPerformed);
        filtrosBusquedaPanelProveedores.add(btnLimpiarFiltrosProveedor, new org.netbeans.lib.awtextra.AbsoluteConstraints(820, 40, 115, 40));

        panelListaProveedores.add(filtrosBusquedaPanelProveedores, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 30, 950, 90));

        separadorPanelProveedores.setBackground(new java.awt.Color(11, 55, 86));

        javax.swing.GroupLayout separadorPanelProveedoresLayout = new javax.swing.GroupLayout(separadorPanelProveedores);
        separadorPanelProveedores.setLayout(separadorPanelProveedoresLayout);
        separadorPanelProveedoresLayout.setHorizontalGroup(
            separadorPanelProveedoresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 990, Short.MAX_VALUE)
        );
        separadorPanelProveedoresLayout.setVerticalGroup(
            separadorPanelProveedoresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 20, Short.MAX_VALUE)
        );

        panelListaProveedores.add(separadorPanelProveedores, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 990, 20));

        btnModificarProveedor.setBackground(new java.awt.Color(179, 175, 175));
        btnModificarProveedor.setFont(new java.awt.Font("Microsoft JhengHei", 0, 14)); // NOI18N
        btnModificarProveedor.setForeground(new java.awt.Color(255, 255, 255));
        btnModificarProveedor.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/btn-modificar.png"))); // NOI18N
        btnModificarProveedor.setText(" Modificar");
        btnModificarProveedor.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnModificarProveedor.setPreferredSize(new java.awt.Dimension(76, 28));
        btnModificarProveedor.addActionListener(this::btnModificarProveedorActionPerformed);
        panelListaProveedores.add(btnModificarProveedor, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 620, 150, 40));

        btnRegistrarProveedor.setBackground(new java.awt.Color(112, 175, 112));
        btnRegistrarProveedor.setFont(new java.awt.Font("Microsoft JhengHei", 0, 14)); // NOI18N
        btnRegistrarProveedor.setForeground(new java.awt.Color(255, 255, 255));
        btnRegistrarProveedor.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/btn-agregar.png"))); // NOI18N
        btnRegistrarProveedor.setText("Nuevo");
        btnRegistrarProveedor.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnRegistrarProveedor.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        btnRegistrarProveedor.setPreferredSize(new java.awt.Dimension(76, 28));
        btnRegistrarProveedor.addActionListener(this::btnRegistrarProveedorActionPerformed);
        panelListaProveedores.add(btnRegistrarProveedor, new org.netbeans.lib.awtextra.AbsoluteConstraints(820, 620, 150, 40));

        btnEliminarProveedor.setBackground(new java.awt.Color(126, 22, 2));
        btnEliminarProveedor.setFont(new java.awt.Font("Microsoft JhengHei", 0, 14)); // NOI18N
        btnEliminarProveedor.setForeground(new java.awt.Color(255, 255, 255));
        btnEliminarProveedor.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/basura.png"))); // NOI18N
        btnEliminarProveedor.setText(" Eliminar");
        btnEliminarProveedor.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnEliminarProveedor.setPreferredSize(new java.awt.Dimension(76, 28));
        btnEliminarProveedor.addActionListener(this::btnEliminarProveedorActionPerformed);
        panelListaProveedores.add(btnEliminarProveedor, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 620, 150, 40));

        btnExportarProveedores.setBackground(new java.awt.Color(255, 255, 153));
        btnExportarProveedores.setFont(new java.awt.Font("Microsoft JhengHei", 0, 14)); // NOI18N
        btnExportarProveedores.setForeground(new java.awt.Color(51, 51, 51));
        btnExportarProveedores.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/descargar.png"))); // NOI18N
        btnExportarProveedores.setText(" Exportar");
        btnExportarProveedores.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnExportarProveedores.setPreferredSize(new java.awt.Dimension(76, 28));
        btnExportarProveedores.addActionListener(this::btnExportarProveedoresActionPerformed);
        panelListaProveedores.add(btnExportarProveedores, new org.netbeans.lib.awtextra.AbsoluteConstraints(660, 620, 150, 40));

        proveedoresPanel.add(panelListaProveedores, new org.netbeans.lib.awtextra.AbsoluteConstraints(-2, 50, 990, 690));

        panelRegistrarProveedor.setBackground(new java.awt.Color(255, 255, 255));
        panelRegistrarProveedor.setOpaque(false);
        panelRegistrarProveedor.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblNuevoProveedorR.setBackground(new java.awt.Color(200, 255, 214));
        lblNuevoProveedorR.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        lblNuevoProveedorR.setForeground(new java.awt.Color(51, 51, 51));
        lblNuevoProveedorR.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblNuevoProveedorR.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/agregar.png"))); // NOI18N
        lblNuevoProveedorR.setText(" Agregar nuevo proveedor");
        lblNuevoProveedorR.setMaximumSize(new java.awt.Dimension(75, 23));
        lblNuevoProveedorR.setMinimumSize(new java.awt.Dimension(75, 16));
        lblNuevoProveedorR.setOpaque(true);
        lblNuevoProveedorR.setPreferredSize(new java.awt.Dimension(75, 16));
        panelRegistrarProveedor.add(lblNuevoProveedorR, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, 970, 70));

        jPanel15.setBackground(new java.awt.Color(11, 55, 86));

        javax.swing.GroupLayout jPanel15Layout = new javax.swing.GroupLayout(jPanel15);
        jPanel15.setLayout(jPanel15Layout);
        jPanel15Layout.setHorizontalGroup(
            jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 990, Short.MAX_VALUE)
        );
        jPanel15Layout.setVerticalGroup(
            jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 20, Short.MAX_VALUE)
        );

        panelRegistrarProveedor.add(jPanel15, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 990, 20));

        panelDatosProveedorRegistro.setBackground(new java.awt.Color(255, 255, 255));
        panelDatosProveedorRegistro.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(new java.awt.Color(19, 42, 89), new java.awt.Color(19, 42, 89)), "Datos del nuevo proveedor", javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 24), new java.awt.Color(19, 42, 89))); // NOI18N
        panelDatosProveedorRegistro.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        txtNombreProveedor.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtNombreProveedor.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtNombreProveedor.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(java.awt.Color.gray, null), "Razón Social / Nombre: ", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 18))); // NOI18N
        panelDatosProveedorRegistro.add(txtNombreProveedor, new org.netbeans.lib.awtextra.AbsoluteConstraints(360, 60, 570, 70));

        txtCuitProveedor.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtCuitProveedor.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtCuitProveedor.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(java.awt.Color.gray, null), "CUIT / CUIL:", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 18))); // NOI18N
        panelDatosProveedorRegistro.add(txtCuitProveedor, new org.netbeans.lib.awtextra.AbsoluteConstraints(360, 130, 570, 70));

        txtTelefonoProveedor.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtTelefonoProveedor.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtTelefonoProveedor.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(java.awt.Color.gray, null), "Teléfono: ", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 18))); // NOI18N
        panelDatosProveedorRegistro.add(txtTelefonoProveedor, new org.netbeans.lib.awtextra.AbsoluteConstraints(360, 200, 570, 70));

        txtEmailProveedor.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtEmailProveedor.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtEmailProveedor.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(java.awt.Color.gray, null), "Email: ", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 18))); // NOI18N
        panelDatosProveedorRegistro.add(txtEmailProveedor, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 275, 890, 70));

        txtDireccionProveedor.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtDireccionProveedor.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtDireccionProveedor.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(java.awt.Color.gray, null), "Dirección:", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 18))); // NOI18N
        panelDatosProveedorRegistro.add(txtDireccionProveedor, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 350, 890, 70));

        txtRubroProveedor.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtRubroProveedor.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtRubroProveedor.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(java.awt.Color.gray, null), "Rubro: ", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 18))); // NOI18N
        panelDatosProveedorRegistro.add(txtRubroProveedor, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 425, 890, 70));

        jLabel69.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/icon-mp-blue.png"))); // NOI18N
        panelDatosProveedorRegistro.add(jLabel69, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 80, 140, 160));

        btnCancelarRegistroProveedor.setBackground(new java.awt.Color(167, 51, 51));
        btnCancelarRegistroProveedor.setFont(new java.awt.Font("Yu Gothic UI Semibold", 0, 18)); // NOI18N
        btnCancelarRegistroProveedor.setForeground(new java.awt.Color(255, 255, 255));
        btnCancelarRegistroProveedor.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/btn-eliminar.png"))); // NOI18N
        btnCancelarRegistroProveedor.setText("Cancelar");
        btnCancelarRegistroProveedor.setBorder(null);
        btnCancelarRegistroProveedor.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnCancelarRegistroProveedor.setPreferredSize(new java.awt.Dimension(76, 28));
        btnCancelarRegistroProveedor.addActionListener(this::btnCancelarRegistroProveedorActionPerformed);
        panelDatosProveedorRegistro.add(btnCancelarRegistroProveedor, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 510, 150, 50));

        btnConfirmarRegistroProveedor.setBackground(new java.awt.Color(10, 72, 100));
        btnConfirmarRegistroProveedor.setFont(new java.awt.Font("Yu Gothic UI Semibold", 0, 18)); // NOI18N
        btnConfirmarRegistroProveedor.setForeground(new java.awt.Color(255, 255, 255));
        btnConfirmarRegistroProveedor.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/btn-agregar.png"))); // NOI18N
        btnConfirmarRegistroProveedor.setText("Registrar");
        btnConfirmarRegistroProveedor.setBorder(null);
        btnConfirmarRegistroProveedor.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnConfirmarRegistroProveedor.setPreferredSize(new java.awt.Dimension(76, 28));
        btnConfirmarRegistroProveedor.addActionListener(this::btnConfirmarRegistroProveedorActionPerformed);
        panelDatosProveedorRegistro.add(btnConfirmarRegistroProveedor, new org.netbeans.lib.awtextra.AbsoluteConstraints(780, 510, 150, 50));

        panelRegistrarProveedor.add(panelDatosProveedorRegistro, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 90, 960, 580));

        lblNP2.setBackground(new java.awt.Color(200, 255, 214));
        lblNP2.setText("     ");
        lblNP2.setOpaque(true);
        panelRegistrarProveedor.add(lblNP2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 10, 20, 80));

        proveedoresPanel.add(panelRegistrarProveedor, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 50, 980, 780));

        panelModificarProveedor.setBackground(new java.awt.Color(153, 153, 153));
        panelModificarProveedor.setMaximumSize(new java.awt.Dimension(980, 780));
        panelModificarProveedor.setMinimumSize(new java.awt.Dimension(980, 780));
        panelModificarProveedor.setOpaque(false);
        panelModificarProveedor.setPreferredSize(new java.awt.Dimension(980, 780));
        panelModificarProveedor.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTituloModificarProveedor.setBackground(new java.awt.Color(204, 204, 204));
        lblTituloModificarProveedor.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        lblTituloModificarProveedor.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/modificar.png"))); // NOI18N
        lblTituloModificarProveedor.setText(" Modificar Proveedor");
        lblTituloModificarProveedor.setMaximumSize(new java.awt.Dimension(75, 23));
        lblTituloModificarProveedor.setMinimumSize(new java.awt.Dimension(75, 16));
        lblTituloModificarProveedor.setOpaque(true);
        lblTituloModificarProveedor.setPreferredSize(new java.awt.Dimension(75, 16));
        panelModificarProveedor.add(lblTituloModificarProveedor, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 10, 950, 70));

        jPanel16.setBackground(new java.awt.Color(11, 55, 86));

        javax.swing.GroupLayout jPanel16Layout = new javax.swing.GroupLayout(jPanel16);
        jPanel16.setLayout(jPanel16Layout);
        jPanel16Layout.setHorizontalGroup(
            jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 990, Short.MAX_VALUE)
        );
        jPanel16Layout.setVerticalGroup(
            jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 10, Short.MAX_VALUE)
        );

        panelModificarProveedor.add(jPanel16, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 990, 10));

        jLabel65.setBackground(new java.awt.Color(204, 204, 204));
        jLabel65.setText(" ");
        jLabel65.setOpaque(true);
        panelModificarProveedor.add(jLabel65, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 10, 30, 70));

        panelDatosProveedorModificar.setBackground(new java.awt.Color(255, 255, 255));
        panelDatosProveedorModificar.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(new java.awt.Color(19, 42, 89), new java.awt.Color(19, 42, 89)), "Datos del proveedor", javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 24), new java.awt.Color(19, 42, 89))); // NOI18N
        panelDatosProveedorModificar.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        txtNombreModificarProveedor.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtNombreModificarProveedor.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtNombreModificarProveedor.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(java.awt.Color.gray, null), "Razón Social/Nombre:", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 18))); // NOI18N
        panelDatosProveedorModificar.add(txtNombreModificarProveedor, new org.netbeans.lib.awtextra.AbsoluteConstraints(350, 60, 570, 70));

        txtCuitModificarProveedor.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtCuitModificarProveedor.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtCuitModificarProveedor.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(java.awt.Color.gray, null), "CUIT/CUIL:", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 18))); // NOI18N
        panelDatosProveedorModificar.add(txtCuitModificarProveedor, new org.netbeans.lib.awtextra.AbsoluteConstraints(350, 135, 570, 70));

        txtTelefonoModificarProveedor.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtTelefonoModificarProveedor.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtTelefonoModificarProveedor.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(java.awt.Color.gray, null), "Teléfono:", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 18))); // NOI18N
        panelDatosProveedorModificar.add(txtTelefonoModificarProveedor, new org.netbeans.lib.awtextra.AbsoluteConstraints(350, 205, 570, 70));

        btnGuardarModificacionProveedor.setBackground(new java.awt.Color(33, 112, 105));
        btnGuardarModificacionProveedor.setFont(new java.awt.Font("Yu Gothic UI Semibold", 0, 18)); // NOI18N
        btnGuardarModificacionProveedor.setForeground(new java.awt.Color(255, 255, 255));
        btnGuardarModificacionProveedor.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/btn-modificar.png"))); // NOI18N
        btnGuardarModificacionProveedor.setText("Modificar");
        btnGuardarModificacionProveedor.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnGuardarModificacionProveedor.setPreferredSize(new java.awt.Dimension(76, 28));
        btnGuardarModificacionProveedor.addActionListener(this::btnGuardarModificacionProveedorActionPerformed);
        panelDatosProveedorModificar.add(btnGuardarModificacionProveedor, new org.netbeans.lib.awtextra.AbsoluteConstraints(770, 510, 150, 50));

        btnCancelarModificacionProveedor.setBackground(new java.awt.Color(167, 51, 51));
        btnCancelarModificacionProveedor.setFont(new java.awt.Font("Yu Gothic UI Semibold", 0, 18)); // NOI18N
        btnCancelarModificacionProveedor.setForeground(new java.awt.Color(255, 255, 255));
        btnCancelarModificacionProveedor.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/btn-eliminar.png"))); // NOI18N
        btnCancelarModificacionProveedor.setText("Cancelar");
        btnCancelarModificacionProveedor.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnCancelarModificacionProveedor.setPreferredSize(new java.awt.Dimension(76, 28));
        btnCancelarModificacionProveedor.addActionListener(this::btnCancelarModificacionProveedorActionPerformed);
        panelDatosProveedorModificar.add(btnCancelarModificacionProveedor, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 510, 150, 50));

        txtEmailModificarProveedor.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtEmailModificarProveedor.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtEmailModificarProveedor.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(java.awt.Color.gray, null), "Email:", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 18))); // NOI18N
        panelDatosProveedorModificar.add(txtEmailModificarProveedor, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 345, 890, 70));

        txtDireccionModificarProveedor.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtDireccionModificarProveedor.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtDireccionModificarProveedor.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(java.awt.Color.gray, null), "Dirección:", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 18))); // NOI18N
        panelDatosProveedorModificar.add(txtDireccionModificarProveedor, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 275, 890, 70));

        txtRubroModificarProveedor.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtRubroModificarProveedor.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtRubroModificarProveedor.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(java.awt.Color.gray, null), "Rubro:", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 18))); // NOI18N
        panelDatosProveedorModificar.add(txtRubroModificarProveedor, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 415, 890, 70));

        iconmp324.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/icon-mp-blue.png"))); // NOI18N
        panelDatosProveedorModificar.add(iconmp324, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 100, -1, -1));

        panelModificarProveedor.add(panelDatosProveedorModificar, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 80, 940, 590));

        proveedoresPanel.add(panelModificarProveedor, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 50, 980, 780));

        getContentPane().add(proveedoresPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 980, 740));

        cajaPanel.setPreferredSize(new java.awt.Dimension(980, 740));
        cajaPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        panelInicioCaja.setPreferredSize(new java.awt.Dimension(980, 668));
        panelInicioCaja.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        SubNavBarCaja.setBackground(new java.awt.Color(0, 0, 0));
        SubNavBarCaja.setAlignmentY(50.0F);
        SubNavBarCaja.setPreferredSize(new java.awt.Dimension(980, 50));

        btnCajaCobros.setBackground(new java.awt.Color(20, 52, 83));
        btnCajaCobros.setForeground(new java.awt.Color(255, 255, 255));
        btnCajaCobros.setText("Cobros");
        btnCajaCobros.setBorderPainted(false);
        btnCajaCobros.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnCajaCobros.setFocusPainted(false);
        btnCajaCobros.setFocusable(false);
        btnCajaCobros.addActionListener(this::btnCajaCobrosActionPerformed);

        btnCajaHistorial.setBackground(new java.awt.Color(20, 52, 83));
        btnCajaHistorial.setForeground(new java.awt.Color(255, 255, 255));
        btnCajaHistorial.setText("Historial");
        btnCajaHistorial.setBorderPainted(false);
        btnCajaHistorial.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnCajaHistorial.setFocusPainted(false);
        btnCajaHistorial.setFocusable(false);
        btnCajaHistorial.addActionListener(this::btnCajaHistorialActionPerformed);

        btnCajaMovimientos.setBackground(new java.awt.Color(20, 52, 83));
        btnCajaMovimientos.setForeground(new java.awt.Color(255, 255, 255));
        btnCajaMovimientos.setText("Movimientos");
        btnCajaMovimientos.setBorderPainted(false);
        btnCajaMovimientos.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnCajaMovimientos.setFocusPainted(false);
        btnCajaMovimientos.setFocusable(false);
        btnCajaMovimientos.addActionListener(this::btnCajaMovimientosActionPerformed);

        btnCajaCierre.setBackground(new java.awt.Color(20, 52, 83));
        btnCajaCierre.setForeground(new java.awt.Color(255, 255, 255));
        btnCajaCierre.setText("Cierre");
        btnCajaCierre.setBorderPainted(false);
        btnCajaCierre.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnCajaCierre.setFocusPainted(false);
        btnCajaCierre.setFocusable(false);
        btnCajaCierre.addActionListener(this::btnCajaCierreActionPerformed);

        javax.swing.GroupLayout SubNavBarCajaLayout = new javax.swing.GroupLayout(SubNavBarCaja);
        SubNavBarCaja.setLayout(SubNavBarCajaLayout);
        SubNavBarCajaLayout.setHorizontalGroup(
            SubNavBarCajaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, SubNavBarCajaLayout.createSequentialGroup()
                .addContainerGap(522, Short.MAX_VALUE)
                .addComponent(btnCajaCobros, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnCajaMovimientos, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnCajaHistorial, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnCajaCierre, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        SubNavBarCajaLayout.setVerticalGroup(
            SubNavBarCajaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(SubNavBarCajaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                .addComponent(btnCajaHistorial, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(btnCajaCobros, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(btnCajaMovimientos, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(btnCajaCierre, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        panelInicioCaja.add(SubNavBarCaja, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 980, 50));

        panelContenidoInicioCaja.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        panelBienvenidaCaja.setBackground(new java.awt.Color(255, 255, 255));
        panelBienvenidaCaja.setFocusable(false);
        panelBienvenidaCaja.setMaximumSize(new java.awt.Dimension(980, 490));
        panelBienvenidaCaja.setMinimumSize(new java.awt.Dimension(0, 0));

        imgCajaInicio.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/caja-img.jpg"))); // NOI18N

        lblTituloCajaInicio.setFont(new java.awt.Font("Times New Roman", 0, 48)); // NOI18N
        lblTituloCajaInicio.setForeground(new java.awt.Color(20, 52, 83));
        lblTituloCajaInicio.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTituloCajaInicio.setText("CAJA");

        lblSubTituloCajaInicio.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        lblSubTituloCajaInicio.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblSubTituloCajaInicio.setText("<html> Aca podrás realizar operaciones de cobros,<br> y consultar la actividad comercial.</hmtl>");

        javax.swing.GroupLayout panelBienvenidaCajaLayout = new javax.swing.GroupLayout(panelBienvenidaCaja);
        panelBienvenidaCaja.setLayout(panelBienvenidaCajaLayout);
        panelBienvenidaCajaLayout.setHorizontalGroup(
            panelBienvenidaCajaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelBienvenidaCajaLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelBienvenidaCajaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTituloCajaInicio, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelBienvenidaCajaLayout.createSequentialGroup()
                        .addGap(0, 39, Short.MAX_VALUE)
                        .addComponent(lblSubTituloCajaInicio, javax.swing.GroupLayout.PREFERRED_SIZE, 380, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(imgCajaInicio)
                .addGap(69, 69, 69))
        );
        panelBienvenidaCajaLayout.setVerticalGroup(
            panelBienvenidaCajaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelBienvenidaCajaLayout.createSequentialGroup()
                .addGroup(panelBienvenidaCajaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelBienvenidaCajaLayout.createSequentialGroup()
                        .addGap(151, 151, 151)
                        .addComponent(imgCajaInicio))
                    .addGroup(panelBienvenidaCajaLayout.createSequentialGroup()
                        .addGap(224, 224, 224)
                        .addComponent(lblTituloCajaInicio)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblSubTituloCajaInicio, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(159, Short.MAX_VALUE))
        );

        panelContenidoInicioCaja.add(panelBienvenidaCaja, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 980, 640));

        panelCobrosCaja.setBackground(new java.awt.Color(255, 255, 255));
        panelCobrosCaja.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTituloCobros.setBackground(new java.awt.Color(13, 48, 66));
        lblTituloCobros.setFont(new java.awt.Font("Microsoft JhengHei", 3, 18)); // NOI18N
        lblTituloCobros.setForeground(new java.awt.Color(255, 255, 255));
        lblTituloCobros.setText("    GESTIÓN DE COBROS");
        lblTituloCobros.setOpaque(true);
        panelCobrosCaja.add(lblTituloCobros, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 980, 50));

        scrollCobros.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        panelListaCobros.setBackground(new java.awt.Color(255, 255, 255));

        panelTarjetaCobro.setBackground(new java.awt.Color(255, 255, 255));
        panelTarjetaCobro.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(180, 180, 180)));
        panelTarjetaCobro.setMaximumSize(new java.awt.Dimension(32767, 150));
        panelTarjetaCobro.setMinimumSize(new java.awt.Dimension(908, 150));
        panelTarjetaCobro.setPreferredSize(new java.awt.Dimension(908, 150));
        panelTarjetaCobro.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblBoletaTitulo.setBackground(new java.awt.Color(16, 54, 86));
        lblBoletaTitulo.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblBoletaTitulo.setForeground(new java.awt.Color(255, 255, 255));
        lblBoletaTitulo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblBoletaTitulo.setText("N° de Boleta");
        lblBoletaTitulo.setOpaque(true);
        panelTarjetaCobro.add(lblBoletaTitulo, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 150, 30));

        lblClienteTitulo.setBackground(new java.awt.Color(16, 54, 86));
        lblClienteTitulo.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblClienteTitulo.setForeground(new java.awt.Color(255, 255, 255));
        lblClienteTitulo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblClienteTitulo.setText("Cliente");
        lblClienteTitulo.setOpaque(true);
        panelTarjetaCobro.add(lblClienteTitulo, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 0, 230, 30));

        lblMontoTitulo.setBackground(new java.awt.Color(16, 54, 86));
        lblMontoTitulo.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblMontoTitulo.setForeground(new java.awt.Color(255, 255, 255));
        lblMontoTitulo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblMontoTitulo.setText("Monto");
        lblMontoTitulo.setOpaque(true);
        panelTarjetaCobro.add(lblMontoTitulo, new org.netbeans.lib.awtextra.AbsoluteConstraints(380, 0, 170, 30));

        lblVendedorTitulo.setBackground(new java.awt.Color(16, 54, 86));
        lblVendedorTitulo.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblVendedorTitulo.setForeground(new java.awt.Color(255, 255, 255));
        lblVendedorTitulo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblVendedorTitulo.setText("Vendedor");
        lblVendedorTitulo.setOpaque(true);
        panelTarjetaCobro.add(lblVendedorTitulo, new org.netbeans.lib.awtextra.AbsoluteConstraints(550, 0, 170, 30));

        lblBoletaCobro.setForeground(new java.awt.Color(51, 51, 51));
        lblBoletaCobro.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblBoletaCobro.setText("554");
        panelTarjetaCobro.add(lblBoletaCobro, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 30, 150, 55));

        lblClienteCobro.setBackground(new java.awt.Color(226, 247, 249));
        lblClienteCobro.setForeground(new java.awt.Color(51, 51, 51));
        lblClienteCobro.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblClienteCobro.setText("Cliente");
        lblClienteCobro.setOpaque(true);
        panelTarjetaCobro.add(lblClienteCobro, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 31, 230, 55));

        lblMontoCobro.setForeground(new java.awt.Color(51, 51, 51));
        lblMontoCobro.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblMontoCobro.setText("$ 10.500");
        panelTarjetaCobro.add(lblMontoCobro, new org.netbeans.lib.awtextra.AbsoluteConstraints(380, 30, 170, 55));

        lblVendedorCobro.setBackground(new java.awt.Color(226, 247, 249));
        lblVendedorCobro.setForeground(new java.awt.Color(51, 51, 51));
        lblVendedorCobro.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblVendedorCobro.setText("Cesar Ramirez");
        lblVendedorCobro.setOpaque(true);
        panelTarjetaCobro.add(lblVendedorCobro, new org.netbeans.lib.awtextra.AbsoluteConstraints(550, 31, 170, 55));

        btnCobrarVenta.setBackground(new java.awt.Color(33, 112, 105));
        btnCobrarVenta.setFont(new java.awt.Font("Microsoft JhengHei", 1, 14)); // NOI18N
        btnCobrarVenta.setForeground(new java.awt.Color(255, 255, 255));
        btnCobrarVenta.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/tarjeta.png"))); // NOI18N
        btnCobrarVenta.setText("Cobrar");
        btnCobrarVenta.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        panelTarjetaCobro.add(btnCobrarVenta, new org.netbeans.lib.awtextra.AbsoluteConstraints(760, 25, 120, 40));

        lblSinCobros.setBackground(new java.awt.Color(255, 255, 255));
        lblSinCobros.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        lblSinCobros.setForeground(new java.awt.Color(51, 51, 51));
        lblSinCobros.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblSinCobros.setText("No hay ventas pendientes de cobro");

        javax.swing.GroupLayout panelListaCobrosLayout = new javax.swing.GroupLayout(panelListaCobros);
        panelListaCobros.setLayout(panelListaCobrosLayout);
        panelListaCobrosLayout.setHorizontalGroup(
            panelListaCobrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(panelTarjetaCobro, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addGroup(panelListaCobrosLayout.createSequentialGroup()
                .addGap(318, 318, 318)
                .addComponent(lblSinCobros))
        );
        panelListaCobrosLayout.setVerticalGroup(
            panelListaCobrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelListaCobrosLayout.createSequentialGroup()
                .addComponent(panelTarjetaCobro, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(164, 164, 164)
                .addComponent(lblSinCobros)
                .addContainerGap())
        );

        scrollCobros.setViewportView(panelListaCobros);

        panelCobrosCaja.add(scrollCobros, new org.netbeans.lib.awtextra.AbsoluteConstraints(35, 110, 910, 500));

        jLabel17.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel17.setForeground(new java.awt.Color(153, 153, 153));
        jLabel17.setText("En esta sección se visualiza todos los cobros pendientes a realizar en caja, hacer click en cobrar confirmará la venta. ");
        panelCobrosCaja.add(jLabel17, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 60, 910, 30));

        panelContenidoInicioCaja.add(panelCobrosCaja, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 980, 640));

        panelHistorialCaja.setBackground(new java.awt.Color(255, 255, 255));
        panelHistorialCaja.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTituloHistorialCaja.setBackground(new java.awt.Color(13, 48, 66));
        lblTituloHistorialCaja.setFont(new java.awt.Font("Microsoft JhengHei", 3, 18)); // NOI18N
        lblTituloHistorialCaja.setForeground(new java.awt.Color(255, 255, 255));
        lblTituloHistorialCaja.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblTituloHistorialCaja.setText("    HISTORIAL DE CAJA");
        lblTituloHistorialCaja.setOpaque(true);
        panelHistorialCaja.add(lblTituloHistorialCaja, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 980, 50));

        panelFiltrosHistorialCaja.setBackground(new java.awt.Color(255, 255, 255));
        panelFiltrosHistorialCaja.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(java.awt.Color.gray, java.awt.Color.gray), "Seleccione un periodo", javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Microsoft JhengHei", 1, 18), new java.awt.Color(51, 51, 51))); // NOI18N
        panelFiltrosHistorialCaja.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblDesdeHistorialCaja.setText("Desde:");
        lblDesdeHistorialCaja.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblDesdeHistorialCaja.setForeground(new java.awt.Color(51, 51, 51));
        panelFiltrosHistorialCaja.add(lblDesdeHistorialCaja, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 33, 60, 30));

        txtFechaDesdeHistorialCaja.setDateFormatString("dd/MM/yyyy");
        panelFiltrosHistorialCaja.add(txtFechaDesdeHistorialCaja, new org.netbeans.lib.awtextra.AbsoluteConstraints(290, 32, 170, 32));

        lblHastaHistorialCaja.setText("Hasta:");
        lblHastaHistorialCaja.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblHastaHistorialCaja.setForeground(new java.awt.Color(51, 51, 51));
        panelFiltrosHistorialCaja.add(lblHastaHistorialCaja, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 33, 60, 30));

        txtFechaHastaHistorialCaja.setDateFormatString("dd/MM/yyyy");
        panelFiltrosHistorialCaja.add(txtFechaHastaHistorialCaja, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 32, 170, 32));

        panelHistorialCaja.add(panelFiltrosHistorialCaja, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 58, 960, 75));

        panelCobrosHistorial.setBackground(new java.awt.Color(38, 80, 129));
        panelCobrosHistorial.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        panelCobrosHistorial.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tablaCobrosHistorial.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Boleta", "Cliente", "Método", "Importe"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrollCobrosHistorial.setViewportView(tablaCobrosHistorial);

        panelCobrosHistorial.add(scrollCobrosHistorial, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 32, 445, 175));

        lblTotalCobrosHistorial.setFont(new java.awt.Font("Microsoft JhengHei", 1, 15)); // NOI18N
        lblTotalCobrosHistorial.setForeground(new java.awt.Color(255, 255, 255));
        lblTotalCobrosHistorial.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblTotalCobrosHistorial.setText("Total: $ 0,00");
        panelCobrosHistorial.add(lblTotalCobrosHistorial, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 212, 445, 25));

        jLabel18.setBackground(new java.awt.Color(38, 80, 129));
        jLabel18.setFont(new java.awt.Font("Microsoft JhengHei", 1, 14)); // NOI18N
        jLabel18.setForeground(new java.awt.Color(255, 255, 255));
        jLabel18.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel18.setText("Cobros");
        jLabel18.setOpaque(true);
        panelCobrosHistorial.add(jLabel18, new org.netbeans.lib.awtextra.AbsoluteConstraints(7, 5, 450, 20));

        panelHistorialCaja.add(panelCobrosHistorial, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 140, 470, 245));

        panelMovimientosHistorial.setBackground(new java.awt.Color(33, 112, 105));
        panelMovimientosHistorial.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        panelMovimientosHistorial.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tablaMovimientosHistorial.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Fecha", "Tipo", "Motivo", "Importe"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrollMovimientosHistorial.setViewportView(tablaMovimientosHistorial);

        panelMovimientosHistorial.add(scrollMovimientosHistorial, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 32, 445, 175));

        lblTotalMovimientosHistorial.setFont(new java.awt.Font("Microsoft JhengHei", 1, 15)); // NOI18N
        lblTotalMovimientosHistorial.setForeground(new java.awt.Color(255, 255, 255));
        lblTotalMovimientosHistorial.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblTotalMovimientosHistorial.setText("Total: $ 0,00");
        panelMovimientosHistorial.add(lblTotalMovimientosHistorial, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 212, 445, 25));

        jLabel19.setBackground(new java.awt.Color(33, 112, 105));
        jLabel19.setFont(new java.awt.Font("Microsoft JhengHei", 1, 14)); // NOI18N
        jLabel19.setForeground(new java.awt.Color(255, 255, 255));
        jLabel19.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel19.setText("Movimientos");
        jLabel19.setOpaque(true);
        panelMovimientosHistorial.add(jLabel19, new org.netbeans.lib.awtextra.AbsoluteConstraints(7, 5, 450, 20));

        panelHistorialCaja.add(panelMovimientosHistorial, new org.netbeans.lib.awtextra.AbsoluteConstraints(495, 140, 470, 245));

        panelDevolucionesHistorial.setBackground(new java.awt.Color(33, 112, 105));
        panelDevolucionesHistorial.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        panelDevolucionesHistorial.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tablaDevolucionesHistorial.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Fecha", "Comprobante", "Cliente", "Compensación", "Importe"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrollDevolucionesHistorial.setViewportView(tablaDevolucionesHistorial);

        panelDevolucionesHistorial.add(scrollDevolucionesHistorial, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 32, 445, 175));

        lblTotalDevolucionesHistorial.setFont(new java.awt.Font("Microsoft JhengHei", 1, 15)); // NOI18N
        lblTotalDevolucionesHistorial.setForeground(new java.awt.Color(255, 255, 255));
        lblTotalDevolucionesHistorial.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblTotalDevolucionesHistorial.setText("Total: $ 0,00");
        panelDevolucionesHistorial.add(lblTotalDevolucionesHistorial, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 212, 445, 25));

        jLabel20.setBackground(new java.awt.Color(33, 112, 105));
        jLabel20.setFont(new java.awt.Font("Microsoft JhengHei", 1, 14)); // NOI18N
        jLabel20.setForeground(new java.awt.Color(255, 255, 255));
        jLabel20.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel20.setText("Devoluciones");
        jLabel20.setOpaque(true);
        panelDevolucionesHistorial.add(jLabel20, new org.netbeans.lib.awtextra.AbsoluteConstraints(7, 5, 450, 20));

        panelHistorialCaja.add(panelDevolucionesHistorial, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 390, 470, 245));

        panelTransferenciasHistorial.setBackground(new java.awt.Color(38, 80, 129));
        panelTransferenciasHistorial.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        panelTransferenciasHistorial.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tablaTransferenciasHistorial.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Fecha", "Tipo", "Importe"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrollTransferenciasHistorial.setViewportView(tablaTransferenciasHistorial);

        panelTransferenciasHistorial.add(scrollTransferenciasHistorial, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 32, 445, 175));

        lblTotalTransferenciasHistorial.setFont(new java.awt.Font("Microsoft JhengHei", 1, 15)); // NOI18N
        lblTotalTransferenciasHistorial.setForeground(new java.awt.Color(255, 255, 255));
        lblTotalTransferenciasHistorial.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblTotalTransferenciasHistorial.setText("Total: $ 0,00");
        panelTransferenciasHistorial.add(lblTotalTransferenciasHistorial, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 212, 445, 25));

        jLabel21.setBackground(new java.awt.Color(38, 80, 129));
        jLabel21.setFont(new java.awt.Font("Microsoft JhengHei", 1, 14)); // NOI18N
        jLabel21.setForeground(new java.awt.Color(255, 255, 255));
        jLabel21.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel21.setText("Transferencias");
        jLabel21.setOpaque(true);
        panelTransferenciasHistorial.add(jLabel21, new org.netbeans.lib.awtextra.AbsoluteConstraints(7, 5, 450, 20));

        panelHistorialCaja.add(panelTransferenciasHistorial, new org.netbeans.lib.awtextra.AbsoluteConstraints(495, 390, 470, 245));

        panelContenidoInicioCaja.add(panelHistorialCaja, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 980, 640));

        panelInformeVentasCaja.setBackground(new java.awt.Color(255, 255, 255));
        panelInformeVentasCaja.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTituloInformeVentasCaja.setText("    CIERRE DE CAJA");
        lblTituloInformeVentasCaja.setBackground(new java.awt.Color(13, 48, 66));
        lblTituloInformeVentasCaja.setForeground(new java.awt.Color(255, 255, 255));
        lblTituloInformeVentasCaja.setFont(new java.awt.Font("Microsoft JhengHei", 3, 18)); // NOI18N
        lblTituloInformeVentasCaja.setOpaque(true);
        panelInformeVentasCaja.add(lblTituloInformeVentasCaja, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 980, 60));

        panelResumenInformeCaja.setBackground(new java.awt.Color(255, 255, 255));
        panelResumenInformeCaja.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(java.awt.Color.gray, java.awt.Color.gray), "Resumen del día", javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 18))); // NOI18N
        panelResumenInformeCaja.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTotalVentasTituloCaja.setText("Neto de Caja");
        lblTotalVentasTituloCaja.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblTotalVentasTituloCaja.setForeground(new java.awt.Color(51, 51, 51));
        lblTotalVentasTituloCaja.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelResumenInformeCaja.add(lblTotalVentasTituloCaja, new org.netbeans.lib.awtextra.AbsoluteConstraints(732, 38, 180, 24));

        lblTotalVentasInformeCaja.setText("$ 0,00");
        lblTotalVentasInformeCaja.setFont(new java.awt.Font("Microsoft JhengHei", 1, 20)); // NOI18N
        lblTotalVentasInformeCaja.setForeground(new java.awt.Color(11, 61, 86));
        lblTotalVentasInformeCaja.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelResumenInformeCaja.add(lblTotalVentasInformeCaja, new org.netbeans.lib.awtextra.AbsoluteConstraints(732, 62, 180, 36));

        lblFechaCierreTitulo.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblFechaCierreTitulo.setForeground(new java.awt.Color(51, 51, 51));
        lblFechaCierreTitulo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblFechaCierreTitulo.setText("Fecha");
        panelResumenInformeCaja.add(lblFechaCierreTitulo, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 38, 170, 24));

        lblFechaCierreCaja.setFont(new java.awt.Font("Microsoft JhengHei", 1, 18)); // NOI18N
        lblFechaCierreCaja.setForeground(new java.awt.Color(11, 61, 86));
        lblFechaCierreCaja.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblFechaCierreCaja.setText("-");
        panelResumenInformeCaja.add(lblFechaCierreCaja, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 64, 170, 34));

        lblCobrosCierreTitulo.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblCobrosCierreTitulo.setForeground(new java.awt.Color(51, 51, 51));
        lblCobrosCierreTitulo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblCobrosCierreTitulo.setText("Total cobrado");
        panelResumenInformeCaja.add(lblCobrosCierreTitulo, new org.netbeans.lib.awtextra.AbsoluteConstraints(198, 38, 170, 24));

        lblCobrosCierreCaja.setFont(new java.awt.Font("Microsoft JhengHei", 1, 18)); // NOI18N
        lblCobrosCierreCaja.setForeground(new java.awt.Color(11, 61, 86));
        lblCobrosCierreCaja.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblCobrosCierreCaja.setText("$ 0,00");
        panelResumenInformeCaja.add(lblCobrosCierreCaja, new org.netbeans.lib.awtextra.AbsoluteConstraints(198, 64, 170, 34));

        lblIngresosCierreTitulo.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblIngresosCierreTitulo.setForeground(new java.awt.Color(51, 51, 51));
        lblIngresosCierreTitulo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblIngresosCierreTitulo.setText("Ingresos manuales");
        panelResumenInformeCaja.add(lblIngresosCierreTitulo, new org.netbeans.lib.awtextra.AbsoluteConstraints(376, 38, 170, 24));

        lblIngresosCierreCaja.setFont(new java.awt.Font("Microsoft JhengHei", 1, 18)); // NOI18N
        lblIngresosCierreCaja.setForeground(new java.awt.Color(38, 128, 68));
        lblIngresosCierreCaja.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblIngresosCierreCaja.setText("$ 0,00");
        panelResumenInformeCaja.add(lblIngresosCierreCaja, new org.netbeans.lib.awtextra.AbsoluteConstraints(376, 64, 170, 34));

        lblEgresosCierreTitulo.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblEgresosCierreTitulo.setForeground(new java.awt.Color(51, 51, 51));
        lblEgresosCierreTitulo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblEgresosCierreTitulo.setText("Egresos de Caja");
        panelResumenInformeCaja.add(lblEgresosCierreTitulo, new org.netbeans.lib.awtextra.AbsoluteConstraints(554, 38, 170, 24));

        lblEgresosCierreCaja.setFont(new java.awt.Font("Microsoft JhengHei", 1, 18)); // NOI18N
        lblEgresosCierreCaja.setForeground(new java.awt.Color(185, 54, 54));
        lblEgresosCierreCaja.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblEgresosCierreCaja.setText("$ 0,00");
        panelResumenInformeCaja.add(lblEgresosCierreCaja, new org.netbeans.lib.awtextra.AbsoluteConstraints(554, 64, 170, 34));

        panelInformeVentasCaja.add(panelResumenInformeCaja, new org.netbeans.lib.awtextra.AbsoluteConstraints(35, 100, 910, 120));

        panelMetodosPagoInformeCaja.setBackground(new java.awt.Color(255, 255, 255));
        panelMetodosPagoInformeCaja.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(java.awt.Color.gray, java.awt.Color.gray), "Detalle de cobros y movimientos", javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 18))); // NOI18N
        panelMetodosPagoInformeCaja.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tablaMetodosPagoInformeCaja.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "Método de pago", "Operaciones ", "Total"
            }
        ));
        scrollMetodosPagoInformeCaja.setViewportView(tablaMetodosPagoInformeCaja);

        panelMetodosPagoInformeCaja.add(scrollMetodosPagoInformeCaja, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 35, 880, 270));

        panelInformeVentasCaja.add(panelMetodosPagoInformeCaja, new org.netbeans.lib.awtextra.AbsoluteConstraints(35, 235, 910, 320));

        btnImprimirInformeCaja.setText("Guardar cierre en PDF");
        btnImprimirInformeCaja.setBackground(new java.awt.Color(20, 52, 83));
        btnImprimirInformeCaja.setForeground(new java.awt.Color(255, 255, 255));
        btnImprimirInformeCaja.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        btnImprimirInformeCaja.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/descargar.png"))); // NOI18N
        btnImprimirInformeCaja.setBorderPainted(false);
        panelInformeVentasCaja.add(btnImprimirInformeCaja, new org.netbeans.lib.awtextra.AbsoluteConstraints(705, 572, 240, 45));

        lblInfoCierreCaja.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblInfoCierreCaja.setForeground(new java.awt.Color(153, 153, 153));
        lblInfoCierreCaja.setText("Resumen de lo cobrado y de los ingresos y egresos manuales del día. Revisá los importes antes de guardar el cierre en PDF.");
        panelInformeVentasCaja.add(lblInfoCierreCaja, new org.netbeans.lib.awtextra.AbsoluteConstraints(35, 60, 910, 30));

        lblEstadoCierreCaja.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblEstadoCierreCaja.setForeground(new java.awt.Color(51, 51, 51));
        lblEstadoCierreCaja.setText(" ");
        panelInformeVentasCaja.add(lblEstadoCierreCaja, new org.netbeans.lib.awtextra.AbsoluteConstraints(35, 572, 650, 45));

        panelContenidoInicioCaja.add(panelInformeVentasCaja, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 980, 640));

        panelDevolucionesCaja.setBackground(new java.awt.Color(255, 255, 255));
        panelDevolucionesCaja.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTituloDevoluciones.setBackground(new java.awt.Color(13, 48, 66));
        lblTituloDevoluciones.setFont(new java.awt.Font("Microsoft JhengHei", 3, 18)); // NOI18N
        lblTituloDevoluciones.setForeground(new java.awt.Color(255, 255, 255));
        lblTituloDevoluciones.setText("    GESTIÓN DE DEVOLUCIONES");
        lblTituloDevoluciones.setOpaque(true);
        panelDevolucionesCaja.add(lblTituloDevoluciones, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 980, 50));

        panelBuscarVentaDevolucion.setBackground(new java.awt.Color(255, 255, 255));
        panelBuscarVentaDevolucion.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(new java.awt.Color(13, 48, 66), new java.awt.Color(13, 48, 66)), "Buscar venta", javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Microsoft JhengHei", 0, 18), new java.awt.Color(13, 48, 66))); // NOI18N
        panelBuscarVentaDevolucion.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        txtBoletaDevolucion.setFont(new java.awt.Font("Microsoft JhengHei", 1, 18)); // NOI18N
        txtBoletaDevolucion.setForeground(new java.awt.Color(11, 61, 86));
        txtBoletaDevolucion.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtBoletaDevolucion.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(), "Nro. de Boleta: ", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Microsoft JhengHei", 0, 14), new java.awt.Color(51, 51, 51))); // NOI18N
        panelBuscarVentaDevolucion.add(txtBoletaDevolucion, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 30, 340, 50));

        btnBuscarVentaDevolucion.setBackground(new java.awt.Color(158, 192, 202));
        btnBuscarVentaDevolucion.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btnBuscarVentaDevolucion.setForeground(new java.awt.Color(51, 51, 51));
        btnBuscarVentaDevolucion.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/buscar.png"))); // NOI18N
        btnBuscarVentaDevolucion.setText("Buscar");
        btnBuscarVentaDevolucion.setBorderPainted(false);
        btnBuscarVentaDevolucion.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        panelBuscarVentaDevolucion.add(btnBuscarVentaDevolucion, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 90, 160, 40));

        btnLimpiarDevolucion.setBackground(new java.awt.Color(153, 153, 153));
        btnLimpiarDevolucion.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btnLimpiarDevolucion.setForeground(new java.awt.Color(255, 255, 255));
        btnLimpiarDevolucion.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/rehacer_1.png"))); // NOI18N
        btnLimpiarDevolucion.setText("Rehacer");
        btnLimpiarDevolucion.setBorderPainted(false);
        btnLimpiarDevolucion.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        panelBuscarVentaDevolucion.add(btnLimpiarDevolucion, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 90, 160, 40));

        lblClienteDevolucion.setFont(new java.awt.Font("Microsoft JhengHei", 1, 16)); // NOI18N
        lblClienteDevolucion.setForeground(new java.awt.Color(11, 61, 86));
        lblClienteDevolucion.setText("Cliente: —");
        panelBuscarVentaDevolucion.add(lblClienteDevolucion, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 40, 340, 25));

        lblFechaVentaDevolucion.setFont(new java.awt.Font("Microsoft JhengHei", 1, 16)); // NOI18N
        lblFechaVentaDevolucion.setForeground(new java.awt.Color(11, 61, 86));
        lblFechaVentaDevolucion.setHorizontalAlignment(javax.swing.SwingConstants.TRAILING);
        lblFechaVentaDevolucion.setText("Fecha: —");
        panelBuscarVentaDevolucion.add(lblFechaVentaDevolucion, new org.netbeans.lib.awtextra.AbsoluteConstraints(770, 40, 160, 25));

        lblEstadoVentaDevolucion.setFont(new java.awt.Font("Microsoft JhengHei", 1, 16)); // NOI18N
        lblEstadoVentaDevolucion.setForeground(new java.awt.Color(11, 61, 86));
        lblEstadoVentaDevolucion.setText("Estado: —");
        panelBuscarVentaDevolucion.add(lblEstadoVentaDevolucion, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 120, 220, 25));

        lblTotalVentaDevolucion.setFont(new java.awt.Font("Microsoft JhengHei", 1, 16)); // NOI18N
        lblTotalVentaDevolucion.setForeground(new java.awt.Color(11, 61, 86));
        lblTotalVentaDevolucion.setHorizontalAlignment(javax.swing.SwingConstants.TRAILING);
        lblTotalVentaDevolucion.setText("Total de venta: —");
        panelBuscarVentaDevolucion.add(lblTotalVentaDevolucion, new org.netbeans.lib.awtextra.AbsoluteConstraints(640, 120, 290, 25));

        lblModalidadVentaDevolucion.setFont(new java.awt.Font("Microsoft JhengHei", 1, 16)); // NOI18N
        lblModalidadVentaDevolucion.setForeground(new java.awt.Color(11, 61, 86));
        lblModalidadVentaDevolucion.setText("Modalidad: —");
        panelBuscarVentaDevolucion.add(lblModalidadVentaDevolucion, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 80, 510, 25));

        panelDevolucionesCaja.add(panelBuscarVentaDevolucion, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 60, 940, 160));

        panelProductosDevolucion.setBackground(new java.awt.Color(255, 255, 255));
        panelProductosDevolucion.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(new java.awt.Color(13, 48, 66), new java.awt.Color(13, 48, 66)), "Productos de la venta", javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Microsoft JhengHei", 0, 18), new java.awt.Color(13, 48, 66))); // NOI18N
        panelProductosDevolucion.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tablaProductosDevolucion.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        tablaProductosDevolucion.setForeground(new java.awt.Color(51, 51, 51));
        tablaProductosDevolucion.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Código", "Producto", "Comprado", "Devuelto", "Disponible", "A devolver", "Importe"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Object.class, java.lang.Object.class, java.lang.Integer.class, java.lang.Integer.class, java.lang.Integer.class, java.lang.Integer.class, java.lang.Object.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, true, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tablaProductosDevolucion.setRowHeight(30);
        scrollProductosDevolucion.setViewportView(tablaProductosDevolucion);

        panelProductosDevolucion.add(scrollProductosDevolucion, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 35, 910, 175));

        panelDevolucionesCaja.add(panelProductosDevolucion, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 230, 940, 225));

        panelDetalleDevolucion.setBackground(new java.awt.Color(255, 255, 255));
        panelDetalleDevolucion.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(new java.awt.Color(13, 48, 66), new java.awt.Color(13, 48, 66)), "Detalle de devolución", javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Microsoft JhengHei", 0, 18), new java.awt.Color(13, 48, 66))); // NOI18N
        panelDetalleDevolucion.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        txtMotivoDevolucion.setColumns(20);
        txtMotivoDevolucion.setFont(new java.awt.Font("Microsoft JhengHei", 0, 16)); // NOI18N
        txtMotivoDevolucion.setForeground(new java.awt.Color(11, 61, 86));
        txtMotivoDevolucion.setLineWrap(true);
        txtMotivoDevolucion.setRows(5);
        txtMotivoDevolucion.setWrapStyleWord(true);
        txtMotivoDevolucion.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(), "Motivo (opcional): ", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Microsoft JhengHei", 0, 14), new java.awt.Color(51, 51, 51))); // NOI18N
        scrollMotivoDevolucion.setViewportView(txtMotivoDevolucion);

        panelDetalleDevolucion.add(scrollMotivoDevolucion, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 30, 410, 60));

        txtCantidadDevolucion.setFont(new java.awt.Font("Microsoft JhengHei", 1, 18)); // NOI18N
        txtCantidadDevolucion.setForeground(new java.awt.Color(11, 61, 86));
        txtCantidadDevolucion.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtCantidadDevolucion.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(), "Cantidad a devolver: ", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Microsoft JhengHei", 0, 14), new java.awt.Color(51, 51, 51))); // NOI18N
        panelDetalleDevolucion.add(txtCantidadDevolucion, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 30, 180, 60));

        lblTituloImporteDevolucion.setFont(new java.awt.Font("Microsoft JhengHei", 0, 14)); // NOI18N
        lblTituloImporteDevolucion.setForeground(new java.awt.Color(51, 51, 51));
        lblTituloImporteDevolucion.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTituloImporteDevolucion.setText("Total a devolver:");
        panelDetalleDevolucion.add(lblTituloImporteDevolucion, new org.netbeans.lib.awtextra.AbsoluteConstraints(640, 20, 290, 20));

        lblImporteTotalDevolucion.setFont(new java.awt.Font("Microsoft JhengHei", 1, 28)); // NOI18N
        lblImporteTotalDevolucion.setForeground(new java.awt.Color(11, 61, 86));
        lblImporteTotalDevolucion.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblImporteTotalDevolucion.setText("$ 0,00");
        panelDetalleDevolucion.add(lblImporteTotalDevolucion, new org.netbeans.lib.awtextra.AbsoluteConstraints(640, 40, 290, 50));

        panelDevolucionesCaja.add(panelDetalleDevolucion, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 460, 940, 110));

        btnRealizarVale.setBackground(new java.awt.Color(92, 115, 209));
        btnRealizarVale.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btnRealizarVale.setForeground(new java.awt.Color(255, 255, 255));
        btnRealizarVale.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/documento.png"))); // NOI18N
        btnRealizarVale.setText("Realizar vale");
        btnRealizarVale.setBorderPainted(false);
        btnRealizarVale.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnRealizarVale.setEnabled(false);
        panelDevolucionesCaja.add(btnRealizarVale, new org.netbeans.lib.awtextra.AbsoluteConstraints(340, 585, 200, 40));

        btnDevolverDinero.setBackground(new java.awt.Color(33, 112, 69));
        btnDevolverDinero.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btnDevolverDinero.setForeground(new java.awt.Color(255, 255, 255));
        btnDevolverDinero.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/tick.png"))); // NOI18N
        btnDevolverDinero.setText("Devolver dinero");
        btnDevolverDinero.setBorderPainted(false);
        btnDevolverDinero.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnDevolverDinero.setEnabled(false);
        panelDevolucionesCaja.add(btnDevolverDinero, new org.netbeans.lib.awtextra.AbsoluteConstraints(550, 585, 200, 40));

        btnHistorialDevoluciones.setBackground(new java.awt.Color(204, 204, 204));
        btnHistorialDevoluciones.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btnHistorialDevoluciones.setForeground(new java.awt.Color(51, 51, 51));
        btnHistorialDevoluciones.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/buscar.png"))); // NOI18N
        btnHistorialDevoluciones.setText("Ver historial");
        btnHistorialDevoluciones.setBorderPainted(false);
        btnHistorialDevoluciones.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        panelDevolucionesCaja.add(btnHistorialDevoluciones, new org.netbeans.lib.awtextra.AbsoluteConstraints(760, 585, 200, 40));

        btnLimpiarDevolucion1.setBackground(new java.awt.Color(122, 32, 32));
        btnLimpiarDevolucion1.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btnLimpiarDevolucion1.setForeground(new java.awt.Color(255, 255, 255));
        btnLimpiarDevolucion1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/btn-eliminar.png"))); // NOI18N
        btnLimpiarDevolucion1.setText("Volver");
        btnLimpiarDevolucion1.setBorderPainted(false);
        btnLimpiarDevolucion1.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnLimpiarDevolucion1.addActionListener(this::btnLimpiarDevolucion1ActionPerformed);
        panelDevolucionesCaja.add(btnLimpiarDevolucion1, new org.netbeans.lib.awtextra.AbsoluteConstraints(23, 585, 200, 40));

        panelContenidoInicioCaja.add(panelDevolucionesCaja, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 980, 640));

        panelTransferenciasCaja.setBackground(new java.awt.Color(255, 255, 255));
        panelTransferenciasCaja.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTituloTransferenciasCaja.setText("    GESTIÓN DE TRANSFERENCIAS");
        lblTituloTransferenciasCaja.setBackground(new java.awt.Color(13, 48, 66));
        lblTituloTransferenciasCaja.setForeground(new java.awt.Color(255, 255, 255));
        lblTituloTransferenciasCaja.setFont(new java.awt.Font("Microsoft JhengHei", 3, 18)); // NOI18N
        lblTituloTransferenciasCaja.setOpaque(true);
        panelTransferenciasCaja.add(lblTituloTransferenciasCaja, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 980, 50));

        panelRegistrarTransferencia.setBackground(new java.awt.Color(255, 255, 255));
        panelRegistrarTransferencia.setBorder(javax.swing.BorderFactory.createEtchedBorder(java.awt.Color.gray, java.awt.Color.gray));
        panelRegistrarTransferencia.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblRegistrarTransferencia.setText("Registrar transferencia");
        lblRegistrarTransferencia.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblRegistrarTransferencia.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelRegistrarTransferencia.add(lblRegistrarTransferencia, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 8, 440, 28));

        lblTipoTransferencia.setText("Tipo:");
        lblTipoTransferencia.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        panelRegistrarTransferencia.add(lblTipoTransferencia, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 40, 205, 20));

        cbTipoTransferencia.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Ingreso", "Egreso" }));
        cbTipoTransferencia.setFont(new java.awt.Font("Microsoft JhengHei", 1, 16)); // NOI18N
        cbTipoTransferencia.setForeground(new java.awt.Color(11, 61, 86));
        panelRegistrarTransferencia.add(cbTipoTransferencia, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 62, 205, 36));

        lblMontoTransferencia.setText("Monto ($):");
        lblMontoTransferencia.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        panelRegistrarTransferencia.add(lblMontoTransferencia, new org.netbeans.lib.awtextra.AbsoluteConstraints(235, 40, 210, 20));

        txtMontoTransferencia.setFont(new java.awt.Font("Microsoft JhengHei", 1, 16)); // NOI18N
        txtMontoTransferencia.setForeground(new java.awt.Color(11, 61, 86));
        panelRegistrarTransferencia.add(txtMontoTransferencia, new org.netbeans.lib.awtextra.AbsoluteConstraints(235, 62, 210, 36));

        lblMotivoTransferencia.setText("Motivo:");
        lblMotivoTransferencia.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        panelRegistrarTransferencia.add(lblMotivoTransferencia, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 102, 430, 20));

        txtMotivoTransferencia.setColumns(20);
        txtMotivoTransferencia.setLineWrap(true);
        txtMotivoTransferencia.setRows(5);
        txtMotivoTransferencia.setWrapStyleWord(true);
        txtMotivoTransferencia.setFont(new java.awt.Font("Microsoft JhengHei", 0, 15)); // NOI18N
        txtMotivoTransferencia.setForeground(new java.awt.Color(11, 61, 86));
        scrollMotivoTransferencia.setViewportView(txtMotivoTransferencia);

        panelRegistrarTransferencia.add(scrollMotivoTransferencia, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 124, 430, 56));

        lblReferenciaTransferencia.setText("Referencia bancaria (opcional):");
        lblReferenciaTransferencia.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        panelRegistrarTransferencia.add(lblReferenciaTransferencia, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 184, 430, 20));

        txtReferenciaTransferencia.setFont(new java.awt.Font("Microsoft JhengHei", 1, 16)); // NOI18N
        txtReferenciaTransferencia.setForeground(new java.awt.Color(11, 61, 86));
        panelRegistrarTransferencia.add(txtReferenciaTransferencia, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 206, 430, 36));

        btnRegistrarTransferencia.setBackground(new java.awt.Color(33, 112, 69));
        btnRegistrarTransferencia.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btnRegistrarTransferencia.setForeground(new java.awt.Color(255, 255, 255));
        btnRegistrarTransferencia.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/tick.png"))); // NOI18N
        btnRegistrarTransferencia.setText("Registrar transferencia");
        btnRegistrarTransferencia.setBorderPainted(false);
        btnRegistrarTransferencia.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        panelRegistrarTransferencia.add(btnRegistrarTransferencia, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 256, 430, 40));

        panelTransferenciasCaja.add(panelRegistrarTransferencia, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 60, 460, 310));

        panelFiltrosTransferencias.setBackground(new java.awt.Color(255, 255, 255));
        panelFiltrosTransferencias.setBorder(javax.swing.BorderFactory.createEtchedBorder(java.awt.Color.gray, java.awt.Color.gray));
        panelFiltrosTransferencias.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblFiltrosTransferencias.setText("Filtrar transferencias");
        lblFiltrosTransferencias.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblFiltrosTransferencias.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelFiltrosTransferencias.add(lblFiltrosTransferencias, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 8, 440, 28));

        lblDesdeTransferencias.setText("Desde:");
        lblDesdeTransferencias.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        panelFiltrosTransferencias.add(lblDesdeTransferencias, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 40, 135, 20));

        txtDesdeTransferencias.setDateFormatString("dd/MM/yyyy");
        panelFiltrosTransferencias.add(txtDesdeTransferencias, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 62, 135, 36));

        lblHastaTransferencias.setText("Hasta:");
        lblHastaTransferencias.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        panelFiltrosTransferencias.add(lblHastaTransferencias, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 40, 135, 20));

        txtHastaTransferencias.setDateFormatString("dd/MM/yyyy");
        panelFiltrosTransferencias.add(txtHastaTransferencias, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 62, 135, 36));

        lblTipoFiltroTransferencias.setText("Tipo:");
        lblTipoFiltroTransferencias.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        panelFiltrosTransferencias.add(lblTipoFiltroTransferencias, new org.netbeans.lib.awtextra.AbsoluteConstraints(305, 40, 140, 20));

        cbTipoFiltroTransferencias.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Todos", "Ingreso", "Egreso" }));
        cbTipoFiltroTransferencias.setFont(new java.awt.Font("Microsoft JhengHei", 1, 16)); // NOI18N
        cbTipoFiltroTransferencias.setForeground(new java.awt.Color(11, 61, 86));
        panelFiltrosTransferencias.add(cbTipoFiltroTransferencias, new org.netbeans.lib.awtextra.AbsoluteConstraints(305, 62, 140, 36));

        btnBuscarTransferencias.setBackground(new java.awt.Color(158, 192, 202));
        btnBuscarTransferencias.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btnBuscarTransferencias.setForeground(new java.awt.Color(51, 51, 51));
        btnBuscarTransferencias.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/buscar.png"))); // NOI18N
        btnBuscarTransferencias.setText("Buscar");
        btnBuscarTransferencias.setBorderPainted(false);
        btnBuscarTransferencias.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        panelFiltrosTransferencias.add(btnBuscarTransferencias, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 115, 210, 40));

        btnLimpiarFiltrosTransferencias.setBackground(new java.awt.Color(153, 153, 153));
        btnLimpiarFiltrosTransferencias.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btnLimpiarFiltrosTransferencias.setForeground(new java.awt.Color(255, 255, 255));
        btnLimpiarFiltrosTransferencias.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/rehacer_1.png"))); // NOI18N
        btnLimpiarFiltrosTransferencias.setText("Rehacer");
        btnLimpiarFiltrosTransferencias.setBorderPainted(false);
        btnLimpiarFiltrosTransferencias.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        panelFiltrosTransferencias.add(btnLimpiarFiltrosTransferencias, new org.netbeans.lib.awtextra.AbsoluteConstraints(235, 115, 210, 40));

        panelTransferenciasCaja.add(panelFiltrosTransferencias, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 60, 460, 175));

        panelResumenTransferencias.setBackground(new java.awt.Color(255, 255, 255));
        panelResumenTransferencias.setBorder(javax.swing.BorderFactory.createEtchedBorder(java.awt.Color.gray, java.awt.Color.gray));
        panelResumenTransferencias.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblResumenTransferencias.setText("Resumen del período");
        lblResumenTransferencias.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblResumenTransferencias.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelResumenTransferencias.add(lblResumenTransferencias, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 8, 440, 28));

        lblTotalIngresosTransferencias.setText("Total ingresos:");
        lblTotalIngresosTransferencias.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        panelResumenTransferencias.add(lblTotalIngresosTransferencias, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 42, 220, 24));

        lblValorIngresosTransferencias.setForeground(new java.awt.Color(38, 128, 68));
        lblValorIngresosTransferencias.setText("$ 0,00");
        lblValorIngresosTransferencias.setFont(new java.awt.Font("Microsoft JhengHei", 1, 16)); // NOI18N
        lblValorIngresosTransferencias.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        panelResumenTransferencias.add(lblValorIngresosTransferencias, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 42, 200, 24));

        lblTotalEgresosTransferencias.setText("Total egresos:");
        lblTotalEgresosTransferencias.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        panelResumenTransferencias.add(lblTotalEgresosTransferencias, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 68, 220, 24));

        lblValorEgresosTransferencias.setForeground(new java.awt.Color(185, 54, 54));
        lblValorEgresosTransferencias.setText("$ 0,00");
        lblValorEgresosTransferencias.setFont(new java.awt.Font("Microsoft JhengHei", 1, 16)); // NOI18N
        lblValorEgresosTransferencias.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        panelResumenTransferencias.add(lblValorEgresosTransferencias, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 68, 200, 24));

        lblBalanceNetoTransferencias.setText("Balance neto:");
        lblBalanceNetoTransferencias.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        panelResumenTransferencias.add(lblBalanceNetoTransferencias, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 94, 220, 24));

        lblValorBalanceTransferencias.setText("$ 0,00");
        lblValorBalanceTransferencias.setFont(new java.awt.Font("Microsoft JhengHei", 1, 16)); // NOI18N
        lblValorBalanceTransferencias.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        panelResumenTransferencias.add(lblValorBalanceTransferencias, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 94, 200, 24));

        panelTransferenciasCaja.add(panelResumenTransferencias, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 245, 460, 125));

        lblHistorialTransferencias.setText("Historial de transferencias");
        lblHistorialTransferencias.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        panelTransferenciasCaja.add(lblHistorialTransferencias, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 378, 450, 28));

        tablaTransferencias.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Comprobante", "Fecha/Hora", "Tipo", "Monto", "Motivo", "Estado"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tablaTransferencias.setFillsViewportHeight(true);
        tablaTransferencias.setRowHeight(25);
        tablaTransferencias.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tablaTransferencias.setShowHorizontalLines(true);
        scrollHistorialTransferencias.setViewportView(tablaTransferencias);

        panelTransferenciasCaja.add(scrollHistorialTransferencias, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 410, 940, 168));

        btnEditarTransferencia.setBackground(new java.awt.Color(92, 115, 209));
        btnEditarTransferencia.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        btnEditarTransferencia.setForeground(new java.awt.Color(255, 255, 255));
        btnEditarTransferencia.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/btn-modificar.png"))); // NOI18N
        btnEditarTransferencia.setText("Editar");
        btnEditarTransferencia.setBorderPainted(false);
        btnEditarTransferencia.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnEditarTransferencia.setEnabled(false);
        panelTransferenciasCaja.add(btnEditarTransferencia, new org.netbeans.lib.awtextra.AbsoluteConstraints(350, 590, 160, 40));

        btnCerrarTransferencia.setBackground(new java.awt.Color(122, 32, 32));
        btnCerrarTransferencia.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        btnCerrarTransferencia.setForeground(new java.awt.Color(255, 255, 255));
        btnCerrarTransferencia.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/btn-eliminar.png"))); // NOI18N
        btnCerrarTransferencia.setText("Cerrar transferencia");
        btnCerrarTransferencia.setBorderPainted(false);
        btnCerrarTransferencia.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnCerrarTransferencia.setEnabled(false);
        btnCerrarTransferencia.addActionListener(this::btnCerrarTransferenciaActionPerformed);
        panelTransferenciasCaja.add(btnCerrarTransferencia, new org.netbeans.lib.awtextra.AbsoluteConstraints(520, 590, 230, 40));

        btnEmitirInformeTransferencias.setBackground(new java.awt.Color(20, 52, 83));
        btnEmitirInformeTransferencias.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        btnEmitirInformeTransferencias.setForeground(new java.awt.Color(255, 255, 255));
        btnEmitirInformeTransferencias.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/descargar.png"))); // NOI18N
        btnEmitirInformeTransferencias.setText("Emitir informe");
        btnEmitirInformeTransferencias.setBorderPainted(false);
        btnEmitirInformeTransferencias.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnEmitirInformeTransferencias.setEnabled(false);
        panelTransferenciasCaja.add(btnEmitirInformeTransferencias, new org.netbeans.lib.awtextra.AbsoluteConstraints(760, 590, 200, 40));

        btnVolverAMovimientosT.setBackground(new java.awt.Color(122, 32, 32));
        btnVolverAMovimientosT.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        btnVolverAMovimientosT.setForeground(new java.awt.Color(255, 255, 255));
        btnVolverAMovimientosT.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/btn-eliminar.png"))); // NOI18N
        btnVolverAMovimientosT.setText("Volver");
        btnVolverAMovimientosT.setBorderPainted(false);
        btnVolverAMovimientosT.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnVolverAMovimientosT.addActionListener(this::btnVolverAMovimientosTActionPerformed);
        panelTransferenciasCaja.add(btnVolverAMovimientosT, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 590, 160, 40));

        panelContenidoInicioCaja.add(panelTransferenciasCaja, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 980, 640));

        panelMovimientoCaja.setBackground(new java.awt.Color(255, 255, 255));
        panelMovimientoCaja.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTituloMovimientoCaja.setBackground(new java.awt.Color(13, 48, 66));
        lblTituloMovimientoCaja.setFont(new java.awt.Font("Microsoft JhengHei", 3, 18)); // NOI18N
        lblTituloMovimientoCaja.setForeground(new java.awt.Color(255, 255, 255));
        lblTituloMovimientoCaja.setText("     GESTIONAR MOVIMIENTOS");
        lblTituloMovimientoCaja.setToolTipText("");
        lblTituloMovimientoCaja.setOpaque(true);
        panelMovimientoCaja.add(lblTituloMovimientoCaja, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 980, 50));

        btnIrDevolucionCaja.setBackground(new java.awt.Color(38, 80, 129));
        btnIrDevolucionCaja.setFont(new java.awt.Font("Microsoft JhengHei Light", 1, 18)); // NOI18N
        btnIrDevolucionCaja.setForeground(new java.awt.Color(255, 255, 255));
        btnIrDevolucionCaja.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/devolucion-de-producto.png"))); // NOI18N
        btnIrDevolucionCaja.setText("Realizar una devolución");
        btnIrDevolucionCaja.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnIrDevolucionCaja.setFocusPainted(false);
        panelMovimientoCaja.add(btnIrDevolucionCaja, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 70, 440, 90));

        btnIrTransferenciaCaja.setBackground(new java.awt.Color(33, 112, 105));
        btnIrTransferenciaCaja.setFont(new java.awt.Font("Microsoft JhengHei", 1, 18)); // NOI18N
        btnIrTransferenciaCaja.setForeground(new java.awt.Color(255, 255, 255));
        btnIrTransferenciaCaja.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/transferencia-bancaria.png"))); // NOI18N
        btnIrTransferenciaCaja.setText(" Registrar una transferencia");
        btnIrTransferenciaCaja.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnIrTransferenciaCaja.setFocusPainted(false);
        panelMovimientoCaja.add(btnIrTransferenciaCaja, new org.netbeans.lib.awtextra.AbsoluteConstraints(490, 70, 440, 90));

        panelGestionIngresos.setBackground(new java.awt.Color(255, 255, 255));
        panelGestionIngresos.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEtchedBorder(), "Registrar ingresos o egresos", javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Microsoft JhengHei", 0, 18), new java.awt.Color(51, 51, 51))); // NOI18N
        panelGestionIngresos.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        cbTipoMovimientoCaja.setFont(new java.awt.Font("Microsoft JhengHei", 0, 18)); // NOI18N
        cbTipoMovimientoCaja.setForeground(new java.awt.Color(0, 0, 51));
        cbTipoMovimientoCaja.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Ingreso", "Egreso" }));
        panelGestionIngresos.add(cbTipoMovimientoCaja, new org.netbeans.lib.awtextra.AbsoluteConstraints(24, 68, 197, 50));

        lblTipoMovimientoCaja.setFont(new java.awt.Font("Microsoft JhengHei", 0, 14)); // NOI18N
        lblTipoMovimientoCaja.setForeground(new java.awt.Color(51, 51, 51));
        lblTipoMovimientoCaja.setText("Tipo de movimiento:");
        panelGestionIngresos.add(lblTipoMovimientoCaja, new org.netbeans.lib.awtextra.AbsoluteConstraints(24, 37, 197, 25));

        lblMontoMovimientoCaja.setFont(new java.awt.Font("Microsoft JhengHei", 0, 14)); // NOI18N
        lblMontoMovimientoCaja.setForeground(new java.awt.Color(51, 51, 51));
        lblMontoMovimientoCaja.setText("Monto:");
        panelGestionIngresos.add(lblMontoMovimientoCaja, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 37, 200, 25));

        txtMontoMovimientoCaja.setFont(new java.awt.Font("Microsoft JhengHei", 0, 14)); // NOI18N
        txtMontoMovimientoCaja.setForeground(new java.awt.Color(0, 0, 51));
        txtMontoMovimientoCaja.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        panelGestionIngresos.add(txtMontoMovimientoCaja, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 68, 200, 50));

        scrollMotivoMovimientoCaja.setBackground(new java.awt.Color(255, 255, 255));

        jTextArea1.setColumns(20);
        jTextArea1.setFont(new java.awt.Font("Microsoft JhengHei", 0, 18)); // NOI18N
        jTextArea1.setForeground(new java.awt.Color(0, 0, 51));
        jTextArea1.setRows(5);
        scrollMotivoMovimientoCaja.setViewportView(jTextArea1);

        panelGestionIngresos.add(scrollMotivoMovimientoCaja, new org.netbeans.lib.awtextra.AbsoluteConstraints(486, 68, 378, 50));

        lblMotivoMovimientoCaja.setFont(new java.awt.Font("Microsoft JhengHei", 0, 14)); // NOI18N
        lblMotivoMovimientoCaja.setForeground(new java.awt.Color(51, 51, 51));
        lblMotivoMovimientoCaja.setText("Motivo:");
        panelGestionIngresos.add(lblMotivoMovimientoCaja, new org.netbeans.lib.awtextra.AbsoluteConstraints(486, 37, 378, 25));

        btnRegistrarMovimientoCaja.setBackground(new java.awt.Color(33, 112, 69));
        btnRegistrarMovimientoCaja.setFont(new java.awt.Font("Microsoft JhengHei", 0, 14)); // NOI18N
        btnRegistrarMovimientoCaja.setForeground(new java.awt.Color(255, 255, 255));
        btnRegistrarMovimientoCaja.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/btn-agregar.png"))); // NOI18N
        btnRegistrarMovimientoCaja.setText("Registrar ");
        btnRegistrarMovimientoCaja.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnRegistrarMovimientoCaja.setFocusPainted(false);
        panelGestionIngresos.add(btnRegistrarMovimientoCaja, new org.netbeans.lib.awtextra.AbsoluteConstraints(714, 126, 150, 40));

        panelMovimientoCaja.add(panelGestionIngresos, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 170, 890, 184));

        panelHistorialMovimientosM.setBackground(new java.awt.Color(13, 48, 66));
        panelHistorialMovimientosM.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblHistorialMov.setBackground(new java.awt.Color(13, 48, 66));
        lblHistorialMov.setFont(new java.awt.Font("Microsoft JhengHei", 1, 14)); // NOI18N
        lblHistorialMov.setForeground(new java.awt.Color(255, 255, 255));
        lblHistorialMov.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblHistorialMov.setText("Historial de Movimientos");
        lblHistorialMov.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(255, 255, 255)));
        lblHistorialMov.setOpaque(true);
        panelHistorialMovimientosM.add(lblHistorialMov, new org.netbeans.lib.awtextra.AbsoluteConstraints(12, 0, 866, 31));

        tablaHistMovM.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Fecha", "Tipo", "Motivo", "Importe"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane8.setViewportView(tablaHistMovM);

        panelHistorialMovimientosM.add(jScrollPane8, new org.netbeans.lib.awtextra.AbsoluteConstraints(12, 45, 866, 200));

        panelMovimientoCaja.add(panelHistorialMovimientosM, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 360, 890, 260));

        panelContenidoInicioCaja.add(panelMovimientoCaja, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 980, 640));

        panelInicioCaja.add(panelContenidoInicioCaja, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 50, 980, 638));

        cajaPanel.add(panelInicioCaja, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 50, 980, 690));

        getContentPane().add(cajaPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 980, 740));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    //Se muestran los paneles que estan en TRUE, los demas poner en FALSE para no mezclar
    private void iniciarPaneles() {
        ocultarProveedores();
        ventasPanel.setVisible(false);
        ListaPanel.setVisible(false);
        administracionPanel.setVisible(false);
        metodoPago.setVisible(false);
        PagosPanel.setVisible(false);
        CCPagosPanel.setVisible(false);
        PanelCalculo.setVisible(false);
        productosPanel.setVisible(false);
        cajaPanel.setVisible(false);

        clickLogoAMP();
    }

    private void inicializarPaneles() {
        instalarGestion(PanelOfertas, new GestionOfertas());
        instalarGestion(PanelPromociones, new GestionPromociones());
        configurarListasOfertas();
    }

    private void configurarListasOfertas() {
        javax.swing.JLabel titulo = new javax.swing.JLabel("     OFERTAS Y PROMOCIONES");
        titulo.setOpaque(true);
        titulo.setBackground(new Color(13, 48, 66));
        titulo.setForeground(Color.WHITE);
        titulo.setFont(lblTituloMovimientoCaja.getFont());
        titulo.setPreferredSize(new java.awt.Dimension(10, 50));
        estiloSelectorListas(btnAOfertas, "  Ofertas por porcentaje", "/img/oferta-icon.png");
        estiloSelectorListas(btnAPromociones, "  Promociones (combos)", "/img/promocion-icon.png");
        javax.swing.JPanel selector = new javax.swing.JPanel(new java.awt.GridLayout(1, 2, 10, 0));
        selector.setBackground(Color.WHITE);
        selector.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 20, 12, 20));
        selector.add(btnAOfertas);
        selector.add(btnAPromociones);
        selector.setPreferredSize(new java.awt.Dimension(10, 90));
        javax.swing.JPanel arriba = new javax.swing.JPanel(new java.awt.BorderLayout());
        arriba.setBackground(Color.WHITE);
        arriba.add(titulo, java.awt.BorderLayout.NORTH);
        arriba.add(selector, java.awt.BorderLayout.CENTER);
        javax.swing.JPanel contenido = new javax.swing.JPanel(new java.awt.LayoutManager() {
            @Override
            public void addLayoutComponent(String nombre, java.awt.Component c) {
            }

            @Override
            public void removeLayoutComponent(java.awt.Component c) {
            }

            @Override
            public java.awt.Dimension preferredLayoutSize(java.awt.Container padre) {
                return new java.awt.Dimension(10, 10);
            }

            @Override
            public java.awt.Dimension minimumLayoutSize(java.awt.Container padre) {
                return new java.awt.Dimension(10, 10);
            }

            @Override
            public void layoutContainer(java.awt.Container padre) {
                java.awt.Insets in = padre.getInsets();
                for (java.awt.Component c : padre.getComponents()) {
                    c.setBounds(in.left, in.top, padre.getWidth() - in.left - in.right,
                            padre.getHeight() - in.top - in.bottom);
                }
            }
        });
        contenido.setBackground(Color.WHITE);
        contenido.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 14, 12, 14));
        contenido.add(PanelOfertas);
        contenido.add(PanelPromociones);
        ListasPPanel.removeAll();
        ListasPPanel.setLayout(new java.awt.BorderLayout());
        ListasPPanel.add(arriba, java.awt.BorderLayout.NORTH);
        ListasPPanel.add(contenido, java.awt.BorderLayout.CENTER);
        seleccionarListas(true);
    }

    private static void estiloSelectorListas(javax.swing.JButton boton, String texto, String icono) {
        boton.setText(texto);
        boton.setIcon(UIOfertas.icono(icono, 30));
        boton.setFont(new java.awt.Font("Microsoft JhengHei", java.awt.Font.BOLD, 18));
        boton.setFocusPainted(false);
        boton.setBorderPainted(true);
        boton.setContentAreaFilled(true);
        boton.setOpaque(true);
        boton.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
    }

    private void seleccionarListas(boolean ofertas) {
        pintarSelectorListas(btnAOfertas, ofertas, new Color(38, 80, 129));
        pintarSelectorListas(btnAPromociones, !ofertas, new Color(33, 112, 105));
        PanelOfertas.setVisible(ofertas);
        PanelPromociones.setVisible(!ofertas);
    }

    private static void pintarSelectorListas(javax.swing.JButton boton, boolean activo, Color color) {
        Color apagado = new Color((color.getRed() + 2 * 168) / 3, (color.getGreen() + 2 * 176) / 3, (color.getBlue() + 2 * 186) / 3);
        boton.setBackground(activo ? color : apagado);
        boton.setForeground(Color.WHITE);
        boton.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 5, 0, activo ? color.darker() : apagado));
    }

    private static void instalarGestion(javax.swing.JPanel destino, javax.swing.JComponent contenido) {
        destino.removeAll();
        destino.setLayout(new java.awt.BorderLayout());
        destino.add(contenido, java.awt.BorderLayout.CENTER);
        destino.revalidate();
        destino.repaint();
    }

    //ADMINISTRACION - REGISTRO CUENTA CORRIENTE

    private void btnAEmpresaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAEmpresaActionPerformed
        btnAEmpresa.setBackground(new Color(2, 33, 55));
        btnAPersona.setBackground(new Color(153, 153, 153));
        opc = false;

    }//GEN-LAST:event_btnAEmpresaActionPerformed

    private void btnAPersonaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAPersonaActionPerformed
        btnAPersona.setBackground(new Color(2, 33, 55));
        btnAEmpresa.setBackground(new Color(153, 153, 153));
        opc = true;

    }//GEN-LAST:event_btnAPersonaActionPerformed

    public void cargarTabla() {
        clientesListaCC = null;
        DefaultTableModel modelo = new DefaultTableModel();

        modelo.addColumn("Razón Social");
        modelo.addColumn("Teléfono");
        modelo.addColumn("CUIT/CUIL");
        modelo.addColumn("Domicilio");
        modelo.addColumn("Mail");
        modelo.addColumn("Tipo de Persona");

        NCliente nc = new NCliente();

        for (Cliente c : nc.listar()) {

            if ("Cuenta Corriente".equals(c.getTipoCliente())) {
                modelo.addRow(new Object[]{
                    c.getRazonSocial(),
                    c.getTelefono(),
                    c.getCuit(),
                    c.getDomicilio(),
                    c.getMail(),
                    c.getTipoPersona()
                });
            }
        }

        tablaListaCC.setModel(modelo);
        formateartablaListaCC();
    }

    private boolean verificarCampos() {
        if (txtRS.getText() == null || txtRS.getText().trim().equals("")
                || txtTel.getText() == null || txtTel.getText().trim().equals("")
                || txtCuit.getText() == null || txtCuit.getText().trim().equals("")
                || txtDate.getDate() == null
                || txtDom.getText() == null || txtDom.getText().trim().equals("")
                || txtMail.getText() == null || txtMail.getText().trim().equals("")) {
            javax.swing.JOptionPane.showMessageDialog(this, "Todos los campos son obligatorios");
            return false;
        }
        if (!txtTel.getText().matches("\\d+")) {
            javax.swing.JOptionPane.showMessageDialog(this, "El teléfono debe ser numérico");
            return false;
        }
        if (!txtCuit.getText().matches("\\d{11}")) {
            javax.swing.JOptionPane.showMessageDialog(this, "El CUIT debe tener 11 dígitos numéricos");
            return false;
        }
        if (!txtMail.getText().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            javax.swing.JOptionPane.showMessageDialog(this, "Debe ingresar un Mail válido");
            return false;
        }
        if (txtDate.getDate().after(new Date())) {
            javax.swing.JOptionPane.showMessageDialog(this, "La fecha no puede ser futura");
            return false;
        }
        return true;
    }

    private void cargarMetodosPago() {
        try {
            listaMetodosPagoGlobal = nMetodoPago.GetListActivo();

            DefaultComboBoxModel<String> modeloMetodos = new DefaultComboBoxModel<>();
            modeloMetodos.addElement("Seleccione un método...");

            for (Modelos.MetodoPago mp : listaMetodosPagoGlobal) {
                modeloMetodos.addElement(mp.getDescripcion());
            }

            cbMetodosPagos.setModel(modeloMetodos);

        } catch (Exception e) {
            logger.log(java.util.logging.Level.SEVERE, "Error al cargar métodos de pago en el combobox", e);
            JOptionPane.showMessageDialog(this, "Error al cargar los métodos de pago.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    private void btnAContinuarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAContinuarActionPerformed
        try {
            if (verificarCampos()) {
                String razonSocial = txtRS.getText();
                String telefono = txtTel.getText();
                String cuit = txtCuit.getText();
                Date fecha = txtDate.getDate();
                String domicilio = txtDom.getText();
                String mail = txtMail.getText();
                String tipoCliente = "Cuenta Corriente";
                String estado = "Activo";
                String tipoPersona;
                if (!opc) {
                    tipoPersona = "Empresa";
                } else {
                    tipoPersona = "Persona";
                }
                CondIVA cond = (CondIVA) cbCondIva.getSelectedItem();
                int idCondIva = cond.getIdCondIva();

                Cliente cliente = new Cliente(
                        razonSocial,
                        telefono,
                        cuit,
                        fecha,
                        domicilio,
                        mail,
                        tipoCliente,
                        estado,
                        tipoPersona,
                        idCondIva
                );

                NCliente nuevaCuenta = new NCliente();
                nuevaCuenta.create(cliente);
                javax.swing.JOptionPane.showMessageDialog(this, "Registrado con éxito!");
                actual = null;
                cargarTabla();
                txtRS.setText("");
                txtTel.setText("");
                txtDom.setText("");
                txtCuit.setText("");
                txtMail.setText("");
                txtDate.setDate(null);

            }
        } catch (Exception e) {
            javax.swing.JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }//GEN-LAST:event_btnAContinuarActionPerformed

    private void btnABuscarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnABuscarActionPerformed
        actual = null;
        try {
            String cuit = txtCuit.getText().trim();
            NCliente negocio = new NCliente();
            Cliente c = negocio.select(cuit);

            if (c != null) {
                actual = c;
                txtRS.setText(c.getRazonSocial());
                txtTel.setText(c.getTelefono());
                txtCuit.setText(c.getCuit());
                txtDom.setText(c.getDomicilio());
                txtMail.setText(c.getMail());
                String tipoPersona = c.getTipoPersona();
                if ("Persona".equals(tipoPersona)) {
                    btnAPersonaActionPerformed(null);
                } else {
                    btnAEmpresaActionPerformed(null);
                }
                txtDate.setDate(c.getfchaIngreso());
                int idCondIva = c.getIdCondIva();
                for (int i = 0; i < cbCondIva.getItemCount(); i++) {

                    CondIVA cond = cbCondIva.getItemAt(i);

                    if (cond.getIdCondIva() == idCondIva) {
                        cbCondIva.setSelectedIndex(i);
                        break;
                    }
                }

            } else {
                javax.swing.JOptionPane.showMessageDialog(this, "Cliente no encontrado");
            }

        } catch (Exception e) {
            javax.swing.JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }//GEN-LAST:event_btnABuscarActionPerformed

    private void btnAModificarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAModificarActionPerformed
        try {

            if (actual == null) {
                javax.swing.JOptionPane.showMessageDialog(this, "Debe buscar la cuenta por CUIT/CUIL");
                return;
            }

            if (!verificarCampos()) {
                return;
            }

            actual.setRazonSocial(txtRS.getText());
            actual.setTelefono(txtTel.getText());
            actual.setCuit(txtCuit.getText());
            actual.setfchaIngreso(txtDate.getDate());
            actual.setDomicilio(txtDom.getText());
            actual.setMail(txtMail.getText());
            actual.setTipoPersona(opc ? "Persona" : "Empresa");
            CondIVA cond = (CondIVA) cbCondIva.getSelectedItem();
            int idCondIva = cond.getIdCondIva();
            actual.setIdCondIva(idCondIva);

            NCliente negocio = new NCliente();
            negocio.update(actual);

            javax.swing.JOptionPane.showMessageDialog(this, "Cuenta modificada correctamente");
            cargarTabla();

            actual = null;
            txtRS.setText("");
            txtTel.setText("");
            txtDom.setText("");
            txtCuit.setText("");
            txtMail.setText("");
            txtDate.setDate(null);

        } catch (Exception e) {
            javax.swing.JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }//GEN-LAST:event_btnAModificarActionPerformed

    private void btnAListasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAListasActionPerformed
        cargarTabla();
        InicioAdmPanel.setVisible(false);
        PagosPanel.setVisible(false);
        ListaPanel.setVisible(true);
        btnAListas.setBackground(new Color(30, 90, 142));
        btnAClientes.setBackground(new Color(20, 52, 83));
        btnAPagos.setBackground(new Color(20, 52, 83));
        GestionAdmPanel.setVisible(false);
        jScrollPane1.setVisible(true);
        verDetallePanel.setVisible(false);
    }//GEN-LAST:event_btnAListasActionPerformed

    private void btnAClientesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAClientesActionPerformed
        InicioAdmPanel.setVisible(false);
        ListaPanel.setVisible(false);
        verDetallePanel.setVisible(false);
        PagosPanel.setVisible(false);
        btnAListas.setBackground(new Color(20, 52, 83));
        btnAClientes.setBackground(new Color(30, 90, 142));
        btnAPagos.setBackground(new Color(20, 52, 83));

        jScrollPane1.setVisible(false);
        GestionAdmPanel.setVisible(true);

        revalidate();
        repaint();
    }//GEN-LAST:event_btnAClientesActionPerformed

    public void cargarCbCondIva() {
        cbCondIva.removeAllItems();
        NCondIVA nCondIVA = new NCondIVA();
        for (CondIVA c : nCondIVA.getLista()) {
            cbCondIva.addItem(c);
        }
    }

    public void cargarCbMpVentas() {
        cbMpVentas.removeAllItems();
        NMetodoPago nmp = new NMetodoPago();
        for (MetodoPago mp : nmp.GetListActivo()) {
            cbMpVentas.addItem(mp);
        }
    }

    private void btnAGestionarCCActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAGestionarCCActionPerformed
        int fila = tablaListaCC.getSelectedRow();

        if (fila == -1) {
            JOptionPane.showMessageDialog(this,
                    "Seleccione una cuenta corriente");
            return;
        }

        try {

            String cuit = tablaListaCC.getValueAt(fila, 2).toString();
            Cliente c = new NCliente().select(cuit);

            if (c != null) {

                actual = c;
                txtRS.setText(c.getRazonSocial());
                txtTel.setText(c.getTelefono());
                txtCuit.setText(c.getCuit());
                txtDom.setText(c.getDomicilio());
                txtMail.setText(c.getMail());

                String tipoPersona = c.getTipoPersona();

                if ("Persona".equals(tipoPersona)) {
                    btnAPersonaActionPerformed(null);
                } else {
                    btnAEmpresaActionPerformed(null);
                }

                txtDate.setDate(c.getfchaIngreso());

                int idCondIva = c.getIdCondIva();

                for (int i = 0; i < cbCondIva.getItemCount(); i++) {

                    CondIVA cond = cbCondIva.getItemAt(i);

                    if (cond.getIdCondIva() == idCondIva) {
                        cbCondIva.setSelectedIndex(i);
                        break;
                    }
                }

                ListaPanel.setVisible(false);
                jScrollPane1.setVisible(false);
                GestionAdmPanel.setVisible(true);

                btnAListas.setBackground(new Color(20, 52, 83));
                btnAClientes.setBackground(new Color(30, 90, 142));
                btnAPagos.setBackground(new Color(20, 52, 83));
            } else {
                JOptionPane.showMessageDialog(this, "No se encontró la cuenta corriente seleccionada");
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }

    }//GEN-LAST:event_btnAGestionarCCActionPerformed

    private void btnExportarCliente(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportarCliente
        String formato = (String) JOptionPane.showInputDialog(
                this,
                "Seleccione el formato de exportación:",
                "Exportar listado",
                JOptionPane.QUESTION_MESSAGE,
                null,
                new String[]{"Excel (.xls)", "PDF (.pdf)"},
                "Excel (.xls)"
        );

        if (formato == null) {
            return;
        }

        if (formato.startsWith("Excel")) {
            exportarExcel();
        } else {
            exportarPDF();
        }
    }//GEN-LAST:event_btnExportarCliente

    private void exportarExcel() {
        try {
            javax.swing.JFileChooser chooser = new javax.swing.JFileChooser();
            chooser.setDialogTitle("Guardar listado");
            chooser.setSelectedFile(new java.io.File("listado_cuentas_corrientes.xls"));

            if (chooser.showSaveDialog(this) != javax.swing.JFileChooser.APPROVE_OPTION) {
                return;
            }

            java.io.File archivo = chooser.getSelectedFile();

            if (!archivo.getName().toLowerCase().endsWith(".xls")) {
                archivo = new java.io.File(archivo.getAbsolutePath() + ".xls");
            }

            javax.swing.table.DefaultTableModel modelo
                    = (javax.swing.table.DefaultTableModel) tablaListaCC.getModel();

            try (java.io.PrintWriter pw = new java.io.PrintWriter(
                    new java.io.OutputStreamWriter(
                            new java.io.FileOutputStream(archivo), "UTF-8"))) {

                pw.println("<html><head><meta charset='UTF-8'></head><body>");
                pw.println("<h2>Listado de Cuentas Corrientes</h2>");
                pw.println("<table border='1'>");

                pw.println("<tr style='font-weight:bold; background-color:#D9EAF7;'>");
                for (int col = 0; col < modelo.getColumnCount(); col++) {
                    pw.println("<td>" + modelo.getColumnName(col) + "</td>");
                }
                pw.println("</tr>");

                for (int fila = 0; fila < modelo.getRowCount(); fila++) {
                    pw.println("<tr>");
                    for (int col = 0; col < modelo.getColumnCount(); col++) {
                        Object valor = modelo.getValueAt(fila, col);
                        String texto = valor != null ? valor.toString() : "";
                        pw.println("<td style='mso-number-format:\"\\@\";'>" + texto + "</td>");
                    }
                    pw.println("</tr>");
                }

                pw.println("</table></body></html>");
            }

            Utilidades.AbrirArchivo.abrirOAvisar(this, archivo);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al generar Excel: " + e.getMessage());
        }
    }

    private void exportarPDF() {
        try {
            javax.swing.JFileChooser chooser = new javax.swing.JFileChooser();
            chooser.setDialogTitle("Guardar listado");
            chooser.setSelectedFile(new java.io.File("listado_cuentas_corrientes.pdf"));

            if (chooser.showSaveDialog(this) != javax.swing.JFileChooser.APPROVE_OPTION) {
                return;
            }

            java.io.File archivo = chooser.getSelectedFile();

            if (!archivo.getName().toLowerCase().endsWith(".pdf")) {
                archivo = new java.io.File(archivo.getAbsolutePath() + ".pdf");
            }

            javax.swing.table.DefaultTableModel modelo
                    = (javax.swing.table.DefaultTableModel) tablaListaCC.getModel();

            com.itextpdf.text.Document documento
                    = new com.itextpdf.text.Document(com.itextpdf.text.PageSize.A4.rotate());

            com.itextpdf.text.pdf.PdfWriter.getInstance(
                    documento,
                    new java.io.FileOutputStream(archivo)
            );

            documento.open();

            com.itextpdf.text.Font tituloFont
                    = new com.itextpdf.text.Font(
                            com.itextpdf.text.Font.FontFamily.HELVETICA,
                            16,
                            com.itextpdf.text.Font.BOLD
                    );

            com.itextpdf.text.Paragraph titulo
                    = new com.itextpdf.text.Paragraph("Listado de Cuentas Corrientes", tituloFont);

            titulo.setAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
            titulo.setSpacingAfter(15);
            documento.add(titulo);

            com.itextpdf.text.pdf.PdfPTable tablaPDF
                    = new com.itextpdf.text.pdf.PdfPTable(modelo.getColumnCount());

            tablaPDF.setWidthPercentage(100);

            for (int col = 0; col < modelo.getColumnCount(); col++) {
                com.itextpdf.text.pdf.PdfPCell celda
                        = new com.itextpdf.text.pdf.PdfPCell(
                                new com.itextpdf.text.Phrase(modelo.getColumnName(col))
                        );
                celda.setHorizontalAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
                tablaPDF.addCell(celda);
            }

            for (int fila = 0; fila < modelo.getRowCount(); fila++) {
                for (int col = 0; col < modelo.getColumnCount(); col++) {
                    Object valor = modelo.getValueAt(fila, col);
                    String texto = valor != null ? valor.toString() : "";
                    tablaPDF.addCell(new com.itextpdf.text.Phrase(texto));
                }
            }

            documento.add(tablaPDF);
            documento.close();

            Utilidades.AbrirArchivo.abrirOAvisar(this, archivo);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al generar PDF: " + e.getMessage());
        }
    }

    private void btnFiltrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFiltrarActionPerformed
        filtrarListaCC(true);
    }//GEN-LAST:event_btnFiltrarActionPerformed

    /**
     * Filtra la lista de cuentas corrientes. Mientras se escribe se llama con
     * avisar = false (no muestra el cartel de "sin resultados" en cada letra).
     */
    private List<Cliente> clientesListaCC;

    private void filtrarListaCC(boolean avisar) {
        String rs = txtFiltroRS.getText();
        String cuit = txtFiltroCuit.getText() == null ? "" : txtFiltroCuit.getText().replaceAll("[^0-9]", "");
        String tipo = cbTipo.getSelectedItem() == null ? "" : cbTipo.getSelectedItem().toString();
        if ("Todos".equalsIgnoreCase(tipo)) {
            tipo = "";
        }

        if (avisar || clientesListaCC == null) {
            clientesListaCC = new NCliente().listar();
        }
        List<Cliente> lista = clientesListaCC;

        DefaultTableModel modelo = new DefaultTableModel();

        modelo.addColumn("Razón Social");
        modelo.addColumn("Teléfono");
        modelo.addColumn("CUIT/CUIL");
        modelo.addColumn("Domicilio");
        modelo.addColumn("Mail");
        modelo.addColumn("Tipo de Persona");

        boolean hayResultados = false;

        for (Cliente c : lista) {
            if (!"Cuenta Corriente".equalsIgnoreCase(c.getTipoCliente())) {
                continue;
            }

            boolean coincide = true;
            if (!Utilidades.Busqueda.palabras(rs).isEmpty() || !cuit.isEmpty()) {
                boolean porNombre = !Utilidades.Busqueda.palabras(rs).isEmpty()
                        && Utilidades.Busqueda.coincide(rs, c.getRazonSocial());
                String cuitCliente = c.getCuit() == null ? "" : c.getCuit().replaceAll("[^0-9]", "");
                boolean porCuit = !cuit.isEmpty() && cuitCliente.contains(cuit);
                coincide = porNombre || porCuit;
            }

            if (coincide && !tipo.isEmpty() && !tipo.equalsIgnoreCase(c.getTipoPersona())) {
                coincide = false;
            }

            if (coincide) {
                hayResultados = true;
                modelo.addRow(new Object[]{
                    c.getRazonSocial(),
                    c.getTelefono(),
                    c.getCuit(),
                    c.getDomicilio(),
                    c.getMail(),
                    c.getTipoPersona()
                });
            }
        }

        // SIEMPRE setear el modelo (aunque esté vacío)
        tablaListaCC.setModel(modelo);
        formateartablaListaCC();

        if (avisar && !hayResultados) {
            javax.swing.JOptionPane.showMessageDialog(this, "No se encontraron cuentas corrientes con esos datos");
        }
    }

    /**
     * La lista se actualiza sola al escribir en los filtros o cambiar el tipo
     * de cuenta.
     */
    private void configurarFiltrosListaCC() {
        javax.swing.event.DocumentListener alEscribir = new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                filtrarListaCC(false);
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                filtrarListaCC(false);
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                filtrarListaCC(false);
            }
        };
        txtFiltroRS.getDocument().addDocumentListener(alEscribir);
        txtFiltroCuit.getDocument().addDocumentListener(alEscribir);
        cbTipo.addActionListener(e -> filtrarListaCC(false));
        txtFiltroCuit.addActionListener(this::btnFiltrarActionPerformed);
    }

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        txtFiltroRS.setText("");
        txtFiltroCuit.setText("");
        cbTipo.setSelectedIndex(0);

        cargarTabla();
    }//GEN-LAST:event_btnLimpiarActionPerformed

    private void btnABorrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnABorrarActionPerformed
        try {
            if (actual == null) {
                javax.swing.JOptionPane.showMessageDialog(
                        this,
                        "Debe buscar la cuenta antes de desactivarla"
                );
                return;
            }

            int confirmacion = javax.swing.JOptionPane.showConfirmDialog(
                    this,
                    "¿Está seguro que desea desactivar esta cuenta corriente?",
                    "Confirmar desactivación",
                    javax.swing.JOptionPane.YES_NO_OPTION
            );

            if (confirmacion == javax.swing.JOptionPane.YES_OPTION) {
                NCliente negocio = new NCliente();
                negocio.delete(actual.getIdCliente());
                javax.swing.JOptionPane.showMessageDialog(
                        this,
                        "Cuenta corriente desactivada correctamente"
                );
                actual = null;

                txtRS.setText("");
                txtTel.setText("");
                txtDom.setText("");
                txtCuit.setText("");
                txtMail.setText("");
                txtDate.setDate(null);

                cargarTabla();
            }

        } catch (Exception e) {
            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    e.getMessage()
            );

        }
    }//GEN-LAST:event_btnABorrarActionPerformed

    private void btnAPagosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAPagosActionPerformed

        InicioAdmPanel.setVisible(false);
        btnAListas.setBackground(new Color(20, 52, 83));
        btnAClientes.setBackground(new Color(20, 52, 83));
        btnAPagos.setBackground(new Color(30, 90, 142));

        // Mostrar panel de pagos
        PagosPanel.setVisible(true);
        CCPagosPanel.setVisible(true);
        PanelCalculo.setVisible(true);

        // Ocultar los demás
        administracionPanel.setVisible(true);
        ventasPanel.setVisible(false);
        ListaPanel.setVisible(false);
        metodoPago.setVisible(false);
        verDetallePanel.setVisible(false);
        GestionAdmPanel.setVisible(false);

        // Forzar actualización visual
        PagosPanel.revalidate();
        PagosPanel.repaint();

        getContentPane().revalidate();
        getContentPane().repaint();
    }//GEN-LAST:event_btnAPagosActionPerformed

    private void formatearTablaVenta() {
        tablaVenta.setEnabled(true);
        tablaVenta.setRowSelectionAllowed(true);
        tablaVenta.setColumnSelectionAllowed(false);
        tablaVenta.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaVenta.setRowSorter(null);
        int columnas = tablaVenta.getColumnModel().getColumnCount();
        int[] anchos = columnas >= 6 ? new int[]{120, 345, 90, 130, 130, 122} : new int[]{150, 405, 100, 150, 132};
        tablaVenta.setRowHeight(30);
        DefaultTableCellRenderer centro = new DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(javax.swing.JTable t, Object v, boolean sel,
                    boolean foco, int fila, int col) {
                super.getTableCellRendererComponent(t, v, sel, foco, fila, col);
                String detalle = fila >= 0 && fila < ListaVentas.size() ? detalleOfertasVenta.get(ListaVentas.get(fila)) : null;
                setToolTipText(detalle == null || detalle.isEmpty() ? null : detalle);
                boolean oferta = "P. Oferta".equals(t.getColumnName(col)) && detalle != null;
                setForeground(sel ? t.getSelectionForeground() : oferta ? new Color(46, 125, 50) : t.getForeground());
                setFont(oferta ? getFont().deriveFont(java.awt.Font.BOLD) : t.getFont());
                return this;
            }
        };
        centro.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < columnas && i < anchos.length; i++) {
            tablaVenta.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
            tablaVenta.getColumnModel().getColumn(i).setCellRenderer(centro);
        }

    }

    private void formatearTablaProductosV() {
        tablaProductosV.setRowSorter(null);
        tablaProductosV.getColumnModel().getColumn(0).setPreferredWidth(70);
        tablaProductosV.getColumnModel().getColumn(1).setPreferredWidth(320);
        tablaProductosV.getColumnModel().getColumn(2).setPreferredWidth(100);
        tablaProductosV.getColumnModel().getColumn(3).setPreferredWidth(180);
        tablaProductosV.getColumnModel().getColumn(4).setPreferredWidth(180);
        tablaProductosV.setRowHeight(30);
        DefaultTableCellRenderer centro = new DefaultTableCellRenderer();
        centro.setHorizontalAlignment(SwingConstants.CENTER);
        tablaProductosV.getColumnModel().getColumn(0).setCellRenderer(centro);
        tablaProductosV.getColumnModel().getColumn(1).setCellRenderer(centro);
        tablaProductosV.getColumnModel().getColumn(2).setCellRenderer(centro);
        tablaProductosV.getColumnModel().getColumn(3).setCellRenderer(centro);
        tablaProductosV.getColumnModel().getColumn(4).setCellRenderer(centro);
        tablaProductosV.setAutoResizeMode(tablaVenta.AUTO_RESIZE_OFF);

    }

    private void formatearTablaVentas() {
        tablaProductosV.setRowSorter(null);
        tablaProductosV.getColumnModel().getColumn(0).setPreferredWidth(70);
        tablaProductosV.getColumnModel().getColumn(1).setPreferredWidth(320);
        tablaProductosV.getColumnModel().getColumn(2).setPreferredWidth(100);
        tablaProductosV.getColumnModel().getColumn(3).setPreferredWidth(180);
        tablaProductosV.getColumnModel().getColumn(4).setPreferredWidth(180);
        tablaProductosV.setRowHeight(30);
        DefaultTableCellRenderer centro = new DefaultTableCellRenderer();
        centro.setHorizontalAlignment(SwingConstants.CENTER);
        tablaProductosV.getColumnModel().getColumn(0).setCellRenderer(centro);
        tablaProductosV.getColumnModel().getColumn(1).setCellRenderer(centro);
        tablaProductosV.getColumnModel().getColumn(2).setCellRenderer(centro);
        tablaProductosV.getColumnModel().getColumn(3).setCellRenderer(centro);
        tablaProductosV.getColumnModel().getColumn(4).setCellRenderer(centro);
        tablaProductosV.setAutoResizeMode(tablaVenta.AUTO_RESIZE_OFF);
    }

    private void clickAdministracion() {
        ocultarModulos();
        marcarNavbar(btnAdministracion4);
        ocultarProveedores();
        InicioPanel.setVisible(false);
        metodoPago.setVisible(false);
        productosPanel.setVisible(false);
        ventasPanel.setVisible(false);
        administracionPanel.setVisible(true);
        InicioAdmPanel.setVisible(true);
        GestionAdmPanel.setVisible(false);
        ListaPanel.setVisible(false);
        PagosPanel.setVisible(false);
        verDetallePanel.setVisible(false);
        btnAClientes.setBackground(new Color(20, 52, 83));
        btnAPagos.setBackground(new Color(20, 52, 83));
        btnAListas.setBackground(new Color(20, 52, 83));
        cajaPanel.setVisible(false);
    }

    private static final Color NAV_SELECCIONADO_FONDO = new Color(20, 52, 83);
    private static final Color NAV_SELECCIONADO_TEXTO = Color.WHITE;
    private static final Color NAV_NORMAL_FONDO = new Color(204, 255, 255);
    private static final Color NAV_NORMAL_TEXTO = new Color(0, 51, 102);

    private PInformeIADiseno ventanaInformes;

    private void configurarNavbar() {
        final java.awt.Image logo = new ImageIcon(getClass().getResource("/img/NAVBAR.png")).getImage();
        lblimg4.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblimg4.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                int w = lblimg4.getWidth();
                int h = lblimg4.getHeight();
                if (w <= 0 || h <= 0) {
                    return;
                }
                double escala = Math.min(w / (double) logo.getWidth(null), h / (double) logo.getHeight(null));
                int iw = Math.max(1, (int) Math.round(logo.getWidth(null) * escala));
                int ih = Math.max(1, (int) Math.round(logo.getHeight(null) * escala));
                lblimg4.setIcon(new ImageIcon(logo.getScaledInstance(iw, ih, java.awt.Image.SCALE_SMOOTH)));
            }
        });
        lblimg4.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        for (javax.swing.JButton b : botonesNavbar()) {
            b.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
            b.setFocusPainted(false);
            b.setMargin(new java.awt.Insets(0, 2, 0, 2));
        }

        metodoPago.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentShown(java.awt.event.ComponentEvent e) {
                navbarADMInicio.setVisible(false);
            }

            @Override
            public void componentHidden(java.awt.event.ComponentEvent e) {
                navbarADMInicio.setVisible(true);
            }
        });
        marcarNavbar(btnInicio4);
    }

    private void configurarSubNavBars() {
        Utilidades.SubNavBarLayout.aplicar(SubNavBarAdministracion, btnAdministracion4);
        Utilidades.SubNavBarLayout.aplicar(SubNavBarProductos, btnProductos4);
        Utilidades.SubNavBarLayout.aplicar(SubNavBarCaja, btnCaja4);
    }

    private void configurarTablasResponsive() {
        Utilidades.TablaResponsive.aplicar(tablaVenta);
        Utilidades.TablaResponsive.aplicar(tablaProductosV);
        Utilidades.TablaResponsive.aplicar(tablaProductosP);
        Utilidades.TablaResponsive.aplicar(tablaProveedores);
    }

    private javax.swing.JButton[] botonesNavbar() {
        return new javax.swing.JButton[]{btnInicio4, btnInformes, btnVentas4, btnAdministracion4,
            btnProductos4, btnProveedores4, btnCaja4};
    }

    private void marcarNavbar(javax.swing.JButton seleccionado) {
        for (javax.swing.JButton b : botonesNavbar()) {
            boolean activo = b == seleccionado;
            b.setBackground(activo ? NAV_SELECCIONADO_FONDO : NAV_NORMAL_FONDO);
            b.setForeground(activo ? NAV_SELECCIONADO_TEXTO : NAV_NORMAL_TEXTO);
            b.setContentAreaFilled(activo);
            b.setOpaque(activo);
        }
    }

    private void ocultarModulos() {
        InicioPanel.setVisible(false);
        administracionPanel.setVisible(false);
        ventasPanel.setVisible(false);
        metodoPago.setVisible(false);
        productosPanel.setVisible(false);
        informesPanel.setVisible(false);
        proveedoresPanel.setVisible(false);
        cajaPanel.setVisible(false);
    }

    private void abrirInformesIA() {
        if (ventanaInformes == null || !ventanaInformes.isDisplayable()) {
            ventanaInformes = new PInformeIADiseno(this, false);
        }
        ventanaInformes.setExtendedState(java.awt.Frame.NORMAL);
        ventanaInformes.setVisible(true);
        ventanaInformes.toFront();
    }

    private void clickVentas() {
        ocultarModulos();
        marcarNavbar(btnVentas4);
        ocultarProveedores();
        InicioPanel.setVisible(false);
        metodoPago.setVisible(false);
        productosPanel.setVisible(false);
        administracionPanel.setVisible(false);
        ventasPanel.setVisible(true);
        formatearTablaVenta();
    }

    private void clickProductos() {
        ocultarModulos();
        marcarNavbar(btnProductos4);
        ocultarProveedores();
        InicioPanel.setVisible(false);
        metodoPago.setVisible(false);
        administracionPanel.setVisible(false);
        ventasPanel.setVisible(false);
        GestionProdPanel.setVisible(false);
        AccionGestion.setVisible(false);
        InicioProdPanel.setVisible(true);
        productosPanel.setVisible(true);
        btnGestionarP.setBackground(new Color(20, 52, 83));
        btnListasP.setBackground(new Color(20, 52, 83));
        PanelOfertas.setVisible(false);
        PanelPromociones.setVisible(false);
        NAVPAGOS.setVisible(false);
    }

    private void clickLogoAMP() {
        ocultarModulos();
        marcarNavbar(btnInicio4);
        administracionPanel.setVisible(false);
        ventasPanel.setVisible(false);
        metodoPago.setVisible(false);
        productosPanel.setVisible(false);
        proveedoresPanel.setVisible(false);
        InicioPanel.setVisible(true);
        PanelInicioPresentacion.setVisible(true);
        PanelConfiguracion.setVisible(false);
    }

    private void EliminarItemVActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_EliminarItemVActionPerformed
        int indice = filaCarritoSeleccionada();
        if (indice == -1) {
            JOptionPane.showMessageDialog(tablaVenta,
                    "Seleccione una fila del carrito.");
            return;
        }
        Negocio.CalculadoraPrecios.Grupo grupoFila = gruposPromoVenta.get(ListaVentas.get(indice));
        int opcion = JOptionPane.showConfirmDialog(
                this,
                grupoFila == null ? "¿Desea eliminar el producto seleccionado de la venta?"
                : "Este producto es parte de la promoción \"" + grupoFila.promocion().getNombre() + "\".\n"
                + "¿Desea quitar la promoción completa (" + GestionPromociones.detalleItems(grupoFila.promocion(), " + ")
                + (grupoFila.veces() > 1 ? ", ×" + grupoFila.veces() : "") + ") de la venta?",
                "Confirmar",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
        if (opcion == JOptionPane.YES_OPTION) {
            eliminarFilaCarrito(indice);
        }
    }//GEN-LAST:event_EliminarItemVActionPerformed

    private int filaCarritoSeleccionada() {
        int fila = tablaVenta.getSelectedRow();
        return fila == -1 ? -1 : tablaVenta.convertRowIndexToModel(fila);
    }

    private void eliminarFilaCarrito(int indice) {
        Negocio.CalculadoraPrecios.Grupo grupo = gruposPromoVenta.get(ListaVentas.get(indice));
        if (grupo == null) {
            ListaVentas.remove(indice);
        } else {
            ListaVentas.removeIf(dv -> {
                Negocio.CalculadoraPrecios.Grupo g = gruposPromoVenta.get(dv);
                return g != null && g.id() == grupo.id();
            });
            gruposPromoVenta.values().removeIf(g -> g.id() == grupo.id());
        }
        calcularDescuento();
        calcularIVA();
        determinarCondicionIva();
        actualizarBotonesVenta();
    }

    //SECCION VENTAS
    private void DatosCobroVentaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_DatosCobroVentaActionPerformed
        cargarCbCondIva();
        cargarCbMpVentas();
        metodoPago.setVisible(true);
        ventasPanel.setVisible(false);
        cbCondIvaMp.removeAllItems();
        NCondIVA nCondIVA = new NCondIVA();
        for (CondIVA c : nCondIVA.getLista()) {
            cbCondIvaMp.addItem(c);
            // Buscamos dinámicamente por descripción para evitar depender de un ID rígido
            if ("Consumidor Final".equalsIgnoreCase(c.getDescripcion())) {
                cbCondIvaMp.setSelectedItem(c);
            }
        }
        if (clienteVenta != null) {
            seleccionarCondicionVenta(clienteVenta.getIdCondIva());
            if (esResponsableInscripto()) {
                seleccionarFacturaA();
            } else {
                seleccionarFacturaB();
            }
        }
    }//GEN-LAST:event_DatosCobroVentaActionPerformed

    private void RehacerVentaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_RehacerVentaActionPerformed
        int opcion = JOptionPane.showConfirmDialog(
                this,
                ventaPendienteDeVerificacion
                        ? "Verificá el intento anterior en el sistema antes de cargar una nueva venta.\n"
                        + "¿Deseás descartar este carrito?"
                        : "¿Desea rehacer la venta?\nSe eliminarán todos los productos agregados.",
                "Confirmar",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (opcion == JOptionPane.YES_OPTION) {
            reiniciarFormularioVenta();
        }
    }//GEN-LAST:event_RehacerVentaActionPerformed

    private void ConfirmarVentaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ConfirmarVentaActionPerformed
        if (ventaPendienteDeVerificacion) {
            JOptionPane.showMessageDialog(this,
                    "Verificá el resultado del intento anterior y descartá este carrito con Rehacer venta.");
            return;
        }
        if (ListaVentas == null || ListaVentas.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay productos cargados en la venta.");
            return;
        }
        if (!NCliente.coincideCuit(clienteVenta, txtCuitCliente.getText())) {
            JOptionPane.showMessageDialog(this, "Debe buscar y seleccionar un cliente antes de confirmar la venta.");
            return;
        }
        CondIVA condCliente = (CondIVA) cbCondIvaMp.getSelectedItem();
        MetodoPago mp = (MetodoPago) cbMpVentas.getSelectedItem();
        if (condCliente == null || mp == null) {
            JOptionPane.showMessageDialog(this, "Seleccioná la condición fiscal y el método de pago.");
            return;
        }
        String tipoComprobante = "Factura " + lblFact.getText();
        boolean esProforma = tipoComprobante.equals("Factura X");

        int cuotas = 1;
        if (esCuota) {
            if (!validarDatosCobro()) {
                return;
            }
            cuotas = cuotasIngresadas();
        }
        float interes = interesCalculado;

        Venta venta = new Venta();
        venta.setFecha(new java.util.Date());
        venta.setTotal(totalVenta);
        venta.setCuotas(cuotas);
        venta.setInteres(interes);
        venta.setTipoComprobante(tipoComprobante);
        venta.setIdMetodoPago(mp.getIdMetodoPago());
        venta.setIdIVA(condCliente.getIdCondIva());
        venta.setIdCliente(clienteVenta.getIdCliente());
        venta.setIdVendedor(usuarioLogueado.getId());

        List<DetalleVenta> detallesRegistrados = detallesParaRegistrar();
        if (esProforma) {
            if (pdfComprobante(venta, condCliente.getDescripcion(), true, detallesRegistrados)) {
                reiniciarFormularioVenta();
            }
            return;
        }

        try {
            NVenta.registrar(venta, detallesRegistrados);
        } catch (NVenta.ResultadoIncierto e) {
            ventaPendienteDeVerificacion = true;
            JOptionPane.showMessageDialog(this, e.getMessage(), "Venta por verificar", JOptionPane.WARNING_MESSAGE);
            logger.log(java.util.logging.Level.WARNING, "Resultado de venta incierto.", e);
            return;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "No se registró la venta. El carrito se conservó.\n" + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            logger.log(java.util.logging.Level.WARNING, "No se registró la venta.", e);
            return;
        }

        Object[] opciones = {"Imprimir", "Cerrar"};
        try {
            int opcion = JOptionPane.showOptionDialog(this, "Venta registrada correctamente.", "Venta",
                    JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE, null, opciones, opciones[0]);
            if (opcion == 0) {
                pdfComprobante(venta, condCliente.getDescripcion(), false, detallesRegistrados);
            }
        } finally {
            reiniciarFormularioVenta();
        }
    }//GEN-LAST:event_ConfirmarVentaActionPerformed

    private boolean pdfComprobante(Venta venta, String condicionIva, boolean esProforma, List<DetalleVenta> detalles) {
        try {
            MNegocio negocio = new NNegocio().obtenerParaComprobante();
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Comprobante");
            chooser.setSelectedFile(new File(esProforma ? "Proforma.pdf" : "Venta_" + venta.getIdVenta() + ".pdf"));

            if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
                return false;
            }

            File archivo = chooser.getSelectedFile();

            if (!archivo.getName().toLowerCase().endsWith(".pdf")) {
                archivo = new File(archivo.getAbsolutePath() + ".pdf");
            }

            Utilidades.ComprobanteVentaPdf.guardar(archivo.toPath(),
                    documento -> escribirComprobante(documento, venta, condicionIva, esProforma, negocio, detalles));
            Utilidades.AbrirArchivo.abrirOAvisar(this, archivo);
            return true;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    (esProforma ? "No se pudo generar el PDF de la proforma. Se conservó el carrito."
                            : "La venta quedó registrada. No se pudo generar su PDF.") + "\n" + e.getMessage());
            logger.log(java.util.logging.Level.WARNING, "No se pudo publicar el comprobante.", e);
            return false;
        }
    }

    private void escribirComprobante(Document documento, Venta venta, String condicionIva, boolean esProforma,
            MNegocio negocio, List<DetalleVenta> detalles) throws Exception {
        escribirComprobante(documento, venta, clienteVenta, usuarioLogueado.getUsuario(),
                String.valueOf(cbMpVentas.getSelectedItem()), detalles, descuentoTotal,
                condicionIva, esProforma, negocio, null);
    }

    /**
     * Escribe un comprobante con los datos recibidos (no lee el carrito actual), para poder
     * reimprimir ventas ya registradas.
     */
    private void escribirComprobante(Document documento, Venta venta, Cliente cliente, String vendedor,
            String metodoPago, List<DetalleVenta> detalles, double descuento, String condicionIva,
            boolean esProforma, MNegocio negocio, String referencia) throws Exception {
        BaseColor colorPrimario = new BaseColor(30, 41, 59);    // Azul oscuro (slate)
        BaseColor colorAcento = new BaseColor(37, 99, 235);   // Azul vivo
        BaseColor colorGrisClaro = new BaseColor(241, 245, 249); // Gris muy claro (fondo filas)
        BaseColor colorGrisTexto = new BaseColor(100, 116, 139); // Gris para texto secundario
        BaseColor colorBlanco = BaseColor.WHITE;

        com.itextpdf.text.Font tituloFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22, colorPrimario);
        com.itextpdf.text.Font subtituloFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, colorGrisTexto);
        com.itextpdf.text.Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 10, colorPrimario);
        com.itextpdf.text.Font normalGrisFont = FontFactory.getFont(FontFactory.HELVETICA, 10, colorGrisTexto);
        com.itextpdf.text.Font headerTablaFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, colorBlanco);
        com.itextpdf.text.Font celdaTablaFont = FontFactory.getFont(FontFactory.HELVETICA, 9.5f, colorPrimario);
        com.itextpdf.text.Font totalLabelFont = FontFactory.getFont(FontFactory.HELVETICA, 11, colorGrisTexto);
        com.itextpdf.text.Font totalValueFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, colorAcento);

        PdfPTable encabezado = new PdfPTable(2);
        encabezado.setWidthPercentage(100);
        encabezado.setWidths(new float[]{1.2f, 1f});

        Image logo = Image.getInstance(getClass().getResource("/img/logo-empresa.jpg"));
        logo.scaleToFit(160, 70);

        PdfPCell celdaLogo = new PdfPCell(logo, false);
        celdaLogo.setBorder(Rectangle.NO_BORDER);
        celdaLogo.setVerticalAlignment(Element.ALIGN_MIDDLE);
        encabezado.addCell(celdaLogo);

        PdfPCell celdaDatos = new PdfPCell();
        celdaDatos.setBorder(Rectangle.NO_BORDER);
        celdaDatos.setVerticalAlignment(Element.ALIGN_MIDDLE);
        celdaDatos.setHorizontalAlignment(Element.ALIGN_RIGHT);

        Paragraph direccion = new Paragraph(negocio.getProvinciaNegocio() + " - " + negocio.getDomicilioNegocio(), subtituloFont);
        direccion.setAlignment(Element.ALIGN_RIGHT);
        Paragraph telefono = new Paragraph("Tel: " + negocio.getTelefonoNegocio(), subtituloFont);
        telefono.setAlignment(Element.ALIGN_RIGHT);

        celdaDatos.addElement(direccion);
        celdaDatos.addElement(telefono);
        encabezado.addCell(celdaDatos);
        documento.add(new Paragraph(" ", normalFont));

        if (esProforma) {
            com.itextpdf.text.Font proformaFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, BaseColor.RED);
            Paragraph proforma = new Paragraph("PROFORMA - VÁLIDO HASTA 7 DÍAS DEPUES DE LA EMISIÓN", proformaFont);
            proforma.setAlignment(Element.ALIGN_CENTER);
            proforma.setSpacingAfter(12);
            documento.add(proforma);
        }

        documento.add(encabezado);
        if (referencia != null) {
            Paragraph ref = new Paragraph(referencia, subtituloFont);
            ref.setAlignment(Element.ALIGN_RIGHT);
            documento.add(ref);
        }

        LineSeparator linea = new LineSeparator();
        linea.setLineColor(colorPrimario);
        linea.setLineWidth(1.5f);
        documento.add(new Chunk(linea));

        documento.add(new Paragraph(" ", normalFont));

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        NumberFormat nf = NumberFormat.getNumberInstance(new Locale("es", "AR"));
        nf.setMinimumFractionDigits(2);
        nf.setMaximumFractionDigits(2);

        PdfPTable datos = new PdfPTable(2);
        datos.setWidthPercentage(100);
        datos.setWidths(new float[]{1f, 1f});
        datos.setSpacingAfter(15);

        agregarDato(datos, "Fecha", sdf.format(venta.getFecha()), subtituloFont, normalFont);
        agregarDato(datos, "Cliente", cliente.getRazonSocial(), subtituloFont, normalFont);
        agregarDato(datos, "Vendedor", vendedor, subtituloFont, normalFont);
        agregarDato(datos, "CUIT", cliente.getCuit(), subtituloFont, normalFont);
        agregarDato(datos, "Factura a emitir", String.valueOf(venta.getTipoComprobante()), subtituloFont, normalFont);
        agregarDato(datos, "Dirección", cliente.getDomicilio(), subtituloFont, normalFont);
        datos.completeRow();
        documento.add(datos);

        PdfPTable tabla = new PdfPTable(5);
        tabla.setWidthPercentage(100);
        tabla.setWidths(new float[]{1.2f, 3f, 1f, 1.2f, 1.3f});
        tabla.setSpacingBefore(5);

        String[] encabezados = {"Código", "Descripción", "Cant.", "Precio", "Importe"};
        for (String texto : encabezados) {
            PdfPCell celda = new PdfPCell(new Phrase(texto, headerTablaFont));
            celda.setBackgroundColor(colorPrimario);
            celda.setPadding(8);
            celda.setBorder(Rectangle.NO_BORDER);
            celda.setHorizontalAlignment(Element.ALIGN_CENTER);
            tabla.addCell(celda);
        }

        NProducto np = new NProducto();
        double iva105 = 0;
        double iva21 = 0;
        double iva27 = 0;
        double ivaOtros = 0;
        double netoTotal = 0;
        boolean filaClara = true;
        boolean discriminaIva = "Responsable Inscripto".equals(condicionIva);

        for (DetalleVenta dv : detalles) {

            Producto p = np.select(dv.getIdProducto());
            BaseColor fondoFila = filaClara ? colorGrisClaro : colorBlanco;
            float porcentaje = p == null || p.getIdIVA() == null ? 0f : p.getIdIVA().getPorcentaje();
            double neto = dv.getImporte();
            double bruto = dv.getImporteConImpuestos() != null ? dv.getImporteConImpuestos().doubleValue()
                    : neto * (1 + porcentaje / 100.0);
            double mostrado = discriminaIva ? neto : bruto;
            netoTotal += neto;

            agregarCeldaFila(tabla, p == null ? "" : String.valueOf(p.getCodigo()), celdaTablaFont, fondoFila, Element.ALIGN_CENTER);
            agregarCeldaFila(tabla, p == null ? "" : p.getDescripcion(), celdaTablaFont, fondoFila, Element.ALIGN_LEFT);
            agregarCeldaFila(tabla, String.valueOf(dv.getCantidad()), celdaTablaFont, fondoFila, Element.ALIGN_CENTER);
            agregarCeldaFila(tabla, "$" + nf.format(dv.getCantidad() == 0 ? 0 : mostrado / dv.getCantidad()), celdaTablaFont, fondoFila, Element.ALIGN_RIGHT);
            agregarCeldaFila(tabla, "$" + nf.format(mostrado), celdaTablaFont, fondoFila, Element.ALIGN_RIGHT);

            filaClara = !filaClara;

            double importeIVA = bruto - neto;
            if (porcentaje != 10.5f && porcentaje != 21f && porcentaje != 27f) {
                ivaOtros += importeIVA;
            }

            if (porcentaje == 10.5f) {
                iva105 += importeIVA;
            } else if (porcentaje == 21f) {
                iva21 += importeIVA;
            } else if (porcentaje == 27f) {
                iva27 += importeIVA;
            }
        }

        documento.add(tabla);
        documento.add(new Paragraph(" ", normalFont));

        PdfPTable resumen = new PdfPTable(2);
        resumen.setWidthPercentage(55);
        resumen.setHorizontalAlignment(Element.ALIGN_RIGHT);
        resumen.setWidths(new float[]{1.4f, 1f});
        resumen.setSpacingBefore(5);

        boolean esResponsableInscripto = discriminaIva;

        agregarResumenFila(resumen, "Método de Pago:", metodoPago, totalLabelFont, normalFont);
        agregarResumenFila(resumen, "Cuotas:", String.valueOf(venta.getCuotas()), totalLabelFont, normalFont);
        agregarResumenFila(resumen, "Interés:", "$" + nf.format(venta.getInteres()), totalLabelFont, normalFont);
        agregarResumenFila(resumen, "Descuento:", "$" + nf.format(descuento), totalLabelFont, normalFont);

        if (esResponsableInscripto) {
            agregarResumenFila(resumen, "Subtotal neto:", "$" + nf.format(netoTotal), totalLabelFont, normalFont);
            agregarResumenFila(resumen, "IVA 10.5%:", "$" + nf.format(iva105), totalLabelFont, normalGrisFont);
            agregarResumenFila(resumen, "IVA 21%:", "$" + nf.format(iva21), totalLabelFont, normalGrisFont);
            agregarResumenFila(resumen, "IVA 27%:", "$" + nf.format(iva27), totalLabelFont, normalGrisFont);
        } else {
            agregarResumenFila(resumen, "IVA contenido:", "$" + nf.format(iva105 + iva21 + iva27 + ivaOtros),
                    totalLabelFont, normalGrisFont);
        }
        if (venta.getInteres() > 0) {
            agregarResumenFila(resumen, "Total financiado:", "$" + nf.format(venta.getTotal() + venta.getInteres())
                    + (venta.getCuotas() > 1 ? " (" + venta.getCuotas() + " x $"
                    + nf.format((venta.getTotal() + venta.getInteres()) / venta.getCuotas()) + ")" : ""),
                    totalLabelFont, normalFont);
        }

        documento.add(resumen);

        // Línea antes del total final
        LineSeparator lineaTotal = new LineSeparator();
        lineaTotal.setLineColor(colorGrisTexto);
        lineaTotal.setLineWidth(0.5f);
        Paragraph parLinea = new Paragraph(" ");
        parLinea.setSpacingBefore(8);
        documento.add(parLinea);

        PdfPTable totalBox = new PdfPTable(2);
        totalBox.setWidthPercentage(55);
        totalBox.setHorizontalAlignment(Element.ALIGN_RIGHT);
        totalBox.setWidths(new float[]{1f, 1.3f});

        PdfPCell celdaLabelTotal = new PdfPCell(new Phrase("TOTAL", totalLabelFont));
        celdaLabelTotal.setBorder(Rectangle.TOP);
        celdaLabelTotal.setBorderColor(colorAcento);
        celdaLabelTotal.setPadding(8);
        celdaLabelTotal.setVerticalAlignment(Element.ALIGN_MIDDLE);

        PdfPCell celdaValorTotal = new PdfPCell(new Phrase("$" + nf.format(venta.getTotal()), totalValueFont));
        celdaValorTotal.setNoWrap(true);
        celdaValorTotal.setBorder(Rectangle.TOP);
        celdaValorTotal.setBorderColor(colorAcento);
        celdaValorTotal.setHorizontalAlignment(Element.ALIGN_RIGHT);
        celdaValorTotal.setPadding(8);

        totalBox.addCell(celdaLabelTotal);
        totalBox.addCell(celdaValorTotal);

        documento.add(totalBox);

        Paragraph pie = new Paragraph("Gracias por su compra", subtituloFont);
        pie.setAlignment(Element.ALIGN_CENTER);
        pie.setSpacingBefore(30);
        documento.add(pie);

    }

//==========================
// MÉTODOS AUXILIARES
//==========================
    private void agregarDato(PdfPTable tabla, String etiqueta, String valor,
            com.itextpdf.text.Font etiquetaFont, com.itextpdf.text.Font valorFont) {

        Paragraph contenido = new Paragraph();
        contenido.add(new Chunk(etiqueta + ": ", etiquetaFont));
        contenido.add(new Chunk(valor, valorFont));

        PdfPCell celda = new PdfPCell(contenido);
        celda.setBorder(Rectangle.NO_BORDER);
        celda.setPaddingBottom(4);
        tabla.addCell(celda);
    }

    private void agregarCeldaFila(PdfPTable tabla, String texto, com.itextpdf.text.Font font,
            BaseColor fondo, int alineacion) {

        PdfPCell celda = new PdfPCell(new Phrase(texto, font));
        celda.setBackgroundColor(fondo);
        celda.setPadding(6);
        celda.setBorder(Rectangle.NO_BORDER);
        celda.setHorizontalAlignment(alineacion);
        celda.setVerticalAlignment(Element.ALIGN_MIDDLE);
        tabla.addCell(celda);
    }

    private void agregarResumenFila(PdfPTable tabla, String etiqueta, String valor,
            com.itextpdf.text.Font etiquetaFont, com.itextpdf.text.Font valorFont) {

        PdfPCell celdaEtiqueta = new PdfPCell(new Phrase(etiqueta, etiquetaFont));
        celdaEtiqueta.setBorder(Rectangle.NO_BORDER);
        celdaEtiqueta.setPaddingBottom(4);

        PdfPCell celdaValor = new PdfPCell(new Phrase(valor, valorFont));
        celdaValor.setBorder(Rectangle.NO_BORDER);
        celdaValor.setHorizontalAlignment(Element.ALIGN_RIGHT);
        celdaValor.setPaddingBottom(4);

        tabla.addCell(celdaEtiqueta);
        tabla.addCell(celdaValor);
    }

    private void txtPre2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtPre2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtPre2ActionPerformed

    private void LimpiarMpActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_LimpiarMpActionPerformed
        limpiarMP();
    }//GEN-LAST:event_LimpiarMpActionPerformed

    private void limpiarMP() {
        txtCuitCliente.setText("");
        txtNombreCliente.setText("");
        txtDomCliente.setText("");
        txtCuotas.setText("");
        clienteVenta = null;
        txtDomCliente.setEditable(true);
        cbCondIvaMp.setEnabled(true);
        noSeleccionFactura();
        actualizarBotonesVenta();
    }

    private void reiniciarFormularioVenta() {
        ListaVentas.clear();
        productosVenta.clear();
        gruposPromoVenta.clear();
        detalleOfertasVenta.clear();
        ventaPendienteDeVerificacion = false;
        clienteVenta = null;
        limpiarMP();
        cbMpVentas.setSelectedIndex(-1);
        cbCondIvaMp.setSelectedIndex(-1);
        esCuota = false;
        txtCuotas.setEnabled(false);
        totalVenta = 0;
        subtotalVenta = 0;
        descuentoTotal = 0;
        ivaCalculado = 0;
        interesCalculado = 0;
        String cero = formatoPesos(0);
        DescuentoV.setText(cero);
        IvaV.setText(cero);
        TotalV.setText(cero);
        cargarTablaVenta();
        rehacerBuscarProductoV();
    }

    private void noSeleccionFactura() {
        labelFact.setText("X");
        lblFact.setText("X");
        factX.setBackground(new Color(16, 51, 89));
        factX.setForeground(Color.WHITE);
        factA.setBackground(Color.WHITE);
        factA.setForeground(Color.BLACK);
        factB.setBackground(Color.WHITE);
        factB.setForeground(Color.BLACK);
        habilitarFacturas();
    }

    private void seleccionarFacturaA() {
        labelFact.setText("A");
        lblFact.setText("A");
        factA.setBackground(new Color(16, 51, 89));
        factA.setForeground(Color.WHITE);
        factX.setBackground(Color.WHITE);
        factX.setForeground(Color.BLACK);
        factB.setBackground(Color.WHITE);
        factB.setForeground(Color.BLACK);
        habilitarFacturas();
    }

    private void seleccionarFacturaB() {
        labelFact.setText("B");
        lblFact.setText("B");
        factA.setBackground(Color.WHITE);
        factA.setForeground(Color.BLACK);
        factX.setBackground(Color.WHITE);
        factX.setForeground(Color.BLACK);
        factB.setBackground(new Color(16, 51, 89));
        factB.setForeground(Color.WHITE);
        habilitarFacturas();
    }

    private void factAActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_factAActionPerformed
        seleccionarFacturaA();
        if (clienteVenta == null) {
            cbCondIvaMp.setSelectedIndex(0);
        }
    }//GEN-LAST:event_factAActionPerformed

    private void factBActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_factBActionPerformed
        seleccionarFacturaB();
        if (clienteVenta == null) {
            cbCondIvaMp.setSelectedIndex(1);
        }
    }//GEN-LAST:event_factBActionPerformed

    private void BuscarCliMPActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BuscarCliMPActionPerformed
        BuscarClienteV();
    }//GEN-LAST:event_BuscarCliMPActionPerformed

    private void BuscarClienteV() {
        try {
            List<Cliente> encontrados = new NCliente().buscar(txtCuitCliente.getText(), txtNombreCliente.getText());
            if (encontrados.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "No se encontr\u00f3 ning\u00fan cliente activo con esos datos.\n"
                        + "Si es un cliente nuevo, complet\u00e1 sus datos y toc\u00e1 Agregar.",
                        "Buscar cliente", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            Cliente elegido = encontrados.get(0);
            if (encontrados.size() > 1) {
                elegido = elegirClienteVenta(encontrados);
                if (elegido == null) {
                    return;
                }
            }
            cargarClienteVenta(elegido);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Buscar cliente", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            logger.log(java.util.logging.Level.WARNING, "No se pudo buscar el cliente.", ex);
            JOptionPane.showMessageDialog(this, "No se pudo buscar el cliente. Intente nuevamente.",
                    "Buscar cliente", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Cliente elegirClienteVenta(List<Cliente> clientes) {
        List<NPagoCuentaCorriente.ClienteCC> opciones = new ArrayList<>();
        for (Cliente c : clientes) {
            opciones.add(new NPagoCuentaCorriente.ClienteCC(c, null));
        }
        String aclaracion = (clientes.size() == 50 ? "Hay muchas coincidencias (se muestran 50). " : "Se encontraron "
                + clientes.size() + " coincidencias. ") + "Eleg\u00ed el cliente de la venta:";
        NPagoCuentaCorriente.ClienteCC elegido = DialogosPagoCC.elegirCliente(this, opciones,
                "Clientes encontrados", aclaracion);
        return elegido == null ? null : elegido.cliente;
    }

    private boolean cargandoClienteVenta;

    private void cargarClienteVenta(Cliente c) {
        cargandoClienteVenta = true;
        try {
            clienteVenta = c;
            txtCuitCliente.setText(c.getCuit());
            txtNombreCliente.setText(c.getRazonSocial());
            txtDomCliente.setText(c.getDomicilio());
            seleccionarCondicionVenta(c.getIdCondIva());
            txtDomCliente.setEditable(false);
            cbCondIvaMp.setEnabled(false);
            if (esResponsableInscripto()) {
                seleccionarFacturaA();
            } else {
                seleccionarFacturaB();
            }
        } finally {
            cargandoClienteVenta = false;
        }
        actualizarBotonesVenta();
    }

    private void seleccionarCondicionVenta(int idCondIva) {
        for (int i = 0; i < cbCondIvaMp.getItemCount(); i++) {
            if (cbCondIvaMp.getItemAt(i).getIdCondIva() == idCondIva) {
                cbCondIvaMp.setSelectedIndex(i);
                return;
            }
        }
    }

    private boolean esResponsableInscripto() {
        CondIVA cond = (CondIVA) cbCondIvaMp.getSelectedItem();
        return cond != null && "Responsable Inscripto".equals(cond.getDescripcion());
    }

    private void configurarBusquedaClienteVenta() {
        txtCuitCliente.getDocument().addDocumentListener(cambioClienteVenta(txtNombreCliente));
        txtNombreCliente.getDocument().addDocumentListener(cambioClienteVenta(txtCuitCliente));
        txtCuitCliente.addActionListener(e -> BuscarClienteV());
        txtNombreCliente.addActionListener(e -> BuscarClienteV());
        txtCuitCliente.setToolTipText("Escrib\u00ed el CUIT/CUIL y toc\u00e1 Buscar (o Enter)");
        txtNombreCliente.setToolTipText("Escrib\u00ed el nombre o la raz\u00f3n social (o parte) y toc\u00e1 Buscar (o Enter)");
    }

    private javax.swing.event.DocumentListener cambioClienteVenta(javax.swing.JTextField otroCampo) {
        return new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                soltarClienteVenta(otroCampo);
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                soltarClienteVenta(otroCampo);
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
            }
        };
    }

    private void soltarClienteVenta(javax.swing.JTextField otroCampo) {
        if (cargandoClienteVenta || clienteVenta == null) {
            return;
        }
        clienteVenta = null;
        javax.swing.SwingUtilities.invokeLater(() -> {
            if (clienteVenta == null) {
                cargandoClienteVenta = true;
                try {
                    txtDomCliente.setText("");
                    otroCampo.setText("");
                } finally {
                    cargandoClienteVenta = false;
                }
            }
        });
        txtDomCliente.setEditable(true);
        cbCondIvaMp.setEnabled(true);
        habilitarFacturas();
        actualizarBotonesVenta();
    }

    private void habilitarFacturas() {
        boolean conCliente = clienteVenta != null;
        boolean ri = conCliente && esResponsableInscripto();
        factA.setEnabled(!conCliente || ri);
        factB.setEnabled(!conCliente || !ri);
        factX.setEnabled(true);
        for (JButton boton : new JButton[]{factA, factB}) {
            if (!boton.isEnabled()) {
                boton.setBackground(new Color(225, 225, 225));
                boton.setForeground(new Color(150, 150, 150));
            }
        }
    }

    private void cbMpVentasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbMpVentasActionPerformed
        MetodoPago mp = (MetodoPago) cbMpVentas.getSelectedItem();

        if (mp == null) {
            return;
        }

        String descripcion = mp.getDescripcion();

        if (!NPagoCuentaCorriente.permiteCuotas(descripcion)) {
            txtCuotas.setText("");
            txtCuotas.setEnabled(false);
            esCuota = false;
            lblNotaCuotasMP.setText("Se habilitan seg\u00fan el m\u00e9todo de pago.");
        } else {
            txtCuotas.setEnabled(true);
            esCuota = true;
            lblNotaCuotasMP.setText("Opcional: vac\u00edo = 1 pago (de 1 a 12).");
        }
        calcularDescuento();
        calcularIVA();
        determinarCondicionIva();
    }//GEN-LAST:event_cbMpVentasActionPerformed

    private void AgregarCliMPActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AgregarCliMPActionPerformed
        Cliente cliente;
        try {
            cliente = new NCliente().crearDesdeVenta(txtCuitCliente.getText(), txtNombreCliente.getText(),
                    txtDomCliente.getText(), (CondIVA) cbCondIvaMp.getSelectedItem());
        } catch (IllegalArgumentException | Datos.DCliente.CuitDuplicado ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Alta de cliente", JOptionPane.WARNING_MESSAGE);
            return;
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "No se pudo registrar el cliente. Intente nuevamente.",
                    "Alta de cliente", JOptionPane.ERROR_MESSAGE);
            return;
        }
        txtCuitCliente.setText(cliente.getCuit());
        JOptionPane.showMessageDialog(this, "Cliente registrado correctamente.");
        BuscarClienteV();
    }//GEN-LAST:event_AgregarCliMPActionPerformed

    private void cancelarMP1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cancelarMP1ActionPerformed
        metodoPago.setVisible(false);
        ventasPanel.setVisible(true);
    }//GEN-LAST:event_cancelarMP1ActionPerformed

    private void btnCancelarPCCActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarPCCActionPerformed
        limpiarPagos();
    }//GEN-LAST:event_btnCancelarPCCActionPerformed

    private void btnBuscarPCCActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarPCCActionPerformed
        buscarClientePagos();
    }//GEN-LAST:event_btnBuscarPCCActionPerformed

    private void cbMetodosPagosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbMetodosPagosActionPerformed
        actualizarFormaDePago();
    }//GEN-LAST:event_cbMetodosPagosActionPerformed

    private void cbDescuentoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbDescuentoActionPerformed
        recalcularPago();
    }//GEN-LAST:event_cbDescuentoActionPerformed

    private void formateartablaListaCC() {
        tablaListaCC.setRowSorter(null);
        tablaListaCC.getColumnModel().getColumn(0).setPreferredWidth(250);
        tablaListaCC.getColumnModel().getColumn(1).setPreferredWidth(155);
        tablaListaCC.getColumnModel().getColumn(2).setPreferredWidth(150);
        tablaListaCC.getColumnModel().getColumn(3).setPreferredWidth(160);
        tablaListaCC.getColumnModel().getColumn(4).setPreferredWidth(240);
        tablaListaCC.getColumnModel().getColumn(5).setPreferredWidth(150);
        tablaListaCC.setRowHeight(30);
        DefaultTableCellRenderer centro = new DefaultTableCellRenderer();
        centro.setHorizontalAlignment(SwingConstants.CENTER);
        tablaListaCC.getColumnModel().getColumn(0).setCellRenderer(centro);
        tablaListaCC.getColumnModel().getColumn(1).setCellRenderer(centro);
        tablaListaCC.getColumnModel().getColumn(2).setCellRenderer(centro);
        tablaListaCC.getColumnModel().getColumn(3).setCellRenderer(centro);
        tablaListaCC.getColumnModel().getColumn(4).setCellRenderer(centro);
        tablaListaCC.getColumnModel().getColumn(5).setCellRenderer(centro);
    }
    private void btnADetalleCCActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnADetalleCCActionPerformed

        int fila = tablaListaCC.getSelectedRow();

        if (fila == -1) {
            JOptionPane.showMessageDialog(this,
                    "Debe seleccionar una cuenta corriente");
            return;
        }

        ListaPanel.setVisible(false);
        verDetallePanel.setVisible(true);
        clienteDetalleCC = null;
        String rs = tablaListaCC.getValueAt(fila, 0).toString();
        txtNomCC.setText(rs);

        try {

            String cuit = tablaListaCC.getValueAt(fila, 2).toString();

            Cliente cliente = new NCliente().select(cuit);

            if (cliente != null) {
                this.actual = cliente;
                clienteDetalleCC = cliente;
                cargarCardsVentas(cliente.getIdCliente());
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }//GEN-LAST:event_btnADetalleCCActionPerformed

    private void cargarCardsVentas(int idCliente) {

        tarjetaDetalle.removeAll();
        tarjetaDetalle.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 10));

        List<NPagoCuentaCorriente.VentaPendiente> ventas;
        try {
            ventas = nPagoCC.ventasPendientes(idCliente);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cuenta corriente", JOptionPane.ERROR_MESSAGE);
            ventas = new ArrayList<>();
        }

        if (ventas.isEmpty()) {
            JLabel vacio = new JLabel("El cliente no tiene ventas pendientes de pago.");
            vacio.setFont(new Font("Segoe UI", Font.PLAIN, 16));
            vacio.setForeground(Color.WHITE);
            vacio.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            tarjetaDetalle.add(vacio);
        }
        for (NPagoCuentaCorriente.VentaPendiente v : ventas) {
            tarjetaDetalle.add(crearCardVenta(v.venta, v.cantidadProductos()));
        }
        txtSaldoT.setText(formatoPesos(NPagoCuentaCorriente.subtotal(ventas)));

        int columnas = Math.max(1, (ScrollDetalle.getViewport().getWidth() - 10) / 302);
        int filas = (int) Math.ceil(Math.max(1, ventas.size()) / (double) columnas);
        tarjetaDetalle.setPreferredSize(new Dimension(10, filas * 150 + 10));
        tarjetaDetalle.revalidate();
        tarjetaDetalle.repaint();
    }

    private final NPagoCuentaCorriente nPagoCC = new NPagoCuentaCorriente();
    private NPagoCuentaCorriente.ClienteCC pccCliente;
    private List<NPagoCuentaCorriente.VentaPendiente> pccVentas = new ArrayList<>();
    private double pccSubtotal;
    private double pccDescuentos;
    private NPagoCuentaCorriente.Calculo pccCalculo;

    private void configurarPagosCC() {
        lblDomicilioPCC.setEditable(false);
        lblCondIVAPCC.setEditable(false);
        txtTotalPCC.setEditable(false);
        txtTotalPCC.setFocusable(false);

        ((javax.swing.text.AbstractDocument) txtCuotasPCC.getDocument()).setDocumentFilter(new javax.swing.text.DocumentFilter() {
            private boolean valido(String texto) {
                if (texto.isEmpty()) {
                    return true;
                }
                if (!texto.matches("[0-9]{1,2}")) {
                    return false;
                }
                int n = Integer.parseInt(texto);
                return n >= 1 && n <= NPagoCuentaCorriente.CUOTAS_MAXIMAS;
            }

            private String resultado(FilterBypass fb, int offset, int largo, String nuevoTexto) throws javax.swing.text.BadLocationException {
                String actualTxt = fb.getDocument().getText(0, fb.getDocument().getLength());
                return actualTxt.substring(0, offset) + (nuevoTexto == null ? "" : nuevoTexto) + actualTxt.substring(offset + largo);
            }

            @Override
            public void insertString(FilterBypass fb, int offset, String texto, javax.swing.text.AttributeSet attr) throws javax.swing.text.BadLocationException {
                if (valido(resultado(fb, offset, 0, texto))) {
                    super.insertString(fb, offset, texto, attr);
                } else {
                    java.awt.Toolkit.getDefaultToolkit().beep();
                }
            }

            @Override
            public void replace(FilterBypass fb, int offset, int largo, String texto, javax.swing.text.AttributeSet attrs) throws javax.swing.text.BadLocationException {
                if (valido(resultado(fb, offset, largo, texto))) {
                    super.replace(fb, offset, largo, texto, attrs);
                } else {
                    java.awt.Toolkit.getDefaultToolkit().beep();
                }
            }
        });
        txtCuotasPCC.setToolTipText("De 1 a " + NPagoCuentaCorriente.CUOTAS_MAXIMAS + " cuotas");
        txtCuotasPCC.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                recalcularPago();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                recalcularPago();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                recalcularPago();
            }
        });

        txtRazonSocialPCC.addActionListener(e -> buscarClientePagos());
        txtCuitPCC.addActionListener(e -> buscarClientePagos());
        limpiarPagos();
    }

    private void buscarClientePagos() {
        String rs = txtRazonSocialPCC.getText().trim();
        String cuit = txtCuitPCC.getText().trim();
        if (rs.isEmpty() && cuit.replaceAll("[^0-9]", "").isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingresá la razón social/nombre o el CUIT-CUIL del cliente.",
                    "Buscar cuenta corriente", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            List<NPagoCuentaCorriente.ClienteCC> encontrados = nPagoCC.buscar(rs, cuit);
            NPagoCuentaCorriente.ClienteCC elegido;
            if (encontrados.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No se encontró ninguna cuenta corriente activa con esos datos.",
                        "Buscar cuenta corriente", JOptionPane.INFORMATION_MESSAGE);
                return;
            } else if (encontrados.size() == 1) {
                elegido = encontrados.get(0);
            } else {
                elegido = DialogosPagoCC.elegirCliente(this, encontrados);
                if (elegido == null) {
                    return;
                }
            }
            cargarClientePagos(elegido);
            limpiarInfoPago();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Buscar cuenta corriente", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarClientePagos(NPagoCuentaCorriente.ClienteCC c) {
        pccCliente = c;
        txtRazonSocialPCC.setText(c.cliente.getRazonSocial());
        txtCuitPCC.setText(c.cliente.getCuit());
        lblDomicilioPCC.setText(c.cliente.getDomicilio());
        lblCondIVAPCC.setText(c.condicionIva);
        try {
            pccVentas = nPagoCC.ventasPendientes(c.cliente.getIdCliente());
        } catch (Exception ex) {
            pccVentas = new ArrayList<>();
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Ventas del cliente", JOptionPane.ERROR_MESSAGE);
        }
        pccSubtotal = NPagoCuentaCorriente.subtotal(pccVentas);
        pccDescuentos = NPagoCuentaCorriente.descuentos(pccVentas);
        lblVentasTotalesValorPCC.setText(String.valueOf(pccVentas.size()));
        lblDescuentoValorPCC.setText(formatoPesos(pccDescuentos));
        if (pccVentas.isEmpty()) {
            JOptionPane.showMessageDialog(this, c.cliente.getRazonSocial() + " no tiene ventas pendientes de pago.",
                    "Gestión de pagos", JOptionPane.INFORMATION_MESSAGE);
        }
        recalcularPago();
    }

    private void actualizarFormaDePago() {
        boolean cuotas = NPagoCuentaCorriente.permiteCuotas(metodoPagoSeleccionadoTexto());
        txtCuotasPCC.setEnabled(cuotas);
        lblInteresesPCC.setEnabled(cuotas);
        lblValorCuotaPCC.setEnabled(cuotas);
        if (!cuotas && !txtCuotasPCC.getText().isEmpty()) {
            txtCuotasPCC.setText("");
        }
        recalcularPago();
    }

    private String metodoPagoSeleccionadoTexto() {
        return cbMetodosPagos.getSelectedIndex() > 0 ? String.valueOf(cbMetodosPagos.getSelectedItem()) : null;
    }

    private Modelos.MetodoPago metodoPagoSeleccionado() {
        int i = cbMetodosPagos.getSelectedIndex();
        if (i <= 0 || listaMetodosPagoGlobal == null || i - 1 >= listaMetodosPagoGlobal.size()) {
            return null;
        }
        return listaMetodosPagoGlobal.get(i - 1);
    }

    private void recalcularPago() {
        if (lblSubTotalValorPCC == null) {
            return;
        }
        boolean enCuotas = txtCuotasPCC.isEnabled();
        int cuotas = 1;
        if (enCuotas && !txtCuotasPCC.getText().isEmpty()) {
            cuotas = Integer.parseInt(txtCuotasPCC.getText());
        }
        pccCalculo = NPagoCuentaCorriente.calcular(pccSubtotal, pccDescuentos, cbDescuento.isSelected(), enCuotas, cuotas);

        lblSubTotalValorPCC.setText(formatoPesos(pccCalculo.base));
        lblSubTotalValorPCC.setToolTipText(cbDescuento.isSelected() ? "Subtotal con descuentos"
                : "Subtotal sin descuentos (se suman " + formatoPesos(pccDescuentos) + ")");
        if (pccCalculo.cuotas > 1) {
            lblInteresesPCC.setText(formatoPesos(pccCalculo.intereses) + "  ("
                    + String.format(Locale.US, "%.1f", pccCalculo.recargo() * 100).replace('.', ',') + " %)");
        } else {
            lblInteresesPCC.setText(formatoPesos(0));
        }
        lblValorCuotaPCC.setText(pccCalculo.cuotas + " x " + formatoPesos(pccCalculo.valorCuota));
        txtTotalPCC.setText(formatoPesos(pccCalculo.total));
    }

    private void limpiarPagos() {
        pccCliente = null;
        pccVentas = new ArrayList<>();
        pccSubtotal = 0;
        pccDescuentos = 0;
        txtRazonSocialPCC.setText("");
        txtCuitPCC.setText("");
        lblDomicilioPCC.setText("");
        lblCondIVAPCC.setText("");
        lblVentasTotalesValorPCC.setText("0");
        lblDescuentoValorPCC.setText(formatoPesos(0));
        limpiarInfoPago();
    }

    private void limpiarInfoPago() {
        if (cbMetodosPagos.getItemCount() > 0) {
            cbMetodosPagos.setSelectedIndex(0);
        }
        txtCuotasPCC.setText("");
        cbDescuento.setSelected(true);
        actualizarFormaDePago();
    }

    private void verDetalleDesdePagos() {
        if (pccCliente == null) {
            JOptionPane.showMessageDialog(this, "Primero buscá una cuenta corriente.", "Ver detalle",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        btnAListasActionPerformed(null);
        ListaPanel.setVisible(false);
        verDetallePanel.setVisible(true);
        actual = pccCliente.cliente;
        txtNomCC.setText(actual.getRazonSocial());
        cargarCardsVentas(actual.getIdCliente());
    }

    private void cobrarDesdeDetalle() {
        if (actual == null) {
            JOptionPane.showMessageDialog(this, "No hay ninguna cuenta corriente seleccionada.", "Cobrar",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        verDetallePanel.setVisible(false);
        btnAPagosActionPerformed(null);
        cargarClientePagos(new NPagoCuentaCorriente.ClienteCC(actual, nPagoCC.condicionIva(actual)));
        limpiarInfoPago();
    }

    private void confirmarPagoCC() {
        if (pccCliente == null) {
            JOptionPane.showMessageDialog(this, "Buscá la cuenta corriente que va a pagar.", "Confirmar pago",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (pccVentas.isEmpty()) {
            JOptionPane.showMessageDialog(this, "El cliente no tiene ventas pendientes de pago.", "Confirmar pago",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        Modelos.MetodoPago mp = metodoPagoSeleccionado();
        if (mp == null) {
            JOptionPane.showMessageDialog(this, "Seleccioná un método de pago.", "Confirmar pago",
                    JOptionPane.WARNING_MESSAGE);
            cbMetodosPagos.requestFocus();
            return;
        }
        if (txtCuotasPCC.isEnabled() && txtCuotasPCC.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingresá la cantidad de cuotas (de 1 a "
                    + NPagoCuentaCorriente.CUOTAS_MAXIMAS + ").", "Confirmar pago", JOptionPane.WARNING_MESSAGE);
            txtCuotasPCC.requestFocus();
            return;
        }
        recalcularPago();
        NPagoCuentaCorriente.Calculo calc = pccCalculo;
        boolean conDescuento = cbDescuento.isSelected();
        String cuotasTxt = calc.cuotas > 1
                ? calc.cuotas + " cuotas de " + formatoPesos(calc.valorCuota)
                : "1 pago";
        String descTxt = conDescuento
                ? "Aplicados (" + formatoPesos(pccDescuentos) + ")"
                : "No aplicados (+" + formatoPesos(pccDescuentos) + ")";
        if (!DialogosPagoCC.confirmarPago(this, pccCliente.cliente.getRazonSocial(), pccVentas.size(),
                mp.getDescripcion(), cuotasTxt, descTxt, conDescuento, formatoPesos(calc.base),
                formatoPesos(calc.intereses), formatoPesos(calc.total))) {
            return;
        }

        Date fechaPago = new Date();
        byte[] pdf;
        try {
            pdf = Utilidades.GeneradorPDFPagoCC.generar(pccCliente, mp.getDescripcion(), pccVentas, calc,
                    conDescuento, pccDescuentos, fechaPago, 0);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "No se pudo generar el resumen, el pago NO se registró.\n" + ex.getMessage(),
                    "Confirmar pago", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int idPago;
        try {
            idPago = nPagoCC.registrar(pccCliente.cliente, mp.getIdMetodoPago(), pccVentas, calc, conDescuento);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Confirmar pago", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (idPago > 0) {
            try {
                pdf = Utilidades.GeneradorPDFPagoCC.generar(pccCliente, mp.getDescripcion(), pccVentas, calc,
                        conDescuento, pccDescuentos, fechaPago, idPago);
            } catch (Exception ignorada) {
            }
        }
        File archivo = guardarResumenPago(pdf, pccCliente.cliente.getRazonSocial(), fechaPago, idPago);
        if (archivo != null) {
            Utilidades.AbrirArchivo.abrirOAvisar(this, archivo);
            JOptionPane.showMessageDialog(this, "Pago registrado correctamente.\nResumen guardado en:\n"
                    + archivo.getAbsolutePath(), "Pago registrado", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "El pago #" + idPago
                    + " se registr\u00f3. El resumen no se guard\u00f3.",
                    "Resumen del pago", JOptionPane.WARNING_MESSAGE);
        }
        limpiarPagos();
    }

    /**
     * Publica el resumen de un cobro ya confirmado.
     */
    private File guardarResumenPago(byte[] pdf, String razonSocial, Date fecha, int idPago) {
        String nombre = "Pago_" + idPago + "_" + (razonSocial == null ? "cliente" : razonSocial.replaceAll("[^A-Za-z0-9áéíóúÁÉÍÓÚñÑ]+", "_"))
                + "_" + new java.text.SimpleDateFormat("yyyy-MM-dd_HH-mm-ss").format(fecha) + ".pdf";
        File documentos = new File(System.getProperty("user.home"), "Documents");
        File carpeta = new File(documentos.isDirectory() ? documentos : new File(System.getProperty("user.home")),
                "AMPADMIN" + File.separator + "Pagos");
        File destino = new File(carpeta, nombre);
        while (true) {
            try {
                if (destino.getParentFile() != null) {
                    destino.getParentFile().mkdirs();
                }
                Utilidades.ComprobanteVentaPdf.publicar(destino.toPath(), pdf);
                return destino;
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "El pago se registró, pero no se pudo guardar el resumen en:\n"
                        + destino.getAbsolutePath() + "\nElegí otra ubicación.", "Resumen del pago",
                        JOptionPane.WARNING_MESSAGE);
            }
            JFileChooser fc = new JFileChooser();
            fc.setDialogTitle("Guardar resumen del pago");
            fc.setSelectedFile(new File(nombre));
            fc.setFileFilter(new FileNameExtensionFilter("PDF", "pdf"));
            if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
                return null;
            }
            destino = fc.getSelectedFile();
            if (!destino.getName().toLowerCase(Locale.ROOT).endsWith(".pdf")) {
                destino = new File(destino.getParentFile(), destino.getName() + ".pdf");
            }
        }
    }

    private void mostrarDetalleVenta(Venta venta) {
        try {
            List<DetalleVenta> detalles = new NDetalleVenta().listarPorVenta(venta.getIdVenta());

            lblNumVentaDCC.setText("Venta #" + venta.getNumVenta());
            lblFechaDCC.setText(venta.getFecha() == null ? "-"
                    : new java.text.SimpleDateFormat("dd-MM-yyyy").format(venta.getFecha()));
            lblClienteDCC.setText(nombreCliente(venta.getIdCliente()));
            lblVendedorDCC.setText(nombreVendedor(venta.getIdVendedor()));
            lblMPDCC.setText(nombreMetodoPago(venta.getIdMetodoPago()));
            lblTotalDCC.setText(formatoPesos(venta.getTotal()));

            jScrollPane7.setViewportView(crearListaProductos(detalles));
            jScrollPane7.getVerticalScrollBar().setUnitIncrement(16);
            javax.swing.SwingUtilities.invokeLater(() -> jScrollPane7.getVerticalScrollBar().setValue(0));

            DetalleCCVenta.pack();
            DetalleCCVenta.setLocationRelativeTo(this);
            DetalleCCVenta.setVisible(true);
            DetalleCCVenta.toFront();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "No se pudo cargar el detalle de la venta: " + ex.getMessage(),
                    "Detalle de venta", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel crearListaProductos(List<DetalleVenta> detalles) {
        JPanel lista = new JPanel();
        lista.setLayout(new BoxLayout(lista, BoxLayout.Y_AXIS));
        lista.setBackground(Color.WHITE);

        if (detalles == null || detalles.isEmpty()) {
            JLabel vacio = new JLabel("La venta no tiene productos cargados");
            vacio.setFont(new Font("Segoe UI", Font.ITALIC, 15));
            vacio.setForeground(new Color(120, 120, 120));
            vacio.setBorder(BorderFactory.createEmptyBorder(15, 12, 15, 12));
            lista.add(vacio);
            return lista;
        }

        DProducto dProducto = new DProducto();
        boolean par = false;
        for (DetalleVenta d : detalles) {
            String descripcion;
            try {
                Producto p = dProducto.buscarPorId(d.getIdProducto());
                descripcion = p != null ? p.getDescripcion() : "Producto #" + d.getIdProducto();
            } catch (Exception ex) {
                descripcion = "Producto #" + d.getIdProducto();
            }

            JPanel fila = new JPanel(new BorderLayout(10, 0));
            fila.setBackground(par ? new Color(244, 247, 251) : Color.WHITE);
            fila.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(225, 225, 225)),
                    BorderFactory.createEmptyBorder(8, 12, 8, 12)));
            fila.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel lblDesc = new JLabel("<html>" + escaparHtml(descripcion) + "</html>");
            lblDesc.setFont(new Font("Segoe UI", Font.PLAIN, 15));
            lblDesc.setForeground(new Color(40, 40, 40));

            JLabel lblCant = new JLabel("x" + d.getCantidad());
            lblCant.setFont(new Font("Segoe UI", Font.BOLD, 15));
            lblCant.setForeground(new Color(13, 29, 81));
            lblCant.setHorizontalAlignment(SwingConstants.CENTER);
            lblCant.setPreferredSize(new Dimension(60, 22));

            float importe = d.getImporte() > 0 ? d.getImporte() : d.getPrecioUnitario() * d.getCantidad();
            JLabel lblImporte = new JLabel(formatoPesos(importe));
            lblImporte.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            lblImporte.setForeground(new Color(90, 90, 90));
            lblImporte.setHorizontalAlignment(SwingConstants.RIGHT);
            lblImporte.setPreferredSize(new Dimension(110, 22));

            JPanel derecha = new JPanel(new BorderLayout());
            derecha.setOpaque(false);
            derecha.add(lblCant, BorderLayout.WEST);
            derecha.add(lblImporte, BorderLayout.EAST);

            fila.add(lblDesc, BorderLayout.CENTER);
            fila.add(derecha, BorderLayout.EAST);
            fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, fila.getPreferredSize().height));
            lista.add(fila);
            par = !par;
        }

        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.setBackground(Color.WHITE);
        contenedor.add(lista, BorderLayout.NORTH);
        return contenedor;
    }

    private String nombreCliente(int idCliente) {
        try {
            for (Cliente c : new NCliente().listar()) {
                if (c.getIdCliente() == idCliente) {
                    return c.getRazonSocial();
                }
            }
        } catch (Exception ignorada) {
        }
        String enPantalla = txtNomCC.getText();
        return enPantalla == null || enPantalla.isBlank() ? "-" : enPantalla;
    }

    private String nombreVendedor(int idVendedor) {
        try {
            Usuario u = new Negocio.NUsuario().buscarPorId(idVendedor);
            if (u != null) {
                return u.getUsuario();
            }
        } catch (Exception ignorada) {
        }
        return "-";
    }

    private String nombreMetodoPago(int idMetodoPago) {
        try {
            for (MetodoPago mp : new NMetodoPago().GetList()) {
                if (mp.getIdMetodoPago() == idMetodoPago) {
                    return mp.getDescripcion();
                }
            }
        } catch (Exception ignorada) {
        }
        return "-";
    }

    private static String formatoPesos(double valor) {
        return "$" + String.format(Locale.US, "%,.2f", valor).replace(",", "X").replace(".", ",").replace("X", ".");
    }

    private static String escaparHtml(String texto) {
        return texto == null ? "" : texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private JPanel crearCardVenta(Venta venta, int cantidadProductos) {

        JPanel card = new JPanel(new BorderLayout());
        card.setPreferredSize(new Dimension(292, 140));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(51, 51, 51));
        header.setPreferredSize(new Dimension(280, 35));
        header.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));

        JLabel lblVenta = new JLabel("Venta #" + venta.getNumVenta());
        lblVenta.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblVenta.setForeground(Color.WHITE);
        header.add(lblVenta, BorderLayout.WEST);

        JPanel contenido = new JPanel();
        contenido.setBackground(Color.WHITE);
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        String fecha = venta.getFecha() == null ? "-"
                : new java.text.SimpleDateFormat("dd-MM-yyyy").format(venta.getFecha());
        contenido.add(filaCardVenta("Fecha", fecha));
        contenido.add(Box.createVerticalStrut(4));
        contenido.add(filaCardVenta("Productos", String.valueOf(cantidadProductos)));
        contenido.add(Box.createVerticalStrut(6));

        JSeparator separador = new JSeparator();
        separador.setForeground(new Color(225, 225, 225));
        separador.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        separador.setAlignmentX(Component.LEFT_ALIGNMENT);
        contenido.add(separador);
        contenido.add(Box.createVerticalStrut(6));

        JPanel panelInferior = new JPanel(new BorderLayout(10, 0));
        panelInferior.setBackground(Color.WHITE);
        panelInferior.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSubtotal = new JLabel("<html><span style='color:#777777;font-size:10px'>Subtotal</span>&nbsp; "
                + formatoPesos(venta.getTotal()) + "</html>");
        lblSubtotal.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblSubtotal.setForeground(new Color(13, 29, 81));

        JButton btnVer = new JButton("Ver");
        btnVer.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnVer.setBackground(new Color(40, 80, 108));
        btnVer.setForeground(Color.WHITE);
        btnVer.setBorderPainted(false);
        btnVer.setFocusPainted(false);
        btnVer.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnVer.setPreferredSize(new Dimension(70, 28));
        btnVer.addActionListener(e -> mostrarDetalleVenta(venta));

        panelInferior.add(lblSubtotal, BorderLayout.CENTER);
        panelInferior.add(btnVer, BorderLayout.EAST);
        panelInferior.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        contenido.add(panelInferior);

        card.add(header, BorderLayout.NORTH);
        card.add(contenido, BorderLayout.CENTER);
        return card;
    }

    private JPanel filaCardVenta(String dato, String valor) {
        JPanel fila = new JPanel(new BorderLayout());
        fila.setBackground(Color.WHITE);
        fila.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblDato = new JLabel(dato);
        lblDato.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblDato.setForeground(new Color(110, 110, 110));

        JLabel lblValor = new JLabel(valor);
        lblValor.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblValor.setForeground(new Color(40, 40, 40));

        fila.add(lblDato, BorderLayout.WEST);
        fila.add(lblValor, BorderLayout.EAST);
        fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, fila.getPreferredSize().height));
        return fila;
    }

    private void btnAVolverActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAVolverActionPerformed
        txtSaldoT.setText("");
        btnAListasActionPerformed(null);
    }//GEN-LAST:event_btnAVolverActionPerformed

    private void btnAExportarbtnExportarCliente(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAExportarbtnExportarCliente
        descargarBoletasCuentaCorriente();
    }//GEN-LAST:event_btnAExportarbtnExportarCliente

    private Cliente clienteDetalleCC;

    /** Datos de una venta pendiente, ya leídos, para armar su boleta. */
    private record BoletaPendiente(Venta venta, List<DetalleVenta> detalles, double descuento,
            String vendedor, String metodoPago) {
    }

    /**
     * Descarga en un solo PDF las boletas de todas las ventas pendientes de pago del cliente
     * (las que se ven en "Ventas del Cliente"), una por página.
     */
    private void descargarBoletasCuentaCorriente() {
        Cliente cliente = clienteDetalleCC;
        if (cliente == null) {
            JOptionPane.showMessageDialog(this, "No hay una cuenta corriente seleccionada.",
                    "Descargar boletas", JOptionPane.WARNING_MESSAGE);
            return;
        }
        List<NPagoCuentaCorriente.VentaPendiente> ventas;
        try {
            ventas = nPagoCC.ventasPendientes(cliente.getIdCliente());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "No se pudieron leer las ventas del cliente.\n" + ex.getMessage(),
                    "Descargar boletas", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (ventas.isEmpty()) {
            JOptionPane.showMessageDialog(this, cliente.getRazonSocial() + " no tiene ventas pendientes de pago.",
                    "Descargar boletas", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String nombreCliente = cliente.getRazonSocial() == null ? "cliente"
                : cliente.getRazonSocial().trim().replaceAll("[^A-Za-z0-9áéíóúÁÉÍÓÚñÑ]+", "_");
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Descargar boletas pendientes");
        chooser.setFileFilter(new FileNameExtensionFilter("PDF", "pdf"));
        chooser.setSelectedFile(new File("Boletas_" + nombreCliente + "_"
                + new java.text.SimpleDateFormat("yyyy-MM-dd").format(new Date()) + ".pdf"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File elegido = chooser.getSelectedFile();
        if (!elegido.getName().toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            elegido = new File(elegido.getAbsolutePath() + ".pdf");
        }
        if (elegido.exists()) {
            int r = JOptionPane.showConfirmDialog(this, "Ya existe " + elegido.getName() + ". ¿Querés reemplazarlo?",
                    "Descargar boletas", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (r != JOptionPane.YES_OPTION) {
                return;
            }
        }
        final File archivo = elegido;
        final List<NPagoCuentaCorriente.VentaPendiente> pendientes = ventas;

        btnAExportar.setEnabled(false);
        setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));
        new SwingWorker<Integer, Void>() {
            @Override
            protected Integer doInBackground() throws Exception {
                MNegocio negocio = new NNegocio().obtenerParaComprobante();
                String condicionIva = nPagoCC.condicionIva(cliente);
                NDetalleVenta nDetalle = new NDetalleVenta();
                List<BoletaPendiente> boletas = new ArrayList<>();
                for (NPagoCuentaCorriente.VentaPendiente p : pendientes) {
                    Venta v = p.venta;
                    boletas.add(new BoletaPendiente(v, nDetalle.listarPorVentaOFallar(v.getIdVenta()), p.descuento,
                            nombreVendedor(v.getIdVendedor()), nombreMetodoPago(v.getIdMetodoPago())));
                }
                java.nio.file.Path destino = archivo.toPath();
                java.nio.file.Path temporal = java.nio.file.Files.createTempFile(
                        destino.toAbsolutePath().getParent(), ".ampadmin-boletas-", ".pdf");
                java.nio.file.Files.delete(temporal);
                try {
                    Utilidades.ComprobanteVentaPdf.guardar(temporal, documento -> {
                        boolean primera = true;
                        for (BoletaPendiente b : boletas) {
                            if (!primera) {
                                documento.newPage();
                            }
                            primera = false;
                            escribirComprobante(documento, b.venta(), cliente, b.vendedor(), b.metodoPago(),
                                    b.detalles(), b.descuento(), condicionIva, false, negocio,
                                    "Venta #" + b.venta().getNumVenta() + "  ·  Pendiente de pago");
                        }
                    });
                    java.nio.file.Files.move(temporal, destino, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                } finally {
                    java.nio.file.Files.deleteIfExists(temporal);
                }
                return boletas.size();
            }

            @Override
            protected void done() {
                btnAExportar.setEnabled(true);
                setCursor(java.awt.Cursor.getDefaultCursor());
                try {
                    int cantidad = get();
                    JOptionPane.showMessageDialog(PPanelAMP.this, "Se descargaron " + cantidad
                            + (cantidad == 1 ? " boleta" : " boletas") + " de " + cliente.getRazonSocial()
                            + " en:\n" + archivo.getAbsolutePath(), "Descargar boletas", JOptionPane.INFORMATION_MESSAGE);
                    Utilidades.AbrirArchivo.abrirOAvisar(PPanelAMP.this, archivo);
                } catch (Exception ex) {
                    Throwable causa = ex.getCause() == null ? ex : ex.getCause();
                    logger.log(java.util.logging.Level.WARNING, "No se pudieron descargar las boletas.", causa);
                    JOptionPane.showMessageDialog(PPanelAMP.this, "No se pudieron descargar las boletas.\n"
                            + causa.getMessage(), "Descargar boletas", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void btnACobrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnACobrarActionPerformed
        cobrarDesdeDetalle();
    }//GEN-LAST:event_btnACobrarActionPerformed

    private void txtFiltroRSActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtFiltroRSActionPerformed
        btnFiltrarActionPerformed(evt);
    }//GEN-LAST:event_txtFiltroRSActionPerformed

    private void BuscarDescVActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BuscarDescVActionPerformed
        buscarProductoVenta();
    }//GEN-LAST:event_BuscarDescVActionPerformed

    private void abrirBuscadorProductosV() {
        cargarTablaProductosV();
        formatearTablaProductosV();

        cargarCbRubroV();

        PBuscarProductoV.setLocationRelativeTo(null);
        PBuscarProductoV.setVisible(true);
    }

    private void buscarProductoVenta() {
        String codigo = txtCodV.getText().trim();
        if (codigo.equalsIgnoreCase("PROMO")) {
            codigo = "";
        }
        String descripcion = txtDescV.getText().trim();
        if (codigo.isEmpty() && descripcion.isEmpty()) {
            abrirBuscadorProductosV();
            return;
        }
        try {
            List<Modelos.Promocion> promos = codigo.isEmpty() ? promocionesParaVenta(descripcion) : List.of();
            List<Producto> encontrados;
            try {
                encontrados = soloPalabrasDePromo(descripcion) && codigo.isEmpty()
                        ? List.of() : new NProducto().buscarParaVenta(codigo, descripcion);
            } catch (Exception ex) {
                if (promos.isEmpty()) {
                    throw ex;
                }
                encontrados = List.of();
            }
            if (encontrados.isEmpty() && promos.isEmpty()) {
                JOptionPane.showMessageDialog(this, descripcion.isEmpty()
                        ? "No existe un producto con el c\u00f3digo " + codigo + "."
                        : "No se encontr\u00f3 ning\u00fan producto ni promoci\u00f3n con esos datos.",
                        "Buscar producto", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            if (encontrados.isEmpty() && promos.size() == 1) {
                cargarPromocionVenta(promos.get(0));
                return;
            }
            if (encontrados.size() == 1 && promos.isEmpty()) {
                cargarProductoVenta(encontrados.get(0));
                return;
            }
            NumberFormat moneda = NumberFormat.getCurrencyInstance(new Locale("es", "AR"));
            List<Object> opciones = new ArrayList<>(promos);
            opciones.addAll(encontrados);
            int cantidad = opciones.size();
            String aclaracion = (encontrados.size() == 50 ? "Hay muchas coincidencias (se muestran 50). "
                    : "Se encontraron " + cantidad + (cantidad == 1 ? " resultado. " : " resultados. "))
                    + "Eleg\u00ed el que vas a vender:";
            Object elegido = DialogosPagoCC.elegir(this, opciones, "Productos encontrados", aclaracion,
                    o -> o instanceof Modelos.Promocion pr ? "PROMO  \u00b7  " + pr.getNombre()
                    : ((Producto) o).getCodigo() + "  \u00b7  " + ((Producto) o).getDescripcion(),
                    o -> {
                        if (o instanceof Modelos.Promocion pr) {
                            return moneda.format(pr.getPrecio()) + "   \u00b7   " + GestionPromociones.detalleItems(pr, " + ");
                        }
                        Producto pr = (Producto) o;
                        return moneda.format(pr.getPrecioUnitario()) + "   \u00b7   Stock: "
                                + (pr.getIdStockProducto() == null ? "-" : pr.getIdStockProducto().getStockAct())
                                + (pr.getIdRubroProducto() == null ? "" : "   \u00b7   " + pr.getIdRubroProducto().getDescripcion());
                    });
            if (elegido instanceof Modelos.Promocion pr) {
                cargarPromocionVenta(pr);
            } else if (elegido instanceof Producto pr) {
                cargarProductoVenta(pr);
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Buscar producto", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            logger.log(java.util.logging.Level.WARNING, "No se pudo buscar el producto.", ex);
            JOptionPane.showMessageDialog(this, "No se pudo buscar el producto. Intente nuevamente.",
                    "Buscar producto", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static final java.util.Set<String> PALABRAS_PROMO = java.util.Set.of("promo", "promos", "promocion", "promociones");

    private static boolean soloPalabrasDePromo(String texto) {
        List<String> palabras = Utilidades.Busqueda.palabras(texto);
        return !palabras.isEmpty() && palabras.stream().allMatch(PALABRAS_PROMO::contains);
    }

    private List<Modelos.Promocion> promocionesParaVenta(String descripcion) {
        List<String> palabras = new ArrayList<>(Utilidades.Busqueda.palabras(descripcion));
        boolean pidioPromo = palabras.removeIf(PALABRAS_PROMO::contains);
        if (palabras.isEmpty() && !pidioPromo) {
            return List.of();
        }
        String consulta = String.join(" ", palabras);
        List<Modelos.Promocion> promos = new ArrayList<>();
        for (Modelos.Promocion pr : nOferta.reglasParaVenta().promociones()) {
            if (consulta.isEmpty() || Utilidades.Busqueda.coincide(consulta, pr.getNombre())) {
                promos.add(pr);
            }
        }
        return promos;
    }

    private void cargarPromocionVenta(Modelos.Promocion promo) {
        NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(new Locale("es", "AR"));
        java.util.Map<Integer, Integer> disponibles = stockDisponibleVenta(promo);
        int alcanza = Negocio.CalculadoraPrecios.vecesDisponibles(promo, disponibles);
        cargandoProductoVenta = true;
        try {
            txtCodV.setText("");
            txtDescV.setText("PROMO \u00b7 " + promo.getNombre());
            txtPre1.setText(formatoMoneda.format(promo.precioNormal()));
            txtPre2.setText(formatoMoneda.format(promo.getPrecio()));
            txtPre2.setToolTipText("Promoci\u00f3n: " + GestionPromociones.detalleItems(promo, " + ")
                    + ". La cantidad indica cu\u00e1ntas promociones se cargan.");
            txtIVA.setText("Promo");
            txtStock.setText(alcanza == 1 ? "Alcanza 1" : "Alcanza " + alcanza);
            promoVentaCargada = promo;
            productoVentaCargado = true;
        } finally {
            cargandoProductoVenta = false;
        }
        txtCantV.setText("1");
        txtCantV.selectAll();
        txtCantV.requestFocusInWindow();
    }

    private java.util.Map<Integer, Integer> stockDisponibleVenta(Modelos.Promocion promo) {
        NProducto np = new NProducto();
        java.util.Map<Integer, Integer> disponibles = new java.util.HashMap<>();
        for (Modelos.Promocion.Item it : promo.getItems()) {
            int id = it.producto().getIdProducto();
            Producto actual = np.select(id);
            int stock = actual == null || actual.getIdStockProducto() == null ? 0 : actual.getIdStockProducto().getStockAct();
            int enCarrito = ListaVentas.stream().filter(dv -> dv.getIdProducto() == id).mapToInt(DetalleVenta::getCantidad).sum();
            disponibles.put(id, Math.max(0, stock - enCarrito));
        }
        return disponibles;
    }

    private void agregarPromocionVenta(Modelos.Promocion promo) {
        int veces;
        try {
            veces = Integer.parseInt(txtCantV.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Ingrese cu\u00e1ntas promociones va a vender.");
            return;
        }
        if (veces <= 0) {
            JOptionPane.showMessageDialog(this, "Debe ingresar una cantidad mayor a 0.");
            return;
        }
        java.util.Map<Integer, Integer> disponibles = stockDisponibleVenta(promo);
        int alcanza = Negocio.CalculadoraPrecios.vecesDisponibles(promo, disponibles);
        if (veces > alcanza) {
            StringBuilder faltan = new StringBuilder();
            for (Modelos.Promocion.Item it : promo.getItems()) {
                int necesita = it.cantidad() * veces;
                int hay = disponibles.getOrDefault(it.producto().getIdProducto(), 0);
                if (necesita > hay) {
                    faltan.append("\n\u2022 ").append(it.producto().getDescripcion()).append(": hacen falta ")
                            .append(necesita).append(", hay ").append(hay).append(" disponibles");
                }
            }
            JOptionPane.showMessageDialog(this, "No hay stock para " + veces + (veces == 1 ? " promoci\u00f3n" : " promociones")
                    + " \"" + promo.getNombre() + "\"." + faltan
                    + (alcanza > 0 ? "\n\nPod\u00e9s cargar como m\u00e1ximo " + alcanza + "." : ""),
                    "Stock insuficiente", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Negocio.CalculadoraPrecios.Grupo existente = gruposPromoVenta.values().stream()
                .filter(g -> g.promocion().getIdPromocion() == promo.getIdPromocion()).findFirst().orElse(null);
        Negocio.CalculadoraPrecios.Grupo grupo = existente == null
                ? new Negocio.CalculadoraPrecios.Grupo(siguienteGrupoPromo++, promo, veces)
                : new Negocio.CalculadoraPrecios.Grupo(existente.id(), existente.promocion(), existente.veces() + veces);
        java.util.Map<Integer, DetalleVenta> renglones = new java.util.HashMap<>();
        for (java.util.Map.Entry<DetalleVenta, Negocio.CalculadoraPrecios.Grupo> e : gruposPromoVenta.entrySet()) {
            if (existente != null && e.getValue().id() == existente.id()) {
                renglones.put(e.getKey().getIdProducto(), e.getKey());
            }
        }
        NProducto np = new NProducto();
        for (Modelos.Promocion.Item it : promo.getItems()) {
            DetalleVenta dv = renglones.get(it.producto().getIdProducto());
            if (dv == null) {
                Producto actual = np.select(it.producto().getIdProducto());
                dv = new DetalleVenta();
                dv.setIdProducto(it.producto().getIdProducto());
                dv.setPrecioUnitario(actual == null ? it.producto().getPrecioUnitario() : actual.getPrecioUnitario());
                dv.setDescuento(0);
                ListaVentas.add(dv);
            }
            dv.setCantidad(it.cantidad() * grupo.veces());
            dv.setImporte(dv.getCantidad() * dv.getPrecioUnitario());
            gruposPromoVenta.put(dv, grupo);
        }
        cargarTablaVenta();
        calcularDescuento();
        calcularIVA();
        determinarCondicionIva();
        rehacerBuscarProductoV();
    }


    private boolean cargandoProductoVenta;
    private boolean productoVentaCargado;

    private void cargarProductoVenta(Producto p) {
        NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(new Locale("es", "AR"));
        cargandoProductoVenta = true;
        try {
            txtCodV.setText(String.valueOf(p.getCodigo()));
            txtDescV.setText(p.getDescripcion());
            float preU = p.getPrecioUnitario();
            txtPre1.setText(formatoMoneda.format(preU));
            mostrarPrecioOferta(p, formatoMoneda);
            txtIVA.setText(p.getIdIVA() == null ? "IVA" : p.getIdIVA().toString());
            txtStock.setText(p.getIdStockProducto() == null ? "Stock"
                    : String.valueOf(p.getIdStockProducto().getStockAct()));
            productoVentaCargado = true;
        } finally {
            cargandoProductoVenta = false;
        }
        txtCantV.requestFocusInWindow();
    }

    private void mostrarPrecioOferta(Producto p, NumberFormat formatoMoneda) {
        MetodoPago mp = (MetodoPago) cbMpVentas.getSelectedItem();
        Integer idMetodo = mp == null ? null : mp.getIdMetodoPago();
        NOferta.ReglasVenta reglas = nOferta.reglasParaVenta();
        Modelos.Oferta oferta = Negocio.CalculadoraPrecios.mejorOferta(p.getIdProducto(), idMetodo, reglas.ofertas());
        Modelos.Oferta conOtroMetodo = oferta != null ? null
                : reglas.ofertas().stream()
                        .filter(o -> !o.paraCualquierMetodo() && Negocio.CalculadoraPrecios.aplica(o, p.getIdProducto(),
                        o.getMetodosPago().get(0).getIdMetodoPago()))
                        .max(java.util.Comparator.comparingDouble(Modelos.Oferta::getDescuentoPorcentaje)).orElse(null);
        List<String> combos = reglas.promociones().stream()
                .filter(pr -> pr.getItems().stream().anyMatch(it -> it.producto().getIdProducto() == p.getIdProducto()))
                .map(pr -> pr.getNombre() + " (" + formatoMoneda.format(pr.getPrecio()) + ")").toList();
        StringBuilder ayuda = new StringBuilder();
        if (oferta != null) {
            txtPre2.setText(formatoMoneda.format(Negocio.CalculadoraPrecios.precioConOferta(p.getPrecioUnitario(), oferta)));
            ayuda.append(oferta.getNombre()).append(" · ")
                    .append(Negocio.CalculadoraPrecios.porcentaje(oferta.getDescuentoPorcentaje()));
        } else if (conOtroMetodo != null) {
            txtPre2.setText(formatoMoneda.format(Negocio.CalculadoraPrecios.precioConOferta(p.getPrecioUnitario(), conOtroMetodo)) + " *");
            ayuda.append("* Pagando con ").append(Negocio.CalculadoraPrecios.describirMetodos(conOtroMetodo.getMetodosPago()))
                    .append(" · ").append(conOtroMetodo.getNombre());
        } else {
            txtPre2.setText("Sin oferta");
        }
        if (!combos.isEmpty()) {
            if (ayuda.length() > 0) {
                ayuda.append(" | ");
            }
            ayuda.append("También está en: ").append(String.join(", ", combos)).append(" (buscá la promo por su nombre)");
        }
        txtPre2.setToolTipText(ayuda.length() == 0 ? null : ayuda.toString());
    }

    private void configurarCamposNumericos() {
        Utilidades.FiltroNumerico.enteros(txtCodV, 9);
        Utilidades.FiltroNumerico.enteros(txtCantV, 5);
        Utilidades.FiltroNumerico.enteros(txtCuotas, 2);
        Utilidades.FiltroNumerico.enteros(txtCodP, 5);
        Utilidades.FiltroNumerico.importesConPunto(txtPrecioP, 12);
        Utilidades.FiltroNumerico.enteros(txtStockMinP, 7);
        Utilidades.FiltroNumerico.enteros(txtStockMaxP, 7);
        Utilidades.FiltroNumerico.enteros(txtStockActP, 7);
        Utilidades.FiltroNumerico.importes(txtMontoMovimientoCaja, 19);
        Utilidades.FiltroNumerico.importes(txtMontoTransferencia, 19);
    }

    private void configurarBusquedaProductoVenta() {
        txtDescV.setEditable(true);
        txtCodV.setToolTipText("C\u00f3digo del producto (Enter para buscar)");
        txtDescV.setToolTipText("Descripci\u00f3n o parte de ella, en cualquier orden (Enter para buscar)");
        txtCodV.addActionListener(e -> buscarProductoVenta());
        txtDescV.addActionListener(e -> buscarProductoVenta());
        txtCantV.addActionListener(e -> AgregarV.doClick());
        txtCodV.getDocument().addDocumentListener(cambioProductoVenta(txtDescV));
        txtDescV.getDocument().addDocumentListener(cambioProductoVenta(txtCodV));
    }

    private javax.swing.event.DocumentListener cambioProductoVenta(javax.swing.JTextField otroCampo) {
        return new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                soltarProductoVenta(otroCampo);
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                soltarProductoVenta(otroCampo);
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
            }
        };
    }

    private void soltarProductoVenta(javax.swing.JTextField otroCampo) {
        if (cargandoProductoVenta || !productoVentaCargado) {
            return;
        }
        productoVentaCargado = false;
        promoVentaCargada = null;
        javax.swing.SwingUtilities.invokeLater(() -> {
            if (!productoVentaCargado) {
                cargandoProductoVenta = true;
                try {
                    otroCampo.setText("");
                    txtPre1.setText("Precio Unitario");
                    txtPre2.setText("Precio Oferta");
                    txtPre2.setToolTipText(null);
                    txtIVA.setText("IVA");
                    txtStock.setText("Stock");
                } finally {
                    cargandoProductoVenta = false;
                }
            }
        });
    }

    private void actualizarBotonesVenta() {
        boolean hayProductos = ListaVentas != null && !ListaVentas.isEmpty();
        if (!hayProductos && clienteVenta != null) {
            limpiarMP();
        }
        DatosCobroVenta.setEnabled(hayProductos);
        DatosCobroVenta.setToolTipText(hayProductos ? null : "Agreg\u00e1 al menos un producto a la venta");
        ConfirmarVenta.setVisible(hayProductos && clienteVenta != null);
    }

    private void BuscarVActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BuscarVActionPerformed
        buscarProductoVenta();
    }//GEN-LAST:event_BuscarVActionPerformed

    private void cargarCbTipoV(RubroProducto rubro) {
        cbTipoV.removeAllItems();

        if (rubro == null) {
            return;
        }

        NTipoProducto ntp = new NTipoProducto();

        for (TipoProducto tp : ntp.listarPorRubro(rubro.getIdRubroProducto())) {
            cbTipoV.addItem(tp);
        }
    }

    public void cargarCbRubroV() {
        cbRubroV.removeAllItems();

        NRubroProducto nrp = new NRubroProducto();

        for (RubroProducto rp : nrp.listar()) {
            cbRubroV.addItem(rp);
        }

        if (cbRubroV.getItemCount() > 0) {
            cbRubroV.setSelectedIndex(0);
        }
    }

    private void cargarTablaProductosV() {
        Locale localeAR = new Locale("es", "AR");
        NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(localeAR);
        DefaultTableModel modelo = new DefaultTableModel();

        modelo.addColumn("Código");
        modelo.addColumn("Descripción");
        modelo.addColumn("Precio Unitario");
        modelo.addColumn("Rubro");
        modelo.addColumn("Tipo");

        NProducto np = new NProducto();

        for (Producto p : np.listar()) {
            modelo.addRow(new Object[]{
                p.getCodigo(),
                p.getDescripcion(),
                formatoMoneda.format(p.getPrecioUnitario()),
                p.getIdRubroProducto(),
                p.getIdTipoProducto()
            });
        }

        tablaProductosV.setModel(modelo);
        formatearTablaProductosV();

    }

    private boolean validarNumero(String num) {
        if (num != null && !num.trim().equals("")) {
            if (!num.matches("\\d+")) {
                javax.swing.JOptionPane.showMessageDialog(this, "El código debe ser numérico");
                return false;
            }
        } else {
            javax.swing.JOptionPane.showMessageDialog(this, "Debe ingresar un código o buscar por 'Descripción'.");
            return false;
        }
        return true;
    }

    private void AgregarVActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AgregarVActionPerformed
        Locale localeAR = new Locale("es", "AR");
        NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(localeAR);

        String cod = txtCodV.getText().trim();
        if (promoVentaCargada != null && productoVentaCargado) {
            agregarPromocionVenta(promoVentaCargada);
            return;
        }

        try {
            if (cod.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Ingrese el código de un producto.");
                return;
            }

            NProducto np = new NProducto();
            Producto p;
            try {
                p = np.buscarActivoPorCodigo(cod);
            } catch (Exception noDisponible) {
                JOptionPane.showMessageDialog(this, noDisponible.getMessage());
                return;
            }

            int cant = Integer.parseInt(txtCantV.getText().trim());

            if (cant <= 0) {
                JOptionPane.showMessageDialog(this,
                        "Debe ingresar una cantidad mayor a 0.");
                return;
            }

            int stockAct = p.getIdStockProducto() == null ? 0 : p.getIdStockProducto().getStockAct();
            int enCarrito = 0;
            for (DetalleVenta item : ListaVentas) {
                if (item.getIdProducto() == p.getIdProducto()) {
                    enCarrito += item.getCantidad();
                }
            }
            int disponible = Math.max(0, stockAct - enCarrito);

            if (cant > disponible) {
                String detalle = enCarrito > 0
                        ? "Stock actual: " + stockAct + ". Ya hay " + enCarrito + " en la venta.\n"
                        : "Stock actual: " + stockAct + ".\n";
                JOptionPane.showMessageDialog(this, detalle + (disponible == 0
                        ? "No se pueden agregar más unidades de este producto."
                        : "Podés agregar como máximo " + disponible + " unidades más."),
                        "Stock insuficiente", JOptionPane.WARNING_MESSAGE);
                return;
            }
            productosVenta.put(p.getIdProducto(), p);
            DetalleVenta dv = ListaVentas.stream()
                    .filter(item -> item.getIdProducto() == p.getIdProducto() && !gruposPromoVenta.containsKey(item))
                    .findFirst().orElse(null);
            if (dv == null) {
                dv = new DetalleVenta();
                dv.setIdProducto(p.getIdProducto());
                dv.setCantidad(cant);
                ListaVentas.add(dv);
            } else {
                dv.setCantidad(dv.getCantidad() + cant);
            }
            dv.setPrecioUnitario(p.getPrecioUnitario());
            dv.setImporte(dv.getCantidad() * p.getPrecioUnitario());
            dv.setDescuento(0);
            cargarTablaVenta();
            calcularDescuento();
            calcularIVA();
            determinarCondicionIva();
            rehacerBuscarProductoV();

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(this,
                    "Ingrese una cantidad.");

        } catch (Exception ex) {

            System.getLogger(PPanelAMP.class.getName())
                    .log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }//GEN-LAST:event_AgregarVActionPerformed

    private void cargarTablaVenta() {
        tasasIvaVenta.clear();

        Locale localeAR = new Locale("es", "AR");
        NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(localeAR);

        DefaultTableModel modelo = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        modelo.addColumn("Código");
        modelo.addColumn("Descripción");
        modelo.addColumn("Cantidad");
        modelo.addColumn("P. Unitario");
        modelo.addColumn("P. Oferta");
        modelo.addColumn("Importe");

        totalVenta = 0;
        subtotalVenta = 0;

        for (DetalleVenta dv : ListaVentas) {

            Producto p = productoVenta(dv.getIdProducto());

            Negocio.CalculadoraPrecios.Grupo grupo = gruposPromoVenta.get(dv);
            modelo.addRow(new Object[]{
                p.getCodigo(),
                grupo == null ? p.getDescripcion() : p.getDescripcion() + "  \u00b7  Promo " + grupo.promocion().getNombre(),
                dv.getCantidad(),
                formatoMoneda.format(dv.getPrecioUnitario()),
                dv.getDescuento() > 0 && dv.getCantidad() > 0
                ? formatoMoneda.format(dv.getImporte() / dv.getCantidad()) : "\u2014",
                formatoMoneda.format(dv.getImporte())
            });

            subtotalVenta += dv.getImporte();
        }

        tablaVenta.setModel(modelo);
        SubtotalV.setText(formatoMoneda.format(subtotalVenta));

        formatearTablaVenta();
        actualizarBotonesVenta();
    }
    private void cbRubroVActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbRubroVActionPerformed
        if (cbRubroV.getSelectedItem() == null) {
            return;
        }

        RubroProducto rp = (RubroProducto) cbRubroV.getSelectedItem();
        cargarCbTipoV(rp);
    }//GEN-LAST:event_cbRubroVActionPerformed

    private void BuscarProdBPActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BuscarProdBPActionPerformed
        filtrarProductosV(true, true);
    }//GEN-LAST:event_BuscarProdBPActionPerformed

    private void LimpiarFiltroBPActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_LimpiarFiltroBPActionPerformed
        txtDescBP.setText("");
        cbRubroV.setSelectedIndex(0);
        cbTipoV.setSelectedIndex(0);
        cargarTablaProductosV();
    }//GEN-LAST:event_LimpiarFiltroBPActionPerformed

    private void RehacerVActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_RehacerVActionPerformed
        rehacerBuscarProductoV();
    }//GEN-LAST:event_RehacerVActionPerformed

    private void BuscarProdBPDescActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BuscarProdBPDescActionPerformed
        if (Utilidades.Busqueda.palabras(txtDescBP.getText()).isEmpty()) {
            JOptionPane.showMessageDialog(this, "Debe ingresar el nombre del producto.");
            return;
        }
        filtrarProductosV(false, true);
    }//GEN-LAST:event_BuscarProdBPDescActionPerformed

    private void AgregarProdBPActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AgregarProdBPActionPerformed
        Locale localeAR = new Locale("es", "AR");
        NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(localeAR);
        int fila = tablaProductosV.getSelectedRow();

        if (fila == -1) {
            JOptionPane.showMessageDialog(this,
                    "Debe seleccionar un producto");
            return;
        }
        String cod = tablaProductosV.getValueAt(fila, 0).toString();
        DProducto dp = new DProducto();
        Producto p;
        try {
            p = dp.buscarPorCodigo(cod);
            if (p != null) {
                cargarProductoVenta(p);
                PBuscarProductoV.setVisible(false);
                ventasPanel.setVisible(true);
            }
        } catch (Exception ex) {
            javax.swing.JOptionPane.showMessageDialog(this, "Error al agregar el producto seleccionado ");
        }
    }//GEN-LAST:event_AgregarProdBPActionPerformed

    private void cbCondIvaMpActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbCondIvaMpActionPerformed
        CondIVA cond = (CondIVA) cbCondIvaMp.getSelectedItem();

        if (cond == null) {
            return;
        }

        if (cond.getDescripcion().equals("Responsable Inscripto")) {
            seleccionarFacturaA();
        } else {
            seleccionarFacturaB();
        }

    }//GEN-LAST:event_cbCondIvaMpActionPerformed
    private int cuotasIngresadas() {
        String texto = txtCuotas.getText().trim();
        return texto.isEmpty() ? 1 : Integer.parseInt(texto);
    }

    private boolean validarDatosCobro() {
        try {
            int cuotas = cuotasIngresadas();

            if (cuotas <= 0) {
                JOptionPane.showMessageDialog(this, "La cantidad de cuotas debe ser mayor a cero.");
                return false;
            }
            if (cuotas > 12) {
                JOptionPane.showMessageDialog(this, "La cantidad de cuotas puede ser como m\u00e1ximo 12.");
                return false;
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "La cantidad de cuotas es inválida.");
            return false;
        }
        return true;
    }

    private void calcularInteresesCobro() {
        if (!validarDatosCobro()) {
            return;
        }

        Locale localeAR = new Locale("es", "AR");
        NumberFormat formato = NumberFormat.getCurrencyInstance(localeAR);

        int cuotas = cuotasIngresadas();
        if (cuotas <= 1) {
            interesCalculado = 0;
            return;
        }
        float porcentajeInteres = (cuotas - 1) * INTERES_POR_CUOTA;
        interesCalculado = (float) Negocio.CalculadoraPrecios.redondear(totalVenta * porcentajeInteres / 100f);
        float totalFinanciado = totalVenta + interesCalculado;
        float valorCuota = totalFinanciado / cuotas;
        TotalV.setText(formato.format(totalFinanciado));
        TotalV.setToolTipText(cuotas + " cuotas de " + formato.format(valorCuota) + " (incluye "
                + formato.format(interesCalculado) + " de inter\u00e9s)");
        JOptionPane.showMessageDialog(this,
                "Plan de Pago\n"
                + "-------------------------" + "\n"
                + "Cuotas: " + cuotas + "\n"
                + "-------------------------" + "\n"
                + "Interés aplicado: " + porcentajeInteres + "%\n"
                + "Interés total: " + formato.format(interesCalculado) + "\n"
                + "-------------------------" + "\n"
                + "Total: " + formato.format(totalFinanciado) + "\n"
                + "Valor de cada cuota: " + formato.format(valorCuota),
                "Financiación",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void jButton7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton7ActionPerformed
        if (clienteVenta == null) {
            JOptionPane.showMessageDialog(this,
                    "Busc\u00e1 y seleccion\u00e1 el cliente para poder confirmar la venta.\n"
                    + "Si quer\u00e9s volver a la venta sin elegirlo, toc\u00e1 Volver.",
                    "Datos del cobro", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if (esCuota && !validarDatosCobro()) {
            txtCuotas.requestFocusInWindow();
            txtCuotas.selectAll();
            return;
        }
        calcularDescuento();
        calcularIVA();
        determinarCondicionIva();
        metodoPago.setVisible(false);
        ventasPanel.setVisible(true);
        interesCalculado = 0;
        if (esCuota) {
            calcularInteresesCobro();
        }
    }//GEN-LAST:event_jButton7ActionPerformed

    private void factXActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_factXActionPerformed
        noSeleccionFactura();
    }//GEN-LAST:event_factXActionPerformed

    private void btnExportarInformeVentasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportarInformeVentasActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnExportarInformeVentasActionPerformed

    private void btnListasPActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnListasPActionPerformed
        clickListasP();
    }//GEN-LAST:event_btnListasPActionPerformed

    private void clickListasP() {
        InicioProdPanel.setVisible(false);
        AccionGestion.setVisible(false);
        GestionProdPanel.setVisible(false);
        NAVPAGOS.setVisible(true);
        ListasPPanel.setVisible(true);
        btnListasP.setBackground(new Color(38, 90, 142));
        btnGestionarP.setBackground(new Color(20, 52, 83));
        seleccionarListas(true);
    }
    private void btnGestionarPActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGestionarPActionPerformed
        InicioProdPanel.setVisible(false);
        ListasPPanel.setVisible(false);
        AccionGestion.setVisible(false);
        GestionProdPanel.setVisible(true);
        PanelPromociones.setVisible(false);
        PanelOfertas.setVisible(false);
        btnGestionarP.setBackground(new Color(38, 90, 142));
        btnListasP.setBackground(new Color(20, 52, 83));
        vistaInventario = VISTA_TODOS;
        cargarRubrosInventario();
        cargarTablaProductosP();
        cargarRubro(cbRubroP);
        cargarProveedor(cbProveedorP);
        cbIVAP.removeAllItems();
        cargarIva(cbIVAP);
        RubroProducto rubro = (RubroProducto) cbRubroP.getSelectedItem();
        if (rubro != null) {
            cargarTipoProducto(cbTipoP, rubro);
        }
    }//GEN-LAST:event_btnGestionarPActionPerformed

    private void NuevoPActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_NuevoPActionPerformed
        GestionProdPanel.setVisible(false);
        AccionGestion.setVisible(true);
        lblHeaderAgregar.setVisible(true);
        lblHeaderAgregar1.setVisible(true);
        AGAceptar.setVisible(true);
        AGAceptar.setEnabled(true);
        lblHeaderModificar.setVisible(false);
        lblHeaderModificar1.setVisible(false);
        MGAceptar.setVisible(false);
        MGAceptar.setEnabled(false);
        cargarRubro(cbRubroP);
        cargarProveedor(cbProveedorP);
        cbIVAP.removeAllItems();
        cargarIva(cbIVAP);
        RubroProducto rubro = (RubroProducto) cbRubroP.getSelectedItem();
        if (rubro != null) {
            cargarTipoProducto(cbTipoP, rubro);
        }
        txtPrecioP.setText("");
        txtCodP.setText("");
        cbProveedorP.setSelectedIndex(-1);
        cbIVAP.setSelectedIndex(-1);
        cbRubroP.setSelectedIndex(-1);
        cbTipoP.setSelectedIndex(-1);
        txtDescP.setText("");

        txtStockMinP.setText("");
        txtStockMaxP.setText("");
        txtStockActP.setText("");
    }//GEN-LAST:event_NuevoPActionPerformed

    private void GVolverActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_GVolverActionPerformed
        AccionGestion.setVisible(false);
        GestionProdPanel.setVisible(true);
        cargarTablaProductosP();
    }//GEN-LAST:event_GVolverActionPerformed

    private void cbTipoPActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbTipoPActionPerformed
    }//GEN-LAST:event_cbTipoPActionPerformed

    private boolean validarProductoAM() {
        try {
            if (txtCodP.getText().trim().isEmpty()
                    || txtDescP.getText().trim().isEmpty()
                    || txtPrecioP.getText().trim().isEmpty()
                    || txtStockMinP.getText().trim().isEmpty()
                    || txtStockActP.getText().trim().isEmpty()
                    || txtStockMaxP.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Debe completar todos los campos.");
                return false;
            }
            String codigoTexto = txtCodP.getText().trim();
            if (!codigoTexto.matches("\\d+")) {
                JOptionPane.showMessageDialog(this, "El código debe contener solamente números.");
                txtCodP.requestFocus();
                return false;
            }
            if (codigoTexto.length() < 3) {
                JOptionPane.showMessageDialog(this, "El código debe tener al menos 3 números.");
                txtCodP.requestFocus();
                return false;
            }
            if (codigoTexto.length() > 5) {
                JOptionPane.showMessageDialog(this, "El código no puede superar los 5 caracteres.");
                txtCodP.requestFocus();
                return false;
            }
            int codigo = Integer.parseInt(codigoTexto);
            try {
                Producto productoExistente = nProducto.buscarPorCodigo(codigoTexto);
                JOptionPane.showMessageDialog(this, productoExistente.isActivo()
                        ? "Ya existe un producto con el código: " + codigo
                        : "El código " + codigo + " pertenece a un producto eliminado. Restauralo desde Eliminados o usá otro código.");
                txtCodP.requestFocus();
                return false;
            } catch (Exception e) {

            }
            String descripcion = txtDescP.getText().trim();
            if (descripcion.length() > 50) {
                JOptionPane.showMessageDialog(this, "La descripción no puede superar los 50 caracteres.");
                txtDescP.requestFocus();
                return false;
            }
            String precioTexto = txtPrecioP.getText().trim();
            if (!precioTexto.matches("\\d+(\\.\\d+)?")) {
                JOptionPane.showMessageDialog(this, "El precio debe ser un número válido.");
                txtPrecioP.requestFocus();
                return false;
            }
            float precio = Float.parseFloat(precioTexto);
            String stockMinTexto = txtStockMinP.getText().trim();
            if (!stockMinTexto.matches("\\d+")) {
                JOptionPane.showMessageDialog(this, "El stock mínimo debe ser un número entero.");
                txtStockMinP.requestFocus();
                return false;
            }
            int stockMin = Integer.parseInt(stockMinTexto);
            String stockActTexto = txtStockActP.getText().trim();
            if (!stockActTexto.matches("\\d+")) {
                JOptionPane.showMessageDialog(this, "El stock actual debe ser un número entero.");
                txtStockActP.requestFocus();
                return false;
            }
            int stockAct = Integer.parseInt(stockActTexto);
            String stockMaxTexto = txtStockMaxP.getText().trim();
            if (!stockMaxTexto.matches("\\d+")) {
                JOptionPane.showMessageDialog(this, "El stock máximo debe ser un número entero.");
                txtStockMaxP.requestFocus();
                return false;
            }
            int stockMax = Integer.parseInt(stockMaxTexto);
            if (stockMin > stockMax) {
                JOptionPane.showMessageDialog(this, "El stock mínimo no puede ser mayor que el stock máximo.");
                txtStockMinP.requestFocus();
                return false;
            }
            if (stockAct > stockMax) {
                JOptionPane.showMessageDialog(this, "El stock actual no puede ser mayor que el stock máximo.");
                txtStockActP.requestFocus();
                return false;
            }
            return true;
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Uno de los valores numéricos no es válido.");
            return false;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            return false;
        }
    }
    private void AGAceptarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AGAceptarActionPerformed
        if (validarProductoAM()) {
            StockProducto sp = new StockProducto();
            sp.setStockMin(Integer.parseInt(txtStockMinP.getText()));
            sp.setStockMax(Integer.parseInt(txtStockMaxP.getText()));
            sp.setStockAct(Integer.parseInt(txtStockActP.getText()));
            try {
                NStockProducto nsp = new NStockProducto();
                int idStockProducto = nsp.insert(sp);

                if (idStockProducto > 0) {
                    sp.setIdStockProducto(idStockProducto);
                    Producto p = new Producto();
                    p.setCodigo(Integer.parseInt(txtCodP.getText()));
                    p.setDescripcion(txtDescP.getText().toString());
                    p.setPrecioUnitario(Float.parseFloat(txtPrecioP.getText()));
                    p.setIdRubroProducto((RubroProducto) cbRubroP.getSelectedItem());
                    p.setIdIVA((IVA) cbIVAP.getSelectedItem());
                    p.setIdTipoProducto((TipoProducto) cbTipoP.getSelectedItem());
                    p.setIdProveedor((Proveedor) cbProveedorP.getSelectedItem());
                    p.setIdStockProducto(sp);

                    NProducto np = new NProducto();
                    if (np.insertar(p)) {
                        JOptionPane.showMessageDialog(this, "Registrado con éxito");
                    } else {
                        JOptionPane.showMessageDialog(this, "Error al registrar el producto");
                    }
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, e);
            }
        }
        actualizarDatosInventario();
    }//GEN-LAST:event_AGAceptarActionPerformed

    private boolean validarProductoMM(Producto p) {
        try {
            if (txtCodP.getText().trim().isEmpty()
                    || txtDescP.getText().trim().isEmpty()
                    || txtPrecioP.getText().trim().isEmpty()
                    || txtStockMinP.getText().trim().isEmpty()
                    || txtStockActP.getText().trim().isEmpty()
                    || txtStockMaxP.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Debe completar todos los campos.");
                return false;
            }
            String codigoTexto = txtCodP.getText().trim();
            if (!codigoTexto.matches("\\d+")) {
                JOptionPane.showMessageDialog(this, "El código debe contener solamente números.");
                txtCodP.requestFocus();
                return false;
            }
            if (codigoTexto.length() < 3) {
                JOptionPane.showMessageDialog(this, "El código debe tener al menos 3 números.");
                txtCodP.requestFocus();
                return false;
            }
            if (codigoTexto.length() > 5) {
                JOptionPane.showMessageDialog(this, "El código no puede superar los 5 caracteres.");
                txtCodP.requestFocus();
                return false;
            }
            int codigo = Integer.parseInt(codigoTexto);

            if (codigo == p.getCodigo()) {
            } else {

                Producto productoExistente = nProducto.buscarPorCodigo(codigoTexto);

                if (productoExistente != null) {
                    JOptionPane.showMessageDialog(this, productoExistente.isActivo()
                            ? "Ya existe otro producto con el código: " + codigo
                            : "El código " + codigo + " pertenece a un producto eliminado. Restauralo desde Eliminados o usá otro código.");

                    txtCodP.requestFocus();
                    return false;
                }
            }
            String descripcion = txtDescP.getText().trim();
            if (descripcion.length() > 50) {
                JOptionPane.showMessageDialog(this, "La descripción no puede superar los 50 caracteres.");
                txtDescP.requestFocus();
                return false;
            }
            String precioTexto = txtPrecioP.getText().trim();
            if (!precioTexto.matches("\\d+(\\.\\d+)?")) {
                JOptionPane.showMessageDialog(this, "El precio debe ser un número válido.");
                txtPrecioP.requestFocus();
                return false;
            }
            float precio = Float.parseFloat(precioTexto);
            String stockMinTexto = txtStockMinP.getText().trim();
            if (!stockMinTexto.matches("\\d+")) {
                JOptionPane.showMessageDialog(this, "El stock mínimo debe ser un número entero.");
                txtStockMinP.requestFocus();
                return false;
            }
            int stockMin = Integer.parseInt(stockMinTexto);
            String stockActTexto = txtStockActP.getText().trim();
            if (!stockActTexto.matches("\\d+")) {
                JOptionPane.showMessageDialog(this, "El stock actual debe ser un número entero.");
                txtStockActP.requestFocus();
                return false;
            }
            int stockAct = Integer.parseInt(stockActTexto);
            String stockMaxTexto = txtStockMaxP.getText().trim();
            if (!stockMaxTexto.matches("\\d+")) {
                JOptionPane.showMessageDialog(this, "El stock máximo debe ser un número entero.");
                txtStockMaxP.requestFocus();
                return false;
            }
            int stockMax = Integer.parseInt(stockMaxTexto);
            if (stockMin > stockMax) {
                JOptionPane.showMessageDialog(this, "El stock mínimo no puede ser mayor que el stock máximo.");
                txtStockMinP.requestFocus();
                return false;
            }
            if (stockAct > stockMax) {
                JOptionPane.showMessageDialog(this, "El stock actual no puede ser mayor que el stock máximo.");
                txtStockActP.requestFocus();
                return false;
            }
            return true;
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Uno de los valores numéricos no es válido.");
            return false;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            return false;
        }
    }
    private void MGAceptarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MGAceptarActionPerformed
        try {
            NProducto np = new NProducto();
            Producto p = np.buscarPorCodigo(txtCodP.getText());
            if (validarProductoMM(p)) {
                p.setCodigo(Integer.parseInt(txtCodP.getText()));
                p.setDescripcion(txtDescP.getText());
                p.setPrecioUnitario(Float.parseFloat(txtPrecioP.getText()));
                p.setIdRubroProducto((RubroProducto) cbRubroP.getSelectedItem());
                p.setIdIVA((IVA) cbIVAP.getSelectedItem());
                p.setIdTipoProducto((TipoProducto) cbTipoP.getSelectedItem());
                p.setIdProveedor((Proveedor) cbProveedorP.getSelectedItem());
                NStockProducto nsp = new NStockProducto();
                StockProducto sp = new StockProducto();
                sp.setIdStockProducto(p.getIdStockProducto().getIdStockProducto());
                sp.setStockAct(Integer.parseInt(txtStockActP.getText()));
                sp.setStockMax(Integer.parseInt(txtStockMaxP.getText()));
                sp.setStockMin(Integer.parseInt(txtStockMinP.getText()));
                if (np.modificar(p) && nsp.modificar(sp)) {
                    JOptionPane.showMessageDialog(this, "Modificado con éxito");
                } else {
                    JOptionPane.showMessageDialog(this, "Error al modificar el producto");
                }
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e);
        }
        actualizarDatosInventario();
    }//GEN-LAST:event_MGAceptarActionPerformed

    private void ModificarPActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ModificarPActionPerformed

        int fila = tablaProductosP.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Debe seleccionar un producto de la lista para continuar");
        } else {
            int colCodigo = tablaProductosP.getColumn("Código").getModelIndex();
            String codigo = tablaProductosP.getValueAt(fila, colCodigo).toString();
            try {
                NProducto np = new NProducto();
                Producto p = np.buscarPorCodigo(codigo);
                txtCodP.setText(String.valueOf(p.getCodigo()));
                txtDescP.setText(p.getDescripcion());
                txtPrecioP.setText(String.valueOf(p.getPrecioUnitario()));

                int idRubro = p.getIdRubroProducto().getIdRubroProducto();
                for (int i = 0; i < cbRubroP.getItemCount(); i++) {
                    RubroProducto rp = cbRubroP.getItemAt(i);
                    if (rp.getIdRubroProducto() == idRubro) {
                        cbRubroP.setSelectedIndex(i);
                        break;
                    }
                }

                int idIva = p.getIdIVA().getIdIVA();
                for (int i = 0; i < cbIVAP.getItemCount(); i++) {
                    IVA iva = cbIVAP.getItemAt(i);
                    if (iva.getIdIVA() == idIva) {
                        cbIVAP.setSelectedIndex(i);
                        break;
                    }
                }

                int idProveedor = p.getIdProveedor().getIdProveedor();
                for (int i = 0; i < cbProveedorP.getItemCount(); i++) {
                    Proveedor prov = cbProveedorP.getItemAt(i);
                    if (prov.getIdProveedor() == idProveedor) {
                        cbProveedorP.setSelectedIndex(i);
                        break;
                    }
                }

                cargarTipoProducto(cbTipoP, p.getIdRubroProducto());
                int idTipo = p.getIdTipoProducto().getIdTipoProducto();
                for (int i = 0; i < cbTipoP.getItemCount(); i++) {
                    TipoProducto tp = cbTipoP.getItemAt(i);
                    if (tp.getIdTipoProducto() == idTipo) {
                        cbTipoP.setSelectedIndex(i);
                        break;
                    }
                }
                StockProducto sp = p.getIdStockProducto();
                if (sp != null) {
                    txtStockMinP.setText(String.valueOf(sp.getStockMin()));
                    txtStockMaxP.setText(String.valueOf(sp.getStockMax()));
                    txtStockActP.setText(String.valueOf(sp.getStockAct()));
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, e.getMessage());
            }
            GestionProdPanel.setVisible(false);
            AccionGestion.setVisible(true);
            lblHeaderAgregar.setVisible(false);
            lblHeaderAgregar1.setVisible(false);
            AGAceptar.setVisible(false);
            AGAceptar.setEnabled(false);
            lblHeaderModificar.setVisible(true);
            lblHeaderModificar1.setVisible(true);
            MGAceptar.setVisible(true);
            MGAceptar.setEnabled(true);
        }
    }//GEN-LAST:event_ModificarPActionPerformed

    private void cbRubroPActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbRubroPActionPerformed
        RubroProducto rubro = (RubroProducto) cbRubroP.getSelectedItem();
        if (rubro != null) {
            cargarTipoProducto(cbTipoP, rubro);
        }
    }//GEN-LAST:event_cbRubroPActionPerformed

    private void actualizarDatosInventario() {
        NProducto np = new NProducto();
        List<Producto> activos = VISTA_ELIMINADOS.equals(vistaInventario) ? np.listar() : productosInventario;
        int stockTotal = 0;
        int stockBajo = 0;
        int sinStock = 0;
        for (Producto p : activos) {
            stockTotal += NProducto.stockActual(p);
            if (NProducto.bajoStock(p)) {
                stockBajo += 1;
            }
            if (NProducto.sinStock(p)) {
                sinStock += 1;
            }
        }
        lblTotalProductosP.setText(String.valueOf(activos.size()));
        lblStockTotalP.setText(String.valueOf(stockTotal));
        btnBajoStockP.setText(String.valueOf(stockBajo));
        btnSinStockP.setText(String.valueOf(sinStock));
        try {
            List<Producto> eliminados = VISTA_ELIMINADOS.equals(vistaInventario) ? productosInventario
                    : np.listarEliminados();
            btnEliminadosP.setText(String.valueOf(eliminados.size()));
        } catch (Exception e) {
            btnEliminadosP.setText("-");
        }
        try {
            lblTotalProveedoresP.setText(String.valueOf(new NProveedor().listar().size()));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void EliminarPActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_EliminarPActionPerformed
        bajaORestauracionSeleccionado();
    }//GEN-LAST:event_EliminarPActionPerformed

    private void btnInformes4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnInformes4ActionPerformed
        abrirInformesIA();
    }//GEN-LAST:event_btnInformes4ActionPerformed

    private void btnAdministracion4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAdministracion4ActionPerformed
        clickAdministracion();
    }//GEN-LAST:event_btnAdministracion4ActionPerformed

    private void btnVentas4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVentas4ActionPerformed
        clickVentas();
    }//GEN-LAST:event_btnVentas4ActionPerformed

    private void btnProductos4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProductos4ActionPerformed
        clickProductos();
    }//GEN-LAST:event_btnProductos4ActionPerformed

    private void calcularDescuento() {
        NumberFormat formato = NumberFormat.getCurrencyInstance(new Locale("es", "AR"));
        MetodoPago mp = (MetodoPago) cbMpVentas.getSelectedItem();
        Integer idMetodo = mp == null ? null : mp.getIdMetodoPago();
        List<Negocio.CalculadoraPrecios.Linea> lineas = new ArrayList<>();
        for (DetalleVenta dv : ListaVentas) {
            Producto p = productoVenta(dv.getIdProducto());
            lineas.add(new Negocio.CalculadoraPrecios.Linea(dv.getIdProducto(), dv.getCantidad(), p.getPrecioUnitario(),
                    gruposPromoVenta.get(dv)));
        }
        NOferta.ReglasVenta reglas = nOferta.reglasParaVenta();
        Negocio.CalculadoraPrecios.Resultado resultado = Negocio.CalculadoraPrecios.calcular(
                lineas, idMetodo, reglas.ofertas());
        descuentoTotal = 0;
        detalleOfertasVenta.clear();
        for (int i = 0; i < ListaVentas.size(); i++) {
            DetalleVenta dv = ListaVentas.get(i);
            Negocio.CalculadoraPrecios.ResultadoLinea r = resultado.lineas().get(i);
            float precioOriginal = (float) lineas.get(i).precioUnitario();
            dv.setPrecioUnitario(precioOriginal);
            dv.setDescuento((float) r.descuentoUnitario());
            dv.setImporte((float) r.importe());
            descuentoTotal += precioOriginal * dv.getCantidad() - (float) r.importe();
            if (r.tieneDescuento()) {
                detalleOfertasVenta.put(dv, r.detalle());
            }
        }
        descuentoTotal = (float) Negocio.CalculadoraPrecios.redondear(descuentoTotal);
        DescuentoV.setText(formato.format(descuentoTotal));
        cargarTablaVenta();
    }

    private void calcularIVA() {
        BigDecimal ivaTotal = BigDecimal.ZERO;
        tasasIvaVenta.clear();
        for (DetalleVenta dv : ListaVentas) {
            Producto p = productoVenta(dv.getIdProducto());
            float porcentaje = p == null || p.getIdIVA() == null ? 0f : p.getIdIVA().getPorcentaje();
            if (!Float.isFinite(porcentaje) || porcentaje < 0) {
                porcentaje = 0f;
            }
            BigDecimal tasa = new BigDecimal(Float.toString(porcentaje));
            tasasIvaVenta.put(dv, tasa);
            BigDecimal bruto = BigDecimal.valueOf((double) dv.getImporte()).setScale(2, java.math.RoundingMode.HALF_UP);
            ivaTotal = ivaTotal.add(bruto.subtract(netoDesdeFinal(bruto, tasa)));
        }
        ivaCalculado = ivaTotal.setScale(2, java.math.RoundingMode.HALF_UP).floatValue();
    }

    static BigDecimal netoDesdeFinal(BigDecimal bruto, BigDecimal tasa) {
        return bruto.multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(100).add(tasa), 2, java.math.RoundingMode.HALF_UP);
    }

    private List<DetalleVenta> detallesParaRegistrar() {
        calcularIVA();
        List<DetalleVenta> copias = new ArrayList<>();
        java.util.Map<DetalleVenta, BigDecimal> tasas = new java.util.HashMap<>();
        for (DetalleVenta dv : ListaVentas) {
            BigDecimal tasa = tasasIvaVenta.getOrDefault(dv, BigDecimal.ZERO);
            BigDecimal bruto = BigDecimal.valueOf((double) dv.getImporte()).setScale(2, java.math.RoundingMode.HALF_UP);
            DetalleVenta copia = new DetalleVenta();
            copia.setIdProducto(dv.getIdProducto());
            copia.setCantidad(dv.getCantidad());
            copia.setPrecioUnitario(dv.getPrecioUnitario());
            copia.setDescuento(dv.getDescuento());
            copia.setImporte(netoDesdeFinal(bruto, tasa).floatValue());
            copias.add(copia);
            tasas.put(copia, tasa);
        }
        if (!NVenta.capturarImportesHistoricos(totalVenta, copias, tasas)) {
            logger.warning("No se pudo conciliar el importe con IVA de los renglones con el total de venta.");
            for (int i = 0; i < copias.size(); i++) {
                copias.get(i).setImporteConImpuestos(BigDecimal.valueOf((double) ListaVentas.get(i).getImporte())
                        .setScale(2, java.math.RoundingMode.HALF_UP));
            }
        }
        return copias;
    }

    public void rehacerBuscarProductoV() {
        productoVentaCargado = false;
        promoVentaCargada = null;
        txtCodV.setText("");
        txtDescV.setText("");
        txtCantV.setText("");
        txtPre1.setText("Precio Unitario");
        txtPre2.setText("Precio Oferta");
        txtPre2.setToolTipText(null);
        txtIVA.setText("IVA");
        txtStock.setText("Stock");
    }

    private void determinarCondicionIva() {
        NumberFormat formato = NumberFormat.getCurrencyInstance(new Locale("es", "AR"));
        totalVenta = (float) Negocio.CalculadoraPrecios.redondear(subtotalVenta);
        IvaV.setText(formato.format(ivaCalculado));
        IvaV.setToolTipText("IVA contenido en los precios (ya est\u00e1 incluido en el total)");
        TotalV.setText(formato.format(totalVenta));
        TotalV.setToolTipText(null);
    }

    private String generarInterpretacionMetodosPago() {

        Map<String, Integer> datos
                = dEstadistica.obtenerVentasPorMetodoPago();

        if (datos.isEmpty()) {
            return "No hay métodos de pago registrados para interpretar.";
        }

        int total = 0;
        Map.Entry<String, Integer> masUsado = null;
        Map.Entry<String, Integer> menosUsado = null;

        for (Map.Entry<String, Integer> dato : datos.entrySet()) {

            total += dato.getValue();

            if (masUsado == null || dato.getValue() > masUsado.getValue()) {
                masUsado = dato;
            }

            if (menosUsado == null || dato.getValue() < menosUsado.getValue()) {
                menosUsado = dato;
            }
        }

        double porcentajeMayor
                = masUsado.getValue() * 100.0 / total;

        double porcentajeMenor
                = menosUsado.getValue() * 100.0 / total;

        return String.format(
                Locale.forLanguageTag("es-AR"),
                "El método de pago más utilizado fue %s, con %d operaciones "
                + "(%.0f%%). El menos utilizado fue %s, con %d operaciones "
                + "(%.0f%%).",
                masUsado.getKey(),
                masUsado.getValue(),
                porcentajeMayor,
                menosUsado.getKey(),
                menosUsado.getValue(),
                porcentajeMenor
        );
    }

    private String generarInterpretacionClientesTipo() {

        Map<String, Integer> datos
                = dEstadistica.obtenerClientesPorTipo();

        if (datos.isEmpty()) {
            return "No hay clientes registrados para interpretar.";
        }

        int total = 0;
        Map.Entry<String, Integer> mayor = null;
        Map.Entry<String, Integer> menor = null;

        for (Map.Entry<String, Integer> dato : datos.entrySet()) {

            total += dato.getValue();

            if (mayor == null || dato.getValue() > mayor.getValue()) {
                mayor = dato;
            }

            if (menor == null || dato.getValue() < menor.getValue()) {
                menor = dato;
            }
        }

        double porcentajeMayor
                = mayor.getValue() * 100.0 / total;

        double porcentajeMenor
                = menor.getValue() * 100.0 / total;

        return String.format(
                Locale.forLanguageTag("es-AR"),
                "El tipo de cliente predominante es %s, con %d registros "
                + "(%.0f%%). El tipo menos frecuente es %s, con %d registros "
                + "(%.0f%%).",
                mayor.getKey(),
                mayor.getValue(),
                porcentajeMayor,
                menor.getKey(),
                menor.getValue(),
                porcentajeMenor
        );
    }

    private String generarInterpretacionClientesIVA() {

        Map<String, Integer> datos
                = dEstadistica.obtenerClientesPorCondicionIVA();

        if (datos.isEmpty()) {
            return "No hay condiciones de IVA registradas para interpretar.";
        }

        int total = 0;
        Map.Entry<String, Integer> mayor = null;
        Map.Entry<String, Integer> menor = null;

        for (Map.Entry<String, Integer> dato : datos.entrySet()) {

            total += dato.getValue();

            if (mayor == null || dato.getValue() > mayor.getValue()) {
                mayor = dato;
            }

            if (menor == null || dato.getValue() < menor.getValue()) {
                menor = dato;
            }
        }

        double porcentajeMayor
                = mayor.getValue() * 100.0 / total;

        double porcentajeMenor
                = menor.getValue() * 100.0 / total;

        return String.format(
                Locale.forLanguageTag("es-AR"),
                "La condición de IVA más frecuente es %s, con %d clientes "
                + "(%.0f%%). La menos frecuente es %s, con %d clientes "
                + "(%.0f%%).",
                mayor.getKey(),
                mayor.getValue(),
                porcentajeMayor,
                menor.getKey(),
                menor.getValue(),
                porcentajeMenor
        );
    }

    /*------------------------------------*/
    private void cbNombreActionPerformed(java.awt.event.ActionEvent evt) {
        // Método vacío para el evento del combo cbNombre
    }

    private void txtUnidadCuotaActionPerformed(java.awt.event.ActionEvent evt) {
        // Método vacío para el evento del campo txtUnidadCuota
    }

    private void cargarTablaProductosP() {
        recargarInventario();
    }

    private void formatearTablaProductosP() {
        tablaProductosP.setRowSorter(null);
        tablaProductosP.getColumnModel().getColumn(0).setPreferredWidth(70);
        tablaProductosP.getColumnModel().getColumn(1).setPreferredWidth(200);
        tablaProductosP.getColumnModel().getColumn(2).setPreferredWidth(150);
        tablaProductosP.getColumnModel().getColumn(3).setPreferredWidth(150);
        tablaProductosP.getColumnModel().getColumn(4).setPreferredWidth(50);
        tablaProductosP.getColumnModel().getColumn(5).setPreferredWidth(120);
        tablaProductosP.getColumnModel().getColumn(6).setPreferredWidth(180);
        tablaProductosP.setRowHeight(30);
        DefaultTableCellRenderer centro = new DefaultTableCellRenderer();
        centro.setHorizontalAlignment(SwingConstants.CENTER);
        tablaProductosP.getColumnModel().getColumn(0).setCellRenderer(centro);
        tablaProductosP.getColumnModel().getColumn(1).setCellRenderer(centro);
        tablaProductosP.getColumnModel().getColumn(2).setCellRenderer(centro);
        tablaProductosP.getColumnModel().getColumn(3).setCellRenderer(centro);
        tablaProductosP.getColumnModel().getColumn(4).setCellRenderer(centro);
        tablaProductosP.getColumnModel().getColumn(5).setCellRenderer(centro);
        tablaProductosP.getColumnModel().getColumn(6).setCellRenderer(centro);
        tablaProductosP.setAutoResizeMode(tablaProductosP.AUTO_RESIZE_OFF);
        tablaProductosP.getTableHeader().setResizingAllowed(false);
    }

    public JComboBox cargarRubro(JComboBox cb) {
        ((javax.swing.JLabel) cb.getRenderer()).setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        cb.removeAllItems();

        NRubroProducto nrp = new NRubroProducto();

        for (RubroProducto rp : nrp.listar()) {
            cb.addItem(rp);
        }

        if (cb.getItemCount() > 0) {
            cb.setSelectedIndex(0);
        }
        return cb;
    }

    public JComboBox cargarProveedor(JComboBox cb) {
        ((javax.swing.JLabel) cb.getRenderer()).setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        cb.removeAllItems();
        try {
            NProveedor np = new NProveedor();
            List<Proveedor> lista = np.listar();
            lista.sort((p1, p2)
                    -> p1.getNombre().compareToIgnoreCase(p2.getNombre())
            );
            for (Proveedor p : lista) {
                cb.addItem(p);
            }
            if (cb.getItemCount() > 0) {
                cb.setSelectedIndex(0);
            }
            return cb;
        } catch (Exception e) {
            e.printStackTrace();
            return cb;
        }
    }

    public JComboBox cargarTipoProducto(JComboBox cb, RubroProducto rubro) {
        ((javax.swing.JLabel) cb.getRenderer()).setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        cb.removeAllItems();
        NTipoProducto ntp = new NTipoProducto();
        List<TipoProducto> lista = ntp.listar();
        lista.sort((tp1, tp2)
                -> tp1.getDescripcion().compareToIgnoreCase(tp2.getDescripcion())
        );
        for (TipoProducto tp : lista) {
            if (tp.getIdRubroProducto() != null
                    && tp.getIdRubroProducto().getIdRubroProducto()
                    == rubro.getIdRubroProducto()) {
                cb.addItem(tp);
            }
        }
        if (cb.getItemCount() > 0) {
            cb.setSelectedIndex(0);
        }
        return cb;
    }

    public JComboBox cargarIva(JComboBox cb) {
        ((javax.swing.JLabel) cb.getRenderer()).setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        cb.removeAllItems();
        NIVA niva = new NIVA();
        for (IVA iva : niva.listar()) {
            cb.addItem(iva);
        }
        if (cb.getItemCount() > 0) {
            cb.setSelectedIndex(0);
        }
        return cb;
    }

    public static void main(String args[]) {

        java.awt.EventQueue.invokeLater(() -> new PPanelAMP().setVisible(true));
    }

    private void btnCancelarRegistroProveedorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarRegistroProveedorActionPerformed
        panelRegistrarProveedor.setVisible(false);
        panelListaProveedores.setVisible(true);
    }//GEN-LAST:event_btnCancelarRegistroProveedorActionPerformed

    private void btnConfirmarRegistroProveedorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnConfirmarRegistroProveedorActionPerformed
        try {
            Proveedor proveedor = new Proveedor();

            proveedor.setNombre(txtNombreProveedor.getText().trim());
            proveedor.setCuit(txtCuitProveedor.getText().trim());
            proveedor.setTelefono(txtTelefonoProveedor.getText().trim());
            proveedor.setMail(txtEmailProveedor.getText().trim());
            proveedor.setDomicilio(txtDireccionProveedor.getText().trim());
            proveedor.setRubro(txtRubroProveedor.getText().trim());

            NProveedor negocioProveedor = new NProveedor();
            negocioProveedor.create(proveedor);

            JOptionPane.showMessageDialog(
                    this,
                    "Proveedor registrado correctamente.",
                    "Registro exitoso",
                    JOptionPane.INFORMATION_MESSAGE
            );

            txtNombreProveedor.setText("");
            txtCuitProveedor.setText("");
            txtTelefonoProveedor.setText("");
            txtEmailProveedor.setText("");
            txtDireccionProveedor.setText("");
            txtRubroProveedor.setText("");

            panelRegistrarProveedor.setVisible(false);
            panelListaProveedores.setVisible(true);

            cargarTablaProveedores();

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Error al registrar proveedor",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }//GEN-LAST:event_btnConfirmarRegistroProveedorActionPerformed

    private void cargarTablaProveedores() {
        formatearTablaProveedores();
        try {
            NProveedor negocioProveedor = new NProveedor();

            ArrayList<Proveedor> proveedores = negocioProveedor.listar();

            mostrarProveedoresEnTabla(proveedores);

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Error al cargar proveedores",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void formatearTablaProveedores() {
        tablaProveedores.setRowSorter(null);
        tablaProveedores.getColumnModel().getColumn(0).setPreferredWidth(200);
        tablaProveedores.getColumnModel().getColumn(1).setPreferredWidth(100);
        tablaProveedores.getColumnModel().getColumn(2).setPreferredWidth(87);
        tablaProveedores.getColumnModel().getColumn(3).setPreferredWidth(200);
        tablaProveedores.getColumnModel().getColumn(4).setPreferredWidth(200);
        tablaProveedores.getColumnModel().getColumn(5).setPreferredWidth(150);
        tablaProveedores.getColumnModel().getColumn(6).setPreferredWidth(70);
        tablaProveedores.setRowHeight(30);
        DefaultTableCellRenderer centro = new DefaultTableCellRenderer();
        centro.setHorizontalAlignment(SwingConstants.CENTER);
        tablaProveedores.getColumnModel().getColumn(0).setCellRenderer(centro);
        tablaProveedores.getColumnModel().getColumn(1).setCellRenderer(centro);
        tablaProveedores.getColumnModel().getColumn(2).setCellRenderer(centro);
        tablaProveedores.getColumnModel().getColumn(3).setCellRenderer(centro);
        tablaProveedores.getColumnModel().getColumn(4).setCellRenderer(centro);
        tablaProveedores.getColumnModel().getColumn(5).setCellRenderer(centro);
        tablaProveedores.getColumnModel().getColumn(6).setCellRenderer(centro);
        tablaProveedores.setAutoResizeMode(tablaProveedores.AUTO_RESIZE_OFF);

    }

    private void mostrarProveedoresEnTabla(ArrayList<Proveedor> proveedores) {

        DefaultTableModel modelo
                = (DefaultTableModel) tablaProveedores.getModel();

        modelo.setRowCount(0);

        for (Proveedor proveedor : proveedores) {

            Object[] fila = {
                proveedor.getNombre(),
                proveedor.getCuit(),
                proveedor.getTelefono(),
                proveedor.getMail(),
                proveedor.getDomicilio(),
                proveedor.getRubro(),
                proveedor.getEstado()
            };

            modelo.addRow(fila);
        }
    }

    private void btnRegistrarProveedorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegistrarProveedorActionPerformed
        panelListaProveedores.setVisible(false);
        panelRegistrarProveedor.setVisible(true);
        panelModificarProveedor.setVisible(false);
    }//GEN-LAST:event_btnRegistrarProveedorActionPerformed

    private void btnEliminarProveedorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarProveedorActionPerformed
        int filaSeleccionada = tablaProveedores.getSelectedRow();

        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Debe seleccionar un proveedor para desactivar.",
                    "Desactivar proveedor",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String cuitSeleccionado = tablaProveedores
                .getValueAt(filaSeleccionada, 1)
                .toString();

        try {

            NProveedor negocioProveedor = new NProveedor();

            Proveedor proveedorAEliminar = null;

            for (Proveedor proveedor : negocioProveedor.listar()) {

                if (cuitSeleccionado.equals(proveedor.getCuit())) {
                    proveedorAEliminar = proveedor;
                    break;
                }
            }

            if (proveedorAEliminar == null) {
                throw new Exception("No se encontró el proveedor seleccionado.");
            }

            // Evitar intentar desactivar un proveedor que ya está inactivo
            if ("Inactivo".equalsIgnoreCase(proveedorAEliminar.getEstado())) {

                JOptionPane.showMessageDialog(
                        this,
                        "El proveedor ya se encuentra inactivo.",
                        "Desactivar proveedor",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            // Confirmar desactivación
            int respuesta = JOptionPane.showConfirmDialog(
                    this,
                    "¿Está seguro de que desea desactivar al proveedor \""
                    + proveedorAEliminar.getNombre() + "\"?",
                    "Confirmar desactivación",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );

            if (respuesta != JOptionPane.YES_OPTION) {
                return;
            }

            // Desactivar proveedor
            negocioProveedor.desactivar(proveedorAEliminar);

            JOptionPane.showMessageDialog(
                    this,
                    "Proveedor desactivado correctamente.",
                    "Desactivación exitosa",
                    JOptionPane.INFORMATION_MESSAGE
            );

            // Actualizar listado
            cargarTablaProveedores();

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Error al desactivar proveedor",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }//GEN-LAST:event_btnEliminarProveedorActionPerformed

    private void btnBuscarProveedorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarProveedorActionPerformed
        buscarProveedores(true);
    }//GEN-LAST:event_btnBuscarProveedorActionPerformed

    private void btnExportarProveedoresActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportarProveedoresActionPerformed

        if (tablaProveedores.getRowCount() == 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "No hay proveedores para exportar.",
                    "Exportar proveedores",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Guardar listado de proveedores");
            chooser.setSelectedFile(new File("listado_proveedores.xls"));

            if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
                return;
            }

            File archivo = chooser.getSelectedFile();

            if (!archivo.getName().toLowerCase().endsWith(".xls")) {
                archivo = new File(archivo.getAbsolutePath() + ".xls");
            }

            DefaultTableModel modelo
                    = (DefaultTableModel) tablaProveedores.getModel();

            try (PrintWriter pw = new PrintWriter(
                    new OutputStreamWriter(
                            new FileOutputStream(archivo),
                            StandardCharsets.UTF_8))) {

                pw.println("<html>");
                pw.println("<head>");
                pw.println("<meta charset='UTF-8'>");
                pw.println("</head>");
                pw.println("<body>");

                pw.println("<h2>Listado de Proveedores</h2>");

                pw.println("<table border='1'>");

                // Encabezados
                pw.println(
                        "<tr style='font-weight:bold; background-color:#D9EAF7;'>"
                );

                for (int columna = 0;
                        columna < modelo.getColumnCount();
                        columna++) {

                    pw.println(
                            "<td>"
                            + modelo.getColumnName(columna)
                            + "</td>"
                    );
                }

                pw.println("</tr>");

                // Datos
                for (int fila = 0;
                        fila < modelo.getRowCount();
                        fila++) {

                    pw.println("<tr>");

                    for (int columna = 0;
                            columna < modelo.getColumnCount();
                            columna++) {

                        Object valor
                                = modelo.getValueAt(fila, columna);

                        String texto
                                = valor != null
                                        ? valor.toString()
                                        : "";

                        pw.println(
                                "<td style='mso-number-format:\"\\@\";'>"
                                + texto
                                + "</td>"
                        );
                    }

                    pw.println("</tr>");
                }

                pw.println("</table>");
                pw.println("</body>");
                pw.println("</html>");
            }

            Utilidades.AbrirArchivo.abrirOAvisar(this, archivo);

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error al generar Excel:\n" + e.getMessage(),
                    "Error al exportar",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }//GEN-LAST:event_btnExportarProveedoresActionPerformed

    private void btnLimpiarFiltrosProveedorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarFiltrosProveedorActionPerformed
        txtBuscarRazonSocial.setText("");
        txtBuscarRubro.setText("");
        cbBuscarEstado.setSelectedItem("Todos");

        cargarTablaProveedores();
    }//GEN-LAST:event_btnLimpiarFiltrosProveedorActionPerformed

    private void btnCancelarModificacionProveedorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarModificacionProveedorActionPerformed
        panelModificarProveedor.setVisible(false);
        panelListaProveedores.setVisible(true);

        proveedorSeleccionado = null;
    }//GEN-LAST:event_btnCancelarModificacionProveedorActionPerformed

    private void btnGuardarModificacionProveedorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarModificacionProveedorActionPerformed
        try {

            if (proveedorSeleccionado == null) {
                throw new Exception("No hay ningún proveedor seleccionado.");
            }

            // Actualizar el objeto con los datos ingresados
            proveedorSeleccionado.setNombre(
                    txtNombreModificarProveedor.getText().trim()
            );

            proveedorSeleccionado.setCuit(
                    txtCuitModificarProveedor.getText().trim()
            );

            proveedorSeleccionado.setTelefono(
                    txtTelefonoModificarProveedor.getText().trim()
            );

            proveedorSeleccionado.setMail(
                    txtEmailModificarProveedor.getText().trim()
            );

            proveedorSeleccionado.setDomicilio(
                    txtDireccionModificarProveedor.getText().trim()
            );

            proveedorSeleccionado.setRubro(
                    txtRubroModificarProveedor.getText().trim()
            );

            // Guardar modificación
            NProveedor negocioProveedor = new NProveedor();
            negocioProveedor.update(proveedorSeleccionado);

            JOptionPane.showMessageDialog(
                    this,
                    "Proveedor modificado correctamente.",
                    "Modificación exitosa",
                    JOptionPane.INFORMATION_MESSAGE
            );

            // Actualizar tabla
            cargarTablaProveedores();

            // Volver al listado
            panelModificarProveedor.setVisible(false);
            panelListaProveedores.setVisible(true);

            // Ya terminamos de trabajar con este proveedor
            proveedorSeleccionado = null;

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Error al modificar proveedor",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }//GEN-LAST:event_btnGuardarModificacionProveedorActionPerformed

    private void btnModificarProveedorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnModificarProveedorActionPerformed
        int filaSeleccionada = tablaProveedores.getSelectedRow();

        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Debe seleccionar un proveedor para modificar.",
                    "Modificar proveedor",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String cuitSeleccionado = tablaProveedores
                .getValueAt(filaSeleccionada, 1)
                .toString();

        try {
            NProveedor negocioProveedor = new NProveedor();

            proveedorSeleccionado = null;

            for (Proveedor proveedor : negocioProveedor.listar()) {

                if (cuitSeleccionado.equals(proveedor.getCuit())) {
                    proveedorSeleccionado = proveedor;
                    break;
                }
            }

            if (proveedorSeleccionado == null) {
                throw new Exception("No se encontró el proveedor seleccionado.");
            }

            // Cargar los datos en el formulario de modificación
            txtNombreModificarProveedor.setText(proveedorSeleccionado.getNombre());
            txtCuitModificarProveedor.setText(proveedorSeleccionado.getCuit());
            txtTelefonoModificarProveedor.setText(proveedorSeleccionado.getTelefono());
            txtEmailModificarProveedor.setText(proveedorSeleccionado.getMail());
            txtDireccionModificarProveedor.setText(proveedorSeleccionado.getDomicilio());
            txtRubroModificarProveedor.setText(proveedorSeleccionado.getRubro());

            // Cambiar de panel
            panelListaProveedores.setVisible(false);
            panelRegistrarProveedor.setVisible(false);
            panelModificarProveedor.setVisible(true);

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Error al cargar proveedor",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }//GEN-LAST:event_btnModificarProveedorActionPerformed

    private void btnProveedores4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProveedores4ActionPerformed
        clickProveedores();
    }//GEN-LAST:event_btnProveedores4ActionPerformed

    private void btnAOfertasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAOfertasActionPerformed
        seleccionarListas(true);
    }//GEN-LAST:event_btnAOfertasActionPerformed

    private void btnAPromocionesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAPromocionesActionPerformed
        seleccionarListas(false);
    }//GEN-LAST:event_btnAPromocionesActionPerformed

    private void EstadodePromoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_EstadodePromoActionPerformed
    }//GEN-LAST:event_EstadodePromoActionPerformed

    private void txtPromocionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtPromocionActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtPromocionActionPerformed

    private final NOferta nOferta = new NOferta();
    private final java.util.Map<DetalleVenta, String> detalleOfertasVenta = new java.util.IdentityHashMap<>();
    private final java.util.Map<DetalleVenta, Negocio.CalculadoraPrecios.Grupo> gruposPromoVenta = new java.util.IdentityHashMap<>();
    private int siguienteGrupoPromo = 1;
    private Modelos.Promocion promoVentaCargada;
    private final java.util.Map<Integer, Producto> productosVenta = new java.util.HashMap<>();
    private static final float INTERES_POR_CUOTA = 2f;

    private Producto productoVenta(int idProducto) {
        Producto p = productosVenta.get(idProducto);
        if (p == null) {
            p = new NProducto().select(idProducto);
            if (p != null) {
                productosVenta.put(idProducto, p);
            }
        }
        return p;
    }

    private void btGuardarPromoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btGuardarPromoActionPerformed
    }//GEN-LAST:event_btGuardarPromoActionPerformed

    private void btActivarPromoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btActivarPromoActionPerformed
    }//GEN-LAST:event_btActivarPromoActionPerformed

    private void btDesactivarPromo1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btDesactivarPromo1ActionPerformed
    }//GEN-LAST:event_btDesactivarPromo1ActionPerformed

    private void cbProductoOfertaItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cbProductoOfertaItemStateChanged
    }//GEN-LAST:event_cbProductoOfertaItemStateChanged

    private void PrecioNuevoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_PrecioNuevoKeyReleased
    }//GEN-LAST:event_PrecioNuevoKeyReleased

    private void jTextField11ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField11ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField11ActionPerformed

    private void btGuardarOfertaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btGuardarOfertaActionPerformed
    }//GEN-LAST:event_btGuardarOfertaActionPerformed

    private void btPrevisualizarPrecioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btPrevisualizarPrecioActionPerformed
    }//GEN-LAST:event_btPrevisualizarPrecioActionPerformed

    private void btLimpiarOfertaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btLimpiarOfertaActionPerformed
    }//GEN-LAST:event_btLimpiarOfertaActionPerformed

    private void btImprimirOfertaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btImprimirOfertaActionPerformed
    }//GEN-LAST:event_btImprimirOfertaActionPerformed
    private void btnFiltrarProductoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFiltrarProductoActionPerformed
        filtrarProductosP();
    }//GEN-LAST:event_btnFiltrarProductoActionPerformed

    private void btnLimpiarFiltroProductoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarFiltroProductoActionPerformed
        ajustandoFiltrosInventario = true;
        try {
            txtCodigoPP.setText("");
            txtDescripcionPP.setText("");
            if (cbRubroP1.getItemCount() > 0) {
                cbRubroP1.setSelectedIndex(0);
            }
            cbStockP.setSelectedIndex(0);
        } finally {
            ajustandoFiltrosInventario = false;
        }
        vistaInventario = VISTA_TODOS;
        cargarTablaProductosP();
    }//GEN-LAST:event_btnLimpiarFiltroProductoActionPerformed

    private void lblimg4MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lblimg4MouseClicked
        clickLogoAMP();
    }//GEN-LAST:event_lblimg4MouseClicked

    private void btnConfiguracionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnConfiguracionActionPerformed
        PanelInicioPresentacion.setVisible(false);
        PanelConfiguracion.setVisible(true);
        PanelConfigSeleccion.setVisible(true);
        PanelConfigMiNegocio.setVisible(false);
        PanelConfigPersonal.setVisible(false);
        PanelConfigRoles.setVisible(false);
    }//GEN-LAST:event_btnConfiguracionActionPerformed

    private void btnVolverAInicioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVolverAInicioActionPerformed
        PanelInicioPresentacion.setVisible(true);
        barritaEncabezado.setVisible(true);
        PanelConfiguracion.setVisible(false);
    }//GEN-LAST:event_btnVolverAInicioActionPerformed

    private void btnVolverASeleccionCActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVolverASeleccionCActionPerformed
        PanelConfigSeleccion.setVisible(true);
        PanelConfigMiNegocio.setVisible(false);
    }//GEN-LAST:event_btnVolverASeleccionCActionPerformed

    private void btnVolverASeleccionC1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVolverASeleccionC1ActionPerformed
        PanelConfigSeleccion.setVisible(true);
        PanelConfigPersonal.setVisible(false);
    }//GEN-LAST:event_btnVolverASeleccionC1ActionPerformed

    private void btnMiNegocioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMiNegocioActionPerformed
        if (!permitirConfiguracionGerencial()) {
            return;
        }
        PanelConfigSeleccion.setVisible(false);
        PanelConfigMiNegocio.setVisible(true);
        barritaEncabezado.setVisible(false);
        n = NNegocio.getNegocioActual();
        if (n != null) {
            txtNomEmpresa.setText(n.getNombreNegocio());
            txtDomEmpresa.setText(n.getDomicilioNegocio());
            txtProvEmpresa.setText(n.getProvinciaNegocio());
            txtTelEmpresa.setText(n.getTelefonoNegocio());
        }
    }//GEN-LAST:event_btnMiNegocioActionPerformed

    private void btnPersonalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPersonalActionPerformed
        if (!permitirConfiguracionGerencial()) {
            return;
        }
        PanelConfigSeleccion.setVisible(false);
        PanelConfigPersonal.setVisible(true);
        barritaEncabezado.setVisible(false);
        cargarRolesPersonal();
        cargarTablaPersonal();
        limpiarCamposPersonal();

    }//GEN-LAST:event_btnPersonalActionPerformed

    private boolean permitirConfiguracionGerencial() {
        try {
            new NUsuario().exigirGerencia(usuarioLogueado);
            return true;
        } catch (SecurityException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Acceso denegado", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "No se pudo verificar el permiso de Gerencia.",
                    "Acceso denegado", JOptionPane.WARNING_MESSAGE);
        }
        return false;
    }

    private void cargarTablaPersonal() {
        DefaultTableModel modelo = new DefaultTableModel(new Object[]{"Nombre", "Rol"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        try {
            listaUsuarios.clear();
            for (Usuario u : new NUsuario().listar(usuarioLogueado)) {
                listaUsuarios.add(u);
                modelo.addRow(new Object[]{u.getUsuario(), u.getIdRol().getNomRol()});
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al cargar el personal: " + e.getMessage());
        }

        tablaMiPersonal.setModel(modelo);
        tablaMiPersonal.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    }

    private void cargarRolesPersonal() {
        try {
            cbRolesPersonal.removeAllItems();
            for (Rol r : new NRol().listar()) {
                cbRolesPersonal.addItem(r);
            }
            cbRolesPersonal.setSelectedIndex(-1);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al cargar roles: " + e.getMessage());
        }
    }
    private void btnGuardarEmpresaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarEmpresaActionPerformed
        try {
            MNegocio n = new MNegocio(
                    1,
                    txtNomEmpresa.getText(),
                    txtDomEmpresa.getText(),
                    txtProvEmpresa.getText(),
                    txtTelEmpresa.getText()
            );

            boolean eraNuevo = !NNegocio.hayNegocioCargado();

            new NNegocio().guardar(n, usuarioLogueado);

            JOptionPane.showMessageDialog(this,
                    eraNuevo ? "Negocio registrado correctamente." : "Datos del negocio actualizados.",
                    "Éxito", JOptionPane.INFORMATION_MESSAGE);

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Datos incompletos", JOptionPane.WARNING_MESSAGE);

        } catch (Exception e) {

            JOptionPane.showMessageDialog(this, "Error al guardar el negocio: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnGuardarEmpresaActionPerformed

    private Usuario leerFormularioPersonal() {
        Usuario u = new Usuario(
                txtNomUsuario.getText(),
                new String(txtClaveUsuario.getPassword()),
                "Activo",
                txtTelUsuario.getText(),
                txtDomUsuario.getText(),
                txtMailUsuario.getText(),
                (Rol) cbRolesPersonal.getSelectedItem()
        );
        u.setId(idSeleccionadoUsuario);
        return u;
    }

    private void limpiarCamposPersonal() {
        idSeleccionadoUsuario = 0;
        txtNomUsuario.setText("");
        txtClaveUsuario.setText("");
        txtTelUsuario.setText("");
        txtDomUsuario.setText("");
        txtMailUsuario.setText("");
        cbRolesPersonal.setSelectedIndex(-1);
    }
    private void btnGuardarUsuarioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarUsuarioActionPerformed
        try {
            new NUsuario().registrar(leerFormularioPersonal(), usuarioLogueado);
            JOptionPane.showMessageDialog(this, "Usuario registrado.");
            limpiarCamposPersonal();
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Atención", JOptionPane.WARNING_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        cargarTablaPersonal();
    }//GEN-LAST:event_btnGuardarUsuarioActionPerformed

    private void cargarSeleccionado() {
        int fila = tablaMiPersonal.getSelectedRow();
        if (fila < 0) {
            return;
        }

        Usuario u = listaUsuarios.get(tablaMiPersonal.convertRowIndexToModel(fila));

        idSeleccionadoUsuario = u.getId();
        txtNomUsuario.setText(u.getUsuario());
        txtClaveUsuario.setText("");
        txtTelUsuario.setText(u.getTelefono() == null ? "" : u.getTelefono());
        txtDomUsuario.setText(u.getDomicilio() == null ? "" : u.getDomicilio());
        txtMailUsuario.setText(u.getMail() == null ? "" : u.getMail());
        seleccionarRolUsuario(u.getIdRol().getIdRol());
    }

    private void seleccionarRolUsuario(int idRol) {
        for (int i = 0; i < cbRolesPersonal.getItemCount(); i++) {
            if (cbRolesPersonal.getItemAt(i).getIdRol() == idRol) {
                cbRolesPersonal.setSelectedIndex(i);
                return;
            }
        }
    }
    private void tablaMiPersonalMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tablaMiPersonalMouseClicked
        cargarSeleccionado();
    }//GEN-LAST:event_tablaMiPersonalMouseClicked

    private void btnEliminarPersonalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarPersonalActionPerformed
        if (idSeleccionadoUsuario == 0) {
            JOptionPane.showMessageDialog(this, "Seleccioná un usuario de la tabla.");
            return;
        }
        int opcion = JOptionPane.showConfirmDialog(this,
                "¿Dar de baja a " + txtNomUsuario.getText() + "?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            new NUsuario().eliminar(idSeleccionadoUsuario, usuarioLogueado);
            JOptionPane.showMessageDialog(this, "Usuario dado de baja.");
            limpiarCamposPersonal();
            cargarTablaPersonal();
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Atención", JOptionPane.WARNING_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnEliminarPersonalActionPerformed

    private void btnModificarUsuarioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnModificarUsuarioActionPerformed
        if (idSeleccionadoUsuario == 0) {
            JOptionPane.showMessageDialog(this, "Seleccioná un usuario de la tabla.");
            return;
        }
        try {
            new NUsuario().modificar(leerFormularioPersonal(), usuarioLogueado);
            JOptionPane.showMessageDialog(this, "Usuario modificado.");
            limpiarCamposPersonal();
            cargarTablaPersonal();
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Atención", JOptionPane.WARNING_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }

    }//GEN-LAST:event_btnModificarUsuarioActionPerformed

    private void btnCaja4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCaja4ActionPerformed
        clickCaja();
    }//GEN-LAST:event_btnCaja4ActionPerformed

    private void btnLimpiarCamposPActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarCamposPActionPerformed
        txtNomUsuario.setText("");
        txtTelUsuario.setText("");
        txtDomUsuario.setText("");
        txtMailUsuario.setText("");
        txtClaveUsuario.setText("");
        cbRolesPersonal.setSelectedIndex(-1);
    }//GEN-LAST:event_btnLimpiarCamposPActionPerformed

    private void btnCerrarDCCActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCerrarDCCActionPerformed
        DetalleCCVenta.setVisible(false);
    }//GEN-LAST:event_btnCerrarDCCActionPerformed

    private void verDetallePCCActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_verDetallePCCActionPerformed
        verDetalleDesdePagos();
    }//GEN-LAST:event_verDetallePCCActionPerformed

    private void btnConfirmarPagoPCCActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnConfirmarPagoPCCActionPerformed
        confirmarPagoCC();
    }//GEN-LAST:event_btnConfirmarPagoPCCActionPerformed

    private void btnRolesVolverActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRolesVolverActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnRolesVolverActionPerformed

    private void btnRolesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRolesActionPerformed
        abrirPanelRoles();
    }//GEN-LAST:event_btnRolesActionPerformed

    private void btnAccesosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAccesosActionPerformed
        abrirPanelAccesos();
    }//GEN-LAST:event_btnAccesosActionPerformed

    private void chkRolVentasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkRolVentasActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_chkRolVentasActionPerformed

    private void btnAccVolverActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAccVolverActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnAccVolverActionPerformed

    private void chkAccVentasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkAccVentasActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_chkAccVentasActionPerformed

    private void chkRolInfOperativosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkRolInfOperativosActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_chkRolInfOperativosActionPerformed

    private void AgregarStockPActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AgregarStockPActionPerformed
        agregarStockSeleccionado();
    }//GEN-LAST:event_AgregarStockPActionPerformed

    private void btnInicio4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnInicio4ActionPerformed
        clickLogoAMP();
    }//GEN-LAST:event_btnInicio4ActionPerformed

    private void btnCerrarSesionAMPActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCerrarSesionAMPActionPerformed
        cerrarSesion();
    }//GEN-LAST:event_btnCerrarSesionAMPActionPerformed

    /**
     * Cierra la sesión del usuario actual y vuelve a la pantalla de inicio de sesión.
     * Se abre una ventana nueva para que no quede ningún dato ni estado del usuario anterior.
     */
    private void cerrarSesion() {
        if (cierreCajaOcupado || cierreCajaImprimiendo) {
            JOptionPane.showMessageDialog(this, "Esperá a que termine el cierre de caja antes de cerrar la sesión.",
                    "Cerrar sesión", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String nombre = usuarioLogueado == null ? "" : " de " + usuarioLogueado.getUsuario();
        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿Querés cerrar la sesión" + nombre + "?\nLo que no hayas guardado se va a perder.",
                "Cerrar sesión", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }
        usuarioLogueado = null;
        PPanelAMP inicioSesion = new PPanelAMP();
        inicioSesion.setVisible(true);
        dispose();
    }

    private void configurarInformeVentasDia() {
        tablaMetodosPagoInformeCaja.setModel(modeloInformeVentasDia());
        btnImprimirInformeCaja.setEnabled(false);
        btnImprimirInformeCaja.addActionListener(evt -> imprimirInformeVentasDia());
    }

    /**
     * Filas de totales del detalle de Cierre: se muestran resaltadas.
     */
    private static final java.util.Set<String> FILAS_TOTALES_CIERRE
            = java.util.Set.of("Total cobros", "Ingresos manuales", "Egresos de Caja");

    private void configurarCierreCaja() {
        tablaMetodosPagoInformeCaja.setModel(modeloCierreCaja());
        estiloTablaCierre();
        btnImprimirInformeCaja.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnImprimirInformeCaja.setFocusPainted(false);
        btnImprimirInformeCaja.setEnabled(false);
        atenuarDeshabilitados(btnImprimirInformeCaja);
        btnImprimirInformeCaja.addActionListener(evt -> imprimirCierreCaja());
    }

    /**
     * Tabla del detalle: concepto a la izquierda, números centrados y los
     * totales en negrita.
     */
    private void estiloTablaCierre() {
        javax.swing.table.DefaultTableCellRenderer renderer = new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(javax.swing.JTable tabla, Object valor, boolean sel,
                    boolean foco, int fila, int columna) {
                super.getTableCellRendererComponent(tabla, valor, sel, foco, fila, columna);
                boolean total = FILAS_TOTALES_CIERRE.contains(String.valueOf(tabla.getValueAt(fila, 0)));
                setHorizontalAlignment(columna == 0 ? javax.swing.SwingConstants.LEFT : javax.swing.SwingConstants.CENTER);
                setBorder(javax.swing.BorderFactory.createEmptyBorder(0, columna == 0 ? 12 : 0, 0, 0));
                setFont(tabla.getFont().deriveFont(total ? Font.BOLD : Font.PLAIN));
                if (!sel) {
                    setBackground(total ? new Color(226, 247, 249) : Color.WHITE);
                    setForeground(new Color(51, 51, 51));
                }
                return this;
            }
        };
        tablaMetodosPagoInformeCaja.setDefaultRenderer(Object.class, renderer);
        tablaMetodosPagoInformeCaja.setRowHeight(28);
        tablaMetodosPagoInformeCaja.setFillsViewportHeight(true);
        tablaMetodosPagoInformeCaja.setBackground(Color.WHITE);
        tablaMetodosPagoInformeCaja.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaMetodosPagoInformeCaja.getTableHeader().setReorderingAllowed(false);
        tablaMetodosPagoInformeCaja.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        scrollMetodosPagoInformeCaja.getViewport().setBackground(Color.WHITE);
    }

    private DefaultTableModel modeloCierreCaja() {
        return new DefaultTableModel(new String[]{"Concepto / método", "Operaciones", "Importe"}, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
    }

    private void agregarFilaCierre(DefaultTableModel modelo, NumberFormat moneda,
            String concepto, NCierreCaja.Importe importe) {
        modelo.addRow(new Object[]{concepto, importe.operaciones(), moneda.format(importe.total())});
    }

    /**
     * Vuelve el resumen a cero mientras se consulta (o si la consulta falla).
     */
    private void limpiarResumenCierre(String neto) {
        lblFechaCierreCaja.setText("-");
        lblCobrosCierreCaja.setText("-");
        lblIngresosCierreCaja.setText("-");
        lblEgresosCierreCaja.setText("-");
        lblTotalVentasTituloCaja.setText("Neto de Caja");
        lblTotalVentasInformeCaja.setText(neto);
        lblTotalVentasInformeCaja.setToolTipText(null);
    }

    private void mostrarCierreCaja() {
        mostrarVistaCaja("cierre");
        if (cierreCajaOcupado) {
            return;
        }
        cierreCajaOcupado = true;
        cierreCajaActual = null;
        btnImprimirInformeCaja.setEnabled(false);
        limpiarResumenCierre("Consultando...");
        lblEstadoCierreCaja.setForeground(new Color(51, 51, 51));
        lblEstadoCierreCaja.setText("Consultando los cobros y movimientos del día...");
        tablaMetodosPagoInformeCaja.setModel(modeloCierreCaja());
        new SwingWorker<Cierre, Void>() {
            @Override
            protected Cierre doInBackground() throws Exception {
                return new NCierreCaja().consultarHoy();
            }

            @Override
            protected void done() {
                try {
                    Cierre cierre = get();
                    DefaultTableModel modelo = modeloCierreCaja();
                    NumberFormat moneda = NumberFormat.getCurrencyInstance(new Locale("es", "AR"));
                    for (NCierreCaja.Metodo metodo : cierre.metodos()) {
                        agregarFilaCierre(modelo, moneda, metodo.nombre(), metodo.importe());
                    }
                    agregarFilaCierre(modelo, moneda, "Total cobros", cierre.cobros());
                    agregarFilaCierre(modelo, moneda, "Ingresos manuales", cierre.ingresosManuales());
                    agregarFilaCierre(modelo, moneda, "Egresos de Caja", cierre.egresosManuales());
                    if (cierre.omitidos() > 0) {
                        modelo.addRow(new Object[]{"Registros sin importe o tipo válido", cierre.omitidos(), null});
                    }
                    tablaMetodosPagoInformeCaja.setModel(modelo);
                    tablaMetodosPagoInformeCaja.getColumnModel().getColumn(0).setPreferredWidth(420);
                    tablaMetodosPagoInformeCaja.getColumnModel().getColumn(1).setPreferredWidth(160);
                    tablaMetodosPagoInformeCaja.getColumnModel().getColumn(2).setPreferredWidth(300);

                    lblFechaCierreCaja.setText(cierre.fecha().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
                    lblCobrosCierreCaja.setText(moneda.format(cierre.cobros().total()));
                    lblIngresosCierreCaja.setText(moneda.format(cierre.ingresosManuales().total()));
                    lblEgresosCierreCaja.setText(moneda.format(cierre.egresosManuales().total()));
                    lblTotalVentasInformeCaja.setText(moneda.format(cierre.neto()));
                    lblTotalVentasInformeCaja.setToolTipText("Cobros + ingresos manuales - egresos de Caja");
                    int operaciones = cierre.cobros().operaciones() + cierre.ingresosManuales().operaciones()
                            + cierre.egresosManuales().operaciones();
                    if (cierre.omitidos() > 0) {
                        lblTotalVentasTituloCaja.setText("Neto parcial de Caja");
                        lblEstadoCierreCaja.setForeground(new Color(185, 54, 54));
                        lblEstadoCierreCaja.setText("Hay " + cierre.omitidos()
                                + " registro(s) sin importe o tipo válido: el neto es parcial.");
                    } else if (operaciones == 0) {
                        lblEstadoCierreCaja.setText("Todavía no hay cobros ni movimientos registrados hoy.");
                    } else {
                        lblEstadoCierreCaja.setText(operaciones + (operaciones == 1 ? " operación registrada" : " operaciones registradas")
                                + " hoy. Actualizado a las " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm")) + ".");
                    }
                    cierreCajaActual = cierre;
                    btnImprimirInformeCaja.setEnabled(!cierreCajaImprimiendo);
                } catch (Exception ex) {
                    limpiarResumenCierre("No disponible");
                    lblEstadoCierreCaja.setForeground(new Color(185, 54, 54));
                    lblEstadoCierreCaja.setText("No se pudo cargar el cierre. Volvé a tocar Cierre para reintentar.");
                    logger.log(java.util.logging.Level.SEVERE, "Error al consultar el cierre de Caja", ex);
                    if (panelInformeVentasCaja.isShowing()) {
                        JOptionPane.showMessageDialog(PPanelAMP.this,
                                "No se pudo cargar el cierre. Vuelva a abrir Cierre para reintentar.",
                                "Cierre de Caja", JOptionPane.ERROR_MESSAGE);
                    }
                } finally {
                    cierreCajaOcupado = false;
                }
            }
        }.execute();
    }

    private void imprimirCierreCaja() {
        if (cierreCajaActual == null || cierreCajaOcupado || cierreCajaImprimiendo) {
            return;
        }
        Cierre cierre = cierreCajaActual;
        String responsable = usuarioLogueado.getUsuario();
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Guardar cierre de Caja");
        selector.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Documento PDF", "pdf"));
        selector.setSelectedFile(new java.io.File("Cierre_Caja_" + cierre.fecha() + ".pdf"));
        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        java.io.File elegido = selector.getSelectedFile();
        if (!elegido.getName().toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            elegido = new java.io.File(elegido.getParentFile(), elegido.getName() + ".pdf");
        }
        final java.io.File destino = elegido;
        final LocalDateTime emision = LocalDateTime.now();
        cierreCajaImprimiendo = true;
        btnImprimirInformeCaja.setEnabled(false);
        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                Utilidades.CierreCajaPdf.guardar(destino.toPath(), cierre, responsable, emision);
                return Utilidades.AbrirArchivo.abrir(destino);
            }

            @Override
            protected void done() {
                cierreCajaImprimiendo = false;
                btnImprimirInformeCaja.setEnabled(cierreCajaActual != null && !cierreCajaOcupado);
                try {
                    if (!get()) {
                        JOptionPane.showMessageDialog(PPanelAMP.this,
                                "El PDF se guard\u00f3 en " + destino.getAbsolutePath()
                                + ", pero no se pudo abrir autom\u00e1ticamente.",
                                "Cierre de Caja", JOptionPane.INFORMATION_MESSAGE);
                    }
                } catch (java.util.concurrent.ExecutionException ex) {
                    logger.log(java.util.logging.Level.WARNING, "No se pudo guardar el PDF del cierre.", ex.getCause());
                    JOptionPane.showMessageDialog(PPanelAMP.this,
                            "No se pudo guardar el PDF. Verific\u00e1 el destino y eleg\u00ed un nombre que no exista.",
                            "Cierre de Caja", JOptionPane.ERROR_MESSAGE);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                }
            }
        }.execute();
    }

    private record ResultadoHistorial(List<RegistroHistorialCaja> cobros, List<RegistroHistorialCaja> movimientos,
            List<Datos.DDevolucion.EntradaHistorial> devoluciones, List<Modelos.Transferencia> transferencias) {

    }

    private SwingWorker<ResultadoHistorial, Void> consultaHistorial;
    private boolean cambiandoFechasHistorial;
    private boolean devolucionesHistorialAutorizadas;

    private void configurarHistorialCaja() {
        CampoFechaCaja.conservarTexto(txtFechaDesdeHistorialCaja);
        CampoFechaCaja.conservarTexto(txtFechaHastaHistorialCaja);
        for (javax.swing.JTable tabla : new javax.swing.JTable[]{tablaCobrosHistorial, tablaMovimientosHistorial,
            tablaDevolucionesHistorial, tablaTransferenciasHistorial}) {
            estiloTablaHistorial(tabla);
        }
        anchosColumnas(tablaCobrosHistorial, 60, 190, 95, 100);
        anchosColumnas(tablaMovimientosHistorial, 115, 65, 165, 100);
        anchosColumnas(tablaDevolucionesHistorial, 105, 100, 110, 95, 95);
        devolucionesHistorialAutorizadas = usuarioLogueado != null && usuarioLogueado.getId() > 0
                && usuarioLogueado.getIdRol() != null && "Activo".equalsIgnoreCase(usuarioLogueado.getEstado())
                && ("Cajero".equalsIgnoreCase(usuarioLogueado.getIdRol().getNomRol())
                || "Gerente".equalsIgnoreCase(usuarioLogueado.getIdRol().getNomRol()));
        if (!devolucionesHistorialAutorizadas
                && panelDevolucionesHistorial.getBorder() instanceof javax.swing.border.TitledBorder borde) {
            borde.setTitle("Devoluciones (solo Cajero o Gerente)");
        }
        btnCajaHistorial.addActionListener(evt -> mostrarHistorialCaja());
        java.beans.PropertyChangeListener alCambiarFecha = evt -> {
            if (!cambiandoFechasHistorial) {
                buscarHistorialCaja(true);
            }
        };
        txtFechaDesdeHistorialCaja.addPropertyChangeListener("date", alCambiarFecha);
        txtFechaHastaHistorialCaja.addPropertyChangeListener("date", alCambiarFecha);
        mostrarHistorial(new ResultadoHistorial(List.of(), List.of(), List.of(), List.of()));
    }

    /**
     * Tablas de historial: texto centrado, el valor completo al pasar el mouse
     * y filas cómodas.
     */
    private static void estiloTablaHistorial(javax.swing.JTable tabla) {
        javax.swing.table.DefaultTableCellRenderer centrado = new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(javax.swing.JTable t, Object valor, boolean sel,
                    boolean foco, int fila, int columna) {
                super.getTableCellRendererComponent(t, valor, sel, foco, fila, columna);
                setToolTipText(valor == null ? null : valor.toString());
                return this;
            }
        };
        centrado.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setDefaultRenderer(Object.class, centrado);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.setRowHeight(24);
    }

    private SwingWorker<List<RegistroHistorialCaja>, Void> consultaMovimientos;

    /**
     * Ingresos y egresos cargados a mano en Movimientos, del más reciente al
     * más viejo. No incluye cobros, devoluciones (egresos de una devolución en
     * dinero) ni transferencias.
     */
    private void cargarHistorialMovimientos() {
        if (consultaMovimientos != null) {
            consultaMovimientos.cancel(true);
        }
        consultaMovimientos = new SwingWorker<>() {
            @Override
            protected List<RegistroHistorialCaja> doInBackground() throws SQLException {
                return nHistorialCaja.buscar(java.time.LocalDate.of(2000, 1, 1), java.time.LocalDate.now(),
                        "Todos", null, "Todos").stream()
                        .filter(r -> r.getOrigen() == RegistroHistorialCaja.Origen.MOVIMIENTO
                        && r.getComprobanteDevolucion() == null
                        && ("Ingreso".equals(r.getTipo()) || "Egreso".equals(r.getTipo())))
                        .sorted(java.util.Comparator.comparing(RegistroHistorialCaja::getFecha,
                                java.util.Comparator.nullsLast(java.util.Comparator.reverseOrder()))
                                .thenComparing(java.util.Comparator.comparingInt(RegistroHistorialCaja::getIdOrigen).reversed()))
                        .toList();
            }

            @Override
            protected void done() {
                if (consultaMovimientos != this) {
                    return;
                }
                consultaMovimientos = null;
                try {
                    mostrarHistorialMovimientos(get());
                } catch (java.util.concurrent.CancellationException ex) {
                } catch (Exception ex) {
                    logger.log(java.util.logging.Level.WARNING, "Error al consultar los movimientos de caja.", ex);
                    JOptionPane.showMessageDialog(PPanelAMP.this, "No se pudo consultar el historial de movimientos.",
                            "Movimientos de caja", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        consultaMovimientos.execute();
    }

    private void mostrarHistorialMovimientos(List<RegistroHistorialCaja> movimientos) {
        DefaultTableModel modelo = (DefaultTableModel) tablaHistMovM.getModel();
        modelo.setRowCount(0);
        for (RegistroHistorialCaja m : movimientos) {
            modelo.addRow(new Object[]{fechaHoraHistorial(m.getFecha(), false), m.getTipo(),
                valorHistorialCaja(m.getMotivo()), monedaHistorial(m.getMonto())});
        }
    }

    private static void anchosColumnas(javax.swing.JTable tabla, int... anchos) {
        for (int i = 0; i < anchos.length && i < tabla.getColumnCount(); i++) {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
    }

    /**
     * Abre Historial con las cuatro tablas del día de hoy.
     */
    private void mostrarHistorialCaja() {
        mostrarVistaCaja("historial");
        java.util.Date hoy = java.sql.Date.valueOf(java.time.LocalDate.now());
        cambiandoFechasHistorial = true;
        try {
            txtFechaDesdeHistorialCaja.setDate(hoy);
            txtFechaHastaHistorialCaja.setDate(hoy);
        } finally {
            cambiandoFechasHistorial = false;
        }
        buscarHistorialCaja(false);
    }

    private void buscarHistorialCaja(boolean avisar) {
        final java.time.LocalDate desde;
        final java.time.LocalDate hasta;
        try {
            desde = nHistorialCaja.interpretarFecha(CampoFechaCaja.texto(txtFechaDesdeHistorialCaja));
            hasta = nHistorialCaja.interpretarFecha(CampoFechaCaja.texto(txtFechaHastaHistorialCaja));
            if (desde.isAfter(hasta)) {
                throw new IllegalArgumentException("Desde no puede ser posterior a Hasta.");
            }
        } catch (IllegalArgumentException ex) {
            if (avisar) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Historial de Caja", JOptionPane.WARNING_MESSAGE);
            }
            return;
        }
        if (consultaHistorial != null) {
            consultaHistorial.cancel(true);
        }
        final boolean conDevoluciones = devolucionesHistorialAutorizadas;
        consultaHistorial = new SwingWorker<>() {
            @Override
            protected ResultadoHistorial doInBackground() throws SQLException {
                List<RegistroHistorialCaja> registros = nHistorialCaja.buscar(desde, hasta, "Todos", null, "Todos");
                List<RegistroHistorialCaja> cobros = registros.stream()
                        .filter(r -> r.getOrigen() != RegistroHistorialCaja.Origen.MOVIMIENTO).toList();
                List<RegistroHistorialCaja> movimientos = registros.stream()
                        .filter(r -> r.getOrigen() == RegistroHistorialCaja.Origen.MOVIMIENTO
                        && r.getComprobanteDevolucion() == null).toList();
                List<Datos.DDevolucion.EntradaHistorial> devoluciones = conDevoluciones
                        ? new Negocio.NDevolucion().listarHistorial(desde, hasta) : List.of();
                List<Modelos.Transferencia> transferencias
                        = new Negocio.NTransferencia().listarPorFechas(desde, hasta, "Todos");
                return new ResultadoHistorial(cobros, movimientos, devoluciones, transferencias);
            }

            @Override
            protected void done() {
                if (consultaHistorial != this) {
                    return;
                }
                consultaHistorial = null;
                try {
                    mostrarHistorial(get());
                } catch (java.util.concurrent.CancellationException ex) {
                } catch (Exception ex) {
                    logger.log(java.util.logging.Level.WARNING, "Error al consultar el historial de caja.", ex);
                    JOptionPane.showMessageDialog(PPanelAMP.this, "No se pudo consultar el historial de Caja.",
                            "Historial de Caja", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        consultaHistorial.execute();
    }

    private void mostrarHistorial(ResultadoHistorial r) {
        llenarTablaHistorial(tablaCobrosHistorial, lblTotalCobrosHistorial,
                r.cobros().stream().map(c -> new Object[]{valorHistorialCaja(c.getNumeroBoleta()),
            valorHistorialCaja(c.getCliente()), valorHistorialCaja(c.getMetodo()), monedaHistorial(c.getMonto())}).toList(),
                r.cobros().stream().map(RegistroHistorialCaja::getMonto).toList());
        llenarTablaHistorial(tablaMovimientosHistorial, lblTotalMovimientosHistorial,
                r.movimientos().stream().map(m -> new Object[]{fechaHoraHistorial(m.getFecha(), false), m.getTipo(),
            valorHistorialCaja(m.getMotivo()), monedaHistorial(m.getMonto())}).toList(),
                null);
        llenarTablaHistorial(tablaDevolucionesHistorial, lblTotalDevolucionesHistorial,
                r.devoluciones().stream().map(d -> new Object[]{fechaHoraHistorial(d.devolucion().getFechaRegistro(), false),
            valorHistorialCaja(d.devolucion().getNumeroComprobante()), valorHistorialCaja(d.cliente()),
            valorHistorialCaja(d.devolucion().getModalidadCompensacion()), monedaHistorial(d.importeDevuelto())}).toList(),
                r.devoluciones().stream().map(Datos.DDevolucion.EntradaHistorial::importeDevuelto).toList());
        llenarTablaHistorial(tablaTransferenciasHistorial, lblTotalTransferenciasHistorial,
                r.transferencias().stream().map(t -> new Object[]{fechaHoraHistorial(t.getFechaRegistro(), false),
            t.getTipo(), monedaHistorial(t.getMonto())}).toList(),
                null);
        lblTotalMovimientosHistorial.setText(totalConSigno(r.movimientos().stream()
                .map(m -> new Object[]{m.getTipo(), m.getMonto()}).toList(), r.movimientos().size()));
        lblTotalTransferenciasHistorial.setText(totalConSigno(r.transferencias().stream()
                .map(t -> new Object[]{t.getTipo(), t.getMonto()}).toList(), r.transferencias().size()));
    }

    private void llenarTablaHistorial(javax.swing.JTable tabla, JLabel total, List<Object[]> filas, List<BigDecimal> importes) {
        DefaultTableModel modelo = (DefaultTableModel) tabla.getModel();
        modelo.setRowCount(0);
        filas.forEach(modelo::addRow);
        if (importes != null) {
            BigDecimal suma = importes.stream().filter(java.util.Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
            total.setText(filas.size() + (filas.size() == 1 ? " operación" : " operaciones")
                    + "  ·  Total: " + monedaHistorial(suma));
        }
    }

    /**
     * "N operaciones · Ingresos − Egresos" para movimientos y transferencias.
     */
    private String totalConSigno(List<Object[]> tipoYMonto, int cantidad) {
        BigDecimal neto = BigDecimal.ZERO;
        for (Object[] f : tipoYMonto) {
            BigDecimal monto = f[1] == null ? BigDecimal.ZERO : (BigDecimal) f[1];
            neto = "Egreso".equalsIgnoreCase(String.valueOf(f[0])) ? neto.subtract(monto) : neto.add(monto);
        }
        return cantidad + (cantidad == 1 ? " operación" : " operaciones") + "  ·  Neto: " + monedaHistorial(neto);
    }

    private String valorHistorialCaja(Object valor) {
        return valor == null || valor.toString().isBlank() ? "—" : valor.toString();
    }

    private String fechaHoraHistorial(java.util.Date fecha, boolean soloFecha) {
        return fecha == null ? "—"
                : new java.text.SimpleDateFormat(soloFecha ? "dd/MM/yyyy" : "dd/MM/yyyy HH:mm").format(fecha);
    }

    private String monedaHistorial(BigDecimal importe) {
        return importe == null ? valorHistorialCaja(null)
                : NumberFormat.getCurrencyInstance(Locale.of("es", "AR")).format(importe);
    }

    private final Negocio.NCobroDirecto cobroDirecto = new Negocio.NCobroDirecto();
    private final java.util.Map<Integer, TarjetaCobroDirecto> tarjetasCobroDirecto = new java.util.HashMap<>();
    private final java.util.Set<Integer> cobrosDirectosPorVerificar = new java.util.HashSet<>();

    private void cargarVentasCobroDirecto() {
        try {
            for (int id : List.copyOf(cobrosDirectosPorVerificar)) {
                try {
                    boolean registrado = cobroDirecto.reconciliar(id);
                    cobrosDirectosPorVerificar.remove(id);
                    if (registrado) {
                        JOptionPane.showMessageDialog(this, "Se verificó el cobro de la venta " + id + ".");
                    }
                } catch (SQLException e) {
                    logger.log(java.util.logging.Level.WARNING, "Cobro directo todavía por verificar.", e);
                }
            }
            var pendientes = cobroDirecto.listar();
            var vigentes = new java.util.HashSet<Integer>();
            for (var venta : pendientes) {
                vigentes.add(venta.id());
            }
            for (int id : List.copyOf(tarjetasCobroDirecto.keySet())) {
                if (!vigentes.contains(id)) {
                    panelListaCobros.remove(tarjetasCobroDirecto.remove(id).panel);
                }
            }
            int posicion = 0;
            for (var venta : pendientes) {
                TarjetaCobroDirecto tarjeta = tarjetasCobroDirecto.get(venta.id());
                if (tarjeta == null || !tarjeta.venta.equals(venta)) {
                    if (tarjeta != null) {
                        panelListaCobros.remove(tarjeta.panel);
                    }
                    tarjeta = crearTarjetaCobroDirecto(venta);
                    tarjetasCobroDirecto.put(venta.id(), tarjeta);
                    panelListaCobros.add(tarjeta.panel);
                }
                tarjeta.cobrar.setEnabled(!cobrosDirectosPorVerificar.contains(venta.id()));
                panelListaCobros.setComponentZOrder(tarjeta.panel, posicion++);
            }
            actualizarListaCobroDirecto();
        } catch (SQLException e) {
            logger.log(java.util.logging.Level.WARNING, "No se pudieron consultar los cobros directos.", e);
            JOptionPane.showMessageDialog(this, "No se pudieron consultar los cobros directos.");
        }
    }

    private void actualizarListaCobroDirecto() {
        boolean vacia = panelListaCobros.getComponentCount() == 0;
        lblSinCobros.setVisible(vacia);
        scrollCobros.setVisible(!vacia);
        ajustarListaAlViewport(scrollCobros, panelListaCobros);
        panelListaCobros.revalidate();
        panelListaCobros.repaint();
        panelCobrosCaja.repaint();
    }

    static void ajustarListaAlViewport(javax.swing.JScrollPane scroll, JPanel lista) {
        int ancho = scroll.getViewport().getExtentSize().width;
        if (ancho <= 0) {
            return;
        }
        int alto = lista.getLayout().preferredLayoutSize(lista).height;
        Dimension preferido = new Dimension(ancho, alto);
        if (!preferido.equals(lista.getPreferredSize())) {
            lista.setPreferredSize(preferido);
            lista.revalidate();
        }
    }

    /**
     * Alto de cada tarjeta de cobro: el que tiene la plantilla en el diseñador.
     */
    private static final int ALTO_TARJETA_COBRO = 88;

    /**
     * La lista de cobros apila las tarjetas una debajo de otra. La tarjeta del
     * diseñador (panelTarjetaCobro) es solo la plantilla: cada venta pendiente
     * se dibuja igual a ella.
     */
    private void configurarListaCobros() {
        panelListaCobros.remove(panelTarjetaCobro);
        panelListaCobros.remove(lblSinCobros);
        panelListaCobros.setLayout(new javax.swing.BoxLayout(panelListaCobros, javax.swing.BoxLayout.Y_AXIS));
        panelCobrosCaja.add(lblSinCobros, new org.netbeans.lib.awtextra.AbsoluteConstraints(280, 330, 420, 40));
        lblSinCobros.setVisible(false);
    }

    private TarjetaCobroDirecto crearTarjetaCobroDirecto(Datos.DCobroDirecto.Pendiente venta) {
        TarjetaCobroDirecto tarjeta = new TarjetaCobroDirecto(venta);
        JPanel panel = tarjeta.panel;
        int ancho = panelTarjetaCobro.getPreferredSize().width;
        panel.setBorder(panelTarjetaCobro.getBorder());
        panel.setBackground(panelTarjetaCobro.getBackground());
        panel.setPreferredSize(new Dimension(ancho, ALTO_TARJETA_COBRO));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, ALTO_TARJETA_COBRO));
        panel.setMinimumSize(new Dimension(0, ALTO_TARJETA_COBRO));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setLayout(new LayoutTarjetaCobro(ancho));

        copiarControlCobro(panel, lblBoletaTitulo, new JLabel(lblBoletaTitulo.getText()));
        copiarControlCobro(panel, lblClienteTitulo, new JLabel(lblClienteTitulo.getText()));
        copiarControlCobro(panel, lblMontoTitulo, new JLabel(lblMontoTitulo.getText()));
        copiarControlCobro(panel, lblVendedorTitulo, new JLabel(lblVendedorTitulo.getText()));
        JLabel boleta = new JLabel(String.valueOf(venta.numero()));
        boleta.setToolTipText("Fecha: " + venta.fecha());
        copiarControlCobro(panel, lblBoletaCobro, boleta);
        JLabel cliente = new JLabel(venta.cliente());
        cliente.setToolTipText(venta.cliente());
        copiarControlCobro(panel, lblClienteCobro, cliente);
        copiarControlCobro(panel, lblMontoCobro, new JLabel(formatoImporteCobroDirecto(venta.total())));
        JLabel vendedor = new JLabel(venta.vendedor());
        vendedor.setToolTipText(venta.vendedor());
        copiarControlCobro(panel, lblVendedorCobro, vendedor);
        tarjeta.cobrar.setText(btnCobrarVenta.getText());
        copiarControlCobro(panel, btnCobrarVenta, tarjeta.cobrar);
        tarjeta.cobrar.addActionListener(e -> confirmarCobroDirecto(tarjeta));
        return tarjeta;
    }

    /**
     * Las columnas de la tarjeta se estiran a lo ancho de la lista, manteniendo
     * su proporción.
     */
    static final class LayoutTarjetaCobro extends org.netbeans.lib.awtextra.AbsoluteLayout {

        private final int anchoDiseno;

        LayoutTarjetaCobro(int anchoDiseno) {
            this.anchoDiseno = anchoDiseno;
        }

        @Override
        public void layoutContainer(java.awt.Container panel) {
            super.layoutContainer(panel);
            double escala = Math.max(0.5, (double) panel.getWidth() / anchoDiseno);
            for (Component control : panel.getComponents()) {
                java.awt.Rectangle r = control.getBounds();
                int x = (int) Math.round(r.x * escala);
                int derecha = (int) Math.round((r.x + r.width) * escala);
                control.setBounds(x, r.y, derecha - x, r.height);
            }
        }
    }

    /**
     * Copia el aspecto de un control de la plantilla (fuente, colores,
     * alineación, ícono, borde) y lo ubica en la misma posición que tiene en el
     * diseñador.
     */
    private void copiarControlCobro(JPanel panel, javax.swing.JComponent plantilla, javax.swing.JComponent control) {
        control.setFont(plantilla.getFont());
        control.setForeground(plantilla.getForeground());
        control.setBackground(plantilla.getBackground());
        control.setOpaque(plantilla.isOpaque());
        control.setFocusable(plantilla.isFocusable());
        control.setCursor(plantilla.getCursor());
        control.setBorder(plantilla.getBorder());
        if (plantilla instanceof JLabel origen && control instanceof JLabel etiqueta) {
            etiqueta.setHorizontalAlignment(origen.getHorizontalAlignment());
            etiqueta.setVerticalAlignment(origen.getVerticalAlignment());
            etiqueta.setIcon(origen.getIcon());
        }
        if (plantilla instanceof javax.swing.AbstractButton origen && control instanceof javax.swing.AbstractButton boton) {
            boton.setIcon(origen.getIcon());
            boton.setBorderPainted(origen.isBorderPainted());
            boton.setContentAreaFilled(origen.isContentAreaFilled());
            boton.setFocusPainted(origen.isFocusPainted());
            boton.setHorizontalAlignment(origen.getHorizontalAlignment());
            boton.setMargin(origen.getMargin());
        }
        java.awt.Rectangle r = posicionEnPlantilla(plantilla);
        panel.add(control, new org.netbeans.lib.awtextra.AbsoluteConstraints(r.x, r.y, r.width, r.height));
    }

    /**
     * Posición de diseño (x, y, ancho, alto) del control dentro de la
     * plantilla.
     */
    private java.awt.Rectangle posicionEnPlantilla(java.awt.Component control) {
        if (panelTarjetaCobro.getLayout() instanceof org.netbeans.lib.awtextra.AbsoluteLayout layout) {
            try {
                java.lang.reflect.Field campo = org.netbeans.lib.awtextra.AbsoluteLayout.class.getDeclaredField("constraints");
                campo.setAccessible(true);
                Object c = ((java.util.Map<?, ?>) campo.get(layout)).get(control);
                if (c instanceof org.netbeans.lib.awtextra.AbsoluteConstraints ac) {
                    Dimension pref = control.getPreferredSize();
                    return new java.awt.Rectangle(ac.x, ac.y, ac.width < 0 ? pref.width : ac.width,
                            ac.height < 0 ? pref.height : ac.height);
                }
            } catch (ReflectiveOperationException | RuntimeException ignorada) {
            }
        }
        return control.getBounds();
    }

    private void confirmarCobroDirecto(TarjetaCobroDirecto tarjeta) {
        var venta = tarjeta.venta;
        if (cobrosDirectosPorVerificar.contains(venta.id())) {
            return;
        }
        try {
            Negocio.NCobroDirecto.validarImporte(venta);
            MetodoPago medio = cobroDirecto.metodoDeVenta(venta.id());
            String mensaje = "Confirmá el cobro de la boleta " + venta.numero() + " por "
                    + formatoImporteCobroDirecto(venta.total()) + " (" + medio.getDescripcion() + ").";
            if (JOptionPane.showConfirmDialog(this, mensaje, "Cobro directo", JOptionPane.YES_NO_OPTION)
                    != JOptionPane.YES_OPTION) {
                return;
            }
            BigDecimal entregado = Negocio.NCobroDirecto.esEfectivo(medio.getDescripcion()) ? venta.total() : null;
            cobroDirecto.cobrar(venta.id(), medio.getIdMetodoPago(),
                    usuarioLogueado == null ? 0 : usuarioLogueado.getId(), venta.total(), entregado);
            panelListaCobros.remove(tarjeta.panel);
            tarjetasCobroDirecto.remove(venta.id());
            actualizarListaCobroDirecto();
            JOptionPane.showMessageDialog(this, "Cobro registrado correctamente.");
        } catch (Negocio.NCobroDirecto.ResultadoIncierto e) {
            cobrosDirectosPorVerificar.add(venta.id());
            tarjeta.cobrar.setEnabled(false);
            logger.log(java.util.logging.Level.WARNING, "Resultado del cobro directo incierto.", e);
            JOptionPane.showMessageDialog(this, e.getMessage() + "\nVolvé a Cobros para consultar el resultado.");
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        } catch (SQLException e) {
            logger.log(java.util.logging.Level.WARNING, "Error al registrar el cobro directo.", e);
            JOptionPane.showMessageDialog(this, "No se registró el cobro. Volvé a consultar la venta.");
        }
    }

    static final class TarjetaCobroDirecto {

        final Datos.DCobroDirecto.Pendiente venta;
        final JPanel panel = new JPanel();
        final JButton cobrar = new JButton();

        TarjetaCobroDirecto(Datos.DCobroDirecto.Pendiente venta) {
            this.venta = venta;
        }
    }

    private static String formatoImporteCobroDirecto(BigDecimal importe) {
        return NumberFormat.getCurrencyInstance(Locale.of("es", "AR")).format(importe);
    }

    private void btnRegistrarMovimientoCajaActionPerformed(java.awt.event.ActionEvent evt) {
        try {
            if (usuarioLogueado == null || usuarioLogueado.getId() <= 0) {
                throw new IllegalArgumentException("No hay un usuario autenticado valido para registrar el movimiento.");
            }
            String textoMonto = txtMontoMovimientoCaja.getText().trim();
            if (!textoMonto.matches("[0-9]{1,16}([.,][0-9]{1,2})?")) {
                throw new IllegalArgumentException("Ingrese un monto valido, sin separadores de miles y con hasta dos decimales (ejemplo: 1500,50).");
            }
            MovimientoCaja movimiento = new MovimientoCaja();
            movimiento.setTipoMovimiento((String) cbTipoMovimientoCaja.getSelectedItem());
            movimiento.setMonto(new BigDecimal(textoMonto.replace(',', '.')));
            String motivo = jTextArea1.getText().trim();
            if (motivo.length() > 250) {
                throw new IllegalArgumentException("El motivo no puede superar los 250 caracteres.");
            }
            movimiento.setMotivo(motivo);
            movimiento.setIdUsuarioRegistro(usuarioLogueado.getId());

            if (!new NMovimientoCaja().registrar(movimiento)) {
                JOptionPane.showMessageDialog(this, "No se pudo registrar el movimiento. Intente nuevamente.",
                        "Movimiento de caja", JOptionPane.ERROR_MESSAGE);
                return;
            }
            JOptionPane.showMessageDialog(this, "Movimiento de caja registrado correctamente.",
                    "Movimiento de caja", JOptionPane.INFORMATION_MESSAGE);
            txtMontoMovimientoCaja.setText("");
            jTextArea1.setText("");
            cbTipoMovimientoCaja.setSelectedItem("Ingreso");
            cargarHistorialMovimientos();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Revise el movimiento", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            logger.log(java.util.logging.Level.SEVERE, "Error al registrar el movimiento de caja", ex);
            JOptionPane.showMessageDialog(this, "No se pudo guardar el movimiento de caja. Verifique la conexion e intente nuevamente.",
                    "Movimiento de caja", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void configurarVistasCaja() {
        // El responsive general ya se aplicó al contenido de cada vista.
        // Solo el contenedor que las alterna cambia de layout.
        instalarVistasCaja(panelContenidoInicioCaja, panelBienvenidaCaja, panelCobrosCaja,
                panelMovimientoCaja, panelHistorialCaja, panelInformeVentasCaja);
        ((java.awt.CardLayout) panelContenidoInicioCaja.getLayout())
                .addLayoutComponent(panelTransferenciasCaja, "transferencias");
        ((java.awt.CardLayout) panelContenidoInicioCaja.getLayout())
                .addLayoutComponent(panelDevolucionesCaja, "devoluciones");
        configurarBienvenidaCaja();

    }

    static void instalarVistasCaja(JPanel contenedor, JPanel bienvenida, JPanel cobros,
            JPanel movimientos, JPanel historial, JPanel informe) {
        java.awt.CardLayout vistas = new java.awt.CardLayout();
        contenedor.setLayout(vistas);
        vistas.addLayoutComponent(bienvenida, "bienvenida");
        vistas.addLayoutComponent(cobros, "cobros");
        vistas.addLayoutComponent(movimientos, "movimientos");
        vistas.addLayoutComponent(historial, "historial");
        vistas.addLayoutComponent(informe, "cierre");
        vistas.show(contenedor, "bienvenida");
    }

    private void mostrarVistaCaja(String vista) {
        ((java.awt.CardLayout) panelContenidoInicioCaja.getLayout()).show(panelContenidoInicioCaja, vista);
        panelContenidoInicioCaja.repaint();
    }

    private void configurarTransferenciasCaja() {
        ControladorTransferencias controlador = new ControladorTransferencias(this, usuarioLogueado,
                new ControladorTransferencias.Controles(cbTipoTransferencia, txtMontoTransferencia,
                        txtMotivoTransferencia, txtReferenciaTransferencia, btnRegistrarTransferencia,
                        txtDesdeTransferencias, txtHastaTransferencias, cbTipoFiltroTransferencias,
                        btnBuscarTransferencias, btnLimpiarFiltrosTransferencias, tablaTransferencias,
                        lblValorIngresosTransferencias, lblValorEgresosTransferencias, lblValorBalanceTransferencias,
                        btnEditarTransferencia, btnCerrarTransferencia, btnEmitirInformeTransferencias),
                new Negocio.NTransferencia());
        btnIrTransferenciaCaja.addActionListener(evt -> {
            mostrarVistaCaja("transferencias");
            controlador.recargar();
        });
    }

    private void configurarDevolucionesCaja() {
        new ControladorDevoluciones(this, usuarioLogueado, new ControladorDevoluciones.Controles(
                txtBoletaDevolucion, btnBuscarVentaDevolucion, btnLimpiarDevolucion,
                lblClienteDevolucion, lblFechaVentaDevolucion, lblEstadoVentaDevolucion,
                lblTotalVentaDevolucion, lblModalidadVentaDevolucion, tablaProductosDevolucion,
                txtMotivoDevolucion, lblImporteTotalDevolucion, btnRealizarVale, btnDevolverDinero,
                btnHistorialDevoluciones, txtCantidadDevolucion), new Negocio.NDevolucion());
        atenuarDeshabilitados(btnBuscarVentaDevolucion, btnLimpiarDevolucion, btnRealizarVale,
                btnDevolverDinero, btnHistorialDevoluciones, btnRegistrarTransferencia, btnBuscarTransferencias,
                btnLimpiarFiltrosTransferencias, btnEditarTransferencia, btnCerrarTransferencia,
                btnEmitirInformeTransferencias);
        btnIrDevolucionCaja.addActionListener(evt -> mostrarVistaCaja("devoluciones"));
    }

    /**
     * Inicio de Caja: el texto (CAJA + descripción) a la izquierda y la imagen
     * a la derecha, centrados en la pantalla y escalados con el tamaño de la
     * ventana.
     */
    private void configurarBienvenidaCaja() {
        final java.awt.Font fuenteTitulo = lblTituloCajaInicio.getFont();
        final java.awt.Font fuenteSubtitulo = lblSubTituloCajaInicio.getFont();
        if (imgCajaInicio.getIcon() instanceof ImageIcon original) {
            imgCajaInicio.setIcon(new ImagenBienvenidaCaja(imgCajaInicio, original));
        }
        imgCajaInicio.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        imgCajaInicio.setVerticalAlignment(javax.swing.SwingConstants.CENTER);
        lblTituloCajaInicio.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblSubTituloCajaInicio.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblSubTituloCajaInicio.setVerticalAlignment(javax.swing.SwingConstants.TOP);

        panelBienvenidaCaja.setLayout(new java.awt.LayoutManager() {
            @Override
            public void layoutContainer(java.awt.Container panel) {
                int ancho = panel.getWidth();
                int alto = panel.getHeight();
                if (ancho <= 0 || alto <= 0) {
                    return;
                }
                double escala = Math.max(0.6, Math.min(ancho / 980.0, alto / 640.0));
                cambiarTamanoFuente(lblTituloCajaInicio, fuenteTitulo, escala);
                cambiarTamanoFuente(lblSubTituloCajaInicio, fuenteSubtitulo, escala);

                int anchoImagen = (int) Math.round(520 * escala);
                int altoImagen = (int) Math.round(360 * escala);
                int anchoTexto = (int) Math.round(400 * escala);
                int separacion = (int) Math.round(40 * escala);
                int x = Math.max(0, (ancho - (anchoTexto + separacion + anchoImagen)) / 2);

                int altoTitulo = lblTituloCajaInicio.getPreferredSize().height;
                int altoSubtitulo = lblSubTituloCajaInicio.getPreferredSize().height;
                int espacio = (int) Math.round(12 * escala);
                int y = (alto - (altoTitulo + espacio + altoSubtitulo)) / 2;
                lblTituloCajaInicio.setBounds(x, y, anchoTexto, altoTitulo);
                lblSubTituloCajaInicio.setBounds(x, y + altoTitulo + espacio, anchoTexto, altoSubtitulo);
                imgCajaInicio.setBounds(x + anchoTexto + separacion, (alto - altoImagen) / 2, anchoImagen, altoImagen);
            }

            @Override
            public Dimension preferredLayoutSize(java.awt.Container panel) {
                return new Dimension(980, 640);
            }

            @Override
            public Dimension minimumLayoutSize(java.awt.Container panel) {
                return new Dimension(0, 0);
            }

            @Override
            public void addLayoutComponent(String nombre, Component componente) {
            }

            @Override
            public void removeLayoutComponent(Component componente) {
            }
        });
    }

    /**
     * Escala la fuente de diseño de un label (solo si cambió, para no repetir
     * el layout).
     */
    private static void cambiarTamanoFuente(JLabel etiqueta, java.awt.Font original, double escala) {
        float tamano = (float) Math.round(original.getSize2D() * escala);
        if (etiqueta.getFont().getSize2D() != tamano) {
            etiqueta.setFont(original.deriveFont(tamano));
        }
    }

    /**
     * Los botones de color se ven grises mientras están deshabilitados, para
     * que no parezca que se pueden apretar. Al habilitarse recuperan su color.
     */
    private static void atenuarDeshabilitados(JButton... botones) {
        for (JButton boton : botones) {
            final Color fondo = boton.getBackground();
            final Color texto = boton.getForeground();
            Runnable aplicar = () -> {
                boton.setBackground(boton.isEnabled() ? fondo : new Color(210, 210, 210));
                boton.setForeground(boton.isEnabled() ? texto : new Color(120, 120, 120));
            };
            boton.addPropertyChangeListener("enabled", e -> aplicar.run());
            aplicar.run();
        }
    }

    /**
     * Mantiene "Cerrar sesión" y "Configuración" juntos en la esquina inferior izquierda
     * del inicio. El layout proporcional estira las posiciones al maximizar pero no el
     * texto, y los botones se separaban; acá se acomodan según el ancho de su contenido.
     */
    private void acomodarBotonesInicio() {
        java.awt.LayoutManager original = PanelInicioPresentacion.getLayout();
        if (!(original instanceof java.awt.LayoutManager2 proporcional)) {
            return;
        }
        PanelInicioPresentacion.setLayout(new java.awt.LayoutManager2() {
            @Override
            public void layoutContainer(java.awt.Container padre) {
                proporcional.layoutContainer(padre);
                ubicarBotonesInicio();
            }

            @Override
            public void addLayoutComponent(Component c, Object restriccion) {
                proporcional.addLayoutComponent(c, restriccion);
            }

            @Override
            public void addLayoutComponent(String nombre, Component c) {
                proporcional.addLayoutComponent(nombre, c);
            }

            @Override
            public void removeLayoutComponent(Component c) {
                proporcional.removeLayoutComponent(c);
            }

            @Override
            public Dimension preferredLayoutSize(java.awt.Container padre) {
                return proporcional.preferredLayoutSize(padre);
            }

            @Override
            public Dimension minimumLayoutSize(java.awt.Container padre) {
                return proporcional.minimumLayoutSize(padre);
            }

            @Override
            public Dimension maximumLayoutSize(java.awt.Container padre) {
                return proporcional.maximumLayoutSize(padre);
            }

            @Override
            public float getLayoutAlignmentX(java.awt.Container padre) {
                return proporcional.getLayoutAlignmentX(padre);
            }

            @Override
            public float getLayoutAlignmentY(java.awt.Container padre) {
                return proporcional.getLayoutAlignmentY(padre);
            }

            @Override
            public void invalidateLayout(java.awt.Container padre) {
                proporcional.invalidateLayout(padre);
            }
        });
        PanelInicioPresentacion.revalidate();
    }

    private void ubicarBotonesInicio() {
        final int margen = 20;
        final int separacion = 12;
        int alto = Math.max(btnCerrarSesionAMP.getPreferredSize().height,
                btnConfiguracion.getPreferredSize().height);
        int y = PanelInicioPresentacion.getHeight() - alto - margen;
        int anchoCerrar = btnCerrarSesionAMP.getPreferredSize().width;
        btnCerrarSesionAMP.setBounds(margen, y, anchoCerrar, alto);
        btnConfiguracion.setBounds(margen + anchoCerrar + separacion, y,
                btnConfiguracion.getPreferredSize().width, alto);
    }

    private void configurarInicioResponsive() {
        for (JButton b : new JButton[]{btnConfiguracion, btnCerrarSesionAMP}) {
            b.setOpaque(false);
            b.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 10, 4, 14));
            b.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        }
        if (!(imgAmp1.getIcon() instanceof ImageIcon original)) {
            return;
        }
        ImagenFondo fondo = new ImagenFondo(imgAmp1, original);
        imgAmp1.setIcon(fondo);
        Runnable colorBoton = () -> btnConfiguracion.setForeground(
                fondo.esOscuro(btnConfiguracion.getBounds()) ? Color.WHITE : new Color(20, 52, 83));
        PanelInicioPresentacion.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                javax.swing.SwingUtilities.invokeLater(colorBoton);
            }
        });
        colorBoton.run();
    }

    private static int anchoEnDiseno(Component control) {
        if (control.getParent() != null
                && control.getParent().getLayout() instanceof org.netbeans.lib.awtextra.AbsoluteLayout layout) {
            try {
                java.lang.reflect.Field campo = org.netbeans.lib.awtextra.AbsoluteLayout.class.getDeclaredField("constraints");
                campo.setAccessible(true);
                if (((java.util.Map<?, ?>) campo.get(layout)).get(control) instanceof org.netbeans.lib.awtextra.AbsoluteConstraints ac && ac.width > 0) {
                    return ac.width;
                }
            } catch (ReflectiveOperationException | RuntimeException ignorada) {
            }
        }
        return control.getPreferredSize().width;
    }

    static final class BienvenidaCentrada implements java.awt.LayoutManager {

        private static final double ANCHO_DISENO = 980;
        private static final double ALTO_DISENO = 640;
        private final JLabel imagen;
        private final int anchoImagenDiseno;
        private final int altoImagenDiseno;
        private final boolean imagenALaIzquierda;
        private final JLabel[] textos;
        private final java.awt.Font[] fuentes;

        BienvenidaCentrada(JLabel imagen, int anchoImagenDiseno, boolean imagenALaIzquierda, JLabel... textos) {
            this.imagen = imagen;
            this.imagenALaIzquierda = imagenALaIzquierda;
            this.textos = textos;
            this.fuentes = new java.awt.Font[textos.length];
            for (int i = 0; i < textos.length; i++) {
                fuentes[i] = textos[i].getFont();
            }
            int alto = anchoImagenDiseno;
            if (imagen.getIcon() instanceof ImageIcon original && original.getIconWidth() > 0) {
                alto = (int) Math.round(anchoImagenDiseno * original.getIconHeight() / (double) original.getIconWidth());
                imagen.setIcon(new ImagenBienvenidaCaja(imagen, original));
            }
            this.anchoImagenDiseno = anchoImagenDiseno;
            this.altoImagenDiseno = alto;
            imagen.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
            imagen.setVerticalAlignment(javax.swing.SwingConstants.CENTER);
        }

        @Override
        public void layoutContainer(java.awt.Container panel) {
            int ancho = panel.getWidth();
            int alto = panel.getHeight();
            if (ancho <= 0 || alto <= 0) {
                return;
            }
            double escala = Math.max(0.6, Math.min(ancho / ANCHO_DISENO, alto / ALTO_DISENO));
            int margen = (int) Math.round(30 * escala);
            double total = anchoBloque(escala);
            if (total > ancho - 2 * margen) {
                escala *= (ancho - 2 * margen) / total;
            }
            int anchoTexto = 0;
            int altoTexto = 0;
            int espacioTitulo = (int) Math.round(20 * escala);
            int espacioLineas = (int) Math.round(6 * escala);
            for (int i = 0; i < textos.length; i++) {
                cambiarTamanoFuente(textos[i], fuentes[i], escala);
                Dimension pref = textos[i].getPreferredSize();
                anchoTexto = Math.max(anchoTexto, pref.width);
                altoTexto += pref.height + (i == 0 ? 0 : (i == 1 ? espacioTitulo : espacioLineas));
            }
            int anchoImagen = (int) Math.round(anchoImagenDiseno * escala);
            int altoImagen = (int) Math.round(altoImagenDiseno * escala);
            int separacion = (int) Math.round(40 * escala);
            int x = Math.max(0, (ancho - (anchoTexto + separacion + anchoImagen)) / 2);
            int xImagen = imagenALaIzquierda ? x : x + anchoTexto + separacion;
            int xTexto = imagenALaIzquierda ? x + anchoImagen + separacion : x;
            imagen.setBounds(xImagen, (alto - altoImagen) / 2, anchoImagen, altoImagen);
            int y = (alto - altoTexto) / 2;
            for (int i = 0; i < textos.length; i++) {
                if (i > 0) {
                    y += i == 1 ? espacioTitulo : espacioLineas;
                }
                int altoLinea = textos[i].getPreferredSize().height;
                textos[i].setBounds(xTexto, y, anchoTexto, altoLinea);
                y += altoLinea;
            }
        }

        private double anchoBloque(double escala) {
            int anchoTexto = 0;
            for (int i = 0; i < textos.length; i++) {
                java.awt.Font fuente = fuentes[i].deriveFont((float) Math.round(fuentes[i].getSize2D() * escala));
                anchoTexto = Math.max(anchoTexto, textos[i].getFontMetrics(fuente).stringWidth(textos[i].getText())
                        + textos[i].getInsets().left + textos[i].getInsets().right);
            }
            return anchoTexto + 40 * escala + anchoImagenDiseno * escala;
        }

        @Override
        public Dimension preferredLayoutSize(java.awt.Container panel) {
            return new Dimension((int) ANCHO_DISENO, (int) ALTO_DISENO);
        }

        @Override
        public Dimension minimumLayoutSize(java.awt.Container panel) {
            return new Dimension(0, 0);
        }

        @Override
        public void addLayoutComponent(String nombre, Component componente) {
        }

        @Override
        public void removeLayoutComponent(Component componente) {
        }
    }

    static final class ImagenFondo implements javax.swing.Icon {

        private static final int DIFUMINADO = 60;
        private final JLabel etiqueta;
        private final java.awt.image.BufferedImage imagen;
        private final Color fondo;

        ImagenFondo(JLabel etiqueta, ImageIcon original) {
            this.etiqueta = etiqueta;
            int ancho = Math.max(1, original.getIconWidth());
            int alto = Math.max(1, original.getIconHeight());
            imagen = new java.awt.image.BufferedImage(ancho, alto, java.awt.image.BufferedImage.TYPE_INT_RGB);
            java.awt.Graphics2D g = imagen.createGraphics();
            g.drawImage(original.getImage(), 0, 0, null);
            g.dispose();
            fondo = new Color(imagen.getRGB(ancho / 2, 2));
        }

        @Override
        public int getIconWidth() {
            return Math.max(0, etiqueta.getWidth());
        }

        @Override
        public int getIconHeight() {
            return Math.max(0, etiqueta.getHeight());
        }

        private java.awt.Rectangle area() {
            int ancho = etiqueta.getWidth();
            int alto = etiqueta.getHeight();
            double escala = Math.min(ancho / (double) imagen.getWidth(), alto / (double) imagen.getHeight());
            int anchoFinal = (int) Math.round(imagen.getWidth() * escala);
            int altoFinal = (int) Math.round(imagen.getHeight() * escala);
            return new java.awt.Rectangle((ancho - anchoFinal) / 2, (alto - altoFinal) / 2, anchoFinal, altoFinal);
        }

        private int difuminado(java.awt.Rectangle r) {
            return (int) Math.round(DIFUMINADO * r.getWidth() / imagen.getWidth());
        }

        @Override
        public void paintIcon(Component componente, java.awt.Graphics grafico, int x, int y) {
            int ancho = etiqueta.getWidth();
            int alto = etiqueta.getHeight();
            if (ancho <= 0 || alto <= 0) {
                return;
            }
            java.awt.Rectangle r = area();
            int d = difuminado(r);
            java.awt.Graphics2D dibujo = (java.awt.Graphics2D) grafico.create();
            try {
                dibujo.setColor(fondo);
                dibujo.fillRect(0, 0, ancho, alto);
                dibujo.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,
                        java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                dibujo.drawImage(imagen, r.x, r.y, r.width, r.height, componente);
                Color transparente = new Color(fondo.getRed(), fondo.getGreen(), fondo.getBlue(), 0);
                if (r.x > 0) {
                    dibujo.setPaint(new java.awt.GradientPaint(r.x, 0, fondo, r.x + d, 0, transparente));
                    dibujo.fillRect(r.x, r.y, d, r.height);
                    dibujo.setPaint(new java.awt.GradientPaint(r.x + r.width - d, 0, transparente, r.x + r.width, 0, fondo));
                    dibujo.fillRect(r.x + r.width - d, r.y, d, r.height);
                }
                if (r.y > 0) {
                    dibujo.setPaint(new java.awt.GradientPaint(0, r.y, fondo, 0, r.y + d, transparente));
                    dibujo.fillRect(r.x, r.y, r.width, d);
                    dibujo.setPaint(new java.awt.GradientPaint(0, r.y + r.height - d, transparente, 0, r.y + r.height, fondo));
                    dibujo.fillRect(r.x, r.y + r.height - d, r.width, d);
                }
            } finally {
                dibujo.dispose();
            }
        }

        boolean esOscuro(java.awt.Rectangle zona) {
            if (etiqueta.getWidth() <= 0 || etiqueta.getHeight() <= 0 || zona.width <= 0 || zona.height <= 0) {
                return false;
            }
            java.awt.Rectangle r = area();
            int d = Math.max(1, difuminado(r));
            double suma = 0;
            int puntos = 0;
            for (int py = zona.y; py < zona.y + zona.height; py += 3) {
                for (int px = zona.x; px < zona.x + zona.width; px += 3) {
                    Color c = fondo;
                    if (r.contains(px, py)) {
                        int sx = Math.min(imagen.getWidth() - 1, (int) ((px - r.x) * imagen.getWidth() / (double) r.width));
                        int sy = Math.min(imagen.getHeight() - 1, (int) ((py - r.y) * imagen.getHeight() / (double) r.height));
                        Color img = new Color(imagen.getRGB(sx, sy));
                        double opaco = 1;
                        if (r.x > 0) {
                            opaco = Math.min(opaco, Math.min(px - r.x, r.x + r.width - px) / (double) d);
                        }
                        if (r.y > 0) {
                            opaco = Math.min(opaco, Math.min(py - r.y, r.y + r.height - py) / (double) d);
                        }
                        opaco = Math.max(0, Math.min(1, opaco));
                        c = new Color((int) (img.getRed() * opaco + fondo.getRed() * (1 - opaco)),
                                (int) (img.getGreen() * opaco + fondo.getGreen() * (1 - opaco)),
                                (int) (img.getBlue() * opaco + fondo.getBlue() * (1 - opaco)));
                    }
                    suma += 0.299 * c.getRed() + 0.587 * c.getGreen() + 0.114 * c.getBlue();
                    puntos++;
                }
            }
            return puntos > 0 && suma / puntos < 150;
        }
    }

    static final class ImagenBienvenidaCaja implements javax.swing.Icon {

        private final JLabel etiqueta;
        private final ImageIcon original;

        private final int anchoDiseno;

        ImagenBienvenidaCaja(JLabel etiqueta, ImageIcon original) {
            this(etiqueta, original, 0);
        }

        ImagenBienvenidaCaja(JLabel etiqueta, ImageIcon original, int anchoDiseno) {
            this.etiqueta = etiqueta;
            this.original = original;
            this.anchoDiseno = anchoDiseno;
        }

        private Dimension tamanoAjustado() {
            var margen = etiqueta.getInsets();
            int ancho = etiqueta.getWidth() - margen.left - margen.right;
            int alto = etiqueta.getHeight() - margen.top - margen.bottom;
            if (ancho <= 0 || alto <= 0 || original.getIconWidth() <= 0 || original.getIconHeight() <= 0) {
                return new Dimension();
            }
            double escala = Math.min((double) ancho / original.getIconWidth(), (double) alto / original.getIconHeight());
            if (anchoDiseno > 0) {
                escala = Math.min(escala, Math.max(1.0, etiqueta.getWidth() / (double) anchoDiseno));
            }
            return new Dimension((int) Math.round(original.getIconWidth() * escala),
                    (int) Math.round(original.getIconHeight() * escala));
        }

        @Override
        public int getIconWidth() {
            return tamanoAjustado().width;
        }

        @Override
        public int getIconHeight() {
            return tamanoAjustado().height;
        }

        @Override
        public void paintIcon(Component componente, java.awt.Graphics grafico, int x, int y) {
            Dimension tamano = tamanoAjustado();
            java.awt.Graphics2D dibujo = (java.awt.Graphics2D) grafico.create();
            try {
                dibujo.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,
                        java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                dibujo.drawImage(original.getImage(), x, y, tamano.width, tamano.height, componente);
            } finally {
                dibujo.dispose();
            }
        }
    }

    private void clickCaja() {
        ocultarModulos();
        marcarNavbar(btnCaja4);
        InicioPanel.setVisible(false);
        administracionPanel.setVisible(false);
        ventasPanel.setVisible(false);
        metodoPago.setVisible(false);
        productosPanel.setVisible(false);
        proveedoresPanel.setVisible(false);
        panelInicioCaja.setVisible(true);
        cajaPanel.setVisible(true);
        mostrarVistaCaja("bienvenida");
        marcarSubNavCaja(null);

        cajaPanel.revalidate();
        cajaPanel.repaint();
    }

    private void ocultarProveedores() {
        proveedoresPanel.setVisible(false);
        panelRegistrarProveedor.setVisible(false);
        panelModificarProveedor.setVisible(false);
        proveedorSeleccionado = null;
    }

    private void clickProveedores() {
        ocultarModulos();
        marcarNavbar(btnProveedores4);
        InicioPanel.setVisible(false);
        administracionPanel.setVisible(false);
        ventasPanel.setVisible(false);
        metodoPago.setVisible(false);
        productosPanel.setVisible(false);
        panelRegistrarProveedor.setVisible(false);
        panelModificarProveedor.setVisible(false);
        proveedorSeleccionado = null;
        panelListaProveedores.setVisible(true);
        proveedoresPanel.setVisible(true);
        cargarTablaProveedores();
        proveedoresPanel.revalidate();
        proveedoresPanel.repaint();
        cajaPanel.setVisible(false);
    }

    private static final String VISTA_TODOS = "TODOS";
    private static final String VISTA_SIN_STOCK = "SIN_STOCK";
    private static final String VISTA_BAJO_STOCK = "BAJO_STOCK";
    private static final String VISTA_ELIMINADOS = "ELIMINADOS";
    private String vistaInventario = VISTA_TODOS;
    private List<Producto> productosInventario = new ArrayList<>();
    private boolean ajustandoFiltrosInventario;
    private javax.swing.Timer demoraFiltroInventario;
    private javax.swing.Timer demoraFiltroProductosV;
    private javax.swing.Timer demoraBusquedaProveedores;

    private void configurarInventario() {
        demoraFiltroInventario = new javax.swing.Timer(220, e -> aplicarFiltrosInventario());
        demoraFiltroInventario.setRepeats(false);
        javax.swing.event.DocumentListener alEscribir = alCambiarTexto(demoraFiltroInventario);
        txtCodigoPP.getDocument().addDocumentListener(alEscribir);
        txtDescripcionPP.getDocument().addDocumentListener(alEscribir);
        txtCodigoPP.addActionListener(e -> aplicarFiltrosInventario());
        txtDescripcionPP.addActionListener(e -> aplicarFiltrosInventario());
        txtCodigoPP.setToolTipText("C\u00f3digo o parte del c\u00f3digo");
        txtDescripcionPP.setToolTipText("Palabras de la descripci\u00f3n, rubro, tipo o proveedor, en cualquier orden");
        cbRubroP1.addActionListener(e -> {
            if (!ajustandoFiltrosInventario) {
                aplicarFiltrosInventario();
            }
        });
        cbStockP.addActionListener(e -> {
            if (!ajustandoFiltrosInventario) {
                aplicarFiltrosInventario();
            }
        });
        btnSinStockP.addActionListener(e -> cambiarVistaInventario(VISTA_SIN_STOCK));
        btnBajoStockP.addActionListener(e -> cambiarVistaInventario(VISTA_BAJO_STOCK));
        btnEliminadosP.addActionListener(e -> cambiarVistaInventario(VISTA_ELIMINADOS));
        btnSinStockP.setToolTipText("Ver los productos sin stock");
        btnBajoStockP.setToolTipText("Ver los productos con stock por debajo del m\u00ednimo");
        btnEliminadosP.setToolTipText("Ver los productos dados de baja");
        AgregarStockP.setToolTipText("Agregar stock al producto seleccionado");
        tablaProductosP.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && tablaProductosP.getSelectedRow() >= 0
                        && !VISTA_ELIMINADOS.equals(vistaInventario)) {
                    AgregarStockP.doClick();
                }
            }
        });
        atenuarDeshabilitados(ModificarP, AgregarStockP);
        cargarRubrosInventario();
    }

    private javax.swing.event.DocumentListener alCambiarTexto(javax.swing.Timer demora) {
        return new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                demora.restart();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                demora.restart();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
            }
        };
    }

    @SuppressWarnings("unchecked")
    private void cargarRubrosInventario() {
        int idPrevio = rubroInventarioSeleccionado();
        ajustandoFiltrosInventario = true;
        try {
            JComboBox combo = cbRubroP1;
            cargarRubro(combo);
            combo.insertItemAt(new RubroProducto(0, "Todos"), 0);
            combo.setSelectedIndex(0);
            for (int i = 1; i < combo.getItemCount(); i++) {
                if (combo.getItemAt(i) instanceof RubroProducto rp && rp.getIdRubroProducto() == idPrevio) {
                    combo.setSelectedIndex(i);
                    break;
                }
            }
        } finally {
            ajustandoFiltrosInventario = false;
        }
    }

    private int rubroInventarioSeleccionado() {
        return cbRubroP1.getSelectedItem() instanceof RubroProducto rp ? rp.getIdRubroProducto() : 0;
    }

    private void cambiarVistaInventario(String vista) {
        vistaInventario = vista.equals(vistaInventario) ? VISTA_TODOS : vista;
        recargarInventario();
    }

    private void recargarInventario() {
        NProducto np = new NProducto();
        try {
            productosInventario = VISTA_ELIMINADOS.equals(vistaInventario) ? np.listarEliminados() : np.listar();
        } catch (Exception e) {
            productosInventario = new ArrayList<>();
            JOptionPane.showMessageDialog(this, "No se pudieron cargar los productos: " + e.getMessage(),
                    "Inventario", JOptionPane.ERROR_MESSAGE);
        }
        aplicarFiltrosInventario();
        actualizarDatosInventario();
    }

    private void aplicarFiltrosInventario() {
        if (demoraFiltroInventario != null) {
            demoraFiltroInventario.stop();
        }
        List<Producto> base = new ArrayList<>();
        for (Producto p : productosInventario) {
            if ((VISTA_SIN_STOCK.equals(vistaInventario) && !NProducto.sinStock(p))
                    || (VISTA_BAJO_STOCK.equals(vistaInventario) && !NProducto.bajoStock(p))) {
                continue;
            }
            base.add(p);
        }
        int orden = cbStockP.getSelectedIndex() == 1 ? NProducto.ORDEN_STOCK_ASC
                : cbStockP.getSelectedIndex() == 2 ? NProducto.ORDEN_STOCK_DESC : NProducto.ORDEN_NINGUNO;
        List<Producto> lista = NProducto.filtrar(base, txtCodigoPP.getText(), txtDescripcionPP.getText(),
                rubroInventarioSeleccionado(), orden);
        mostrarProductosInventario(lista);
        actualizarVistaInventario(lista.size(), base.size());
    }

    private void mostrarProductosInventario(List<Producto> lista) {
        String codigoPrevio = codigoProductoSeleccionadoP();
        NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(new Locale("es", "AR"));
        DefaultTableModel modelo = new DefaultTableModel(new Object[]{"Código", "Descripción", "Rubro", "Tipo",
            "Stock", "Precio Unitario", "Proveedor"}, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        for (Producto p : lista) {
            modelo.addRow(new Object[]{
                p.getCodigo(),
                p.getDescripcion(),
                p.getIdRubroProducto() != null ? p.getIdRubroProducto().getDescripcion() : "",
                p.getIdTipoProducto() != null ? p.getIdTipoProducto().getDescripcion() : "",
                NProducto.stockActual(p),
                formatoMoneda.format(p.getPrecioUnitario()),
                p.getIdProveedor() != null ? p.getIdProveedor().getNombre() : ""
            });
        }
        tablaProductosP.setModel(modelo);
        formatearTablaProductosP();
        seleccionarProductoP(codigoPrevio);
    }

    private String codigoProductoSeleccionadoP() {
        int fila = tablaProductosP.getSelectedRow();
        if (fila < 0 || tablaProductosP.getColumnCount() == 0) {
            return null;
        }
        Object valor = tablaProductosP.getValueAt(fila, 0);
        return valor == null ? null : valor.toString();
    }

    private void seleccionarProductoP(String codigo) {
        if (codigo == null) {
            return;
        }
        for (int i = 0; i < tablaProductosP.getRowCount(); i++) {
            if (codigo.equals(String.valueOf(tablaProductosP.getValueAt(i, 0)))) {
                tablaProductosP.setRowSelectionInterval(i, i);
                tablaProductosP.scrollRectToVisible(tablaProductosP.getCellRect(i, 0, true));
                return;
            }
        }
    }

    private void actualizarVistaInventario(int mostrados, int total) {
        String titulo = switch (vistaInventario) {
            case VISTA_SIN_STOCK -> "Inventario \u00b7 Sin stock";
            case VISTA_BAJO_STOCK -> "Inventario \u00b7 Bajo stock";
            case VISTA_ELIMINADOS -> "Inventario \u00b7 Eliminados";
            default -> "Inventario";
        };
        titulo += mostrados == total ? " (" + total + ")" : " (" + mostrados + " de " + total + ")";
        if (listaGestion.getBorder() instanceof javax.swing.border.TitledBorder borde) {
            borde.setTitle(titulo);
            listaGestion.repaint();
        }
        marcarBotonVista(btnSinStockP, VISTA_SIN_STOCK);
        marcarBotonVista(btnBajoStockP, VISTA_BAJO_STOCK);
        marcarBotonVista(btnEliminadosP, VISTA_ELIMINADOS);
        boolean eliminados = VISTA_ELIMINADOS.equals(vistaInventario);
        ModificarP.setEnabled(!eliminados);
        AgregarStockP.setEnabled(!eliminados);
        if (eliminados) {
            EliminarP.setText("Restaurar");
            EliminarP.setBackground(new Color(112, 175, 112));
            EliminarP.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/rehacer-blanco.png")));
            EliminarP.setToolTipText("Volver a activar el producto seleccionado");
        } else {
            EliminarP.setText("Eliminar ");
            EliminarP.setBackground(new Color(167, 51, 51));
            EliminarP.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/basura.png")));
            EliminarP.setToolTipText("Dar de baja el producto seleccionado (se conserva su historial)");
        }
    }

    private void marcarBotonVista(JButton boton, String vista) {
        boolean activa = vista.equals(vistaInventario);
        boton.setFont(boton.getFont().deriveFont(activa ? Font.BOLD : Font.PLAIN));
        if (boton.getBorder() instanceof javax.swing.border.TitledBorder borde) {
            String titulo = borde.getTitle().replace(" \u2713", "");
            borde.setTitle(activa ? titulo + " \u2713" : titulo);
            borde.setTitleFont(borde.getTitleFont().deriveFont(activa ? Font.BOLD : Font.PLAIN));
            boton.repaint();
        }
    }

    private void filtrarProductosP() {
        recargarInventario();
    }

    private Producto productoSeleccionadoInventario() throws Exception {
        String codigo = codigoProductoSeleccionadoP();
        if (codigo == null) {
            return null;
        }
        return new NProducto().buscarPorCodigo(codigo);
    }

    private void agregarStockSeleccionado() {
        Producto p;
        try {
            p = productoSeleccionadoInventario();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Agregar stock", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (p == null) {
            JOptionPane.showMessageDialog(this, "Seleccion\u00e1 un producto de la tabla para agregarle stock.",
                    "Agregar stock", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if (!p.isActivo()) {
            JOptionPane.showMessageDialog(this, "El producto est\u00e1 dado de baja. Restauralo para agregarle stock.",
                    "Agregar stock", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int actual = NProducto.stockActual(p);
        int minimo = p.getIdStockProducto() == null ? 0 : p.getIdStockProducto().getStockMin();
        int maximo = p.getIdStockProducto() == null ? 0 : p.getIdStockProducto().getStockMax();
        int tope = Math.max(1, Math.min(NProducto.MAXIMO_A_AGREGAR, Integer.MAX_VALUE - Math.max(0, actual)));
        javax.swing.JSpinner cantidad = new javax.swing.JSpinner(new javax.swing.SpinnerNumberModel(1, 1, tope, 1));
        cantidad.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        JLabel resultante = new JLabel();
        resultante.setFont(new Font("Segoe UI", Font.BOLD, 15));
        Runnable actualizar = () -> {
            int nuevo = actual + (Integer) cantidad.getValue();
            resultante.setText(String.valueOf(nuevo) + (maximo > 0 && nuevo > maximo ? "  (supera el m\u00e1ximo de " + maximo + ")" : ""));
            resultante.setForeground(maximo > 0 && nuevo > maximo ? new Color(180, 90, 0) : new Color(20, 52, 83));
        };
        cantidad.addChangeListener(e -> actualizar.run());
        actualizar.run();

        JPanel panel = new JPanel(new java.awt.GridBagLayout());
        java.awt.GridBagConstraints c = new java.awt.GridBagConstraints();
        c.anchor = java.awt.GridBagConstraints.WEST;
        c.insets = new java.awt.Insets(4, 4, 4, 12);
        Font etiqueta = new Font("Segoe UI", Font.PLAIN, 14);
        Font valor = new Font("Segoe UI", Font.BOLD, 14);
        String[][] filas = {
            {"Producto:", p.getCodigo() + " - " + p.getDescripcion()},
            {"Stock actual:", actual + "   (m\u00ednimo " + minimo + (maximo > 0 ? ", m\u00e1ximo " + maximo : "") + ")"}
        };
        int y = 0;
        for (String[] fila : filas) {
            c.gridx = 0;
            c.gridy = y;
            JLabel l = new JLabel(fila[0]);
            l.setFont(etiqueta);
            panel.add(l, c);
            c.gridx = 1;
            JLabel v = new JLabel(fila[1]);
            v.setFont(valor);
            panel.add(v, c);
            y++;
        }
        c.gridx = 0;
        c.gridy = y;
        JLabel lc = new JLabel("Cantidad a agregar:");
        lc.setFont(etiqueta);
        panel.add(lc, c);
        c.gridx = 1;
        c.fill = java.awt.GridBagConstraints.HORIZONTAL;
        panel.add(cantidad, c);
        c.fill = java.awt.GridBagConstraints.NONE;
        y++;
        c.gridx = 0;
        c.gridy = y;
        JLabel lr = new JLabel("Stock resultante:");
        lr.setFont(etiqueta);
        panel.add(lr, c);
        c.gridx = 1;
        panel.add(resultante, c);

        javax.swing.JFormattedTextField campo = ((javax.swing.JSpinner.DefaultEditor) cantidad.getEditor()).getTextField();
        campo.setColumns(8);
        campo.addAncestorListener(new javax.swing.event.AncestorListener() {
            @Override
            public void ancestorAdded(javax.swing.event.AncestorEvent e) {
                javax.swing.SwingUtilities.invokeLater(() -> {
                    campo.requestFocusInWindow();
                    campo.selectAll();
                });
            }

            @Override
            public void ancestorRemoved(javax.swing.event.AncestorEvent e) {
            }

            @Override
            public void ancestorMoved(javax.swing.event.AncestorEvent e) {
            }
        });

        while (true) {
            int opcion = JOptionPane.showConfirmDialog(this, panel, "Agregar stock",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (opcion != JOptionPane.OK_OPTION) {
                return;
            }
            try {
                campo.commitEdit();
                break;
            } catch (java.text.ParseException ex) {
                JOptionPane.showMessageDialog(this, "Ingres\u00e1 una cantidad entera entre 1 y " + tope + ".",
                        "Agregar stock", JOptionPane.WARNING_MESSAGE);
            }
        }
        int aAgregar = (Integer) cantidad.getValue();
        int nuevo = actual + aAgregar;
        if (maximo > 0 && nuevo > maximo && JOptionPane.showConfirmDialog(this,
                "El stock quedar\u00eda en " + nuevo + ", por encima del m\u00e1ximo (" + maximo + ").\n\u00bfAgregarlo igual?",
                "Agregar stock", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            new NProducto().agregarStock(p, aAgregar);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Agregar stock", JOptionPane.ERROR_MESSAGE);
            return;
        }
        recargarInventario();
        seleccionarProductoP(String.valueOf(p.getCodigo()));
        JOptionPane.showMessageDialog(this, "Stock de " + p.getDescripcion() + " actualizado: "
                + actual + " \u2192 " + nuevo + ".", "Agregar stock", JOptionPane.INFORMATION_MESSAGE);
    }

    private void bajaORestauracionSeleccionado() {
        String codigo = codigoProductoSeleccionadoP();
        boolean restaurar = VISTA_ELIMINADOS.equals(vistaInventario);
        if (codigo == null) {
            JOptionPane.showMessageDialog(this, restaurar
                    ? "Seleccion\u00e1 en la tabla el producto que quer\u00e9s restaurar."
                    : "Debe seleccionar un producto de la lista para eliminar un producto");
            return;
        }
        int fila = tablaProductosP.getSelectedRow();
        String descripcion = String.valueOf(tablaProductosP.getValueAt(fila, 1));
        String mensaje = restaurar
                ? "\u00bfRestaurar el producto " + codigo + " - " + descripcion + "?\nVuelve a aparecer en el inventario y en las ventas."
                : "\u00bfDar de baja el producto " + codigo + " - " + descripcion + "?\n"
                + "No se podr\u00e1 vender, pero se conservan sus ventas y su historial.\n"
                + "Pod\u00e9s recuperarlo despu\u00e9s desde Eliminados.";
        if (JOptionPane.showConfirmDialog(this, mensaje, restaurar ? "Restaurar producto" : "Confirmar eliminaci\u00f3n",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            NProducto np = new NProducto();
            int cod = Integer.parseInt(codigo);
            boolean hecho = restaurar ? np.restaurarPorCodigo(cod) : np.eliminarPorCodigo(cod);
            if (hecho) {
                JOptionPane.showMessageDialog(this, restaurar ? "Producto restaurado correctamente."
                        : "Producto dado de baja correctamente.");
            } else {
                JOptionPane.showMessageDialog(this, "No se encontr\u00f3 el producto o ya estaba "
                        + (restaurar ? "activo." : "dado de baja."));
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), restaurar ? "Restaurar producto" : "Eliminar producto",
                    JOptionPane.ERROR_MESSAGE);
        }
        recargarInventario();
    }

    private void configurarBusquedasEnVivo() {
        demoraFiltroProductosV = new javax.swing.Timer(250, e -> filtrarProductosV(false, false));
        demoraFiltroProductosV.setRepeats(false);
        txtDescBP.getDocument().addDocumentListener(alCambiarTexto(demoraFiltroProductosV));
        txtDescBP.addActionListener(e -> filtrarProductosV(false, true));
        txtDescBP.setToolTipText("C\u00f3digo o palabras de la descripci\u00f3n, en cualquier orden");

        demoraBusquedaProveedores = new javax.swing.Timer(300, e -> buscarProveedores(false));
        demoraBusquedaProveedores.setRepeats(false);
        javax.swing.event.DocumentListener proveedores = alCambiarTexto(demoraBusquedaProveedores);
        txtBuscarRazonSocial.getDocument().addDocumentListener(proveedores);
        txtBuscarRubro.getDocument().addDocumentListener(proveedores);
        txtBuscarRazonSocial.addActionListener(e -> buscarProveedores(true));
        txtBuscarRubro.addActionListener(e -> buscarProveedores(true));
        txtBuscarRazonSocial.setToolTipText("Raz\u00f3n social (palabras en cualquier orden) o CUIT");
    }

    private void buscarProveedores(boolean avisar) {
        if (demoraBusquedaProveedores != null) {
            demoraBusquedaProveedores.stop();
        }
        try {
            Object estado = cbBuscarEstado.getSelectedItem();
            ArrayList<Proveedor> proveedores = new NProveedor().buscar(txtBuscarRazonSocial.getText(),
                    txtBuscarRubro.getText(), estado == null ? "Todos" : estado.toString());
            mostrarProveedoresEnTabla(proveedores);
        } catch (Exception e) {
            if (avisar) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Error al buscar proveedores",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void filtrarProductosV(boolean porRubro, boolean avisar) {
        if (demoraFiltroProductosV != null) {
            demoraFiltroProductosV.stop();
        }
        RubroProducto rubro = porRubro && cbRubroV.getSelectedItem() instanceof RubroProducto r ? r : null;
        TipoProducto tipo = porRubro && cbTipoV.getSelectedItem() instanceof TipoProducto t ? t : null;
        String texto = txtDescBP.getText();
        DefaultTableModel modelo = new DefaultTableModel(new Object[]{"Código", "Descripción", "Precio Unitario",
            "Rubro", "Tipo"}, 0);
        NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(new Locale("es", "AR"));
        List<Producto> encontrados = NProducto.filtrar(new NProducto().listar(), "", texto,
                rubro == null ? 0 : rubro.getIdRubroProducto(), NProducto.ORDEN_NINGUNO);
        for (Producto p : encontrados) {
            if (tipo != null && (p.getIdTipoProducto() == null
                    || p.getIdTipoProducto().getIdTipoProducto() != tipo.getIdTipoProducto())) {
                continue;
            }
            modelo.addRow(new Object[]{
                p.getCodigo(),
                p.getDescripcion(),
                formatoMoneda.format(p.getPrecioUnitario()),
                p.getIdRubroProducto(),
                p.getIdTipoProducto()
            });
        }
        tablaProductosV.setModel(modelo);
        formatearTablaProductosV();
        if (avisar && modelo.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No se encontraron productos.");
        }
    }

    // =====================================================================================
    // AFG-55 - SECCIÓN ROLES dentro de PPanelAMP 
    private final NRol nRol = new NRol();
    private final NAccesosRol nAccesos = new NAccesosRol();
    private final Map<String, JCheckBox> checksRol = new LinkedHashMap<>();
    private boolean cargandoRoles = false;

// ------------------------------------------------------- inicialización
    /**
     * Llamar UNA vez, al final del constructor de PPanelAMP.
     */
    private void iniciarPanelRoles() {
        PanelConfigRoles.setVisible(false);          // arranca oculto; lo muestra la tarjeta Roles
        txtRolesDescripcion.setEditable(false);
        mapearChecksRol();
        configurarCascadaRol();
        cmbRolesRol.addActionListener(e -> {
            if (!cargandoRoles) {
                cargarRolSeleccionado();
            }
        });
        btnRolesGuardar.addActionListener(e -> guardarRol());
        btnRolesDescartar.addActionListener(e -> cargarRolSeleccionado());
        btnRolesVolver.addActionListener(e -> mostrarConfig(PanelConfigSeleccion));
    }

    /**
     * código de módulo -> checkbox del diseñador.
     */
    private void mapearChecksRol() {
        checksRol.put(Modulos.INFORMES, chkRolInformes);
        checksRol.put(Modulos.INFORMES_OPERATIVOS, chkRolInfOperativos);
        checksRol.put(Modulos.INFORMES_GERENCIALES, chkRolInfGerenciales);
        checksRol.put(Modulos.ESTADISTICAS, chkRolEstadisticas);
        checksRol.put(Modulos.ESTAD_VENDEDORES, chkRolEstVendedores);
        checksRol.put(Modulos.ESTAD_VENTAS, chkRolEstVentas);
        checksRol.put(Modulos.VENTAS, chkRolVentas);
        checksRol.put(Modulos.ADMINISTRACION, chkRolAdministracion);
        checksRol.put(Modulos.ADMIN_PAGOS, chkRolAdmPagos);
        checksRol.put(Modulos.ADMIN_CLIENTES, chkRolAdmClientes);
        checksRol.put(Modulos.ADMIN_LISTAS, chkRolAdmListas);
        checksRol.put(Modulos.PRODUCTOS, chkRolProductos);
        checksRol.put(Modulos.PROD_LISTAS, chkRolProdListas);
        checksRol.put(Modulos.PROD_GESTIONAR, chkRolProdGestionar);
        checksRol.put(Modulos.PROD_ACTUALIZAR, chkRolProdActualizar);
        checksRol.put(Modulos.PROVEEDORES, chkRolProveedores);
        checksRol.put(Modulos.CAJA, chkRolCaja);
        checksRol.put(Modulos.CAJA_COBROS, chkRolCajaCobros);
        checksRol.put(Modulos.CAJA_DEVOLUCIONES, chkRolCajaDevoluciones);
        checksRol.put(Modulos.CAJA_TRANSFERENCIAS, chkRolCajaTransferencias);
        checksRol.put(Modulos.CAJA_HISTORIAL, chkRolCajaHistorial);
    }

    private void configurarCascadaRol() {
        conectarCascadaRol(chkRolInformes, chkRolInfOperativos, chkRolInfGerenciales);
        conectarCascadaRol(chkRolEstadisticas, chkRolEstVendedores, chkRolEstVentas);
        conectarCascadaRol(chkRolAdministracion, chkRolAdmPagos, chkRolAdmClientes, chkRolAdmListas);
        conectarCascadaRol(chkRolProductos, chkRolProdListas, chkRolProdGestionar, chkRolProdActualizar);
        conectarCascadaRol(chkRolCaja, chkRolCajaCobros, chkRolCajaDevoluciones,
                chkRolCajaTransferencias, chkRolCajaHistorial);
        // Ventas y Proveedores no tienen hijos.
    }

    /**
     * Cascada padre-hijo con ActionListener: solo se dispara con clics del
     * usuario, no con setSelected() desde código, así que no hay bucles entre
     * listeners.
     */
    private void conectarCascadaRol(JCheckBox padre, JCheckBox... hijos) {
        padre.addActionListener(e -> {
            for (JCheckBox hijo : hijos) {
                hijo.setSelected(padre.isSelected());
            }
        });
        for (JCheckBox hijo : hijos) {
            hijo.addActionListener(e -> padre.setSelected(hayAlgunoTildadoRol(hijos)));
        }
    }

    private boolean hayAlgunoTildadoRol(JCheckBox[] hijos) {
        for (JCheckBox hijo : hijos) {
            if (hijo.isSelected()) {
                return true;
            }
        }
        return false;
    }

// ------------------------------------------------------------ navegación
    /**
     * Muestra un solo panel de configuración y oculta los demás. Si ya tenés un
     * método propio para esto, usá el tuyo y borrá este. Si agregás más paneles
     * (ej. Accesos), sumalos al arreglo.
     */
    private void mostrarConfig(JPanel destino) {
        JPanel[] paneles = {PanelConfigSeleccion, PanelConfigMiNegocio, PanelConfigPersonal,
            PanelConfigRoles, PanelConfigAccesos};
        for (JPanel p : paneles) {
            p.setVisible(p == destino);
        }
        destino.revalidate();
        destino.repaint();
    }

    /**
     * Llamar desde el evento de la tarjeta "Roles" de PanelConfigSeleccion.
     */
    private void abrirPanelRoles() {
        try {
            Integer idRol = (usuarioLogueado.getIdRol() != null) ? usuarioLogueado.getIdRol().getIdRol() : null;
            if (idRol == null || !nRol.esGerente(idRol)) {
                JOptionPane.showMessageDialog(this, "Solo el Gerente puede administrar los roles.",
                        "Acceso denegado", JOptionPane.WARNING_MESSAGE);
                return;
            }
            cargarRolesCombo();
            mostrarConfig(PanelConfigRoles);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "No se pudo abrir la sección Roles: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

// ----------------------------------------------------------------- carga
    private void cargarRolesCombo() throws SQLException {
        cargandoRoles = true;                       // evita cargas dobles mientras se arma el combo
        try {
            DefaultComboBoxModel<Rol> modelo = new DefaultComboBoxModel<>();
            for (Rol rol : nRol.listar()) {
                modelo.addElement(rol);             // objetos Rol completos, no Strings
            }
            cmbRolesRol.setModel(modelo);
        } finally {
            cargandoRoles = false;
        }
        cargarRolSeleccionado();
    }

    private void cargarRolSeleccionado() {
        Rol rol = (Rol) cmbRolesRol.getSelectedItem();
        if (rol == null) {
            return;
        }
        txtRolesDescripcion.setText(rol.getDescripcion() == null ? "" : rol.getDescripcion());
        try {
            Set<String> permisos = nAccesos.obtenerPorRol(rol.getIdRol());
            for (Map.Entry<String, JCheckBox> entrada : checksRol.entrySet()) {
                entrada.getValue().setSelected(permisos.contains(entrada.getKey()));
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "No se pudieron cargar los permisos: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

// --------------------------------------------------------------- guardado
    private void guardarRol() {
        Rol rol = (Rol) cmbRolesRol.getSelectedItem();
        if (rol == null) {
            JOptionPane.showMessageDialog(this, "Seleccioná un rol.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }
        List<String> tildados = new ArrayList<>();
        for (Map.Entry<String, JCheckBox> entrada : checksRol.entrySet()) {
            if (entrada.getValue().isSelected()) {
                tildados.add(entrada.getKey());
            }
        }
        try {
            Integer miRol = (usuarioLogueado.getIdRol() != null) ? usuarioLogueado.getIdRol().getIdRol() : null;
            if (miRol == null) {
                throw new IllegalStateException(NAccesosRol.MSG_SIN_PERMISOS);
            }
            nAccesos.guardar(rol.getIdRol(), tildados, miRol);
            int afectados = nAccesos.contarUsuariosPersonalizadosEnRol(rol.getIdRol());
            String msgExtra = afectados > 0
                    ? "\nNota: Hay " + afectados + " usuario(s) con permisos personalizados en este rol que conservarán su configuración individual."
                    : "";
            JOptionPane.showMessageDialog(this,
                    "Permisos del rol \"" + rol.getNomRol() + "\" guardados correctamente." + msgExtra,
                    "Listo", JOptionPane.INFORMATION_MESSAGE);
            cargarRolSeleccionado();                // refleja lo normalizado (padres incluidos)
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validación", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "No se pudo guardar: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // =====================================================================================
    // AFG-55 - SECCIÓN ACCESOS
    // =====================================================================================
    private final NUsuario nUsuarioAccesos = new NUsuario();
    private final Map<String, JCheckBox> checksAcc = new LinkedHashMap<>();
    private boolean cargandoAcc = false;
    private boolean actualizandoChecksAcc = false;
    private String notaAccTexto;
    private java.awt.Color notaAccColor;

    private void iniciarPanelAccesos() {
        PanelConfigAccesos.setVisible(false);
        txtAccMail.setEditable(false);
        txtAccRolActual.setEditable(false);
        notaAccTexto = lblAccNota.getText();
        notaAccColor = lblAccNota.getForeground();

        mapearChecksAcc();
        configurarCascadaAcc();

        txtAccBuscar.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                filtrarUsuariosAcc();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                filtrarUsuariosAcc();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                filtrarUsuariosAcc();
            }
        });
        cmbAccUsuario.addActionListener(e -> {
            if (!cargandoAcc) {
                mostrarUsuarioSeleccionadoAcc();
            }
        });
        cmbAccRol.addActionListener(e -> {
            if (!cargandoAcc) {
                cargarPermisosHeredadosAcc();
            }
        });
        btnAccGuardar.addActionListener(e -> guardarAcc());
        btnAccDescartar.addActionListener(e -> mostrarUsuarioSeleccionadoAcc());
        btnAccVolver.addActionListener(e -> mostrarConfig(PanelConfigSeleccion));
    }

    private void configurarCascadaAcc() {
        for (java.util.Map.Entry<String, JCheckBox> entry : checksAcc.entrySet()) {
            String codigo = entry.getKey();
            JCheckBox chk = entry.getValue();
            chk.addActionListener(e -> {
                if (actualizandoChecksAcc) {
                    return;
                }
                actualizandoChecksAcc = true;
                try {
                    boolean marcado = chk.isSelected();
                    String padre = Modulos.PADRE_DE.get(codigo);
                    if (padre == null) {
                        for (java.util.Map.Entry<String, String> rel : Modulos.PADRE_DE.entrySet()) {
                            if (codigo.equals(rel.getValue())) {
                                JCheckBox chkHijo = checksAcc.get(rel.getKey());
                                if (chkHijo != null) {
                                    chkHijo.setSelected(marcado);
                                }
                            }
                        }
                    } else if (marcado) {
                        JCheckBox chkPadre = checksAcc.get(padre);
                        if (chkPadre != null) {
                            chkPadre.setSelected(true);
                        }
                    }
                } finally {
                    actualizandoChecksAcc = false;
                }
            });
        }
    }

    private void mapearChecksAcc() {
        checksAcc.put(Modulos.INFORMES, chkAccInformes);
        checksAcc.put(Modulos.INFORMES_OPERATIVOS, chkAccInfOperativos);
        checksAcc.put(Modulos.INFORMES_GERENCIALES, chkAccInfGerenciales);
        checksAcc.put(Modulos.ESTADISTICAS, chkAccEstadisticas);
        checksAcc.put(Modulos.ESTAD_VENDEDORES, chkAccEstVendedores);
        checksAcc.put(Modulos.ESTAD_VENTAS, chkAccEstVentas);
        checksAcc.put(Modulos.VENTAS, chkAccVentas);
        checksAcc.put(Modulos.ADMINISTRACION, chkAccAdministracion);
        checksAcc.put(Modulos.ADMIN_PAGOS, chkAccAdmPagos);
        checksAcc.put(Modulos.ADMIN_CLIENTES, chkAccAdmClientes);
        checksAcc.put(Modulos.ADMIN_LISTAS, chkAccAdmListas);
        checksAcc.put(Modulos.PRODUCTOS, chkAccProductos);
        checksAcc.put(Modulos.PROD_LISTAS, chkAccProdListas);
        checksAcc.put(Modulos.PROD_GESTIONAR, chkAccProdGestionar);
        checksAcc.put(Modulos.PROD_ACTUALIZAR, chkAccProdActualizar);
        checksAcc.put(Modulos.PROVEEDORES, chkAccProveedores);
        checksAcc.put(Modulos.CAJA, chkAccCaja);
        checksAcc.put(Modulos.CAJA_COBROS, chkAccCajaCobros);
        checksAcc.put(Modulos.CAJA_DEVOLUCIONES, chkAccCajaDevoluciones);
        checksAcc.put(Modulos.CAJA_TRANSFERENCIAS, chkAccCajaTransferencias);
        checksAcc.put(Modulos.CAJA_HISTORIAL, chkAccCajaHistorial);
    }

    private void abrirPanelAccesos() {
        try {
            Integer idRol = (usuarioLogueado.getIdRol() != null) ? usuarioLogueado.getIdRol().getIdRol() : null;
            if (idRol == null || !nRol.esGerente(idRol)) {
                JOptionPane.showMessageDialog(this, "Solo el Gerente puede administrar los accesos.",
                        "Acceso denegado", JOptionPane.WARNING_MESSAGE);
                return;
            }
            cargandoAcc = true;
            txtAccBuscar.setText("");
            cargandoAcc = false;
            cargarRolesAcc();
            cargarUsuariosAcc("");
            mostrarConfig(PanelConfigAccesos);
        } catch (Exception ex) {
            cargandoAcc = false;
            JOptionPane.showMessageDialog(this, "No se pudo abrir la sección Accesos: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarRolesAcc() throws Exception {
        cargandoAcc = true;
        try {
            DefaultComboBoxModel<Rol> modelo = new DefaultComboBoxModel<>();
            for (Rol rol : nRol.listar()) {
                modelo.addElement(rol);
            }
            cmbAccRol.setModel(modelo);
        } finally {
            cargandoAcc = false;
        }
    }

    private void filtrarUsuariosAcc() {
        if (cargandoAcc) {
            return;
        }
        try {
            cargarUsuariosAcc(txtAccBuscar.getText());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "No se pudieron cargar los usuarios: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarUsuariosAcc(String texto) throws Exception {
        Usuario previo = (Usuario) cmbAccUsuario.getSelectedItem();
        int idPrevio = (previo != null) ? previo.getId() : -1;
        cargandoAcc = true;
        try {
            DefaultComboBoxModel<Usuario> modelo = new DefaultComboBoxModel<>();
            Usuario aSeleccionar = null;
            for (Usuario u : nUsuarioAccesos.buscarUsuariosAccesos(texto)) {
                modelo.addElement(u);
                if (u.getId() == idPrevio) {
                    aSeleccionar = u;
                }
            }
            cmbAccUsuario.setModel(modelo);
            if (aSeleccionar != null) {
                modelo.setSelectedItem(aSeleccionar);
            }
        } finally {
            cargandoAcc = false;
        }
        mostrarUsuarioSeleccionadoAcc();
    }

    private void mostrarUsuarioSeleccionadoAcc() {
        Usuario u = (Usuario) cmbAccUsuario.getSelectedItem();
        if (u == null) {
            txtAccMail.setText("");
            txtAccRolActual.setText("");
            restaurarNotaAcc();
            seleccionarRolEnComboAcc(null);
            cargarPermisosHeredadosAcc();
            setChecksAccHabilitados(false);
            return;
        }

        txtAccMail.setText(u.getMail() == null ? "" : u.getMail());
        Rol rolActual = u.getIdRol();
        txtAccRolActual.setText(rolActual == null ? "(sin rol asignado)" : rolActual.getNomRol());
        seleccionarRolEnComboAcc(rolActual);

        boolean esGerenteSeleccionado = nUsuarioAccesos.esGerente(u);
        setChecksAccHabilitados(!esGerenteSeleccionado);

        try {
            NAccesosRol nAcc = new NAccesosRol();
            boolean personalizados = nAcc.tienePermisosPersonalizados(u.getId());
            java.util.Set<String> efectivos = NAccesosRol.normalizar(
                    NAccesosRol.parsear(nAcc.obtenerPorUsuario(u.getId())));

            marcarChecksAcc(efectivos);

            if (esGerenteSeleccionado) {
                lblAccNota.setText("Usuario con rol Gerente: siempre posee acceso total y no se edita desde aquí.");
                lblAccNota.setForeground(new java.awt.Color(153, 0, 0));
            } else if (personalizados) {
                lblAccNota.setText("Permisos personalizados activos (difieren de la plantilla del rol).");
                lblAccNota.setForeground(new java.awt.Color(0, 102, 153));
            } else {
                restaurarNotaAcc();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error al cargar permisos del usuario: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void setChecksAccHabilitados(boolean habilitado) {
        for (JCheckBox chk : checksAcc.values()) {
            chk.setEnabled(habilitado);
        }
    }

    private void marcarChecksAcc(java.util.Set<String> codigos) {
        actualizandoChecksAcc = true;
        try {
            for (java.util.Map.Entry<String, JCheckBox> entry : checksAcc.entrySet()) {
                entry.getValue().setSelected(codigos.contains(entry.getKey()));
            }
        } finally {
            actualizandoChecksAcc = false;
        }
    }

    private void restaurarNotaAcc() {
        lblAccNota.setText(notaAccTexto);
        lblAccNota.setForeground(notaAccColor);
    }

    private void seleccionarRolEnComboAcc(Rol rolActual) {
        cargandoAcc = true;
        try {
            if (rolActual == null) {
                cmbAccRol.setSelectedIndex(-1);
                return;
            }
            for (int i = 0; i < cmbAccRol.getItemCount(); i++) {
                Rol r = cmbAccRol.getItemAt(i);
                if (r.getIdRol() == rolActual.getIdRol()) {
                    cmbAccRol.setSelectedIndex(i);
                    return;
                }
            }
            cmbAccRol.setSelectedIndex(-1);
        } finally {
            cargandoAcc = false;
        }
    }

    private void cargarPermisosHeredadosAcc() {
        Rol rol = (Rol) cmbAccRol.getSelectedItem();
        if (rol == null) {
            for (JCheckBox chk : checksAcc.values()) {
                chk.setSelected(false);
            }
            return;
        }
        try {
            Set<String> permisos = nAccesos.obtenerPorRol(rol.getIdRol());
            for (Map.Entry<String, JCheckBox> entry : checksAcc.entrySet()) {
                entry.getValue().setSelected(permisos.contains(entry.getKey()));
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "No se pudieron cargar los permisos: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void guardarAcc() {
        Usuario u = (Usuario) cmbAccUsuario.getSelectedItem();
        Rol nuevo = (Rol) cmbAccRol.getSelectedItem();
        if (u == null) {
            JOptionPane.showMessageDialog(this, "Seleccioná un usuario.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (nuevo == null) {
            JOptionPane.showMessageDialog(this, "Seleccioná un rol.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        java.util.List<String> tildados = new java.util.ArrayList<>();
        for (java.util.Map.Entry<String, JCheckBox> entry : checksAcc.entrySet()) {
            if (entry.getValue().isSelected()) {
                tildados.add(entry.getKey());
            }
        }

        try {
            NAccesosRol nAcc = new NAccesosRol();
            Rol rolActual = u.getIdRol();
            boolean cambioDeRol = (rolActual == null || rolActual.getIdRol() != nuevo.getIdRol());
            boolean reemplazoConfirmado = false;

            if (cambioDeRol && nAcc.tienePermisosPersonalizados(u.getId())) {
                int resp = JOptionPane.showConfirmDialog(this,
                        "El usuario tiene permisos personalizados. Al cambiar de rol se aplicarán los permisos seleccionados para el nuevo rol. ¿Continuar?",
                        "Confirmar cambio de rol",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE);
                if (resp != JOptionPane.YES_OPTION) {
                    return;
                }
                reemplazoConfirmado = true;
            }

            nUsuarioAccesos.guardarRolYAccesos(u.getId(), nuevo.getIdRol(), tildados,
                    reemplazoConfirmado, usuarioLogueado);
            JOptionPane.showMessageDialog(this,
                    "Los accesos de \"" + u.getUsuario() + "\" fueron guardados correctamente.\n"
                    + "Los cambios se aplicarán en su próximo inicio de sesión.",
                    "Listo", JOptionPane.INFORMATION_MESSAGE);

        } catch (NUsuario.OperacionCriticaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Operación crítica no permitida", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Validación", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "No se pudo guardar: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
        try {
            cargarUsuariosAcc(txtAccBuscar.getText());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "No se pudieron actualizar los accesos en pantalla: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void aplicarPermisos() {
        String accesos;
        try {
            accesos = new NAccesosRol().obtenerPorUsuario(usuarioLogueado.getId());
        } catch (SQLException ex) {
            accesos = "";
            JOptionPane.showMessageDialog(this, "No se pudieron cargar los permisos: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }

        // 1. Barra principal (módulos padre)
        PermisosUI.aplicarAlguno(accesos, btnInformes, Modulos.INFORMES, Modulos.ESTADISTICAS);
        PermisosUI.aplicar(accesos, btnVentas4, Modulos.VENTAS);
        PermisosUI.aplicar(accesos, btnAdministracion4, Modulos.ADMINISTRACION);
        PermisosUI.aplicar(accesos, btnProductos4, Modulos.PRODUCTOS);
        PermisosUI.aplicar(accesos, btnProveedores4, Modulos.PROVEEDORES);
        PermisosUI.aplicar(accesos, btnCaja4, Modulos.CAJA);

        // 2. SubNavBar Administración
        PermisosUI.aplicar(accesos, btnAPagos, Modulos.ADMIN_PAGOS);
        PermisosUI.aplicar(accesos, btnAClientes, Modulos.ADMIN_CLIENTES);
        PermisosUI.aplicar(accesos, btnAListas, Modulos.ADMIN_LISTAS);

        // 3. SubNavBar Productos
        PermisosUI.aplicar(accesos, btnListasP, Modulos.PROD_LISTAS);
        PermisosUI.aplicar(accesos, btnGestionarP, Modulos.PROD_GESTIONAR);

        // 4. SubNavBar Caja y botones de Movimientos
        PermisosUI.aplicar(accesos, btnCajaCobros, Modulos.CAJA_COBROS);
        PermisosUI.aplicar(accesos, btnCajaHistorial, Modulos.CAJA_HISTORIAL);
        PermisosUI.aplicarAlguno(accesos, btnCajaMovimientos,
                Modulos.CAJA_DEVOLUCIONES, Modulos.CAJA_TRANSFERENCIAS);
        PermisosUI.aplicar(accesos, btnIrDevolucionCaja, Modulos.CAJA_DEVOLUCIONES);
        PermisosUI.aplicar(accesos, btnIrTransferenciaCaja, Modulos.CAJA_TRANSFERENCIAS);
    }

    private void btnCajaCobrosActionPerformed(java.awt.event.ActionEvent evt) {
        mostrarVistaCaja("cobros");
        cargarVentasCobroDirecto();
        marcarSubNavCaja(btnCajaCobros);
    }

    private void btnCajaHistorialActionPerformed(java.awt.event.ActionEvent evt) {
        marcarSubNavCaja(btnCajaHistorial);
    }

    private void btnCajaMovimientosActionPerformed(java.awt.event.ActionEvent evt) {
        mostrarVistaCaja("movimientos");
        cargarHistorialMovimientos();
        marcarSubNavCaja(btnCajaMovimientos);
    }

    private void btnCajaCierreActionPerformed(java.awt.event.ActionEvent evt) {
        mostrarCierreCaja();
        marcarSubNavCaja(btnCajaCierre);
    }

    private void btnLimpiarDevolucion1ActionPerformed(java.awt.event.ActionEvent evt) {
        mostrarVistaCaja("movimientos");
        cargarHistorialMovimientos();
    }

    private void btnCerrarTransferenciaActionPerformed(java.awt.event.ActionEvent evt) {
        // El ControladorTransferencias procesa el cierre de la transferencia.
    }

    private void btnVolverAMovimientosTActionPerformed(java.awt.event.ActionEvent evt) {
        mostrarVistaCaja("movimientos");
        cargarHistorialMovimientos();
    }

    private javax.swing.table.DefaultTableModel modeloInformeVentasDia() {
        return modeloCierreCaja();
    }

    private void imprimirInformeVentasDia() {
        imprimirCierreCaja();
    }

    private void marcarSubNavCaja(javax.swing.JButton botonActivo) {
        for (javax.swing.JButton boton : new javax.swing.JButton[]{
            btnCajaCobros, btnCajaMovimientos, btnCajaHistorial, btnCajaCierre
        }) {
            boton.setBackground(boton == botonActivo
                    ? new java.awt.Color(38, 90, 142)
                    : new java.awt.Color(20, 52, 83));
        }
    }
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton AGAceptar;
    private javax.swing.JPanel AccionGestion;
    private javax.swing.JButton AgregarCliMP;
    private javax.swing.JButton AgregarProdBP;
    private javax.swing.JButton AgregarStockP;
    private javax.swing.JButton AgregarV;
    private javax.swing.JButton BuscarCliMP;
    private javax.swing.JButton BuscarDescV;
    private javax.swing.JButton BuscarProdBP;
    private javax.swing.JButton BuscarProdBPDesc;
    private javax.swing.JButton BuscarV;
    private javax.swing.JPanel CCPagosInfoPanel;
    private javax.swing.JPanel CCPagosPanel;
    private javax.swing.JButton ConfirmarVenta;
    private javax.swing.JButton DatosCobroVenta;
    private javax.swing.JPanel DatosEmpleado;
    private javax.swing.JPanel DatosProdAPanel;
    private javax.swing.JLabel DescuentoV;
    private javax.swing.JFrame DetalleCCVenta;
    private javax.swing.JButton EliminarItemV;
    private javax.swing.JButton EliminarP;
    private javax.swing.JToggleButton EstadodePromo;
    private com.toedter.calendar.JDateChooser FechaFinOferta;
    private com.toedter.calendar.JDateChooser FechaInicioOferta;
    private javax.swing.JButton GVolver;
    private javax.swing.JPanel GestionAdmPanel;
    private javax.swing.JPanel GestionProdPanel;
    private javax.swing.JPanel HistorialEmpleados;
    private javax.swing.JPanel InicioAdmPanel;
    private javax.swing.JPanel InicioPanel;
    private javax.swing.JPanel InicioProdPanel;
    private javax.swing.JLabel IvaV;
    private javax.swing.JButton LimpiarFiltroBP;
    private javax.swing.JButton LimpiarMp;
    private javax.swing.JPanel ListaPanel;
    private javax.swing.JPanel ListasPPanel;
    private javax.swing.JButton MGAceptar;
    private javax.swing.JButton ModificarP;
    private javax.swing.JPanel NAVPAGOS;
    private javax.swing.JButton NuevoP;
    private javax.swing.JFrame PBuscarProductoV;
    private javax.swing.JPanel PagosPanel;
    private javax.swing.JPanel PanelCalculo;
    private javax.swing.JPanel PanelConfigAccesos;
    private javax.swing.JPanel PanelConfigMiNegocio;
    private javax.swing.JPanel PanelConfigPersonal;
    private javax.swing.JPanel PanelConfigRoles;
    private javax.swing.JPanel PanelConfigSeleccion;
    private javax.swing.JPanel PanelConfiguracion;
    private javax.swing.JPanel PanelDetalleCCVenta;
    private javax.swing.JPanel PanelFiltroListasAdm;
    private javax.swing.JPanel PanelInicioPresentacion;
    private javax.swing.JPanel PanelNuevaOferta;
    private javax.swing.JPanel PanelNuevaPromo;
    private javax.swing.JPanel PanelOfertaExistente;
    private javax.swing.JPanel PanelOfertas;
    private javax.swing.JPanel PanelPromoExistente;
    private javax.swing.JPanel PanelPromociones;
    private javax.swing.JPanel PnlAccEstadisticas;
    private javax.swing.JPanel PnlRolEstadisticas;
    private javax.swing.JLabel PrecioNuevo;
    private javax.swing.JButton RehacerV;
    private javax.swing.JButton RehacerVenta;
    private javax.swing.JScrollPane ScrollDetalle;
    private javax.swing.JPanel SubNavBarAdministracion;
    private javax.swing.JPanel SubNavBarCaja;
    private javax.swing.JPanel SubNavBarProductos;
    private javax.swing.JLabel SubtotalV;
    private javax.swing.JLabel TotalV;
    private javax.swing.JPanel administracionPanel;
    private javax.swing.JPanel barritaEncabezado;
    private javax.swing.JButton btActivarPromo;
    private javax.swing.JButton btDesactivarPromo1;
    private javax.swing.JButton btGuardarOferta;
    private javax.swing.JButton btGuardarPromo;
    private javax.swing.JButton btImprimirOferta;
    private javax.swing.JButton btLimpiarOferta;
    private javax.swing.JButton btPrevisualizarPrecio;
    private javax.swing.JButton btnABorrar;
    private javax.swing.JButton btnABuscar;
    private javax.swing.JButton btnAClientes;
    private javax.swing.JButton btnACobrar;
    private javax.swing.JButton btnAContinuar;
    private javax.swing.JButton btnAContinuar3;
    private javax.swing.JButton btnADetalleCC;
    private javax.swing.JButton btnAEmpresa;
    private javax.swing.JButton btnAExportar;
    private javax.swing.JButton btnAGestionarCC;
    private javax.swing.JButton btnAListas;
    private javax.swing.JButton btnAModificar;
    private javax.swing.JButton btnAOfertas;
    private javax.swing.JButton btnAPagos;
    private javax.swing.JButton btnAPersona;
    private javax.swing.JButton btnAPromociones;
    private javax.swing.JButton btnAVolver;
    private javax.swing.JButton btnAccDescartar;
    private javax.swing.JButton btnAccGuardar;
    private javax.swing.JButton btnAccVolver;
    private javax.swing.JButton btnAccesos;
    private javax.swing.JButton btnAdministracion4;
    private javax.swing.JButton btnBajoStockP;
    private javax.swing.JButton btnBuscarPCC;
    private javax.swing.JButton btnBuscarProveedor;
    private javax.swing.JButton btnBuscarTransferencias;
    private javax.swing.JButton btnBuscarVentaDevolucion;
    private javax.swing.JButton btnCaja4;
    private javax.swing.JButton btnCajaCierre;
    private javax.swing.JButton btnCajaCobros;
    private javax.swing.JButton btnCajaHistorial;
    private javax.swing.JButton btnCajaMovimientos;
    private javax.swing.JButton btnCancelarModificacionProveedor;
    private javax.swing.JButton btnCancelarPCC;
    private javax.swing.JButton btnCancelarRegistroProveedor;
    private javax.swing.JButton btnCerrarDCC;
    private javax.swing.JButton btnCerrarSesionAMP;
    private javax.swing.JButton btnCerrarTransferencia;
    private javax.swing.JButton btnCobrarVenta;
    private javax.swing.JButton btnConfiguracion;
    private javax.swing.JButton btnConfirmarPagoPCC;
    private javax.swing.JButton btnConfirmarRegistroProveedor;
    private javax.swing.JButton btnDevolverDinero;
    private javax.swing.JButton btnEditarTransferencia;
    private javax.swing.JButton btnEliminadosP;
    private javax.swing.JButton btnEliminarPersonal;
    private javax.swing.JButton btnEliminarProveedor;
    private javax.swing.JButton btnEmitirInformeTransferencias;
    private javax.swing.JButton btnExportarProveedores;
    private javax.swing.JButton btnFiltrar;
    private javax.swing.JButton btnFiltrarProducto;
    private javax.swing.JButton btnGestionarP;
    private javax.swing.JButton btnGuardarEmpresa;
    private javax.swing.JButton btnGuardarModificacionProveedor;
    private javax.swing.JButton btnGuardarUsuario;
    private javax.swing.JButton btnHistorialDevoluciones;
    private javax.swing.JButton btnImprimirInformeCaja;
    private javax.swing.JButton btnImprimirVentaDCC;
    private javax.swing.JButton btnInformes;
    private javax.swing.JButton btnInicio4;
    private javax.swing.JButton btnIrDevolucionCaja;
    private javax.swing.JButton btnIrTransferenciaCaja;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnLimpiarCamposP;
    private javax.swing.JButton btnLimpiarDevolucion;
    private javax.swing.JButton btnLimpiarDevolucion1;
    private javax.swing.JButton btnLimpiarFiltroProducto;
    private javax.swing.JButton btnLimpiarFiltrosProveedor;
    private javax.swing.JButton btnLimpiarFiltrosTransferencias;
    private javax.swing.JButton btnListasP;
    private javax.swing.JButton btnMiNegocio;
    private javax.swing.JButton btnModificarProveedor;
    private javax.swing.JButton btnModificarUsuario;
    private javax.swing.JButton btnPersonal;
    private javax.swing.JButton btnProductos4;
    private javax.swing.JButton btnProveedores4;
    private javax.swing.JButton btnRealizarVale;
    private javax.swing.JButton btnRegistrarMovimientoCaja;
    private javax.swing.JButton btnRegistrarProveedor;
    private javax.swing.JButton btnRegistrarTransferencia;
    private javax.swing.JButton btnRoles;
    private javax.swing.JButton btnRolesDescartar;
    private javax.swing.JButton btnRolesGuardar;
    private javax.swing.JButton btnRolesVolver;
    private javax.swing.JButton btnSinStockP;
    private javax.swing.JButton btnVentas4;
    private javax.swing.JButton btnVolverAInicio;
    private javax.swing.JButton btnVolverAMovimientosT;
    private javax.swing.JButton btnVolverASeleccionC;
    private javax.swing.JButton btnVolverASeleccionC1;
    private javax.swing.JPanel buscarPanel;
    private javax.swing.JPanel cajaPanel;
    private javax.swing.JButton cancelarMP1;
    private javax.swing.JComboBox<String> cbBuscarEstado;
    private javax.swing.JComboBox<CondIVA> cbCondIva;
    private javax.swing.JComboBox<CondIVA> cbCondIvaMp;
    private javax.swing.JCheckBox cbDescuento;
    private javax.swing.JComboBox<IVA> cbIVAP;
    private javax.swing.JComboBox<String> cbMetodosPagos;
    private javax.swing.JComboBox<MetodoPago> cbMpVentas;
    private javax.swing.JComboBox<Producto> cbProductoOferta;
    private javax.swing.JComboBox<Proveedor> cbProveedorP;
    private javax.swing.JComboBox<Rol> cbRolesPersonal;
    private javax.swing.JComboBox<RubroProducto> cbRubroP;
    private javax.swing.JComboBox<String> cbRubroP1;
    private javax.swing.JComboBox<RubroProducto> cbRubroV;
    private javax.swing.JComboBox<String> cbStockP;
    private javax.swing.JComboBox<String> cbTipo;
    private javax.swing.JComboBox<String> cbTipoFiltroTransferencias;
    private javax.swing.JComboBox<String> cbTipoMovimientoCaja;
    private javax.swing.JComboBox<TipoProducto> cbTipoP;
    private javax.swing.JComboBox<String> cbTipoTransferencia;
    private javax.swing.JComboBox<TipoProducto> cbTipoV;
    private javax.swing.JCheckBox chkAccAdmClientes;
    private javax.swing.JCheckBox chkAccAdmListas;
    private javax.swing.JCheckBox chkAccAdmPagos;
    private javax.swing.JCheckBox chkAccAdministracion;
    private javax.swing.JCheckBox chkAccCaja;
    private javax.swing.JCheckBox chkAccCajaCobros;
    private javax.swing.JCheckBox chkAccCajaDevoluciones;
    private javax.swing.JCheckBox chkAccCajaHistorial;
    private javax.swing.JCheckBox chkAccCajaTransferencias;
    private javax.swing.JCheckBox chkAccEstVendedores;
    private javax.swing.JCheckBox chkAccEstVentas;
    private javax.swing.JCheckBox chkAccEstadisticas;
    private javax.swing.JCheckBox chkAccInfGerenciales;
    private javax.swing.JCheckBox chkAccInfOperativos;
    private javax.swing.JCheckBox chkAccInformes;
    private javax.swing.JCheckBox chkAccProdActualizar;
    private javax.swing.JCheckBox chkAccProdGestionar;
    private javax.swing.JCheckBox chkAccProdListas;
    private javax.swing.JCheckBox chkAccProductos;
    private javax.swing.JCheckBox chkAccProveedores;
    private javax.swing.JCheckBox chkAccVentas;
    private javax.swing.JCheckBox chkRolAdmClientes;
    private javax.swing.JCheckBox chkRolAdmListas;
    private javax.swing.JCheckBox chkRolAdmPagos;
    private javax.swing.JCheckBox chkRolAdministracion;
    private javax.swing.JCheckBox chkRolCaja;
    private javax.swing.JCheckBox chkRolCajaCobros;
    private javax.swing.JCheckBox chkRolCajaDevoluciones;
    private javax.swing.JCheckBox chkRolCajaHistorial;
    private javax.swing.JCheckBox chkRolCajaTransferencias;
    private javax.swing.JCheckBox chkRolEstVendedores;
    private javax.swing.JCheckBox chkRolEstVentas;
    private javax.swing.JCheckBox chkRolEstadisticas;
    private javax.swing.JCheckBox chkRolInfGerenciales;
    private javax.swing.JCheckBox chkRolInfOperativos;
    private javax.swing.JCheckBox chkRolInformes;
    private javax.swing.JCheckBox chkRolProdActualizar;
    private javax.swing.JCheckBox chkRolProdGestionar;
    private javax.swing.JCheckBox chkRolProdListas;
    private javax.swing.JCheckBox chkRolProductos;
    private javax.swing.JCheckBox chkRolProveedores;
    private javax.swing.JCheckBox chkRolVentas;
    private javax.swing.JComboBox<Modelos.Rol> cmbAccRol;
    private javax.swing.JComboBox<Modelos.Usuario> cmbAccUsuario;
    private javax.swing.JComboBox<Modelos.Rol> cmbRolesRol;
    private javax.swing.JPanel detPanel;
    private javax.swing.JButton factA;
    private javax.swing.JButton factB;
    private javax.swing.JButton factX;
    private javax.swing.JPanel filtrosBusquedaPanelProveedores;
    private javax.swing.JPanel globGestion;
    private javax.swing.JLabel iconmp324;
    private javax.swing.JLabel imgAmp1;
    private javax.swing.JLabel imgCajaInicio;
    private javax.swing.JPanel informesPanel;
    private javax.swing.JButton jButton7;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel30;
    private javax.swing.JLabel jLabel31;
    private javax.swing.JLabel jLabel32;
    private javax.swing.JLabel jLabel33;
    private javax.swing.JLabel jLabel34;
    private javax.swing.JLabel jLabel37;
    private javax.swing.JLabel jLabel38;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel40;
    private javax.swing.JLabel jLabel41;
    private javax.swing.JLabel jLabel42;
    private javax.swing.JLabel jLabel43;
    private javax.swing.JLabel jLabel44;
    private javax.swing.JLabel jLabel45;
    private javax.swing.JLabel jLabel46;
    private javax.swing.JLabel jLabel47;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel56;
    private javax.swing.JLabel jLabel57;
    private javax.swing.JLabel jLabel59;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel60;
    private javax.swing.JLabel jLabel64;
    private javax.swing.JLabel jLabel65;
    private javax.swing.JLabel jLabel66;
    private javax.swing.JLabel jLabel67;
    private javax.swing.JLabel jLabel68;
    private javax.swing.JLabel jLabel69;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel77;
    private javax.swing.JLabel jLabel78;
    private javax.swing.JLabel jLabel79;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel80;
    private javax.swing.JLabel jLabel81;
    private javax.swing.JLabel jLabel82;
    private javax.swing.JLabel jLabel83;
    private javax.swing.JLabel jLabel84;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel15;
    private javax.swing.JPanel jPanel16;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JScrollPane jScrollPane6;
    private javax.swing.JScrollPane jScrollPane7;
    private javax.swing.JScrollPane jScrollPane8;
    private javax.swing.JTextArea jTextArea1;
    private javax.swing.JTextField jTextField11;
    private javax.swing.JLabel labelFact;
    private javax.swing.JLabel lblAccNota;
    private javax.swing.JLabel lblAyudaCliMP;
    private javax.swing.JLabel lblBalanceNetoTransferencias;
    private javax.swing.JLabel lblBoletaCobro;
    private javax.swing.JLabel lblBoletaTitulo;
    private javax.swing.JLabel lblBuscarProd;
    private javax.swing.JLabel lblCCD;
    private javax.swing.JLabel lblCCD1;
    private javax.swing.JLabel lblClienteCobro;
    private javax.swing.JLabel lblClienteDCC;
    private javax.swing.JLabel lblClienteDevolucion;
    private javax.swing.JLabel lblClienteTitulo;
    private javax.swing.JLabel lblCobrosCierreCaja;
    private javax.swing.JLabel lblCobrosCierreTitulo;
    private javax.swing.JLabel lblComprasTotalesPCC;
    private javax.swing.JTextField lblCondIVAPCC;
    private javax.swing.JLabel lblDescuentoTotalPCC;
    private javax.swing.JLabel lblDescuentoValorPCC;
    private javax.swing.JLabel lblDesdeHistorialCaja;
    private javax.swing.JLabel lblDesdeTransferencias;
    private javax.swing.JTextField lblDomicilioPCC;
    private javax.swing.JLabel lblEgresosCierreCaja;
    private javax.swing.JLabel lblEgresosCierreTitulo;
    private javax.swing.JLabel lblEstadoCierreCaja;
    private javax.swing.JLabel lblEstadoVentaDevolucion;
    private javax.swing.JLabel lblFact;
    private javax.swing.JLabel lblFechaCierreCaja;
    private javax.swing.JLabel lblFechaCierreTitulo;
    private javax.swing.JLabel lblFechaDCC;
    private javax.swing.JLabel lblFechaVentaDevolucion;
    private javax.swing.JLabel lblFiltrosTransferencias;
    private javax.swing.JLabel lblHastaHistorialCaja;
    private javax.swing.JLabel lblHastaTransferencias;
    private javax.swing.JLabel lblHeaderAgregar;
    private javax.swing.JLabel lblHeaderAgregar1;
    private javax.swing.JLabel lblHeaderModificar;
    private javax.swing.JLabel lblHeaderModificar1;
    private javax.swing.JLabel lblHistorialMov;
    private javax.swing.JLabel lblHistorialTransferencias;
    private javax.swing.JLabel lblImporteTotalDevolucion;
    private javax.swing.JLabel lblInfoCierreCaja;
    private javax.swing.JLabel lblInfoMetodoPago;
    private javax.swing.JLabel lblIngresosCierreCaja;
    private javax.swing.JLabel lblIngresosCierreTitulo;
    private javax.swing.JLabel lblInteresesPCC;
    private javax.swing.JLabel lblListaCC;
    private javax.swing.JLabel lblMPDCC;
    private javax.swing.JLabel lblModalidadVentaDevolucion;
    private javax.swing.JLabel lblMontoCobro;
    private javax.swing.JLabel lblMontoMovimientoCaja;
    private javax.swing.JLabel lblMontoTitulo;
    private javax.swing.JLabel lblMontoTransferencia;
    private javax.swing.JLabel lblMotivoMovimientoCaja;
    private javax.swing.JLabel lblMotivoTransferencia;
    private javax.swing.JLabel lblNP2;
    private javax.swing.JLabel lblNotaCuotasMP;
    private javax.swing.JLabel lblNuevoProveedorR;
    private javax.swing.JLabel lblNumVentaDCC;
    private javax.swing.JLabel lblPCC;
    private javax.swing.JLabel lblReferenciaTransferencia;
    private javax.swing.JLabel lblRegistrarTransferencia;
    private javax.swing.JLabel lblResumenTransferencias;
    private javax.swing.JLabel lblSCCD;
    private javax.swing.JLabel lblSeleccioneOPCGCC;
    private javax.swing.JLabel lblSinCobros;
    private javax.swing.JLabel lblStockTotalP;
    private javax.swing.JLabel lblSubTituloCajaInicio;
    private javax.swing.JLabel lblSubTotalValorPCC;
    private javax.swing.JLabel lblTipoFiltroTransferencias;
    private javax.swing.JLabel lblTipoMovimientoCaja;
    private javax.swing.JLabel lblTipoTransferencia;
    private javax.swing.JLabel lblTituloCajaInicio;
    private javax.swing.JLabel lblTituloCobros;
    private javax.swing.JLabel lblTituloDevoluciones;
    private javax.swing.JLabel lblTituloHistorialCaja;
    private javax.swing.JLabel lblTituloImporteDevolucion;
    private javax.swing.JLabel lblTituloInformeVentasCaja;
    private javax.swing.JLabel lblTituloModificarProveedor;
    private javax.swing.JLabel lblTituloMovimientoCaja;
    private javax.swing.JLabel lblTituloTransferenciasCaja;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JLabel lblTotalCobrosHistorial;
    private javax.swing.JLabel lblTotalDCC;
    private javax.swing.JLabel lblTotalDevolucionesHistorial;
    private javax.swing.JLabel lblTotalEgresosTransferencias;
    private javax.swing.JLabel lblTotalIngresosTransferencias;
    private javax.swing.JLabel lblTotalMovimientosHistorial;
    private javax.swing.JLabel lblTotalProductosP;
    private javax.swing.JLabel lblTotalProveedoresP;
    private javax.swing.JLabel lblTotalTransferenciasHistorial;
    private javax.swing.JLabel lblTotalVentaDevolucion;
    private javax.swing.JLabel lblTotalVentasInformeCaja;
    private javax.swing.JLabel lblTotalVentasTituloCaja;
    private javax.swing.JLabel lblValorBalanceTransferencias;
    private javax.swing.JLabel lblValorCuotaPCC;
    private javax.swing.JLabel lblValorEgresosTransferencias;
    private javax.swing.JLabel lblValorIngresosTransferencias;
    private javax.swing.JLabel lblVendedorCobro;
    private javax.swing.JLabel lblVendedorDCC;
    private javax.swing.JLabel lblVendedorTitulo;
    private javax.swing.JLabel lblVentasTotalesValorPCC;
    private javax.swing.JLabel lblimg4;
    private javax.swing.JPanel listaGestion;
    private javax.swing.JPanel listaPanel;
    private javax.swing.JPanel metodoPago;
    private javax.swing.JPanel navbarADMInicio;
    private javax.swing.JPanel panelBienvenidaCaja;
    private javax.swing.JPanel panelBuscarVentaDevolucion;
    private javax.swing.JPanel panelCli;
    private javax.swing.JPanel panelCobrosCaja;
    private javax.swing.JPanel panelCobrosHistorial;
    private javax.swing.JPanel panelContenidoInicioCaja;
    private javax.swing.JPanel panelDatosProveedorModificar;
    private javax.swing.JPanel panelDatosProveedorRegistro;
    private javax.swing.JPanel panelDetalleDevolucion;
    private javax.swing.JPanel panelDevolucionesCaja;
    private javax.swing.JPanel panelDevolucionesHistorial;
    private javax.swing.JPanel panelFact;
    private javax.swing.JPanel panelFiltrosHistorialCaja;
    private javax.swing.JPanel panelFiltrosTransferencias;
    private javax.swing.JPanel panelGestionIngresos;
    private javax.swing.JPanel panelHistorialCaja;
    private javax.swing.JPanel panelHistorialMovimientosM;
    private javax.swing.JPanel panelInformeVentasCaja;
    private javax.swing.JPanel panelInicioCaja;
    private javax.swing.JPanel panelListaCobros;
    private javax.swing.JPanel panelListaProveedores;
    private javax.swing.JPanel panelMetodosPagoInformeCaja;
    private javax.swing.JPanel panelModificarProveedor;
    private javax.swing.JPanel panelMovimientoCaja;
    private javax.swing.JPanel panelMovimientosHistorial;
    private javax.swing.JPanel panelProductosDevolucion;
    private javax.swing.JPanel panelRegistrarProveedor;
    private javax.swing.JPanel panelRegistrarTransferencia;
    private javax.swing.JPanel panelResumenInformeCaja;
    private javax.swing.JPanel panelResumenTransferencias;
    private javax.swing.JPanel panelTarjetaCobro;
    private javax.swing.JPanel panelTransferenciasCaja;
    private javax.swing.JPanel panelTransferenciasHistorial;
    private javax.swing.JPanel pnlAccAdministracion;
    private javax.swing.JPanel pnlAccBotones;
    private javax.swing.JPanel pnlAccCaja;
    private javax.swing.JPanel pnlAccContenido;
    private javax.swing.JPanel pnlAccProductos;
    private javax.swing.JPanel pnlAccProveedores;
    private javax.swing.JPanel pnlAccSelector;
    private javax.swing.JPanel pnlAccVentas;
    private javax.swing.JPanel pnlRolAdministracion;
    private javax.swing.JPanel pnlRolCaja;
    private javax.swing.JPanel pnlRolInformes;
    private javax.swing.JPanel pnlRolInformes1;
    private javax.swing.JPanel pnlRolProductos;
    private javax.swing.JPanel pnlRolProveedores;
    private javax.swing.JPanel pnlRolVentas;
    private javax.swing.JPanel pnlRolesBotones;
    private javax.swing.JPanel pnlRolesContenido;
    private javax.swing.JPanel pnlRolesModulos;
    private javax.swing.JPanel pnlRolesModulos1;
    private javax.swing.JPanel pnlRolesSelector;
    private javax.swing.JPanel productosPanel;
    private javax.swing.JPanel proveedoresPanel;
    private javax.swing.JPanel regEmp;
    private javax.swing.JPanel resumenPanel;
    private javax.swing.JScrollPane scrollAccModulos;
    private javax.swing.JScrollPane scrollCobros;
    private javax.swing.JScrollPane scrollCobrosHistorial;
    private javax.swing.JScrollPane scrollDevolucionesHistorial;
    private javax.swing.JScrollPane scrollHistorialTransferencias;
    private javax.swing.JScrollPane scrollMetodosPagoInformeCaja;
    private javax.swing.JScrollPane scrollMotivoDevolucion;
    private javax.swing.JScrollPane scrollMotivoMovimientoCaja;
    private javax.swing.JScrollPane scrollMotivoTransferencia;
    private javax.swing.JScrollPane scrollMovimientosHistorial;
    private javax.swing.JScrollPane scrollProductosDevolucion;
    private javax.swing.JScrollPane scrollRoles;
    private javax.swing.JScrollPane scrollTablaProveedores;
    private javax.swing.JScrollPane scrollTransferenciasHistorial;
    private javax.swing.JPanel separadorPanelProveedores;
    private javax.swing.JTable tablaCobrosHistorial;
    private javax.swing.JTable tablaDevolucionesHistorial;
    private javax.swing.JTable tablaHistMovM;
    private javax.swing.JTable tablaListaCC;
    private javax.swing.JTable tablaMetodosPagoInformeCaja;
    private javax.swing.JTable tablaMiPersonal;
    private javax.swing.JTable tablaMovimientosHistorial;
    private javax.swing.JTable tablaProductosDevolucion;
    private javax.swing.JTable tablaProductosP;
    private javax.swing.JTable tablaProductosV;
    private javax.swing.JTable tablaProveedores;
    private javax.swing.JTable tablaTransferencias;
    private javax.swing.JTable tablaTransferenciasHistorial;
    private javax.swing.JTable tablaVenta;
    private javax.swing.JScrollPane tableOferta;
    private javax.swing.JScrollPane tablePromo;
    private javax.swing.JPanel tarjetaDetalle;
    private javax.swing.JTable tblOferta;
    private javax.swing.JTable tblPromo;
    private javax.swing.JTextField txtAccBuscar;
    private javax.swing.JTextField txtAccMail;
    private javax.swing.JTextField txtAccRolActual;
    private javax.swing.JTextField txtBoletaDevolucion;
    private javax.swing.JTextField txtBuscarRazonSocial;
    private javax.swing.JTextField txtBuscarRubro;
    private javax.swing.JTextField txtCantV;
    private javax.swing.JTextField txtCantidadDevolucion;
    private javax.swing.JPasswordField txtClaveUsuario;
    private javax.swing.JLabel txtCliDCC;
    private javax.swing.JTextField txtCodP;
    private javax.swing.JTextField txtCodV;
    private javax.swing.JTextField txtCodigoPP;
    private javax.swing.JTextField txtCuit;
    private javax.swing.JTextField txtCuitCliente;
    private javax.swing.JTextField txtCuitModificarProveedor;
    private javax.swing.JTextField txtCuitPCC;
    private javax.swing.JTextField txtCuitProveedor;
    private javax.swing.JTextField txtCuotas;
    private javax.swing.JTextField txtCuotasPCC;
    private com.toedter.calendar.JDateChooser txtDate;
    private javax.swing.JTextField txtDescBP;
    private javax.swing.JTextArea txtDescP;
    private javax.swing.JTextField txtDescV;
    private javax.swing.JTextField txtDescripcionPP;
    private javax.swing.JTextField txtDescuento;
    private com.toedter.calendar.JDateChooser txtDesdeTransferencias;
    private javax.swing.JLabel txtDetalleDCC;
    private javax.swing.JLabel txtDetalleDCC1;
    private javax.swing.JLabel txtDetalleDCC2;
    private javax.swing.JLabel txtDetalleDCC3;
    private javax.swing.JTextField txtDireccionModificarProveedor;
    private javax.swing.JTextField txtDireccionProveedor;
    private javax.swing.JTextField txtDom;
    private javax.swing.JTextField txtDomCliente;
    private javax.swing.JTextField txtDomEmpresa;
    private javax.swing.JTextField txtDomUsuario;
    private javax.swing.JTextField txtEmailModificarProveedor;
    private javax.swing.JTextField txtEmailProveedor;
    private javax.swing.JLabel txtFechaDCC;
    private com.toedter.calendar.JDateChooser txtFechaDesdeHistorialCaja;
    private com.toedter.calendar.JDateChooser txtFechaHastaHistorialCaja;
    private javax.swing.JTextField txtFiltroCuit;
    private javax.swing.JTextField txtFiltroRS;
    private com.toedter.calendar.JDateChooser txtHastaTransferencias;
    private javax.swing.JTextField txtIVA;
    private javax.swing.JLabel txtMPDCC;
    private javax.swing.JTextField txtMail;
    private javax.swing.JTextField txtMailUsuario;
    private javax.swing.JTextField txtMontoMovimientoCaja;
    private javax.swing.JTextField txtMontoTransferencia;
    private javax.swing.JTextArea txtMotivoDevolucion;
    private javax.swing.JTextArea txtMotivoTransferencia;
    private javax.swing.JLabel txtNomCC;
    private javax.swing.JTextField txtNomEmpresa;
    private javax.swing.JTextField txtNomUsuario;
    private javax.swing.JTextField txtNombreCliente;
    private javax.swing.JTextField txtNombreModificarProveedor;
    private javax.swing.JTextField txtNombreProveedor;
    private javax.swing.JTextField txtPre1;
    private javax.swing.JTextField txtPre2;
    private javax.swing.JLabel txtPrecioOferta;
    private javax.swing.JTextField txtPrecioP;
    private javax.swing.JTextField txtPromocion;
    private javax.swing.JTextField txtProvEmpresa;
    private javax.swing.JTextField txtRS;
    private javax.swing.JTextField txtRazonSocialPCC;
    private javax.swing.JTextField txtReferenciaTransferencia;
    private javax.swing.JTextField txtRolesDescripcion;
    private javax.swing.JTextField txtRubroModificarProveedor;
    private javax.swing.JTextField txtRubroProveedor;
    private javax.swing.JLabel txtSaldoT;
    private javax.swing.JTextField txtStock;
    private javax.swing.JTextField txtStockActP;
    private javax.swing.JTextField txtStockMaxP;
    private javax.swing.JTextField txtStockMinP;
    private javax.swing.JLabel txtSubTotalPCC;
    private javax.swing.JTextField txtTel;
    private javax.swing.JTextField txtTelEmpresa;
    private javax.swing.JTextField txtTelUsuario;
    private javax.swing.JTextField txtTelefonoModificarProveedor;
    private javax.swing.JTextField txtTelefonoProveedor;
    private javax.swing.JTextField txtTipoCondicion;
    private javax.swing.JLabel txtTotalDCC;
    private javax.swing.JLabel txtTotalDCC1;
    private javax.swing.JTextField txtTotalPCC;
    private javax.swing.JLabel txtVendedorDCC;
    private javax.swing.JPanel ventasPanel;
    private javax.swing.JButton verDetallePCC;
    private javax.swing.JPanel verDetallePanel;
    // End of variables declaration//GEN-END:variables
}
