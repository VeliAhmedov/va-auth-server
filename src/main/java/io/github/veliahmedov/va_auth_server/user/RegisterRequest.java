package io.github.veliahmedov.va_auth_server.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank
        @Pattern(regexp = "^[a-z0-9._-]{3,50}$",
                message = "3-50 characters: lowercase letters, digits, dot, dash, underscore")
        String username,

        @NotBlank
        @Email
        @Size(max = 255)
        String email,

        @NotBlank
        @Size(min = 12, max = 128, message = "Password must be 8-128 characters")
        String password,

        @NotBlank
        String confirmPassword) {
    // to have already empty record in controller instead of initializing empty values inside controller
    public static RegisterRequest empty() {
        return new RegisterRequest(null, null, null, null);
    }
}
