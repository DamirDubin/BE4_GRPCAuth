
package shopapi.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateSupplierRequest(
        @NotBlank(message = "Название поставщика обязательно")
        @Size(max = 255, message = "Название не должно превышать 255 символов")
        String name,

        @NotNull(message = "Адрес обязателен")
        @Valid
        AddressRequest address,

        @NotBlank(message = "Номер телефона обязателен")
        @Size(max = 50, message = "Номер телефона не должен превышать 50 символов")
        String phoneNumber
) {
}
