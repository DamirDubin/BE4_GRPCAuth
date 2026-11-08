
package shopapi.repository;

import shopapi.model.Client;

import java.sql.SQLException;
import java.sql.Connection;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface ClientRepository {

    List<Client> findAll(Integer limit, Integer offset)
            throws SQLException;

    Client create(
            String name,
            String surname,
            LocalDate birthday,
            String gender
    ) throws SQLException;

    Client create(
            Connection connection,
            String name,
            String surname,
            LocalDate birthday,
            String gender,
            UUID addressId
    ) throws SQLException;

    List<Client> findByNameAndSurname(
            String name,
            String surname
    ) throws SQLException;

    boolean deleteById(UUID id) throws SQLException;

    boolean updateAddressId(
            UUID clientId,
            UUID addressId
    ) throws SQLException;
}
