package edu.vistula.customers;
import jakarta.validation.constraints.*;
public record CustomerInput(
    @NotBlank @Size(max=100) String firstName,
    @NotBlank @Size(max=100) String lastName,
    @NotBlank @Email @Size(max=254) String email
) {}
