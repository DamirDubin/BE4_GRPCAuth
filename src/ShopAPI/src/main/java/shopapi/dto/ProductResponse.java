
package shopapi.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record ProductResponse(
        UUID id,
        String name,
        UUID categoryId,
        BigDecimal price,
        int availableStock,
        OffsetDateTime lastUpdateDate,
        UUID supplierId,
        UUID imageId
) {}
