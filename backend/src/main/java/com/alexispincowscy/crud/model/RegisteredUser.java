package com.alexispincowscy.crud.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "registered_users")
public class RegisteredUser {
    @Id
    private UUID id;
    private String fullName;
    private LocalDate birthDate;
    private String email;
    private String passwordHash;
    private String state;
    private String street;
    private String streetNumber;
    private Instant createdAt;
    private Instant updatedAt;

    protected RegisteredUser() {
    }

    public static RegisteredUser create() {
        var user = new RegisteredUser();
        user.id = UUID.randomUUID();
        user.createdAt = Instant.now();
        return user;
    }

    public void update(String fullName, LocalDate birthDate, String email,
                       String state, String street, String streetNumber, String newPasswordHash) {
        this.fullName = fullName;
        this.birthDate = birthDate;
        this.email = email;
        this.state = state;
        this.street = street;
        this.streetNumber = streetNumber;
        if (newPasswordHash != null) {
            passwordHash = newPasswordHash;
        }
        updatedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public String getEmail() {
        return email;
    }

    public String getState() {
        return state;
    }

    public String getStreet() {
        return street;
    }

    public String getStreetNumber() {
        return streetNumber;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
