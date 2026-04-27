package tests;

import client.UserClient;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import model.User;
import org.junit.After;
import org.junit.Test;
import utils.UserGenerator;

import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.notNullValue;

public class UserCreateTest {

    private final UserClient userClient = new UserClient();
    private String accessToken;

    @After
    public void tearDown() {
        if (accessToken != null) {
            userClient.deleteUser(accessToken);
        }
    }

    @Test
    @DisplayName("Создание уникального пользователя")
    @Description("Проверяем, что можно создать нового пользователя с уникальными email, password и name")
    public void createUniqueUserReturnsSuccess() {
        User user = UserGenerator.getRandomUser();

        Response response = userClient.createUser(user);
        accessToken = response.path("accessToken");

        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("user.email", equalTo(user.getEmail().toLowerCase()))
                .body("user.name", equalTo(user.getName()))
                .body("accessToken", notNullValue())
                .body("refreshToken", notNullValue());
    }

    @Test
    @DisplayName("Создание пользователя, который уже зарегистрирован")
    @Description("Проверяем, что нельзя повторно создать пользователя с теми же данными")
    public void createExistingUserReturnsError() {
        User user = UserGenerator.getRandomUser();

        Response createResponse = userClient.createUser(user);
        accessToken = createResponse.path("accessToken");

        Response duplicateResponse = userClient.createUser(user);

        duplicateResponse.then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("User already exists"));
    }

    @Test
    @DisplayName("Создание пользователя без email")
    @Description("Проверяем, что нельзя создать пользователя без обязательного поля email")
    public void createUserWithoutEmailReturnsError() {
        User user = UserGenerator.getRandomUser();
        User userWithoutEmail = new User(null, user.getPassword(), user.getName());

        Response response = userClient.createUser(userWithoutEmail);

        response.then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }

    @Test
    @DisplayName("Создание пользователя без password")
    @Description("Проверяем, что нельзя создать пользователя без обязательного поля password")
    public void createUserWithoutPasswordReturnsError() {
        User user = UserGenerator.getRandomUser();
        User userWithoutPassword = new User(user.getEmail(), null, user.getName());

        Response response = userClient.createUser(userWithoutPassword);

        response.then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }

    @Test
    @DisplayName("Создание пользователя без name")
    @Description("Проверяем, что нельзя создать пользователя без обязательного поля name")
    public void createUserWithoutNameReturnsError() {
        User user = UserGenerator.getRandomUser();
        User userWithoutName = new User(user.getEmail(), user.getPassword(), null);

        Response response = userClient.createUser(userWithoutName);

        response.then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }
}