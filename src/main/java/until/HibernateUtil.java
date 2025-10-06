package until;

import model.User;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.HibernateException;

import java.util.Properties;

@Slf4j
public class HibernateUtil {

    private static final SessionFactory sessionFactory = buildSessionFactory();


    private static SessionFactory buildSessionFactory() {
        try {
            Configuration configuration = new Configuration();


            Properties props = new Properties();
            try (var in = HibernateUtil.class.getClassLoader().getResourceAsStream("hibernate.properties")) {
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


    public static SessionFactory buildTestSessionFactory(String jdbcUrl, String username, String password) {
        try {
            Configuration configuration = new Configuration();

            Properties props = new Properties();
            props.setProperty("hibernate.connection.driver_class", "org.postgresql.Driver");
            props.setProperty("hibernate.connection.url", jdbcUrl);
            props.setProperty("hibernate.connection.username", username);
            props.setProperty("hibernate.connection.password", password);
            props.setProperty("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");
            props.setProperty("hibernate.hbm2ddl.auto", "create-drop");

            configuration.setProperties(props);
            configuration.addAnnotatedClass(User.class);

            StandardServiceRegistryBuilder registryBuilder =
                    new StandardServiceRegistryBuilder().applySettings(configuration.getProperties());

            return configuration.buildSessionFactory(registryBuilder.build());
        } catch (HibernateException ex) {
            log.error("Failed to build test SessionFactory", ex);
            throw new RuntimeException(ex);
        }
    }
}
