package io.github.bryan1625.auth.service;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;

import io.github.bryan1625.auth.dto.LoginRequest;
import io.github.bryan1625.auth.dto.RegistroRequest;
import io.github.bryan1625.auth.dto.TokenResponse;
import io.github.bryan1625.auth.dto.VerificarRequest;
import io.github.bryan1625.auth.entity.CodigoVerificacion;
import io.github.bryan1625.auth.event.CodigoGeneradoEvent;
import io.github.bryan1625.auth.repository.CodigoVerificacionRepository;
import io.github.bryan1625.common.error.NegocioException;
import io.github.bryan1625.usuarios.entity.Rol;
import io.github.bryan1625.usuarios.entity.Usuario;
import io.github.bryan1625.usuarios.repository.UsuarioRepository;
import io.quarkus.elytron.security.common.BcryptUtil;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Event;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@ApplicationScoped
@RequiredArgsConstructor
public class AuthService {
    private static final Duration VIGENCIA_CODIGO = Duration.ofMinutes(15);
    private static final Duration ESPERA_REENVIO = Duration.ofSeconds(60);
    private static final int MAX_INTENTOS = 5;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final UsuarioRepository usuarios;
    private final CodigoVerificacionRepository codigos;
    private final Event<CodigoGeneradoEvent> eventos;
    private final TokenService tokens;

    @Transactional
    public void registrar(RegistroRequest r) {
        String correo = normalizar(r.correo());
        if (usuarios.existeCorreo(correo)) throw NegocioException.conflicto("El correo ya está registrado");
        if (usuarios.existeIdentificacion(r.identificacion()))
            throw NegocioException.conflicto("La identificación ya está registrada");

        var u = new Usuario();
        u.setNombreCompleto(r.nombreCompleto().trim());
        u.setCorreo(correo);
        u.setIdentificacion(r.identificacion());
        u.setPasswordHash(BcryptUtil.bcryptHash(r.password()));
        u.setRol(Rol.ESTUDIANTE);
        u.setActivo(false);
        usuarios.persist(u);
        emitirCodigo(u);
    }

    // dontRollbackOn: si lanzamos la excepción por código incorrecto, el contador
    // de intentos DEBE guardarse. Por defecto una RuntimeException revierte tod0.
    @Transactional(dontRollbackOn = NegocioException.class)
    public void verificar(VerificarRequest r) {
        var u = usuarios.buscarPorCorreo(normalizar(r.correo()))
                .orElseThrow(() -> NegocioException.invalido("Código inválido o expirado"));
        if (u.isActivo()) throw NegocioException.conflicto("La cuenta ya está activada");

        var c = codigos.ultimoPendiente(u.getId())
                .orElseThrow(() -> NegocioException.invalido("Código inválido o expirado"));
        if (c.getExpiraEn().isBefore(Instant.now()))
            throw NegocioException.invalido("El código ha expirado. Solicita uno nuevo");
        if (c.getIntentos() >= MAX_INTENTOS)
            throw new NegocioException(429, "Demasiados intentos. Solicita un código nuevo");
        if (!BcryptUtil.matches(r.codigo(), c.getCodigoHash())) {
            c.setIntentos(c.getIntentos() + 1);
            throw NegocioException.invalido("Código incorrecto");
        }
        c.setUsado(true);
        u.setActivo(true);
    }

    @Transactional
    public void reenviarCodigo(String correoCrudo) {
        // Siempre responde igual exista o no el correo (evita enumerar cuentas).
        usuarios.buscarPorCorreo(normalizar(correoCrudo))
                .filter(u -> !u.isActivo() && u.getFechaBaja() == null)
                .ifPresent(u -> {
                    codigos.ultimoPendiente(u.getId())
                            .filter(c -> c.getFechaCreacion().isAfter(Instant.now().minus(ESPERA_REENVIO)))
                            .ifPresent(c -> { throw new NegocioException(429, "Espera un minuto antes de pedir otro código"); });
                    codigos.invalidarPendientes(u.getId());
                    emitirCodigo(u);
                });
    }

    public TokenResponse login(LoginRequest r) {
        var u = usuarios.buscarPorCorreo(normalizar(r.correo()))
                .filter(x -> x.getFechaBaja() == null)
                .filter(x -> BcryptUtil.matches(r.password(), x.getPasswordHash()))
                .orElseThrow(() -> new NegocioException(401, "Credenciales inválidas"));
        if (!u.isActivo()) throw NegocioException.prohibido("Cuenta no activada. Verifica tu correo");
        return tokens.emitir(u);
    }

    private void emitirCodigo(Usuario u) {
        String codigo = String.format("%06d", RANDOM.nextInt(1_000_000));
        var c = new CodigoVerificacion();
        c.setUsuario(u);
        c.setCodigoHash(BcryptUtil.bcryptHash(codigo));
        c.setExpiraEn(Instant.now().plus(VIGENCIA_CODIGO));
        codigos.persist(c);
        eventos.fire(new CodigoGeneradoEvent(u.getCorreo(), u.getNombreCompleto(), codigo));
    }

    private static String normalizar(String correo) { return correo.trim().toLowerCase(); }
}