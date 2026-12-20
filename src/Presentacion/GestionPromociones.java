package Presentacion;

import Modelos.Producto;
import Modelos.Promocion;
import Negocio.NOferta;
import Negocio.NPromocion;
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
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultCellEditor;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;

public final class GestionPromociones extends JPanel {

    private final NPromocion negocio;
    private final NOferta negocioOfertas;
    private final List<Promocion> promociones = new ArrayList<>();
    private final ModeloLista modeloLista = new ModeloLista();
    private final JTable tabla = new JTable(modeloLista) {
        @Override
        public String getToolTipText(MouseEvent e) {
            int f = rowAtPoint(e.getPoint());
            if (f < 0 || f >= promociones.size()) {
                return null;
            }
            Promocion p = promociones.get(convertRowIndexToModel(f));
            return "<html>" + UIOfertas.escapar(p.getNombre()) + "<br>" + detalleItems(p, "<br>") + "</html>";
        }
    };
    private final JCheckBox verTodas = new JCheckBox("Ver también inactivas y vencidas");
    private final JLabel tituloLista = UIOfertas.titulo("Promociones activas");
    private final JLabel aviso = UIOfertas.ayuda(" ");

    private final JLabel tituloFormulario = UIOfertas.titulo("Nueva promoción");
    private final JTextField txtNombre = UIOfertas.campo();
    private final List<Promocion.Item> items = new ArrayList<>();
    private final ModeloItems modeloItems = new ModeloItems();
    private final JTable tablaItems = new JTable(modeloItems);
    private final JLabel lblPrecioNormal = UIOfertas.ayuda("Precio normal: $ 0,00");
    private final JTextField txtPrecio = UIOfertas.campo();
    private final JLabel lblAhorro = UIOfertas.ayuda(" ");
    private final JDateChooser fechaDesde = new JDateChooser();
    private final JDateChooser fechaHasta = new JDateChooser();
    private final JCheckBox chkSinFin = new JCheckBox("Sin fecha de fin");
    private final JButton btnGuardar = UIOfertas.boton("Guardar promo", UIOfertas.VERDE, "/img/tick.png");
    private final JButton btnCancelar = UIOfertas.botonSecundario("Limpiar", "/img/rehacer.png");
    private final JButton btnQuitar = UIOfertas.botonSecundario("Quitar", "/img/basura.png");
    private final JButton btnModificar = UIOfertas.boton("Modificar", UIOfertas.NAVY, "/img/btn-modificar.png");
    private final JButton btnEstado = UIOfertas.boton("Desactivar", UIOfertas.ROJO, "/img/btn-eliminar.png");
    private final JButton btnCartel = UIOfertas.boton("Imprimir cartel", new Color(92, 115, 209), "/img/documento.png");
    private final JPanel formulario = UIOfertas.tarjeta();

    private List<Producto> catalogo;
    private Promocion enEdicion;
    private boolean disponible = true;

    public GestionPromociones() {
        this(new NPromocion(), new NOferta());
    }

    GestionPromociones(NPromocion negocio, NOferta negocioOfertas) {
        this.negocio = negocio;
        this.negocioOfertas = negocioOfertas;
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
        chkSinFin.setOpaque(false);
        chkSinFin.setFont(UIOfertas.NORMAL);
        chkSinFin.addActionListener(e -> fechaHasta.setEnabled(!chkSinFin.isSelected()));

        UIOfertas.estilizar(tablaItems);
        tablaItems.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaItems.getColumnModel().getColumn(0).setPreferredWidth(170);
        tablaItems.getColumnModel().getColumn(1).setPreferredWidth(50);
        tablaItems.getColumnModel().getColumn(2).setPreferredWidth(80);
        JTextField editorCantidad = new JTextField();
        editorCantidad.setHorizontalAlignment(SwingConstants.CENTER);
        tablaItems.getColumnModel().getColumn(1).setCellEditor(new DefaultCellEditor(editorCantidad));
        DefaultTableCellRenderer centro = new DefaultTableCellRenderer();
        centro.setHorizontalAlignment(SwingConstants.CENTER);
        tablaItems.getColumnModel().getColumn(1).setCellRenderer(centro);
        tablaItems.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);
        tablaItems.getSelectionModel().addListSelectionListener(e -> btnQuitar.setEnabled(tablaItems.getSelectedRow() >= 0));
        JScrollPane spItems = new JScrollPane(tablaItems);
        spItems.setBorder(BorderFactory.createLineBorder(UIOfertas.BORDE));
        spItems.getViewport().setBackground(Color.WHITE);
        spItems.setPreferredSize(new Dimension(10, 150));

