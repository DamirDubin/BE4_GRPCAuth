package shopapi.authservice.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class User {

    private UUID id;
    private String email;
    private String firstName;
    private String surname;
    private String phone;
    private String passwordHash;
    private LocalDateTime createdAt;

    public User(
            UUID id,
            String email,
            String firstName,
            String surname,
            String phone,
            String passwordHash,
            LocalDateTime createdAt
    ) {
        this.id = id;
        this.email = email;
        this.firstName = firstName;
        this.surname = surname;
        this.phone = phone;
        this.passwordHash = passwordHash;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getSurname() {
        return surname;
    }

    public String getPhone() {
        return phone;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}