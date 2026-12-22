package io.github.bryan1625.auth;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Pattern;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

import io.quarkus.mailer.MockMailbox;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

@QuarkusTest
class AuthResourceTest {
    @Inject MockMailbox mailbox;
    @Inject EntityManager em;

    @BeforeEach
    void limpiar() { mailbox.clear(); }

    private static String correoNuevo() { return "est-" + UUID.randomUUID() + "@test.com"; }

    private static Map<String, Object> registro(String correo) {
        String id = String.valueOf(ThreadLocalRandom.current().nextLong(1_000_000_000L, 9_999_999_999L));
        return Map.of("nombreCompleto", "Ana Prueba", "correo", correo,
                      "identificacion", id, "password", "Clave12345");
    }

    private String codigoEnviadoA(String correo) {
        var texto = mailbox.getMailsSentTo(correo).get(0).getText();
        var m = Pattern.compile("(\\d{6})").matcher(texto);
        assertThat(m.find()).isTrue();
        return m.group(1);
    }

    private void post(String ruta, Object body, int status) {
        given().contentType(ContentType.JSON).body(body).post(ruta).then().statusCode(status);
    }

    @Test
    void flujoCompleto_registroVerificacionLoginYPerfil() {
        String correo = correoNuevo();
        post("/auth/registro", registro(correo), 201);

        // Sin activar no puede entrar
        post("/auth/login", Map.of("correo", correo, "password", "Clave12345"), 403);

        post("/auth/verificar", Map.of("correo", correo, "codigo", codigoEnviadoA(correo)), 200);

        String token = given().contentType(ContentType.JSON)
                .body(Map.of("correo", correo, "password", "Clave12345"))
                .post("/auth/login").then().statusCode(200)
                .body("token", notNullValue()).extract().path("token");

        given().auth().oauth2(token).get("/usuarios/me")
                .then().statusCode(200).body("correo", equalTo(correo)).body("rol", equalTo("ESTUDIANTE"));
    }

    @Test
    void codigoExpirado_esRechazado() {
        String correo = correoNuevo();
        post("/auth/registro", registro(correo), 201);
        String codigo = codigoEnviadoA(correo);

        QuarkusTransaction.requiringNew().run(() ->
            em.createNativeQuery("UPDATE codigo_verificacion SET expira_en = now() - interval '1 minute' "
                    + "WHERE usuario_id = (SELECT id FROM usuario WHERE correo = :c)")
              .setParameter("c", correo).executeUpdate());

        given().contentType(ContentType.JSON).body(Map.of("correo", correo, "codigo", codigo))
                .post("/auth/verificar").then().statusCode(400).body("mensaje", containsString("expirado"));
    }

    @Test
    void codigoIncorrecto_esRechazado() {
        String correo = correoNuevo();
        post("/auth/registro", registro(correo), 201);
        post("/auth/verificar", Map.of("correo", correo, "codigo", "000000"), 400);
    }

    @Test
    void correoDuplicado_da409() {
        String correo = correoNuevo();
        post("/auth/registro", registro(correo), 201);
        post("/auth/registro", registro(correo), 409);
    }

    @Test
    void passwordDebil_da400() {
        var body = new HashMap<>(registro(correoNuevo()));
        body.put("password", "corta");
        post("/auth/registro", body, 400);
    }

    @Test
    void loginConPasswordIncorrecto_da401() {
        post("/auth/login", Map.of("correo", "profesor1@javalab.edu", "password", "incorrecta1"), 401);
    }

    @Test
    void profesorPrecargado_puedeIniciarSesion() {
        post("/auth/login", Map.of("correo", "profesor1@javalab.edu", "password", "Profesor123*"), 200);
    }

    @Test
    void endpointProtegido_sinToken_da401() {
        given().get("/usuarios/me").then().statusCode(401);
    }
}