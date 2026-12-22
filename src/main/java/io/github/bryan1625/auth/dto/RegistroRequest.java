package io.github.bryan1625.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegistroRequest(
    @NotBlank @Size(max = 150) String nombreCompleto,
    @NotBlank @Email @Size(max = 254) String correo,
    @NotBlank @Pattern(regexp = "^[0-9]{5,20}$", message = "Solo dígitos (5 a 20)") String identificacion,
    @NotBlank @Size(min = 8, max = 72)
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).+$", message = "Debe tener letras y números") String password) {}