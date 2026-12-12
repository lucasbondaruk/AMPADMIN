package Negocio;

import Datos.DTransferencia;
import Modelos.Rol;
import Modelos.Transferencia;
import Modelos.Usuario;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class NTransferencia {

    private final DTransferencia datos;
    private final NUsuario usuarios;

    public NTransferencia() {
        this(new DTransferencia(), new NUsuario());
    }

    NTransferencia(DTransferencia datos, NUsuario usuarios) {
        this.datos = datos;
        this.usuarios = usuarios;
    }

    public Transferencia registrar(Usuario autenticado, String tipo, BigDecimal monto,
            String motivo, String referenciaBancaria) throws Exception {
        int responsable = autorizar(autenticado, false);
        Transferencia transferencia = new Transferencia();
        transferencia.setTipo(normalizarTipo(tipo));
        transferencia.setMonto(validarMonto(monto));
        transferencia.setMotivo(validarMotivo(motivo));
        transferencia.setReferenciaBancaria(normalizarReferencia(referenciaBancaria));
        transferencia.setIdUsuarioRegistro(responsable);
        // El DAO deja la fecha, el comprobante y el estado inicial a SQL Server.
        return datos.insertar(transferencia);
    }

    public void modificar(Usuario autenticado, int idTransferencia, BigDecimal monto, String motivo)
            throws Exception {
        int responsable = autorizar(autenticado, false);
        validarId(idTransferencia);
        if (!datos.modificar(idTransferencia, validarMonto(monto), validarMotivo(motivo), responsable)) {
            throw new IllegalStateException("La transferencia no existe o ya está cerrada. Actualice el listado.");
        }
    }

    public void cerrar(Usuario autenticado, int idTransferencia) throws Exception {
        int responsable = autorizar(autenticado, true);
        validarId(idTransferencia);
        if (!datos.cerrar(idTransferencia, responsable)) {
            throw new IllegalStateException("La transferencia no existe o ya está cerrada. Actualice el listado.");
        }
    }

    public Transferencia buscarPorId(int idTransferencia) throws SQLException {
        validarId(idTransferencia);
        return datos.buscarPorId(idTransferencia);
    }

    public List<Transferencia> listar() throws SQLException {
        return datos.listar();
    }

    public List<Transferencia> listarPorFechas(LocalDate desde, LocalDate hasta, String tipo)
            throws SQLException {
        if (desde == null || hasta == null || desde.isAfter(hasta)) {
            throw new IllegalArgumentException("Indique un rango de fechas válido.");
        }
        String filtro = tipo != null && "Todos".equalsIgnoreCase(tipo.strip())
                ? "Todos" : normalizarTipo(tipo);
        return datos.listarPorFechas(desde, hasta, filtro);
    }

    private int autorizar(Usuario autenticado, boolean cierre) throws Exception {
        if (autenticado == null || autenticado.getId() <= 0 || autenticado.getIdRol() == null) {
            throw new SecurityException("Se requiere una sesión autenticada.");
        }
        Usuario actual = usuarios.buscarPorId(autenticado.getId());
        Rol rol = actual == null ? null : actual.getIdRol();
        if (rol == null || !"Activo".equalsIgnoreCase(actual.getEstado())
                || rol.getIdRol() <= 0 || rol.getIdRol() != autenticado.getIdRol().getIdRol()) {
            throw new SecurityException("La sesión no tiene un usuario activo con el mismo rol. Vuelva a ingresar.");
        }
        String nombre = rol.getNomRol() == null ? "" : rol.getNomRol().strip();
        boolean gerente = "Gerente".equalsIgnoreCase(nombre);
        if (cierre && !gerente) {
            throw new SecurityException("Solo Gerencia puede cerrar transferencias.");
        }
        if (!cierre && !gerente && !"Cajero".equalsIgnoreCase(nombre)) {
            throw new SecurityException("El rol no está autorizado para registrar o modificar transferencias.");
        }
        return actual.getId();
    }

    private static void validarId(int idTransferencia) {
        if (idTransferencia <= 0) {
            throw new IllegalArgumentException("El identificador de la transferencia debe ser mayor a cero.");
        }
    }

    private static String normalizarTipo(String tipo) {
        String valor = tipo == null ? "" : tipo.strip();
        if ("Ingreso".equalsIgnoreCase(valor)) {
            return "Ingreso";
        }
        if ("Egreso".equalsIgnoreCase(valor)) {
            return "Egreso";
        }
        throw new IllegalArgumentException("El tipo debe ser Ingreso o Egreso.");
    }

    private static BigDecimal validarMonto(BigDecimal monto) {
        if (monto == null || monto.signum() <= 0 || (long) monto.precision() - monto.scale() > 16
                || monto.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException(
                    "Ingresá un monto mayor que cero, con hasta 16 dígitos enteros y dos decimales.");
        }
        return monto.setScale(2, RoundingMode.UNNECESSARY);
    }

    private static String validarMotivo(String motivo) {
        String valor = motivo == null ? "" : motivo.strip();
        if (valor.isEmpty() || valor.length() > 250) {
            throw new IllegalArgumentException("El motivo es obligatorio y admite hasta 250 caracteres.");
        }
        return valor;
    }

    private static String normalizarReferencia(String referenciaBancaria) {
        String valor = referenciaBancaria == null ? "" : referenciaBancaria.strip();
        if (valor.length() > 100) {
            throw new IllegalArgumentException("La referencia bancaria admite hasta 100 caracteres.");
        }
        return valor.isEmpty() ? null : valor;
    }
}
