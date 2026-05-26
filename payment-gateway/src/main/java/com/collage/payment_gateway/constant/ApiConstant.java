package com.collage.payment_gateway.constant;

public class ApiConstant {

    public static class ErrorResponseMessage {
        public static final String FIELD_IS_REQUIRED = "Field is required";
        public static final String AMOUNT_MIN = "Amount must be greater than or equal to 1";
    }

    public static class AuthConstant {
        public static final String USERNAME = "admin";
        public static final String PASSWORD = "R@h4sia!";
        public static final String INVALID_CREDENTIALS = "Invalid username or password";
    }
}
