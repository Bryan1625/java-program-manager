package io.github.bryan1625.usuarios.mapper;

import org.mapstruct.Mapper;

import io.github.bryan1625.usuarios.dto.UsuarioResponse;
import io.github.bryan1625.usuarios.entity.Usuario;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class UsuarioMapper {
    public UsuarioResponse toResponse(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNombreCompleto(), u.getCorreo(),
                u.getIdentificacion(), u.getRol(), u.getFechaCreacion());
    }
}