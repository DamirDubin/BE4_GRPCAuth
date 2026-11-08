package shopapi.service;

import org.springframework.stereotype.Service;
import shopapi.authservice.grpc.AuthGrpcServiceGrpc;
import shopapi.authservice.grpc.RegisterRequest;
import shopapi.authservice.grpc.AuthResponse;
import shopapi.authservice.grpc.AuthenticateRequest;

import shopapi.authservice.grpc.ResetPasswordRequest;

import shopapi.authservice.grpc.ValidateTokenRequest;
import shopapi.authservice.grpc.ValidateTokenResponse;

import shopapi.authservice.grpc.ChangePasswordRequest;

@Service
public class AuthGrpcClient {

    private final AuthGrpcServiceGrpc.AuthGrpcServiceBlockingStub authStub;

    public AuthGrpcClient(
            AuthGrpcServiceGrpc.AuthGrpcServiceBlockingStub authStub) {
        this.authStub = authStub;
    }

    public String register(
            String email,
            String firstName,
            String surname,
            String phone,
            String password) {

        RegisterRequest request = RegisterRequest.newBuilder()
                .setEmail(email)
                .setFirstName(firstName)
                .setSurname(surname)
                .setPhone(phone)
                .setPassword(password)
                .build();

        AuthResponse response = authStub.register(request);

        return response.getToken();
    }

    public String authenticate(String email, String password) {

        AuthenticateRequest request = AuthenticateRequest.newBuilder()
                .setEmail(email)
                .setPassword(password)
                .build();

        AuthResponse response = authStub.authenticate(request);

        return response.getToken();
    }

    public void resetPassword(String email) {
        ResetPasswordRequest request = ResetPasswordRequest.newBuilder()
                .setEmail(email)
                .build();

        authStub.resetPassword(request);
    }

    public ValidateTokenResponse validateToken(String token) {

        ValidateTokenRequest request = ValidateTokenRequest.newBuilder()
                .setToken(token)
                .build();

        return authStub.validateToken(request);
    }

    public void changePassword(
            String userId,
            String oldPassword,
            String newPassword
    ) {
        ChangePasswordRequest request = ChangePasswordRequest.newBuilder()
                .setUserId(userId)
                .setOldPassword(oldPassword)
                .setNewPassword(newPassword)
                .build();

        authStub.changePassword(request);
    }
}