package utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import herramientas.PrepararBase;

public class HibernateUtils {
    public static SessionFactory getSessionFactory() {
        // Cada Run empieza con los mismos datos, aunque otro ejercicio los haya cambiado.
        try {
            Path base = Files.createTempFile("profesores-ut03-", ".db");
            base.toFile().deleteOnExit();
            String url = "jdbc:sqlite:" + base.toUri() + "?foreign_keys=on";
            PrepararBase.cargarSql(url, PrepararBase.leerSqlDeEjemplo());
            return new Configuration().configure("hibernate.cfg.xml")
                    .setProperty("hibernate.connection.url", url)
                    .buildSessionFactory();
        } catch (IOException | SQLException e) {
            throw new IllegalStateException("No se pudo preparar la base del ejercicio.", e);
        }
    }
}
