package Datos;

import Conexiones.SqlConection;
import Modelos.RegistroHistorialCaja;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;

public class DCierreCaja {
    public record Jornada(LocalDate fecha, List<RegistroHistorialCaja> registros) {}

    public Jornada consultarHoy() throws SQLException {
        try (Connection con = new SqlConection().getConexion()) {
            return consultarHoy(con);
        }
    }

    Jornada consultarHoy(Connection con) throws SQLException {
        LocalDate fecha;
        try (Statement consulta = con.createStatement();
             ResultSet resultado = consulta.executeQuery("SELECT CAST(GETDATE() AS date)")) {
            if (!resultado.next()) {
                throw new SQLException("No se pudo determinar la fecha de Caja.");
            }
            fecha = resultado.getObject(1, LocalDate.class);
        }
        return new Jornada(fecha, new DHistorialCaja().listarPorFechas(con, fecha, fecha));
    }
}
