
package shopapi.authservice.grpc;

import io.grpc.stub.StreamObserver;
import org.springframework.stereotype.Component;
import shopapi.authservice.service.AuthService;
import shopapi.authservice.service.JwtService;

import java.util.UUID;

@Component
public class AuthGrpcService
        extends AuthGrpcServiceGrpc.AuthGrpcServiceImplBase {

    private final AuthService authService;
    private final JwtService jwtService;

    public AuthGrpcService(
            AuthService authService,
            JwtService jwtService
    ) {
        this.authService = authService;
        this.jwtService = jwtService;
    }

    @Override
    public void register(
            RegisterRequest request,
            StreamObserver<AuthResponse> responseObserver
    ) {
        try {
            String token = authService.register(
                    request.getEmail(),
                    request.getFirstName(),
                    request.getSurname(),
                    request.getPhone(),
                    request.getPassword()
            );

            AuthResponse response = AuthResponse.newBuilder()
                    .setToken(token)
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (IllegalArgumentException e) {
            responseObserver.onError(
                    io.grpc.Status.ALREADY_EXISTS
                            .withDescription(e.getMessage())
                            .asRuntimeException()
            );
        } catch (Exception e) {
            responseObserver.onError(
                    io.grpc.Status.INTERNAL
                            .withDescription(e.getMessage())
                            .asRuntimeException()
            );
        }
    }

    @Override
    public void authenticate(
            AuthenticateRequest request,
            StreamObserver<AuthResponse> responseObserver
    ) {
        try {
            String token = authService.authenticate(
                    request.getEmail(),
                    request.getPassword()
            );

            AuthResponse response = AuthResponse.newBuilder()
                    .setToken(token)
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (Exception e) {
            responseObserver.onError(
                    io.grpc.Status.UNAUTHENTICATED
                            .withDescription(e.getMessage())
                            .asRuntimeException()
            );
        }
    }

    @Override
    public void validateToken(
            ValidateTokenRequest request,
            StreamObserver<ValidateTokenResponse> responseObserver
    ) {
        try {
            String token = request.getToken();

            boolean valid = jwtService.validateToken(token);

            ValidateTokenResponse.Builder response = ValidateTokenResponse.newBuilder()
                    .setValid(valid);

            if (valid) {
                response.setUserId(
                        jwtService.extractUserId(token).toString()
                );
            }

            responseObserver.onNext(response.build());
            responseObserver.onCompleted();

        } catch (Exception e) {
            responseObserver.onError(
                    io.grpc.Status.INTERNAL
                            .withDescription("Ошибка проверки токена")
                            .asRuntimeException()
            );
        }
    }

    @Override
    public void changePassword(
            ChangePasswordRequest request,
            StreamObserver<com.google.protobuf.Empty> responseObserver
    ) {
        try {
            UUID userId = UUID.fromString(request.getUserId());

            authService.changePassword(
                    userId,
                    request.getOldPassword(),
                    request.getNewPassword()
            );

            responseObserver.onNext(com.google.protobuf.Empty.newBuilder().build());
            responseObserver.onCompleted();

        } catch (IllegalArgumentException e) {
            responseObserver.onError(
                    io.grpc.Status.INVALID_ARGUMENT
                            .withDescription(e.getMessage())
                            .asRuntimeException()
            );
        } catch (Exception e) {
            responseObserver.onError(
                    io.grpc.Status.INTERNAL
                            .withDescription("Не удалось изменить пароль")
                            .asRuntimeException()
            );
        }
    }

    @Override
    public void resetPassword(
            ResetPasswordRequest request,
            StreamObserver<com.google.protobuf.Empty> responseObserver
    ) {
        try {
            authService.resetPassword(request.getEmail());

            responseObserver.onNext(com.google.protobuf.Empty.newBuilder().build());
            responseObserver.onCompleted();

        } catch (IllegalArgumentException e) {
            responseObserver.onError(
                    io.grpc.Status.NOT_FOUND
                            .withDescription(e.getMessage())
                            .asRuntimeException()
            );
        } catch (Exception e) {
            responseObserver.onError(
                    io.grpc.Status.INTERNAL
                            .withDescription("Не удалось восстановить пароль")
                            .asRuntimeException()
            );
        }
    }
}
