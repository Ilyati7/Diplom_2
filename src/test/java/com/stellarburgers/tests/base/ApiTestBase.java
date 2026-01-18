package com.stellarburgers.tests.base;

import com.stellarburgers.client.RestApiClient;
import com.stellarburgers.models.*;
import com.stellarburgers.utils.TestDataGenerator;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;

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

        Response response = apiClient.registerUser(testUser);

        if (response.statusCode() == org.apache.http.HttpStatus.SC_OK) {
            AuthResponseEntity authResponse = response.as(AuthResponseEntity.class);
            extractTokens(authResponse);
            return authResponse;
        }
        return null;
    }

    @Step("Аутентификация пользователя")
    protected AuthResponseEntity authenticateUser(UserEntity user) {
        UserEntity loginUser = UserEntity.builder()
                .email(user.getEmail())
                .password(user.getPassword())
                .build();

        Response response = apiClient.loginUser(loginUser);

        if (response.statusCode() == org.apache.http.HttpStatus.SC_OK) {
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
                System.out.println("User cleanup would be performed here");
            } catch (Exception e) {
                System.err.println("Error during user cleanup: " + e.getMessage());
            }
        }
    }

    @Step("Выход пользователя из системы")
    protected void logoutUser() {
        if (refreshToken != null) {
            LogoutRequest logoutRequest = LogoutRequest.builder()
                    .token(refreshToken)
                    .build();
            apiClient.logoutUser(logoutRequest);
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