package Presentacion;

import com.toedter.calendar.JDateChooser;
import Modelos.Transferencia;
import Modelos.Usuario;
import Negocio.NNegocio;
import Negocio.NTransferencia;
import Utilidades.InformeTransferenciasPdf;
import Utilidades.InformeTransferenciasPdf.Resultado;
import java.awt.Component;
import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

final class ControladorTransferencias {

    record Controles(JComboBox<String> tipo, JTextField monto, JTextArea motivo, JTextField referencia,
            JButton registrar, JDateChooser desde, JDateChooser hasta, JComboBox<String> tipoFiltro,
            JButton buscar, JButton limpiar, JTable tabla, JLabel ingresos, JLabel egresos, JLabel balance,
            JButton editar, JButton cerrar, JButton emitirInforme) {}

    record Filtro(LocalDate desde, LocalDate hasta, String tipo) {}

    private static final Logger LOG = Logger.getLogger(ControladorTransferencias.class.getName());
    private static final Locale AR = Locale.forLanguageTag("es-AR");
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);
    private static final String TITULO = "Transferencias";
    private final Component ventana;
    private final Usuario usuario;
    private final Controles vista;
    private final NTransferencia negocio;
    private final DefaultTableModel modelo;
    private final NumberFormat moneda = NumberFormat.getCurrencyInstance(AR);
    private final SimpleDateFormat fechaHora = new SimpleDateFormat("dd/MM/yyyy HH:mm", AR);
    private Resultado resultadoActual;
    private boolean ocupado;

    ControladorTransferencias(Component ventana, Usuario usuario, Controles vista, NTransferencia negocio) {
        this.ventana = ventana;
        this.usuario = usuario;
        this.vista = vista;
        this.negocio = negocio;
        CampoFechaCaja.conservarTexto(vista.desde());
        CampoFechaCaja.conservarTexto(vista.hasta());
        modelo = (DefaultTableModel) vista.tabla().getModel();
        vista.tabla().setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        vista.tabla().setDefaultEditor(String.class, null);
        int[] anchos = {120, 150, 85, 125, 330, 110};
        for (int i = 0; i < anchos.length; i++) {
            vista.tabla().getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
        vista.tabla().getSelectionModel().addListSelectionListener(e -> actualizarAcciones());
        vista.registrar().addActionListener(e -> registrar());
        vista.buscar().addActionListener(e -> buscar());
        vista.limpiar().addActionListener(e -> limpiar());
        vista.editar().addActionListener(e -> editar());
        vista.cerrar().addActionListener(e -> cerrar());
        vista.emitirInforme().addActionListener(e -> emitirInforme());
        cambiarOcupado(false);
    }

    void recargar() {
        cargar(resultadoActual == null ? new Filtro(null, null, "Todos")
                : new Filtro(resultadoActual.desde(), resultadoActual.hasta(), resultadoActual.tipo()));
    }

    private void buscar() {
        if (ocupado) {
            return;
        }
        try {
            cargar(leerFiltro(CampoFechaCaja.texto(vista.desde()), CampoFechaCaja.texto(vista.hasta()),
                    (String) vista.tipoFiltro().getSelectedItem()));
        } catch (IllegalArgumentException ex) {
            advertir(ex.getMessage());
        }
    }

    private void limpiar() {
        if (ocupado) {
            return;
        }
        vista.desde().setDate(null);
        vista.hasta().setDate(null);
        vista.tipoFiltro().setSelectedItem("Todos");
        buscar();
    }

    static Filtro leerFiltro(String desde, String hasta, String tipo) {
        String inicio = desde.strip();
        String fin = hasta.strip();
        if (inicio.isEmpty() && fin.isEmpty()) {
            return new Filtro(null, null, tipo);
        }
        if (inicio.isEmpty() || fin.isEmpty()) {
            throw new IllegalArgumentException("Completá ambas fechas del rango.");
        }
        try {
            LocalDate primera = LocalDate.parse(inicio, FECHA);
            LocalDate ultima = LocalDate.parse(fin, FECHA);
            if (inicio.length() != 10 || fin.length() != 10 || primera.getYear() < 1 || ultima.getYear() < 1) {
                throw new IllegalArgumentException("Ingresá fechas válidas con formato dd/MM/yyyy.");
            }
            if (primera.isAfter(ultima)) {
                throw new IllegalArgumentException("La fecha Desde no puede ser posterior a Hasta.");
            }
            return new Filtro(primera, ultima, tipo);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Ingresá fechas válidas con formato dd/MM/yyyy.", ex);
        }
    }

    private void cargar(Filtro filtro) {
        ejecutar(() -> {
            List<Transferencia> filas;
            if (filtro.desde() != null) {
                filas = negocio.listarPorFechas(filtro.desde(), filtro.hasta(), filtro.tipo());
            } else {
                List<Transferencia> todas = negocio.listar();
                filas = "Todos".equals(filtro.tipo()) ? todas
                        : todas.stream().filter(t -> t.getTipo().equals(filtro.tipo())).toList();
            }
            return Resultado.de(filtro.desde(), filtro.hasta(), filtro.tipo(), filas);
        }, this::mostrar, "No se pudo consultar el historial de transferencias.");
    }

    private void mostrar(Resultado resultado) {
        resultadoActual = resultado;
        vista.tabla().clearSelection();
        modelo.setRowCount(0);
        for (Transferencia t : resultado.filas()) {
            modelo.addRow(new Object[]{t.getNumeroComprobante(), fechaHora.format(t.getFechaRegistro()),
                t.getTipo(), moneda.format(t.getMonto()), t.getMotivo(), t.getEstado()});
        }
        vista.ingresos().setText(moneda.format(resultado.ingresos()));
        vista.egresos().setText(moneda.format(resultado.egresos()));
        vista.balance().setText(moneda.format(resultado.neto()));
        actualizarAcciones();
    }

    private void emitirInforme() {
        Resultado resultado = resultadoActual;
        if (ocupado || !puedeEditar() || resultado == null) {
            return;
        }
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Guardar informe de transferencias");
        selector.setFileFilter(new FileNameExtensionFilter("Documento PDF", "pdf"));
        String periodo = resultado.desde() == null ? "todo-el-historial"
                : resultado.desde() + "_a_" + resultado.hasta();
        selector.setSelectedFile(new File("Informe-transferencias_" + periodo + ".pdf"));
        if (selector.showSaveDialog(ventana) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path destino = selector.getSelectedFile().toPath();
        String nombre = destino.getFileName().toString();
        Path archivo = nombre.toLowerCase(Locale.ROOT).endsWith(".pdf")
                ? destino : destino.resolveSibling(nombre + ".pdf");
        String emisor = usuario.getUsuario();
        ejecutar(() -> {
            var comercio = NNegocio.getNegocioActual();
            InformeTransferenciasPdf.guardar(archivo, resultado,
                    comercio == null ? null : comercio.getNombreNegocio(), emisor, LocalDateTime.now());
            return archivo;
        }, this::informarInformeGuardado, "No se pudo guardar el informe. Elegí un destino disponible sin sobrescribir archivos.");
    }

    private void informarInformeGuardado(Path archivo) {
        String mensaje = "Informe PDF guardado en:\n" + archivo.toAbsolutePath();
        if (JOptionPane.showOptionDialog(ventana, mensaje, TITULO, JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE, null, new String[]{"Abrir PDF", "Cerrar"}, "Cerrar") == 0) {
            ejecutar(() -> {
                abrirPdf(archivo);
                return archivo;
            }, abierto -> {}, "No se pudo abrir el PDF. El informe quedó guardado en:\n" + archivo.toAbsolutePath());
        }
    }

    static void abrirPdf(Path archivo) throws IOException {
        if (!Desktop.isDesktopSupported() || !Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
            throw new IOException("No hay un lector disponible para abrir el informe.");
        }
        Desktop.getDesktop().open(archivo.toFile());
    }

    private void registrar() {
        if (ocupado || !puedeEditar()) {
            return;
        }
        BigDecimal importe;
        try {
            importe = leerMonto(vista.monto().getText());
        } catch (IllegalArgumentException ex) {
            advertir(ex.getMessage());
            return;
        }
        String tipo = (String) vista.tipo().getSelectedItem();
        String motivo = vista.motivo().getText();
        String referencia = vista.referencia().getText();
        ejecutar(() -> negocio.registrar(usuario, tipo, importe, motivo, referencia), registrada -> {
            vista.tipo().setSelectedIndex(0);
            vista.monto().setText("");
            vista.motivo().setText("");
            vista.referencia().setText("");
            informar("Transferencia registrada. Comprobante " + registrada.getNumeroComprobante() + ".");
            recargar();
        }, "No se pudo confirmar el resultado del registro. Consultá el listado antes de reintentar.");
    }

    static BigDecimal leerMonto(String entrada) {
        String texto = entrada.strip();
        if (!texto.matches("[0-9]+(?:[.,][0-9]{1,2})?")) {
            throw new IllegalArgumentException(
                    "Ingresá un monto sin separadores de miles y con hasta dos decimales. Ejemplo: 1250,50.");
        }
        BigDecimal monto = new BigDecimal(texto.replace(',', '.'));
        if (monto.signum() <= 0 || monto.precision() - monto.scale() > 16) {
            throw new IllegalArgumentException(
                    "Ingresá un monto mayor que cero, con hasta 16 dígitos enteros y dos decimales.");
        }
        return monto;
    }

    private void editar() {
        Transferencia t = seleccionada();
        if (ocupado || !puedeEditar() || !confirmada(t)) {
            return;
        }
        JTextField monto = new JTextField(t.getMonto().toPlainString().replace('.', ','), 16);
        JTextArea motivo = new JTextArea(t.getMotivo(), 4, 25);
        motivo.setLineWrap(true);
        motivo.setWrapStyleWord(true);
        Object[] campos = {"Comprobante " + t.getNumeroComprobante(), "Monto", monto,
            "Motivo", new JScrollPane(motivo)};
        while (JOptionPane.showOptionDialog(ventana, campos, "Editar transferencia",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE, null,
                new String[]{"Guardar", "Cancelar"}, "Guardar") == JOptionPane.OK_OPTION) {
            try {
                BigDecimal importe = leerMonto(monto.getText());
                String descripcion = motivo.getText();
                ejecutar(() -> {
                    negocio.modificar(usuario, t.getIdTransferencia(), importe, descripcion);
                    return null;
                }, ignorado -> {
                    informar("Transferencia modificada.");
                    recargar();
                }, "No se pudo modificar la transferencia.");
                return;
            } catch (IllegalArgumentException ex) {
                advertir(ex.getMessage());
            }
        }
    }

    private void cerrar() {
        Transferencia t = seleccionada();
        if (ocupado || !esRol("Gerente") || !confirmada(t)) {
            return;
        }
        if (JOptionPane.showConfirmDialog(ventana, "¿Cerrar definitivamente " + t.getNumeroComprobante()
                + "? Una vez cerrada no se podrá modificar.", "Cerrar transferencia",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) {
            return;
        }
        ejecutar(() -> {
            negocio.cerrar(usuario, t.getIdTransferencia());
            return null;
        }, ignorado -> {
            informar("Transferencia cerrada.");
            recargar();
        }, "No se pudo cerrar la transferencia.");
    }

    private Transferencia seleccionada() {
        int vistaSeleccionada = vista.tabla().getSelectedRow();
        if (vistaSeleccionada < 0) {
            return null;
        }
        int indice = vista.tabla().convertRowIndexToModel(vistaSeleccionada);
        return resultadoActual != null && indice < resultadoActual.filas().size()
                ? resultadoActual.filas().get(indice) : null;
    }

    private static boolean confirmada(Transferencia transferencia) {
        return transferencia != null && "Confirmada".equals(transferencia.getEstado());
    }

    private boolean esRol(String rol) {
        if (usuario == null || usuario.getId() <= 0 || usuario.getIdRol() == null) {
            return false;
        }
        String nombre = usuario.getIdRol().getNomRol();
        return nombre != null && rol.equalsIgnoreCase(nombre.strip());
    }

    private boolean puedeEditar() {
        return esRol("Cajero") || esRol("Gerente");
    }

    private void actualizarAcciones() {
        boolean editable = !ocupado && confirmada(seleccionada());
        vista.editar().setEnabled(editable && puedeEditar());
        vista.cerrar().setEnabled(editable && esRol("Gerente"));
        vista.emitirInforme().setEnabled(!ocupado && puedeEditar() && resultadoActual != null);
    }

    private void cambiarOcupado(boolean valor) {
        ocupado = valor;
        boolean formulario = !valor && puedeEditar();
        for (Component campo : new Component[]{vista.tipo(), vista.monto(), vista.motivo(),
                vista.referencia(), vista.registrar()}) {
            campo.setEnabled(formulario);
        }
        for (Component campo : new Component[]{vista.desde(), vista.hasta(), vista.tipoFiltro(),
                vista.buscar(), vista.limpiar(), vista.tabla()}) {
            campo.setEnabled(!valor);
        }
        actualizarAcciones();
    }

    private <T> void ejecutar(Callable<T> operacion, Consumer<T> exito, String error) {
        if (ocupado) {
            return;
        }
        cambiarOcupado(true);
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return operacion.call();
            }

            @Override
            protected void done() {
                T resultado;
                try {
                    resultado = get();
                } catch (ExecutionException ex) {
                    Throwable causa = ex.getCause();
                    if (causa instanceof IllegalArgumentException || causa instanceof IllegalStateException
                            || causa instanceof SecurityException) {
                        advertir(causa.getMessage());
                    } else {
                        LOG.log(Level.WARNING, error, causa);
                        advertir(error);
                    }
                    return;
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    advertir(error);
                    return;
                } finally {
                    cambiarOcupado(false);
                }
                exito.accept(resultado);
            }
        }.execute();
    }

    private void informar(String mensaje) {
        JOptionPane.showMessageDialog(ventana, mensaje, TITULO, JOptionPane.INFORMATION_MESSAGE);
    }

    private void advertir(String mensaje) {
        JOptionPane.showMessageDialog(ventana, mensaje, TITULO, JOptionPane.WARNING_MESSAGE);
    }
}
