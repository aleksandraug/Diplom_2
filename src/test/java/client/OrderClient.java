package client;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import stellarburgers.model.OrderRequest;

public class OrderClient extends ApiClient {

    private static final String ORDERS = "/api/orders";

    @Step("Создать заказ с авторизацией")
    public Response createOrder(String accessToken, OrderRequest orderRequest) {
        return getBaseSpec()
                .header("Authorization", accessToken)
                .body(orderRequest)
                .when()
                .post(ORDERS);
    }

    @Step("Создать заказ без авторизации")
    public Response createOrderWithoutAuthorization(OrderRequest orderRequest) {
        return getBaseSpec()
                .body(orderRequest)
                .when()
                .post(ORDERS);
    }

    @Step("Получить заказы пользователя с авторизацией")
    public Response getUserOrders(String accessToken) {
        return getBaseSpec()
                .header("Authorization", accessToken)
                .when()
                .get(ORDERS);
    }

    @Step("Получить заказы пользователя без авторизации")
    public Response getUserOrdersWithoutAuthorization() {
        return getBaseSpec()
                .when()
                .get(ORDERS);
    }
}