package shopapi.dto;

import java.util.UUID;

public record AddressResponse(
        UUID id,
        String country,
        String city,
        String street
) {}