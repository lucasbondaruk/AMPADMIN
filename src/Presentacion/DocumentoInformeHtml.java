package Presentacion;

import Datos.DEstadistica.ResumenDevoluciones;
import Modelos.InformeIA;
import Modelos.InformeIA.AnalisisIA;
import Modelos.InformeIA.EvaluacionModelo;
import Modelos.InformeIA.Granularidad;
import Modelos.InformeIA.Hallazgo;
import Modelos.InformeIA.Recomendacion;
import Negocio.NLecturasGraficos;
import Utilidades.CalendarioNegocio;
import Utilidades.FormatoAR;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Arma las pestañas "Análisis y Recomendaciones" y "Calidad de datos y método" del informe
 * como un documento: encabezado, secciones numeradas, recuadros y tablas.
 *
 * Usa solo el HTML/CSS que entiende JEditorPane (tablas, bgcolor, colores y tamaños de
 * letra), por eso los recuadros y las barras de color se arman con celdas de tabla.
 */
final class DocumentoInformeHtml {

    // Paleta (la misma familia de azules del resto de AMPADMIN)
    private static final String AZUL = "#1f4e79";
    private static final String AZUL_CLARO = "#eaf1f8";
    /** Celeste más usado en AMPADMIN: acompaña al azul para no cargar todo de azul. */
    private static final String CELESTE = "#006699";
    /** Azul más usado en AMPADMIN (barras y encabezados): títulos de primer nivel. */
    private static final String AZUL_SISTEMA = "#143453";
    private static final String CELESTE_CLARO = "#e4f2f8";
    private static final String TEXTO = "#2b2b2b";
    private static final String GRIS = "#6b7280";
    private static final String LINEA = "#dde3ea";
    private static final String FONDO = "#eef1f5";
    private static final String ROJO = "#b3261e";
    private static final String ROJO_CLARO = "#fdecea";
    private static final String AMBAR = "#9a6100";
    private static final String AMBAR_CLARO = "#fff4e0";
    private static final String VERDE = "#1e7b3c";
    private static final String VERDE_CLARO = "#e8f5ec";

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy 'a las' HH:mm");

    private static final Map<String, String> TEMAS = new LinkedHashMap<>();

    static {
        TEMAS.put("ventas", "Ventas");
        TEMAS.put("variacion", "Comparación con el período anterior");
        TEMAS.put("ticket", "Ticket promedio");
        TEMAS.put("tendencia", "Tendencia");
        TEMAS.put("atipicos", "Valores atípicos");
        TEMAS.put("productos", "Productos");
        TEMAS.put("rubros", "Rubros");
        TEMAS.put("pagos", "Medios de pago");
        TEMAS.put("dias", "Días de la semana");
        TEMAS.put("stock", "Stock");
        TEMAS.put("pronostico", "Pronóstico");
        TEMAS.put("calidad", "Calidad de datos");
    }

    private DocumentoInformeHtml() {
    }

    // ================================================================== Análisis y recomendaciones

    static String analisis(InformeIA inf, ResumenDevoluciones devoluciones, LocalDateTime generado) {
        return analisis(inf, devoluciones, generado, null);
    }

