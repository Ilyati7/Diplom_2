package com.stellarburgers.tests.base;

import com.stellarburgers.client.RestApiClient;
import com.stellarburgers.models.AuthResponseEntity;
import com.stellarburgers.models.UserEntity;
import com.stellarburgers.utils.TestDataGenerator;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertNotNull;

public class ApiTestBase {
    protected RestApiClient apiClient;
    protected UserEntity testUser;
    protected String accessToken;
    protected String refreshToken;

    @Before
    public void setUp() {
        apiClient = new RestApiClient();
    }

    @Step("Регистрация нового пользователя")
    protected AuthResponseEntity registerNewUser() {
        testUser = TestDataGenerator.generateRandomUser();

        Map<String, String> userData = new HashMap<>();
        userData.put("email", testUser.getEmail());
        userData.put("password", testUser.getPassword());
        userData.put("name", testUser.getName());

        Response response = apiClient.registerUser(userData);

        if (response.statusCode() == 200) {
            AuthResponseEntity authResponse = response.as(AuthResponseEntity.class);
            extractTokens(authResponse);
            return authResponse;
        }
        return null;
    }

    @Step("Аутентификация пользователя")
    protected AuthResponseEntity authenticateUser(UserEntity user) {
        Map<String, String> credentials = new HashMap<>();
        credentials.put("email", user.getEmail());
        credentials.put("password", user.getPassword());

        Response response = apiClient.loginUser(credentials);

        if (response.statusCode() == 200) {
            AuthResponseEntity authResponse = response.as(AuthResponseEntity.class);
            extractTokens(authResponse);
            return authResponse;
        }
        return null;
    }

    @Step("Извлечение токенов из ответа")
    private void extractTokens(AuthResponseEntity authResponse) {
        if (authResponse != null) {
            this.accessToken = extractBearerToken(authResponse.getAccessToken());
            this.refreshToken = authResponse.getRefreshToken();
        }
    }

    @Step("Извлечение токена из Bearer строки")
    private String extractBearerToken(String bearerToken) {
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return bearerToken;
    }

    @Step("Удаление тестового пользователя")
    protected void cleanupTestUser() {
        if (accessToken != null) {
            try {
                // Эндпоинт для удаления пользователя может не существовать в API
                // В реальном проекте нужно использовать соответствующий метод
                System.out.println("User cleanup would be performed here");
            } catch (Exception e) {
                System.err.println("Error during user cleanup: " + e.getMessage());
            }
        }
    }

    @Step("Выход пользователя из системы")
    protected void logoutUser() {
        if (refreshToken != null) {
            Map<String, String> tokenData = new HashMap<>();
            tokenData.put("token", refreshToken);
            apiClient.logoutUser(tokenData);
        }
    }

    @After
    public void tearDown() {
        try {
            logoutUser();
        } catch (Exception e) {
            System.err.println("Error during logout: " + e.getMessage());
        }

        try {
            cleanupTestUser();
        } catch (Exception e) {
            System.err.println("Error during cleanup: " + e.getMessage());
        }
    }
}