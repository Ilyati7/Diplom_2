package com.stellarburgers.client;

import com.stellarburgers.config.ApiConfig;
import com.stellarburgers.constants.Endpoints;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.List;
import java.util.Map;

public class RestApiClient {
    private final RequestSpecification requestSpec;

    public RestApiClient() {
        this.requestSpec = RestAssured.given()
                .baseUri(ApiConfig.BASE_URL)
                .contentType(ContentType.JSON)
                .basePath(ApiConfig.API_PREFIX);
    }

    public RestApiClient withToken(String token) {
        if (token != null && !token.isEmpty()) {
            requestSpec.header("Authorization", "Bearer " + token);
        }
        return this;
    }

    // Методы для работы с пользователями
    public Response registerUser(Map<String, String> userData) {
        return requestSpec
                .body(userData)
                .post(Endpoints.USER_REGISTRATION);
    }

    public Response loginUser(Map<String, String> credentials) {
        return requestSpec
                .body(credentials)
                .post(Endpoints.USER_LOGIN);
    }

    public Response getUserInfo(String token) {
        return withToken(token)
                .requestSpec
                .get(Endpoints.USER_INFO);
    }

    public Response logoutUser(Map<String, String> tokenData) {
        return requestSpec
                .body(tokenData)
                .post(Endpoints.USER_LOGOUT);
    }

    // Методы для работы с заказами
    public Response createOrder(Map<String, Object> orderData, String token) {
        return withToken(token)
                .requestSpec
                .body(orderData)
                .post(Endpoints.ORDER_CREATION);
    }

    public Response getAllOrders(String token) {
        return withToken(token)
                .requestSpec
                .get(Endpoints.ALL_ORDERS);
    }

    public Response getUserOrders(String token) {
        return withToken(token)
                .requestSpec
                .get(Endpoints.ORDER_CREATION);
    }

    // Методы для работы с ингредиентами
    public Response getIngredients() {
        return requestSpec
                .get(Endpoints.INGREDIENTS_LIST);
    }

    // Методы для восстановления пароля
    public Response requestPasswordReset(Map<String, String> emailData) {
        return requestSpec
                .body(emailData)
                .post(Endpoints.PASSWORD_RESET);
    }

    public Response confirmPasswordReset(Map<String, String> resetData) {
        return requestSpec
                .body(resetData)
                .post(Endpoints.PASSWORD_RESET_CONFIRM);
    }
}