    /** @param motorIA descripción de la IA usada (por ejemplo "Ollama local (llama3.1)"), o null */
    static String analisis(InformeIA inf, ResumenDevoluciones devoluciones, LocalDateTime generado, String motorIA) {
        AnalisisIA a = inf.analisis();
        StringBuilder h = inicio();
        motorEncabezado = motorIA;
        encabezado(h, "INFORME DE VENTAS", "Análisis y recomendaciones", meta(inf, generado),
                a == null ? null : a.fuente(), a != null && !a.fuente().startsWith("Automático"));

        panorama(h, inf, devoluciones);

        if (inf.errorIA() != null) {
            recuadro(h, AMBAR, AMBAR_CLARO, "Aviso", "<div>" + esc(inf.errorIA()) + "</div>");
        }

        int n = 1;
        if (a == null) {
            seccion(h, n, "Resumen");
            recuadro(h, CELESTE, CELESTE_CLARO, null, "<div>El informe se generó sin texto de análisis. "
                    + "Las estadísticas, los gráficos y el pronóstico están en las otras pestañas.</div>");
        } else {
            seccion(h, n++, "Resumen");
            recuadro(h, CELESTE, CELESTE_CLARO, null, "<div class='grande'>" + esc(a.resumen()) + "</div>");

            if (!a.alertas().isEmpty()) {
                recuadro(h, ROJO, ROJO_CLARO, "Alertas", lista(a.alertas()));
            }

            seccion(h, n++, "Recomendaciones");
            if (a.recomendaciones().isEmpty()) {
                h.append("<p class='suave'>No hay recomendaciones para este período.</p>");
            }
            List<Recomendacion> recs = new ArrayList<>(a.recomendaciones());
            recs.sort(Comparator.comparingInt(r -> ordenPrioridad(r.prioridad())));
            for (Recomendacion r : recs) {
                recomendacion(h, r);
            }

            seccion(h, n++, "Interpretación de los números");
            if (a.interpretacion().isEmpty()) {
                h.append("<p class='suave'>Sin interpretación para este período.</p>");
            } else {
                h.append(listaNumerada(a.interpretacion()));
            }

            seccion(h, n++, "Pronóstico");
            h.append("<p>").append(esc(a.comentarioPronostico())).append("</p>");
            if (inf.pronostico() != null) {
                var p = inf.pronostico();
                h.append(tablaDatos(new String[][]{
                    {"Modelo elegido", esc(p.metodo())},
                    {"Total esperado (" + p.valores().size() + " " + unidad(inf.granularidad(), p.valores().size()) + ")",
                        "<b>" + FormatoAR.pesos(p.totalEsperado()) + "</b>"},
                    {"Error medio en la validación", Double.isNaN(p.errorMedio()) ? "No se pudo medir"
                        : FormatoAR.pesos(p.errorMedio()) + " por período"
                        + (Double.isNaN(p.mape()) ? "" : " (" + FormatoAR.pct(p.mape()) + ")")}}));
            }
        }

        seccion(h, n, "Devoluciones del período");
        if (devoluciones == null) {
            h.append("<p class='suave'>Los indicadores de devoluciones no están disponibles.</p>");
        } else {
            h.append(fichas(new String[][]{
                {"Devoluciones", String.valueOf(devoluciones.cantidad()), ""},
                {"Importe devuelto", FormatoAR.pesos(devoluciones.importeDevuelto().doubleValue()), ""},
                {"Importe neto del período", FormatoAR.pesos(devoluciones.importeComercialNeto().doubleValue()), ""}}));
            h.append("<p class='nota'>Ventas por fecha de venta menos devoluciones por fecha de registro. "
                    + "Incluye devoluciones en dinero y vales. El balance de Caja se consulta en Cierre de Caja.</p>");
        }

        // Notas al pie
        h.append(linea());
        h.append("<p class='nota'><b>Notas.</b> ").append(esc(NLecturasGraficos.TITULO_RUBROS)).append(": ")
                .append(esc(NLecturasGraficos.BASE_RUBROS)).append(" ")
                .append(esc(NLecturasGraficos.TITULO_MEDIOS)).append(": ")
                .append(esc(NLecturasGraficos.BASE_MEDIOS)).append("</p>");
        if (a != null) {
            h.append("<p class='nota'>Las referencias como <b>H3</b> remiten a los hallazgos de la pestaña "
                    + "«Calidad de datos y método».");
            if (!a.fuente().startsWith("Automático")) {
                h.append(" La IA solo redacta: todos los números los calcula AMPADMIN y cada dato fue verificado. "
                        + "Revisalo antes de tomar decisiones.");
            }
            h.append("</p>");
        }
        return fin(h);
    }

