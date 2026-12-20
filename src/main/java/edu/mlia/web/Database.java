package edu.mlia.web;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebListener;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import java.util.function.Function;

@WebListener
public class Database implements ServletContextListener {
    static final String KEY = Database.class.getName();

    @Override
    public void contextInitialized(ServletContextEvent event) {
        var config = new Configuration().addAnnotatedClass(User.class).addAnnotatedClass(Product.class);
        config.setProperty("hibernate.connection.url", setting("DB_URL","jdbc:h2:file:./data/jakarta-mvc;MODE=MySQL"));
        config.setProperty("hibernate.connection.username", setting("DB_USERNAME","sa"));
        config.setProperty("hibernate.connection.password", setting("DB_PASSWORD",""));
        config.setProperty("hibernate.hbm2ddl.auto", setting("DB_DDL_AUTO","update"));
        event.getServletContext().setAttribute(KEY,config.buildSessionFactory());
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        Object factory = event.getServletContext().getAttribute(KEY);
        if (factory instanceof SessionFactory sessionFactory) sessionFactory.close();
    }

    static <T> T transaction(ServletContext context, Function<Session,T> work) {
        var factory=(SessionFactory)context.getAttribute(KEY);
        try (var session=factory.openSession()) {
            var tx=session.beginTransaction();
            try {
                T result=work.apply(session);
                tx.commit();
                return result;
            } catch (RuntimeException failure) {
                if(tx.isActive()) tx.rollback();
                throw failure;
            }
        }
    }

    private String setting(String key,String localDefault) {
        return System.getenv().getOrDefault(key,localDefault);
    }
}
