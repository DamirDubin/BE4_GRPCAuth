
package shopapi.dto;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record ClientResponse(
        UUID id,
        String name,
        String surname,
        LocalDate birthday,
        String gender,
        OffsetDateTime registrationDate,
        UUID addressId
) {}
