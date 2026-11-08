package shopapi.model;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public class Client {
    private UUID id;
    private String clientName;
    private String clientSurname;
    private LocalDate birthday;
    private String gender;
    private OffsetDateTime registrationDate;
    private UUID addressId;

    public Client(
            UUID id,
            String clientName,
            String clientSurname,
            LocalDate birthday,
            String gender,
            OffsetDateTime registrationDate,
            UUID addressId
    ) {
        this.id = id;
        this.clientName = clientName;
        this.clientSurname = clientSurname;
        this.birthday = birthday;
        this.gender = gender;
        this.registrationDate = registrationDate;
        this.addressId = addressId;
    }

    public UUID getId() {
        return id;
    }

    public String getClientName() {
        return clientName;
    }

    public String getClientSurname() {
        return clientSurname;
    }

    public LocalDate getBirthday() {
        return birthday;
    }

    public String getGender() {
        return gender;
    }

    public OffsetDateTime getRegistrationDate() {
        return registrationDate;
    }

    public UUID getAddressId() {
        return addressId;
    }
}