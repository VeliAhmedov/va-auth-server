package io.github.veliahmedov.va_auth_server.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.DelegatingPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.password4j.Argon2Password4jPasswordEncoder;

import java.util.HashMap;
import java.util.Map;
// how password and client secrets will be encoded
@Configuration
public class PasswordConfig {
    @Bean
    public PasswordEncoder passwordEncoder() {
        // 2 password algorithms is used here Argon2 and BCrypt
        String encodingId = "argon2id";
        Map<String, PasswordEncoder> encoders = new HashMap<>();
        // default one
        encoders.put("argon2id", new Argon2Password4jPasswordEncoder());
        // alternative
        encoders.put("bcrypt", new BCryptPasswordEncoder(12));
        // delegation is used when old bcrypt hashed password or secret appears, it should be able to decode that too
        return new DelegatingPasswordEncoder(encodingId, encoders);
    }
}
// in columns: {argon2id}$argon2id$v=19$... is used to identify which hashing algorithm used on

