package shopapi.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import shopapi.dto.AddressRequest;
import shopapi.dto.AddressResponse;
import shopapi.dto.CreateClientRequest;
import shopapi.dto.ClientResponse;

import shopapi.mapper.AddressMapper;
import shopapi.mapper.ClientMapper;
import shopapi.model.Client;
import shopapi.model.Address;
import shopapi.service.ClientService;

import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;

import shopapi.annotation.Authorized;

@Authorized
@RestController
@RequestMapping("/api/v1/clients")
@Tag(name = "Clients", description = "Управление клиентами магазина")
@SecurityRequirement(name = "bearerAuth")
public class ClientController {

    private final ClientService clientService;
    private final ClientMapper clientMapper;
    private final AddressMapper addressMapper;

    public ClientController(
            ClientService clientService,
            ClientMapper clientMapper,
            AddressMapper addressMapper
    ) {
        this.clientService = clientService;
        this.clientMapper = clientMapper;
        this.addressMapper = addressMapper;
    }

    @Operation(
            summary = "Получить список клиентов",
            description = "Возвращает список клиентов с необязательной пагинацией"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Список клиентов успешно получен",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ClientResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Некорректные параметры пагинации",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Внутренняя ошибка сервера",
                    content = @Content
            )
    })
    @GetMapping
    public ResponseEntity<List<ClientResponse>> getAllClients(
            @Parameter(description = "Максимальное количество клиентов в ответе", example = "10")
            @RequestParam(required = false) Integer limit,

            @Parameter(description = "Количество клиентов, которые нужно пропустить", example = "0")
            @RequestParam(required = false) Integer offset
    ) throws SQLException {

        List<Client> clients = clientService.getAllClients(limit, offset);

        List<ClientResponse> response = clients.stream()
                .map(clientMapper::toResponse)
                .toList();

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Создать клиента",
            description = "Создаёт нового клиента магазина"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Клиент успешно создан",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ClientResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Некорректные данные клиента",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Внутренняя ошибка сервера",
                    content = @Content
            )
    })
    @PostMapping
    public ResponseEntity<ClientResponse> createClient(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Данные нового клиента",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = CreateClientRequest.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "name": "Иван",
                                      "surname": "Иванов",
                                      "birthday": "2000-05-15",
                                      "gender": "Мужской"
                                      "address": {
                                          "country": "Россия",
                                          "city": "Казань",
                                          "street": "Баумана, 10"
                                    }
                                    """)
                    )
            )
            @Valid @org.springframework.web.bind.annotation.RequestBody
            CreateClientRequest request
    ) throws SQLException {
        Client client = clientService.createClient(
                request.name(),
                request.surname(),
                request.birthday(),
                request.gender(),
                request.address()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(clientMapper.toResponse(client));
    }

    @Operation(
            summary = "Найти клиентов по имени и фамилии",
            description = "Возвращает список клиентов, соответствующих указанным имени и фамилии"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Поиск выполнен. Если совпадений нет, возвращается пустой список",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ClientResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Не указаны обязательные параметры поиска",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Внутренняя ошибка сервера",
                    content = @Content
            )
    })
    @GetMapping("/search")
    public ResponseEntity<List<ClientResponse>> findClients(
            @Parameter(
                    description = "Имя клиента",
                    example = "Иван",
                    required = true
            )
            @RequestParam String name,

            @Parameter(
                    description = "Фамилия клиента",
                    example = "Иванов",
                    required = true
            )
            @RequestParam String surname
    ) throws SQLException {
        List<Client> clients =
                clientService.searchClients(name, surname);

        List<ClientResponse> response = clients.stream()
                .map(clientMapper::toResponse)
                .toList();

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Удалить клиента",
            description = "Удаляет клиента по UUID. При успешном удалении возвращает пустой ответ"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "204",
                    description = "Клиент успешно удалён"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Некорректный формат UUID",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Клиент с указанным ID не найден",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = shopapi.exception.GlobalExceptionHandler.ApiError.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "message": "Клиент не найден"
                                    }
                                    """)
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Внутренняя ошибка сервера",
                    content = @Content
            )
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClient(
            @Parameter(
                    description = "UUID клиента, которого нужно удалить",
                    example = "550e8400-e29b-41d4-a716-446655440000",
                    required = true
            )
            @PathVariable UUID id
    )
            throws SQLException {

        boolean deleted = clientService.deleteClient(id);

        if (!deleted) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Клиент с ID " + id + " не найден"
            );
        }

        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Обновить адрес клиента",
            description = "Создаёт новый адрес и связывает его с указанным клиентом"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Адрес клиента успешно обновлён",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = AddressResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Некорректные данные адреса или UUID клиента",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Клиент не найден",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = shopapi.exception.GlobalExceptionHandler.ApiError.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "message": "Клиент не найден"
                                    }
                                    """)
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Внутренняя ошибка сервера",
                    content = @Content
            )
    })
    @PatchMapping("/{id}/address")
    public ResponseEntity<AddressResponse> updateClientAddress(
            @Parameter(
                    description = "UUID клиента",
                    example = "550e8400-e29b-41d4-a716-446655440000",
                    required = true
            )
            @PathVariable UUID id,

            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Новый адрес клиента",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = AddressRequest.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "country": "Россия",
                                      "city": "Москва",
                                      "street": "Тверская, 10"
                                    }
                                    """)
                    )
            )
            @Valid @org.springframework.web.bind.annotation.RequestBody
            AddressRequest request
    ) throws SQLException {
        try {
            Address address =
                    clientService.updateClientAddress(id, request);

            return ResponseEntity.ok(addressMapper.toResponse(address));

        } catch (SQLException exception) {
            if (exception.getMessage() != null
                    && exception.getMessage().startsWith(
                    "Клиент не найден:")) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Клиент не найден"
                );
            }

            throw exception;
        }
    }
}