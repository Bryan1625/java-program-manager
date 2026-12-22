package io.github.bryan1625.usuarios.resource;

import java.util.UUID;

import org.eclipse.microprofile.jwt.JsonWebToken;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import io.github.bryan1625.usuarios.dto.ActualizarUsuarioRequest;
import io.github.bryan1625.usuarios.dto.UsuarioResponse;
import io.github.bryan1625.usuarios.mapper.UsuarioMapper;
import io.github.bryan1625.usuarios.service.UsuarioService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;

@Path("/usuarios/me")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed({"ESTUDIANTE", "PROFESOR"})
@Tag(name = "Usuarios")
@RequiredArgsConstructor
public class UsuarioResource {
    private final UsuarioService service;
    private final UsuarioMapper mapper;
    private final JsonWebToken jwt;

    private UUID miId() { return UUID.fromString(jwt.getSubject()); }

    @GET
    public UsuarioResponse perfil() { return mapper.toResponse(service.obtener(miId())); }

    @PUT
    public UsuarioResponse actualizar(@Valid ActualizarUsuarioRequest r) {
        return mapper.toResponse(service.actualizar(miId(), r));
    }

    @DELETE
    public Response baja() { service.darDeBaja(miId()); return Response.noContent().build(); }
}