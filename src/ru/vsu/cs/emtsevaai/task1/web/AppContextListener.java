package ru.vsu.cs.emtsevaai.task1.web;

import com.zaxxer.hikari.HikariDataSource;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import ru.vsu.cs.emtsevaai.task1.config.DatabaseConfig;
import ru.vsu.cs.emtsevaai.task1.config.DatabaseMigration;
import ru.vsu.cs.emtsevaai.task1.factory.FitnessStudioServices;

import javax.sql.DataSource;

@WebListener
public class AppContextListener implements ServletContextListener {

    public static final String SERVICES_ATTR = "fitnessStudioServices";

    private DataSource dataSource;

    @Override
    public void contextInitialized(ServletContextEvent event) {
        dataSource = DatabaseConfig.createDataSource();

        try {
            DatabaseMigration.migrate(dataSource);

            FitnessStudioServices services =
                    new FitnessStudioServices(dataSource);

            event.getServletContext().setAttribute(SERVICES_ATTR, services);
        } catch (RuntimeException e) {
            closeDataSource();
            throw e;
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        closeDataSource();
    }

    private void closeDataSource() {
        if (dataSource instanceof HikariDataSource pool) {
            pool.close();
        }
        dataSource = null;
    }
}