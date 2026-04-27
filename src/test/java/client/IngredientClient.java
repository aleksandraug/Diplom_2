package client;

import io.qameta.allure.Step;
import io.restassured.response.Response;

public class IngredientClient extends ApiClient {

    private static final String INGREDIENTS = "/api/ingredients";

    @Step("Получить список ингредиентов")
    public Response getIngredients() {
        return getBaseSpec()
                .when()
                .get(INGREDIENTS);
    }
}