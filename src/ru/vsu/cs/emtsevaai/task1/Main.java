package ru.vsu.cs.emtsevaai.task1;

import ru.vsu.cs.emtsevaai.task1.config.DatabaseConfig;
import ru.vsu.cs.emtsevaai.task1.config.DatabaseMigration;
import ru.vsu.cs.emtsevaai.task1.factory.FitnessStudioFactory;

import javax.sql.DataSource;

public class Main {

    public static void main(String[] args) {
        DataSource dataSource = DatabaseConfig.createDataSource();

        DatabaseMigration.migrate(dataSource);

        FitnessStudioFactory.createConsoleUI(dataSource).start();
    }
}