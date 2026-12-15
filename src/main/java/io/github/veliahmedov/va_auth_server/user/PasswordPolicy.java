package io.github.veliahmedov.va_auth_server.user;

import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.Set;

@Component
public class PasswordPolicy {

    // those are top commons, that is put fast, try to be creative for your own sake
    private static final Set<String> COMMONS = Set.of(
            "12345678", "123456789", "1234567890", "password",
            "qwerty123", "11111111", "123123123", "iloveyou",
            "qwertyuiop", "00000000", "abc12345", "password1"
    );

    public Optional<String> violation (String username, String password) {
        if (password == null) return Optional.empty();
        String p = password.toLowerCase();
        if (COMMONS.contains(p)) return Optional.of("This password is too common");
        if (username != null && !username.isBlank() && p.contains(username.toLowerCase())){
            return Optional.of("Password shouldn't contain username");
        }
        return Optional.empty();
    }

}
