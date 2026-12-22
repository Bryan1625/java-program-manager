package io.github.bryan1625.auth.resource;

import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import io.github.bryan1625.auth.dto.LoginRequest;
import io.github.bryan1625.auth.dto.MensajeResponse;
import io.github.bryan1625.auth.dto.ReenviarRequest;
import io.github.bryan1625.auth.dto.RegistroRequest;
import io.github.bryan1625.auth.dto.TokenResponse;
import io.github.bryan1625.auth.dto.VerificarRequest;
import io.github.bryan1625.auth.service.AuthService;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;

@Path("/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@PermitAll
@Tag(name = "Auth")
@RequiredArgsConstructor
public class AuthResource {
    private final AuthService auth;

    @POST @Path("/registro")
    public Response registro(@Valid RegistroRequest r) {
        auth.registrar(r);
        return Response.status(201).entity(new MensajeResponse("Cuenta creada. Revisa tu correo para activarla")).build();
    }

    @POST @Path("/verificar")
    public MensajeResponse verificar(@Valid VerificarRequest r) {
        auth.verificar(r);
        return new MensajeResponse("Cuenta activada");
    }

    @POST @Path("/reenviar-codigo")
    public Response reenviar(@Valid ReenviarRequest r) {
        auth.reenviarCodigo(r.correo());
        return Response.status(202).entity(new MensajeResponse("Si la cuenta existe y no está activa, se envió un nuevo código")).build();
    }

    @POST @Path("/login")
    public TokenResponse login(@Valid LoginRequest r) { return auth.login(r); }
}