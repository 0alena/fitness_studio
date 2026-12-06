package ru.vsu.cs.emtsevaai.task1.repository.jdbc;

import ru.vsu.cs.emtsevaai.task1.entity.Visitor;
import ru.vsu.cs.emtsevaai.task1.entity.enums.TrainingLevel;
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

public class JdbcVisitorRepository
        extends AbstractJdbcRepository<Visitor> {

    private static final String SQL_SAVE =
            "INSERT INTO visitors (id, full_name, phone, training_level) " +
                    "VALUES (?, ?, ?, ?) " +
                    "ON CONFLICT (id) DO UPDATE SET " +
                    "full_name = EXCLUDED.full_name, " +
                    "phone = EXCLUDED.phone, " +
                    "training_level = EXCLUDED.training_level";

    private static final String SQL_FIND_BY_ID =
            "SELECT id, full_name, phone, training_level " +
                    "FROM visitors WHERE id = ?";

    private static final String SQL_FIND_ALL =
            "SELECT id, full_name, phone, training_level FROM visitors";

    private static final String SQL_DELETE =
            "DELETE FROM visitors WHERE id = ?";

    private static final String SQL_EXISTS =
            "SELECT EXISTS(SELECT 1 FROM visitors WHERE id = ?)";

    public JdbcVisitorRepository(DataSource dataSource) {
        super(dataSource);
    }

    @Override
    public Visitor save(Visitor visitor) {
        validateEntity(visitor);

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(SQL_SAVE)) {

            statement.setObject(1, visitor.getId());
            statement.setString(2, visitor.getFullName());
            statement.setString(3, visitor.getPhone());
            statement.setString(4, visitor.getLevel().name());

            statement.executeUpdate();
            return visitor;

        } catch (SQLException e) {
            throw new AppException("Ошибка при сохранении посетителя", e);
        }
    }

    @Override
    public Optional<Visitor> findById(UUID id) {
        if (id == null) {
            return Optional.empty();
        }

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(SQL_FIND_BY_ID)) {

            statement.setObject(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapVisitor(resultSet));
                }
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new AppException("Ошибка при поиске посетителя", e);
        }
    }

    @Override
    public List<Visitor> findAll() {
        List<Visitor> visitors = new ArrayList<>();

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(SQL_FIND_ALL);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                visitors.add(mapVisitor(resultSet));
            }

            return visitors;

        } catch (SQLException e) {
            throw new AppException(
                    "Ошибка при получении списка посетителей",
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

    private Visitor mapVisitor(ResultSet resultSet) throws SQLException {
        return new Visitor(
                resultSet.getObject("id", UUID.class),
                resultSet.getString("full_name"),
                resultSet.getString("phone"),
                TrainingLevel.valueOf(
                        resultSet.getString("training_level")
                )
        );
    }
}