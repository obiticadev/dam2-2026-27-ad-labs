package comun;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class HibernateUtils {
    public static SessionFactory abrir(String configuracion) {
        return new Configuration().configure(configuracion).buildSessionFactory();
    }
}
