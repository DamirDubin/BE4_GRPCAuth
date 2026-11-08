
package shopapi.service;

import org.springframework.stereotype.Service;

import shopapi.dto.AddressRequest;
import shopapi.model.Address;

import shopapi.model.Client;
import shopapi.repository.AddressRepository;
import shopapi.repository.ClientRepository;

import java.sql.SQLException;
import javax.sql.DataSource;
import java.sql.Connection;

import java.util.List;
import java.util.UUID;

@Service
public class ClientService {

    private final ClientRepository clientRepository;
    private final AddressRepository addressRepository;
    private final DataSource dataSource;

    public ClientService(
            ClientRepository clientRepository,
            AddressRepository addressRepository,
            DataSource dataSource
    ) {
        this.clientRepository = clientRepository;
        this.addressRepository = addressRepository;
        this.dataSource = dataSource;
    }

    public List<Client> getAllClients(Integer limit, Integer offset)
            throws SQLException {
        if (limit != null && limit <= 0) {
            throw new IllegalArgumentException(
                    "Параметр limit должен быть больше нуля"
            );
        }

        if (offset != null && offset < 0) {
            throw new IllegalArgumentException(
                    "Параметр offset не может быть отрицательным"
            );
        }

        return clientRepository.findAll(limit, offset);
    }

    public List<Client> searchClients(String name, String surname)
            throws SQLException {
        return clientRepository.findByNameAndSurname(name, surname);
    }

    public Client createClient(
            String name,
            String surname,
            java.time.LocalDate birthday,
            String gender,
            AddressRequest addressRequest
    ) throws SQLException {

        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);

            try {
                Address address = addressRepository.create(
                        connection,
                        addressRequest
                );

                Client client = clientRepository.create(
                        connection,
                        name,
                        surname,
                        birthday,
                        gender,
                        address.id()
                );

                connection.commit();

                return client;

            } catch (SQLException | RuntimeException exception) {
                connection.rollback();
                throw exception;
            }
        }
    }

    public boolean deleteClient(UUID id) throws SQLException {
        return clientRepository.deleteById(id);
    }

    public Address updateClientAddress(UUID clientId, AddressRequest request)
            throws SQLException {
        return addressRepository.createAndAssignToClient(clientId, request);
    }
}
