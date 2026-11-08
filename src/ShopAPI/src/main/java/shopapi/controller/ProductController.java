
package shopapi.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import shopapi.dto.ProductResponse;
import shopapi.mapper.ProductMapper;
import shopapi.model.Product;
import shopapi.service.ProductService;

import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import shopapi.dto.CreateProductRequest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import shopapi.annotation.Authorized;

@Authorized
@RestController
@RequestMapping("/api/v1/products")
@Tag(name = "Products", description = "Управление товарами магазина")
@SecurityRequirement(name = "bearerAuth")
public class ProductController {

    private final ProductService productService;
    private final ProductMapper productMapper;

    public ProductController(
            ProductService productService,
            ProductMapper productMapper
    ) {
        this.productService = productService;
        this.productMapper = productMapper;
    }

    @Operation(
            summary = "Получить список товаров",
            description = "Возвращает список доступных товаров магазина"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Список товаров успешно получен",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = ProductResponse.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Внутренняя ошибка сервера",
                    content = @Content
            )
    })
    @GetMapping
    public ResponseEntity<List<ProductResponse>> getAllProducts()
            throws SQLException {

        List<ProductResponse> products = productService.getAllProducts()
                .stream()
                .map(productMapper::toResponse)
                .toList();

        return ResponseEntity.ok(products);
    }

    @Operation(
            summary = "Получить товар по ID",
            description = "Возвращает информацию о товаре по его уникальному UUID"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Товар успешно найден",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = ProductResponse.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Некорректный формат UUID",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Товар не найден",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = shopapi.exception.GlobalExceptionHandler.ApiError.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Внутренняя ошибка сервера",
                    content = @Content
            )
    })
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProductById(
            @Parameter(
                    description = "Уникальный идентификатор товара",
                    example = "550e8400-e29b-41d4-a716-446655440000",
                    required = true
            )
            @PathVariable UUID id
    ) throws SQLException {

        Product product = productService.getProductById(id);
        ProductResponse response = productMapper.toResponse(product);

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Создать товар",
            description = "Создаёт новый товар в магазине и возвращает его данные"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Товар успешно создан",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ProductResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Некорректные данные товара",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Внутренняя ошибка сервера",
                    content = @Content
            )
    })
    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Данные нового товара",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = CreateProductRequest.class),
                            examples = @io.swagger.v3.oas.annotations.media.ExampleObject(
                                    value = """
                                        {
                                          "name": "Холодильник Samsung",
                                          "categoryId": "550e8400-e29b-41d4-a716-446655440001",
                                          "price": 79999.99,
                                          "availableStock": 10,
                                          "supplierId": "550e8400-e29b-41d4-a716-446655440002",
                                          "imageId": null
                                        }
                                        """
                            )
                    )
            )
            @Valid @org.springframework.web.bind.annotation.RequestBody
            CreateProductRequest request
    ) throws SQLException {

        Product product = productService.createProduct(request);
        ProductResponse response = productMapper.toResponse(product);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @Operation(
            summary = "Обновить товар",
            description = "Полностью обновляет данные существующего товара по его UUID"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Товар успешно обновлён",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ProductResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Некорректный UUID или данные товара",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Товар не найден",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = shopapi.exception.GlobalExceptionHandler.ApiError.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Внутренняя ошибка сервера",
                    content = @Content
            )
    })
    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> updateProduct(
            @Parameter(
                    description = "UUID обновляемого товара",
                    example = "550e8400-e29b-41d4-a716-446655440000",
                    required = true
            )
            @PathVariable UUID id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Полные новые данные товара",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = CreateProductRequest.class),
                            examples = @io.swagger.v3.oas.annotations.media.ExampleObject(
                                    value = """
                                        {
                                          "name": "Холодильник Samsung обновлённый",
                                          "categoryId": "550e8400-e29b-41d4-a716-446655440001",
                                          "price": 82999.99,
                                          "availableStock": 8,
                                          "supplierId": "550e8400-e29b-41d4-a716-446655440002",
                                          "imageId": null
                                        }
                                        """
                            )
                    )
            )
            @Valid @org.springframework.web.bind.annotation.RequestBody
            CreateProductRequest request
    ) throws SQLException {
        Product product = productService.updateProduct(id, request);
        ProductResponse response = productMapper.toResponse(product);

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Удалить товар",
            description = "Удаляет товар из магазина по его уникальному UUID"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "204",
                    description = "Товар успешно удалён"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Некорректный формат UUID",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Товар не найден",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = shopapi.exception.GlobalExceptionHandler.ApiError.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Внутренняя ошибка сервера",
                    content = @Content
            )
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(
            @Parameter(
                    description = "UUID удаляемого товара",
                    example = "550e8400-e29b-41d4-a716-446655440000",
                    required = true
            )
            @PathVariable UUID id
    ) throws SQLException {
        productService.deleteProduct(id);

        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Уменьшить остаток товара",
            description = "Списывает указанное количество единиц товара со склада и возвращает обновлённые данные"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Остаток товара успешно уменьшен",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ProductResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Количество должно быть положительным и не превышать остаток товара",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = shopapi.exception.GlobalExceptionHandler.ApiError.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Товар не найден",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = shopapi.exception.GlobalExceptionHandler.ApiError.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Внутренняя ошибка сервера",
                    content = @Content
            )
    })
    @PatchMapping("/{id}/stock")
    public ResponseEntity<ProductResponse> decreaseStock(
            @Parameter(
                    description = "UUID товара, остаток которого нужно уменьшить",
                    example = "550e8400-e29b-41d4-a716-446655440000",
                    required = true
            )
            @PathVariable UUID id,

            @Parameter(
                    description = "Количество единиц товара для списания",
                    example = "3",
                    required = true
            )
            @RequestParam int quantity
    ) throws SQLException {
        Product product = productService.decreaseStock(id, quantity);
        ProductResponse response = productMapper.toResponse(product);

        return ResponseEntity.ok(response);
    }
}
