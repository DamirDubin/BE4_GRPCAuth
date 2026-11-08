
package shopapi.mapper;

import org.springframework.stereotype.Component;
import shopapi.dto.SupplierResponse;
import shopapi.model.Supplier;

@Component
public class SupplierMapper {

    public SupplierResponse toResponse(Supplier supplier) {
        return new SupplierResponse(
                supplier.getId(),
                supplier.getName(),
                supplier.getAddressId(),
                supplier.getPhoneNumber()
        );
    }
}
