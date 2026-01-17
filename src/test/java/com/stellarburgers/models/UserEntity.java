package com.stellarburgers.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserEntity {
    private String email;
    private String password;
    private String name;

    public static UserEntity createDefault() {
        return UserEntity.builder()
                .email("testuser_" + System.currentTimeMillis() + "@example.com")
                .password("TestPassword123")
                .name("Test User")
                .build();
    }
}