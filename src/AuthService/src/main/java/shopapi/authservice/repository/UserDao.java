package shopapi.authservice.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import shopapi.authservice.model.User;

import java.util.Optional;
import java.util.UUID;

@Repository
public class UserDao implements UserRepository {

    private final JdbcTemplate jdbcTemplate;

    public UserDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<User> userRowMapper = (rs, rowNum) ->
            new User(
                    rs.getObject("id", UUID.class),
                    rs.getString("email"),
                    rs.getString("first_name"),
                    rs.getString("surname"),
                    rs.getString("phone"),
                    rs.getString("password_hash"),
                    rs.getTimestamp("created_at").toLocalDateTime()
            );

    @Override
    public Optional<User> findByEmail(String email) {
        String sql = """
                SELECT *
                FROM users
                WHERE email = ?
                """;

        return jdbcTemplate.query(sql, userRowMapper, email)
                .stream()
                .findFirst();
    }

    @Override
    public Optional<User> findById(UUID id) {
        String sql = """
                SELECT *
                FROM users
                WHERE id = ?
                """;

        return jdbcTemplate.query(sql, userRowMapper, id)
                .stream()
                .findFirst();
    }

    @Override
    public User create(User user) {
        String sql = """
                INSERT INTO users (
                    email,
                    first_name,
                    surname,
                    phone,
                    password_hash
                )
                VALUES (?, ?, ?, ?, ?)
                RETURNING *
                """;

        return jdbcTemplate.queryForObject(
                sql,
                userRowMapper,
                user.getEmail(),
                user.getFirstName(),
                user.getSurname(),
                user.getPhone(),
                user.getPasswordHash()
        );
    }

    @Override
    public boolean updatePassword(UUID id, String passwordHash) {
        String sql = """
                UPDATE users
                SET password_hash = ?
                WHERE id = ?
                """;

        int updatedRows = jdbcTemplate.update(sql, passwordHash, id);

        return updatedRows > 0;
    }
}