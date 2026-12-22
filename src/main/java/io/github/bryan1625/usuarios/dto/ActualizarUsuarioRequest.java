package io.github.bryan1625.usuarios.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ActualizarUsuarioRequest(@NotBlank @Size(max = 150) String nombreCompleto,
                                       @NotBlank @Email @Size(max = 254) String correo) {}