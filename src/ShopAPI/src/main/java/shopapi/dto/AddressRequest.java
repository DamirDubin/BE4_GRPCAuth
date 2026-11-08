
package shopapi.dto;

import jakarta.validation.constraints.NotBlank;

public record AddressRequest(
        @NotBlank(message = "Страна не должна быть пустой")
        String country,

        @NotBlank(message = "Город не должен быть пустым")
        String city,

        @NotBlank(message = "Улица не должна быть пустой")
        String street
) {}
