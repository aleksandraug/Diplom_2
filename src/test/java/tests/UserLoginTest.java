package tests;

import client.UserClient;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import model.User;
import model.UserCredentials;
import org.junit.After;
import org.junit.Test;
import utils.UserGenerator;

import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.notNullValue;

public class UserLoginTest {

    private final UserClient userClient = new UserClient();
    private String accessToken;

    @After
    public void tearDown() {
        if (accessToken != null) {
            userClient.deleteUser(accessToken);
        }
    }

    @Test
    @DisplayName("Логин существующего пользователя")
    @Description("Проверяем, что зарегистрированный пользователь может успешно авторизоваться")
    public void loginExistingUserReturnsSuccess() {
        User user = UserGenerator.getRandomUser();

        Response createResponse = userClient.createUser(user);
        accessToken = createResponse.path("accessToken");

        Response loginResponse = userClient.loginUser(UserCredentials.fromUser(user));

        loginResponse.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("accessToken", notNullValue())
                .body("refreshToken", notNullValue())
                .body("user.email", equalTo(user.getEmail().toLowerCase()))
                .body("user.name", equalTo(user.getName()));
    }

    @Test
    @DisplayName("Логин с неверным логином и паролем")
    @Description("Проверяем, что пользователь не может авторизоваться с невалидными email и password")
    public void loginWithIncorrectCredentialsReturnsError() {
        UserCredentials incorrectCredentials = new UserCredentials(
                "incorrect-user@yandex.ru",
                "incorrect-password"
        );

        Response loginResponse = userClient.loginUser(incorrectCredentials);

        loginResponse.then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("email or password are incorrect"));
    }
}