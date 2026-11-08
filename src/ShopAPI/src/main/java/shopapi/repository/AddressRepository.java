package shopapi.repository;

import shopapi.dto.AddressRequest;
import shopapi.model.Address;

import java.sql.Connection;
import java.sql.SQLException;

import java.util.UUID;

public interface AddressRepository {

    Address create(
            Connection connection,
            AddressRequest request
    ) throws SQLException;

    Address createAndAssignToClient(
            UUID clientId,
            AddressRequest request
    ) throws SQLException;
}