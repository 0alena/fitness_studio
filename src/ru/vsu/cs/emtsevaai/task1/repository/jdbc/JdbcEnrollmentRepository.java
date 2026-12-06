package ru.vsu.cs.emtsevaai.task1.repository.jdbc;

import ru.vsu.cs.emtsevaai.task1.entity.Enrollment;
import ru.vsu.cs.emtsevaai.task1.entity.TrainingSession;
import ru.vsu.cs.emtsevaai.task1.entity.Visitor;
import ru.vsu.cs.emtsevaai.task1.entity.enums.EnrollmentStatus;
import ru.vsu.cs.emtsevaai.task1.ex.AppException;
import ru.vsu.cs.emtsevaai.task1.ex.EntityNotFoundException;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class JdbcEnrollmentRepository
        extends AbstractJdbcRepository<Enrollment> {

    private static final String SQL_SAVE =
            "INSERT INTO enrollments " +
                    "(id, visitor_id, training_session_id, status) " +
                    "VALUES (?, ?, ?, ?) " +
                    "ON CONFLICT (id) DO UPDATE SET " +
                    "visitor_id = EXCLUDED.visitor_id, " +
                    "training_session_id = EXCLUDED.training_session_id, " +
                    "status = EXCLUDED.status";

    private static final String SQL_FIND_BY_ID =
            "SELECT id, visitor_id, training_session_id, status " +
                    "FROM enrollments WHERE id = ?";

    private static final String SQL_FIND_ALL =
            "SELECT id, visitor_id, training_session_id, status " +
                    "FROM enrollments";

    private static final String SQL_DELETE =
            "DELETE FROM enrollments WHERE id = ?";

    private static final String SQL_EXISTS =
            "SELECT EXISTS(SELECT 1 FROM enrollments WHERE id = ?)";

    private final JdbcVisitorRepository visitorRepository;
    private final JdbcTrainingSessionRepository trainingSessionRepository;

    public JdbcEnrollmentRepository(
            DataSource dataSource,
            JdbcVisitorRepository visitorRepository,
            JdbcTrainingSessionRepository trainingSessionRepository
    ) {
        super(dataSource);
        this.visitorRepository = visitorRepository;
        this.trainingSessionRepository = trainingSessionRepository;
    }

    @Override
    public Enrollment save(Enrollment enrollment) {
        validateEntity(enrollment);

        if (enrollment.getVisitor() == null
                || enrollment.getSession() == null) {
            throw new AppException(
                    "У записи должны быть указаны посетитель и занятие"
            );
        }

        if (!visitorRepository.existsById(
                enrollment.getVisitor().getId()
        )) {
            throw new EntityNotFoundException(
                    "Посетитель не найден в базе данных"
            );
        }

        if (!trainingSessionRepository.existsById(
                enrollment.getSession().getId()
        )) {
            throw new EntityNotFoundException(
                    "Занятие не найдено в базе данных"
            );
        }

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(SQL_SAVE)) {

            statement.setObject(1, enrollment.getId());
            statement.setObject(2, enrollment.getVisitor().getId());
            statement.setObject(3, enrollment.getSession().getId());
            statement.setString(4, enrollment.getStatus().name());

            statement.executeUpdate();
            return enrollment;

        } catch (SQLException e) {
            throw new AppException("Ошибка при сохранении записи", e);
        }
    }

    @Override
    public Optional<Enrollment> findById(UUID id) {
        if (id == null) {
            return Optional.empty();
        }

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(SQL_FIND_BY_ID)) {

            statement.setObject(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapEnrollment(resultSet));
                }
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new AppException("Ошибка при поиске записи", e);
        }
    }

    @Override
    public List<Enrollment> findAll() {
        List<Enrollment> enrollments = new ArrayList<>();

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(SQL_FIND_ALL);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                enrollments.add(mapEnrollment(resultSet));
            }

            return enrollments;

        } catch (SQLException e) {
            throw new AppException(
                    "Ошибка при получении списка записей",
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

    private Enrollment mapEnrollment(ResultSet resultSet)
            throws SQLException {
        UUID visitorId = resultSet.getObject("visitor_id", UUID.class);
        UUID sessionId =
                resultSet.getObject("training_session_id", UUID.class);

        Visitor visitor = visitorRepository.findById(visitorId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Посетитель записи не найден в базе данных"
                ));

        TrainingSession session =
                trainingSessionRepository.findById(sessionId)
                        .orElseThrow(() -> new EntityNotFoundException(
                                "Занятие записи не найдено в базе данных"
                        ));

        return new Enrollment(
                resultSet.getObject("id", UUID.class),
                visitor,
                session,
                EnrollmentStatus.valueOf(
                        resultSet.getString("status")
                )
        );
    }
}