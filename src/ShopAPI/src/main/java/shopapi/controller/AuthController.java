package shopapi.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import shopapi.annotation.Authorized;
import shopapi.dto.*;
import shopapi.service.AuthGrpcClient;

import shopapi.dto.ChangePasswordRequestDto;
import jakarta.servlet.http.HttpServletRequest;

@Tag(name = "Authentication", description = "Регистрация и авторизация пользователей")
@RestController
public class AuthController {

    private final AuthGrpcClient authGrpcClient;

    public AuthController(AuthGrpcClient authGrpcClient) {
        this.authGrpcClient = authGrpcClient;
    }

    @Operation(
            summary = "Регистрация пользователя",
            description = "Создаёт нового пользователя и возвращает JWT-токен"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Пользователь успешно зарегистрирован",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = AuthResponseDto.class),
                            examples = @ExampleObject(value = """
                                {
                                  "token": "eyJhbGciOiJIUzI1NiJ9..."
                                }
                                """)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Некорректные данные регистрации",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Пользователь с таким email уже существует",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Внутренняя ошибка сервера",
                    content = @Content
            )
    })
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponseDto register(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Данные для регистрации нового пользователя",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = RegisterRequestDto.class),
                            examples = @ExampleObject(value = """
                        {
                          "email": "ivan@example.com",
                          "firstName": "Иван",
                          "surname": "Иванов",
                          "phone": "+79991234567",
                          "password": "Password123"
                        }
                        """)
                    )
            )
            @Valid @RequestBody RegisterRequestDto request) {

        String token = authGrpcClient.register(
                request.email(),
                request.firstName(),
                request.surname(),
                request.phone(),
                request.password()
        );

        return new AuthResponseDto(token);
    }

    @Operation(
            summary = "Авторизация пользователя",
            description = "Проверяет email и пароль пользователя и возвращает JWT-токен"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Пользователь успешно авторизован",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = AuthResponseDto.class),
                            examples = @ExampleObject(value = """
                                {
                                  "token": "eyJhbGciOiJIUzI1NiJ9..."
                                }
                                """)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Некорректные данные запроса",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Неверный email или пароль",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Внутренняя ошибка сервера",
                    content = @Content
            )
    })
    @PostMapping("/auth")
    public AuthResponseDto authenticate(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Данные для входа в аккаунт",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = AuthenticateRequestDto.class),
                            examples = @ExampleObject(value = """
                        {
                          "email": "ivan@example.com",
                          "password": "Password123"
                        }
                        """)
                    )
            )
            @Valid @RequestBody AuthenticateRequestDto request) {

        String token = authGrpcClient.authenticate(
                request.email(),
                request.password()
        );

        return new AuthResponseDto(token);
    }

    @Operation(
            summary = "Восстановление пароля",
            description = "Запускает восстановление пароля пользователя. Временный пароль выводится в консоль AuthService"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Запрос на восстановление пароля успешно обработан",
                    content = @Content(
                            mediaType = "text/plain",
                            examples = @ExampleObject(
                                    value = "Пароль успешно сброшен. Временный пароль выведен в консоль AuthService."
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Некорректный email",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Пользователь с таким email не найден",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Внутренняя ошибка сервера",
                    content = @Content
            )
    })
    @PostMapping("/reset")
    public String resetPassword(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Email пользователя, которому необходимо восстановить пароль",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ResetPasswordRequestDto.class),
                            examples = @ExampleObject(value = """
                        {
                          "email": "ivan@example.com"
                        }
                        """)
                    )
            )
            @Valid @RequestBody ResetPasswordRequestDto request) {

        authGrpcClient.resetPassword(request.email());

        return "Пароль успешно сброшен. Временный пароль выведен в консоль AuthService.";
    }

    @Operation(
            summary = "Изменить пароль",
            description = "Изменяет пароль авторизованного пользователя. Требуется JWT-токен"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Пароль успешно изменён",
                    content = @Content(
                            mediaType = "text/plain",
                            examples = @ExampleObject(value = "Пароль успешно изменён")
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Некорректные данные запроса или неверный старый пароль",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Отсутствует или недействителен JWT-токен",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Внутренняя ошибка сервера",
                    content = @Content
            )
    })
    @SecurityRequirement(name = "bearerAuth")
    @Authorized
    @PatchMapping("/change-password")
    public ResponseEntity<String> changePassword(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Старый и новый пароль пользователя",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ChangePasswordRequestDto.class),
                            examples = @ExampleObject(value = """
                        {
                          "oldPassword": "Password123",
                          "newPassword": "NewPassword123"
                        }
                        """)
                    )
            )
            @Valid @RequestBody ChangePasswordRequestDto request,
            HttpServletRequest httpRequest
    ) {
        String userId = (String) httpRequest.getAttribute("userId");

        authGrpcClient.changePassword(
                userId,
                request.oldPassword(),
                request.newPassword()
        );

        return ResponseEntity.ok("Пароль успешно изменён");
    }
}