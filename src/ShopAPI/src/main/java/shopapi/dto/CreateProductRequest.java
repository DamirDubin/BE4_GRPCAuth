
package shopapi.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateProductRequest(
        @NotBlank(message = "Название товара не должно быть пустым")
        @Size(max = 255, message = "Название товара не должно превышать 255 символов")
        String name,

        @NotNull(message = "Категория обязательна")
        UUID categoryId,

        @NotNull(message = "Цена обязательна")
        @DecimalMin(value = "0.01", message = "Цена должна быть больше нуля")
        BigDecimal price,

        @NotNull(message = "Количество товара обязательно")
        @Min(value = 0, message = "Количество товара не может быть отрицательным")
        Integer availableStock,

        @NotNull(message = "Поставщик обязателен")
        UUID supplierId,

        UUID imageId
) {}
