package fr.stefangeorgesco.smartbar.backoffice.categories;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import io.restassured.path.json.JsonPath;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
class CategoriesResourceTest {

    private static final String DRINKS = "{\"name\":\"drinks\",\"description\":\"All drinks\"}";
    private static final String FOOD = "{\"name\":\"food\",\"description\":\"All food\"}";

    private String categoryId;

    // Data is set up through the REST API so that the same tests also run
    // in packaged mode (CategoriesResourceIT), where CDI injection is unavailable.
    @BeforeEach
    void setUp() {
        try {
            categoryId = given()
                    .contentType("application/json")
                    .body(DRINKS)
                    .when().post("/categories")
                    .then()
                    .extract().jsonPath().getString("id");
        } catch (Exception _) {
            categoryId = null;
        }
    }

    @AfterEach
    void tearDown() {
        if (categoryId != null) {
            deleteCategory(categoryId);
        }
    }

    @Test
    @TestSecurity(user = "bob", roles = {"admin"})
    void categoriesCategoryIdDelete() {
        given()
                .when().delete("/categories/" + categoryId)
                .then()
                .statusCode(204);
        given()
                .when().get("/categories/" + categoryId)
                .then()
                .statusCode(404);
    }

    @Test
    @TestSecurity(user = "bob", roles = {"admin"})
    void categoriesCategoryIdDeleteNotFound() {
        given()
                .when().delete("/categories/0")
                .then()
                .statusCode(404);
    }

    @Test
    @TestSecurity(user = "bob", roles = {"admin"})
    void categoriesCategoryIdGet() {
        JsonPath jsonPath = given()
                .when().get("/categories/" + categoryId)
                .then()
                .statusCode(200)
                .extract().jsonPath();
        assertEquals(Long.parseLong(categoryId), jsonPath.getLong("id"));
        assertEquals("drinks", jsonPath.getString("name"));
        assertEquals("All drinks", jsonPath.getString("description"));
    }

    @Test
    @TestSecurity(user = "bob", roles = {"admin"})
    void categoriesCategoryIdGetNotFound() {
        given()
                .when().get("/categories/0")
                .then()
                .statusCode(404);
    }

    @Test
    @TestSecurity(user = "bob", roles = {"admin"})
    void categoriesCategoryIdPut() {
        given()
                .contentType("application/json")
                .body(FOOD)
                .when().put("/categories/" + categoryId)
                .then()
                .statusCode(204);
        JsonPath updatedCategory = getCategory(categoryId);
        assertEquals("food", updatedCategory.getString("name"));
        assertEquals("All food", updatedCategory.getString("description"));
    }

    @Test
    @TestSecurity(user = "bob", roles = {"admin"})
    void categoriesCategoryIdPutReturnsNotFoundForUnknownId() {
        given()
                .contentType("application/json")
                .body(DRINKS)
                .when().put("/categories/0")
                .then()
                .statusCode(404);
    }

    @Test
    @TestSecurity(user = "bob", roles = {"admin"})
    void categoriesPostRejectsDuplicate() {
        given()
                .contentType("application/json")
                .body(DRINKS)
                .when().post("/categories")
                .then()
                .statusCode(409);
    }

    @Test
    @TestSecurity(user = "bob", roles = {"admin"})
    void categoriesGet() {
        JsonPath jsonPath = given()
                .when().get("/categories")
                .then()
                .statusCode(200)
                .extract().jsonPath();
        assertTrue(jsonPath.getList("id", String.class).contains(categoryId));
    }

    @Test
    @TestSecurity(user = "bob", roles = {"admin"})
    void categoriesPost() {
        String createdCategoryId = given()
                .contentType("application/json")
                .body(FOOD)
                .when().post("/categories")
                .then()
                .statusCode(201)
                .extract().jsonPath().getString("id");
        JsonPath createdCategory = getCategory(createdCategoryId);
        assertEquals("food", createdCategory.getString("name"));
        assertEquals("All food", createdCategory.getString("description"));
        deleteCategory(createdCategoryId);
    }

    @Test
    @TestSecurity(user = "alice", roles = {"user"})
    void categoriesGetRequiresAdminRole() {
        given()
                .when().get("/categories")
                .then()
                .statusCode(403);
    }

    @Test
    void categoriesGetRequiresAuthentication() {
        given()
                .when().get("/categories")
                .then()
                .statusCode(401);
    }

    /*
        Utility methods
     */

    private JsonPath getCategory(String categoryId) {
        return given()
                .when().get("/categories/" + categoryId)
                .then()
                .extract().jsonPath();
    }

    private void deleteCategory(String categoryId) {
        given().when().delete("/categories/" + categoryId);
    }
}
