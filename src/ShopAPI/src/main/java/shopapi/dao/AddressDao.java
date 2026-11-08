package shopapi.dao;

import org.springframework.stereotype.Repository;
import shopapi.dto.AddressRequest;
import shopapi.model.Address;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

import shopapi.repository.AddressRepository;

@Repository
public class AddressDao implements AddressRepository {

    private final DataSource dataSource;

    public AddressDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }


    public Address create(
            Connection connection,
            AddressRequest request
    ) throws SQLException {

        String sql = """
            INSERT INTO address (country, city, street)
            VALUES (?, ?, ?)
            RETURNING id, country, city, street
            """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, request.country());
            statement.setString(2, request.city());
            statement.setString(3, request.street());

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new SQLException("Не удалось создать адрес");
                }

                return new Address(
                        resultSet.getObject("id", UUID.class),
                        resultSet.getString("country"),
                        resultSet.getString("city"),
                        resultSet.getString("street")
                );
            }
        }
    }

    public Address createAndAssignToClient(
            UUID clientId,
            AddressRequest request
    ) throws SQLException {

        String insertSql = """
                INSERT INTO address (country, city, street)
                VALUES (?, ?, ?)
                RETURNING id, country, city, street
                """;

        String updateSql = """
                UPDATE client
                SET address_id = ?
                WHERE id = ?
                """;

        String findOldAddressSql = """
                SELECT address_id
                FROM client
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

                    statement.setObject(1, clientId);

                    try (ResultSet resultSet = statement.executeQuery()) {
                        if (!resultSet.next()) {
                            throw new SQLException("Клиент не найден: " + clientId);
                        }

                        oldAddressId = resultSet.getObject("address_id", UUID.class);
                    }
                }

                Address address;

                try (PreparedStatement statement =
                             connection.prepareStatement(insertSql)) {

                    statement.setString(1, request.country());
                    statement.setString(2, request.city());
                    statement.setString(3, request.street());

                    try (ResultSet resultSet = statement.executeQuery()) {
                        if (!resultSet.next()) {
                            throw new SQLException(
                                    "Не удалось создать адрес");
                        }

                        address = new Address(
                                resultSet.getObject("id", UUID.class),
                                resultSet.getString("country"),
                                resultSet.getString("city"),
                                resultSet.getString("street")
                        );
                    }
                }

                try (PreparedStatement statement =
                             connection.prepareStatement(updateSql)) {

                    statement.setObject(1, address.id());
                    statement.setObject(2, clientId);

                    int rowsUpdated = statement.executeUpdate();

                    if (rowsUpdated == 0) {
                        throw new SQLException(
                                "Клиент не найден: " + clientId);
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

                connection.commit();
                return address;

            } catch (SQLException | RuntimeException exception) {
                connection.rollback();
                throw exception;
            }
        }
    }
}
