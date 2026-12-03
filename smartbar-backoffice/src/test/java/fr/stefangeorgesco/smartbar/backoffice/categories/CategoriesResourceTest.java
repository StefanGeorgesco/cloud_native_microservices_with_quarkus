package fr.stefangeorgesco.smartbar.backoffice.categories;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.path.json.JsonPath;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static fr.stefangeorgesco.smartbar.backoffice.AdminRequests.givenAsAdmin;
import static fr.stefangeorgesco.smartbar.backoffice.AdminRequests.givenAsUser;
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
        categoryId = givenAsAdmin()
                .contentType("application/json")
                .body(DRINKS)
                .when().post("/categories")
                .then()
                .statusCode(201)
                .extract().jsonPath().getString("id");
    }

    @AfterEach
    void tearDown() {
        deleteCategory(categoryId);
    }

    @Test
    void categoriesCategoryIdDelete() {
        givenAsAdmin()
                .when().delete("/categories/" + categoryId)
                .then()
                .statusCode(204);
        givenAsAdmin()
                .when().get("/categories/" + categoryId)
                .then()
                .statusCode(404);
    }

    @Test
    void categoriesCategoryIdDeleteNotFound() {
        givenAsAdmin()
                .when().delete("/categories/0")
                .then()
                .statusCode(404);
    }

    @Test
    void categoriesCategoryIdGet() {
        JsonPath jsonPath = givenAsAdmin()
                .when().get("/categories/" + categoryId)
                .then()
                .statusCode(200)
                .extract().jsonPath();
        assertEquals(Long.parseLong(categoryId), jsonPath.getLong("id"));
        assertEquals("drinks", jsonPath.getString("name"));
        assertEquals("All drinks", jsonPath.getString("description"));
    }

    @Test
    void categoriesCategoryIdGetNotFound() {
        givenAsAdmin()
                .when().get("/categories/0")
                .then()
                .statusCode(404);
    }

    @Test
    void categoriesCategoryIdPut() {
        givenAsAdmin()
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
    void categoriesCategoryIdPutRejectsDuplicateOnInsert() {
        givenAsAdmin()
                .contentType("application/json")
                .body(DRINKS)
                .when().put("/categories/0")
                .then()
                .statusCode(409);
    }

    @Test
    void categoriesGet() {
        JsonPath jsonPath = givenAsAdmin()
                .when().get("/categories")
                .then()
                .statusCode(200)
                .extract().jsonPath();
        assertTrue(jsonPath.getList("id", String.class).contains(categoryId));
    }

    @Test
    void categoriesPost() {
        String createdCategoryId = givenAsAdmin()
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
    void categoriesGetRequiresAdminRole() {
        givenAsUser()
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

    private JsonPath getCategory(String categoryId) {
        return givenAsAdmin()
                .when().get("/categories/" + categoryId)
                .then()
                .statusCode(200)
                .extract().jsonPath();
    }

    private void deleteCategory(String categoryId) {
        givenAsAdmin().when().delete("/categories/" + categoryId);
    }
}
