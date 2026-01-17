package com.stellarburgers.tests;

import com.stellarburgers.tests.base.ApiTestBase;
import com.stellarburgers.models.AuthResponseEntity;
import com.stellarburgers.models.ErrorResponseEntity;
import com.stellarburgers.models.UserEntity;
import com.stellarburgers.utils.TestDataGenerator;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.Before;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class UserAuthenticationTests extends ApiTestBase {

    private UserEntity registeredUser;

    @Before
    public void prepareTestData() {
        // Регистрируем пользователя для тестов
        AuthResponseEntity registration = registerNewUser();
        assertNotNull("Пользователь должен быть зарегистрирован", registration);
        registeredUser = testUser;
    }

    @Test
    @DisplayName("Успешная аутентификация существующего пользователя")
    @Description("Проверка входа с корректными учетными данными")
    public void successfulUserAuthentication() {
        // Arrange
        Map<String, String> credentials = new HashMap<>();
        credentials.put("email", registeredUser.getEmail());
        credentials.put("password", registeredUser.getPassword());

        // Act
        Response response = apiClient.loginUser(credentials);

        // Assert
        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("user.email", equalTo(registeredUser.getEmail()))
                .body("user.name", equalTo(registeredUser.getName()))
                .body("accessToken", notNullValue())
                .body("refreshToken", notNullValue());

        AuthResponseEntity authResponse = response.as(AuthResponseEntity.class);
        assertTrue("Аутентификация должна быть успешной", authResponse.isSuccess());
        assertEquals("Email должен совпадать", registeredUser.getEmail(), authResponse.getUser().getEmail());
        assertEquals("Имя должно совпадать", registeredUser.getName(), authResponse.getUser().getName());
        assertNotNull("Access токен должен присутствовать", authResponse.getAccessToken());
        assertNotNull("Refresh токен должен присутствовать", authResponse.getRefreshToken());
    }

    @Test
    @DisplayName("Аутентификация с некорректным email")
    @Description("Проверка обработки неверных учетных данных")
    public void authenticationWithInvalidEmail() {
        // Arrange
        Map<String, String> credentials = new HashMap<>();
        credentials.put("email", "nonexistent_" + System.currentTimeMillis() + "@example.com");
        credentials.put("password", registeredUser.getPassword());

        // Act
        Response response = apiClient.loginUser(credentials);

        // Assert
        response.then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", containsString("email or password"));

        ErrorResponseEntity error = response.as(ErrorResponseEntity.class);
        assertFalse("Аутентификация должна быть неуспешной", error.isSuccess());
        assertTrue("Сообщение должно указывать на ошибку аутентификации",
                error.getMessage().toLowerCase().contains("email") ||
                        error.getMessage().toLowerCase().contains("password"));
    }

    @Test
    @DisplayName("Аутентификация с некорректным паролем")
    @Description("Проверка обработки неверных учетных данных")
    public void authenticationWithInvalidPassword() {
        // Arrange
        Map<String, String> credentials = new HashMap<>();
        credentials.put("email", registeredUser.getEmail());
        credentials.put("password", "wrong_password_" + System.currentTimeMillis());

        // Act
        Response response = apiClient.loginUser(credentials);

        // Assert
        response.then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", containsString("email or password"));

        ErrorResponseEntity error = response.as(ErrorResponseEntity.class);
        assertFalse("Аутентификация должна быть неуспешной", error.isSuccess());
    }

    @Test
    @DisplayName("Аутентификация без пароля")
    @Description("Проверка валидации обязательных полей")
    public void authenticationWithoutPassword() {
        // Arrange
        Map<String, String> credentials = new HashMap<>();
        credentials.put("email", registeredUser.getEmail());
        // password отсутствует

        // Act
        Response response = apiClient.loginUser(credentials);

        // Assert
        response.then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", notNullValue());
    }
}