    /** Fichas con lo que no está en las tarjetas de arriba: pronóstico, stock y devoluciones. */
    private static void panorama(StringBuilder h, InformeIA inf, ResumenDevoluciones devoluciones) {
        List<String[]> fichas = new ArrayList<>();
        if (inf.pronostico() != null) {
            int periodos = inf.pronostico().valores().size();
            fichas.add(new String[]{"Ingreso esperado",
                FormatoAR.pesos(inf.pronostico().totalEsperado()),
                "próximos " + periodos + " " + unidad(inf.granularidad(), periodos)});
        } else {
            fichas.add(new String[]{"Ingreso esperado", "—", "falta historia para pronosticar"});
        }
        long urgentes = inf.stockCritico().stream()
                .filter(p -> p.stockActual() <= 0 || p.diasCobertura() < 7).count();
        fichas.add(new String[]{"Stock crítico", String.valueOf(inf.stockCritico().size()),
            inf.stockCritico().isEmpty() ? "productos sin problemas" : (urgentes + (urgentes == 1 ? " se agota" : " se agotan") + " en menos de 7 días hábiles")});
        if (!inf.topProductos().isEmpty()) {
            fichas.add(new String[]{"Producto más vendido", recortar(inf.topProductos().get(0).nombre(), 34),
                FormatoAR.pesos(inf.topProductos().get(0).importe())});
        }
        if (devoluciones != null) {
            fichas.add(new String[]{"Devoluciones", String.valueOf(devoluciones.cantidad()),
                FormatoAR.pesos(devoluciones.importeDevuelto().doubleValue()) + " devueltos"});
        }
        h.append(fichas(fichas.toArray(String[][]::new)));
    }

    private static void recomendacion(StringBuilder h, Recomendacion r) {
        String[] color = colorPrioridad(r.prioridad());
        h.append("<div style='border-left:4px solid ").append(color[0])
                .append("; border-top:1px solid ").append(LINEA).append("; border-right:1px solid ").append(LINEA)
                .append("; border-bottom:1px solid ").append(LINEA)
                .append("; background-color:#ffffff; padding:9px 14px 9px 14px; margin-bottom:8px'>")
                .append(insignia("PRIORIDAD " + esc(r.prioridad().toUpperCase()), color[0], color[1]))
                .append("<div class='titulo'><font color='").append(color[0]).append("'>").append(esc(r.titulo()))
                .append("</font></div>")
                .append("<div style='margin-top:3px'>").append(esc(r.detalle())).append("</div>");
        if (r.basadoEn() != null && !r.basadoEn().isEmpty()) {
            h.append("<div class='nota' style='margin-top:5px'>Basado en: ").append(esc(String.join(", ", r.basadoEn())))
                    .append("</div>");
        }
        h.append("</div>");
    }

    // ================================================================== Calidad de datos y método

