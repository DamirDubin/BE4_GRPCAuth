package shopapi.repository;

import java.sql.SQLException;
import java.util.Optional;
import java.util.UUID;

public interface ImageRepository {

    UUID create(byte[] image, UUID productId) throws SQLException;

    Optional<byte[]> findById(UUID id) throws SQLException;

    Optional<byte[]> findByProductId(UUID productId) throws SQLException;

    boolean update(UUID id, byte[] newImage) throws SQLException;

    boolean deleteById(UUID id) throws SQLException;
}