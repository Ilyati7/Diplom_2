package com.stellarburgers.utils;

import net.datafaker.Faker;
import com.stellarburgers.models.UserEntity;
import java.util.Locale;

public class TestDataGenerator {
    private static final Faker faker = new Faker(new Locale("ru"));

    private TestDataGenerator() {
        // Utility class
    }

    public static UserEntity generateRandomUser() {
        return UserEntity.builder()
                .email(generateUniqueEmail())
                .password(generateSecurePassword())
                .name(generateFullName())
                .build();
    }

    public static String generateUniqueEmail() {
        return "autotest_" + System.currentTimeMillis() + "_" + faker.internet().emailAddress();
    }

    public static String generateSecurePassword() {
        return faker.internet().password(10, 20, true, true, true);
    }

    public static String generateFullName() {
        return faker.name().firstName() + " " + faker.name().lastName();
    }

    public static String generateInvalidIngredientHash() {
        return "invalid_" + System.currentTimeMillis() + "_hash";
    }
}