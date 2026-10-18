package io.github.bryan1625.common;

import java.util.Map;

import jakarta.annotation.security.PermitAll;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path ("/ping")
@Produces (MediaType.APPLICATION_JSON)
public class PingResource {
    @GET @PermitAll
    public Map<String, String> ping(){ return Map.of("estado", "ok");}
}
