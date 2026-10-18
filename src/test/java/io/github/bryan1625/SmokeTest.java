package io.github.bryan1625;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

@QuarkusTest
public class SmokeTest {
    @Test
    void healthEstaUp(){
        given().when().get("/q/health").then().statusCode(200).body("status", equalTo("UP"));
    }

    @Test
    void pingResponde(){
        given().when().get("/ping").then().statusCode(200).body("estado", equalTo("ok"));
    }

    @Test
    void openApiDisponible(){
        given().when().get("/q/openapi").then().statusCode(200);
    }
}
