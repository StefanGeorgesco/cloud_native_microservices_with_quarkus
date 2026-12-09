package fr.stefangeorgesco.smartbar.backoffice.menu;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import io.restassured.path.json.JsonPath;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
class MenuResourceTest {

    private static final String CHARDONNAY =
            "{\"name\":\"Chardonnay\",\"price\":5.5,\"description\":\"White wine\",\"pictureBase64\":\"Y2hhcmRvbm5heQ==\",\"category\":{\"id\":%s}}";

    private static final String MERLOT =
            "{\"name\":\"Merlot\",\"price\":6.5,\"description\":\"Red wine\",\"pictureBase64\":\"bWVybG90\",\"category\":{\"id\":%s}}";

    private String articleId;
    private String categoryId;

    // Data is set up through the REST API so that the same tests also run
    // in packaged mode (MenuResourceIT), where CDI injection is unavailable.
    @BeforeEach
    void setUp() {
        try {
            categoryId = createCategory("wines");
            articleId = createArticle(CHARDONNAY.formatted(categoryId));
        } catch (Exception _) {
            articleId = null;
            categoryId = null;
        }
    }

    @AfterEach
    void tearDown() {
        if (articleId != null) {
            deleteArticle(articleId);
        }
        if (categoryId != null) {
            deleteCategory(categoryId);
        }
    }

    @Test
    @TestSecurity(user = "bob", roles = {"admin"})
    void menuGet() {
        JsonPath jsonPath = getMenu();
        assertTrue(jsonPath.getList("categories.id", String.class).contains(categoryId));
        String category = categoryPath(categoryId);
        assertEquals("wines", jsonPath.getString(category + ".name"));
        assertEquals("wines", jsonPath.getString(category + ".description"));
        assertEquals(List.of(articleId), jsonPath.getList(category + ".articles.id", String.class));
        assertEquals("Chardonnay", jsonPath.getString(category + ".articles[0].name"));
        assertEquals(5.5, jsonPath.getDouble(category + ".articles[0].price"));
        assertEquals("White wine", jsonPath.getString(category + ".articles[0].description"));
        assertEquals("Y2hhcmRvbm5heQ==", jsonPath.getString(category + ".articles[0].picture"));
    }

    @Test
    @TestSecurity(user = "bob", roles = {"admin"})
    void menuGetGroupsArticlesByCategory() {
        String secondArticleId = createArticle(MERLOT.formatted(categoryId));
        String otherCategoryId = createCategory("other");
        try {
            JsonPath jsonPath = getMenu();
            assertEquals(List.of("Chardonnay", "Merlot"),
                    jsonPath.getList(categoryPath(categoryId) + ".articles.name", String.class).stream()
                            .sorted().toList());
            assertEquals(List.of(), jsonPath.getList(categoryPath(otherCategoryId) + ".articles"));
        } finally {
            deleteArticle(secondArticleId);
            deleteCategory(otherCategoryId);
        }
    }

    @Test
    @TestSecurity(user = "bob", roles = {"admin"})
    void menuGetContainsImportedData() {
        JsonPath jsonPath = getMenu();
        assertTrue(jsonPath.getList("categories.name", String.class)
                .containsAll(List.of("Coffee", "Food", "Soft drinks")));
        assertEquals(List.of("Espresso", "Iced coffee", "Latte"),
                jsonPath.getList(categoryPath("1000") + ".articles.name", String.class).stream()
                        .sorted().toList());
    }

    @Test
    void menuGetDoesNotRequireAuthentication() {
        given()
                .when().get("/menu")
                .then()
                .statusCode(200);
    }

    /*
        Utility methods
     */

    private JsonPath getMenu() {
        return given()
                .when().get("/menu")
                .then()
                .statusCode(200)
                .extract().jsonPath();
    }

    private String categoryPath(String categoryId) {
        return "categories.find { it.id.toString() == '%s' }".formatted(categoryId);
    }

    private String createCategory(String name) {
        return given()
                .contentType("application/json")
                .body("{\"name\":\"%s\",\"description\":\"%s\"}".formatted(name, name))
                .when().post("/categories")
                .then()
                .extract().jsonPath().getString("id");
    }

    private void deleteCategory(String categoryId) {
        given().when().delete("/categories/" + categoryId);
    }

    private String createArticle(String article) {
        return given()
                .contentType("application/json")
                .body(article)
                .when().post("/articles")
                .then()
                .statusCode(201)
                .extract().jsonPath().getString("id");
    }

    private void deleteArticle(String articleId) {
        given().when().delete("/articles/" + articleId);
    }
}
