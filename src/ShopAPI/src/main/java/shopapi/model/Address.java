package shopapi.model;

import java.util.UUID;

public record Address(
        UUID id,
        String country,
        String city,
        String street
) {
}