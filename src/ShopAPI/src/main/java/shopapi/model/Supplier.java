
package shopapi.model;

import java.util.UUID;

public class Supplier {
    private UUID id;
    private String name;
    private UUID addressId;
    private String phoneNumber;

    public Supplier() {
    }

    public Supplier(UUID id, String name, UUID addressId, String phoneNumber) {
        this.id = id;
        this.name = name;
        this.addressId = addressId;
        this.phoneNumber = phoneNumber;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public UUID getAddressId() {
        return addressId;
    }

    public void setAddressId(UUID addressId) {
        this.addressId = addressId;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
}
