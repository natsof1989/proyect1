package clases;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Gestiona la configuracion y la conexion JDBC del proyecto.
 * La clase crea un archivo de configuracion con valores base para que puedas
 * completarlos cuando ya tengas tu servidor y tu base de datos disponibles.
 */
public final class conexion {

    private static final Path CONFIG_DIR = Paths.get("config");
    private static final Path CONFIG_FILE = CONFIG_DIR.resolve("database.properties");

    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/mi_base?useSSL=false&serverTimezone=UTC";
    private static final String DEFAULT_USER = "completar_usuario";
    private static final String DEFAULT_PASSWORD = "";

    private static String url;
    private static String usuario;
    private static String contrasena;

    static {
        cargarConfiguracion();
    }

    private conexion() {
    }

    /**
     * Carga la configuracion desde archivo. Si el archivo no existe, lo crea
     * con valores de ejemplo para que luego puedas editarlos.
     */
    public static synchronized void cargarConfiguracion() {
        Properties props = new Properties();

        try {
            asegurarArchivoDeConfiguracion();

            try (InputStream is = Files.newInputStream(CONFIG_FILE)) {
                props.load(is);
            }

            url = props.getProperty("url", DEFAULT_URL).trim();
            usuario = props.getProperty("usuario", DEFAULT_USER).trim();
            contrasena = props.getProperty("contrasena", DEFAULT_PASSWORD);
        } catch (IOException e) {
            url = DEFAULT_URL;
            usuario = DEFAULT_USER;
            contrasena = DEFAULT_PASSWORD;
        }
    }

    /**
     * Guarda la configuracion en disco y actualiza los valores en memoria.
     */
    public static synchronized void guardarConfiguracion(String nuevaUrl, String nuevoUsuario, String nuevaContrasena)
            throws IOException {
        Properties props = new Properties();

        url = limpiar(nuevaUrl, DEFAULT_URL);
        usuario = limpiar(nuevoUsuario, DEFAULT_USER);
        contrasena = nuevaContrasena != null ? nuevaContrasena : "";

        props.setProperty("url", url);
        props.setProperty("usuario", usuario);
        props.setProperty("contrasena", contrasena);

        Files.createDirectories(CONFIG_DIR);
        try (OutputStream os = Files.newOutputStream(CONFIG_FILE)) {
            props.store(os, "Configuracion de base de datos");
        }
    }

    /**
     * Indica si la configuracion ya fue completada con datos reales.
     */
    public static boolean estaConfigurada() {
        return url != null
                && !url.isBlank()
                && !DEFAULT_URL.equals(url)
                && usuario != null
                && !usuario.isBlank()
                && !DEFAULT_USER.equals(usuario);
    }

    /**
     * Devuelve una conexion activa cuando la configuracion ya esta completa.
     */
    public static Connection getConnection() throws SQLException {
        if (!estaConfigurada()) {
            throw new SQLException(
                    "La base de datos aun no esta configurada. Completa el archivo "
                            + CONFIG_FILE
                            + " o usa guardarConfiguracion(...) antes de conectarte."
            );
        }

        return DriverManager.getConnection(url, usuario, contrasena);
    }

    /**
     * Permite probar la conexion y saber si los datos actuales funcionan.
     */
    public static boolean probarConexion() {
        try (Connection ignored = getConnection()) {
            return true;
        } catch (SQLException ex) {
            return false;
        }
    }

    public static Path getRutaArchivoConfiguracion() {
        return CONFIG_FILE.toAbsolutePath();
    }

    public static String getUrl() {
        return url;
    }

    public static String getUsuario() {
        return usuario;
    }

    public static String getContrasena() {
        return contrasena;
    }

    private static void asegurarArchivoDeConfiguracion() throws IOException {
        if (Files.exists(CONFIG_FILE)) {
            return;
        }

        Files.createDirectories(CONFIG_DIR);

        Properties props = new Properties();
        props.setProperty("url", DEFAULT_URL);
        props.setProperty("usuario", DEFAULT_USER);
        props.setProperty("contrasena", DEFAULT_PASSWORD);

        try (OutputStream os = Files.newOutputStream(CONFIG_FILE)) {
            props.store(os, "Completa estos datos cuando tengas tu servidor y base de datos");
        }
    }

    private static String limpiar(String valor, String porDefecto) {
        if (valor == null || valor.isBlank()) {
            return porDefecto;
        }
        return valor.trim();
    }
}
