
package shopapi.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public class Product {

    private UUID id;
    private String name;
    private UUID categoryId;
    private BigDecimal price;
    private int availableStock;
    private OffsetDateTime lastUpdateDate;
    private UUID supplierId;
    private UUID imageId;

    public Product(
            UUID id,
            String name,
            UUID categoryId,
            BigDecimal price,
            int availableStock,
            OffsetDateTime lastUpdateDate,
            UUID supplierId,
            UUID imageId
    ) {
        this.id = id;
        this.name = name;
        this.categoryId = categoryId;
        this.price = price;
        this.availableStock = availableStock;
        this.lastUpdateDate = lastUpdateDate;
        this.supplierId = supplierId;
        this.imageId = imageId;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public UUID getCategoryId() {
        return categoryId;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public int getAvailableStock() {
        return availableStock;
    }

    public OffsetDateTime getLastUpdateDate() {
        return lastUpdateDate;
    }

    public UUID getSupplierId() {
        return supplierId;
    }

    public UUID getImageId() {
        return imageId;
    }
}