        JButton agregar = UIOfertas.botonSecundario("Elegir productos…", "/img/buscar.png");
        agregar.addActionListener(e -> elegirProductos());
        btnQuitar.addActionListener(e -> quitarItem());
        btnGuardar.addActionListener(e -> guardar());
        btnCancelar.addActionListener(e -> limpiar());
        Utilidades.FiltroNumerico.importes(txtPrecio, 13);
        Utilidades.FiltroCampo.texto(txtNombre, 100);
        Utilidades.FiltroNumerico.enteros(editorCantidad, 3);
        txtPrecio.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                actualizarTotales();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                actualizarTotales();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
            }
        });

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
        formulario.add(UIOfertas.etiqueta("Productos del combo"), UIOfertas.renglon(y++, bloque));
        formulario.add(UIOfertas.ayuda("Podés cambiar la cantidad con doble clic"), UIOfertas.renglon(y++, sep));
        formulario.add(spItems, UIOfertas.renglon(y++, sep));
        formulario.add(UIOfertas.fila(FlowLayout.LEFT, agregar, btnQuitar), UIOfertas.renglon(y++, sep));
        formulario.add(lblPrecioNormal, UIOfertas.renglon(y++, sep));
        formulario.add(UIOfertas.etiqueta("Precio de la promoción"), UIOfertas.renglon(y++, bloque));
        formulario.add(txtPrecio, UIOfertas.renglon(y++, sep));
        formulario.add(lblAhorro, UIOfertas.renglon(y++, sep));
        formulario.add(UIOfertas.etiqueta("Vigencia"), UIOfertas.renglon(y++, bloque));
        formulario.add(fechas, UIOfertas.renglon(y++, sep));
        formulario.add(chkSinFin, UIOfertas.renglon(y++, sep));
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
        int[] anchos = {150, 210, 100, 100, 170, 90};
        for (int i = 0; i < anchos.length; i++) {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
        DefaultTableCellRenderer derecha = new DefaultTableCellRenderer();
        derecha.setHorizontalAlignment(SwingConstants.CENTER);
        tabla.getColumnModel().getColumn(2).setCellRenderer(derecha);
        tabla.getColumnModel().getColumn(3).setCellRenderer(derecha);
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
        Integer seleccionada = seleccionada() == null ? null : seleccionada().getIdPromocion();
        promociones.clear();
        try {
            disponible = negocioOfertas.migrada();
            if (disponible) {
                promociones.addAll(verTodas.isSelected() ? negocio.listarTodas() : negocio.listarActivas());
                aviso.setText(promociones.isEmpty() ? "No hay promociones para mostrar." : "Doble clic en una promoción para modificarla.");
            } else {
                aviso.setText("Falta correr la migración sql/migraciones/008_ofertas_promociones.sql en la base.");
            }
        } catch (SQLException | RuntimeException e) {
            disponible = false;
            aviso.setText("No se pudieron leer las promociones: " + e.getMessage());
        }
        tituloLista.setText(verTodas.isSelected() ? "Todas las promociones" : "Promociones activas");
        modeloLista.fireTableDataChanged();
        if (seleccionada != null) {
            for (int i = 0; i < promociones.size(); i++) {
                if (promociones.get(i).getIdPromocion() == seleccionada) {
                    tabla.setRowSelectionInterval(i, i);
                }
            }
        }
        habilitar(formulario, disponible);
        btnGuardar.setBackground(disponible ? UIOfertas.VERDE : UIOfertas.DESHABILITADO);
        fechaHasta.setEnabled(disponible && !chkSinFin.isSelected());
        btnQuitar.setEnabled(disponible && tablaItems.getSelectedRow() >= 0);
        actualizarBotones();
    }

    private static void habilitar(Component c, boolean si) {
        c.setEnabled(si);
        if (c instanceof java.awt.Container k && !(c instanceof JDateChooser)) {
            for (Component h : k.getComponents()) {
                habilitar(h, si);
            }
        }
    }

    private Promocion seleccionada() {
        int f = tabla.getSelectedRow();
        return f < 0 || f >= promociones.size() ? null : promociones.get(tabla.convertRowIndexToModel(f));
    }

    private void actualizarBotones() {
        Promocion p = seleccionada();
        btnModificar.setEnabled(p != null && disponible);
        btnCartel.setEnabled(p != null);
        btnEstado.setEnabled(p != null && disponible);
        boolean activar = p != null && !p.isActiva();
        btnEstado.setText(activar ? "Activar" : "Desactivar");
        btnEstado.setIcon(UIOfertas.icono(activar ? "/img/tick.png" : "/img/btn-eliminar.png", 20));
        btnEstado.setBackground(!btnEstado.isEnabled() ? UIOfertas.DESHABILITADO : activar ? UIOfertas.VERDE : UIOfertas.ROJO);
        btnModificar.setBackground(btnModificar.isEnabled() ? UIOfertas.NAVY : UIOfertas.DESHABILITADO);
        btnCartel.setBackground(btnCartel.isEnabled() ? new Color(92, 115, 209) : UIOfertas.DESHABILITADO);
    }

    private void limpiar() {
        enEdicion = null;
        tituloFormulario.setText("Nueva promoción");
        btnGuardar.setText("Guardar promo");
        btnCancelar.setText("Limpiar");
        txtNombre.setText("");
        detenerEdicion();
        items.clear();
        modeloItems.fireTableDataChanged();
        txtPrecio.setText("");
        fechaDesde.setMinSelectableDate(UIOfertas.aDate(LocalDate.now()));
        fechaHasta.setMinSelectableDate(UIOfertas.aDate(LocalDate.now()));
        fechaDesde.setDate(UIOfertas.aDate(LocalDate.now()));
        fechaHasta.setDate(null);
        chkSinFin.setSelected(false);
        fechaHasta.setEnabled(true);
        btnQuitar.setEnabled(false);
        actualizarTotales();
    }

    private void modificar() {
        Promocion p = seleccionada();
        if (p == null) {
            JOptionPane.showMessageDialog(this, "Seleccione una promoción de la tabla.", "Promociones", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        enEdicion = p;
        tituloFormulario.setText("Modificar promoción");
        btnGuardar.setText("Guardar cambios");
        btnCancelar.setText("Cancelar");
        txtNombre.setText(p.getNombre());
        detenerEdicion();
        items.clear();
        items.addAll(p.getItems());
        modeloItems.fireTableDataChanged();
        txtPrecio.setText(String.format(UIOfertas.AR, "%.2f", p.getPrecio()));
        LocalDate minimoDesde = p.getFechaInicio() != null && p.getFechaInicio().isBefore(LocalDate.now()) ? p.getFechaInicio() : LocalDate.now();
        fechaDesde.setMinSelectableDate(UIOfertas.aDate(minimoDesde));
        fechaHasta.setMinSelectableDate(UIOfertas.aDate(LocalDate.now()));
        fechaDesde.setDate(UIOfertas.aDate(p.getFechaInicio()));
        chkSinFin.setSelected(p.getFechaFin() == null);
        fechaHasta.setEnabled(p.getFechaFin() != null);
        fechaHasta.setDate(UIOfertas.aDate(p.getFechaFin()));
        actualizarTotales();
        txtNombre.requestFocusInWindow();
    }

    private void elegirProductos() {
        try {
            if (catalogo == null) {
                catalogo = negocioOfertas.productosActivos();
            }
        } catch (SQLException e) {
            UIOfertas.error(this, e);
            return;
        }
        detenerEdicion();
        List<Producto> actuales = items.stream().map(Promocion.Item::producto).toList();
        List<Producto> elegidos = SelectorProductos.elegir(this, "Productos de la promoción", catalogo, actuales);
        if (elegidos == null) {
            return;
        }
        List<Promocion.Item> nuevos = new ArrayList<>();
        for (Producto p : elegidos) {
            int cantidad = items.stream().filter(it -> it.producto().getIdProducto() == p.getIdProducto())
                    .mapToInt(Promocion.Item::cantidad).findFirst().orElse(1);
            nuevos.add(new Promocion.Item(p, cantidad));
        }
        items.clear();
        items.addAll(nuevos);
        modeloItems.fireTableDataChanged();
        actualizarTotales();
    }

    private void quitarItem() {
        detenerEdicion();
        int f = tablaItems.getSelectedRow();
        if (f >= 0 && f < items.size()) {
            items.remove(f);
            modeloItems.fireTableDataChanged();
            actualizarTotales();
        }
    }

    private void detenerEdicion() {
        if (tablaItems.isEditing() && !tablaItems.getCellEditor().stopCellEditing()) {
            tablaItems.getCellEditor().cancelCellEditing();
        }
    }

    private void actualizarTotales() {
        double normal = items.stream().mapToDouble(Promocion.Item::precioNormal).sum();
        int unidades = items.stream().mapToInt(Promocion.Item::cantidad).sum();
        lblPrecioNormal.setText("Precio normal: " + UIOfertas.pesos(normal) + " · " + unidades
                + (unidades == 1 ? " unidad" : " unidades"));
        Double precio = UIOfertas.leerImporte(txtPrecio.getText());
        if (txtPrecio.getText().isBlank()) {
            lblAhorro.setForeground(UIOfertas.GRIS);
            lblAhorro.setText("Ej.: 15000 o 15000,50");
        } else if (precio == null) {
            lblAhorro.setForeground(UIOfertas.ROJO);
            lblAhorro.setText("Escribí un importe válido");
        } else if (normal > 0 && precio < normal) {
            lblAhorro.setForeground(UIOfertas.VERDE);
            lblAhorro.setText("El cliente ahorra " + UIOfertas.pesos(normal - precio) + " ("
                    + Math.round((normal - precio) * 100 / normal) + " %)");
        } else {
            lblAhorro.setForeground(UIOfertas.ROJO);
            lblAhorro.setText(normal > 0 ? "Tiene que ser menor al precio normal" : "Elegí los productos del combo");
        }
    }

    private void guardar() {
        detenerEdicion();
        Promocion p = new Promocion();
        if (enEdicion != null) {
            p.setIdPromocion(enEdicion.getIdPromocion());
            p.setActiva(enEdicion.isActiva());
        }
        if (txtNombre.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Ingrese un nombre para la promoción.", "Promociones", JOptionPane.WARNING_MESSAGE);
            txtNombre.requestFocusInWindow();
            return;
        }
        p.setNombre(txtNombre.getText());
        p.setItems(items);
        Double precio = UIOfertas.leerImporte(txtPrecio.getText());
        if (precio == null) {
            JOptionPane.showMessageDialog(this, "Ingrese el precio de la promoción (por ejemplo 15000 o 15000,50).",
                    "Promociones", JOptionPane.WARNING_MESSAGE);
            return;
        }
        p.setPrecio(precio);
        p.setFechaInicio(UIOfertas.aLocal(fechaDesde.getDate()));
        if (fechaInvalida(fechaDesde) || (!chkSinFin.isSelected() && fechaInvalida(fechaHasta))) {
            JOptionPane.showMessageDialog(this, "Revisá las fechas: escribilas como dd/mm/aaaa o elegilas del calendario.",
                    "Promociones", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!chkSinFin.isSelected()) {
            p.setFechaFin(UIOfertas.aLocal(fechaHasta.getDate()));
            if (p.getFechaFin() == null) {
                JOptionPane.showMessageDialog(this, "Elija hasta qué día vale la promoción o marque \"Sin fecha de fin\".",
                        "Promociones", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }
        try {
            NPromocion.validar(p, enEdicion == null ? null : enEdicion.getFechaInicio(), LocalDate.now());
            if (!confirmarResumen(p)) {
                return;
            }
            int id = negocio.guardar(p);
            JOptionPane.showMessageDialog(this, enEdicion == null ? "Promoción creada." : "Promoción modificada.",
                    "Promociones", JOptionPane.INFORMATION_MESSAGE);
            limpiar();
            recargar();
            for (int i = 0; i < promociones.size(); i++) {
                if (promociones.get(i).getIdPromocion() == id) {
                    tabla.setRowSelectionInterval(i, i);
                }
            }
        } catch (IllegalArgumentException | SQLException e) {
            UIOfertas.error(this, e);
        }
    }

    private boolean confirmarResumen(Promocion p) {
        double normal = p.precioNormal();
        List<Object[]> filas = new ArrayList<>();
        for (Promocion.Item it : p.getItems()) {
            double subtotal = it.precioNormal();
            double enPromo = normal <= 0 ? 0 : p.getPrecio() * subtotal / normal;
            filas.add(new Object[]{it.producto().getDescripcion(), it.cantidad(), UIOfertas.pesos(it.producto().getPrecioUnitario()),
                UIOfertas.pesos(subtotal), UIOfertas.pesos(enPromo)});
        }
        double ahorro = normal - p.getPrecio();
        String encabezado = "<b>Vigencia:</b> " + UIOfertas.vigencia(p.getFechaInicio(), p.getFechaFin())
                + " &nbsp;·&nbsp; <b>Unidades:</b> " + p.unidades()
                + "<br>En la venta se busca por su nombre; la cantidad indica cuántas promociones se cargan.";
        String pie = "Precio normal " + UIOfertas.pesos(normal) + " → <span style='color:#217045'>Promoción "
                + UIOfertas.pesos(p.getPrecio()) + "</span> · El cliente ahorra " + UIOfertas.pesos(ahorro)
                + " (" + Math.round(ahorro * 100 / normal) + " %). ¿Confirmás la promoción?";
        return UIOfertas.confirmarResumen(this, "Revisá la promoción \"" + p.getNombre() + "\"", encabezado,
                new String[]{"Producto", "Cant.", "Precio unitario", "Precio normal", "En la promoción"}, filas,
                new int[]{300, 60, 120, 120, 130}, 1, 4, pie, enEdicion == null ? "Confirmar promoción" : "Guardar cambios");
    }

    private void cambiarEstado() {
        Promocion p = seleccionada();
        if (p == null) {
            return;
        }
        boolean activar = !p.isActiva();
        if (!activar && JOptionPane.showConfirmDialog(this, "¿Desactivar la promoción \"" + p.getNombre() + "\"?\n"
                + "Deja de aplicarse en las ventas.", "Desactivar promoción", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            negocio.cambiarEstado(p.getIdPromocion(), activar);
            if (enEdicion != null && enEdicion.getIdPromocion() == p.getIdPromocion()) {
                limpiar();
            }
            recargar();
        } catch (SQLException e) {
            UIOfertas.error(this, e);
        }
    }

    private void cartel() {
        Promocion p = seleccionada();
        if (p == null) {
            return;
        }
        String detalle = detalleItems(p, " + ") + " · antes " + UIOfertas.pesos(p.precioNormal())
                + (p.getFechaFin() == null ? "" : " · hasta el " + UIOfertas.dia(p.getFechaFin()));
        UIOfertas.mostrarCartel(this, p.getNombre(), UIOfertas.pesos(p.getPrecio()), detalle);
    }

    static boolean fechaInvalida(JDateChooser f) {
        String texto = ((JTextField) f.getDateEditor().getUiComponent()).getText().trim();
        return !texto.isEmpty() && f.getDate() == null;
    }

    static String detalleItems(Promocion p, String separador) {
        List<String> partes = new ArrayList<>();
        for (Promocion.Item it : p.getItems()) {
            partes.add(it.cantidad() + "× " + it.producto().getDescripcion());
        }
        return String.join(separador, partes);
    }

    private final class ModeloLista extends AbstractTableModel {

        private final String[] columnas = {"Nombre", "Productos", "Precio normal", "Precio promo", "Vigencia", "Estado"};

        @Override
        public int getRowCount() {
            return promociones.size();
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
            Promocion p = promociones.get(f);
            return switch (c) {
                case 0 -> p.getNombre();
                case 1 -> detalleItems(p, " + ");
                case 2 -> UIOfertas.pesos(p.precioNormal());
                case 3 -> UIOfertas.pesos(p.getPrecio());
                case 4 -> UIOfertas.vigencia(p.getFechaInicio(), p.getFechaFin());
                default -> UIOfertas.estado(p.isActiva(), p.getFechaInicio(), p.getFechaFin());
            };
        }
    }

    private final class ModeloItems extends AbstractTableModel {

        private final String[] columnas = {"Producto", "Cant.", "Subtotal"};

        @Override
        public int getRowCount() {
            return items.size();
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
        public boolean isCellEditable(int f, int c) {
            return c == 1 && disponible;
        }

        @Override
        public Object getValueAt(int f, int c) {
            Promocion.Item it = items.get(f);
            return switch (c) {
                case 0 -> it.producto().getDescripcion();
                case 1 -> String.valueOf(it.cantidad());
                default -> UIOfertas.pesos(it.precioNormal());
            };
        }

        @Override
        public void setValueAt(Object v, int f, int c) {
            if (c != 1 || f >= items.size()) {
                return;
            }
            try {
                int cantidad = Integer.parseInt(String.valueOf(v).trim());
                if (cantidad < 1 || cantidad > 999) {
                    throw new NumberFormatException();
                }
                items.set(f, new Promocion.Item(items.get(f).producto(), cantidad));
                fireTableRowsUpdated(f, f);
                actualizarTotales();
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(GestionPromociones.this, "La cantidad tiene que ser un número entre 1 y 999.",
                        "Promociones", JOptionPane.WARNING_MESSAGE);
            }
        }
    }
}
