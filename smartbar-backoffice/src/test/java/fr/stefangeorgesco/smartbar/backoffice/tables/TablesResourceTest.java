package fr.stefangeorgesco.smartbar.backoffice.tables;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.path.json.JsonPath;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static fr.stefangeorgesco.smartbar.backoffice.AdminRequests.givenAsAdmin;
import static fr.stefangeorgesco.smartbar.backoffice.AdminRequests.givenAsUser;
import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
class TablesResourceTest {

    private static final String CHILE = "{\"name\":\"Chile\",\"seatCount\":4,\"active\":true}";
    private static final String PERU = "{\"name\":\"Peru\",\"seatCount\":6,\"active\":false}";

    private String tableId;

    // Data is set up through the REST API so that the same tests also run
    // in packaged mode (TablesResourceIT), where CDI injection is unavailable.
    @BeforeEach
    void setUp() {
        tableId = givenAsAdmin()
                .contentType("application/json")
                .body(CHILE)
                .when().post("/tables")
                .then()
                .statusCode(201)
                .extract().jsonPath().getString("id");
    }

    @AfterEach
    void tearDown() {
        deleteTable(tableId);
    }

    @Test
    void tablesTableIdDelete() {
        givenAsAdmin()
                .when().delete("/tables/" + tableId)
                .then()
                .statusCode(204);
        givenAsAdmin()
                .when().get("/tables/" + tableId)
                .then()
                .statusCode(404);
    }

    @Test
    void tablesTableIdDeleteNotFound() {
        givenAsAdmin()
                .when().delete("/tables/0")
                .then()
                .statusCode(404);
    }

    @Test
    void tablesTableIdGet() {
        JsonPath jsonPath = givenAsAdmin()
                .when().get("/tables/" + tableId)
                .then()
                .statusCode(200)
                .extract().jsonPath();
        assertEquals(Long.parseLong(tableId), jsonPath.getLong("id"));
        assertEquals("Chile", jsonPath.getString("name"));
        assertEquals(4, jsonPath.getInt("seatCount"));
        assertTrue(jsonPath.getBoolean("active"));
    }

    @Test
    void tablesTableIdGetNotFound() {
        givenAsAdmin()
                .when().get("/tables/0")
                .then()
                .statusCode(404);
    }

    @Test
    void tablesTableIdPut() {
        givenAsAdmin()
                .contentType("application/json")
                .body(PERU)
                .when().put("/tables/" + tableId)
                .then()
                .statusCode(204);
        JsonPath updatedTable = getTable(tableId);
        assertEquals("Peru", updatedTable.getString("name"));
        assertEquals(6, updatedTable.getInt("seatCount"));
        assertFalse(updatedTable.getBoolean("active"));
    }

    @Test
    void tablesTableIdPutRejectsDuplicateOnInsert() {
        givenAsAdmin()
                .contentType("application/json")
                .body(CHILE)
                .when().put("/tables/0")
                .then()
                .statusCode(409);
    }

    @Test
    void tablesGet() {
        JsonPath jsonPath = givenAsAdmin()
                .when().get("/tables")
                .then()
                .statusCode(200)
                .extract().jsonPath();
        assertTrue(jsonPath.getList("id", String.class).contains(tableId));
    }

    @Test
    void tablesPost() {
        String createdTableId = givenAsAdmin()
                .contentType("application/json")
                .body(PERU)
                .when().post("/tables")
                .then()
                .statusCode(201)
                .extract().jsonPath().getString("id");
        JsonPath createdTable = getTable(createdTableId);
        assertEquals("Peru", createdTable.getString("name"));
        assertEquals(6, createdTable.getInt("seatCount"));
        assertFalse(createdTable.getBoolean("active"));
        deleteTable(createdTableId);
    }

    @Test
    void tablesGetRequiresAdminRole() {
        givenAsUser()
                .when().get("/tables")
                .then()
                .statusCode(403);
    }

    @Test
    void tablesGetRequiresAuthentication() {
        given()
                .when().get("/tables")
                .then()
                .statusCode(401);
    }

    private JsonPath getTable(String tableId) {
        return givenAsAdmin()
                .when().get("/tables/" + tableId)
                .then()
                .statusCode(200)
                .extract().jsonPath();
    }

    private void deleteTable(String tableId) {
        givenAsAdmin().when().delete("/tables/" + tableId);
    }
}
