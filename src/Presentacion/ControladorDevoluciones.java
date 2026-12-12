package Presentacion;

import Datos.DDevolucion.EntradaHistorial;
import Datos.DDevolucion.DatosComprobante;
import Datos.DDevolucion.VentaPorBoleta;
import Modelos.DetalleDevolucion;
import Modelos.Devolucion;
import Modelos.Usuario;
import Negocio.NDevolucion;
import Negocio.NDevolucion.Compensacion;
import Negocio.NDevolucion.Estimacion;
import Negocio.NDevolucion.RenglonDisponible;
import Negocio.NDevolucion.RenglonSolicitado;
import Utilidades.ComprobanteDevolucionPdf;
import java.awt.Component;
import java.awt.Desktop;
import java.io.File;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

final class ControladorDevoluciones {

    record Controles(JTextField boleta, JButton buscar, JButton limpiar, JLabel cliente, JLabel fecha,
            JLabel estado, JLabel totalVenta, JLabel modalidad, JTable tabla, JTextArea motivo,
            JLabel importe, JButton vale, JButton dinero, JButton historial, JTextField cantidad) {}

    interface Dialogos {
        int elegir(Object mensaje, String titulo, String... opciones);
        void mostrar(String mensaje, int tipo);
        Path elegirDestinoPdf(String comprobante);
        AccionHistorial elegirHistorial(JScrollPane scroll, JTable tabla);
    }

    enum AccionHistorial { DETALLE, PDF, CERRAR }

    private static final String GENERAR_PDF = "Generar comprobante PDF";

    private record Consulta(VentaPorBoleta venta, List<Fila> filas, String aviso) {}

    private static final class Fila {
        final RenglonDisponible renglon;
        final String impedimento;
        int cantidad;
        BigDecimal importe = BigDecimal.ZERO;

        Fila(RenglonDisponible renglon, String impedimento) {
            this.renglon = renglon;
            this.impedimento = impedimento;
        }
    }

    private static final Logger LOG = Logger.getLogger(ControladorDevoluciones.class.getName());
    private static final Locale AR = Locale.forLanguageTag("es-AR");
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/uuuu", AR);
    private static final String TITULO = "Devoluciones";
    private static final int CANTIDAD = 5;
    private static final int IMPORTE = 6;
    private final Usuario usuario;
    private final Controles vista;
    private final NDevolucion negocio;
    private final Dialogos dialogos;
    private final NumberFormat moneda = NumberFormat.getCurrencyInstance(AR);
    private final SimpleDateFormat fechaHora = new SimpleDateFormat("dd/MM/yyyy HH:mm", AR);
    private final Map<Integer, Integer> porVerificar = new HashMap<>();
    private final ModeloProductos modelo = new ModeloProductos();
    private boolean ocupado;
    private boolean confirmando;
    private long revision;
    private VentaPorBoleta venta;
    private List<Fila> filas = List.of();
    private Estimacion estimacion;
    /** true mientras el código actualiza el campo de cantidad (no es el usuario escribiendo). */
    private boolean sincronizandoCantidad;

    ControladorDevoluciones(Component ventana, Usuario usuario, Controles vista, NDevolucion negocio) {
        this(usuario, vista, negocio, new Dialogos() {
            @Override public int elegir(Object mensaje, String titulo, String... opciones) {
                return JOptionPane.showOptionDialog(ventana, mensaje, titulo, JOptionPane.DEFAULT_OPTION,
                        JOptionPane.QUESTION_MESSAGE, null, opciones, opciones[opciones.length - 1]);
            }

            @Override public void mostrar(String mensaje, int tipo) {
                JOptionPane.showMessageDialog(ventana, mensaje, TITULO, tipo);
            }

            @Override public Path elegirDestinoPdf(String comprobante) {
                JFileChooser selector = new JFileChooser();
                selector.setDialogTitle("Guardar comprobante PDF");
                selector.setFileFilter(new FileNameExtensionFilter("Documento PDF", "pdf"));
                selector.setSelectedFile(new File(comprobante + ".pdf"));
                return selector.showSaveDialog(ventana) == JFileChooser.APPROVE_OPTION
                        ? selector.getSelectedFile().toPath() : null;
            }

            @Override public AccionHistorial elegirHistorial(JScrollPane scroll, JTable tabla) {
                JOptionPane panel = crearPanelHistorial(scroll, tabla);
                var dialogo = panel.createDialog(ventana, "Historial de devoluciones");
                try {
                    dialogo.setVisible(true);
                    return panel.getValue() instanceof AccionHistorial accion ? accion : AccionHistorial.CERRAR;
                } finally {
                    dialogo.dispose();
                }
            }
        });
    }

