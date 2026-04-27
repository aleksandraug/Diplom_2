package tests;

import client.IngredientClient;
import client.OrderClient;
import client.UserClient;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import model.OrderRequest;
import model.User;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import utils.UserGenerator;

import java.util.List;

import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.Matchers.greaterThan;

public class UserOrdersTest {

    private final UserClient userClient = new UserClient();
    private final OrderClient orderClient = new OrderClient();
    private final IngredientClient ingredientClient = new IngredientClient();

    private String accessToken;
    private List<String> ingredientIds;

    @Before
    public void setUp() {
        Response ingredientsResponse = ingredientClient.getIngredients();

        ingredientIds = ingredientsResponse
                .then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("data", notNullValue())
                .extract()
                .path("data._id");
    }

    @After
    public void tearDown() {
        if (accessToken != null) {
            userClient.deleteUser(accessToken);
        }
    }

    @Test
    @DisplayName("Получение заказов авторизованного пользователя")
    @Description("Проверяем, что авторизованный пользователь может получить список своих заказов")
    public void getUserOrdersWithAuthorizationReturnsSuccess() {
        User user = UserGenerator.getRandomUser();

        Response createUserResponse = userClient.createUser(user);
        accessToken = createUserResponse.path("accessToken");

        OrderRequest orderRequest = new OrderRequest(ingredientIds);
        orderClient.createOrder(accessToken, orderRequest)
                .then()
                .statusCode(200)
                .body("success", equalTo(true));

        Response response = orderClient.getUserOrders(accessToken);

        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("orders", notNullValue())
                .body("orders.size()", greaterThan(0))
                .body("total", notNullValue())
                .body("totalToday", notNullValue());
    }

    @Test
    @DisplayName("Получение заказов неавторизованного пользователя")
    @Description("Проверяем, что неавторизованный пользователь не может получить список заказов")
    public void getUserOrdersWithoutAuthorizationReturnsError() {
        Response response = orderClient.getUserOrdersWithoutAuthorization();

        response.then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("You should be authorised"));
    }
}