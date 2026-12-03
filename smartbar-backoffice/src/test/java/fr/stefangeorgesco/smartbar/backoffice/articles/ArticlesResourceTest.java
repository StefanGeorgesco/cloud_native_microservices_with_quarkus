package fr.stefangeorgesco.smartbar.backoffice.articles;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static fr.stefangeorgesco.smartbar.backoffice.AdminRequests.givenAsAdmin;
import static fr.stefangeorgesco.smartbar.backoffice.AdminRequests.givenAsUser;
import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
class ArticlesResourceTest {

    private static final String CHARDONNAY =
            "{\"name\":\"Chardonnay\",\"price\":5.5,\"description\":\"White wine\",\"pictureBase64\":\"Y2hhcmRvbm5heQ==\",\"category\":{\"id\":%s}}";

    private static final String MERLOT =
            "{\"name\":\"Merlot\",\"price\":6.5,\"description\":\"Red wine\",\"pictureBase64\":\"bWVybG90\",\"category\":{\"id\":%s}}";

    private String articleId;
    private String categoryId;

    // Data is set up through the REST API so that the same tests also run
    // in packaged mode (ArticlesResourceIT), where CDI injection is unavailable.
    @BeforeEach
    void setUp() {
        categoryId = createCategory("drinks");
        articleId = givenAsAdmin()
                .contentType("application/json")
                .body(CHARDONNAY.formatted(categoryId))
                .when().post("/articles")
                .then()
                .statusCode(201)
                .extract().jsonPath().getString("id");
    }

    @AfterEach
    void tearDown() {
        deleteArticle(articleId);
        deleteCategory(categoryId);
    }

    @Test
    void articlesArticleIdDelete() {
        deleteArticle(articleId)
                .then()
                .statusCode(204);
        givenAsAdmin()
                .when().get("/articles/" + articleId)
                .then()
                .statusCode(404);
    }

    @Test
    void articlesArticleIdDeleteNotFound() {
        givenAsAdmin()
                .when().delete("/articles/0")
                .then()
                .statusCode(404);
    }

    @Test
    void articlesArticleIdGet() {
        JsonPath jsonPath = givenAsAdmin()
                .when().get("/articles/" + articleId)
                .then()
                .statusCode(200)
                .extract().jsonPath();
        assertEquals(Long.parseLong(articleId), jsonPath.getLong("id"));
        assertEquals("Chardonnay", jsonPath.getString("name"));
        assertEquals(5.5, jsonPath.getDouble("price"));
        assertEquals("White wine", jsonPath.getString("description"));
        assertEquals("Y2hhcmRvbm5heQ==", jsonPath.getString("pictureBase64"));
    }

    @Test
    void articlesArticleIdGetNotFound() {
        givenAsAdmin()
                .when().get("/articles/0")
                .then()
                .statusCode(404);
    }

    @Test
    void articlesArticleIdPut() {
        givenAsAdmin()
                .contentType("application/json")
                .body(MERLOT.formatted(categoryId))
                .when().put("/articles/" + articleId)
                .then()
                .statusCode(204);
        JsonPath updatedArticle = getArticle(articleId);
        assertEquals("Merlot", updatedArticle.getString("name"));
        assertEquals(6.5, updatedArticle.getDouble("price"));
        assertEquals("Red wine", updatedArticle.getString("description"));
        assertEquals("bWVybG90", updatedArticle.getString("pictureBase64"));
        assertEquals(categoryId, updatedArticle.getString("category.id"));
    }

    @Test
    void articlesArticleIdPutRejectsNegativePrice() {
        givenAsAdmin()
                .contentType("application/json")
                .body(MERLOT.formatted(categoryId).replace("6.5", "-6.5"))
                .when().put("/articles/" + articleId)
                .then()
                .statusCode(400);
        assertEquals(5.5, getArticle(articleId).getDouble("price"));
    }

