package com.stellarburgers.tests;

import com.stellarburgers.tests.base.ApiTestBase;
import com.stellarburgers.models.AuthResponseEntity;
import com.stellarburgers.models.ErrorResponseEntity;
import com.stellarburgers.models.UserEntity;
import com.stellarburgers.utils.TestDataGenerator;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class UserRegistrationTests extends ApiTestBase {

    @Test
    @DisplayName("Успешная регистрация нового пользователя")
    @Description("Проверка создания уникального пользователя с корректными данными")
    public void successfulUserRegistration() {
        // Arrange
        UserEntity newUser = TestDataGenerator.generateRandomUser();

        Map<String, String> userData = new HashMap<>();
        userData.put("email", newUser.getEmail());
        userData.put("password", newUser.getPassword());
        userData.put("name", newUser.getName());

        // Act
        Response response = apiClient.registerUser(userData);

        // Assert
        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("user.email", equalTo(newUser.getEmail()))
                .body("user.name", equalTo(newUser.getName()))
                .body("accessToken", notNullValue())
                .body("refreshToken", notNullValue());

        AuthResponseEntity authResponse = response.as(AuthResponseEntity.class);
        assertTrue("Пользователь должен быть успешно создан", authResponse.isSuccess());
        assertEquals("Email должен совпадать", newUser.getEmail(), authResponse.getUser().getEmail());
        assertEquals("Имя должно совпадать", newUser.getName(), authResponse.getUser().getName());
        assertNotNull("Access токен должен присутствовать", authResponse.getAccessToken());
        assertNotNull("Refresh токен должен присутствовать", authResponse.getRefreshToken());
    }

    @Test
    @DisplayName("Попытка регистрации уже существующего пользователя")
    @Description("Проверка обработки дублирующейся регистрации")
    public void duplicateUserRegistrationAttempt() {
        // Arrange
        AuthResponseEntity firstRegistration = registerNewUser();
        assertNotNull("Первый пользователь должен быть создан", firstRegistration);

        // Act - попытка повторной регистрации
        Map<String, String> duplicateUserData = new HashMap<>();
        duplicateUserData.put("email", testUser.getEmail());
        duplicateUserData.put("password", testUser.getPassword());
        duplicateUserData.put("name", testUser.getName());

        Response response = apiClient.registerUser(duplicateUserData);

        // Assert
        response.then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", containsString("User already exists"));

        ErrorResponseEntity error = response.as(ErrorResponseEntity.class);
        assertFalse("Регистрация должна быть неуспешной", error.isSuccess());
        assertTrue("Сообщение должно содержать информацию о существующем пользователе",
                error.getMessage().contains("already exists"));
    }

    @Test
    @DisplayName("Регистрация без указания email")
    @Description("Проверка валидации обязательных полей")
    public void registrationWithoutEmail() {
        // Arrange
        Map<String, String> userData = new HashMap<>();
        userData.put("password", TestDataGenerator.generateSecurePassword());
        userData.put("name", TestDataGenerator.generateFullName());
        // email отсутствует

        // Act
        Response response = apiClient.registerUser(userData);

        // Assert
        response.then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", containsString("required fields"));
    }

    @Test
    @DisplayName("Регистрация без указания пароля")
    @Description("Проверка валидации обязательных полей")
    public void registrationWithoutPassword() {
        // Arrange
        Map<String, String> userData = new HashMap<>();
        userData.put("email", TestDataGenerator.generateUniqueEmail());
        userData.put("name", TestDataGenerator.generateFullName());
        // password отсутствует

        // Act
        Response response = apiClient.registerUser(userData);

        // Assert
        response.then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", containsString("required fields"));
    }

    @Test
    @DisplayName("Регистрация без указания имени")
    @Description("Проверка валидации обязательных полей")
    public void registrationWithoutName() {
        // Arrange
        Map<String, String> userData = new HashMap<>();
        userData.put("email", TestDataGenerator.generateUniqueEmail());
        userData.put("password", TestDataGenerator.generateSecurePassword());
        // name отсутствует

        // Act
        Response response = apiClient.registerUser(userData);

        // Assert
        response.then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", containsString("required fields"));
    }
}