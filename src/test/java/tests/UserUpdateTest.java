package tests;

import client.UserClient;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import model.User;
import model.UserCredentials;
import model.UserUpdateRequest;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import utils.UserGenerator;

import java.util.UUID;

import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.notNullValue;

public class UserUpdateTest {

    private final UserClient userClient = new UserClient();
    private User user;
    private String accessToken;

    @Before
    public void setUp() {
        user = UserGenerator.getRandomUser();

        Response createResponse = userClient.createUser(user);
        accessToken = createResponse.path("accessToken");
    }

    @After
    public void tearDown() {
        if (accessToken != null) {
            userClient.deleteUser(accessToken);
        }
    }

    @Test
    @DisplayName("Изменение email пользователя с авторизацией")
    @Description("Проверяем, что авторизованный пользователь может изменить email")
    public void updateUserEmailWithAuthorizationReturnsSuccess() {
        String newEmail = "updated-" + UUID.randomUUID() + "@yandex.ru";
        UserUpdateRequest request = UserUpdateRequest.withEmail(newEmail);

        Response response = userClient.updateUser(accessToken, request);

        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("user.email", equalTo(newEmail.toLowerCase()))
                .body("user.name", equalTo(user.getName()));
    }

    @Test
    @DisplayName("Изменение name пользователя с авторизацией")
    @Description("Проверяем, что авторизованный пользователь может изменить name")
    public void updateUserNameWithAuthorizationReturnsSuccess() {
        String newName = "Updated User " + UUID.randomUUID();
        UserUpdateRequest request = UserUpdateRequest.withName(newName);

        Response response = userClient.updateUser(accessToken, request);

        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("user.email", equalTo(user.getEmail().toLowerCase()))
                .body("user.name", equalTo(newName));
    }

    @Test
    @DisplayName("Изменение password пользователя с авторизацией")
    @Description("Проверяем, что авторизованный пользователь может изменить password")
    public void updateUserPasswordWithAuthorizationReturnsSuccess() {
        String newPassword = "updated-password-" + UUID.randomUUID();
        UserUpdateRequest request = UserUpdateRequest.withPassword(newPassword);

        Response updateResponse = userClient.updateUser(accessToken, request);

        updateResponse.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("user.email", equalTo(user.getEmail().toLowerCase()))
                .body("user.name", equalTo(user.getName()));

        Response loginResponse = userClient.loginUser(new UserCredentials(user.getEmail(), newPassword));
        accessToken = loginResponse.path("accessToken");

        loginResponse.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("accessToken", notNullValue())
                .body("refreshToken", notNullValue());
    }

    @Test
    @DisplayName("Изменение email пользователя без авторизации")
    @Description("Проверяем, что неавторизованный пользователь не может изменить email")
    public void updateUserEmailWithoutAuthorizationReturnsError() {
        String newEmail = "updated-" + UUID.randomUUID() + "@yandex.ru";
        UserUpdateRequest request = UserUpdateRequest.withEmail(newEmail);

        Response response = userClient.updateUserWithoutAuthorization(request);

        response.then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("You should be authorised"));
    }

    @Test
    @DisplayName("Изменение name пользователя без авторизации")
    @Description("Проверяем, что неавторизованный пользователь не может изменить name")
    public void updateUserNameWithoutAuthorizationReturnsError() {
        String newName = "Updated User " + UUID.randomUUID();
        UserUpdateRequest request = UserUpdateRequest.withName(newName);

        Response response = userClient.updateUserWithoutAuthorization(request);

        response.then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("You should be authorised"));
    }

    @Test
    @DisplayName("Изменение password пользователя без авторизации")
    @Description("Проверяем, что неавторизованный пользователь не может изменить password")
    public void updateUserPasswordWithoutAuthorizationReturnsError() {
        String newPassword = "updated-password-" + UUID.randomUUID();
        UserUpdateRequest request = UserUpdateRequest.withPassword(newPassword);

        Response response = userClient.updateUserWithoutAuthorization(request);

        response.then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("You should be authorised"));
    }
}