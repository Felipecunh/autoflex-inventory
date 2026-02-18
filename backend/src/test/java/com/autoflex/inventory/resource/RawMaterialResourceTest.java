package com.autoflex.inventory.resource;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class RawMaterialResourceTest {

    @Test
    @Order(1)
    void shouldCreateRawMaterial() {
        given()
                .contentType(ContentType.JSON)
                .body("""
                    {
                        "code": "RM-001",
                        "name": "Wood",
                        "stockQuantity": 500.0000
                    }
                """)
                .when().post("/api/raw-materials")
                .then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("code", equalTo("RM-001"))
                .body("name", equalTo("Wood"))
                .body("stockQuantity", equalTo(500.0000f));
    }

    @Test
    @Order(2)
    void shouldListRawMaterials() {
        given()
                .when().get("/api/raw-materials")
                .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(1));
    }

    @Test
    @Order(3)
    void shouldUpdateRawMaterial() {
        Integer id = given()
                .contentType(ContentType.JSON)
                .body("""
                    {
                        "code": "RM-002",
                        "name": "Steel",
                        "stockQuantity": 100.0000
                    }
                """)
                .when().post("/api/raw-materials")
                .then().statusCode(201)
                .extract().path("id");

        given()
                .contentType(ContentType.JSON)
                .body("""
                    {
                        "code": "RM-002-UPD",
                        "name": "Steel Alloy",
                        "stockQuantity": 250.0000
                    }
                """)
                .when().put("/api/raw-materials/" + id)
                .then()
                .statusCode(200)
                .body("code", equalTo("RM-002-UPD"))
                .body("name", equalTo("Steel Alloy"))
                .body("stockQuantity", equalTo(250.0000f));
    }

    @Test
    @Order(4)
    void shouldDeleteRawMaterial() {
        Integer id = given()
                .contentType(ContentType.JSON)
                .body("""
                    {
                        "code": "RM-DEL",
                        "name": "Temporary Material",
                        "stockQuantity": 10.0000
                    }
                """)
                .when().post("/api/raw-materials")
                .then().statusCode(201)
                .extract().path("id");

        given()
                .when().delete("/api/raw-materials/" + id)
                .then().statusCode(204);

        given()
                .when().get("/api/raw-materials/" + id)
                .then().statusCode(404);
    }

    @Test
    @Order(5)
    void shouldReturn404ForNonExistentRawMaterial() {
        given()
                .when().get("/api/raw-materials/99999")
                .then().statusCode(404);
    }
}
