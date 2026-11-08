package shopapi.repository;

import shopapi.dto.AddressRequest;
import shopapi.model.Supplier;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SupplierRepository {

    List<Supplier> findAll() throws SQLException;

    Optional<Supplier> findById(UUID id) throws SQLException;

    Supplier create(
            Connection connection,
            String name,
            UUID addressId,
            String phoneNumber
    ) throws SQLException;

    Optional<Supplier> updateAddress(
            UUID id,
            AddressRequest request
    ) throws SQLException;

    boolean deleteById(UUID id) throws SQLException;
}