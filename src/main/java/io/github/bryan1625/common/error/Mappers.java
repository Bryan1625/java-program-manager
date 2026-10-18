package io.github.bryan1625.common.error;

import java.util.List;

import org.jboss.logging.Logger;

import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

public class Mappers {
    @Provider 
    public static class NegocioMapper implements ExceptionMapper<NegocioException>{
        @Override
        public Response toResponse(NegocioException e){
            var body = ApiError.of(e.getStatus(), "NEGOCIO", e.getMessage(), List.of());
            return Response.status(e.getStatus()).entity(body).build();
        }
    }

    @Provider
    public static class ValidacionMapper implements ExceptionMapper<ConstraintViolationException>{
        @Override
        public Response toResponse(ConstraintViolationException e){
            var detalles = e.getConstraintViolations().stream()
            .map(v -> v.getPropertyPath() + ": " + v.getMessage()).toList();
            var body = ApiError.of(400, "VALIDACION", "Datos invalidos", detalles);
            return Response.status(400).entity(body).build();
        }
    }

    @Provider
    public static class GenericoMapper implements ExceptionMapper<Throwable>{
        private final Logger LOG = Logger.getLogger(GenericoMapper.class);
        @Override 
        public Response toResponse(Throwable e){
            if(e instanceof jakarta.ws.rs.WebApplicationException wae){
            return wae.getResponse();
            }
            LOG.error("Error no controlado", e);
            var body = ApiError.of(500, "INTERNO", "Error interno del servidor", List.of());
            return Response.status(500).entity(body).build();
        }
    }
}
