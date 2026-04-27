package client;

import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.specification.RequestSpecification;

import static io.restassured.RestAssured.given;

public class ApiClient {

    protected static final String BASE_URI = "https://stellarburgers.education-services.ru";

    protected RequestSpecification getBaseSpec() {
        return given()
                .filter(new AllureRestAssured())
                .baseUri(BASE_URI)
                .header("Content-Type", "application/json");
    }
}