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

import java.util.Collections;
import java.util.List;

import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.emptyString;

public class OrderCreateTest {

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
    @DisplayName("Создание заказа с авторизацией")
    @Description("Проверяем, что авторизованный пользователь может создать заказ с ингредиентами")
    public void createOrderWithAuthorizationReturnsSuccess() {
        User user = UserGenerator.getRandomUser();

        Response createUserResponse = userClient.createUser(user);
        accessToken = createUserResponse.path("accessToken");

        OrderRequest orderRequest = new OrderRequest(ingredientIds);

        Response response = orderClient.createOrder(accessToken, orderRequest);

        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("name", notNullValue())
                .body("order.number", notNullValue())
                .body("order.ingredients.size()", greaterThan(0));
    }

    @Test
    @DisplayName("Создание заказа без авторизации")
    @Description("Проверяем, что заказ с ингредиентами можно создать без авторизации")
    public void createOrderWithoutAuthorizationReturnsSuccess() {
        OrderRequest orderRequest = new OrderRequest(ingredientIds);

        Response response = orderClient.createOrderWithoutAuthorization(orderRequest);

        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("name", notNullValue())
                .body("order.number", notNullValue());
    }

    @Test
    @DisplayName("Создание заказа с ингредиентами")
    @Description("Проверяем, что заказ успешно создаётся, если передан список ингредиентов")
    public void createOrderWithIngredientsReturnsSuccess() {
        OrderRequest orderRequest = new OrderRequest(ingredientIds);

        Response response = orderClient.createOrderWithoutAuthorization(orderRequest);

        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("name", notNullValue())
                .body("order.number", notNullValue());
    }

    @Test
    @DisplayName("Создание заказа без ингредиентов")
    @Description("Проверяем, что нельзя создать заказ без списка ингредиентов")
    public void createOrderWithoutIngredientsReturnsError() {
        OrderRequest orderRequest = new OrderRequest(Collections.emptyList());

        Response response = orderClient.createOrderWithoutAuthorization(orderRequest);

        response.then()
                .statusCode(400)
                .body("success", equalTo(false))
                .body("message", equalTo("Ingredient ids must be provided"));
    }

    @Test
    @DisplayName("Создание заказа с неверным хешем ингредиента")
    @Description("Проверяем, что заказ не создаётся с несуществующим id ингредиента")
    public void createOrderWithIncorrectIngredientHashReturnsError() {
        OrderRequest orderRequest = new OrderRequest(Collections.singletonList("incorrectIngredientHash"));

        Response response = orderClient.createOrderWithoutAuthorization(orderRequest);

        response.then()
                .statusCode(500)
                .body(not(emptyString()));
    }
}