    static JOptionPane crearPanelHistorial(JScrollPane scroll, JTable tabla) {
        JButton detalle = new JButton("Ver detalle");
        JButton pdf = new JButton(GENERAR_PDF);
        JButton cerrar = new JButton("Cerrar");
        JOptionPane panel = new JOptionPane(scroll, JOptionPane.PLAIN_MESSAGE, JOptionPane.DEFAULT_OPTION,
                null, new Object[]{detalle, pdf, cerrar}, cerrar);
        Runnable actualizarSeleccion = () -> {
            boolean seleccionada = tabla.getSelectedRow() >= 0;
            detalle.setEnabled(seleccionada);
            pdf.setEnabled(seleccionada);
        };
        actualizarSeleccion.run();
        tabla.getSelectionModel().addListSelectionListener(e -> actualizarSeleccion.run());
        detalle.addActionListener(e -> panel.setValue(AccionHistorial.DETALLE));
        pdf.addActionListener(e -> panel.setValue(AccionHistorial.PDF));
        cerrar.addActionListener(e -> panel.setValue(AccionHistorial.CERRAR));
        return panel;
    }

    ControladorDevoluciones(Usuario usuario, Controles vista, NDevolucion negocio, Dialogos dialogos) {
        this.usuario = usuario;
        this.vista = vista;
        this.negocio = negocio;
        this.dialogos = dialogos;
        configurarTabla();
        configurarCantidad();
        vista.buscar().addActionListener(e -> buscar());
        vista.boleta().addActionListener(e -> buscar());
        vista.limpiar().addActionListener(e -> limpiar());
        vista.vale().addActionListener(e -> confirmar(Compensacion.Vale));
        vista.dinero().addActionListener(e -> confirmar(Compensacion.Dinero));
        vista.historial().addActionListener(e -> cargarHistorial());
        vista.boleta().getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { vaciarResultados(); }
            @Override public void removeUpdate(DocumentEvent e) { vaciarResultados(); }
            @Override public void changedUpdate(DocumentEvent e) { vaciarResultados(); }
        });
        limpiar();
    }

    private void configurarTabla() {
        JTable tabla = vista.tabla();
        tabla.setModel(modelo);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        int[] anchos = {85, 325, 85, 85, 90, 95, 145};
        for (int i = 0; i < anchos.length; i++) {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
        tabla.getColumnModel().getColumn(1).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object valor,
                    boolean seleccionado, boolean foco, int fila, int columna) {
                super.getTableCellRendererComponent(t, valor, seleccionado, foco, fila, columna);
                setHorizontalAlignment(SwingConstants.CENTER);
                Fila dato = filas.get(t.convertRowIndexToModel(fila));
                setToolTipText(dato.impedimento == null ? getText() : getText() + " — " + dato.impedimento);
                return this;
            }
        });
        DefaultTableCellRenderer centrado = new DefaultTableCellRenderer();
        centrado.setHorizontalAlignment(SwingConstants.CENTER);
        tabla.getColumnModel().getColumn(0).setCellRenderer(centrado);
        for (int i = 2; i <= IMPORTE; i++) {
            tabla.getColumnModel().getColumn(i).setCellRenderer(centrado);
            tabla.getColumnModel().getColumn(i).setMinWidth(
                    tabla.getTableHeader().getFontMetrics(tabla.getTableHeader().getFont())
                            .stringWidth(tabla.getColumnName(i)) + 12);
        }
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                sincronizarCantidad();
            }
        });
    }

    private void buscar() {
        if (ocupado || confirmando) {
            return;
        }
        vaciarResultados();
        try {
            String texto = vista.boleta().getText().strip();
            if (!texto.matches("[0-9]+")) {
                throw new NumberFormatException();
            }
            int numero = Integer.parseInt(texto);
            if (numero <= 0) {
                throw new NumberFormatException();
            }
            cargarVenta(numero);
        } catch (NumberFormatException ex) {
            advertir("Ingresá un número de boleta entero y mayor que cero.");
        }
    }

    private void cargarVenta(int numero) {
        long solicitud = revision;
        ejecutar(() -> consultarVenta(numero), consulta -> {
            if (revision == solicitud) {
                mostrarVenta(consulta);
            }
        }, error -> mostrarError(error, "No se pudo consultar la venta."));
    }

    private Consulta consultarVenta(int numero) throws Exception {
        VentaPorBoleta encontrada = negocio.buscarPorBoleta(numero)
                .orElseThrow(() -> new IllegalArgumentException("No se encontró la boleta " + numero + "."));
        List<Fila> resultado = new ArrayList<>();
        String aviso = "Pagada".equals(encontrada.estado()) ? null : "Solo se pueden devolver ventas pagadas.";
        List<RenglonDisponible> renglones = negocio.listarRenglones(encontrada.idVenta());
        boolean estimacionConjuntaValida = aviso == null && estimarElegibilidad(numero, renglones);
        for (RenglonDisponible renglon : renglones) {
            String impedimento = aviso;
            if (impedimento == null && renglon.cantidadDisponible() == 0) {
                impedimento = "Este renglón no tiene unidades disponibles para devolver.";
            }
            if (impedimento == null && !estimacionConjuntaValida) {
                try {
                    negocio.estimar(numero, List.of(new RenglonSolicitado(renglon.venta().idDetalleVenta(), 1)));
                } catch (IllegalArgumentException ex) {
                    impedimento = ex.getMessage();
                }
            }
            resultado.add(new Fila(renglon, impedimento));
        }
        if (aviso == null && resultado.stream().noneMatch(f -> f.impedimento == null)) {
            aviso = resultado.isEmpty() ? "La venta no tiene productos para devolver." : resultado.getFirst().impedimento;
        }
        return new Consulta(encontrada, resultado, aviso);
    }

    private boolean estimarElegibilidad(int numero, List<RenglonDisponible> renglones) throws Exception {
        List<RenglonSolicitado> disponibles = renglones.stream().filter(r -> r.cantidadDisponible() > 0)
                .map(r -> new RenglonSolicitado(r.venta().idDetalleVenta(), 1)).toList();
        if (!disponibles.isEmpty()) {
            try {
                negocio.estimar(numero, disponibles);
                return true;
            } catch (IllegalArgumentException ex) {
                // Verifica cada renglón si la estimación conjunta no permite identificar el impedimento.
            }
        }
        return false;
    }

    private void mostrarVenta(Consulta consulta) {
        venta = consulta.venta();
        filas = consulta.filas();
        vista.cliente().setText(dato("Cliente", texto(venta.cliente())));
        vista.fecha().setText(dato("Fecha", FECHA.format(venta.fecha())));
        vista.estado().setText(dato("Estado", texto(venta.estado())));
        vista.totalVenta().setText(dato("Total de venta", dinero(venta.total())));
        vista.modalidad().setText(dato("Modalidad", texto(venta.modalidad())));
        modelo.fireTableDataChanged();
        for (int i = 0; i < filas.size(); i++) {
            if (filas.get(i).impedimento == null) {
                vista.tabla().setRowSelectionInterval(i, i);
                break;
            }
        }
        actualizarControles();
        if (consulta.aviso() != null) {
            advertir(consulta.aviso());
        } else if (!autorizado()) {
            advertir("Tu usuario no puede registrar devoluciones: solo los roles Cajero o Gerente "
                    + "(con usuario Activo) pueden hacer vales o devolver dinero.");
        }
    }

    private void limpiar() {
        if (!ocupado && !confirmando) {
            vista.boleta().setText("");
            vaciarResultados();
        }
    }

    private void vaciarResultados() {
        revision++;
        if (vista.tabla().isEditing()) {
            vista.tabla().getCellEditor().cancelCellEditing();
        }
        venta = null;
        estimacion = null;
        filas = List.of();
        vista.motivo().setText("");
        vista.cliente().setText(dato("Cliente", "—"));
        vista.fecha().setText(dato("Fecha", "—"));
        vista.estado().setText(dato("Estado", "—"));
        vista.totalVenta().setText(dato("Total de venta", "—"));
        vista.modalidad().setText(dato("Modalidad", "—"));
        vista.importe().setText(dinero(BigDecimal.ZERO));
        modelo.fireTableDataChanged();
        sincronizarCantidad();
        actualizarControles();
    }

    private List<RenglonSolicitado> seleccion() {
        return filas.stream().filter(f -> f.cantidad > 0)
                .map(f -> new RenglonSolicitado(f.renglon.venta().idDetalleVenta(), f.cantidad)).toList();
    }

    private void estimarSeleccion() {
        long solicitud = ++revision;
        estimacion = null;
        filas.forEach(f -> f.importe = BigDecimal.ZERO);
        mostrarImportes();
        List<RenglonSolicitado> renglones = seleccion();
        if (renglones.isEmpty()) {
            actualizarControles();
            return;
        }
        int numero = venta.numVenta();
        ejecutar(() -> negocio.estimar(numero, renglones), resultado -> {
            if (revision != solicitud || !renglones.equals(seleccion())) {
                return;
            }
            estimacion = resultado;
            Map<Integer, BigDecimal> importes = new HashMap<>();
            resultado.renglones().forEach(r -> importes.put(r.idDetalleVenta(), r.importeFinal()));
            filas.forEach(f -> f.importe = importes.getOrDefault(f.renglon.venta().idDetalleVenta(), BigDecimal.ZERO));
            mostrarImportes();
            actualizarControles();
        }, error -> {
            if (revision == solicitud) {
                mostrarError(error, "No se pudo estimar el importe. Revisá la selección.");
            }
        });
    }

    private void mostrarImportes() {
        vista.importe().setText(dinero(estimacion == null ? BigDecimal.ZERO : estimacion.total()));
        if (!filas.isEmpty()) {
            modelo.fireTableRowsUpdated(0, filas.size() - 1);
        }
    }

    private void confirmar(Compensacion tipo) {
        if (ocupado || confirmando || !autorizado() || venta == null || porVerificar.containsKey(venta.idVenta())) {
            return;
        }
        if (vista.tabla().isEditing() && !vista.tabla().getCellEditor().stopCellEditing()) {
            return;
        }
        List<RenglonSolicitado> elegidos = seleccion();
        if (ocupado || estimacion == null || elegidos.isEmpty() || estimacion.total().signum() <= 0) {
            return;
        }
        for (Fila fila : filas) {
            if (fila.cantidad > 0 && (fila.impedimento != null || fila.cantidad > fila.renglon.cantidadDisponible())) {
                advertir("Revisá las cantidades seleccionadas.");
                return;
            }
        }
        String motivo = vista.motivo().getText().strip();
        if (motivo.length() > 250) {
            advertir("El motivo admite hasta 250 caracteres.");
            return;
        }
        VentaPorBoleta seleccionada = venta;
        String resumen = "Boleta " + seleccionada.numVenta() + "\nCompensación: " + tipo
                + "\nImporte estimado: " + dinero(estimacion.total());
        confirmando = true;
        actualizarControles();
        try {
            int stock = dialogos.elegir(resumen + "\n\n¿Desea reponer el stock de los productos de la devolución?",
                    TITULO, "Sí", "No", "Cancelar");
            if (stock != 0 && stock != 1) {
                return;
            }
            String repone = stock == 0 ? "Sí" : "No";
            if (dialogos.elegir(resumen + "\nReposición de stock: " + repone + "\n\n¿Confirmás la devolución?",
                    TITULO, "Confirmar", "Cancelar") != 0) {
                return;
            }
            ejecutar(() -> negocio.registrar(usuario, seleccionada.idVenta(), elegidos, motivo, tipo, stock == 0),
                    registrada -> mostrarConfirmada(registrada, seleccionada.numVenta()),
                    error -> mostrarErrorRegistro(error, seleccionada));
        } finally {
            confirmando = false;
            actualizarControles();
        }
    }

    private void mostrarConfirmada(Devolucion registrada, int numero) {
        vaciarResultados();
        String cabecera = "Devolución confirmada.\nComprobante: " + registrada.getNumeroComprobante()
                + "\nReposición de stock: " + (registrada.isReponeStock() ? "Sí" : "No");
        ejecutar(() -> negocio.consultarComprobante(registrada.getIdDevolucion()),
                datos -> {
                    if (dialogos.elegir(cabecera + "\nImporte definitivo: " + dinero(datos.total()),
                            TITULO, GENERAR_PDF, "Cerrar") == 0) {
                        guardarComprobante(datos, () -> cargarVenta(numero));
                    } else {
                        cargarVenta(numero);
                    }
                }, error -> {
                    LOG.log(Level.WARNING, "No se pudo consultar el importe de una devolución confirmada.", error);
                    advertir(cabecera + "\nNo se pudo consultar el importe definitivo. Verificalo en el historial.");
                    cargarVenta(numero);
                });
    }

    private void guardarComprobante(DatosComprobante datos, Runnable finalizar) {
        Path elegido = dialogos.elegirDestinoPdf(datos.devolucion().getNumeroComprobante());
        if (elegido == null) {
            finalizar.run();
            return;
        }
        String nombre = elegido.getFileName().toString();
        Path destino = nombre.toLowerCase(Locale.ROOT).endsWith(".pdf")
                ? elegido : elegido.resolveSibling(nombre + ".pdf");
        ejecutar(() -> {
            ComprobanteDevolucionPdf.guardar(destino, datos);
            return destino;
        }, archivo -> {
            if (dialogos.elegir("Comprobante PDF guardado.", TITULO, "Abrir PDF", "Cerrar") == 0) {
                abrirComprobante(archivo, finalizar);
            } else {
                finalizar.run();
            }
        }, error -> {
            LOG.log(Level.WARNING, "No se pudo guardar el PDF de una devolución registrada.", error);
            advertir("No se pudo guardar el PDF. La devolución sigue registrada. "
                    + "Podés elegir otro destino desde el historial.");
            finalizar.run();
        });
    }

    private void abrirComprobante(Path archivo, Runnable finalizar) {
        ejecutar(() -> {
            if (!Desktop.isDesktopSupported() || !Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
                throw new java.io.IOException("El sistema no ofrece una acción para abrir archivos.");
            }
            Desktop.getDesktop().open(archivo.toFile());
            return archivo;
        }, abierto -> finalizar.run(), error -> {
            LOG.log(Level.WARNING, "No se pudo abrir el PDF de devolución.", error);
            advertir("El PDF quedó guardado. Abrilo con un lector de documentos.");
            finalizar.run();
        });
    }

    private void mostrarErrorRegistro(Throwable error, VentaPorBoleta seleccionada) {
        if (error instanceof NDevolucion.ResultadoIncierto incierto) {
            porVerificar.put(seleccionada.idVenta(), incierto.getIdDevolucion());
            actualizarControles();
            advertir("El resultado de la devolución de la boleta " + seleccionada.numVenta()
                    + " es incierto. Consultá el historial antes de volver a intentar."
                    + (incierto.getIdDevolucion() == null ? "" : "\nID para verificar: " + incierto.getIdDevolucion()));
        } else {
            estimacion = null;
            filas.forEach(f -> f.importe = BigDecimal.ZERO);
            mostrarImportes();
            actualizarControles();
            mostrarError(error, "No se pudo registrar la devolución.");
        }
    }

    private void cargarHistorial() {
        if (!ocupado && !confirmando && autorizado()) {
            ejecutar(negocio::listarHistorial, this::mostrarHistorial,
                    error -> mostrarError(error, "No se pudo consultar el historial."));
        }
    }

    private void mostrarHistorial(List<EntradaHistorial> historial) {
        if (historial.isEmpty()) {
            dialogos.mostrar("Todavía no hay devoluciones ni vales registrados.", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        DefaultTableModel listado = new DefaultTableModel(
                new String[]{"Comprobante", "Boleta", "Fecha y hora", "Cliente", "Compensación", "Importe", "Estado"}, 0) {
            @Override public boolean isCellEditable(int fila, int columna) { return false; }
        };
        boolean conciliada = historial.stream().anyMatch(e -> porVerificar.containsKey(e.devolucion().getIdVenta())
                && Integer.valueOf(e.devolucion().getIdDevolucion()).equals(porVerificar.get(e.devolucion().getIdVenta())));
        for (EntradaHistorial entrada : historial) {
            Devolucion d = entrada.devolucion();
            listado.addRow(new Object[]{d.getNumeroComprobante(), entrada.numVenta(), fechaHora.format(d.getFechaRegistro()),
                texto(entrada.cliente()), d.getModalidadCompensacion(), dinero(entrada.importeDevuelto()), d.getEstado()});
        }
        JTable tabla = new JTable(listado);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setPreferredSize(new java.awt.Dimension(760, 250));
        AccionHistorial accion = dialogos.elegirHistorial(scroll, tabla);
        if (conciliada) {
            historial.forEach(e -> porVerificar.remove(e.devolucion().getIdVenta(), e.devolucion().getIdDevolucion()));
            vaciarResultados();
        }
        if (accion != AccionHistorial.CERRAR && tabla.getSelectedRow() >= 0) {
            EntradaHistorial elegida = historial.get(tabla.convertRowIndexToModel(tabla.getSelectedRow()));
            if (accion == AccionHistorial.PDF) {
                ejecutar(() -> negocio.consultarComprobante(elegida.devolucion().getIdDevolucion()),
                        datos -> guardarComprobante(datos, () -> {}),
                        error -> mostrarError(error, "No se pudo consultar el comprobante de la devolución."));
            } else {
                ejecutar(() -> detalleHistorial(elegida), detalle -> dialogos.mostrar(detalle, JOptionPane.INFORMATION_MESSAGE),
                        error -> mostrarError(error, "No se pudo consultar el detalle de la devolución."));
            }
        }
    }

    private String detalleHistorial(EntradaHistorial entrada) throws Exception {
        Devolucion d = entrada.devolucion();
        NumberFormat formato = NumberFormat.getCurrencyInstance(AR);
        Map<Integer, RenglonDisponible> porDetalle = new HashMap<>();
        negocio.listarRenglones(d.getIdVenta()).forEach(r -> porDetalle.put(r.venta().idDetalleVenta(), r));
        StringBuilder detalle = new StringBuilder(d.getNumeroComprobante())
                .append(" · Boleta ").append(entrada.numVenta())
                .append("\nMotivo: ").append(texto(d.getMotivo()))
                .append("\nReposición de stock: ").append(d.isReponeStock() ? "Sí" : "No").append("\n");
        for (DetalleDevolucion renglon : negocio.listarDetalles(d.getIdDevolucion())) {
            RenglonDisponible producto = porDetalle.get(renglon.getIdDetalleVenta());
            String descripcion = producto == null ? "Renglón " + renglon.getIdDetalleVenta()
                    : producto.venta().codigo() + " — " + producto.venta().descripcion();
            detalle.append("\n").append(descripcion).append(" × ").append(renglon.getCantidad())
                    .append(" · ").append(formato.format(renglon.getImporteDevuelto()));
        }
        return detalle.toString();
    }

    private boolean autorizado() {
        if (usuario == null || usuario.getId() <= 0 || usuario.getIdRol() == null
                || !"Activo".equalsIgnoreCase(usuario.getEstado())) {
            return false;
        }
        String rol = usuario.getIdRol().getNomRol();
        return "Cajero".equalsIgnoreCase(rol) || "Gerente".equalsIgnoreCase(rol);
    }

    private void actualizarControles() {
        boolean libre = !ocupado && !confirmando;
        boolean elegible = libre && autorizado() && venta != null && !porVerificar.containsKey(venta.idVenta());
        vista.boleta().setEnabled(libre);
        vista.buscar().setEnabled(libre);
        vista.limpiar().setEnabled(libre);
        vista.tabla().setEnabled(libre);
        vista.motivo().setEnabled(elegible);
        vista.historial().setEnabled(libre && autorizado());
        vista.cantidad().setEnabled(!confirmando && filaEditable() != null);
        boolean importePositivo = elegible && estimacion != null && estimacion.total().signum() > 0;
        vista.vale().setEnabled(importePositivo);
        vista.dinero().setEnabled(importePositivo);
    }

    private <T> void ejecutar(Callable<T> tarea, Consumer<T> exito, Consumer<Throwable> error) {
        ocupado = true;
        actualizarControles();
        new SwingWorker<T, Void>() {
            @Override protected T doInBackground() throws Exception {
                return tarea.call();
            }

            @Override protected void done() {
                ocupado = false;
                actualizarControles();
                try {
                    exito.accept(get());
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    error.accept(ex);
                } catch (ExecutionException ex) {
                    error.accept(ex.getCause());
                }
            }
        }.execute();
    }

    private void mostrarError(Throwable error, String mensaje) {
        if (error instanceof IllegalArgumentException || error instanceof SecurityException) {
            advertir(error.getMessage());
        } else {
            LOG.log(Level.WARNING, mensaje, error);
            dialogos.mostrar(mensaje, JOptionPane.ERROR_MESSAGE);
        }
    }

    // ------------------------------------------------------------------ cantidad a devolver

    /** Rótulo en gris oscuro y el dato con el color del label. */
    private static String dato(String rotulo, String valor) {
        String v = valor == null ? "—" : valor.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        return "<html><span style='color:#333333; font-weight:normal'>" + rotulo + ":</span> " + v + "</html>";
    }

    /** Producto seleccionado en la tabla, si se le puede cargar una cantidad. */
    private Fila filaEditable() {
        int fila = vista.tabla().getSelectedRow();
        if (fila < 0 || venta == null || !autorizado() || porVerificar.containsKey(venta.idVenta())) {
            return null;
        }
        Fila dato = filas.get(vista.tabla().convertRowIndexToModel(fila));
        return dato.impedimento == null && dato.renglon.cantidadDisponible() > 0 ? dato : null;
    }

    /**
     * Campo "Cantidad a devolver": solo números, entre 1 y lo que queda disponible del producto
     * seleccionado (lo comprado menos lo ya devuelto). Vacío = no se devuelve ese producto.
     */
    private void configurarCantidad() {
        JTextField campo = vista.cantidad();
        ((javax.swing.text.AbstractDocument) campo.getDocument()).setDocumentFilter(new javax.swing.text.DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int offset, String texto, javax.swing.text.AttributeSet attr)
                    throws javax.swing.text.BadLocationException {
                replace(fb, offset, 0, texto, attr);
            }

            @Override
            public void replace(FilterBypass fb, int offset, int largo, String texto, javax.swing.text.AttributeSet attr)
                    throws javax.swing.text.BadLocationException {
                String actual = fb.getDocument().getText(0, fb.getDocument().getLength());
                String nuevo = actual.substring(0, offset) + (texto == null ? "" : texto) + actual.substring(offset + largo);
                if (sincronizandoCantidad || cantidadValida(nuevo)) {
                    super.replace(fb, offset, largo, texto, attr);
                } else {
                    java.awt.Toolkit.getDefaultToolkit().beep();
                }
            }

            @Override
            public void remove(FilterBypass fb, int offset, int largo) throws javax.swing.text.BadLocationException {
                replace(fb, offset, largo, "", null);
            }
        });
        campo.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { aplicarCantidad(); }
            @Override public void removeUpdate(DocumentEvent e) { aplicarCantidad(); }
            @Override public void changedUpdate(DocumentEvent e) { aplicarCantidad(); }
        });
        sincronizarCantidad();
    }

    /** Vacío, o un número entero entre 1 y lo disponible del producto seleccionado. */
    private boolean cantidadValida(String texto) {
        if (texto.isEmpty()) {
            return true;
        }
        Fila fila = filaEditable();
        if (fila == null || !texto.matches("[0-9]{1,6}") || texto.startsWith("0")) {
            return false;
        }
        int cantidad = Integer.parseInt(texto);
        return cantidad >= 1 && cantidad <= fila.renglon.cantidadDisponible();
    }

    private void aplicarCantidad() {
        if (sincronizandoCantidad) {
            return;
        }
        Fila fila = filaEditable();
        if (fila == null) {
            return;
        }
        String texto = vista.cantidad().getText();
        int nueva = texto.isEmpty() ? 0 : Integer.parseInt(texto);
        if (nueva != fila.cantidad) {
            fila.cantidad = nueva;
            int indice = filas.indexOf(fila);
            modelo.fireTableRowsUpdated(indice, indice);
            estimarSeleccion();
        }
    }

    /** Muestra en el campo la cantidad del producto seleccionado y el máximo permitido. */
    private void sincronizarCantidad() {
        JTextField campo = vista.cantidad();
        Fila fila = filaEditable();
        sincronizandoCantidad = true;
        try {
            campo.setText(fila == null || fila.cantidad == 0 ? "" : String.valueOf(fila.cantidad));
        } finally {
            sincronizandoCantidad = false;
        }
        String titulo = fila == null ? "Cantidad a devolver: "
                : "Cantidad (máx. " + fila.renglon.cantidadDisponible() + "): ";
        if (campo.getBorder() instanceof javax.swing.border.TitledBorder borde) {
            borde.setTitle(titulo);
            campo.repaint();
        }
        campo.setToolTipText(fila == null ? "Seleccioná un producto de la tabla"
                : "Entre 1 y " + fila.renglon.cantidadDisponible() + " unidades de "
                + fila.renglon.venta().descripcion());
        campo.setEnabled(!confirmando && fila != null);
    }

    private void advertir(String mensaje) {
        dialogos.mostrar(mensaje, JOptionPane.WARNING_MESSAGE);
    }

    private String dinero(BigDecimal importe) {
        return moneda.format(importe);
    }

    private static String texto(String dato) {
        return dato == null || dato.isBlank() ? "—" : dato;
    }

    private static int leerCantidad(Object valor, Fila fila) {
        String texto = String.valueOf(valor).strip();
        int cantidad;
        try {
            if (!texto.matches("[0-9]+")) {
                throw new NumberFormatException();
            }
            cantidad = Integer.parseInt(texto);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Ingresá una cantidad entera mayor o igual a cero.");
        }
        if (cantidad > fila.renglon.cantidadDisponible()) {
            throw new IllegalArgumentException("La cantidad supera las unidades disponibles.");
        }
        return cantidad;
    }

    private final class ModeloProductos extends AbstractTableModel {
        private final String[] columnas = {"Código", "Producto", "Comprado", "Devuelto", "Disponible", "A devolver", "Importe"};

        @Override public int getColumnCount() { return columnas.length; }
        @Override public int getRowCount() { return filas.size(); }
        @Override public String getColumnName(int columna) { return columnas[columna]; }

        @Override public boolean isCellEditable(int fila, int columna) {
            return false; // la cantidad se carga en "Cantidad a devolver"
        }

        @Override public Object getValueAt(int fila, int columna) {
            Fila dato = filas.get(fila);
            return switch (columna) {
                case 0 -> dato.renglon.venta().codigo();
                case 1 -> dato.renglon.venta().descripcion();
                case 2 -> dato.renglon.venta().cantidadVendida();
                case 3 -> dato.renglon.venta().cantidadDevuelta();
                case 4 -> dato.renglon.cantidadDisponible();
                case CANTIDAD -> dato.cantidad;
                case IMPORTE -> dinero(dato.importe);
                default -> throw new IndexOutOfBoundsException(columna);
            };
        }

        @Override public void setValueAt(Object valor, int fila, int columna) {
            if (isCellEditable(fila, columna)) {
                Fila dato = filas.get(fila);
                try {
                    int nueva = leerCantidad(valor, dato);
                    if (nueva != dato.cantidad) {
                        dato.cantidad = nueva;
                        estimarSeleccion();
                    }
                } catch (IllegalArgumentException ex) {
                    advertir(ex.getMessage());
                }
            }
        }
    }
}
