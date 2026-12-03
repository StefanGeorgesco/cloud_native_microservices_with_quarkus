package fr.stefangeorgesco.smartbar.backoffice;

import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

import static io.restassured.RestAssured.given;

public final class AdminRequests {

    private AdminRequests() {
    }

    public static RequestSpecification givenAsAdmin() {
        return givenAs("bob", "adminpw");
    }

    public static RequestSpecification givenAsUser() {
        return givenAs("alice", "pw");
    }

    private static RequestSpecification givenAs(String username, String password) {
        String credential = given()
                .redirects().follow(false)
                .contentType(ContentType.URLENC)
                .formParam("j_username", username)
                .formParam("j_password", password)
                .post("/j_security_check")
                .then()
                .statusCode(200)
                .cookie("quarkus-credential", org.hamcrest.Matchers.notNullValue())
                .extract().cookie("quarkus-credential");

        return given().cookie("quarkus-credential", credential);
    }
}
