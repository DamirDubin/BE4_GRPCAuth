
package shopapi.service;

import org.springframework.stereotype.Service;
import shopapi.repository.SupplierRepository;
import shopapi.dto.CreateSupplierRequest;
import shopapi.dto.SupplierResponse;
import shopapi.dto.AddressRequest;
import shopapi.mapper.SupplierMapper;
import shopapi.model.Supplier;
import shopapi.repository.AddressRepository;
import shopapi.model.Address;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

@Service
public class SupplierService {

    private final SupplierRepository supplierRepository;
    private final SupplierMapper supplierMapper;
    private final AddressRepository addressRepository;
    private final DataSource dataSource;

    public SupplierService(
            SupplierRepository supplierRepository,
            SupplierMapper supplierMapper,
            AddressRepository addressRepository,
            DataSource dataSource
    ) {
        this.supplierRepository = supplierRepository;
        this.supplierMapper = supplierMapper;
        this.addressRepository = addressRepository;
        this.dataSource = dataSource;
    }

    public List<SupplierResponse> findAll() throws SQLException {
        return supplierRepository.findAll()
                .stream()
                .map(supplierMapper::toResponse)
                .toList();
    }

    public SupplierResponse findById(UUID id) throws SQLException {
        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new SupplierNotFoundException(id));

        return supplierMapper.toResponse(supplier);
    }

    public SupplierResponse create(
            CreateSupplierRequest request
    ) throws SQLException {

        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);

            try {
                Address address = addressRepository.create(
                        connection,
                        request.address()
                );

                Supplier supplier = supplierRepository.create(
                        connection,
                        request.name(),
                        address.id(),
                        request.phoneNumber()
                );

                connection.commit();

                return supplierMapper.toResponse(supplier);

            } catch (SQLException | RuntimeException exception) {
                connection.rollback();
                throw exception;
            }
        }
    }

    public SupplierResponse updateAddress(
            UUID id,
            AddressRequest request
    ) throws SQLException {

        Supplier supplier = supplierRepository.updateAddress(id, request)
                .orElseThrow(() -> new SupplierNotFoundException(id));

        return supplierMapper.toResponse(supplier);
    }


    public void deleteById(UUID id) throws SQLException {
        boolean deleted = supplierRepository.deleteById(id);

        if (!deleted) {
            throw new SupplierNotFoundException(id);
        }
    }

    public static class SupplierNotFoundException
            extends RuntimeException {

        public SupplierNotFoundException(UUID id) {
            super("Поставщик не найден: " + id);
        }
    }
}
