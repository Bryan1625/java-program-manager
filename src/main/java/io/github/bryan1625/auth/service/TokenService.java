package io.github.bryan1625.auth.service;

import org.eclipse.microprofile.config.inject.ConfigProperty;

import io.github.bryan1625.auth.dto.TokenResponse;
import io.github.bryan1625.usuarios.entity.Usuario;
import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class TokenService {
    @ConfigProperty(name = "smallrye.jwt.new-token.lifespan", defaultValue = "3600")
    long vigencia;

    public TokenResponse emitir(Usuario u) {
        String jwt = Jwt.upn(u.getCorreo())
                .subject(u.getId().toString())
                .groups(u.getRol().name())          // <- esto es lo que lee @RolesAllowed
                .claim("nombre", u.getNombreCompleto())
                .sign();                             // firma con la clave privada (RS256)
        return new TokenResponse(jwt, "Bearer", vigencia);
    }
}