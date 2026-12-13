package com.plazoleta.api.config;

public class Constants {

    private Constants() {
        throw new IllegalStateException("Utility class");
    }

    public static final String RESPONSE_MESSAGE_KEY = "message";
    public static final String RESPONSE_ERROR_MESSAGE_KEY = "error";
    public static final String TRACEABILITY_REGISTERED_MESSAGE = "Traceability registered successfully";
    public static final String TRACEABILITY_NOT_FOUND_MESSAGE = "No traceability found for this order";
    public static final String TRACEABILITY_NOT_FROM_CLIENT_MESSAGE = "You can only view the traceability of your own orders";
    public static final String TRACEABILITY_STORAGE_FAILED_MESSAGE = "Traceability storage unavailable";
    public static final String UNAUTHORIZED_MESSAGE = "Unauthorized";
    public static final String FORBIDDEN_MESSAGE = "Forbidden";
}