    static String calidad(InformeIA inf, LocalDateTime generado) {
        StringBuilder h = inicio();
        encabezado(h, "INFORME DE VENTAS", "Calidad de datos y método", meta(inf, generado), null, false);

        var cal = inf.calidad();
        int observaciones = cal.problemas().size() + (cal.ticketsAtipicos() > 0 ? 1 : 0) + cal.periodosAtipicos().size();
        if (observaciones == 0) {
            recuadro(h, VERDE, VERDE_CLARO, "Datos en orden",
                    "<div>No se detectaron problemas en las ventas del período.</div>");
        } else {
            recuadro(h, AMBAR, AMBAR_CLARO, observaciones + (observaciones == 1 ? " observación" : " observaciones"),
                    "<div>Las marcadas como <b>Excluido</b> no se usaron en los cálculos; las demás conviene "
                    + "revisarlas, pero no impiden generar el informe.</div>");
        }

        // 1. Calidad de datos
        seccion(h, 1, "Revisión de los datos");
        if (observaciones == 0) {
            h.append("<p class='suave'>Sin observaciones.</p>");
        } else {
            h.append("<table width='100%' cellspacing='0' cellpadding='9' class='tabla'>")
                    .append(filaEncabezado("Problema", "Cantidad", "Tratamiento", "Detalle"));
            int i = 0;
            for (var p : cal.problemas()) {
                h.append(filaTabla(i++, esc(p.tipo()), String.valueOf(p.cantidad()),
                        insignia(p.excluido() ? "Excluido" : "Para revisar", p.excluido() ? GRIS : AMBAR,
                                p.excluido() ? FONDO : AMBAR_CLARO), esc(p.detalle())));
            }
            if (cal.ticketsAtipicos() > 0) {
                h.append(filaTabla(i++, "Ticket atípico", String.valueOf(cal.ticketsAtipicos()),
                        insignia("Para revisar", AMBAR, AMBAR_CLARO),
                        "Ventas con un importe muy distinto al resto (z robusto mayor a 3,5 sobre el logaritmo del total)."));
            }
            for (var p : cal.periodosAtipicos()) {
                h.append(filaTabla(i++, "Período atípico", "1",
                        cal.serieCorregida() ? insignia("Corregido", CELESTE, CELESTE_CLARO) : insignia("Solo informado", GRIS, FONDO),
                        esc(p.inicio().format(FECHA)) + ": " + FormatoAR.pesos(p.valor())
                        + (cal.serieCorregida() ? ". Para el pronóstico se usó el valor esperado." : ".")));
            }
            h.append("</table>");
        }

        // 2. Hallazgos agrupados por tema
        seccion(h, 2, "Hallazgos calculados");
        h.append("<p class='suave'>Son los números en los que se basan el análisis y las recomendaciones. "
                + "Los calcula AMPADMIN directamente desde las ventas.</p>");
        Map<String, List<Hallazgo>> porTema = new LinkedHashMap<>();
        for (Hallazgo x : inf.hallazgos()) {
            porTema.computeIfAbsent(x.categoria(), k -> new ArrayList<>()).add(x);
        }
        for (var e : porTema.entrySet()) {
            int maxima = e.getValue().stream().mapToInt(Hallazgo::importancia).max().orElse(1);
            String colorTema = maxima >= 3 ? ROJO : maxima == 2 ? CELESTE : GRIS;
            h.append("<div class='subtitulo'><font color='").append(colorTema).append("'>")
                    .append(esc(TEMAS.getOrDefault(e.getKey(), capitalizar(e.getKey())))).append("</font></div>");
            h.append("<table width='100%' cellspacing='0' cellpadding='5'>");
            for (Hallazgo x : e.getValue()) {
                String[] color = x.importancia() >= 3 ? new String[]{ROJO, ROJO_CLARO}
                        : x.importancia() == 2 ? new String[]{CELESTE, CELESTE_CLARO} : new String[]{GRIS, FONDO};
                h.append("<tr><td width='40' valign='top'>")
                        .append(insignia(esc(x.id()), color[0], color[1]))
                        .append("</td><td valign='top'>").append(esc(x.texto())).append("</td></tr>");
            }
            h.append("</table>");
        }
        h.append("<p class='nota'>Color del código: <font color='").append(ROJO).append("'><b>rojo</b></font> importancia alta, ")
                .append("<font color='").append(CELESTE).append("'><b>celeste</b></font> media, gris baja.</p>");

        // 3. Selección del modelo
        seccion(h, 3, "Cómo se eligió el modelo de pronóstico");
        var p = inf.pronostico();
        if (p == null) {
            h.append("<p class='suave'>No hubo pronóstico: se necesitan al menos 4 períodos completos de ventas.</p>");
        } else {
            h.append("<p>Se simularon pronósticos en el pasado (entrenando solo con los datos anteriores a cada "
                    + "momento) y se compararon con lo que realmente se vendió. Gana el modelo con menor error medio.</p>");
            if (p.evaluados().isEmpty()) {
                h.append("<p class='suave'>Con la historia disponible no se pudieron comparar modelos.</p>");
            } else {
                h.append("<table width='100%' cellspacing='0' cellpadding='9' class='tabla'>")
                        .append(filaEncabezado("Modelo", "Error medio por período", "Error %", ""));
                int i = 0;
                for (EvaluacionModelo m : p.evaluados()) {
                    boolean elegido = m.nombre().equals(p.metodo());
                    String nombre = elegido ? "<b>" + esc(m.nombre()) + "</b>" : esc(m.nombre());
                    h.append(filaTabla(elegido ? -1 : i++, nombre, FormatoAR.pesos(m.errorMedio()),
                            Double.isNaN(m.mape()) ? "—" : FormatoAR.pct(m.mape()),
                            elegido ? insignia("Elegido", VERDE, VERDE_CLARO) : ""));
                }
                h.append("</table>");
            }
            if (p.advertencia() != null) {
                recuadro(h, AMBAR, AMBAR_CLARO, null, "<div>" + esc(p.advertencia()) + "</div>");
            }
        }

        // 4. Definiciones
        seccion(h, 4, "Definiciones");
        h.append(tablaDatos(new String[][]{
            {"Ingreso total de ventas", "Suma del importe de las ventas válidas del período, por fecha de venta. "
                + "Incluye ventas pendientes de cobro. No confundir con la cantidad de ventas."},
            {"Días hábiles", CalendarioNegocio.DESCRIPCION + ". Un sábado cuenta como medio día hábil."},
            {"Variación", "Comparación con un período anterior de la misma cantidad de días. Si los dos períodos "
                + "tienen distinta cantidad de días hábiles, se informa también la venta por día hábil."},
            {"Días de la semana", "Promedio de lunes a viernes; el sábado se muestra aparte por ser medio día "
                + "y el domingo no se cuenta."},
            {"Venta por día hábil (30 d)", "Unidades vendidas de un producto en los últimos 30 días, dividido "
                + "los días hábiles de esos 30 días."},
            {"Días hábiles de cobertura", "Stock actual dividido la venta por día hábil: para cuántos días de "
                + "atención alcanza el stock si se sigue vendiendo al mismo ritmo."},
            {"Stock crítico", "Productos con stock igual o menor al mínimo, o que alcanzan para menos de "
                + "15 días hábiles."},
            {"Pronóstico", "Se arma con la historia de ventas en pesos por " + (inf.granularidad() == Granularidad.MENSUAL
                ? "mes (hasta 3 años)" : "semana (hasta 2 años)") + ", sin los períodos atípicos. "
                + "La banda indica el rango probable (95 %), calculada con los errores reales de la validación."},
            {"Período atípico", "Período con ventas muy distintas a lo esperado para esa época "
                + "(z robusto mayor a 3,5 y más de 25 % de diferencia)."}}));
        return fin(h);
    }

