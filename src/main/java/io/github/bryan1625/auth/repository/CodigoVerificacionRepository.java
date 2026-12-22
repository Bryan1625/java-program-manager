package io.github.bryan1625.auth.repository;

import io.github.bryan1625.auth.entity.CodigoVerificacion;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class CodigoVerificacionRepository implements PanacheRepositoryBase<CodigoVerificacion, UUID> {
    public Optional<CodigoVerificacion> ultimoPendiente(UUID usuarioId) {
        return find("usuario.id = ?1 and usado = false order by fechaCreacion desc", usuarioId)
                .firstResultOptional();
    }
    public void invalidarPendientes(UUID usuarioId) {
        update("usado = true where usuario.id = ?1 and usado = false", usuarioId);
    }
}