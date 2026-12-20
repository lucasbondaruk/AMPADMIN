package Presentacion;

import Modelos.MetodoPago;
import Modelos.Oferta;
import Modelos.Producto;
import Negocio.CalculadoraPrecios;
import Negocio.NOferta;
import com.toedter.calendar.JDateChooser;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.HierarchyEvent;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;

public final class GestionOfertas extends JPanel {

    private final NOferta negocio;
    private final List<Oferta> ofertas = new ArrayList<>();
    private final Modelo modelo = new Modelo();
    private final JTable tabla = new JTable(modelo) {
        @Override
        public String getToolTipText(java.awt.event.MouseEvent e) {
            int f = rowAtPoint(e.getPoint());
            if (f < 0 || f >= ofertas.size()) {
                return null;
            }
            Oferta o = ofertas.get(convertRowIndexToModel(f));
            String productos = o.paraTodosLosProductos() ? "Todos los productos"
                    : String.join("<br>", o.getProductos().stream().map(p -> UIOfertas.escapar(p.getDescripcion())).toList());
            return "<html><b>" + UIOfertas.escapar(o.getNombre()) + "</b><br>" + productos + "<br><i>"
                    + UIOfertas.escapar(CalculadoraPrecios.describirMetodos(o.getMetodosPago())) + "</i></html>";
        }
    };
    private final JCheckBox verTodas = new JCheckBox("Ver también inactivas y vencidas");
    private final JLabel tituloLista = UIOfertas.titulo("Ofertas activas");
    private final JLabel aviso = UIOfertas.ayuda(" ");

    private final JLabel tituloFormulario = UIOfertas.titulo("Nueva oferta");
    private final JTextField txtNombre = UIOfertas.campo();
    private final JSpinner spnDescuento = new JSpinner(new SpinnerNumberModel(10, 1, 100, 1));
    private final JDateChooser fechaDesde = new JDateChooser();
    private final JDateChooser fechaHasta = new JDateChooser();
    private final JCheckBox chkSinFin = new JCheckBox("Sin fecha de fin");
    private final JLabel lblProductos = UIOfertas.ayuda("Todos los productos");
    private final JLabel lblEjemplo = UIOfertas.ayuda(" ");
    private final JPanel panelMetodos = new JPanel(new GridLayout(0, 2, 6, 2));
    private final List<JCheckBox> checksMetodos = new ArrayList<>();
    private final JButton btnGuardar = UIOfertas.boton("Guardar oferta", UIOfertas.VERDE, "/img/tick.png");
    private final JButton btnCancelar = UIOfertas.botonSecundario("Limpiar", "/img/rehacer.png");
    private final JButton btnModificar = UIOfertas.boton("Modificar", UIOfertas.NAVY, "/img/btn-modificar.png");
    private final JButton btnEstado = UIOfertas.boton("Desactivar", UIOfertas.ROJO, "/img/btn-eliminar.png");
    private final JButton btnCartel = UIOfertas.boton("Imprimir cartel", new Color(92, 115, 209), "/img/documento.png");
    private final JPanel formulario = UIOfertas.tarjeta();

    private List<MetodoPago> metodos = new ArrayList<>();
    private List<Producto> catalogo;
    private List<Producto> productosElegidos = new ArrayList<>();
    private Oferta enEdicion;
    private boolean disponible = true;

    public GestionOfertas() {
        this(new NOferta());
    }

