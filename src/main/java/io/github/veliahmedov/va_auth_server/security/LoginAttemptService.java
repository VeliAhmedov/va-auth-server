package io.github.veliahmedov.va_auth_server.security;

import io.github.veliahmedov.va_auth_server.user.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class LoginAttemptService {
    private final UserRepository userRepository;
    private int maxAttempts;
    private int lockMinutes;

    public LoginAttemptService(UserRepository userRepository,
                               @Value("${auth.lockout.max-attempts}") int maxAttempts,
                               @Value("${auth.lockout.minutes}") int lockMinutes) {
        this.userRepository = userRepository;
        this.maxAttempts = maxAttempts;
        this.lockMinutes = lockMinutes;
    }

    public void loginAttemptFailed(String username){
        userRepository.recordFailedAttempts(username, maxAttempts, lockMinutes);
    }

    public void loginAttemptSuccess(String username){
        userRepository.resetFailedAttempts(username);
    }
}
