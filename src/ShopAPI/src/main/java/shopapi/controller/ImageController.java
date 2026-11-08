
package shopapi.controller;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import shopapi.service.ImageService;

import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;
import java.util.UUID;

import shopapi.annotation.Authorized;

@Authorized
@RestController
@RequestMapping("/api/v1/images")
@Validated
@Tag(name = "Images", description = "Управление изображениями товаров")
@SecurityRequirement(name = "bearerAuth")
public class ImageController {

    private final ImageService imageService;

    public ImageController(ImageService imageService) {
        this.imageService = imageService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(
            summary = "Добавить изображение и связать его с товаром",
            description = "Принимает файл изображения и ID существующего товара."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Изображение успешно создано",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = Map.class),
                            examples = @ExampleObject(
                                    name = "Успешное создание",
                                    value = "{\"id\":\"88047946-8421-4b50-bcc7-07da301428fe\"}"
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Пустое изображение, отсутствует обязательное поле "
                            + "или некорректный формат данных"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Товар не найден"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Внутренняя ошибка сервера"
            )
    })
    public ResponseEntity<Map<String, UUID>> create(
            @RequestParam("image") MultipartFile image,
            @RequestParam("productId") UUID productId
    ) throws SQLException, IOException {

        if (image.isEmpty()) {
            throw new IllegalArgumentException(
                    "Изображение не должно быть пустым"
            );
        }

        byte[] imageBytes = image.getBytes();
        validateImage(imageBytes);

        UUID imageId = imageService.create(
                imageBytes,
                productId
        );

        var location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(imageId)
                .toUri();

        return ResponseEntity.created(location)
                .body(Map.of("id", imageId));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(
            summary = "Обновить изображение",
            description = "Заменяет существующее изображение новым файлом."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Изображение успешно обновлено"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Изображение пустое или ID имеет некорректный формат"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Изображение не найдено"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Внутренняя ошибка сервера"
            )
    })
    public ResponseEntity<Void> update(
            @PathVariable UUID id,
            @RequestParam("image") MultipartFile image
    ) throws SQLException, IOException {

        if (image.isEmpty()) {
            throw new IllegalArgumentException("Новое изображение не должно быть пустым");
        }

        byte[] imageBytes = image.getBytes();
        validateImage(imageBytes);

        imageService.update(id, imageBytes);

        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Удалить изображение по ID",
            description = "Удаляет изображение и отвязывает его от товара."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "204",
                    description = "Изображение успешно удалено"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "ID имеет некорректный формат"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Изображение не найдено"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Внутренняя ошибка сервера"
            )
    })
    public ResponseEntity<Void> delete(@PathVariable UUID id)
            throws SQLException {

        imageService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping(
            value = "/{id}",
            produces = MediaType.APPLICATION_OCTET_STREAM_VALUE
    )
    @Operation(
            summary = "Скачать изображение по ID",
            description = "Возвращает байты изображения как application/octet-stream "
                    + "и устанавливает Content-Disposition: attachment для скачивания."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Изображение успешно получено",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_OCTET_STREAM_VALUE,
                            schema = @Schema(
                                    type = "string",
                                    format = "binary"
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "ID имеет некорректный формат"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Изображение не найдено"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Внутренняя ошибка сервера"
            )
    })
    public ResponseEntity<byte[]> getById(@PathVariable UUID id)
            throws SQLException {

        return imageResponse(
                imageService.findById(id),
                "image-" + id + ".bin"
        );
    }

    @GetMapping(
            value = "/product/{productId}",
            produces = MediaType.APPLICATION_OCTET_STREAM_VALUE
    )
    @Operation(
            summary = "Скачать изображение товара по ID товара",
            description = "Возвращает бинарные данные изображения, связанного с товаром."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Изображение товара успешно получено",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_OCTET_STREAM_VALUE,
                            schema = @Schema(
                                    type = "string",
                                    format = "binary"
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "ID товара имеет некорректный формат"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Товар или его изображение не найдены"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Внутренняя ошибка сервера"
            )
    })
    public ResponseEntity<byte[]> getByProductId(
            @PathVariable UUID productId
    ) throws SQLException {

        return imageResponse(
                imageService.findByProductId(productId),
                "product-" + productId + "-image.bin"
        );
    }

    private ResponseEntity<byte[]> imageResponse(
            byte[] image,
            String filename
    ) {
        String extension = detectImageExtension(image);

        String finalFilename = filename.replace(".bin", extension);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + finalFilename + "\""
                )
                .body(image);
    }

    private String detectImageExtension(byte[] image) {
        if (image.length >= 3
                && (image[0] & 0xFF) == 0xFF
                && (image[1] & 0xFF) == 0xD8
                && (image[2] & 0xFF) == 0xFF) {
            return ".jpg";
        }

        if (image.length >= 8
                && (image[0] & 0xFF) == 0x89
                && image[1] == 0x50
                && image[2] == 0x4E
                && image[3] == 0x47) {
            return ".png";
        }

        if (image.length >= 6
                && image[0] == 0x47
                && image[1] == 0x49
                && image[2] == 0x46) {
            return ".gif";
        }

        if (image.length >= 12
                && image[0] == 0x52
                && image[1] == 0x49
                && image[2] == 0x46
                && image[3] == 0x46
                && image[8] == 0x57
                && image[9] == 0x45
                && image[10] == 0x42
                && image[11] == 0x50) {
            return ".webp";
        }

        if (image.length >= 2
                && image[0] == 0x42
                && image[1] == 0x4D) {
            return ".bmp";
        }

        return ".bin";
    }

    private void validateImage(byte[] image) {
        if (image == null || image.length == 0) {
            throw new IllegalArgumentException("Изображение не должно быть пустым");
        }

        if (detectImageExtension(image).equals(".bin")) {
            throw new IllegalArgumentException(
                    "Неподдерживаемый формат изображения. Допустимы JPEG, PNG, GIF, WebP и BMP"
            );
        }
    }
}