    // ================================================================== piezas

    private static StringBuilder inicio() {
        StringBuilder h = new StringBuilder(8192);
        h.append("<html><head><style>")
                .append("body{font-family:'Segoe UI'; font-size:16pt; color:").append(TEXTO)
                .append("; background-color:").append(FONDO).append("; margin:0px;}")
                .append("p{margin-top:3px; margin-bottom:6px;}")
                .append("ul,ol{margin-top:2px; margin-bottom:2px; margin-left:18px;}")
                .append("li{margin-bottom:5px;}")
                .append(".kicker{font-size:16pt; color:#c8d7e6; font-weight:bold;}")
                .append(".h1{font-size:28pt; color:#ffffff; font-weight:bold;}")
                .append(".meta{font-size:16pt; color:#dce6f0;}")
                .append(".h2{font-size:22pt; color:#ffffff; font-weight:bold;}")
                .append(".num{font-size:22pt; color:#ffffff; font-weight:bold;}")
                .append(".subtitulo{font-size:18pt; font-weight:bold; margin-top:14px; margin-bottom:4px;}")
                .append(".titulo{font-size:18pt; font-weight:bold; margin-top:6px;}")
                .append(".grande{font-size:17pt;}")
                .append(".suave{color:").append(GRIS).append(";}")
                .append(".nota{font-size:16pt; color:").append(GRIS).append(";}")
                .append(".ficha-et{font-size:16pt; color:").append(GRIS).append("; font-weight:bold;}")
                .append(".ficha-val{font-size:26pt; color:").append(CELESTE).append("; font-weight:bold;}")
                .append(".ficha-sub{font-size:16pt; color:").append(GRIS).append(";}")
                .append(".ficha-texto{font-size:18pt; color:").append(CELESTE).append("; font-weight:bold;}")
                .append(".th{font-size:16pt; color:").append(CELESTE).append("; font-weight:bold;}")
                .append("</style></head><body>")
                // Hoja blanca centrada sobre fondo gris
                .append("<table width='100%' cellspacing='0' cellpadding='14'><tr><td>")
                .append("<table width='100%' cellspacing='0' cellpadding='26' bgcolor='#ffffff'><tr><td>");
        return h;
    }

    private static String fin(StringBuilder h) {
        return h.append("</td></tr></table></td></tr></table></body></html>").toString();
    }

    /** IA usada para el encabezado que se está armando (solo en el hilo de la pantalla). */
    private static String motorEncabezado;

