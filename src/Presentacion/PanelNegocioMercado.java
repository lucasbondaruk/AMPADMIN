package Presentacion;

import Modelos.InformeIA.AnalisisIA;
import Modelos.InformeIA.Hallazgo;
import Modelos.InformeIA.Recomendacion;
import Negocio.NMercado;
import Negocio.NNegocioMercado;
import Negocio.NNegocioMercado.Comparacion;
import Negocio.NNegocioMercado.Estado;
import Negocio.NNegocioMercado.FilaMercado;
import Negocio.NNegocioMercado.FilaPropia;
import Negocio.NNegocioMercado.Indicadores;
import Negocio.NNegocioMercado.PrecioComparado;
import Negocio.NNegocioMercado.ProductoNegocio;
import Utilidades.FormatoAR;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Supplier;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JEditorPane;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingWorker;
import javax.swing.border.Border;

/**
 * Pestaña "Mi negocio y el mercado" de Informes: compara lo que busca la gente en MercadoLibre
 * con lo que vende y tiene el negocio, y la IA lo explica y recomienda qué hacer.
 *
 * El encabezado está en PanelNegocioMercado.form (editable en el diseñador). El contenido
 * (tarjetas, listas y chips de estado) se arma por código porque depende de los datos.
 * Las tarjetas son interactivas: los indicadores filtran la lista del mercado y las
 * recomendaciones, búsquedas y productos abren su detalle al tocarlos.
 */
public class PanelNegocioMercado extends javax.swing.JPanel {

    // Paleta (la del resto de AMPADMIN)
    private static final Color NAVY = new Color(20, 52, 83);
    private static final Color FONDO = new Color(238, 241, 245);
    private static final Color TEXTO = new Color(43, 43, 43);
    private static final Color GRIS = new Color(107, 114, 128);
    private static final Color LINEA = new Color(221, 227, 234);
    private static final Color HOVER = new Color(244, 248, 252);
    private static final Color VERDE = new Color(30, 123, 60);
    private static final Color VERDE_CLARO = new Color(232, 245, 236);
    private static final Color AMBAR = new Color(154, 97, 0);
    private static final Color AMBAR_CLARO = new Color(255, 244, 224);
    private static final Color ROJO = new Color(179, 38, 30);
    private static final Color ROJO_CLARO = new Color(253, 236, 234);
    private static final Color AZUL = new Color(31, 78, 121);
    private static final Color AZUL_CLARO = new Color(234, 241, 248);
    private static final Color GRIS_CLARO = new Color(238, 241, 245);
    /** Celeste más usado en AMPADMIN (textos de Administración); acompaña al azul para no cargar todo de azul. */
    private static final Color CELESTE = new Color(0, 102, 153);
    private static final Color CELESTE_CLARO = new Color(228, 242, 248);
    private static final String FUENTE = "Segoe UI";
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final int FILAS_MERCADO = 15;

    private final Supplier<NNegocioMercado> negocio;
    private boolean ocupado;
    /** Motor de IA usado en el último análisis (por ejemplo "Ollama local (llama3.1)"). */
    private volatile String motorIA;
    /** Barra de avance de la IA (una por análisis, sobrevive a los filtros). */
    private BarraIA barraIA;
    private Comparacion comparacion;
    /** Filtro de la lista del mercado (null = todas). */
    private Estado filtro;
    private boolean verTodas;
    private final List<Tarjeta> tarjetasIndicadores = new ArrayList<>();

    public PanelNegocioMercado() {
        this(NNegocioMercado::new);
    }

    /** Para pruebas: permite usar datos e IA simulados. */
    PanelNegocioMercado(Supplier<NNegocioMercado> negocio) {
        this.negocio = negocio;
        initComponents();
        configurar();
    }

    private void configurar() {
        scrollNM.setViewportView(new Ajustado(panelContenidoNM));
        scrollNM.getVerticalScrollBar().setUnitIncrement(18);
        scrollNM.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        btnAnalizarNM.addActionListener(e -> analizar());
        btnAnalizarNM.setEnabled(false);
        // La IA empieza apenas se abre Informes y estadísticas: cuando se llega a la pestaña ya está avanzada
        analizar();
    }

    // ------------------------------------------------------------------ carga

    /** Calcula la comparación (rápido) y después la IA la redacta (puede tardar). */
    private void analizar() {
        if (ocupado) {
            return;
        }
        ocupado = true;
        btnAnalizarNM.setEnabled(false);
        lblEstadoNM.setText("Comparando tu negocio con el mercado...");
        if (barraIA != null) {
            barraIA.detener();
        }
        barraIA = new BarraIA();
        if (comparacion == null) {
            mensaje("Comparando tu negocio con el mercado...");
        } else {
            mostrar(true);
        }
        new SwingWorker<Comparacion, Object>() {
            @Override
            protected Comparacion doInBackground() throws Exception {
                NNegocioMercado n = negocio.get();
                motorIA = n.iaDisponible() ? n.descripcionIA() : null;
                Comparacion base = n.generar();
                publish(base);
                return n.conIA(base, this::publish);
            }

            @Override
            protected void process(List<Object> avisos) {
                for (Object o : avisos) {
                    if (o instanceof Comparacion c) {
                        comparacion = c;
                        barraIA.etapa(null);
                        mostrar(true);
                    } else if (o instanceof NNegocioMercado.EtapaIA e) {
                        barraIA.etapa(e);
                    }
                }
            }

            @Override
            protected void done() {
                ocupado = false;
                btnAnalizarNM.setEnabled(true);
                try {
                    Comparacion lista = get();
                    // La barra termina de llenarse (verde) y recién ahí aparece el análisis
                    barraIA.completar(() -> {
                        comparacion = lista;
                        mostrar(false);
                        if (lista.avisoIA() == null) {
                            notificar("El análisis de la IA está listo", VERDE);
                        } else {
                            notificar("No se pudo usar la IA: se muestra el análisis automático", AMBAR);
                        }
                    });
                } catch (java.util.concurrent.ExecutionException ex) {
                    barraIA.detener();
                    String motivo = ex.getCause() instanceof NMercado.Aviso a ? a.getMessage()
                            : "No se pudo armar la comparación con el mercado.";
                    java.util.logging.Logger.getLogger(PanelNegocioMercado.class.getName())
                            .log(java.util.logging.Level.WARNING, "Mi negocio y el mercado", ex.getCause());
                    lblEstadoNM.setText("No disponible por el momento.");
                    mensaje(motivo);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                }
            }
        }.execute();
    }

