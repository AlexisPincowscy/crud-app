package com.alexispincowscy.crud.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record UserResponse(UUID id, String fullName, LocalDate birthDate, String email,
                           UserRequest.Address address, Instant createdAt, Instant updatedAt) {
}
