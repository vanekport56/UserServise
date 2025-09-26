package until;

import model.User;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.HibernateException;

import java.io.InputStream;
import java.util.Properties;

@Slf4j
public class HibernateUtil {
    private static final SessionFactory sessionFactory = buildSessionFactory();

    private static SessionFactory buildSessionFactory() {
        try {
            Configuration configuration = new Configuration();

            // подключение бд через файл пропертис
            Properties props = new Properties();
            try (InputStream in = HibernateUtil.class.getClassLoader().getResourceAsStream("hibernate.properties")) {
                if (in == null) throw new RuntimeException("hibernate.properties not found in resources");
                props.load(in);
            }

            configuration.setProperties(props);


            configuration.addAnnotatedClass(User.class);

            StandardServiceRegistryBuilder registryBuilder =
                    new StandardServiceRegistryBuilder().applySettings(configuration.getProperties());

            return configuration.buildSessionFactory(registryBuilder.build());
        } catch (HibernateException ex) {
            log.error("Failed to build SessionFactory", ex);
            throw new ExceptionInInitializerError(ex);
        } catch (Exception ex) {
            log.error("Unexpected error building SessionFactory", ex);
            throw new ExceptionInInitializerError(ex);
        }
    }


    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }

    public static void shutdown() {
        getSessionFactory().close();
    }
}