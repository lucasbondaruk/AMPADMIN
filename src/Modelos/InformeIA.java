package Modelos;

import java.time.LocalDate;
import java.util.List;

public record InformeIA(
        LocalDate desde,
        LocalDate hasta,
        Granularidad granularidad,
        Kpis kpis,
        List<PuntoSerie> historico,
        Pronostico pronostico,
        List<ItemRanking> topProductos,
        List<ItemRanking> ventasPorRubro,
        List<ItemRanking> ventasPorMetodoPago,
        List<ItemRanking> promedioPorDiaSemana,
        List<ProductoCritico> stockCritico,
        CalidadDatos calidad,
        List<Hallazgo> hallazgos,
        List<VentasVendedor> vendedores,
        AnalisisIA analisis,
        String errorIA,
        PuntoSerie periodoEnCurso,
        List<ItemRanking> masVendidos) {

    public InformeIA {
        masVendidos = masVendidos == null ? List.of() : masVendidos;
    }

    public InformeIA(LocalDate desde, LocalDate hasta, Granularidad granularidad, Kpis kpis,
            List<PuntoSerie> historico, Pronostico pronostico, List<ItemRanking> topProductos,
            List<ItemRanking> ventasPorRubro, List<ItemRanking> ventasPorMetodoPago,
            List<ItemRanking> promedioPorDiaSemana, List<ProductoCritico> stockCritico, CalidadDatos calidad,
            List<Hallazgo> hallazgos, List<VentasVendedor> vendedores, AnalisisIA analisis, String errorIA,
            PuntoSerie periodoEnCurso) {
        this(desde, hasta, granularidad, kpis, historico, pronostico, topProductos, ventasPorRubro,
                ventasPorMetodoPago, promedioPorDiaSemana, stockCritico, calidad, hallazgos, vendedores, analisis,
                errorIA, periodoEnCurso, null);
    }

    public InformeIA(LocalDate desde, LocalDate hasta, Granularidad granularidad, Kpis kpis,
            List<PuntoSerie> historico, Pronostico pronostico, List<ItemRanking> topProductos,
            List<ItemRanking> ventasPorRubro, List<ItemRanking> ventasPorMetodoPago,
            List<ItemRanking> promedioPorDiaSemana, List<ProductoCritico> stockCritico, CalidadDatos calidad,
            List<Hallazgo> hallazgos, List<VentasVendedor> vendedores, AnalisisIA analisis, String errorIA) {
        this(desde, hasta, granularidad, kpis, historico, pronostico, topProductos, ventasPorRubro,
                ventasPorMetodoPago, promedioPorDiaSemana, stockCritico, calidad, hallazgos, vendedores, analisis,
                errorIA, null, null);
    }

    public enum Granularidad {
        MENSUAL(12, "Mensual"),
        SEMANAL(52, "Semanal");

        public final int periodoEstacional;
        private final String etiqueta;

        Granularidad(int periodoEstacional, String etiqueta) {
            this.periodoEstacional = periodoEstacional;
            this.etiqueta = etiqueta;
        }

        public LocalDate inicioDePeriodo(LocalDate fecha) {
            return switch (this) {
                case MENSUAL -> fecha.withDayOfMonth(1);
                case SEMANAL -> fecha.minusDays(fecha.getDayOfWeek().getValue() - 1L);
            };
        }

        public LocalDate siguiente(LocalDate inicioPeriodo) {
            return switch (this) {
                case MENSUAL -> inicioPeriodo.plusMonths(1);
                case SEMANAL -> inicioPeriodo.plusWeeks(1);
            };
        }

        @Override
        public String toString() {
            return etiqueta;
        }
    }

    public record Kpis(double ingresos, long cantidadVentas,
                       double ingresosAnterior, long cantidadVentasAnterior) {

        public double ticketPromedio() {
            return cantidadVentas == 0 ? 0 : ingresos / cantidadVentas;
        }

        public double ticketPromedioAnterior() {
            return cantidadVentasAnterior == 0 ? 0 : ingresosAnterior / cantidadVentasAnterior;
        }

        public double variacionIngresos() {
            return variacion(ingresos, ingresosAnterior);
        }

        public double variacionCantidad() {
            return variacion(cantidadVentas, cantidadVentasAnterior);
        }

        public double variacionTicket() {
            return variacion(ticketPromedio(), ticketPromedioAnterior());
        }

        private static double variacion(double actual, double anterior) {
            return anterior == 0 ? Double.NaN : (actual - anterior) / anterior * 100.0;
        }
    }

    public record PuntoSerie(LocalDate inicio, double valor) {}

    public record ItemRanking(String nombre, double importe, double cantidad) {}

    public record ProductoCritico(int codigo, String descripcion, int stockActual,
                                  int stockMinimo, double ventaDiariaPromedio) {

        public double diasCobertura() {
            return ventaDiariaPromedio <= 0 ? Double.POSITIVE_INFINITY : stockActual / ventaDiariaPromedio;
        }
    }

    public record Pronostico(String metodo, List<PuntoSerie> valores,
                             List<PuntoSerie> limiteInferior, List<PuntoSerie> limiteSuperior,
                             double mape, double errorMedio, List<EvaluacionModelo> evaluados,
                             String advertencia) {

        public double totalEsperado() {
            return valores.stream().mapToDouble(PuntoSerie::valor).sum();
        }
    }

    public record EvaluacionModelo(String nombre, double errorMedio, double mape) {}

    public record Problema(String tipo, String detalle, int cantidad, boolean excluido) {}

    public record CalidadDatos(List<Problema> problemas, List<PuntoSerie> periodosAtipicos,
                               int ticketsAtipicos, boolean serieCorregida) {}

    public record Hallazgo(String id, String categoria, String texto, int importancia) {}

    public record VentasVendedor(Integer id, String usuario, String rol, String estado,
                                 double ingresos, long cantidad,
                                 List<PuntoSerie> porPeriodo, List<Long> ventasPorPeriodo) {

        public double ticketPromedio() {
            return cantidad == 0 ? 0 : ingresos / cantidad;
        }

        @Override
        public String toString() {
            String s = usuario + (rol == null ? "" : " (" + rol + ")");
            return estado != null && !estado.equalsIgnoreCase("Activo") ? s + " - " + estado : s;
        }
    }

    public record Recomendacion(String titulo, String detalle, String prioridad, List<String> basadoEn) {}

    public record AnalisisIA(String resumen, List<String> interpretacion,
                             List<Recomendacion> recomendaciones, List<String> alertas,
                             String comentarioPronostico, String fuente) {}
}
