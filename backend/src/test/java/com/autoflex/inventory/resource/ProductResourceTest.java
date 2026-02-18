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
class ProductResourceTest {

    @Test
    @Order(1)
    void shouldCreateProduct() {
        given()
                .contentType(ContentType.JSON)
                .body("""
                    {
                        "code": "PROD-001",
                        "name": "Table",
                        "value": 250.00
                    }
                """)
                .when().post("/api/products")
                .then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("code", equalTo("PROD-001"))
                .body("name", equalTo("Table"))
                .body("value", equalTo(250.00f));
    }

    @Test
    @Order(2)
    void shouldListProducts() {
        given()
                .when().get("/api/products")
                .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(1));
    }

    @Test
    @Order(3)
    void shouldGetProductById() {
        Integer id = given()
                .contentType(ContentType.JSON)
                .body("""
                    {
                        "code": "PROD-002",
                        "name": "Chair",
                        "value": 120.50
                    }
                """)
                .when().post("/api/products")
                .then().statusCode(201)
                .extract().path("id");

        given()
                .when().get("/api/products/" + id)
                .then()
                .statusCode(200)
                .body("code", equalTo("PROD-002"))
                .body("name", equalTo("Chair"))
                .body("value", equalTo(120.50f));
    }

    @Test
    @Order(4)
    void shouldUpdateProduct() {
        Integer id = given()
                .contentType(ContentType.JSON)
                .body("""
                    {
                        "code": "PROD-003",
                        "name": "Old Name",
                        "value": 100.00
                    }
                """)
                .when().post("/api/products")
                .then().statusCode(201)
                .extract().path("id");

        given()
                .contentType(ContentType.JSON)
                .body("""
                    {
                        "code": "PROD-003-UPD",
                        "name": "Updated Name",
                        "value": 199.99
                    }
                """)
                .when().put("/api/products/" + id)
                .then()
                .statusCode(200)
                .body("code", equalTo("PROD-003-UPD"))
                .body("name", equalTo("Updated Name"))
                .body("value", equalTo(199.99f));
    }

    @Test
    @Order(5)
    void shouldDeleteProduct() {
        Integer id = given()
                .contentType(ContentType.JSON)
                .body("""
                    {
                        "code": "PROD-DEL",
                        "name": "To Delete",
                        "value": 50.00
                    }
                """)
                .when().post("/api/products")
                .then().statusCode(201)
                .extract().path("id");

        given()
                .when().delete("/api/products/" + id)
                .then().statusCode(204);

        given()
                .when().get("/api/products/" + id)
                .then().statusCode(404);
    }

    @Test
    @Order(6)
    void shouldReturn404ForNonExistentProduct() {
        given()
                .when().get("/api/products/99999")
                .then().statusCode(404);
    }

    @Test
    @Order(7)
    void shouldReturn400ForInvalidProduct() {
        given()
                .contentType(ContentType.JSON)
                .body("""
                    {
                        "code": "",
                        "name": "",
                        "value": -10
                    }
                """)
                .when().post("/api/products")
                .then()
                .statusCode(400);
    }
}
