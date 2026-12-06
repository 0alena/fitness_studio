package ru.vsu.cs.emtsevaai.task1.repository.jdbc;

import ru.vsu.cs.emtsevaai.task1.entity.WorkoutType;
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

public class JdbcWorkoutTypeRepository
        extends AbstractJdbcRepository<WorkoutType> {

    private static final String SQL_SAVE =
            "INSERT INTO workout_types (id, name, description) " +
                    "VALUES (?, ?, ?) " +
                    "ON CONFLICT (id) DO UPDATE SET " +
                    "name = EXCLUDED.name, " +
                    "description = EXCLUDED.description";

    private static final String SQL_FIND_BY_ID =
            "SELECT id, name, description " +
                    "FROM workout_types WHERE id = ?";

    private static final String SQL_FIND_ALL =
            "SELECT id, name, description FROM workout_types";

    private static final String SQL_DELETE =
            "DELETE FROM workout_types WHERE id = ?";

    private static final String SQL_EXISTS =
            "SELECT EXISTS(SELECT 1 FROM workout_types WHERE id = ?)";

    public JdbcWorkoutTypeRepository(DataSource dataSource) {
        super(dataSource);
    }

    @Override
    public WorkoutType save(WorkoutType workoutType) {
        validateEntity(workoutType);

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(SQL_SAVE)) {

            statement.setObject(1, workoutType.getId());
            statement.setString(2, workoutType.getName());
            statement.setString(3, workoutType.getDescription());

            statement.executeUpdate();
            return workoutType;

        } catch (SQLException e) {
            throw new AppException(
                    "Ошибка при сохранении вида тренировки",
                    e
            );
        }
    }

    @Override
    public Optional<WorkoutType> findById(UUID id) {
        if (id == null) {
            return Optional.empty();
        }

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(SQL_FIND_BY_ID)) {

            statement.setObject(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapWorkoutType(resultSet));
                }
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new AppException(
                    "Ошибка при поиске вида тренировки",
                    e
            );
        }
    }

    @Override
    public List<WorkoutType> findAll() {
        List<WorkoutType> workoutTypes = new ArrayList<>();

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(SQL_FIND_ALL);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                workoutTypes.add(mapWorkoutType(resultSet));
            }

            return workoutTypes;

        } catch (SQLException e) {
            throw new AppException(
                    "Ошибка при получении списка видов тренировок",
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

    private WorkoutType mapWorkoutType(ResultSet resultSet)
            throws SQLException {
        return new WorkoutType(
                resultSet.getObject("id", UUID.class),
                resultSet.getString("name"),
                resultSet.getString("description")
        );
    }
}