    GestionOfertas(NOferta negocio) {
        this.negocio = negocio;
        setLayout(new BorderLayout(14, 0));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        add(armarFormulario(), BorderLayout.WEST);
        add(armarLista(), BorderLayout.CENTER);
        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && isShowing()) {
                recargar();
            }
        });
        limpiar();
    }

    private Component armarFormulario() {
        formulario.setLayout(new GridBagLayout());
        for (JDateChooser f : new JDateChooser[]{fechaDesde, fechaHasta}) {
            f.setDateFormatString("dd/MM/yyyy");
            f.setFont(UIOfertas.NORMAL);
            f.setPreferredSize(new Dimension(130, 30));
        }
        spnDescuento.setFont(UIOfertas.NORMAL);
        Utilidades.FiltroCampo.texto(txtNombre, 100);
        if (spnDescuento.getEditor() instanceof javax.swing.JSpinner.DefaultEditor editor) {
            javax.swing.JFormattedTextField campo = editor.getTextField();
            Utilidades.FiltroNumerico.enteros(campo, 3);
            campo.addPropertyChangeListener("textFormatter", e -> javax.swing.SwingUtilities.invokeLater(
                    () -> Utilidades.FiltroNumerico.enteros(campo, 3)));
            campo.addFocusListener(new java.awt.event.FocusAdapter() {
                @Override
                public void focusGained(java.awt.event.FocusEvent e) {
                    javax.swing.SwingUtilities.invokeLater(() -> Utilidades.FiltroNumerico.enteros(campo, 3));
                }
            });
        }
        spnDescuento.setPreferredSize(new Dimension(80, 30));
        spnDescuento.addChangeListener(e -> actualizarEjemplo());
        chkSinFin.setOpaque(false);
        chkSinFin.setFont(UIOfertas.NORMAL);
        chkSinFin.addActionListener(e -> fechaHasta.setEnabled(!chkSinFin.isSelected()));
        panelMetodos.setOpaque(false);

        JButton elegir = UIOfertas.botonSecundario("Elegir productos…", "/img/buscar.png");
        elegir.addActionListener(e -> elegirProductos());
        btnGuardar.addActionListener(e -> guardar());
        btnCancelar.addActionListener(e -> limpiar());

        JLabel porciento = UIOfertas.etiqueta("%");
        JPanel desde = new JPanel(new BorderLayout(0, 2));
        desde.setOpaque(false);
        desde.add(UIOfertas.ayuda("Desde"), BorderLayout.NORTH);
        desde.add(fechaDesde);
        JPanel hasta = new JPanel(new BorderLayout(0, 2));
        hasta.setOpaque(false);
        hasta.add(UIOfertas.ayuda("Hasta"), BorderLayout.NORTH);
        hasta.add(fechaHasta);
        JPanel fechas = new JPanel(new GridLayout(1, 2, 8, 0));
        fechas.setOpaque(false);
        fechas.add(desde);
        fechas.add(hasta);
        fechas.setPreferredSize(new Dimension(10, fechas.getPreferredSize().height));

        int y = 0;
        Insets sep = new Insets(0, 0, 4, 0);
        Insets bloque = new Insets(10, 0, 4, 0);
        formulario.add(tituloFormulario, UIOfertas.renglon(y++, new Insets(0, 0, 8, 0)));
        formulario.add(UIOfertas.etiqueta("Nombre"), UIOfertas.renglon(y++, sep));
        formulario.add(txtNombre, UIOfertas.renglon(y++, sep));
        formulario.add(UIOfertas.etiqueta("Descuento"), UIOfertas.renglon(y++, bloque));
        formulario.add(UIOfertas.fila(FlowLayout.LEFT, spnDescuento, porciento), UIOfertas.renglon(y++, sep));
        formulario.add(UIOfertas.etiqueta("Vigencia"), UIOfertas.renglon(y++, bloque));
        formulario.add(fechas, UIOfertas.renglon(y++, sep));
        formulario.add(chkSinFin, UIOfertas.renglon(y++, sep));
        formulario.add(UIOfertas.etiqueta("Productos"), UIOfertas.renglon(y++, bloque));
        formulario.add(lblProductos, UIOfertas.renglon(y++, sep));
        formulario.add(UIOfertas.fila(FlowLayout.LEFT, elegir), UIOfertas.renglon(y++, sep));
        formulario.add(lblEjemplo, UIOfertas.renglon(y++, sep));
        formulario.add(UIOfertas.etiqueta("Métodos de pago"), UIOfertas.renglon(y++, bloque));
        formulario.add(UIOfertas.ayuda("Sin marcar ninguno vale para cualquier método"), UIOfertas.renglon(y++, sep));
        formulario.add(panelMetodos, UIOfertas.renglon(y++, sep));
        java.awt.GridBagConstraints relleno = UIOfertas.renglon(y++, new Insets(0, 0, 0, 0));
        relleno.weighty = 1;
        formulario.add(new JLabel(), relleno);
        JPanel botones = new JPanel(new GridLayout(1, 2, 8, 0));
        botones.setOpaque(false);
        botones.add(btnCancelar);
        botones.add(btnGuardar);
        botones.setPreferredSize(new Dimension(10, 40));
        formulario.add(botones, UIOfertas.renglon(y, new Insets(12, 0, 0, 0)));

        JScrollPane sp = new JScrollPane(formulario, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getVerticalScrollBar().setUnitIncrement(16);
        sp.setPreferredSize(new Dimension(360, 10));
        return sp;
    }

    private Component armarLista() {
        UIOfertas.estilizar(tabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        int[] anchos = {170, 80, 150, 150, 170, 90};
        for (int i = 0; i < anchos.length; i++) {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
        DefaultTableCellRenderer centro = new DefaultTableCellRenderer();
        centro.setHorizontalAlignment(SwingConstants.CENTER);
        tabla.getColumnModel().getColumn(1).setCellRenderer(centro);
        tabla.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int f, int c) {
                super.getTableCellRendererComponent(t, v, sel, foco, f, c);
                setHorizontalAlignment(SwingConstants.CENTER);
                setForeground(UIOfertas.colorEstado(String.valueOf(v)));
                setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 15));
                return this;
            }
        });
        tabla.getSelectionModel().addListSelectionListener(e -> actualizarBotones());
        tabla.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && tabla.getSelectedRow() >= 0) {
                    modificar();
                }
            }
        });
        verTodas.setOpaque(false);
        verTodas.setFont(UIOfertas.NORMAL);
        verTodas.addActionListener(e -> recargar());
        btnModificar.addActionListener(e -> modificar());
        btnEstado.addActionListener(e -> cambiarEstado());
        btnCartel.addActionListener(e -> cartel());

        JPanel arriba = new JPanel(new BorderLayout());
        arriba.setOpaque(false);
        arriba.add(tituloLista, BorderLayout.WEST);
        arriba.add(verTodas, BorderLayout.EAST);
        arriba.add(aviso, BorderLayout.SOUTH);

        JScrollPane sp = new JScrollPane(tabla);
        sp.setBorder(BorderFactory.createLineBorder(UIOfertas.BORDE));
        sp.getViewport().setBackground(Color.WHITE);

        JPanel lista = new JPanel(new BorderLayout(0, 8));
        lista.setOpaque(false);
        lista.add(arriba, BorderLayout.NORTH);
        lista.add(sp, BorderLayout.CENTER);
        lista.add(UIOfertas.fila(FlowLayout.RIGHT, btnCartel, btnEstado, btnModificar), BorderLayout.SOUTH);
        return lista;
    }

    public void recargar() {
        Integer seleccionada = seleccionada() == null ? null : seleccionada().getIdOferta();
        ofertas.clear();
        try {
            disponible = negocio.migrada();
            if (disponible) {
                ofertas.addAll(verTodas.isSelected() ? negocio.listarTodas() : negocio.listarActivas());
                if (metodos.isEmpty()) {
                    cargarMetodos();
                }
                aviso.setText(ofertas.isEmpty() ? "No hay ofertas para mostrar." : "Doble clic en una oferta para modificarla.");
            } else {
                aviso.setText("Falta correr la migración sql/migraciones/008_ofertas_promociones.sql en la base.");
            }
        } catch (SQLException | RuntimeException e) {
            disponible = false;
            aviso.setText("No se pudieron leer las ofertas: " + e.getMessage());
        }
        tituloLista.setText(verTodas.isSelected() ? "Todas las ofertas" : "Ofertas activas");
        modelo.fireTableDataChanged();
        if (seleccionada != null) {
            for (int i = 0; i < ofertas.size(); i++) {
                if (ofertas.get(i).getIdOferta() == seleccionada) {
                    tabla.setRowSelectionInterval(i, i);
                }
            }
        }
        habilitarFormulario(disponible);
        btnGuardar.setBackground(disponible ? UIOfertas.VERDE : UIOfertas.DESHABILITADO);
        fechaHasta.setEnabled(disponible && !chkSinFin.isSelected());
        actualizarBotones();
    }

    private void cargarMetodos() {
        metodos = new ArrayList<>(negocio.metodosPago());
        panelMetodos.removeAll();
        checksMetodos.clear();
        for (MetodoPago m : metodos) {
            JCheckBox c = new JCheckBox(m.getDescripcion());
            c.setOpaque(false);
            c.setFont(UIOfertas.NORMAL);
            checksMetodos.add(c);
            panelMetodos.add(c);
        }
        panelMetodos.revalidate();
        panelMetodos.repaint();
    }

    private void habilitarFormulario(boolean si) {
        for (Component c : formulario.getComponents()) {
            habilitar(c, si);
        }
    }

    private static void habilitar(Component c, boolean si) {
        c.setEnabled(si);
        if (c instanceof java.awt.Container k && !(c instanceof JDateChooser)) {
            for (Component h : k.getComponents()) {
                habilitar(h, si);
            }
        }
    }

    private Oferta seleccionada() {
        int f = tabla.getSelectedRow();
        return f < 0 || f >= ofertas.size() ? null : ofertas.get(tabla.convertRowIndexToModel(f));
    }

    private void actualizarBotones() {
        Oferta o = seleccionada();
        btnModificar.setEnabled(o != null && disponible);
        btnCartel.setEnabled(o != null);
        btnEstado.setEnabled(o != null && disponible);
        boolean activar = o != null && !o.isActiva();
        btnEstado.setText(activar ? "Activar" : "Desactivar");
        btnEstado.setIcon(UIOfertas.icono(activar ? "/img/tick.png" : "/img/btn-eliminar.png", 20));
        btnEstado.setBackground(!btnEstado.isEnabled() ? UIOfertas.DESHABILITADO : activar ? UIOfertas.VERDE : UIOfertas.ROJO);
        btnModificar.setBackground(btnModificar.isEnabled() ? UIOfertas.NAVY : UIOfertas.DESHABILITADO);
        btnCartel.setBackground(btnCartel.isEnabled() ? new Color(92, 115, 209) : UIOfertas.DESHABILITADO);
    }

    private void limpiar() {
        enEdicion = null;
        tituloFormulario.setText("Nueva oferta");
        btnGuardar.setText("Guardar oferta");
        btnCancelar.setText("Limpiar");
        txtNombre.setText("");
        spnDescuento.setValue(10);
        fechaDesde.setMinSelectableDate(UIOfertas.aDate(LocalDate.now()));
        fechaHasta.setMinSelectableDate(UIOfertas.aDate(LocalDate.now()));
        fechaDesde.setDate(UIOfertas.aDate(LocalDate.now()));
        fechaHasta.setDate(null);
        chkSinFin.setSelected(false);
        fechaHasta.setEnabled(true);
        productosElegidos = new ArrayList<>();
        checksMetodos.forEach(c -> c.setSelected(false));
        actualizarProductos();
    }

    private void modificar() {
        Oferta o = seleccionada();
        if (o == null) {
            JOptionPane.showMessageDialog(this, "Seleccione una oferta de la tabla.", "Ofertas", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        enEdicion = o;
        tituloFormulario.setText("Modificar oferta");
        btnGuardar.setText("Guardar cambios");
        btnCancelar.setText("Cancelar");
        txtNombre.setText(o.getNombre());
        spnDescuento.setValue((int) Math.round(Math.max(1, Math.min(100, o.getDescuentoPorcentaje()))));
        LocalDate minimoDesde = o.getFechaInicio() != null && o.getFechaInicio().isBefore(LocalDate.now()) ? o.getFechaInicio() : LocalDate.now();
        fechaDesde.setMinSelectableDate(UIOfertas.aDate(minimoDesde));
        fechaHasta.setMinSelectableDate(UIOfertas.aDate(LocalDate.now()));
        fechaDesde.setDate(UIOfertas.aDate(o.getFechaInicio()));
        chkSinFin.setSelected(o.getFechaFin() == null);
        fechaHasta.setEnabled(o.getFechaFin() != null);
        fechaHasta.setDate(UIOfertas.aDate(o.getFechaFin()));
        productosElegidos = new ArrayList<>(o.getProductos());
        for (int i = 0; i < metodos.size(); i++) {
            int id = metodos.get(i).getIdMetodoPago();
            checksMetodos.get(i).setSelected(o.getMetodosPago().stream().anyMatch(m -> m.getIdMetodoPago() == id));
        }
        actualizarProductos();
        txtNombre.requestFocusInWindow();
    }

    private void elegirProductos() {
        try {
            if (catalogo == null) {
                catalogo = negocio.productosActivos();
            }
        } catch (SQLException e) {
            UIOfertas.error(this, e);
            return;
        }
        List<Producto> elegidos = SelectorProductos.elegir(this, "Productos de la oferta", catalogo, productosElegidos);
        if (elegidos != null) {
            productosElegidos = elegidos;
            actualizarProductos();
        }
    }

    private void actualizarProductos() {
        if (productosElegidos.isEmpty()) {
            lblProductos.setText("Todos los productos");
            lblProductos.setToolTipText(null);
        } else {
            StringBuilder sb = new StringBuilder("<html>");
            int max = Math.min(4, productosElegidos.size());
            for (int i = 0; i < max; i++) {
                sb.append("• ").append(UIOfertas.escapar(productosElegidos.get(i).getDescripcion())).append("<br>");
            }
            if (productosElegidos.size() > max) {
                sb.append("y ").append(productosElegidos.size() - max).append(" más");
            }
            lblProductos.setText(sb.append("</html>").toString());
            lblProductos.setToolTipText(String.join(", ", productosElegidos.stream().map(Producto::getDescripcion).toList()));
        }
        actualizarEjemplo();
        formulario.revalidate();
    }

    private void actualizarEjemplo() {
        if (productosElegidos.isEmpty()) {
            lblEjemplo.setText(" ");
            return;
        }
        Producto p = productosElegidos.get(0);
        Oferta prueba = new Oferta();
        prueba.setDescuentoPorcentaje(((Number) spnDescuento.getValue()).doubleValue());
        lblEjemplo.setText("<html>Ej.: " + UIOfertas.escapar(p.getDescripcion()) + "<br>"
                + UIOfertas.pesos(p.getPrecioUnitario()) + " → <b>"
                + UIOfertas.pesos(CalculadoraPrecios.precioConOferta(p.getPrecioUnitario(), prueba)) + "</b></html>");
    }

    private void guardar() {
        Oferta o = new Oferta();
        if (enEdicion != null) {
            o.setIdOferta(enEdicion.getIdOferta());
            o.setActiva(enEdicion.isActiva());
        }
        if (txtNombre.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Ingrese un nombre para la oferta.", "Ofertas", JOptionPane.WARNING_MESSAGE);
            txtNombre.requestFocusInWindow();
            return;
        }
        o.setNombre(txtNombre.getText());
        o.setDescuentoPorcentaje(((Number) spnDescuento.getValue()).doubleValue());
        o.setFechaInicio(UIOfertas.aLocal(fechaDesde.getDate()));
        if (fechaInvalida(fechaDesde) || (!chkSinFin.isSelected() && fechaInvalida(fechaHasta))) {
            JOptionPane.showMessageDialog(this, "Revisá las fechas: escribilas como dd/mm/aaaa o elegilas del calendario.",
                    "Ofertas", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!chkSinFin.isSelected()) {
            o.setFechaFin(UIOfertas.aLocal(fechaHasta.getDate()));
            if (o.getFechaFin() == null) {
                JOptionPane.showMessageDialog(this, "Elija hasta qué día vale la oferta o marque \"Sin fecha de fin\".",
                        "Ofertas", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }
        o.setProductos(productosElegidos);
        List<MetodoPago> elegidos = new ArrayList<>();
        for (int i = 0; i < checksMetodos.size(); i++) {
            if (checksMetodos.get(i).isSelected()) {
                elegidos.add(metodos.get(i));
            }
        }
        o.setMetodosPago(elegidos);
        try {
            NOferta.validar(o, enEdicion == null ? null : enEdicion.getFechaInicio(), LocalDate.now());
            if (!confirmarResumen(o)) {
                return;
            }
            int id = negocio.guardar(o);
            JOptionPane.showMessageDialog(this, enEdicion == null ? "Oferta creada." : "Oferta modificada.",
                    "Ofertas", JOptionPane.INFORMATION_MESSAGE);
            limpiar();
            recargar();
            seleccionar(id);
        } catch (IllegalArgumentException | SQLException e) {
            UIOfertas.error(this, e);
        }
    }

    private boolean confirmarResumen(Oferta o) throws SQLException {
        List<Producto> productos = o.getProductos();
        if (o.paraTodosLosProductos()) {
            if (catalogo == null) {
                catalogo = negocio.productosActivos();
            }
            productos = catalogo;
        }
        List<Object[]> filas = new ArrayList<>();
        for (Producto p : productos) {
            double conOferta = CalculadoraPrecios.precioConOferta(p.getPrecioUnitario(), o);
            filas.add(new Object[]{p.getCodigo(), p.getDescripcion(), UIOfertas.pesos(p.getPrecioUnitario()),
                UIOfertas.pesos(conOferta), UIOfertas.pesos(p.getPrecioUnitario() - conOferta)});
        }
        String encabezado = "<b>Descuento:</b> " + CalculadoraPrecios.porcentaje(o.getDescuentoPorcentaje())
                + " &nbsp;·&nbsp; <b>Vigencia:</b> " + UIOfertas.vigencia(o.getFechaInicio(), o.getFechaFin())
                + "<br><b>Métodos de pago:</b> " + UIOfertas.escapar(CalculadoraPrecios.describirMetodos(o.getMetodosPago()));
        int cantidad = productos.size();
        String pie = (o.paraTodosLosProductos() ? "Todos los productos (" + cantidad + ")" : cantidad == 1 ? "1 producto" : cantidad + " productos")
                + " con " + CalculadoraPrecios.porcentaje(o.getDescuentoPorcentaje()) + " de descuento"
                + (o.paraCualquierMetodo() ? "" : ", solo pagando con " + UIOfertas.escapar(CalculadoraPrecios.describirMetodos(o.getMetodosPago())))
                + ". ¿Confirmás la oferta?";
        return UIOfertas.confirmarResumen(this, "Revisá la oferta \"" + o.getNombre() + "\"", encabezado,
                new String[]{"Código", "Producto", "Precio actual", "Con la oferta", "Ahorro"}, filas,
                new int[]{70, 300, 110, 110, 100}, 2, 3, pie, enEdicion == null ? "Confirmar oferta" : "Guardar cambios");
    }

    private void seleccionar(int id) {
        for (int i = 0; i < ofertas.size(); i++) {
            if (ofertas.get(i).getIdOferta() == id) {
                tabla.setRowSelectionInterval(i, i);
                tabla.scrollRectToVisible(tabla.getCellRect(i, 0, true));
            }
        }
    }

    private void cambiarEstado() {
        Oferta o = seleccionada();
        if (o == null) {
            return;
        }
        boolean activar = !o.isActiva();
        if (!activar && JOptionPane.showConfirmDialog(this, "¿Desactivar la oferta \"" + o.getNombre() + "\"?\n"
                + "Deja de aplicarse en las ventas.", "Desactivar oferta", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            negocio.cambiarEstado(o.getIdOferta(), activar);
            if (enEdicion != null && enEdicion.getIdOferta() == o.getIdOferta()) {
                limpiar();
            }
            recargar();
        } catch (SQLException e) {
            UIOfertas.error(this, e);
        }
    }

    private void cartel() {
        Oferta o = seleccionada();
        if (o == null) {
            return;
        }
        String detalle = CalculadoraPrecios.describirProductos(o.getProductos());
        if (!o.paraCualquierMetodo()) {
            detalle += " · pagando con " + CalculadoraPrecios.describirMetodos(o.getMetodosPago());
        }
        detalle += o.getFechaFin() == null ? "" : " · hasta el " + UIOfertas.dia(o.getFechaFin());
        UIOfertas.mostrarCartel(this, o.getNombre(), CalculadoraPrecios.porcentaje(o.getDescuentoPorcentaje()).replace(" ", "") + " OFF", detalle);
    }

    static boolean fechaInvalida(JDateChooser f) {
        String texto = ((JTextField) f.getDateEditor().getUiComponent()).getText().trim();
        return !texto.isEmpty() && f.getDate() == null;
    }

    private final class Modelo extends AbstractTableModel {

        private final String[] columnas = {"Nombre", "Descuento", "Productos", "Métodos de pago", "Vigencia", "Estado"};

        @Override
        public int getRowCount() {
            return ofertas.size();
        }

        @Override
        public int getColumnCount() {
            return columnas.length;
        }

        @Override
        public String getColumnName(int c) {
            return columnas[c];
        }

        @Override
        public Object getValueAt(int f, int c) {
            Oferta o = ofertas.get(f);
            return switch (c) {
                case 0 -> o.getNombre();
                case 1 -> CalculadoraPrecios.porcentaje(o.getDescuentoPorcentaje());
                case 2 -> CalculadoraPrecios.describirProductos(o.getProductos());
                case 3 -> CalculadoraPrecios.describirMetodos(o.getMetodosPago());
                case 4 -> UIOfertas.vigencia(o.getFechaInicio(), o.getFechaFin());
                default -> UIOfertas.estado(o.isActiva(), o.getFechaInicio(), o.getFechaFin());
            };
        }
    }
}
