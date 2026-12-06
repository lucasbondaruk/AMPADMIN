package Datos;

import Modelos.DetalleDevolucion;
import Modelos.Devolucion;
import Modelos.Rol;
import Modelos.Usuario;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DDevolucion {

    public record CobroVinculado(int idMovimientoCaja, LocalDateTime fecha, BigDecimal monto,
            Integer idMetodoPago) {
    }

    public record VentaPorBoleta(int idVenta, int numVenta, LocalDate fecha, int idCliente,
            String cliente, String estado, String modalidad, BigDecimal total, int cuotas,
            BigDecimal interes, CobroVinculado cobroVinculado) {
    }

    public record RenglonVendido(int idDetalleVenta, int idProducto, int codigo, String descripcion,
            int cantidadVendida, BigDecimal precioUnitario, BigDecimal descuentoUnitario,
            BigDecimal importeNeto, BigDecimal importeConImpuestos, long cantidadDevuelta,
            BigDecimal importeNetoDevuelto, BigDecimal importeDevuelto) {
    }

    public record EntradaHistorial(Devolucion devolucion, int numVenta, String cliente,
            BigDecimal importeDevuelto) {
    }

    public record RenglonComprobante(int codigo, String producto, int cantidad, BigDecimal importe) {
    }

    public record DatosComprobante(Devolucion devolucion, int numVenta, String cliente, String responsable,
            List<RenglonComprobante> renglones) {
        public DatosComprobante {
            renglones = List.copyOf(renglones);
        }

        public BigDecimal total() {
            return renglones.stream().map(RenglonComprobante::importe).reduce(BigDecimal.ZERO, BigDecimal::add);
        }
    }

    private static final String VENTA = """
            SELECT v.idVenta, v.numVenta, v.fecha, v.idCliente, c.razonSocial, v.estado,
                   v.modalidad, v.total, v.cuotas, v.interes,
                   m.idMovimientoCaja, m.fecha AS fechaCobro, m.monto AS montoCobrado, m.idMetodoPago
              FROM dbo.Venta v
            """;
    private static final String COBRO_Y_CLIENTE = """
              LEFT JOIN dbo.Cliente c ON c.idCliente = v.idCliente
              LEFT JOIN dbo.MovimientoCaja m ON m.idVenta = v.idVenta AND m.tipoMovimiento = 'Ingreso'
            """;
    private static final String COLUMNAS_DEVOLUCION = """
            d.idDevolucion, d.idVenta, d.modalidadCompensacion, d.motivo, d.reponeStock,
            d.fechaRegistro, d.idUsuarioRegistro, d.estado, d.idMovimientoCaja
            """;

    /** Aplica el perfil del índice filtrado a la conexión que usará Negocio. */
    public void configurarSesionEscritura(Connection con) throws SQLException {
        if (!con.getAutoCommit()) {
            throw new SQLException("Configure la sesión antes de iniciar la transacción de devolución.");
        }
        try (Statement st = con.createStatement()) {
            st.execute("""
                    SET ANSI_NULLS ON;
                    SET ANSI_PADDING ON;
                    SET ANSI_WARNINGS ON;
                    SET ARITHABORT ON;
                    SET CONCAT_NULL_YIELDS_NULL ON;
                    SET QUOTED_IDENTIFIER ON;
                    SET NUMERIC_ROUNDABORT OFF;
                    """);
        }
    }

    public Optional<VentaPorBoleta> buscarPorBoleta(Connection con, int numVenta) throws SQLException {
        return consultarVenta(con, VENTA + COBRO_Y_CLIENTE + " WHERE v.numVenta = ?", numVenta);
    }

    public Optional<Usuario> buscarUsuarioResponsable(Connection con, int idUsuario) throws SQLException {
        String sql = """
                SELECT u.estado, r.idRol, r.nomRol
                  FROM dbo.Usuario u WITH (HOLDLOCK)
                  JOIN dbo.Rol r WITH (HOLDLOCK) ON r.idRol = u.idRol
                 WHERE u.id = ?
                """;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                Rol rol = new Rol();
                rol.setIdRol(rs.getInt("idRol"));
                rol.setNomRol(rs.getString("nomRol"));
                Usuario usuario = new Usuario();
                usuario.setId(idUsuario);
                usuario.setEstado(rs.getString("estado"));
                usuario.setIdRol(rol);
                return Optional.of(usuario);
            }
        }
    }

    /** Serializa las devoluciones de esta venta hasta el fin de la transacción del llamador. */
    public Optional<VentaPorBoleta> bloquearVenta(Connection con, int idVenta) throws SQLException {
        exigirTransaccion(con);
        return consultarVenta(con, VENTA + " WITH (UPDLOCK, HOLDLOCK) " + COBRO_Y_CLIENTE
                + " WHERE v.idVenta = ?", idVenta);
    }

    private Optional<VentaPorBoleta> consultarVenta(Connection con, String sql, int clave) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, clave);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                Integer idMovimiento = rs.getObject("idMovimientoCaja", Integer.class);
                CobroVinculado cobro = null;
                if (idMovimiento != null) {
                    cobro = new CobroVinculado(idMovimiento, rs.getTimestamp("fechaCobro").toLocalDateTime(),
                            rs.getBigDecimal("montoCobrado"), rs.getObject("idMetodoPago", Integer.class));
                }
                return Optional.of(new VentaPorBoleta(rs.getInt("idVenta"), rs.getInt("numVenta"),
                        rs.getObject("fecha", LocalDate.class), rs.getInt("idCliente"),
                        rs.getString("razonSocial"), rs.getString("estado"), rs.getString("modalidad"),
                        rs.getBigDecimal("total"), rs.getInt("cuotas"), rs.getBigDecimal("interes"), cobro));
            }
        }
    }

    /** Los acumulados se leen después de bloquear la venta cuando se va a registrar una devolución. */
    public List<RenglonVendido> listarRenglonesVenta(Connection con, int idVenta) throws SQLException {
        String sql = """
                SELECT dv.idDetalleVenta, p.idProducto, p.codigo, p.descripcion, dv.cantidad,
                       dv.precioUnitario, dv.descuento, dv.importe, dv.importeConImpuestos,
                       COALESCE(a.cantidad, 0) AS cantidadDevuelta,
                       COALESCE(a.neto, 0) AS importeNetoDevuelto,
                       COALESCE(a.total, 0) AS importeDevuelto
                  FROM dbo.DetalleVenta dv
                  JOIN dbo.Producto p ON p.idProducto = dv.idProducto
                  OUTER APPLY (
                      SELECT SUM(CONVERT(BIGINT, dd.cantidad)) AS cantidad,
                             SUM(dd.importeNetoDevuelto) AS neto, SUM(dd.importeDevuelto) AS total
                        FROM dbo.DetalleDevolucion dd
                       WHERE dd.idDetalleVenta = dv.idDetalleVenta
                  ) a
                 WHERE dv.idVenta = ?
                 ORDER BY dv.idDetalleVenta
                """;
        List<RenglonVendido> renglones = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idVenta);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    renglones.add(new RenglonVendido(rs.getInt("idDetalleVenta"), rs.getInt("idProducto"),
                            rs.getInt("codigo"), rs.getString("descripcion"), rs.getInt("cantidad"),
                            rs.getBigDecimal("precioUnitario"), rs.getBigDecimal("descuento"),
                            rs.getBigDecimal("importe"), rs.getBigDecimal("importeConImpuestos"),
                            rs.getLong("cantidadDevuelta"), rs.getBigDecimal("importeNetoDevuelto"),
                            rs.getBigDecimal("importeDevuelto")));
                }
            }
        }
        return renglones;
    }

    public int insertar(Connection con, Devolucion devolucion) throws SQLException {
        exigirTransaccion(con);
        String sql = """
                INSERT INTO dbo.Devolucion (idVenta, modalidadCompensacion, motivo, reponeStock,
                                            idUsuarioRegistro, idMovimientoCaja)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, devolucion.getIdVenta());
            ps.setString(2, devolucion.getModalidadCompensacion());
            ps.setString(3, devolucion.getMotivo());
            ps.setBoolean(4, devolucion.isReponeStock());
            ps.setInt(5, devolucion.getIdUsuarioRegistro());
            ps.setObject(6, devolucion.getIdMovimientoCaja(), Types.INTEGER);
            if (ps.executeUpdate() != 1) {
                throw new SQLException("La cabecera de devolución no afectó exactamente una fila.");
            }
            try (ResultSet ids = ps.getGeneratedKeys()) {
                if (!ids.next()) {
                    throw new SQLException("No se recuperó la identidad de la devolución.");
                }
                int id = ids.getInt(1);
                if (id <= 0 || ids.next()) {
                    throw new SQLException("La identidad generada para la devolución es inválida.");
                }
                return id;
            }
        }
    }

    public void insertarDetalle(Connection con, DetalleDevolucion detalle) throws SQLException {
        exigirTransaccion(con);
        String sql = """
                INSERT INTO dbo.DetalleDevolucion (idDevolucion, idDetalleVenta, cantidad,
                                                  importeNetoDevuelto, importeDevuelto)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, detalle.getIdDevolucion());
            ps.setInt(2, detalle.getIdDetalleVenta());
            ps.setInt(3, detalle.getCantidad());
            ps.setBigDecimal(4, detalle.getImporteNetoDevuelto());
            ps.setBigDecimal(5, detalle.getImporteDevuelto());
            if (ps.executeUpdate() != 1) {
                throw new SQLException("El detalle de devolución no afectó exactamente una fila.");
            }
        }
    }

    public Optional<Devolucion> buscarPorId(Connection con, int idDevolucion) throws SQLException {
        String sql = "SELECT " + COLUMNAS_DEVOLUCION + " FROM dbo.Devolucion d WHERE d.idDevolucion = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idDevolucion);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapearDevolucion(rs)) : Optional.empty();
            }
        }
    }

    public List<DetalleDevolucion> listarDetalles(Connection con, int idDevolucion) throws SQLException {
        String sql = """
                SELECT idDevolucion, idDetalleVenta, cantidad, importeNetoDevuelto, importeDevuelto
                  FROM dbo.DetalleDevolucion
                 WHERE idDevolucion = ?
                 ORDER BY idDetalleVenta
                """;
        List<DetalleDevolucion> detalles = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idDevolucion);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    detalles.add(new DetalleDevolucion(rs.getInt("idDevolucion"), rs.getInt("idDetalleVenta"),
                            rs.getInt("cantidad"), rs.getBigDecimal("importeNetoDevuelto"),
                            rs.getBigDecimal("importeDevuelto")));
                }
            }
        }
        return detalles;
    }

    public List<EntradaHistorial> listarHistorial(Connection con) throws SQLException {
        return listarHistorial(con, null, null);
    }

    public List<EntradaHistorial> listarHistorial(Connection con, LocalDate desde, LocalDate hasta)
            throws SQLException {
        String sql = "SELECT " + COLUMNAS_DEVOLUCION + """
                , v.numVenta, c.razonSocial, COALESCE(a.total, 0) AS importeDevuelto
                  FROM dbo.Devolucion d
                  JOIN dbo.Venta v ON v.idVenta = d.idVenta
                  LEFT JOIN dbo.Cliente c ON c.idCliente = v.idCliente
                  OUTER APPLY (
                      SELECT SUM(dd.importeDevuelto) AS total
                        FROM dbo.DetalleDevolucion dd
                       WHERE dd.idDevolucion = d.idDevolucion
                  ) a
                """ + (desde == null ? "" : " WHERE d.fechaRegistro >= ? AND d.fechaRegistro < ?")
                + " ORDER BY d.fechaRegistro DESC, d.idDevolucion DESC";
        List<EntradaHistorial> historial = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            if (desde != null) {
                ps.setTimestamp(1, java.sql.Timestamp.valueOf(desde.atStartOfDay()));
                ps.setTimestamp(2, java.sql.Timestamp.valueOf(hasta.plusDays(1).atStartOfDay()));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    historial.add(new EntradaHistorial(mapearDevolucion(rs), rs.getInt("numVenta"),
                            rs.getString("razonSocial"), rs.getBigDecimal("importeDevuelto")));
                }
            }
        }
        return historial;
    }

    public Optional<DatosComprobante> buscarComprobante(Connection con, int idDevolucion) throws SQLException {
        String sql = "SELECT " + COLUMNAS_DEVOLUCION + """
                , v.numVenta, c.razonSocial, u.usuario AS responsable, p.codigo, p.descripcion,
                  dd.cantidad, dd.importeDevuelto
                  FROM dbo.Devolucion d
                  JOIN dbo.Venta v ON v.idVenta = d.idVenta
                  LEFT JOIN dbo.Cliente c ON c.idCliente = v.idCliente
                  JOIN dbo.Usuario u ON u.id = d.idUsuarioRegistro
                  JOIN dbo.DetalleDevolucion dd ON dd.idDevolucion = d.idDevolucion
                  JOIN dbo.DetalleVenta dv ON dv.idDetalleVenta = dd.idDetalleVenta
                  JOIN dbo.Producto p ON p.idProducto = dv.idProducto
                 WHERE d.idDevolucion = ?
                 ORDER BY dd.idDetalleVenta
                """;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idDevolucion);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                Devolucion devolucion = mapearDevolucion(rs);
                int boleta = rs.getInt("numVenta");
                String cliente = rs.getString("razonSocial");
                String responsable = rs.getString("responsable");
                List<RenglonComprobante> renglones = new ArrayList<>();
                do {
                    renglones.add(new RenglonComprobante(rs.getInt("codigo"), rs.getString("descripcion"),
                            rs.getInt("cantidad"), rs.getBigDecimal("importeDevuelto")));
                } while (rs.next());
                return Optional.of(new DatosComprobante(devolucion, boleta, cliente, responsable, renglones));
            }
        }
    }

    private static Devolucion mapearDevolucion(ResultSet rs) throws SQLException {
        return new Devolucion(rs.getInt("idDevolucion"), rs.getInt("idVenta"),
                rs.getString("modalidadCompensacion"), rs.getString("motivo"), rs.getBoolean("reponeStock"),
                rs.getTimestamp("fechaRegistro"), rs.getInt("idUsuarioRegistro"),
                rs.getString("estado"), rs.getObject("idMovimientoCaja", Integer.class));
    }

    private static void exigirTransaccion(Connection con) throws SQLException {
        if (con.getAutoCommit()) {
            throw new SQLException("La operación requiere una conexión con autocommit desactivado.");
        }
    }
}
