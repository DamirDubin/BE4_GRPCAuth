package shopapi.mapper;

import org.springframework.stereotype.Component;
import shopapi.dto.AddressResponse;
import shopapi.model.Address;

@Component
public class AddressMapper {

    public AddressResponse toResponse(Address address) {
        return new AddressResponse(
                address.id(),
                address.country(),
                address.city(),
                address.street()
        );
    }
}