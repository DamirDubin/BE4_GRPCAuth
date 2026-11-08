
package shopapi.mapper;

import org.springframework.stereotype.Component;
import shopapi.dto.ClientResponse;
import shopapi.model.Client;

@Component
public class ClientMapper {

    public ClientResponse toResponse(Client client) {
        return new ClientResponse(
                client.getId(),
                client.getClientName(),
                client.getClientSurname(),
                client.getBirthday(),
                client.getGender(),
                client.getRegistrationDate(),
                client.getAddressId()
        );
    }
}
