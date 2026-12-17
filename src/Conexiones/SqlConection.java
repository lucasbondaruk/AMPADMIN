package Conexiones;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class SqlConection {

    private static final String PROPIEDAD_RUTA = "ampadmin.db.config";
    private static final String ARCHIVO = "db.properties";

    record Configuracion(String url, String usuario, String contrasena) {
    }

    private static volatile Configuracion cargada;

    public Connection getConexion() throws SQLException {
        Configuracion c = configuracion();
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Falta el driver de SQL Server (mssql-jdbc) en las librerías del proyecto.", e);
        }
        return DriverManager.getConnection(c.url(), c.usuario(), c.contrasena());
    }

    static Configuracion configuracion() throws SQLException {
        Configuracion c = cargada;
        if (c == null) {
            String ruta = System.getProperty(PROPIEDAD_RUTA);
            c = leer(Path.of(ruta != null && !ruta.isBlank() ? ruta : ARCHIVO));
            cargada = c;
        }
        return c;
    }

    static Configuracion leer(Path archivo) throws SQLException {
        Properties p = new Properties();
        try (Reader entrada = Files.newBufferedReader(archivo)) {
            p.load(entrada);
        } catch (NoSuchFileException e) {
            throw new SQLException("Falta el archivo " + ARCHIVO + ". Copiá db.properties.ejemplo como "
                    + ARCHIVO + " en la carpeta del proyecto y completá los datos de tu SQL Server.", e);
        } catch (IOException | SecurityException e) {
            throw new SQLException("No se pudo leer " + archivo + ".", e);
        }
        String usuario = valor(p, "usuario", "");
        String contrasena = p.getProperty("contrasena", "");
        if (usuario.isEmpty()) {
            throw new SQLException("En " + ARCHIVO + " falta el usuario de SQL Server.");
        }
        if (contrasena.isEmpty() || contrasena.startsWith("PEGAR")) {
            throw new SQLException("En " + ARCHIVO + " falta la contraseña de SQL Server.");
        }
        String url = valor(p, "url", "");
        if (url.isEmpty()) {
            String base = valor(p, "base", "");
            if (base.isEmpty()) {
                throw new SQLException("En " + ARCHIVO + " falta el nombre de la base de datos.");
            }
            String puerto = valor(p, "puerto", "");
            url = "jdbc:sqlserver://" + valor(p, "servidor", "localhost")
                    + (puerto.isEmpty() ? "" : ":" + puerto)
                    + ";databaseName=" + base
                    + ";encrypt=" + valor(p, "encrypt", "true")
                    + ";trustServerCertificate=" + valor(p, "trustServerCertificate", "true") + ";";
        } else if (!url.startsWith("jdbc:sqlserver://")) {
            throw new SQLException("En " + ARCHIVO + ", url tiene que empezar con jdbc:sqlserver://");
        }
        return new Configuracion(url, usuario, contrasena);
    }

    private static String valor(Properties p, String clave, String porDefecto) {
        String v = p.getProperty(clave);
        return v == null || v.isBlank() ? porDefecto : v.strip();
    }
}
