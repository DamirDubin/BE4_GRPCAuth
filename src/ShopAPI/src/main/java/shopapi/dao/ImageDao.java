
package shopapi.dao;

import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import java.util.UUID;
import shopapi.repository.ImageRepository;

@Repository
public class ImageDao implements ImageRepository {

    private final DataSource dataSource;

    public ImageDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public UUID create(byte[] image, UUID productId) throws SQLException {
        String insertImageSql = """
                INSERT INTO images (image)
                VALUES (?)
                RETURNING id
                """;

        String updateProductSql = """
                UPDATE product
                SET image_id = ?
                WHERE id = ?
                """;

        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);

            try {
                UUID imageId;

                try (PreparedStatement statement =
                             connection.prepareStatement(insertImageSql)) {
                    statement.setBytes(1, image);

                    try (ResultSet resultSet = statement.executeQuery()) {
                        if (!resultSet.next()) {
                            throw new SQLException(
                                    "Не удалось сохранить изображение"
                            );
                        }

                        imageId = resultSet.getObject("id", UUID.class);
                    }
                }

                try (PreparedStatement statement =
                             connection.prepareStatement(updateProductSql)) {
                    statement.setObject(1, imageId);
                    statement.setObject(2, productId);

                    int updatedRows = statement.executeUpdate();

                    if (updatedRows == 0) {
                        throw new IllegalArgumentException(
                                "Товар с ID " + productId + " не найден"
                        );
                    }
                }

                connection.commit();
                return imageId;

            } catch (SQLException | RuntimeException exception) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    exception.addSuppressed(rollbackException);
                }

                throw exception;
            }
        }
    }

    public Optional<byte[]> findById(UUID id) throws SQLException {
        String sql = """
                SELECT image
                FROM images
                WHERE id = ?
                """;

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setObject(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(resultSet.getBytes("image"));
                }
            }
        }

        return Optional.empty();
    }

    public Optional<byte[]> findByProductId(UUID productId)
            throws SQLException {
        String sql = """
                SELECT i.image
                FROM product p
                JOIN images i ON i.id = p.image_id
                WHERE p.id = ?
                """;

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setObject(1, productId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(resultSet.getBytes("image"));
                }
            }
        }

        return Optional.empty();
    }

    public boolean update(UUID id, byte[] newImage) throws SQLException {
        String sql = """
                UPDATE images
                SET image = ?
                WHERE id = ?
                """;

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setBytes(1, newImage);
            statement.setObject(2, id);

            return statement.executeUpdate() > 0;
        }
    }


    public boolean deleteById(UUID id) throws SQLException {
        String clearProductSql = """
            UPDATE product
            SET image_id = NULL
            WHERE image_id = ?
            """;

        String deleteImageSql = """
            DELETE FROM images
            WHERE id = ?
            """;

        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);

            try {
                try (PreparedStatement statement =
                             connection.prepareStatement(clearProductSql)) {
                    statement.setObject(1, id);
                    statement.executeUpdate();
                }

                int deletedRows;

                try (PreparedStatement statement =
                             connection.prepareStatement(deleteImageSql)) {
                    statement.setObject(1, id);
                    deletedRows = statement.executeUpdate();
                }

                connection.commit();
                return deletedRows > 0;

            } catch (SQLException | RuntimeException exception) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    exception.addSuppressed(rollbackException);
                }

                throw exception;
            }
        }
    }

}
