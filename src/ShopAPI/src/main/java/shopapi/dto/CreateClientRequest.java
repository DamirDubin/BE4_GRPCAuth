
package shopapi.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;

public record CreateClientRequest(
        @NotBlank(message = "Имя не должно быть пустым")
        String name,

        @NotBlank(message = "Фамилия не должна быть пустой")
        String surname,

        @NotNull(message = "Дата рождения обязательна")
        @PastOrPresent(message = "Дата рождения не может быть в будущем")
        LocalDate birthday,

        @Pattern(
                regexp = "Мужской|Женский",
                message = "Пол должен быть указан как 'Мужской' или 'Женский'"
        )
        @NotBlank(message = "Поле gender не должно быть пустым")
        String gender,

        @NotNull(message = "Адрес обязателен")
        @Valid
        AddressRequest address
) {}