    /** Título 1: banda azul del sistema con letras blancas. */
    private static void encabezado(StringBuilder h, String antetitulo, String titulo, String meta,
            String fuente, boolean conIA) {
        h.append("<table width='100%' cellspacing='0' cellpadding='0' bgcolor='").append(AZUL_SISTEMA).append("'>")
                .append("<tr><td valign='top' style='padding:16px 22px 16px 22px'>")
                .append("<div class='kicker'>").append(antetitulo).append("</div>")
                .append("<div class='h1'>").append(esc(titulo)).append("</div>")
                .append("<div class='meta'>").append(meta).append("</div>");
        if (conIA && motorEncabezado != null) {
            // Con qué IA se verificó (con el ícono de Ollama cuando corresponde)
            h.append("<table cellspacing='0' cellpadding='0' style='margin-top:8px'><tr>");
            java.net.URL icono = DocumentoInformeHtml.class.getResource("/img/ollama_48.png");
            if (icono != null && motorEncabezado.toLowerCase().contains("ollama")) {
                h.append("<td valign='middle' bgcolor='#ffffff'><img src='").append(icono)
                        .append("' width='30' height='30'></td><td>&nbsp;&nbsp;</td>");
            }
            h.append("<td valign='middle' class='meta'>Verificado con ").append(esc(motorEncabezado))
                    .append("</td></tr></table>");
        }
        h.append("</td>");
        if (fuente != null) {
            h.append("<td valign='top' align='right' style='padding:16px 22px 16px 0px'>")
                    .append(insignia(conIA ? esc(fuente).toUpperCase() : "ANÁLISIS AUTOMÁTICO",
                            conIA ? AZUL_SISTEMA : GRIS, "#ffffff"))
                    .append("</td>");
        }
        h.append("</tr></table>");
        motorEncabezado = null;
        h.append("<div style='font-size:1px; margin-top:8px'>&nbsp;</div>");
    }

    private static String meta(InformeIA inf, LocalDateTime generado) {
        return "Período del " + inf.desde().format(FECHA) + " al " + inf.hasta().format(FECHA)
                + " &nbsp;·&nbsp; Agrupado por " + (inf.granularidad() == Granularidad.MENSUAL ? "mes" : "semana")
                + " &nbsp;·&nbsp; Generado el " + generado.format(FECHA_HORA);
    }

    /** Título 2: número sobre azul y título sobre celeste, letras blancas. */
    private static void seccion(StringBuilder h, int numero, String titulo) {
        h.append("<table width='100%' cellspacing='0' cellpadding='0' style='margin-top:24px; margin-bottom:12px'><tr>")
                .append("<td width='62' align='center' bgcolor='").append(AZUL_SISTEMA)
                .append("' class='num' style='padding:8px 10px 8px 10px'>").append(String.format("%02d", numero))
                .append("</td><td bgcolor='").append(CELESTE).append("' class='h2' style='padding:8px 16px 8px 16px'>")
                .append(esc(titulo)).append("</td></tr></table>");
    }

    /** Recuadro con barra de color a la izquierda. */
    private static void recuadro(StringBuilder h, String color, String fondo, String titulo, String contenido) {
        h.append("<div style='border-left:4px solid ").append(color).append("; background-color:").append(fondo)
                .append("; padding:10px 16px 10px 16px; margin-top:8px; margin-bottom:4px'>");
        if (titulo != null) {
            h.append("<div style='margin-bottom:4px'><font color='").append(color).append("'><b>")
                    .append(esc(titulo)).append("</b></font></div>");
        }
        h.append(contenido).append("</div>");
    }

    /** Fichas de indicadores en una fila: {etiqueta, valor, subtítulo}. */
    private static String fichas(String[][] datos) {
        StringBuilder s = new StringBuilder("<table width='100%' cellspacing='8' cellpadding='14'><tr>");
        int ancho = 100 / Math.max(1, datos.length);
        for (String[] d : datos) {
            s.append("<td width='").append(ancho).append("%' valign='top' bgcolor='#f6f8fb' style='border-top:3px solid ")
                    .append(CELESTE).append("'>")
                    .append("<div class='ficha-et'>").append(esc(d[0]).toUpperCase()).append("</div>")
                    .append("<div class='").append(d[1].length() > 16 ? "ficha-texto" : "ficha-val").append("'>")
                    .append(esc(d[1])).append("</div>");
            if (!d[2].isEmpty()) {
                s.append("<div class='ficha-sub'>").append(esc(d[2])).append("</div>");
            }
            s.append("</td>");
        }
        return s.append("</tr></table>").toString();
    }

