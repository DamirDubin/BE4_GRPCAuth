package shopapi.authservice.repository;

import shopapi.authservice.model.User;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository {

    Optional<User> findByEmail(String email);

    Optional<User> findById(UUID id);

    User create(User user);

    boolean updatePassword(UUID id, String passwordHash);
}