    @Test
    void articlesArticleIdPutRejectsDuplicateOnInsert() {
        givenAsAdmin()
                .contentType("application/json")
                .body(CHARDONNAY.formatted(categoryId))
                .when().put("/articles/0")
                .then()
                .statusCode(409);
    }

    @Test
    void articlesGet() {
        JsonPath jsonPath = givenAsAdmin()
                .accept("application/hal+json")
                .when().get("/articles")
                .then()
                .statusCode(200)
                .extract().jsonPath();
        assertTrue(jsonPath.getList("_embedded.articles.id", String.class).contains(articleId));
    }

    @Test
    void articlesPost() {
        String createdCategoryId = createCategory("other");
        String createdArticleId = givenAsAdmin()
                .contentType("application/json")
                .body(CHARDONNAY.formatted(createdCategoryId))
                .when().post("/articles")
                .then()
                .statusCode(201)
                .extract().jsonPath().getString("id");
        JsonPath createdArticle = getArticle(createdArticleId);
        assertEquals("Chardonnay", createdArticle.getString("name"));
        assertEquals(5.5, createdArticle.getDouble("price"));
        assertEquals("White wine", createdArticle.getString("description"));
        assertEquals("Y2hhcmRvbm5heQ==", createdArticle.getString("pictureBase64"));
        assertEquals(createdCategoryId, createdArticle.getString("category.id"));
        deleteArticle(createdArticleId);
        deleteCategory(createdCategoryId);
    }

    @Test
    void articlesByCategoryIdGet() {
        String secondArticleId = givenAsAdmin()
                .contentType("application/json")
                .body(MERLOT.formatted(categoryId))
                .when().post("/articles")
                .then()
                .statusCode(201)
                .extract().jsonPath().getString("id");
        try {
            JsonPath jsonPath = givenAsAdmin()
                    .accept("application/hal+json")
                    .when().get("/articles?namedQuery=Article.byCategory&id=" + categoryId)
                    .then()
                    .statusCode(200)
                    .extract().jsonPath();
            assertEquals(List.of("Merlot", "Chardonnay"), jsonPath.getList("_embedded.articles.name"));
        } finally {
            deleteArticle(secondArticleId);
        }
    }

    @Test
    void getByNameContaining() {
        String secondArticleId = givenAsAdmin()
                .contentType("application/json")
                .body(MERLOT.formatted(categoryId))
                .when().post("/articles")
                .then()
                .statusCode(201)
                .extract().jsonPath().getString("id");
        try {
            JsonPath jsonPath = givenAsAdmin()
                    .accept("application/hal+json")
                    .when().get("/articles/name?s=er")
                    .then()
                    .statusCode(200)
                    .extract().jsonPath();
            assertEquals(List.of("Merlot", "Water"), jsonPath.getList("_embedded.items.name"));
        } finally {
            deleteArticle(secondArticleId);
        }
    }

    @Test
    void articlesGetRequiresAdminRole() {
        givenAsUser()
                .when().get("/articles")
                .then()
                .statusCode(403);
    }

    @Test
    void articlesGetRequiresAuthentication() {
        given()
                .when().get("/articles")
                .then()
                .statusCode(401);
    }

    private String createCategory(String name) {
        return givenAsAdmin()
                .contentType("application/json")
                .body("{\"name\":\"%s\",\"description\":\"%s\"}".formatted(name, name))
                .when().post("/categories")
                .then()
                .statusCode(201)
                .extract().jsonPath().getString("id");
    }

    private void deleteCategory(String categoryId) {
        givenAsAdmin().when().delete("/categories/" + categoryId);
    }

    private JsonPath getArticle(String articleId) {
        return givenAsAdmin()
                .when().get("/articles/" + articleId)
                .then()
                .statusCode(200)
                .extract().jsonPath();
    }

    private Response deleteArticle(String articleId) {
        return givenAsAdmin().when().delete("/articles/" + articleId);
    }
}