    /** Tabla de dos columnas: concepto en negrita y descripción (el contenido ya viene escapado). */
    private static String tablaDatos(String[][] filas) {
        StringBuilder s = new StringBuilder("<table width='100%' cellspacing='0' cellpadding='9'>");
        int i = 0;
        for (String[] f : filas) {
            s.append("<tr").append(i++ % 2 == 0 ? " bgcolor='#f6f8fb'" : "").append(">")
                    .append("<td width='30%' valign='top'><b>").append(f[0]).append("</b></td>")
                    .append("<td valign='top'>").append(f[1]).append("</td></tr>");
        }
        return s.append("</table>").toString();
    }

    private static String filaEncabezado(String... columnas) {
        StringBuilder s = new StringBuilder("<tr bgcolor='").append(CELESTE_CLARO).append("'>");
        for (String c : columnas) {
            s.append("<td class='th'>").append(esc(c).toUpperCase()).append("</td>");
        }
        return s.append("</tr>").toString();
    }

    /** Fila con fondo alternado; índice -1 = fila resaltada (verde suave). */
    private static String filaTabla(int indice, String... celdas) {
        String fondo = indice < 0 ? VERDE_CLARO : indice % 2 == 1 ? "#f6f8fb" : "#ffffff";
        StringBuilder s = new StringBuilder("<tr bgcolor='").append(fondo).append("'>");
        for (String c : celdas) {
            s.append("<td valign='top'>").append(c).append("</td>");
        }
        return s.append("</tr>").toString();
    }

    private static String insignia(String texto, String color, String fondo) {
        return "<span style='background-color:" + fondo + "; color:" + color
                + "; font-size:16pt; font-weight:bold'>&nbsp;" + texto + "&nbsp;</span>";
    }

    private static String linea() {
        return "<div style='border-top:1px solid " + LINEA + "; font-size:1px; margin-top:24px; margin-bottom:6px'>&nbsp;</div>";
    }

    private static String lista(List<String> items) {
        StringBuilder sb = new StringBuilder("<table width='100%' cellspacing='0' cellpadding='3'>");
        items.forEach(i -> sb.append("<tr><td width='14' valign='top'>&#8226;</td><td valign='top'>")
                .append(esc(i)).append("</td></tr>"));
        return sb.append("</table>").toString();
    }

    private static String listaNumerada(List<String> items) {
        StringBuilder sb = new StringBuilder("<table width='100%' cellspacing='0' cellpadding='6'>");
        int n = 1;
        for (String i : items) {
            sb.append("<tr><td width='26' valign='top'><font color='").append(CELESTE).append("'><b>")
                    .append(n++).append(".</b></font></td><td valign='top'>").append(esc(i)).append("</td></tr>");
        }
        return sb.append("</table>").toString();
    }

    private static int ordenPrioridad(String prioridad) {
        return switch (prioridad == null ? "" : prioridad.toLowerCase()) {
            case "alta" -> 0;
            case "media" -> 1;
            default -> 2;
        };
    }

    private static String[] colorPrioridad(String prioridad) {
        return switch (prioridad == null ? "" : prioridad.toLowerCase()) {
            case "alta" -> new String[]{ROJO, ROJO_CLARO};
            case "media" -> new String[]{AMBAR, AMBAR_CLARO};
            default -> new String[]{GRIS, FONDO};
        };
    }

    private static String unidad(Granularidad g, int cantidad) {
        if (g == Granularidad.MENSUAL) {
            return cantidad == 1 ? "mes" : "meses";
        }
        return cantidad == 1 ? "semana" : "semanas";
    }

    private static String recortar(String t, int max) {
        return t == null ? "" : t.length() <= max ? t : t.substring(0, max - 1) + "…";
    }

    private static String capitalizar(String t) {
        return t == null || t.isEmpty() ? "" : t.substring(0, 1).toUpperCase() + t.substring(1);
    }

    static String esc(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}