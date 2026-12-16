package io.github.veliahmedov.va_auth_server.exception;

import java.util.Map;
// collect all register related validation into register failed message group
public class RegistrationException extends RuntimeException {
    private final Map<String, String> errors;

    public RegistrationException(Map<String, String> errors) {
        // all different registration related errors will show same message
        super("Registration failed");
        this.errors = errors;
    }

    public Map<String, String> getErrors() {
        return errors;
    }
}
// instead of one generic message, it collected different type registration failure related messages
//{
//    "username": "Username is already taken",
//    "email": "Email is already registered",
//    "password": "This password is too common"
//}
