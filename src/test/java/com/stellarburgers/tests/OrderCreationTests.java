package com.stellarburgers.tests;

import com.stellarburgers.tests.base.ApiTestBase;
import com.stellarburgers.models.OrderRequestEntity;
import com.stellarburgers.models.OrderResponseEntity;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.Before;
import org.junit.Test;

import java.util.*;

import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;
import org.apache.http.HttpStatus;

public class OrderCreationTests extends ApiTestBase {

    private List<String> validIngredientIds;

    @Before
    public void prepareTestData() {
        // Регистрируем пользователя
        registerNewUser();

        // Получаем список ингредиентов
        Response ingredientsResponse = apiClient.getIngredients();
        ingredientsResponse.then().statusCode(HttpStatus.SC_OK);

        // Используем JSON Path для извлечения данных
        List<Map<String, Object>> ingredientsList = ingredientsResponse.jsonPath().getList("data");
        assertNotNull("Список ингредиентов не должен быть null", ingredientsList);
        assertTrue("Должно быть как минимум 2 ингредиента", ingredientsList.size() >= 2);

        // Выбираем первые два валидных ингредиента
        validIngredientIds = Arrays.asList(
                (String) ingredientsList.get(0).get("_id"),
                (String) ingredientsList.get(1).get("_id")
        );
    }

    @Test
    @DisplayName("Создание заказа авторизованным пользователем")
    @Description("Проверка создания заказа с авторизацией и корректными ингредиентами")
    public void createOrderWithAuthorization() {
        // Arrange
        OrderRequestEntity orderData = OrderRequestEntity.builder()
                .ingredients(validIngredientIds)
                .build();

        // Для отладки
        System.out.println("Request: " + orderData);

        // Act
        Response response = apiClient.createOrder(orderData, accessToken);

        // Для отладки
        System.out.println("Response status: " + response.getStatusCode());
        String responseBody = response.getBody().asString();
        System.out.println("Response body: " + responseBody);

        // Assert
        response.then()
                .statusCode(HttpStatus.SC_OK)
                .body("success", equalTo(true))
                .body("name", not(emptyOrNullString()))
                .body("order.number", greaterThan(0))
                .body("order._id", notNullValue())
                .body("order.status", notNullValue());

        OrderResponseEntity orderResponse = response.as(OrderResponseEntity.class);
        assertTrue("Заказ должен быть создан успешно", orderResponse.isSuccess());
        assertNotNull("Название бургера должно присутствовать", orderResponse.getName());
        assertNotNull("Детали заказа не должны быть null", orderResponse.getOrder());
        assertTrue("Номер заказа должен быть положительным", orderResponse.getOrder().getNumber() > 0);

        assertTrue("Заказ должен быть создан успешно", response.jsonPath().getBoolean("success"));
        assertNotNull("Имя заказа должно присутствовать", response.jsonPath().getString("name"));
        assertTrue("Номер заказа должен быть положительным", response.jsonPath().getInt("order.number") > 0);
    }

    @Test
    @DisplayName("Создание заказа без авторизации")
    @Description("Проверка поведения API при создании заказа без токена")
    public void createOrderWithoutAuthorization() {
        // Arrange
        OrderRequestEntity orderData = OrderRequestEntity.builder()
                .ingredients(validIngredientIds)
                .build();

        // Act - создаем заказ без токена
        Response response = apiClient.createOrder(orderData, null);

        // Для отладки
        System.out.println("Response status without auth: " + response.getStatusCode());
        System.out.println("Response body without auth: " + response.getBody().asString());

        // Assert
        if (response.statusCode() == HttpStatus.SC_UNAUTHORIZED) {
            response.then()
                    .body("success", equalTo(false))
                    .body("message", notNullValue());
        } else {
            System.out.println("ВНИМАНИЕ: API позволяет создавать заказы без авторизации");
            assertTrue("Код ответа должен быть 200 или 401",
                    response.statusCode() == HttpStatus.SC_OK ||
                            response.statusCode() == HttpStatus.SC_UNAUTHORIZED);
        }
    }

    @Test
    @DisplayName("Создание заказа без ингредиентов")
    @Description("Проверка обработки пустого списка ингредиентов")
    public void createOrderWithoutIngredients() {
        // Arrange
        OrderRequestEntity orderData = OrderRequestEntity.builder()
                .ingredients(Collections.emptyList())
                .build();

        // Act
        Response response = apiClient.createOrder(orderData, accessToken);

        // Для отладки
        System.out.println("Response status without ingredients: " + response.getStatusCode());
        System.out.println("Response body without ingredients: " + response.getBody().asString());

        // Assert
        response.then()
                .statusCode(HttpStatus.SC_BAD_REQUEST)
                .body("success", equalTo(false))
                .body("message", containsString("Ingredient ids"));
    }

    @Test
    @DisplayName("Создание заказа с некорректными ингредиентами")
    @Description("Проверка обработки невалидных хешей ингредиентов")
    public void createOrderWithInvalidIngredients() {
        // Arrange
        List<String> invalidIngredients = Arrays.asList(
                "invalid_hash_1_" + System.currentTimeMillis(),
                "invalid_hash_2_" + System.currentTimeMillis()
        );

        OrderRequestEntity orderData = OrderRequestEntity.builder()
                .ingredients(invalidIngredients)
                .build();

        // Act
        Response response = apiClient.createOrder(orderData, accessToken);

        // Для отладки
        System.out.println("Response status with invalid ingredients: " + response.getStatusCode());
        System.out.println("Response body with invalid ingredients: " + response.getBody().asString());

        // Assert
        response.then()
                .statusCode(HttpStatus.SC_INTERNAL_SERVER_ERROR);
    }

    @Test
    @DisplayName("Создание заказа с одним ингредиентом")
    @Description("Проверка создания заказа с минимальным набором ингредиентов")
    public void createOrderWithSingleIngredient() {
        // Arrange
        List<String> singleIngredient = Collections.singletonList(validIngredientIds.get(0));
        OrderRequestEntity orderData = OrderRequestEntity.builder()
                .ingredients(singleIngredient)
                .build();

        // Act
        Response response = apiClient.createOrder(orderData, accessToken);

        // Для отладки
        System.out.println("Response status with single ingredient: " + response.getStatusCode());
        System.out.println("Response body with single ingredient: " + response.getBody().asString());

        // Assert
        if (response.statusCode() == HttpStatus.SC_OK) {
            response.then()
                    .body("success", equalTo(true))
                    .body("order.number", greaterThan(0));
        } else {
            assertTrue("Код ответа должен быть либо 200, либо содержать ошибку",
                    response.statusCode() == HttpStatus.SC_BAD_REQUEST ||
                            response.statusCode() == HttpStatus.SC_INTERNAL_SERVER_ERROR);
        }
    }
}