package io.github.bryan1625.usuarios.dto;

import java.time.Instant;
import java.util.UUID;

import io.github.bryan1625.usuarios.entity.Rol;

public record UsuarioResponse(UUID id, String nombreCompleto, String correo, String identificacion,
                              Rol rol, Instant fechaCreacion) {}