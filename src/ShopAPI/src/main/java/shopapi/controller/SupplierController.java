
package shopapi.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import shopapi.dto.CreateSupplierRequest;
import shopapi.dto.SupplierResponse;
import shopapi.dto.AddressRequest;
import shopapi.service.SupplierService;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

import shopapi.annotation.Authorized;

@Authorized
@RestController
@RequestMapping("/api/v1/suppliers")
@Tag(name = "Suppliers", description = "Управление поставщиками")
@SecurityRequirement(name = "bearerAuth")
public class SupplierController {

    private final SupplierService supplierService;

    public SupplierController(SupplierService supplierService) {
        this.supplierService = supplierService;
    }


    @GetMapping
    @Operation(
            summary = "Получить всех поставщиков",
            description = "Возвращает список всех поставщиков. "
                    + "Если поставщиков нет, возвращается пустой список."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Список поставщиков успешно получен",
                    content = @Content(
                            mediaType = "application/json",
                            array = @ArraySchema(
                                    schema = @Schema(implementation = SupplierResponse.class)
                            ),
                            examples = @ExampleObject(
                                    name = "Список поставщиков",
                                    value = """
                                        [
                                          {
                                            "id": "88047946-8421-4b50-bcc7-07da301428fe",
                                            "name": "ООО БытТехника",
                                            "addressId": "5868b73d-d339-40eb-b2d1-1cac3a9c2a77",
                                            "phoneNumber": "+79991234567"
                                          }
                                        ]
                                        """
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Внутренняя ошибка сервера"
            )
    })
    public List<SupplierResponse> findAll() throws SQLException {
        return supplierService.findAll();
    }


    @GetMapping("/{id}")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Поставщик найден",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = SupplierResponse.class),
                            examples = @ExampleObject(
                                    name = "Поставщик",
                                    value = """
                                        {
                                          "id": "88047946-8421-4b50-bcc7-07da301428fe",
                                          "name": "ООО БытТехника",
                                          "addressId": "5868b73d-d339-40eb-b2d1-1cac3a9c2a77",
                                          "phoneNumber": "+79991234567"
                                        }
                                        """
                            )
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Некорректный UUID"),
            @ApiResponse(responseCode = "404", description = "Поставщик не найден"),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    })
    public SupplierResponse findById(
            @Parameter(description = "UUID поставщика", required = true)
            @PathVariable UUID id
    ) throws SQLException {
        return supplierService.findById(id);
    }


    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Добавить поставщика",
            description = "Создаёт поставщика вместе с новым адресом"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Поставщик успешно создан",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = SupplierResponse.class),
                            examples = @ExampleObject(
                                    value = """
                                        {
                                          "id": "88047946-8421-4b50-bcc7-07da301428fe",
                                          "name": "ООО БытТехника",
                                          "addressId": "5868b73d-d339-40eb-b2d1-1cac3a9c2a77",
                                          "phoneNumber": "+79991234567"
                                        }
                                        """
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Некорректные данные поставщика"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Внутренняя ошибка сервера"
            )
    })
    public SupplierResponse create(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Данные нового поставщика",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = CreateSupplierRequest.class),
                            examples = @ExampleObject(
                                    value = """
                                            {
                                              "name": "ООО БытТехника",
                                              "address": {
                                                "country": "Россия",
                                                "city": "Казань",
                                                "street": "Баумана, 10"
                                              },
                                              "phoneNumber": "+79991234567"
                                            }
                                """
                            )
                    )
            )
            @Valid @org.springframework.web.bind.annotation.RequestBody
            CreateSupplierRequest request
    ) throws SQLException {
        return supplierService.create(request);
    }

    @PatchMapping("/{id}/address")
    @Operation(
            summary = "Изменить адрес поставщика",
            description = "Устанавливает новый ID существующего адреса"
    )
    @ApiResponses({
        @ApiResponse(
                responseCode = "200",
                description = "Адрес поставщика успешно изменён",
                content = @Content(
                        mediaType = "application/json",
                        schema = @Schema(implementation = SupplierResponse.class),
                        examples = @ExampleObject(
                                value = """
                                        {
                                          "id": "88047946-8421-4b50-bcc7-07da301428fe",
                                          "name": "ООО БытТехника",
                                          "addressId": "5868b73d-d339-40eb-b2d1-1cac3a9c2a77",
                                          "phoneNumber": "+79991234567"
                                        }
                                        """
                        )
                )
        ),
        @ApiResponse(responseCode = "400", description = "Некорректные данные адреса или UUID"),
        @ApiResponse(responseCode = "404", description = "Поставщик не найден"),
        @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    })
    public SupplierResponse updateAddress(
            @Parameter(description = "UUID поставщика", required = true)
            @PathVariable UUID id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Новый адрес поставщика",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = AddressRequest.class),
                            examples = @ExampleObject(
                                    value = """
                                {
                                  "country": "Россия",
                                  "city": "Москва",
                                  "street": "Ленина, 10"
                                }
                                """
                            )
                    )
            )
            @Valid
            @org.springframework.web.bind.annotation.RequestBody
            AddressRequest request
    ) throws SQLException {
        return supplierService.updateAddress(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            summary = "Удалить поставщика",
            description = "Удаляет поставщика по UUID"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "204",
                    description = "Поставщик успешно удалён. Тело ответа отсутствует."
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Некорректный формат UUID"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Поставщик не найден"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Внутренняя ошибка сервера"
            )
    })
    public void deleteById(
            @Parameter(description = "UUID поставщика", required = true)
            @PathVariable UUID id
    ) throws SQLException {
        supplierService.deleteById(id);
    }
}
