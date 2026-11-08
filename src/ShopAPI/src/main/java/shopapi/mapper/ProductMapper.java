
package shopapi.mapper;

import org.springframework.stereotype.Component;
import shopapi.dto.ProductResponse;
import shopapi.model.Product;

@Component
public class ProductMapper {

    public ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getCategoryId(),
                product.getPrice(),
                product.getAvailableStock(),
                product.getLastUpdateDate(),
                product.getSupplierId(),
                product.getImageId()
        );
    }
}
