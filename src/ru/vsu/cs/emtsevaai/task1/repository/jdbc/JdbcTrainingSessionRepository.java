package ru.vsu.cs.emtsevaai.task1.repository.jdbc;

import ru.vsu.cs.emtsevaai.task1.entity.Trainer;
import ru.vsu.cs.emtsevaai.task1.entity.TrainingSession;
import ru.vsu.cs.emtsevaai.task1.entity.WorkoutType;
import ru.vsu.cs.emtsevaai.task1.entity.enums.SessionStatus;
import ru.vsu.cs.emtsevaai.task1.entity.enums.TrainingLevel;
import ru.vsu.cs.emtsevaai.task1.ex.AppException;
import ru.vsu.cs.emtsevaai.task1.ex.EntityNotFoundException;
import ru.vsu.cs.emtsevaai.task1.repository.TrainingSessionRepository;

import java.time.LocalDateTime;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class JdbcTrainingSessionRepository
        extends AbstractJdbcRepository<TrainingSession>
        implements TrainingSessionRepository {

    private static final String SQL_SAVE =
            "INSERT INTO training_sessions " +
                    "(id, trainer_id, workout_type_id, starts_at, ends_at, " +
                    "required_level, capacity, status) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?) " +
                    "ON CONFLICT (id) DO UPDATE SET " +
                    "trainer_id = EXCLUDED.trainer_id, " +
                    "workout_type_id = EXCLUDED.workout_type_id, " +
                    "starts_at = EXCLUDED.starts_at, " +
                    "ends_at = EXCLUDED.ends_at, " +
                    "required_level = EXCLUDED.required_level, " +
                    "capacity = EXCLUDED.capacity, " +
                    "status = EXCLUDED.status";

    private static final String SQL_FIND_BY_ID =
            "SELECT id, trainer_id, workout_type_id, starts_at, ends_at, " +
                    "required_level, capacity, status " +
                    "FROM training_sessions WHERE id = ?";

    private static final String SQL_FIND_ALL =
            "SELECT id, trainer_id, workout_type_id, starts_at, ends_at, " +
                    "required_level, capacity, status " +
                    "FROM training_sessions";

    private static final String SQL_FIND_BY_WORKOUT_TYPE_NAME =
            SQL_FIND_ALL +
                    " WHERE workout_type_id IN (" +
                    "SELECT id FROM workout_types WHERE LOWER(name) = LOWER(?)" +
                    ") ORDER BY starts_at";

    private static final String SQL_FIND_READY_TO_COMPLETE =
            SQL_FIND_ALL +
                    " WHERE status = 'PLANNED' AND ends_at <= ?" +
                    " ORDER BY starts_at";

    private static final String SQL_DELETE =
            "DELETE FROM training_sessions WHERE id = ?";

    private static final String SQL_EXISTS =
            "SELECT EXISTS(SELECT 1 FROM training_sessions WHERE id = ?)";

    private final JdbcTrainerRepository trainerRepository;
    private final JdbcWorkoutTypeRepository workoutTypeRepository;

    public JdbcTrainingSessionRepository(
            DataSource dataSource,
            JdbcTrainerRepository trainerRepository,
            JdbcWorkoutTypeRepository workoutTypeRepository
    ) {
        super(dataSource);
        this.trainerRepository = trainerRepository;
        this.workoutTypeRepository = workoutTypeRepository;
    }

    @Override
    public TrainingSession save(TrainingSession session) {
        validateEntity(session);

        if (session.getTrainer() == null
                || session.getWorkoutType() == null) {
            throw new AppException(
                    "У занятия должны быть указаны тренер и вид тренировки"
            );
        }

        if (!trainerRepository.existsById(session.getTrainer().getId())) {
            throw new EntityNotFoundException(
                    "Тренер не найден в базе данных"
            );
        }

        if (!workoutTypeRepository.existsById(
                session.getWorkoutType().getId()
        )) {
            throw new EntityNotFoundException(
                    "Вид тренировки не найден в базе данных"
            );
        }

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(SQL_SAVE)) {

            statement.setObject(1, session.getId());
            statement.setObject(2, session.getTrainer().getId());
            statement.setObject(3, session.getWorkoutType().getId());
            statement.setTimestamp(
                    4,
                    Timestamp.valueOf(session.getStartsAt())
            );
            statement.setTimestamp(
                    5,
                    Timestamp.valueOf(session.getEndsAt())
            );
            statement.setString(6, session.getRequiredLevel().name());
            statement.setInt(7, session.getCapacity());
            statement.setString(8, session.getStatus().name());

            statement.executeUpdate();
            return session;

        } catch (SQLException e) {
            throw new AppException("Ошибка при сохранении занятия", e);
        }
    }

    @Override
    public Optional<TrainingSession> findById(UUID id) {
        if (id == null) {
            return Optional.empty();
        }

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(SQL_FIND_BY_ID)) {

            statement.setObject(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapTrainingSession(resultSet));
                }
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new AppException("Ошибка при поиске занятия", e);
        }
    }

    @Override
    public List<TrainingSession> findAll() {
        return executeQuery(SQL_FIND_ALL);
    }

    @Override
    public List<TrainingSession> findByWorkoutTypeName(String name) {
        return executeQuery(SQL_FIND_BY_WORKOUT_TYPE_NAME, name);
    }

    @Override
    public List<TrainingSession> findReadyToComplete(LocalDateTime now) {
        return executeQuery(
                SQL_FIND_READY_TO_COMPLETE,
                Timestamp.valueOf(now)
        );
    }

    private List<TrainingSession> executeQuery(
            String sql,
            Object... params
    ) {
        List<TrainingSession> sessions = new ArrayList<>();

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            for (int i = 0; i < params.length; i++) {
                statement.setObject(i + 1, params[i]);
            }

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    sessions.add(mapTrainingSession(resultSet));
                }
            }

            return sessions;

        } catch (SQLException e) {
            throw new AppException(
                    "Ошибка при получении списка занятий",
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

    private TrainingSession mapTrainingSession(ResultSet resultSet)
            throws SQLException {
        UUID trainerId = resultSet.getObject("trainer_id", UUID.class);
        UUID workoutTypeId =
                resultSet.getObject("workout_type_id", UUID.class);

        Trainer trainer = trainerRepository.findById(trainerId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Тренер занятия не найден в базе данных"
                ));

        WorkoutType workoutType =
                workoutTypeRepository.findById(workoutTypeId)
                        .orElseThrow(() -> new EntityNotFoundException(
                                "Вид тренировки занятия не найден в базе данных"
                        ));

        return new TrainingSession(
                resultSet.getObject("id", UUID.class),
                trainer,
                workoutType,
                resultSet.getTimestamp("starts_at").toLocalDateTime(),
                resultSet.getTimestamp("ends_at").toLocalDateTime(),
                TrainingLevel.valueOf(
                        resultSet.getString("required_level")
                ),
                resultSet.getInt("capacity"),
                SessionStatus.valueOf(resultSet.getString("status"))
        );
    }
}