package client;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import model.User;
import model.UserCredentials;
import model.UserUpdateRequest;

public class UserClient extends ApiClient {

    private static final String REGISTER_USER = "/api/auth/register";
    private static final String LOGIN_USER = "/api/auth/login";
    private static final String USER = "/api/auth/user";

    @Step("Создать пользователя")
    public Response createUser(User user) {
        return getBaseSpec()
                .body(user)
                .when()
                .post(REGISTER_USER);
    }

    @Step("Залогиниться пользователем")
    public Response loginUser(UserCredentials credentials) {
        return getBaseSpec()
                .body(credentials)
                .when()
                .post(LOGIN_USER);
    }

    @Step("Изменить данные пользователя с авторизацией")
    public Response updateUser(String accessToken, UserUpdateRequest request) {
        return getBaseSpec()
                .header("Authorization", accessToken)
                .body(request)
                .when()
                .patch(USER);
    }

    @Step("Изменить данные пользователя без авторизации")
    public Response updateUserWithoutAuthorization(UserUpdateRequest request) {
        return getBaseSpec()
                .body(request)
                .when()
                .patch(USER);
    }

    @Step("Удалить пользователя")
    public Response deleteUser(String accessToken) {
        return getBaseSpec()
                .header("Authorization", accessToken)
                .when()
                .delete(USER);
    }
}