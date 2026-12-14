package herramientas;

import org.hibernate.cfg.Configuration;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Crea la base SQLite de hibernate.cfg.xml a partir del SQL de ejemplo.
 * Si la base ya existe no hace nada, salvo que se pase el argumento --recrear.
 */
public class PrepararBase {
    private static final Path SCRIPT = Path.of("datos", "inicial.sql");

    public static void main(String[] args) throws IOException, SQLException {
        String url = new Configuration().configure("hibernate.cfg.xml")
                .getProperty("hibernate.connection.url");
        Path base = Path.of(url.substring("jdbc:sqlite:".length()).split("\\?")[0]);
        boolean recrear = args.length > 0 && args[0].equals("--recrear");

        if (Files.exists(base)) {
            if (!recrear) {
                System.out.println("La base " + base + " ya existe; no se modifica. Usa --recrear para volver a crearla.");
                return;
            }
            Files.delete(base);
            System.out.println("Base anterior eliminada: " + base);
        }
        if (base.getParent() != null) {
            Files.createDirectories(base.getParent());
        }

        String sql = Files.exists(SCRIPT) ? Files.readString(SCRIPT, StandardCharsets.UTF_8) : leerSqlDeEjemplo();
        int sentencias = cargarSql(url, sql);
        System.out.println("Base creada: " + base + " (" + sentencias + " sentencias)");
    }

    public static String leerSqlDeEjemplo() throws IOException {
        try (InputStream entrada = PrepararBase.class.getResourceAsStream("/inicial.sql")) {
            if (entrada == null) {
                throw new IOException("No se encuentra el recurso inicial.sql");
            }
            return new String(entrada.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    public static int cargarSql(String url, String sql) throws SQLException {
        int sentencias = 0;
        try (Connection conexion = DriverManager.getConnection(url)) {
            conexion.setAutoCommit(false);
            try (Statement st = conexion.createStatement()) {
                for (String sentencia : sql.split(";\\s*(\\r?\\n|$)")) {
                    String limpia = sentencia.lines()
                            .filter(linea -> !linea.strip().startsWith("--"))
                            .reduce("", (a, b) -> a + b + "\n").strip();
                    if (!limpia.isEmpty()) {
                        st.execute(limpia);
                        sentencias++;
                    }
                }
                conexion.commit();
            } catch (SQLException e) {
                conexion.rollback();
                throw e;
            }
        }
        return sentencias;
    }
}
