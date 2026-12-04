package fr.stefangeorgesco.smartbar.backoffice.tables;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import io.restassured.path.json.JsonPath;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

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
        try {
            tableId = given()
                    .contentType("application/json")
                    .body(CHILE)
                    .when().post("/tables")
                    .then()
                    .extract().jsonPath().getString("id");
        } catch (Exception _) {
            tableId = null;
        }

    }

    @AfterEach
    void tearDown() {
        if (tableId != null) {
            deleteTable(tableId);
        }
    }

    @Test
    @TestSecurity(user = "bob", roles = {"admin"})
    void tablesTableIdDelete() {
        given()
                .when().delete("/tables/" + tableId)
                .then()
                .statusCode(204);
        given()
                .when().get("/tables/" + tableId)
                .then()
                .statusCode(404);
    }

    @Test
    @TestSecurity(user = "bob", roles = {"admin"})
    void tablesTableIdDeleteNotFound() {
        given()
                .when().delete("/tables/0")
                .then()
                .statusCode(404);
    }

    @Test
    @TestSecurity(user = "bob", roles = {"admin"})
    void tablesTableIdGet() {
        JsonPath jsonPath = given()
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
    @TestSecurity(user = "bob", roles = {"admin"})
    void tablesTableIdGetNotFound() {
        given()
                .when().get("/tables/0")
                .then()
                .statusCode(404);
    }

    @Test
    @TestSecurity(user = "bob", roles = {"admin"})
    void tablesTableIdPut() {
        given()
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
    @TestSecurity(user = "bob", roles = {"admin"})
    void tablesTableIdPutRejectsDuplicateOnInsert() {
        given()
                .contentType("application/json")
                .body(CHILE)
                .when().put("/tables/0")
                .then()
                .statusCode(409);
    }

    @Test
    @TestSecurity(user = "bob", roles = {"admin"})
    void tablesGet() {
        JsonPath jsonPath = given()
                .when().get("/tables")
                .then()
                .statusCode(200)
                .extract().jsonPath();
        assertTrue(jsonPath.getList("id", String.class).contains(tableId));
    }

    @Test
    @TestSecurity(user = "bob", roles = {"admin"})
    void tablesPost() {
        String createdTableId = given()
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
    @TestSecurity(user = "alice", roles = {"user"})
    void tablesGetRequiresAdminRole() {
        given()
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

    /*
        Utility methods
     */

    private JsonPath getTable(String tableId) {
        return given()
                .when().get("/tables/" + tableId)
                .then()
                .statusCode(200)
                .extract().jsonPath();
    }

    private void deleteTable(String tableId) {
        given().when().delete("/tables/" + tableId);
    }
}