    private void mostrar(boolean iaTrabajando) {
        Comparacion c = comparacion;
        String fuente = c.analisis() == null ? "" : c.analisis().fuente();
        lblEstadoNM.setText("Mercado del " + c.fechaMercado().format(FECHA) + "   ·   tus ventas del "
                + c.desde().format(FECHA) + " al " + c.hasta().format(FECHA)
                + (iaTrabajando ? "   ·   la IA está analizando..." : "   ·   " + fuente));

        panelContenidoNM.removeAll();
        tarjetasIndicadores.clear();
        if (c.avisoIA() != null && !iaTrabajando) {
            agregar(aviso(c.avisoIA()));
        }
        agregar(indicadores(c.indicadores()));
        agregar(seccion("Lo que busca el mercado y lo que vendés vos", true));
        agregar(listas(c));
        agregar(seccion("Análisis de la IA"));
        agregar(iaTrabajando ? tarjetaProgreso() : tarjetaAnalisis(c.analisis()));
        agregar(seccion("Qué hacer"));
        agregar(iaTrabajando ? textoVacio("Las recomendaciones aparecen cuando la IA termina.")
                : recomendaciones(c));
        agregar(seccion("Precios frente a los más vendidos de MercadoLibre"));
        agregar(precios(c));
        JLabel pie = etiqueta("Búsquedas en tendencia de la última semana en MercadoLibre. Las coincidencias con tus "
                + "productos son aproximadas (se comparan las palabras de la descripción).", 13, Font.PLAIN, GRIS);
        pie.setBorder(BorderFactory.createEmptyBorder(14, 2, 0, 0));
        agregar(pie);
        panelContenidoNM.revalidate();
        panelContenidoNM.repaint();
    }

    /** Último aviso mostrado (para pruebas). */
    private String ultimaNotificacion;

