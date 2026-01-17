package com.stellarburgers.constants;

public class Endpoints {
    // Аутентификация
    public static final String USER_REGISTRATION = "/auth/register";
    public static final String USER_LOGIN = "/auth/login";
    public static final String USER_LOGOUT = "/auth/logout";
    public static final String USER_INFO = "/auth/user";
    public static final String TOKEN_REFRESH = "/auth/token";

    // Заказы
    public static final String ORDER_CREATION = "/orders";
    public static final String ALL_ORDERS = "/orders/all";

    // Ингредиенты
    public static final String INGREDIENTS_LIST = "/ingredients";

    // Восстановление пароля
    public static final String PASSWORD_RESET = "/password-reset";
    public static final String PASSWORD_RESET_CONFIRM = "/password-reset/reset";

    private Endpoints() {
        // Utility class
    }
}