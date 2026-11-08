package shopapi.authservice.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import shopapi.authservice.model.User;
import shopapi.authservice.repository.UserRepository;
import java.security.SecureRandom;

import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public String register(
            String email,
            String firstName,
            String surname,
            String phone,
            String password
    ) {
        if (userRepository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException(
                    "Пользователь с таким email уже зарегистрирован"
            );
        }

        String passwordHash = passwordEncoder.encode(password);

        User user = new User(
                null,
                email,
                firstName,
                surname,
                phone,
                passwordHash,
                null
        );

        // Сохраняем пользователя и получаем его UUID
        User createdUser = userRepository.create(user);

        // Создаём JWT
        return jwtService.generateToken(createdUser.getId());
    }

    public String authenticate(String email, String password) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Неверный email или пароль"
                ));

        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new IllegalArgumentException(
                    "Неверный email или пароль"
            );
        }

        return jwtService.generateToken(user.getId());
    }

    public void changePassword(
            UUID userId,
            String oldPassword,
            String newPassword
    ) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Пользователь не найден"
                ));

        if (!passwordEncoder.matches(oldPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException(
                    "Неверный старый пароль"
            );
        }

        String newPasswordHash = passwordEncoder.encode(newPassword);

        boolean updated = userRepository.updatePassword(
                userId,
                newPasswordHash
        );

        if (!updated) {
            throw new IllegalStateException(
                    "Не удалось обновить пароль"
            );
        }
    }

    public void resetPassword(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Пользователь с таким email не найден"
                ));

        SecureRandom random = new SecureRandom();
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%&*";

        StringBuilder temporaryPassword = new StringBuilder();

        for (int i = 0; i < 16; i++) {
            temporaryPassword.append(chars.charAt(random.nextInt(chars.length())));
        }

        String password = temporaryPassword.toString();

        String passwordHash = passwordEncoder.encode(password);

        boolean updated = userRepository.updatePassword(
                user.getId(),
                passwordHash
        );

        if (!updated) {
            throw new IllegalStateException(
                    "Не удалось восстановить пароль"
            );
        }

        System.out.println(
                "Временный пароль для " + email + ": " + password
        );

    }
}