    /**
     * Aviso flotante abajo a la derecha de la ventana durante unos segundos. Al tocarlo lleva
     * al análisis de la IA.
     */
    private void notificar(String texto, Color color) {
        ultimaNotificacion = texto;
        java.awt.Window ventana = javax.swing.SwingUtilities.getWindowAncestor(this);
        if (ventana == null || !ventana.isShowing()) {
            return;
        }
        javax.swing.JWindow aviso = new javax.swing.JWindow(ventana);
        JPanel p = new JPanel(new BorderLayout(10, 0));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINEA),
                        BorderFactory.createMatteBorder(0, 5, 0, 0, color)),
                BorderFactory.createEmptyBorder(12, 14, 12, 16)));
        JLabel icono = etiqueta(color == VERDE ? "✓" : "!", 20, Font.BOLD, color);
        if (color == VERDE && motorIA != null && motorIA.toLowerCase().contains("ollama")) {
            icono.setText(null);
            icono.setIcon(iconoOllama(32));
        }
        p.add(icono, BorderLayout.WEST);
        JPanel textos = vertical();
        textos.add(etiqueta(texto, 15, Font.BOLD, TEXTO));
        textos.add(etiqueta("Mi negocio y el mercado · tocá para verlo", 13, Font.PLAIN, GRIS));
        p.add(textos, BorderLayout.CENTER);
        aviso.setContentPane(p);
        aviso.pack();
        java.awt.Rectangle r = ventana.getBounds();
        aviso.setLocation(r.x + r.width - aviso.getWidth() - 24, r.y + r.height - aviso.getHeight() - 24);
        javax.swing.Timer cierre = new javax.swing.Timer(5000, e -> aviso.dispose());
        cierre.setRepeats(false);
        escuchar(p, new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                aviso.dispose();
                irAlAnalisis();
            }
        });
        aviso.setVisible(true);
        cierre.start();
    }

    /** Muestra la pestaña (si estaba en otra) y desplaza hasta la sección "Análisis de la IA". */
    private void irAlAnalisis() {
        if (javax.swing.SwingUtilities.getAncestorOfClass(javax.swing.JTabbedPane.class, this)
                instanceof javax.swing.JTabbedPane tabs) {
            tabs.setSelectedComponent(this);
        }
        for (Component c : panelContenidoNM.getComponents()) {
            if (c instanceof JPanel p && p.getComponentCount() == 1 && p.getComponent(0) instanceof JLabel l
                    && "Análisis de la IA".equals(l.getText())) {
                panelContenidoNM.scrollRectToVisible(p.getBounds());
                return;
            }
        }
    }

    private void mensaje(String texto) {
        panelContenidoNM.removeAll();
        JPanel caja = tarjetaBase(CELESTE);
        caja.add(areaTexto(texto, 16, Font.PLAIN, TEXTO), BorderLayout.CENTER);
        agregar(caja);
        panelContenidoNM.revalidate();
        panelContenidoNM.repaint();
    }

    // ------------------------------------------------------------------ indicadores (filtran la lista)

    private JComponent indicadores(Indicadores i) {
        JPanel fila = new JPanel(new GridLayout(1, 5, 12, 0));
        fila.setOpaque(false);
        double cob = i.coberturaPct();
        Color cCob = cob >= 60 ? VERDE : cob >= 35 ? AMBAR : ROJO;
        fila.add(indicador("Demanda cubierta", FormatoAR.pct(cob), i.cubiertas() + " de " + i.busquedas()
                + " búsquedas", cCob, null));
        fila.add(indicador("Lo vendés bien", String.valueOf(i.vendesBien()), "buscado y entre tus más vendidos",
                VERDE, Estado.VENDES_BIEN));
        fila.add(indicador("Stock bajo", String.valueOf(i.stockBajo()), "buscado y con poco stock",
                i.stockBajo() > 0 ? ROJO : VERDE, Estado.STOCK_BAJO));
        fila.add(indicador("Se vende poco", String.valueOf(i.sePocoVende()), "buscado, lo tenés y no sale",
                i.sePocoVende() > 0 ? AMBAR : VERDE, Estado.SE_VENDE_POCO));
        fila.add(indicador("No lo tenés", String.valueOf(i.sinCatalogo()), "buscado y sin producto parecido",
                i.sinCatalogo() > 0 ? CELESTE : VERDE, Estado.NO_LO_TENES));
        return fila;
    }

    private Tarjeta indicador(String titulo, String valor, String sub, Color color, Estado filtroDe) {
        Tarjeta t = new Tarjeta(color);
        JPanel cuerpo = vertical();
        cuerpo.add(etiqueta(titulo.toUpperCase(), 13, Font.BOLD, GRIS));
        cuerpo.add(etiqueta(valor, 30, Font.BOLD, color));
        cuerpo.add(areaTexto(sub, 14, Font.PLAIN, GRIS));
        t.add(cuerpo, BorderLayout.CENTER);
        t.setToolTipText(filtroDe == null ? "Ver todas las búsquedas" : "Ver solo: " + filtroDe.texto);
        t.alTocar(() -> {
            filtro = filtro == filtroDe ? null : filtroDe;
            verTodas = false;
            mostrar(false);
        });
        t.seleccionada(filtroDe != null && filtro == filtroDe);
        tarjetasIndicadores.add(t);
        return t;
    }

    // ------------------------------------------------------------------ análisis de la IA

    /** Tarjeta vacía con una línea de texto gris (mientras la IA trabaja). */
    private static JComponent textoVacio(String texto) {
        JPanel caja = tarjetaBase(CELESTE);
        caja.setBackground(new Color(250, 251, 253));
        JPanel cuerpo = vertical();
        cuerpo.add(etiqueta(texto, 15, Font.PLAIN, GRIS));
        cuerpo.add(espacio(24));
        caja.add(cuerpo, BorderLayout.CENTER);
        return caja;
    }

    /** Tarjeta del análisis mientras la IA trabaja: solo la barra de avance. */
    private JComponent tarjetaProgreso() {
        JPanel caja = tarjetaBase(CELESTE);
        caja.setBackground(new Color(250, 251, 253));
        JPanel cuerpo = vertical();
        cuerpo.add(espacio(6));
        cuerpo.add(barraIA);
        cuerpo.add(espacio(18));
        caja.add(cuerpo, BorderLayout.CENTER);
        return caja;
    }

    private JComponent tarjetaAnalisis(AnalisisIA a) {
        JPanel caja = tarjetaBase(CELESTE);
        JPanel cuerpo = vertical();
        JPanel cabecera = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        cabecera.setOpaque(false);
        boolean conIA = !a.fuente().startsWith("Automático");
        boolean corregida = a.fuente().contains("correcciones");
        cabecera.add(chip(a.fuente().toUpperCase(), conIA ? (corregida ? AMBAR : VERDE) : GRIS,
                conIA ? (corregida ? AMBAR_CLARO : VERDE_CLARO) : GRIS_CLARO));
        if (conIA && motorIA != null) {
            // Con qué IA se verificó (con el ícono de Ollama cuando corresponde)
            JLabel motor = etiqueta("Verificado con " + motorIA, 13, Font.PLAIN, GRIS);
            if (motorIA.toLowerCase().contains("ollama")) {
                motor.setIcon(iconoOllama(22));
                motor.setIconTextGap(6);
            }
            motor.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
            cabecera.add(motor);
        }
        cuerpo.add(cabecera);
        cuerpo.add(espacio(8));
        cuerpo.add(areaTexto(a.resumen(), 17, Font.PLAIN, TEXTO));
        for (String alerta : a.alertas()) {
            cuerpo.add(espacio(10));
            JPanel al = new JPanel(new BorderLayout());
            al.setBackground(ROJO_CLARO);
            al.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 4, 0, 0, ROJO),
                    BorderFactory.createEmptyBorder(8, 12, 8, 12)));
            al.add(areaTexto("Alerta: " + alerta, 15, Font.PLAIN, ROJO), BorderLayout.CENTER);
            cuerpo.add(al);
        }
        if (!a.interpretacion().isEmpty()) {
            cuerpo.add(espacio(12));
            cuerpo.add(etiqueta("LECTURA DE LOS NÚMEROS", 13, Font.BOLD, CELESTE));
            for (String x : a.interpretacion()) {
                cuerpo.add(espacio(4));
                cuerpo.add(areaTexto("•  " + x, 15, Font.PLAIN, TEXTO));
            }
        }
        if (a.comentarioPronostico() != null && !a.comentarioPronostico().isBlank()) {
            cuerpo.add(espacio(12));
            cuerpo.add(areaTexto(a.comentarioPronostico(), 15, Font.ITALIC, CELESTE));
        }
        caja.add(cuerpo, BorderLayout.CENTER);
        return caja;
    }

    // ------------------------------------------------------------------ recomendaciones

    private JComponent recomendaciones(Comparacion c) {
        List<Recomendacion> recs = new ArrayList<>(c.analisis().recomendaciones());
        recs.sort(Comparator.comparingInt(r -> orden(r.prioridad())));
        JPanel grilla = new JPanel(new GridLayout(0, 3, 12, 12));
        grilla.setOpaque(false);
        for (Recomendacion r : recs) {
            Color[] col = colorPrioridad(r.prioridad());
            Tarjeta t = new Tarjeta(col[0]);
            JPanel cuerpo = vertical();
            JPanel cab = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            cab.setOpaque(false);
            cab.add(chip("PRIORIDAD " + r.prioridad().toUpperCase(), col[0], col[1]));
            cuerpo.add(cab);
            cuerpo.add(espacio(8));
            cuerpo.add(areaTexto(r.titulo(), 17, Font.BOLD, TEXTO));
            cuerpo.add(espacio(4));
            cuerpo.add(areaTexto(recortar(r.detalle(), 120), 14, Font.PLAIN, GRIS));
            cuerpo.add(espacio(8));
            cuerpo.add(etiqueta("Ver detalle  ›", 14, Font.BOLD, CELESTE));
            t.add(cuerpo, BorderLayout.CENTER);
            t.alTocar(() -> detalleRecomendacion(r));
            grilla.add(t);
        }
        // completar la fila para que las tarjetas no se estiren
        while (grilla.getComponentCount() % 3 != 0) {
            JPanel vacio = new JPanel();
            vacio.setOpaque(false);
            grilla.add(vacio);
        }
        return grilla;
    }

    private void detalleRecomendacion(Recomendacion r) {
        Color[] col = colorPrioridad(r.prioridad());
        StringBuilder h = new StringBuilder(cabeceraHtml())
                .append(chipHtml("PRIORIDAD " + r.prioridad().toUpperCase(), col[0], col[1]))
                .append("<div class='t'>").append(esc(r.titulo())).append("</div>")
                .append("<div class='et'>QUÉ HACER</div><div>").append(esc(r.detalle())).append("</div>")
                .append("<div class='et'>EN QUÉ SE BASA</div>");
        boolean alguno = false;
        for (String id : r.basadoEn()) {
            Hallazgo x = comparacion.hallazgos().stream().filter(hh -> hh.id().equals(id)).findFirst().orElse(null);
            if (x != null) {
                alguno = true;
                h.append("<div class='dato'>").append(esc(x.texto())).append("</div>");
            }
        }
        if (!alguno) {
            h.append("<div>Sin datos asociados.</div>");
        }
        dialogo("Recomendación", h.append("</td></tr></table></body></html>").toString(), null);
    }

    // ------------------------------------------------------------------ listas comparadas

    private JComponent listas(Comparacion c) {
        JPanel dos = new JPanel(new GridLayout(1, 2, 12, 0));
        dos.setOpaque(false);

        // Mercado (filtrable)
        JPanel mercado = tarjetaBase(CELESTE);
        JPanel cuerpo = vertical();
        JPanel cab = new JPanel(new BorderLayout());
        cab.setOpaque(false);
        cab.add(etiqueta("Lo que busca el mercado", 18, Font.BOLD, CELESTE), BorderLayout.WEST);
        List<FilaMercado> filas = c.mercado().stream().filter(f -> filtro == null || f.estado() == filtro).toList();
        String filtroTexto = filtro == null ? "Todas (" + filas.size() + ")" : filtro.texto + " (" + filas.size() + ")";
        JLabel lblFiltro = etiqueta(filtroTexto + (filtro == null ? "" : "   ✕"), 14, Font.BOLD,
                filtro == null ? GRIS : colorEstado(filtro)[0]);
        if (filtro != null) {
            lblFiltro.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            lblFiltro.setToolTipText("Quitar el filtro");
            lblFiltro.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    filtro = null;
                    mostrar(false);
                }
            });
        }
        cab.add(lblFiltro, BorderLayout.EAST);
        cuerpo.add(cab);
        cuerpo.add(espacio(8));
        int limite = verTodas ? filas.size() : Math.min(FILAS_MERCADO, filas.size());
        for (int i = 0; i < limite; i++) {
            cuerpo.add(filaMercado(filas.get(i)));
        }
        if (filas.isEmpty()) {
            cuerpo.add(areaTexto("No hay búsquedas en esta situación.", 15, Font.PLAIN, GRIS));
        }
        if (filas.size() > limite) {
            JLabel mas = etiqueta("Ver las " + filas.size() + " búsquedas  ›", 14, Font.BOLD, CELESTE);
            mas.setBorder(BorderFactory.createEmptyBorder(10, 4, 0, 0));
            mas.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            mas.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    verTodas = true;
                    mostrar(false);
                }
            });
            cuerpo.add(mas);
        }
        mercado.add(cuerpo, BorderLayout.NORTH);
        dos.add(mercado);

        // Negocio
        JPanel propio = tarjetaBase(CELESTE);
        JPanel cuerpo2 = vertical();
        cuerpo2.add(etiqueta("Lo que más vendés vos (últimos " + NNegocioMercado.DIAS_VENTAS + " días)", 18,
                Font.BOLD, CELESTE));
        cuerpo2.add(espacio(8));
        for (FilaPropia f : c.propios()) {
            cuerpo2.add(filaPropia(f));
        }
        if (c.propios().isEmpty()) {
            cuerpo2.add(areaTexto("No hay ventas en el período.", 15, Font.PLAIN, GRIS));
        }
        propio.add(cuerpo2, BorderLayout.NORTH);
        dos.add(propio);
        return dos;
    }

    private JComponent filaMercado(FilaMercado f) {
        Color[] col = colorEstado(f.estado());
        String detalle;
        if (f.productos().isEmpty()) {
            detalle = f.categoria() + "  ·  sin producto parecido en tu catálogo";
        } else {
            ProductoNegocio p = f.productos().get(0);
            detalle = f.categoria() + "  ·  " + p.descripcion() + "  ·  stock " + p.stock();
        }
        Fila fila = new Fila(String.valueOf(f.posicion()), f.busqueda(), detalle, chip(f.estado().texto, col[0], col[1]));
        fila.alTocar(() -> detalleBusqueda(f));
        return fila;
    }

    private JComponent filaPropia(FilaPropia f) {
        ProductoNegocio p = f.producto();
        String detalle = FormatoAR.pesos(p.importe()) + "  ·  " + entero(p.unidades()) + " u.  ·  stock " + p.stock();
        JLabel chip = f.enTendencia() ? chip("En tendencia", VERDE, VERDE_CLARO) : chip("Fuera de tendencia", GRIS, GRIS_CLARO);
        Fila fila = new Fila(String.valueOf(p.puestoVentas()), p.descripcion(), detalle, chip);
        fila.alTocar(() -> detallePropio(f));
        return fila;
    }

    private void detalleBusqueda(FilaMercado f) {
        Color[] col = colorEstado(f.estado());
        StringBuilder h = new StringBuilder(cabeceraHtml())
                .append(chipHtml(f.estado().texto.toUpperCase(), col[0], col[1]))
                .append("<div class='t'>").append(esc(f.busqueda())).append("</div>")
                .append("<div>Puesto ").append(f.posicion()).append(" en ").append(esc(f.categoria()))
                .append(" (búsquedas en tendencia de la última semana)</div>")
                .append("<div class='et'>QUÉ SIGNIFICA</div><div>").append(esc(explicacion(f.estado()))).append("</div>")
                .append("<div class='et'>TUS PRODUCTOS PARECIDOS</div>");
        if (f.productos().isEmpty()) {
            h.append("<div>Ninguno en tu catálogo.</div>");
        }
        for (ProductoNegocio p : f.productos()) {
            h.append("<div class='dato'><b>").append(esc(p.descripcion())).append("</b> (código ").append(p.codigo())
                    .append(")<br>Stock ").append(p.stock()).append(p.stockBajo() ? " · en o debajo del mínimo" : "")
                    .append("<br>Últimos ").append(NNegocioMercado.DIAS_VENTAS).append(" días: ")
                    .append(entero(p.unidades())).append(" unidades, ").append(FormatoAR.pesos(p.importe()))
                    .append(p.puestoVentas() > 0 ? " (puesto " + p.puestoVentas() + " de tus ventas)" : "")
                    .append("</div>");
        }
        dialogo("Búsqueda en tendencia", h.append("</td></tr></table></body></html>").toString(), f.url());
    }

    private void detallePropio(FilaPropia f) {
        ProductoNegocio p = f.producto();
        StringBuilder h = new StringBuilder(cabeceraHtml())
                .append(f.enTendencia() ? chipHtml("EN TENDENCIA", VERDE, VERDE_CLARO)
                        : chipHtml("FUERA DE TENDENCIA", GRIS, GRIS_CLARO))
                .append("<div class='t'>").append(esc(p.descripcion())).append("</div>")
                .append("<div>Puesto ").append(p.puestoVentas()).append(" de tus ventas · ")
                .append(FormatoAR.pesos(p.importe())).append(" · ").append(entero(p.unidades()))
                .append(" unidades · stock ").append(p.stock()).append("</div>")
                .append("<div class='et'>EN EL MERCADO</div>");
        if (f.enTendencia()) {
            h.append("<div>Coincide con estas búsquedas en tendencia: <b>")
                    .append(esc(String.join(", ", f.busquedas()))).append("</b>. Lo que más vendés también es lo que "
                    + "la gente busca: conviene no quedarse sin stock.</div>");
        } else {
            h.append("<div>No aparece entre las búsquedas en tendencia de MercadoLibre. Es un producto fuerte "
                    + "de tu negocio: tus clientes lo buscan en tu local.</div>");
        }
        dialogo("Producto de tu negocio", h.append("</td></tr></table></body></html>").toString(), null);
    }

    // ------------------------------------------------------------------ precios

    private JComponent precios(Comparacion c) {
        JPanel caja = tarjetaBase(CELESTE);
        JPanel cuerpo = vertical();
        if (!c.indicadores().masVendidosDisponible()) {
            cuerpo.add(areaTexto("El ranking de más vendidos de MercadoLibre todavía no está disponible. "
                    + "Cuando MercadoLibre lo habilite, acá vas a ver tus precios comparados con los productos "
                    + "más vendidos de tus rubros.", 15, Font.PLAIN, GRIS));
        } else if (c.precios().isEmpty()) {
            cuerpo.add(areaTexto("MercadoLibre no tiene ranking de más vendidos para tus categorías.", 15,
                    Font.PLAIN, GRIS));
        } else {
            for (PrecioComparado p : c.precios()) {
                String detalle = (p.precioML() == null ? "Sin precio" : "MercadoLibre " + FormatoAR.pesos(p.precioML()))
                        + (p.propio() == null ? "  ·  sin producto parecido en tu catálogo"
                        : "  ·  tu " + p.propio().descripcion()
                        + (p.propio().precio() == null ? "" : " " + FormatoAR.pesos(p.propio().precio())));
                JLabel chip;
                if (p.diferenciaPct() == null) {
                    chip = chip(p.propio() == null ? "No lo tenés" : "Sin comparar", GRIS, GRIS_CLARO);
                } else if (p.diferenciaPct() > 5) {
                    chip = chip("Más caro " + signo(p.diferenciaPct()), ROJO, ROJO_CLARO);
                } else if (p.diferenciaPct() < -5) {
                    chip = chip("Más barato " + signo(p.diferenciaPct()), VERDE, VERDE_CLARO);
                } else {
                    chip = chip("Precio parecido", CELESTE, CELESTE_CLARO);
                }
                Fila fila = new Fila(String.valueOf(p.posicion()), p.titulo(), p.categoria() + "  ·  " + detalle, chip);
                if (p.url() != null) {
                    fila.alTocar(() -> abrir(p.url()));
                }
                cuerpo.add(fila);
            }
        }
        caja.add(cuerpo, BorderLayout.NORTH);
        return caja;
    }

    // ------------------------------------------------------------------ piezas visuales

    /** Tarjeta blanca con franja superior de color; con hover y clic opcionales. */
    private static class Tarjeta extends JPanel {

        private final Color color;
        private boolean seleccionada;
        private Runnable accion;

        Tarjeta(Color color) {
            super(new BorderLayout());
            this.color = color;
            setBackground(Color.WHITE);
            pintarBorde(false);
        }

        void seleccionada(boolean s) {
            seleccionada = s;
            pintarBorde(false);
        }

        private void pintarBorde(boolean hover) {
            Border linea = BorderFactory.createMatteBorder(0, seleccionada ? 2 : 1, seleccionada ? 2 : 1,
                    seleccionada ? 2 : 1, seleccionada ? color : hover ? color.brighter() : LINEA);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(4, 0, 0, 0, color), linea),
                    BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        }

        void alTocar(Runnable r) {
            accion = r;
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            MouseAdapter m = new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    setBackground(HOVER);
                    pintarBorde(true);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    if (!contains(javax.swing.SwingUtilities.convertPoint(e.getComponent(), e.getPoint(), Tarjeta.this))) {
                        setBackground(Color.WHITE);
                        pintarBorde(false);
                    }
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    if (accion != null) {
                        accion.run();
                    }
                }
            };
            escuchar(this, m);
        }
    }

    /** Renglón de lista: puesto, texto principal, detalle chico y chip de estado a la derecha. */
    private static class Fila extends JPanel {

        Fila(String puesto, String principal, String detalle, JLabel chip) {
            super(new BorderLayout(12, 0));
            setOpaque(true);
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, LINEA),
                    BorderFactory.createEmptyBorder(8, 6, 8, 6)));
            JLabel pos = etiqueta(puesto, 17, Font.BOLD, CELESTE);
            pos.setHorizontalAlignment(JLabel.CENTER);
            pos.setPreferredSize(new Dimension(30, 30));
            add(pos, BorderLayout.WEST);
            JPanel centro = vertical();
            JLabel p = etiqueta(principal, 16, Font.BOLD, TEXTO);
            p.setToolTipText(principal);
            centro.add(p);
            JLabel d = etiqueta(detalle, 13, Font.PLAIN, GRIS);
            d.setToolTipText(detalle);
            centro.add(d);
            for (Component x : centro.getComponents()) {
                ((JComponent) x).setMinimumSize(new Dimension(0, x.getPreferredSize().height));
            }
            add(centro, BorderLayout.CENTER);
            JPanel der = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 4));
            der.setOpaque(false);
            der.add(chip);
            add(der, BorderLayout.EAST);
            setAlignmentX(LEFT_ALIGNMENT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, getPreferredSize().height));
        }

        void alTocar(Runnable r) {
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            escuchar(this, new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    setBackground(HOVER);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    if (!contains(javax.swing.SwingUtilities.convertPoint(e.getComponent(), e.getPoint(), Fila.this))) {
                        setBackground(Color.WHITE);
                    }
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    r.run();
                }
            });
        }
    }

    /** El mouse sobre un hijo también cuenta como sobre la tarjeta. */
    private static void escuchar(Component c, MouseAdapter m) {
        c.addMouseListener(m);
        if (c instanceof JComponent j) {
            j.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
        if (c instanceof Container k) {
            for (Component hijo : k.getComponents()) {
                escuchar(hijo, m);
            }
        }
    }

    private static JPanel tarjetaBase(Color color) {
        return new Tarjeta(color);
    }

    private JComponent aviso(String texto) {
        JPanel a = new JPanel(new BorderLayout());
        a.setBackground(AMBAR_CLARO);
        a.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 4, 0, 0, AMBAR),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        a.add(areaTexto(texto, 15, Font.PLAIN, AMBAR), BorderLayout.CENTER);
        JPanel envoltorio = new JPanel(new BorderLayout());
        envoltorio.setOpaque(false);
        envoltorio.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        envoltorio.add(a);
        return envoltorio;
    }

    private static JComponent seccion(String titulo) {
        return seccion(titulo, false);
    }

    /** Título de sección en azul, con una línea celeste debajo. */
    private static JComponent seccion(String titulo, boolean centrado) {
        JLabel l = etiqueta(titulo, 20, Font.BOLD, NAVY);
        l.setHorizontalAlignment(centrado ? JLabel.CENTER : JLabel.LEFT);
        l.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createEmptyBorder(20, 0, 10, 0),
                BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, CELESTE),
                        BorderFactory.createEmptyBorder(0, 2, 6, 2))));
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(l, BorderLayout.CENTER);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, p.getPreferredSize().height));
        return p;
    }

    private void agregar(JComponent c) {
        c.setAlignmentX(LEFT_ALIGNMENT);
        panelContenidoNM.add(c);
    }

    /** Columna vertical: todo lo que se agrega queda alineado a la izquierda y ocupa el ancho. */
    private static JPanel vertical() {
        JPanel p = new JPanel() {
            @Override
            protected void addImpl(Component comp, Object constraints, int index) {
                if (comp instanceof JComponent j) {
                    j.setAlignmentX(LEFT_ALIGNMENT);
                    if (!(j instanceof JLabel) && !(j instanceof JTextArea) && !(j instanceof Box.Filler)) {
                        j.setMaximumSize(new Dimension(Integer.MAX_VALUE, j.getPreferredSize().height));
                    }
                }
                super.addImpl(comp, constraints, index);
            }
        };
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        return p;
    }

    private static Component espacio(int alto) {
        return Box.createVerticalStrut(alto);
    }

    private static JLabel etiqueta(String texto, int tam, int estilo, Color color) {
        JLabel l = new JLabel(texto);
        l.setFont(new Font(FUENTE, estilo, tam));
        l.setForeground(color);
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    /** Texto de varias líneas que se acomoda al ancho disponible. */
    private static JTextArea areaTexto(String texto, int tam, int estilo, Color color) {
        JTextArea t = new JTextArea(texto == null ? "" : texto);
        t.setFont(new Font(FUENTE, estilo, tam));
        t.setForeground(color);
        t.setLineWrap(true);
        t.setWrapStyleWord(true);
        t.setEditable(false);
        t.setFocusable(false);
        t.setOpaque(false);
        t.setHighlighter(null);
        t.setBorder(null);
        t.setAlignmentX(LEFT_ALIGNMENT);
        return t;
    }

    private static JLabel chip(String texto, Color color, Color fondo) {
        JLabel c = new JLabel(texto);
        c.setFont(new Font(FUENTE, Font.BOLD, 13));
        c.setForeground(color);
        c.setBackground(fondo);
        c.setOpaque(true);
        c.setBorder(BorderFactory.createEmptyBorder(3, 9, 3, 9));
        return c;
    }

    private static Color[] colorEstado(Estado e) {
        return switch (e) {
            case VENDES_BIEN -> new Color[]{VERDE, VERDE_CLARO};
            case STOCK_BAJO -> new Color[]{ROJO, ROJO_CLARO};
            case SE_VENDE_POCO -> new Color[]{AMBAR, AMBAR_CLARO};
            case NO_LO_TENES -> new Color[]{CELESTE, CELESTE_CLARO};
        };
    }

    private static String explicacion(Estado e) {
        return switch (e) {
            case VENDES_BIEN -> "Se busca en MercadoLibre y está entre los productos que más vendés: vas bien. "
                    + "Mantené el stock.";
            case STOCK_BAJO -> "Se busca en MercadoLibre y tu producto parecido tiene stock en o debajo del mínimo: "
                    + "conviene reponer antes de perder ventas.";
            case SE_VENDE_POCO -> "Se busca en MercadoLibre y lo tenés, pero en tu negocio se vende poco: mostralo, "
                    + "ofrecelo o revisá el precio.";
            case NO_LO_TENES -> "Se busca en MercadoLibre y no tenés un producto parecido: puede ser una oportunidad "
                    + "para incorporarlo.";
        };
    }

    private static Color[] colorPrioridad(String prioridad) {
        return switch (prioridad == null ? "" : prioridad.toLowerCase()) {
            case "alta" -> new Color[]{ROJO, ROJO_CLARO};
            case "media" -> new Color[]{AMBAR, AMBAR_CLARO};
            default -> new Color[]{GRIS, GRIS_CLARO};
        };
    }

    private static int orden(String prioridad) {
        return switch (prioridad == null ? "" : prioridad.toLowerCase()) {
            case "alta" -> 0;
            case "media" -> 1;
            default -> 2;
        };
    }

    private static javax.swing.ImageIcon iconoOllama(int tam) {
        java.net.URL url = PanelNegocioMercado.class.getResource(tam > 24 ? "/img/ollama_48.png" : "/img/ollama.png");
        if (url == null) {
            return null;
        }
        java.awt.Image img = new javax.swing.ImageIcon(url).getImage();
        return new javax.swing.ImageIcon(img.getScaledInstance(tam, tam, java.awt.Image.SCALE_SMOOTH));
    }

    /**
     * Barra de avance de la IA: redondeada, se llena con un color que pasa de rojo a naranja,
     * amarillo y verde según el avance, con un brillo que la recorre. El avance sigue las etapas
     * reales (comparación, consulta, verificación, corrección) y, mientras se espera la
     * respuesta, se acerca de a poco al 85 % sin pasarse.
     */
    static final class BarraIA extends JComponent {

        private static final int ALTO_BARRA = 14;
        private double valor;      // lo que se dibuja (0..1)
        private double objetivo;   // hacia donde va
        private double techo = 0.10;
        private long inicioEspera = System.currentTimeMillis();
        private double base = 0;
        private double brillo;
        private String texto = "Comparando tu negocio con el mercado...";
        private Runnable alCompletar;
        private final javax.swing.Timer reloj;

        BarraIA() {
            setOpaque(false);
            setPreferredSize(new Dimension(10, 58));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
            setAlignmentX(LEFT_ALIGNMENT);
            reloj = new javax.swing.Timer(30, e -> paso());
            reloj.start();
        }

        /** Cambia de etapa (null = ya está la comparación, falta la IA). */
        void etapa(NNegocioMercado.EtapaIA e) {
            base = Math.max(valor, objetivo);
            inicioEspera = System.currentTimeMillis();
            if (e == null) {
                texto = "Preparando los datos para la IA...";
                techo = 0.18;
            } else {
                switch (e) {
                    case CONSULTANDO -> {
                        texto = "La IA está analizando tu negocio frente al mercado...";
                        techo = 0.85;
                    }
                    case VERIFICANDO -> {
                        texto = "Verificando cada número de la respuesta...";
                        techo = 0.93;
                    }
                    case CORRIGIENDO -> {
                        texto = "La IA está corrigiendo su respuesta...";
                        techo = 0.90;
                    }
                }
            }
        }

        /** Llena hasta el 100 % y después ejecuta la acción. */
        void completar(Runnable accion) {
            texto = "¡Listo!";
            techo = 1;
            objetivo = 1;
            alCompletar = accion;
            if (!reloj.isRunning()) {
                reloj.start();
            }
        }

        void detener() {
            reloj.stop();
        }

        double valor() {
            return valor;
        }

        String texto() {
            return texto;
        }

        private void paso() {
            if (alCompletar == null) {
                // se acerca al techo de la etapa cada vez más despacio (nunca lo alcanza)
                double t = (System.currentTimeMillis() - inicioEspera) / 1000.0;
                double tau = techo >= 0.85 ? 18 : 1.5;
                objetivo = Math.max(objetivo, base + (techo - base) * (1 - Math.exp(-t / tau)));
            }
            valor += (objetivo - valor) * (alCompletar != null ? 0.18 : 0.08);
            brillo = (brillo + 0.012) % 1.4;
            if (alCompletar != null && valor > 0.995) {
                valor = 1;
                repaint();
                reloj.stop();
                Runnable r = alCompletar;
                alCompletar = null;
                javax.swing.Timer pausa = new javax.swing.Timer(450, e -> r.run());
                pausa.setRepeats(false);
                pausa.start();
                return;
            }
            repaint();
        }

        /** Rojo (0 %) → naranja → amarillo → verde (100 %). */
        static Color colorDe(double v) {
            float tono = (float) (Math.max(0, Math.min(1, v)) * 0.33); // 0 = rojo, 0,33 = verde
            return Color.getHSBColor(tono, 0.78f, v > 0.55 && v < 0.8 ? 0.88f : 0.9f);
        }

        @Override
        protected void paintComponent(java.awt.Graphics g0) {
            java.awt.Graphics2D g = (java.awt.Graphics2D) g0.create();
            g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(java.awt.RenderingHints.KEY_TEXT_ANTIALIASING,
                    java.awt.RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth();
            Color color = colorDe(valor);
            // texto de la etapa y porcentaje
            g.setFont(new Font(FUENTE, Font.BOLD, 15));
            g.setColor(TEXTO);
            g.drawString(texto, 0, 18);
            String pct = Math.round(valor * 100) + " %";
            g.setColor(color.darker());
            g.drawString(pct, w - g.getFontMetrics().stringWidth(pct), 18);
            // pista
            int y = 30;
            g.setColor(new Color(230, 234, 240));
            g.fillRoundRect(0, y, w, ALTO_BARRA, ALTO_BARRA, ALTO_BARRA);
            // relleno con degradé suave del mismo tono
            int lleno = (int) Math.round(w * valor);
            if (lleno > 0) {
                java.awt.Shape forma = new java.awt.geom.RoundRectangle2D.Double(0, y, Math.max(lleno, ALTO_BARRA),
                        ALTO_BARRA, ALTO_BARRA, ALTO_BARRA);
                g.setPaint(new java.awt.GradientPaint(0, y, colorDe(Math.max(0, valor - 0.25)), lleno, y, color));
                g.fill(forma);
                // brillo que recorre la parte llena
                java.awt.Shape clip = g.getClip();
                g.clip(forma);
                int x = (int) ((brillo - 0.2) * lleno);
                g.setPaint(new java.awt.GradientPaint(x, y, new Color(255, 255, 255, 0), x + 60, y,
                        new Color(255, 255, 255, 110), true));
                g.fillRect(x, y, 120, ALTO_BARRA);
                g.setClip(clip);
                // reflejo superior
                g.setColor(new Color(255, 255, 255, 60));
                g.fillRoundRect(2, y + 1, Math.max(0, lleno - 4), ALTO_BARRA / 2 - 1, ALTO_BARRA / 2, ALTO_BARRA / 2);
            }
            g.dispose();
        }
    }

    // ------------------------------------------------------------------ diálogos

    private static String cabeceraHtml() {
        return "<html><head><style>body{font-family:'Segoe UI'; font-size:16pt; color:#2b2b2b; margin:0px;}"
                + ".t{font-size:22pt; font-weight:bold; color:#14344f; margin-top:8px; margin-bottom:4px;}"
                + ".et{font-size:13pt; font-weight:bold; color:#6b7280; margin-top:16px; margin-bottom:4px;}"
                + ".dato{background-color:#eaf1f8; padding:8px 12px 8px 12px; margin-top:6px;}"
                + "</style></head><body><table width='600' cellspacing='0' cellpadding='14'><tr><td>";
    }

    private static String chipHtml(String texto, Color color, Color fondo) {
        return "<span style='background-color:" + hex(fondo) + "; color:" + hex(color)
                + "; font-size:13pt; font-weight:bold'>&nbsp;" + esc(texto) + "&nbsp;</span>";
    }

    private void dialogo(String titulo, String html, String url) {
        JEditorPane ep = new JEditorPane("text/html", html);
        ep.setEditable(false);
        ep.setCaretPosition(0);
        JScrollPane sp = new JScrollPane(ep);
        sp.setBorder(null);
        sp.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        Dimension pref = ep.getPreferredSize();
        sp.setPreferredSize(new Dimension(pref.width + 24, Math.min(pref.height + 8, 520)));
        if (url == null) {
            JOptionPane.showMessageDialog(this, sp, titulo, JOptionPane.PLAIN_MESSAGE);
            return;
        }
        Object[] opciones = {"Ver en MercadoLibre", "Cerrar"};
        int r = JOptionPane.showOptionDialog(this, sp, titulo, JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                null, opciones, opciones[1]);
        if (r == 0) {
            abrir(url);
        }
    }

    private void abrir(String url) {
        try {
            if (java.awt.Desktop.isDesktopSupported()
                    && java.awt.Desktop.getDesktop().isSupported(java.awt.Desktop.Action.BROWSE)) {
                java.awt.Desktop.getDesktop().browse(java.net.URI.create(url));
            }
        } catch (Exception ignorada) {
            // sin navegador
        }
    }

    private static String hex(Color c) {
        return String.format("#%02x%02x%02x", c.getRed(), c.getGreen(), c.getBlue());
    }

    private static String esc(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static String recortar(String t, int max) {
        return t == null ? "" : t.length() <= max ? t : t.substring(0, max - 1) + "…";
    }

    private static String entero(double v) {
        return v == Math.rint(v) ? String.format(FormatoAR.ES_AR, "%,d", (long) v) : FormatoAR.num(v);
    }

    private static String signo(double v) {
        return (v > 0 ? "+" : "") + FormatoAR.pct(v);
    }

    /** El contenido ocupa el ancho visible (sin scroll horizontal) y crece hacia abajo. */
    private static final class Ajustado extends JPanel implements javax.swing.Scrollable {

        Ajustado(JPanel contenido) {
            super(new BorderLayout());
            setBackground(FONDO);
            add(contenido, BorderLayout.NORTH);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(java.awt.Rectangle r, int o, int d) {
            return 18;
        }

        @Override
        public int getScrollableBlockIncrement(java.awt.Rectangle r, int o, int d) {
            return Math.max(18, r.height - 40);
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

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        panelEncabezadoNM = new javax.swing.JPanel();
        panelTitulosNM = new javax.swing.JPanel();
        lblTituloNM = new javax.swing.JLabel();
        lblEstadoNM = new javax.swing.JLabel();
        panelAccionesNM = new javax.swing.JPanel();
        btnAnalizarNM = new javax.swing.JButton();
        scrollNM = new javax.swing.JScrollPane();
        panelContenidoNM = new javax.swing.JPanel();

        setBackground(new java.awt.Color(238, 241, 245));
        setLayout(new java.awt.BorderLayout());

        panelEncabezadoNM.setBackground(new java.awt.Color(20, 52, 83));
        panelEncabezadoNM.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 20, 14, 20));
        panelEncabezadoNM.setLayout(new java.awt.BorderLayout());

        panelTitulosNM.setBackground(new java.awt.Color(20, 52, 83));
        panelTitulosNM.setLayout(new java.awt.GridLayout(2, 1));

        lblTituloNM.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblTituloNM.setForeground(new java.awt.Color(255, 255, 255));
        lblTituloNM.setText("Mi negocio y el mercado");
        panelTitulosNM.add(lblTituloNM);

        lblEstadoNM.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        lblEstadoNM.setForeground(new java.awt.Color(255, 255, 255));
        lblEstadoNM.setText("Preparando la comparación...");
        panelTitulosNM.add(lblEstadoNM);

        panelEncabezadoNM.add(panelTitulosNM, java.awt.BorderLayout.CENTER);

        panelAccionesNM.setBackground(new java.awt.Color(20, 52, 83));
        panelAccionesNM.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 0));

        btnAnalizarNM.setBackground(new java.awt.Color(255, 255, 255));
        btnAnalizarNM.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        btnAnalizarNM.setForeground(new java.awt.Color(20, 52, 83));
        btnAnalizarNM.setText("Volver a analizar con IA");
        btnAnalizarNM.setBorderPainted(false);
        btnAnalizarNM.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnAnalizarNM.setFocusPainted(false);
        btnAnalizarNM.setPreferredSize(new java.awt.Dimension(250, 38));
        panelAccionesNM.add(btnAnalizarNM);

        panelEncabezadoNM.add(panelAccionesNM, java.awt.BorderLayout.EAST);

        add(panelEncabezadoNM, java.awt.BorderLayout.NORTH);

        scrollNM.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));

        panelContenidoNM.setBackground(new java.awt.Color(238, 241, 245));
        panelContenidoNM.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 20, 20, 20));
        panelContenidoNM.setLayout(new javax.swing.BoxLayout(panelContenidoNM, javax.swing.BoxLayout.PAGE_AXIS));
        scrollNM.setViewportView(panelContenidoNM);

        add(scrollNM, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAnalizarNM;
    private javax.swing.JLabel lblEstadoNM;
    private javax.swing.JLabel lblTituloNM;
    private javax.swing.JPanel panelAccionesNM;
    private javax.swing.JPanel panelContenidoNM;
    private javax.swing.JPanel panelEncabezadoNM;
    private javax.swing.JPanel panelTitulosNM;
    private javax.swing.JScrollPane scrollNM;
    // End of variables declaration//GEN-END:variables
}
