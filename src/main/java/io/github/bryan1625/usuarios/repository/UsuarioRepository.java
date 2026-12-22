package io.github.bryan1625.usuarios.repository;

import io.github.bryan1625.usuarios.entity.Usuario;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class UsuarioRepository implements PanacheRepositoryBase<Usuario, UUID> {
    public Optional<Usuario> buscarPorCorreo(String correo) {
        return find("correo", correo).firstResultOptional();
    }
    public boolean existeCorreo(String correo) { return count("correo", correo) > 0; }
    public boolean existeIdentificacion(String id) { return count("identificacion", id) > 0; }
}
