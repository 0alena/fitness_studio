package ru.vsu.cs.emtsevaai.task1.repository.jdbc;

import ru.vsu.cs.emtsevaai.task1.entity.Trainer;
import ru.vsu.cs.emtsevaai.task1.ex.AppException;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class JdbcTrainerRepository
        extends AbstractJdbcRepository<Trainer> {

    private static final String SQL_SAVE =
            "INSERT INTO trainers (id, full_name, phone, experience_years) " +
                    "VALUES (?, ?, ?, ?) " +
                    "ON CONFLICT (id) DO UPDATE SET " +
                    "full_name = EXCLUDED.full_name, " +
                    "phone = EXCLUDED.phone, " +
                    "experience_years = EXCLUDED.experience_years";

    private static final String SQL_FIND_BY_ID =
            "SELECT id, full_name, phone, experience_years " +
                    "FROM trainers WHERE id = ?";

    private static final String SQL_FIND_ALL =
            "SELECT id, full_name, phone, experience_years FROM trainers";

    private static final String SQL_DELETE =
            "DELETE FROM trainers WHERE id = ?";

    private static final String SQL_EXISTS =
            "SELECT EXISTS(SELECT 1 FROM trainers WHERE id = ?)";

    public JdbcTrainerRepository(DataSource dataSource) {
        super(dataSource);
    }

    @Override
    public Trainer save(Trainer trainer) {
        validateEntity(trainer);

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(SQL_SAVE)) {

            statement.setObject(1, trainer.getId());
            statement.setString(2, trainer.getFullName());
            statement.setString(3, trainer.getPhone());
            statement.setInt(4, trainer.getExperienceYears());

            statement.executeUpdate();
            return trainer;

        } catch (SQLException e) {
            throw new AppException("Ошибка при сохранении тренера", e);
        }
    }

    @Override
    public Optional<Trainer> findById(UUID id) {
        if (id == null) {
            return Optional.empty();
        }

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(SQL_FIND_BY_ID)) {

            statement.setObject(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapTrainer(resultSet));
                }
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new AppException("Ошибка при поиске тренера", e);
        }
    }

    @Override
    public List<Trainer> findAll() {
        List<Trainer> trainers = new ArrayList<>();

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(SQL_FIND_ALL);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                trainers.add(mapTrainer(resultSet));
            }

            return trainers;

        } catch (SQLException e) {
            throw new AppException(
                    "Ошибка при получении списка тренеров",
                    e
            );
        }
    }

    @Override
    protected String getDeleteSql() {
        return SQL_DELETE;
    }

    @Override
    protected String getExistsSql() {
        return SQL_EXISTS;
    }

    private Trainer mapTrainer(ResultSet resultSet) throws SQLException {
        return new Trainer(
                resultSet.getObject("id", UUID.class),
                resultSet.getString("full_name"),
                resultSet.getString("phone"),
                resultSet.getInt("experience_years")
        );
    }
}