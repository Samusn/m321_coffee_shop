package ch.bbw.ss.customerservice;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * Customer with name, address and contact, linked to a Keycloak login.
 */
@Entity
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, updatable = false)
    private String keycloakUserId;

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String street;

    @Column(nullable = false)
    private String zipCode;

    @Column(nullable = false)
    private String city;

    private String phone;

    protected Customer() {
    }

    public Customer(String keycloakUserId, String firstName, String lastName, String email,
                    String street, String zipCode, String city, String phone) {
        this.keycloakUserId = keycloakUserId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.street = street;
        this.zipCode = zipCode;
        this.city = city;
        this.phone = phone;
    }

    /**
     * Takes over the changeable fields of an update request.
     * @param request the new values
     */
    public void update(UpdateCustomerRequest request) {
        this.firstName = request.firstName();
        this.lastName = request.lastName();
        this.email = request.email();
        this.street = request.street();
        this.zipCode = request.zipCode();
        this.city = request.city();
        this.phone = request.phone();
    }

    public Long getId() {
        return id;
    }

    public String getKeycloakUserId() {
        return keycloakUserId;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }

    public String getStreet() {
        return street;
    }

    public String getZipCode() {
        return zipCode;
    }

    public String getCity() {
        return city;
    }

    public String getPhone() {
        return phone;
    }
}
