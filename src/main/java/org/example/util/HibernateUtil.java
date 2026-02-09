package org.example.util;

import org.hibernate.SessionFactory;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.cfg.Configuration;

public class HibernateUtil {
    private static SessionFactory sessionFactory;
    private static String overrideUrl;
    private static String overrideUsername;
    private static String overridePassword;

    public static void setOverrideUrl(String url) {
        overrideUrl = url;
    }

    public static void setOverrideUsername(String username) {
        overrideUsername = username;
    }

    public static void setOverridePassword(String password) {
        overridePassword = password;
    }

    public static SessionFactory getSessionFactory() {
        if (sessionFactory == null) {
            try {
                Configuration configuration = new Configuration().configure();

                if (overrideUrl != null) {
                    configuration.setProperty("hibernate.connection.url", overrideUrl);
                }
                if (overrideUsername != null) {
                    configuration.setProperty("hibernate.connection.username", overrideUsername);
                }
                if (overridePassword != null && !overridePassword.isEmpty()) {
                    configuration.setProperty("hibernate.connection.password", overridePassword);
                }

                StandardServiceRegistryBuilder registryBuilder =
                        new StandardServiceRegistryBuilder().applySettings(configuration.getProperties());

                StandardServiceRegistry registry = registryBuilder.build();
                sessionFactory = new MetadataSources(registry)
                        .buildMetadata()
                        .buildSessionFactory();

            } catch (Exception e) {
                if (sessionFactory != null) {
                    sessionFactory.close();
                }
                throw new RuntimeException("Ошибка при создании SessionFactory", e);
            }
        }
        return sessionFactory;
    }

    public static void shutdown() {
        if (sessionFactory != null) {
            sessionFactory.close();
        }
    }
}
