package shopapi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequestDto(

        @NotBlank(message = "Старый пароль не должен быть пустым")
        String oldPassword,

        @NotBlank(message = "Новый пароль не должен быть пустым")
        @Size(min = 8, message = "Новый пароль должен содержать минимум 8 символов")
        String newPassword

) {}