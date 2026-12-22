package io.github.bryan1625.usuarios.service;

import java.time.Instant;
import java.util.UUID;

import io.github.bryan1625.common.error.NegocioException;
import io.github.bryan1625.usuarios.dto.ActualizarUsuarioRequest;
import io.github.bryan1625.usuarios.entity.Usuario;
import io.github.bryan1625.usuarios.repository.UsuarioRepository;
import io.quarkus.elytron.security.common.BcryptUtil;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@ApplicationScoped
@RequiredArgsConstructor
public class UsuarioService {
    private final UsuarioRepository usuarios;

    public Usuario obtener(UUID id) {
        return usuarios.findByIdOptional(id)
                .filter(u -> u.getFechaBaja() == null)
                .orElseThrow(() -> NegocioException.noEncontrado("Usuario no encontrado"));
    }

    @Transactional
    public Usuario actualizar(UUID id, ActualizarUsuarioRequest r) {
        var u = obtener(id);
        String correo = r.correo().trim().toLowerCase();
        if (!correo.equals(u.getCorreo()) && usuarios.existeCorreo(correo))
            throw NegocioException.conflicto("El correo ya está registrado");
        u.setNombreCompleto(r.nombreCompleto().trim());
        u.setCorreo(correo);
        return u;
    }

    @Transactional
    public void darDeBaja(UUID id) {
        var u = obtener(id);
        u.setNombreCompleto("Usuario eliminado");
        u.setCorreo("baja-" + id + "@eliminado.invalid");
        u.setIdentificacion("baja-" + id);
        u.setPasswordHash(BcryptUtil.bcryptHash(UUID.randomUUID().toString())); // contraseña inutilizable
        u.setActivo(false);
        u.setFechaBaja(Instant.now());
    }
}