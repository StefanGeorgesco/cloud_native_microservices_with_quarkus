package fr.stefangeorgesco.smartbar.backoffice;

import io.restassured.specification.RequestSpecification;

import static io.restassured.RestAssured.given;

public final class AdminRequests {

    private AdminRequests() {
    }

    public static RequestSpecification givenAsAdmin() {
        return given().auth().preemptive().basic("bob", "adminpw");
    }
}
