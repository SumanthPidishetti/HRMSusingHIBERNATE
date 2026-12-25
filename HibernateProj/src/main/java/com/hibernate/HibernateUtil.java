package com.hibernate;

import org.hibernate.SessionFactory;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.cfg.Configuration;
import org.hibernate.service.ServiceRegistry;

/**
 * Centralized singleton SessionFactory provider with environment variable overrides:
 *   HRMS_DB_URL      (e.g. jdbc:mysql://localhost:3306/hrms?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC)
 *   HRMS_DB_USER     (default: root)
 *   HRMS_DB_PASSWORD (default: empty string)
 */
public final class HibernateUtil {

    private static SessionFactory sessionFactory;

    private HibernateUtil() {
    }

    public static synchronized SessionFactory getSessionFactory() {
        if (sessionFactory == null || sessionFactory.isClosed()) {
            Configuration cfg = new Configuration().configure("hibernate.cfg.xml");

            overrideIfSet(cfg, "hibernate.connection.url", "HRMS_DB_URL");
            overrideIfSet(cfg, "hibernate.connection.username", "HRMS_DB_USER");
            String envPass = System.getenv("HRMS_DB_PASSWORD");
            if (envPass != null) {
                cfg.setProperty("hibernate.connection.password", envPass);
            }

            ServiceRegistry serviceRegistry = new StandardServiceRegistryBuilder()
                    .applySettings(cfg.getProperties())
                    .build();
            sessionFactory = cfg.buildSessionFactory(serviceRegistry);
        }
        return sessionFactory;
    }

    public static synchronized void shutdown() {
        if (sessionFactory != null && !sessionFactory.isClosed()) {
            sessionFactory.close();
        }
    }

    private static void overrideIfSet(Configuration cfg, String propertyName, String envName) {
        String value = System.getenv(envName);
        if (value != null && !value.trim().isEmpty()) {
            cfg.setProperty(propertyName, value.trim());
        }
    }
}
