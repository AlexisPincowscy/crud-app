package com.alexispincowscy.crud.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record UserRequest(
        @NotBlank @Size(min = 3, max = 255) String fullName,
        @NotNull @PastOrPresent LocalDate birthDate,
        @NotBlank @Email @Size(max = 255) String email,
        @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*[0-9])(?=.*[^A-Za-z0-9]).{8,128}$",
                 message = "Use de 8 a 128 caracteres, com letras, números e um caractere especial")
        String password,
        @NotNull @Valid Address address) {

    public record Address(
            @NotNull @Pattern(regexp = "AC|AL|AP|AM|BA|CE|DF|ES|GO|MA|MT|MS|MG|PA|PB|PR|PE|PI|RJ|RN|RS|RO|RR|SC|SP|SE|TO") String state,
            @NotBlank @Size(max = 255) String street,
            @NotNull @Pattern(regexp = "[0-9]{1,32}") String number) {
    }
}
