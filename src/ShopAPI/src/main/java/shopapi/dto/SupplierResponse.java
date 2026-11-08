
package shopapi.dto;

import java.util.UUID;

public record SupplierResponse(
        UUID id,
        String name,
        UUID addressId,
        String phoneNumber
) {
}
