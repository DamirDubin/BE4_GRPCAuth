
package shopapi.dao;

import org.springframework.stereotype.Repository;
import shopapi.model.Supplier;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import shopapi.repository.SupplierRepository;
import shopapi.dto.AddressRequest;

@Repository
public class SupplierDao implements SupplierRepository {

    private final DataSource dataSource;

    public SupplierDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public List<Supplier> findAll() throws SQLException {
        String sql = """
                SELECT id, name, address_id, phone_number
                FROM supplier
                ORDER BY name, id
                """;

        List<Supplier> suppliers = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                suppliers.add(mapSupplier(resultSet));
            }
        }

        return suppliers;
    }

    public Optional<Supplier> findById(UUID id) throws SQLException {
        String sql = """
                SELECT id, name, address_id, phone_number
                FROM supplier
                WHERE id = ?
                """;

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setObject(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapSupplier(resultSet));
                }
            }
        }

        return Optional.empty();
    }

    public Supplier create(
            String name,
            UUID addressId,
            String phoneNumber
    ) throws SQLException {
        String sql = """
                INSERT INTO supplier (name, address_id, phone_number)
                VALUES (?, ?, ?)
                RETURNING id, name, address_id, phone_number
                """;

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, name);
            statement.setObject(2, addressId);
            statement.setString(3, phoneNumber);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapSupplier(resultSet);
                }
            }
        }

        throw new SQLException("Не удалось создать поставщика");
    }

    @Override
    public Supplier create(
            Connection connection,
            String name,
            UUID addressId,
            String phoneNumber
    ) throws SQLException {

        String sql = """
            INSERT INTO supplier (name, address_id, phone_number)
            VALUES (?, ?, ?)
            RETURNING id, name, address_id, phone_number
            """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, name);
            statement.setObject(2, addressId);
            statement.setString(3, phoneNumber);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapSupplier(resultSet);
                }
            }
        }

        throw new SQLException("Не удалось создать поставщика");
    }

    public Optional<Supplier> updateAddress(
            UUID id,
            UUID addressId
    ) throws SQLException {
        String sql = """
                UPDATE supplier
                SET address_id = ?
                WHERE id = ?
                RETURNING id, name, address_id, phone_number
                """;

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setObject(1, addressId);
            statement.setObject(2, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapSupplier(resultSet));
                }
            }
        }

        return Optional.empty();
    }

    public boolean deleteById(UUID id) throws SQLException {
        String sql = "DELETE FROM supplier WHERE id = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setObject(1, id);

            return statement.executeUpdate() > 0;
        }
    }

    private Supplier mapSupplier(ResultSet resultSet) throws SQLException {
        return new Supplier(
                resultSet.getObject("id", UUID.class),
                resultSet.getString("name"),
                resultSet.getObject("address_id", UUID.class),
                resultSet.getString("phone_number")
        );
    }

    public Optional<Supplier> updateAddress(
            UUID supplierId,
            AddressRequest request
    ) throws SQLException {

        String insertAddressSql = """
            INSERT INTO address (country, city, street)
            VALUES (?, ?, ?)
            RETURNING id
            """;

        String updateSupplierSql = """
            UPDATE supplier
            SET address_id = ?
            WHERE id = ?
            RETURNING id, name, address_id, phone_number
            """;

        String findOldAddressSql = """
            SELECT address_id
            FROM supplier
            WHERE id = ?
            """;

        String isAddressUsedSql = """
            SELECT
                EXISTS (
                    SELECT 1 FROM client WHERE address_id = ?
                )
                OR EXISTS (
                    SELECT 1 FROM supplier WHERE address_id = ?
                )
            """;

        String deleteAddressSql = """
            DELETE FROM address WHERE id = ?
            """;

        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);

            try {

                UUID oldAddressId;

                try (PreparedStatement statement =
                             connection.prepareStatement(findOldAddressSql)) {

                    statement.setObject(1, supplierId);

                    try (ResultSet resultSet = statement.executeQuery()) {
                        if (!resultSet.next()) {
                            connection.rollback();
                            return Optional.empty();
                        }

                        oldAddressId = resultSet.getObject("address_id", UUID.class);
                    }
                }

                UUID addressId;

                // 1. Создаём новый адрес
                try (PreparedStatement statement =
                             connection.prepareStatement(insertAddressSql)) {

                    statement.setString(1, request.country());
                    statement.setString(2, request.city());
                    statement.setString(3, request.street());

                    try (ResultSet resultSet = statement.executeQuery()) {
                        if (!resultSet.next()) {
                            throw new SQLException("Не удалось создать адрес");
                        }

                        addressId = resultSet.getObject("id", UUID.class);
                    }
                }

                // 2. Привязываем адрес к поставщику
                Supplier supplier;

                try (PreparedStatement statement =
                             connection.prepareStatement(updateSupplierSql)) {

                    statement.setObject(1, addressId);
                    statement.setObject(2, supplierId);

                    try (ResultSet resultSet = statement.executeQuery()) {
                        if (!resultSet.next()) {
                            connection.rollback();
                            return Optional.empty();
                        }

                        supplier = mapSupplier(resultSet);
                    }
                }

                if (oldAddressId != null) {
                    boolean addressIsUsed;

                    try (PreparedStatement statement =
                                 connection.prepareStatement(isAddressUsedSql)) {

                        statement.setObject(1, oldAddressId);
                        statement.setObject(2, oldAddressId);

                        try (ResultSet resultSet = statement.executeQuery()) {
                            resultSet.next();
                            addressIsUsed = resultSet.getBoolean(1);
                        }
                    }

                    if (!addressIsUsed) {
                        try (PreparedStatement statement =
                                     connection.prepareStatement(deleteAddressSql)) {

                            statement.setObject(1, oldAddressId);
                            statement.executeUpdate();
                        }
                    }
                }

                // 3. Сохраняем обе операции
                connection.commit();

                return Optional.of(supplier);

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
