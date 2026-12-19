package Presentacion;

import Modelos.Producto;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.TableRowSorter;

final class SelectorProductos extends JDialog {

    private final List<Producto> productos;
    private final Set<Integer> marcados = new LinkedHashSet<>();
    private final JTextField buscar = UIOfertas.campo();
    private final JLabel contador = UIOfertas.ayuda(" ");
    private final javax.swing.JComboBox<String> marcar = new javax.swing.JComboBox<>();
    private final Modelo modelo;
    private final JTable tabla;
    private final TableRowSorter<Modelo> orden;
    private boolean aceptado;

    private SelectorProductos(Component padre, String titulo, List<Producto> productos, Set<Integer> iniciales) {
        super(SwingUtilities.getWindowAncestor(padre), titulo, Dialog.ModalityType.APPLICATION_MODAL);
        this.productos = productos;
        marcados.addAll(iniciales);
        modelo = new Modelo();
        tabla = new JTable(modelo);
        orden = new TableRowSorter<>(modelo);

        UIOfertas.estilizar(tabla);
        tabla.setRowSorter(orden);
        tabla.getColumnModel().getColumn(0).setMaxWidth(46);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(80);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(320);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(140);
        tabla.getColumnModel().getColumn(4).setPreferredWidth(110);
        tabla.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int fila = tabla.rowAtPoint(e.getPoint());
                if (fila >= 0 && tabla.columnAtPoint(e.getPoint()) != 0) {
                    int m = tabla.convertRowIndexToModel(fila);
                    modelo.setValueAt(!(Boolean) modelo.getValueAt(m, 0), m, 0);
                }
            }
        });

        buscar.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                filtrar();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filtrar();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
            }
        });

        JButton aceptar = UIOfertas.boton("Aceptar", UIOfertas.VERDE);
        JButton cancelar = UIOfertas.botonSecundario("Cancelar");
        JButton ninguno = UIOfertas.botonSecundario("Desmarcar todos");
        aceptar.addActionListener(e -> {
            aceptado = true;
            dispose();
        });
        cancelar.addActionListener(e -> dispose());
        ninguno.addActionListener(e -> {
            marcados.clear();
            modelo.fireTableDataChanged();
            actualizarContador();
        });

        marcar.setFont(UIOfertas.NORMAL);
        marcar.setPreferredSize(new Dimension(220, 30));
        marcar.addItem("Elegí un rubro…");
        marcar.addItem("Todos");
        java.util.Set<String> rubros = new java.util.TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (Producto p : productos) {
            if (p.getIdRubroProducto() != null && p.getIdRubroProducto().getDescripcion() != null) {
                rubros.add(p.getIdRubroProducto().getDescripcion());
            }
        }
        rubros.forEach(marcar::addItem);
        marcar.addActionListener(e -> marcarRubro());

        JPanel filaMarcar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filaMarcar.setOpaque(false);
        filaMarcar.add(UIOfertas.etiqueta("Marcar:"));
        filaMarcar.add(marcar);
        JPanel arriba = new JPanel(new BorderLayout(8, 6));
        arriba.setOpaque(false);
        arriba.add(UIOfertas.etiqueta("Buscar por código, descripción o rubro"), BorderLayout.NORTH);
        arriba.add(buscar, BorderLayout.CENTER);
        arriba.add(filaMarcar, BorderLayout.SOUTH);

        JPanel abajo = new JPanel(new BorderLayout());
        abajo.setOpaque(false);
        abajo.add(contador, BorderLayout.WEST);
        abajo.add(UIOfertas.fila(FlowLayout.RIGHT, ninguno, cancelar, aceptar), BorderLayout.EAST);

        JPanel contenido = new JPanel(new BorderLayout(0, 10));
        contenido.setBackground(Color.WHITE);
        contenido.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        contenido.add(arriba, BorderLayout.NORTH);
        JScrollPane sp = new JScrollPane(tabla);
        sp.setBorder(BorderFactory.createLineBorder(UIOfertas.BORDE));
        contenido.add(sp, BorderLayout.CENTER);
        contenido.add(abajo, BorderLayout.SOUTH);
        setContentPane(contenido);
        getRootPane().setDefaultButton(aceptar);
        setSize(new Dimension(760, 560));
        setLocationRelativeTo(padre);
        actualizarContador();
    }

    static List<Producto> elegir(Component padre, String titulo, List<Producto> productos, List<Producto> actuales) {
        Set<Integer> iniciales = new LinkedHashSet<>();
        actuales.forEach(p -> iniciales.add(p.getIdProducto()));
        SelectorProductos s = new SelectorProductos(padre, titulo, productos, iniciales);
        s.setVisible(true);
        if (!s.aceptado) {
            return null;
        }
        List<Producto> elegidos = new ArrayList<>();
        for (Producto p : productos) {
            if (s.marcados.contains(p.getIdProducto())) {
                elegidos.add(p);
            }
        }
        for (Producto p : actuales) {
            if (s.marcados.contains(p.getIdProducto()) && elegidos.stream().noneMatch(x -> x.getIdProducto() == p.getIdProducto())) {
                elegidos.add(p);
            }
        }
        return elegidos;
    }

    private void filtrar() {
        String texto = buscar.getText();
        orden.setRowFilter(texto.isBlank() ? null : new RowFilter<Modelo, Integer>() {
            @Override
            public boolean include(Entry<? extends Modelo, ? extends Integer> e) {
                Producto p = productos.get(e.getIdentifier());
                return Utilidades.Busqueda.coincide(texto, p.getCodigo(), p.getDescripcion(), rubro(p));
            }
        });
    }

    private void marcarRubro() {
        int indice = marcar.getSelectedIndex();
        if (indice <= 0) {
            return;
        }
        String rubro = (String) marcar.getSelectedItem();
        for (Producto p : productos) {
            if (indice == 1 || (p.getIdRubroProducto() != null && rubro.equalsIgnoreCase(p.getIdRubroProducto().getDescripcion()))) {
                marcados.add(p.getIdProducto());
            }
        }
        modelo.fireTableDataChanged();
        actualizarContador();
        javax.swing.SwingUtilities.invokeLater(() -> marcar.setSelectedIndex(0));
    }

    private static String rubro(Producto p) {
        return p.getIdRubroProducto() == null || p.getIdRubroProducto().getDescripcion() == null ? ""
                : p.getIdRubroProducto().getDescripcion();
    }

    private void actualizarContador() {
        contador.setText(marcados.isEmpty() ? "Ningún producto marcado"
                : marcados.size() == 1 ? "1 producto marcado" : marcados.size() + " productos marcados");
    }

    private final class Modelo extends AbstractTableModel {

        private final String[] columnas = {"", "Código", "Descripción", "Rubro", "Precio"};

        @Override
        public int getRowCount() {
            return productos.size();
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
        public Class<?> getColumnClass(int c) {
            return c == 0 ? Boolean.class : String.class;
        }

        @Override
        public boolean isCellEditable(int f, int c) {
            return c == 0;
        }

        @Override
        public Object getValueAt(int f, int c) {
            Producto p = productos.get(f);
            return switch (c) {
                case 0 -> marcados.contains(p.getIdProducto());
                case 1 -> String.valueOf(p.getCodigo());
                case 2 -> p.getDescripcion();
                case 3 -> rubro(p);
                default -> UIOfertas.pesos(p.getPrecioUnitario());
            };
        }

        @Override
        public void setValueAt(Object v, int f, int c) {
            if (c != 0) {
                return;
            }
            int id = productos.get(f).getIdProducto();
            if (Boolean.TRUE.equals(v)) {
                marcados.add(id);
            } else {
                marcados.remove(id);
            }
            fireTableRowsUpdated(f, f);
            actualizarContador();
        }
    }
}
